package xyz.yuuki.novafin

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLHandshakeException
import javax.net.ssl.SSLPeerUnverifiedException

class LoginTest {
    @Test fun parsesReply() {
        val s = parseDiscovery("""{"Address":"http://192.168.1.10:8096","Id":"abc123","Name":"Home","EndpointAddress":null}""")!!
        assertEquals(DiscoveredServer("abc123", "Home", "http://192.168.1.10:8096"), s)
    }

    @Test fun rejectsGarbageAndMissingId() {
        assertNull(parseDiscovery("hello"))
        assertNull(parseDiscovery(""))
        assertNull(parseDiscovery("""{"Address":"http://192.168.1.10:8096","Name":"Home"}"""))
    }

    @Test fun scansTheRestOfTheNetwork() {
        val hosts = scanHosts("192.168.68.67")
        assertEquals(253, hosts.size)
        assertTrue("192.168.68.63" in hosts && "192.168.68.67" !in hosts)
        assertTrue(sameLan("192.168.68.67", "192.168.68.63"))
        assertFalse(sameLan("192.168.68.67", "192.168.6.67"))
        assertFalse(sameLan("jellyfin.local", "jellyfin.example"))
    }

    @Test fun aNewLocalAddressTakesTheOldOnesPlace() {
        val old = Address("http://192.168.1.5:8091", "Home", tv = true)
        val public = Address("https://jf.example.com", "Public")
        assertEquals(listOf(public, old.copy(url = "http://192.168.1.9:8091")), moveLan(listOf(public, old), "http://192.168.1.9:8091"))
        assertEquals(listOf(Address("http://192.168.1.9:8091", "LAN"), public), moveLan(listOf(public), "http://192.168.1.9:8091"))
        assertEquals(listOf(old, public), moveLan(listOf(old, public), old.url))
    }

    @Test fun errorMessages() {
        val u = "http://192.168.1.10:8096"
        assertEquals("Couldn't find 192.168.1.10. Check the address.", connectError(UnknownHostException(), u))
        assertEquals("Nothing answered at 192.168.1.10:8096. Is Jellyfin running, and is the port right?", connectError(ConnectException(), u))
        assertEquals("192.168.1.10 didn't answer in time. Away from home? Try your Tailscale or public address.", connectError(SocketTimeoutException(), u))
        val tls = "Secure connection to 192.168.1.10 failed: the certificate isn't trusted."
        assertEquals(tls, connectError(SSLHandshakeException("x"), u))
        assertEquals(tls, connectError(SSLPeerUnverifiedException("x"), u))
        assertEquals("192.168.1.10 answered, but it isn't a Jellyfin server.", connectError(NotJellyfinException(), u))
        assertEquals("Couldn't connect to 192.168.1.10.", connectError(RuntimeException(), u))
    }

    @Test fun addressValidation() {
        assertNull(addressProblem("  "))
        assertNull(addressProblem("192.168.1.10:8096"))
        assertNull(addressProblem("jellyfin.example.com"))
        assertNotNull(addressProblem("my server"))
    }

    @Test fun oldVersions() {
        assertTrue(isOldServer("10.9.11"))
        assertFalse(isOldServer("10.10.0"))
        assertFalse(isOldServer("10.11.8"))
        assertFalse(isOldServer(""))
    }
}
