package xyz.yuuki.novafin.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.heightIn
import xyz.yuuki.glass.icons.GlassIcons
import xyz.yuuki.glass.page.GlassGroupRow
import xyz.yuuki.glass.page.GlassPage
import xyz.yuuki.glass.page.GlassReadableWidth
import xyz.yuuki.glass.page.isShort
import xyz.yuuki.novafin.ui.glass.isGlass
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import xyz.yuuki.novafin.ui.glass.CircularProgressIndicator
import xyz.yuuki.novafin.ui.glass.Icon
import xyz.yuuki.novafin.ui.glass.IconButton
import androidx.compose.material3.MaterialTheme
import xyz.yuuki.novafin.ui.glass.OutlinedButton
import xyz.yuuki.novafin.ui.glass.OutlinedTextField
import androidx.compose.material3.Text
import xyz.yuuki.novafin.ui.glass.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.net.toUri
import android.Manifest
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import xyz.yuuki.novafin.Account
import xyz.yuuki.novafin.Address
import xyz.yuuki.novafin.AddressKind
import xyz.yuuki.novafin.Api
import xyz.yuuki.novafin.App
import xyz.yuuki.novafin.R
import xyz.yuuki.novafin.DiscoveredServer
import xyz.yuuki.novafin.ServerInfo
import xyz.yuuki.novafin.addressKind
import xyz.yuuki.novafin.addressProblem
import xyz.yuuki.novafin.connectError
import xyz.yuuki.novafin.discoverServers
import xyz.yuuki.novafin.isOldServer
import xyz.yuuki.novafin.lanIps
import xyz.yuuki.novafin.probeServer
import xyz.yuuki.novafin.NotJellyfinException
import xyz.yuuki.novafin.normalizeAddress

