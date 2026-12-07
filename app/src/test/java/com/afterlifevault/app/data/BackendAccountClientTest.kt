package com.afterlifevault.app.data

import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.net.SocketTimeoutException
import java.net.URL
import java.security.cert.Certificate
import javax.net.ssl.HttpsURLConnection

class BackendAccountClientTest {
    private val origin = "https://auth.example.invalid"
    private val email = "synthetic@example.invalid"
    private val password = "synthetic-example-password"
    private val proof = "x".repeat(43)

    @Test
    fun carriesProofAndPreservesLeadingZeroInCode() = runBlocking {
        val responses = listOf(
            FakeConnection(202, "{}"),
            FakeConnection(200, JSONObject().put("registration_proof", proof).toString()),
            FakeConnection(201, "{}"),
        )
        val paths = mutableListOf<String>()
        val client = BackendAccountClient(origin, openConnection = {
            paths += it.path
            responses[paths.lastIndex]
        })

        client.requestCode(email)
        val value = client.confirmCode(email, "012345")
        client.register("Test User", email, password, value)

        assertEquals(listOf("/api/auth/email-verification/request", "/api/auth/email-verification/confirm",
            "/api/auth/register"), paths)
        assertEquals("012345", responses[1].body().getString("code"))
        assertEquals(email, responses[2].body().getString("email"))
        assertEquals(proof, responses[2].body().getString("registration_proof"))
        responses.forEach {
            assertEquals("POST", it.requestMethod)
            assertFalse(it.instanceFollowRedirects)
            assertTrue(it.disconnected)
        }
    }

    @Test
    fun usesServerLifetimeForLocalSessionExpiration() = runBlocking {
        val userId = java.util.UUID.randomUUID()
        val connection = FakeConnection(200, """
            {"access_token":"test-token","token_type":"bearer","expires_in":900,"user":{"id":"$userId","email":"$email","name":"Test User"}}
        """.trimIndent())
        val client = BackendAccountClient(origin, openConnection = { connection }, nowMillis = { 1_000L })

        val session = client.login(email, password)
        assertEquals(userId, session.userId)
        assertEquals(email, session.email)
        assertEquals("Test User", session.name)
        assertEquals(client.origin, session.origin)
        assertEquals(900_000L, session.remainingMillis(1_000L))
        assertEquals(0L, session.remainingMillis(901_001L))
    }

    @Test
    fun validatesSessionOnlyAtItsOriginAndPropagatesUnauthorized() = runBlocking {
        val connection = FakeConnection(401, "{}")
        val paths = mutableListOf<String>()
        val client = BackendAccountClient(origin, openConnection = {
            paths += it.path
            connection
        })
        val session = BackendSession("synthetic-token", email, 900_000L, client.origin)
        val foreign = BackendSession("synthetic-token", email, 900_000L, normalizeBackendOrigin("$origin:8443"))
        assertTrue(runCatching { client.checkSession(foreign) }.exceptionOrNull() is IllegalArgumentException)
        assertTrue(paths.isEmpty())

        val rejected = runCatching { client.checkSession(session) }.exceptionOrNull() as AccountHttpException
        assertEquals(401, rejected.statusCode)
        assertEquals(listOf("/api/recipients"), paths)
        assertEquals("GET", connection.requestMethod)
        assertTrue(connection.getRequestProperty("Authorization") == "Bearer ${session.token}")
        assertFalse(connection.useCaches)
        assertFalse(connection.instanceFollowRedirects)
        assertTrue(connection.disconnected)
    }

    @Test
    fun normalizesHttpsHostAndDefaultPortButKeepsNonDefaultPorts() {
        val expected = normalizeBackendOrigin(origin)
        assertEquals(expected, normalizeBackendOrigin(" HTTPS://AUTH.EXAMPLE.INVALID:443/ "))
        assertFalse(expected == normalizeBackendOrigin("$origin:8443/"))
        assertThrows(IllegalArgumentException::class.java) {
            normalizeBackendOrigin("http://auth.example.invalid")
        }
        assertThrows(IllegalArgumentException::class.java) {
            normalizeBackendOrigin("https://user@auth.example.invalid")
        }
    }

    @Test
    fun activeSessionRequiresMatchingOriginAndTimeBeforeExpiration() {
        val expected = normalizeBackendOrigin(origin)
        val session = BackendSession("synthetic-token", email, 901_000L, expected)
        assertTrue(session.isActiveFor(normalizeBackendOrigin("$origin:443/"), 900_999L))
        assertFalse(session.isActiveFor(normalizeBackendOrigin("$origin:8443"), 900_999L))
        assertFalse(session.isActiveFor(expected, 901_000L))
        assertFalse(BackendSession("", email, 901_000L, expected).isActiveFor(expected, 900_999L))
    }

