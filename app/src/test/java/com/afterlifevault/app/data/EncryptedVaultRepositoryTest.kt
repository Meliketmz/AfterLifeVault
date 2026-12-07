package com.afterlifevault.app.data

import com.afterlifevault.app.security.VaultEnvelope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.net.SocketTimeoutException
import java.net.URL
import java.security.SecureRandom
import java.security.cert.Certificate
import java.util.UUID
import javax.crypto.spec.SecretKeySpec
import javax.net.ssl.HttpsURLConnection

class EncryptedVaultRepositoryTest {
    private val origin = "https://vault.example.invalid"
    private val ownerId = UUID.randomUUID()
    private val bearer = UUID.randomUUID().toString()
    private var active: BackendSession? = session(ownerId, origin)
    private val key = SecretKeySpec(ByteArray(32).also(SecureRandom()::nextBytes), "AES")
    private val server = SyntheticServer()
    private val client = EncryptedVaultClient(origin, openConnection = server::open, nowMillis = { 500 })
    private val repository = EncryptedVaultRepository(client, ownerId, { active }, key, nowMillis = { 500 })

    @Test
    fun crudTransmitsOnlyCiphertextAndClearsListAfterDelete() = runBlocking {
        assertEquals(VaultResult.Empty, finish(repository.list()))
        val id = UUID.randomUUID()
        val operation = repository.create(id, "Sentetik başlık", "Sentetik metin")
        val item = value(operation)
        assertEquals(id, item.id)
        assertEquals(VaultFailure.CONFLICT, failure(operation))
        assertEquals("Sentetik başlık", item.title)
        assertEquals("Sentetik metin", value(repository.detail(item.id)).text)
        assertEquals(item.id, value(repository.list()).single().id)
        val first = VaultEnvelope.decode(server.records.getValue(item.id.toString()).getString("content"))
        val updated = value(repository.update(item.id, item.title, "Güncel sentetik metin", item.revision))
        assertEquals("Güncel sentetik metin", updated.text)
        val second = VaultEnvelope.decode(server.records.getValue(item.id.toString()).getString("content"))
        assertFalse(first.nonce.contentEquals(second.nonce))
        assertFalse(first.wrappedKey.contentEquals(second.wrappedKey))
        assertEquals(VaultFailure.CONFLICT, failure(repository.update(item.id, item.title, item.text, item.revision)))
        assertEquals(VaultFailure.CONFLICT, failure(repository.delete(item.id, item.revision)))
        value(repository.delete(item.id, updated.revision))
        assertEquals(VaultResult.Empty, finish(repository.list()))
        assertEquals(VaultFailure.NOT_FOUND, failure(repository.detail(item.id)))
    }

    @Test
    fun handlesRejectedSessionOfflineTimeoutAndBadCiphertext() = runBlocking {
        server.error = 401
        assertEquals(VaultFailure.SESSION_REQUIRED, failure(repository.list()))
        server.error = 403
        assertEquals(VaultFailure.FORBIDDEN, failure(repository.list()))
        server.error = 0
        server.disconnected = true
        assertEquals(VaultFailure.TIMEOUT, failure(repository.list()))
        server.networkFailure = true
        assertEquals(VaultFailure.NETWORK, failure(repository.list()))
        server.disconnected = false
        server.networkFailure = false
        val item = value(repository.create(UUID.randomUUID(), "Sentetik başlık", "Sentetik metin"))
        val row = server.records.getValue(item.id.toString())
        val envelope = VaultEnvelope.decode(row.getString("content"))
        envelope.ciphertext[0] = (envelope.ciphertext[0].toInt() xor 1).toByte()
        row.put("content", envelope.encode())
        assertEquals(VaultFailure.CRYPTO, failure(repository.detail(item.id)))
        row.put("owner_user_id", UUID.randomUUID().toString())
        assertEquals(VaultFailure.INVALID_RESPONSE, failure(repository.detail(item.id)))
        assertEquals(VaultFailure.INVALID_TEXT, failure(repository.create(UUID.randomUUID(), "", "Sentetik metin")))
        assertEquals(VaultFailure.INVALID_TEXT, failure(repository.create(UUID.randomUUID(), "Başlık", "ş".repeat(40_000))))
    }

