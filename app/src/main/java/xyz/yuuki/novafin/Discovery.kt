package xyz.yuuki.novafin

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.launch
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import org.json.JSONObject
import java.io.IOException
import java.io.InterruptedIOException
import java.net.ConnectException
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLException

data class DiscoveredServer(val id: String, val name: String, val address: String)

/** The server answered, but not like Jellyfin (HTTP error, or no JSON with an Id). */
class NotJellyfinException : IOException("Not a Jellyfin server")

fun parseDiscovery(text: String): DiscoveredServer? = runCatching {
    val o = JSONObject(text)
    val id = o.optString("Id").takeIf { it.isNotBlank() } ?: return null
    val address = o.optString("Address").takeIf { it.isNotBlank() } ?: return null
    DiscoveredServer(id, o.optString("Name").ifBlank { address }, normalizeAddress(address))
}.getOrNull()

/** Android 17 blocks the local network until the user allows it; before that there was nothing to ask. */
fun lanAllowed(ctx: Context) = Build.VERSION.SDK_INT < 37 || ctx.checkSelfPermission(Manifest.permission.ACCESS_LOCAL_NETWORK) == PackageManager.PERMISSION_GRANTED

/** This device's IPv4 addresses on Wi-Fi or a cable. Looks past a VPN. */
@Suppress("DEPRECATION")
fun lanIps(ctx: Context): List<String> = ctx.getSystemService(ConnectivityManager::class.java).run {
    allNetworks.filter { n ->
        getNetworkCapabilities(n)?.run {
            (hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) && !hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        } == true
    }.flatMap { getLinkProperties(it)?.linkAddresses.orEmpty() }.mapNotNull { (it.address as? Inet4Address)?.hostAddress }
}

/** Both on the same /24: "192.168.1.5" and "192.168.1.90". */
fun sameLan(a: String, b: String) = a.count { it == '.' } == 3 && b.count { it == '.' } == 3 && a.substringBeforeLast('.') == b.substringBeforeLast('.')

// ponytail: only the /24 around the device; larger networks still have the broadcast.
fun scanHosts(ip: String): List<String> = (1..254).map { "${ip.substringBeforeLast('.')}.$it" } - ip

/**
 * Jellyfin servers that answer on this network, as they turn up; one can come twice, with different addresses. Asks with
 * Jellyfin's broadcast (UDP 7359) and also knocks on its usual port and the ones around it, because the broadcast
 * doesn't reach a server in a container that only publishes the web port. [ports] are tried first.
 */
fun discoverServers(ips: List<String>, ports: List<Int> = emptyList()): Flow<DiscoveredServer> = channelFlow {
    val knock = Dispatchers.IO.limitedParallelism(128)
    val http = OkHttpClient.Builder().callTimeout(3, TimeUnit.SECONDS).build()
    // A server can announce an address that only works for itself, like its container's.
    launch(Dispatchers.IO) { for (s in broadcast()) if (runCatching { Api.publicInfo(s.address, http).id == s.id }.getOrDefault(false)) send(s) }
    for (port in (ports + 8096 + (8090..8099)).distinct()) for (host in ips.flatMap(::scanHosts).distinct()) launch(knock) {
        val base = "http://$host:$port"
        runCatching {
            Socket().use { it.connect(InetSocketAddress(host, port), 400) }
            Api.publicInfo(base, http)
        }.onSuccess { send(DiscoveredServer(it.id, it.name.ifBlank { base }, base)) }
    }
}

private fun broadcast(timeoutMs: Long = 2000): List<DiscoveredServer> {
    val found = LinkedHashMap<String, DiscoveredServer>()
    runCatching {
        DatagramSocket().use { socket ->
            socket.broadcast = true
            val payload = "who is JellyfinServer?".toByteArray()
            val targets = mutableSetOf<InetAddress>(InetAddress.getByName("255.255.255.255"))
            runCatching {
                NetworkInterface.getNetworkInterfaces().toList().filter { it.isUp && !it.isLoopback }
                    .flatMap { it.interfaceAddresses }.mapNotNullTo(targets) { it.broadcast }
            }
            for (t in targets) runCatching { socket.send(DatagramPacket(payload, payload.size, t, 7359)) }
            val deadline = System.currentTimeMillis() + timeoutMs
            val buf = ByteArray(2048)
            while (true) {
                val left = (deadline - System.currentTimeMillis()).toInt()
                if (left <= 0) break
                socket.soTimeout = left
                val p = DatagramPacket(buf, buf.size)
                try { socket.receive(p) } catch (e: SocketTimeoutException) { break }
                parseDiscovery(String(p.data, 0, p.length))?.let { found.putIfAbsent(it.id, it) }
            }
        }
    }
    return found.values.toList()
}

/**
 * [addresses] with the server's [found] one in: in the place of the local one on the same network, which has
 * stopped answering, or else first.
 */
fun moveLan(addresses: List<Address>, found: String): List<Address> {
    val host = found.toHttpUrlOrNull()?.host ?: return addresses
    val i = addresses.indexOfFirst { a -> a.url.toHttpUrlOrNull()?.host?.let { sameLan(it, host) } == true }
    return when {
        addresses.any { it.url == found } -> addresses
        i < 0 -> listOf(Address(found, addressKind(found).name)) + addresses
        else -> addresses.toMutableList().also { it[i] = it[i].copy(url = found) }
    }
}

/** [Api.publicInfo] with "answered, but not Jellyfin" told apart from network failures. */
fun probeServer(base: String): ServerInfo = try {
    Api.publicInfo(base)
} catch (e: org.json.JSONException) {
    throw NotJellyfinException()
} catch (e: IOException) {
    if (e.message?.startsWith("HTTP ") == true) throw NotJellyfinException() else throw e
}

fun connectError(e: Throwable, url: String): String {
    val u = url.toHttpUrlOrNull()
    val host = u?.host ?: url
    return when (e) {
        is UnknownHostException -> "Couldn't find $host. Check the address."
        is ConnectException -> "Nothing answered at $host${u?.let { ":${it.port}" } ?: ""}. Is Jellyfin running, and is the port right?"
        is InterruptedIOException -> "$host didn't answer in time. Away from home? Try your Tailscale or public address."
        is SSLException -> "Secure connection to $host failed: the certificate isn't trusted."
        is NotJellyfinException -> "$host answered, but it isn't a Jellyfin server."
        else -> "Couldn't connect to $host."
    }
}

fun addressProblem(input: String): String? {
    val t = input.trim()
    if (t.isEmpty()) return null
    if (t.any { it.isWhitespace() }) return "Addresses can't contain spaces."
    return if (normalizeAddress(t).toHttpUrlOrNull() == null) "That doesn't look like a valid address." else null
}

/** Novafin targets 10.11; anything before 10.10 is flagged. */
fun isOldServer(version: String): Boolean {
    val p = version.split('.').mapNotNull { it.toIntOrNull() }
    return p.size >= 2 && (p[0] < 10 || (p[0] == 10 && p[1] < 10))
}
