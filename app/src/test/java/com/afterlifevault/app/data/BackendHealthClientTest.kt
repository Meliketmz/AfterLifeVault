package com.afterlifevault.app.data

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.io.InputStream
import java.net.SocketTimeoutException
import java.net.URL
import java.net.UnknownHostException
import java.security.cert.Certificate
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLHandshakeException

class BackendHealthClientTest {
    private val origin = "https://backend.example.invalid"

    @Test
    fun requestsHealthWithHttpsAndNoRedirects() = runBlocking {
        val connection = FakeConnection()
        val client = BackendHealthClient("$origin/") { url ->
            assertEquals("$origin/health", url.toString())
            connection
        }

        assertEquals(BackendHealthResult.Healthy, client.check())
        assertEquals("GET", connection.requestMethod)
        assertEquals("application/json", connection.getRequestProperty("Accept"))
        assertTrue(connection.connectTimeout > 0)
        assertTrue(connection.readTimeout > 0)
        assertFalse(connection.instanceFollowRedirects)
        assertTrue(connection.disconnected)
    }

    @Test
    fun blankConfigurationDoesNotOpenConnection() = runBlocking {
        val client = BackendHealthClient("") { error("Bağlantı açılmamalı.") }

        assertEquals(BackendHealthResult.NotConfigured, client.check())
    }

    @Test
    fun rejectsPlainHttp() {
        assertThrows(IllegalArgumentException::class.java) {
            BackendHealthClient("http://backend.example.invalid")
        }
    }

    @Test
    fun returnsConnectionErrorForDnsFailure() = runBlocking {
        val client = BackendHealthClient(origin) { throw UnknownHostException() }

        assertEquals(BackendHealthResult.ConnectionError, client.check())
    }

    @Test
    fun returnsConnectionErrorForTlsFailure() = runBlocking {
        val connection = FakeConnection(responseFailure = SSLHandshakeException("Test sertifikası"))

        assertEquals(BackendHealthResult.ConnectionError, BackendHealthClient(origin) { connection }.check())
        assertTrue(connection.disconnected)
    }

    @Test
    fun returnsTimeoutWhenResponseTimesOut() = runBlocking {
        val connection = FakeConnection(responseFailure = SocketTimeoutException())

        assertEquals(BackendHealthResult.Timeout, BackendHealthClient(origin) { connection }.check())
        assertTrue(connection.disconnected)
    }

    @Test
    fun reportsNon200AndDoesNotReadBody() = runBlocking {
        for (statusCode in listOf(302, 503)) {
            val connection = FakeConnection(statusCode = statusCode)

            assertEquals(BackendHealthResult.HttpError(statusCode), BackendHealthClient(origin) { connection }.check())
            assertFalse(connection.bodyRead)
            assertTrue(connection.disconnected)
        }
    }

    @Test
    fun reportsInvalidOrUnhealthyBody() = runBlocking {
        for (body in listOf("<html>OK</html>", """{"status":"unavailable"}""", "{}")) {
            val connection = FakeConnection(body = body)

            assertEquals(BackendHealthResult.UnexpectedResponse, BackendHealthClient(origin) { connection }.check())
            assertTrue(connection.disconnected)
        }
    }

    private class FakeConnection(
        private val statusCode: Int = 200,
        private val body: String = """{"status":"ok"}""",
        private val responseFailure: IOException? = null,
    ) : HttpsURLConnection(URL("https://backend.example.invalid/health")) {
        var disconnected = false
            private set
        var bodyRead = false
            private set

        override fun getResponseCode(): Int {
            responseFailure?.let { throw it }
            return statusCode
        }

        override fun getInputStream(): InputStream {
            bodyRead = true
            return body.byteInputStream()
        }

        override fun disconnect() {
            disconnected = true
        }

        override fun connect() = Unit
        override fun usingProxy() = false
        override fun getCipherSuite() = "TEST"
        override fun getLocalCertificates(): Array<Certificate>? = null
        override fun getServerCertificates(): Array<Certificate> = emptyArray()
    }
}