    @Test
    fun propagatesInvalidProofAndUnauthorizedStatuses() = runBlocking {
        val cases = listOf(
            403 to suspend { client(403).register("Test User", email, password, proof) },
            401 to suspend { client(401).login(email, password) },
            400 to suspend { client(400).confirmCode(email, "012345") },
        )
        for ((status, request) in cases) {
            val failure = runCatching { request() }.exceptionOrNull() as AccountHttpException
            assertEquals(status, failure.statusCode)
        }
    }

    @Test
    fun verifiesInvitationWithoutOwnerAuthorizationOrSessionResponse() = runBlocking {
        val id = java.util.UUID.randomUUID()
        val connection = FakeConnection(204, "")
        var path = ""
        val client = BackendAccountClient(origin, openConnection = {
            path = it.path
            connection
        })
        client.verifyPersonInvitation(id, "012345")
        assertEquals("/api/person-invitations/verify", path)
        assertEquals(id.toString(), connection.body().getString("invitation_id"))
        assertEquals("012345", connection.body().getString("code"))
        assertEquals(null, connection.getRequestProperty("Authorization"))
        assertTrue(connection.disconnected)
    }

    @Test
    fun submitsEventApprovalWithoutOwnerAuthorization() = runBlocking {
        val event = java.util.UUID.randomUUID()
        val approval = java.util.UUID.randomUUID()
        val connection = FakeConnection(204, "")
        val client = BackendAccountClient(origin, openConnection = {
            assertEquals("/api/activity-control/approve", it.path)
            connection
        })
        client.submitActivityApproval(event, approval, "001234567890")
        assertEquals(event.toString(), connection.body().getString("event_id"))
        assertEquals(approval.toString(), connection.body().getString("approval_id"))
        assertEquals("001234567890", connection.body().getString("code"))
        assertEquals(null, connection.getRequestProperty("Authorization"))
    }

    @Test
    fun savesActivityWithOwnerSessionAndUsesServerDates() = runBlocking {
        val connection = FakeConnection(200, """
            {"interval_days":7,"waiting_days":1,"phase":"waiting",
             "last_active_at":"2031-01-01T12:00:00+00:00","next_check_at":"2031-01-08T12:00:00+00:00",
             "reminder_sent_at":null,"wait_until":null,
             "approved_count":0,"verified_contact_count":2,"required_approvals":2}
        """.trimIndent())
        val client = BackendAccountClient(origin, nowMillis = { 0L }, openConnection = {
            assertEquals("/api/activity-control", it.path)
            connection
        })
        val session = BackendSession("synthetic-token", email, 1000L, client.origin)
        val current = ActivityControlClient(client).save(session, 7, 1)
        assertEquals("PUT", connection.requestMethod)
        assertEquals("Bearer synthetic-token", connection.getRequestProperty("Authorization"))
        assertEquals(7, connection.body().getInt("interval_days"))
        assertEquals(1, connection.body().getInt("waiting_days"))
        assertEquals(ActivityPhase.Waiting, current.phase)
        assertEquals(java.time.Instant.parse("2031-01-08T12:00:00Z"), current.nextCheckAt)
        assertEquals(null, current.waitUntil)
    }

    @Test
    fun propagatesConnectionTimeout() = runBlocking {
        val client = BackendAccountClient(origin, openConnection = { throw SocketTimeoutException() })
        assertTrue(runCatching { client.requestCode(email) }.exceptionOrNull() is SocketTimeoutException)
    }

    private fun client(status: Int) =
        BackendAccountClient(origin, openConnection = { FakeConnection(status, "{}") })

    private class FakeConnection(private val status: Int, private val response: String) :
        HttpsURLConnection(URL("https://auth.example.invalid")) {
        private val output = ByteArrayOutputStream()
        var disconnected = false
            private set

        fun body() = JSONObject(output.toString("UTF-8"))
        override fun getOutputStream() = output
        override fun getResponseCode() = status
        override fun getInputStream() = response.byteInputStream()
        override fun disconnect() { disconnected = true }
        override fun connect() = Unit
        override fun usingProxy() = false
        override fun getCipherSuite() = "TEST"
        override fun getLocalCertificates(): Array<Certificate>? = null
        override fun getServerCertificates(): Array<Certificate> = emptyArray()
    }
}