    @Test
    fun refusesExpiredForeignOrReplacedSession() = runBlocking {
        active = session(ownerId, origin, expires = 500)
        assertEquals(VaultFailure.SESSION_REQUIRED, failure(repository.list()))
        active = session(UUID.randomUUID(), origin)
        assertEquals(VaultFailure.SESSION_REQUIRED, failure(repository.list()))
        active = session(ownerId, "https://unexpected.example.invalid")
        assertEquals(VaultFailure.SESSION_REQUIRED, failure(repository.list()))
        assertEquals(0, server.requests)

        active = session(ownerId, origin)
        server.onResponse = { active = null }
        assertEquals(VaultFailure.SESSION_REQUIRED, failure(repository.list()))
    }

    private fun session(owner: UUID, url: String, expires: Long = 10_000) =
        BackendSession(bearer, "vault@example.invalid", expires, normalizeBackendOrigin(url), userId = owner)

    private suspend fun <T> finish(flow: Flow<VaultResult<T>>): VaultResult<T> = flow.toList().let {
        assertEquals(2, it.size)
        assertEquals(VaultResult.Loading, it[0])
        it[1]
    }

    private suspend fun <T> value(flow: Flow<VaultResult<T>>): T =
        (finish(flow) as VaultResult.Success<T>).value

    private suspend fun failure(flow: Flow<VaultResult<*>>): VaultFailure =
        (finish(flow) as VaultResult.Failure).reason

    private inner class SyntheticServer {
        val records = mutableMapOf<String, JSONObject>()
        var error = 0
        var disconnected = false
        var networkFailure = false
        var requests = 0
        var onResponse: () -> Unit = {}

        fun open(url: URL): HttpsURLConnection {
            requests++
            if (networkFailure) throw java.io.IOException()
            if (disconnected) throw SocketTimeoutException()
            assertEquals("vault.example.invalid", url.host)
            return object : HttpsURLConnection(url) {
                private val output = ByteArrayOutputStream()
                private var response = ""

                override fun getResponseCode(): Int {
                    assertTrue(getRequestProperty("Authorization") == "Bearer $bearer")
                    assertFalse(instanceFollowRedirects)
                    assertFalse(useCaches)
                    onResponse()
                    if (error != 0) return error
                    val id = url.path.removePrefix("/api/vault-items").removePrefix("/")
                    return when (requestMethod) {
                        "GET" -> {
                            response = if (id.isEmpty()) JSONArray(records.values.toList()).toString()
                            else (records[id] ?: return 404).toString()
                            200
                        }
                        "POST", "PUT" -> {
                            val raw = output.toString("UTF-8")
                            assertFalse(raw.contains("Sentetik"))
                            val body = JSONObject(raw)
                            assertEquals(setOf("content"), body.keys().asSequence().toSet())
                            val encrypted = VaultEnvelope.decode(body.getString("content"))
                            if (requestMethod == "PUT") {
                                assertEquals(id, encrypted.recordId.toString())
                                val old = records[id] ?: return 404
                                if (getRequestProperty("If-Match") != vaultRevision(old.getString("content"))) return 412
                            }
                            if (requestMethod == "POST" && records.containsKey(encrypted.recordId.toString())) return 409
                            val row = JSONObject().put("id", encrypted.recordId.toString())
                                .put("owner_user_id", ownerId.toString()).put("content", encrypted.encode())
                                .put("type", "encrypted_text").put("status", "active").put("title", "Encrypted text")
                            records[encrypted.recordId.toString()] = row
                            response = row.toString()
                            if (requestMethod == "POST") 201 else 200
                        }
                        "DELETE" -> {
                            val old = records[id] ?: return 404
                            if (getRequestProperty("If-Match") != vaultRevision(old.getString("content"))) return 412
                            records.remove(id)
                            204
                        }
                        else -> error("Unexpected method")
                    }
                }

                override fun getOutputStream() = output
                override fun getInputStream() = response.byteInputStream()
                override fun disconnect() = Unit
                override fun connect() = Unit
                override fun usingProxy() = false
                override fun getCipherSuite() = "TEST"
                override fun getLocalCertificates(): Array<Certificate>? = null
                override fun getServerCertificates(): Array<Certificate> = emptyArray()
            }
        }
    }
}