@Composable
fun LoginScreen(adding: Boolean = false) {
    val app = App.it
    val scope = rememberCoroutineScope()
    // Only the shell has navigation; the signed-out login screen is on its own.
    val nav = if (adding) LocalNav.current else null
    var address by rememberSaveable { mutableStateOf("") }
    var server by remember { mutableStateOf<Pair<String, ServerInfo>?>(null) }
    var user by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var quickCode by remember { mutableStateOf<String?>(null) }
    var quickJob by remember { mutableStateOf<Job?>(null) }
    var showPassword by remember { mutableStateOf(false) }
    var found by remember { mutableStateOf<List<DiscoveredServer>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var searchKey by remember { mutableStateOf(0) }
    val lanAllowed by app.lanAllowed.collectAsStateWithLifecycle()
    LaunchedEffect(server == null, searchKey, lanAllowed) {
        if (server != null || !lanAllowed) return@LaunchedEffect
        searching = true
        found = emptyList()
        discoverServers(lanIps(app)).collect { s -> if (found.none { it.id == s.id }) found += s }
        searching = false
    }

    // In the app's scope: signing in removes this screen, and with it the screen's own scope.
    suspend fun finish(url: String, info: ServerInfo, login: Api.Login) = app.scope.launch(Dispatchers.Main) {
        val p = app.prefs
        // Signing in again as a saved user keeps that account's addresses and only renews the token.
        val known = (listOfNotNull(p.account) + p.otherAccounts).firstOrNull { it.serverId == info.id && it.userId == login.userId }
        val here = Address(url, addressKind(url).name)
        app.useAccount(
            Account(
                info.id, info.name, info.version, login.userId, login.userName, login.token,
                known?.addresses?.let { l -> if (l.any { it.url == url }) l else l + here } ?: listOf(here), url, known?.pinned,
            ),
        )
        // The server's own LAN address, when it is a different way in and really the same server.
        // Checked in the background: away from home it would only hold up signing in until it times out.
        info.localAddress?.let(::normalizeAddress)?.takeIf { it != url }?.let { local ->
            app.scope.launch(Dispatchers.IO) {
                if (runCatching { Api.publicInfo(local).id == info.id }.getOrDefault(false) && p.serverId == info.id && p.addresses.none { it.url == local }) {
                    p.addresses = listOf(Address(local, addressKind(local).name)) + p.addresses
                    app.api.pickBest()
                }
            }
        }
        if (adding) nav?.tab(Route.Home)
    }.join()

    fun connect(raw: String = address) {
        busy = true
        error = null
        scope.launch {
            val url = normalizeAddress(raw)
            // No scheme typed: https first for public domains, http first on the LAN or Tailscale.
            val https = url.replaceFirst("http://", "https://")
            val candidates = when {
                raw.trim().startsWith("http", true) -> listOf(url)
                addressKind(url) == AddressKind.Public -> listOf(https, url)
                else -> listOf(url, https)
            }
            // All at once; the first in preference order that answers wins.
            val tries = candidates.map { c -> async(Dispatchers.IO) { runCatching { c to probeServer(c) } } }
            val results = tries.map { it.await() }
            val ok = results.firstNotNullOfOrNull { it.getOrNull() }
            if (ok != null) server = ok else {
                // Keep the most informative failure: a non-Jellyfin answer beats TLS, which beats timeouts and refusals.
                fun rank(e: Throwable) = when (e) {
                    is NotJellyfinException -> 0
                    is javax.net.ssl.SSLException -> 1
                    is java.net.ConnectException -> 3
                    is java.io.InterruptedIOException -> 2
                    else -> 4
                }
                val i = results.indices.minBy { rank(results[it].exceptionOrNull()!!) }
                error = connectError(results[i].exceptionOrNull()!!, candidates[i])
            }
            busy = false
        }
    }

    fun signIn() {
        val s = server ?: return
        if (user.isBlank() || busy) return
        busy = true
        error = null
        scope.launch {
            try {
                finish(s.first, s.second, app.api.login(s.first, user.trim(), password))
            } catch (e: Exception) {
                error = e.message ?: "Couldn't sign in"
            }
            busy = false
        }
    }

    val across = Modifier.fillMaxWidth().then(if (isGlass) Modifier.heightIn(min = 50.dp) else Modifier)
    val card = Modifier.fillMaxWidth().clip(RoundedCornerShape(26.dp)).background(Raised)
    val logo = @Composable {
        Image(painterResource(R.mipmap.ic_launcher_foreground), null, Modifier.padding(top = 32.dp).size(112.dp).clip(RoundedCornerShape(28.dp)))
        Text("Novafin", style = MaterialTheme.typography.displaySmall)
    }
    // The step at hand. Its parts are the caller's column's.
    val step = @Composable {
        val s = server
        if (s == null) {
            Text(if (adding) "Connect to another server, or to this one as another user" else "Connect to your Jellyfin server", style = MaterialTheme.typography.bodyMedium, color = Sub, textAlign = TextAlign.Center)
            val problem = addressProblem(address)
            OutlinedTextField(
                address, { address = it; error = null }, Modifier.fillMaxWidth(), label = { Text("Server address") },
                placeholder = { Text(if (isGlass) "jellyfin.example.com" else "192.168.1.10:8096 or jellyfin.example.com") }, singleLine = true,
                isError = problem != null, supportingText = (problem ?: "Or on your network, like 192.168.1.10:8096".takeIf { isGlass })?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = { if (address.isNotBlank() && problem == null && !busy) connect() }),
            )
            AuroraButton({ connect() }, across, enabled = address.isNotBlank() && problem == null && !busy) { Text(if (busy) "Connecting…" else "Continue") }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Servers on this network", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                TextButton({ searchKey++ }, enabled = lanAllowed && !searching && !busy) { Text("Search again") }
            }
            if (!lanAllowed) LanNotice()
            else if (found.isEmpty()) Text(if (searching) "Looking for servers…" else "None found. Type the address instead.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth())
            else if (isGlass) Column(card) {
                found.forEach { d -> GlassGroupRow(d.name, subtitle = d.address, icon = GlassIcons.Server, enabled = !busy, onClick = { address = d.address; connect(d.address) }) }
            } else found.forEach { d ->
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(enabled = !busy) { address = d.address; connect(d.address) }.padding(horizontal = 8.dp, vertical = 10.dp)) {
                    Text(d.name, style = MaterialTheme.typography.titleMedium)
                    Text(d.address, style = MaterialTheme.typography.bodySmall)
                }
            }
        } else if (quickCode != null) {
            Text("Enter this code on a device that's already signed in: Settings → Quick Connect.", style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            Text(quickCode!!, style = MaterialTheme.typography.displaySmall.copy(fontSize = 44.sp, letterSpacing = 8.sp), color = Glow)
            Text("An admin can enable Quick Connect in the dashboard.", style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            CircularProgressIndicator(Modifier.size(28.dp))
            TextButton({ quickJob?.cancel(); quickCode = null }) { Text("Cancel") }
        } else {
            val change = @Composable { TextButton({ server = null; error = null }) { Text("Change") } }
            if (isGlass) Column(card) { GlassGroupRow(s.second.name, subtitle = "Jellyfin ${s.second.version} · ${s.first}", icon = GlassIcons.Server, trailing = change) }
            else Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(s.second.name, style = MaterialTheme.typography.titleMedium)
                    Text("Jellyfin ${s.second.version} · ${s.first}", style = MaterialTheme.typography.bodySmall)
                }
                change()
            }
            if (isOldServer(s.second.version)) Text(
                "Novafin is built for Jellyfin 10.11. Some features may not work on ${s.second.version}.",
                style = MaterialTheme.typography.bodySmall, modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                user, { user = it }, Modifier.fillMaxWidth().semantics { contentType = ContentType.Username }, label = { Text("Username") }, singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            )
            OutlinedTextField(
                password, { password = it }, Modifier.fillMaxWidth().semantics { contentType = ContentType.Password }, label = { Text("Password") }, singleLine = true,
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton({ showPassword = !showPassword }, if (isGlass) Modifier.size(26.dp) else Modifier) {
                        Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, if (showPassword) "Hide password" else "Show password")
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { signIn() }),
            )
            AuroraButton(::signIn, across, enabled = user.isNotBlank() && !busy) { Text(if (busy) "Signing in…" else "Sign in") }
            OutlinedButton(
                {
                    error = null
                    quickJob = scope.launch {
                        try {
                            val (code, secret) = app.api.quickConnectStart(s.first)
                            quickCode = code
                            finish(s.first, s.second, app.api.quickConnectWait(s.first, secret))
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            error = e.message
                            quickCode = null
                        }
                    }
                },
                across, enabled = !busy,
            ) { Text("Use Quick Connect") }
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center) }
    }
    if (isGlass) return GlassReadableWidth(440.dp) {
        GlassPage(if (adding) "Add account" else null) {
            item {
                Column(Modifier.margins().padding(top = if (adding || isShort()) 8.dp else 40.dp, bottom = 24.dp), Arrangement.spacedBy(14.dp), Alignment.CenterHorizontally) {
                    if (!adding) logo()
                    step()
                }
            }
        }
    }
    Column(
        Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (adding) Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ nav?.back() }) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back") }
            Text("Add account", Modifier.padding(start = 12.dp), style = MaterialTheme.typography.headlineSmall)
        }
        Column(Modifier.widthIn(max = 420.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            logo()
            step()
        }
    }
}

/** Says why a server at home can't be reached while Android 17 keeps the app off the local network, and asks for it. */
@Composable
fun LanNotice() {
    val permission = Manifest.permission.ACCESS_LOCAL_NETWORK
    val activity = LocalActivity.current ?: return
    var couldAsk by remember { mutableStateOf(false) }
    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        // Refused twice, Android stops asking and only its settings can change it.
        if (!ok && !couldAsk && !activity.shouldShowRequestPermissionRationale(permission)) {
            activity.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${activity.packageName}".toUri()))
        }
    }
    Column(Modifier.fillMaxWidth()) {
        Text("Android isn't letting Novafin use your local network, so it can't reach a server at home. Android calls this permission \"Nearby devices\".", style = MaterialTheme.typography.bodyMedium)
        TextButton({ couldAsk = activity.shouldShowRequestPermissionRationale(permission); ask.launch(permission) }) { Text("Allow access") }
    }
}
