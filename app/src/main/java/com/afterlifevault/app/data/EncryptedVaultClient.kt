package com.afterlifevault.app.data

import com.afterlifevault.app.security.VaultEnvelope
import com.afterlifevault.app.security.RecoveryEnvelope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URL
import java.security.MessageDigest
import java.util.UUID
import javax.net.ssl.HttpsURLConnection

internal class VaultHttpException(val status: Int) : IOException()

internal class EncryptedVaultClient(
    baseUrl: String,
    private val openConnection: (URL) -> HttpsURLConnection = { it.openConnection() as HttpsURLConnection },
    private val nowMillis: () -> Long = System::currentTimeMillis,
) : VaultRecoveryApi {
    val origin = normalizeBackendOrigin(baseUrl)

    suspend fun create(session: BackendSession, envelope: VaultEnvelope): VaultEnvelope =
        parseItem(JSONObject(request(session, "POST", COLLECTION, 201, vaultBody(envelope))), session, envelope.recordId)

    suspend fun list(session: BackendSession): List<VaultEnvelope> {
        val rows = JSONArray(request(session, "GET", COLLECTION, 200))
        return List(rows.length()) { parseItem(rows.getJSONObject(it), session) }
    }

    suspend fun get(session: BackendSession, id: UUID): VaultEnvelope =
        parseItem(JSONObject(request(session, "GET", "$COLLECTION/$id", 200)), session, id)

    suspend fun update(session: BackendSession, envelope: VaultEnvelope, revision: String): VaultEnvelope =
        parseItem(
            JSONObject(request(session, "PUT", "$COLLECTION/${envelope.recordId}", 200, vaultBody(envelope), revision)),
            session, envelope.recordId,
        )

    suspend fun delete(session: BackendSession, id: UUID, revision: String) {
        request(session, "DELETE", "$COLLECTION/$id", 204, revision = revision)
    }

    override suspend fun recovery(session: BackendSession): RecoveryEnvelope? =
        parseRecovery(JSONObject(request(session, "GET", RECOVERY, 200)), session)

    override suspend fun createRecovery(session: BackendSession, envelope: RecoveryEnvelope): RecoveryEnvelope =
        requireNotNull(parseRecovery(
            JSONObject(request(session, "PUT", RECOVERY, 200, JSONObject().put("envelope", envelope.encode()))),
            session,
        ))

    private fun vaultBody(envelope: VaultEnvelope) = JSONObject().put("content", envelope.encode())

    private fun parseRecovery(row: JSONObject, session: BackendSession): RecoveryEnvelope? {
        require(row.getString("owner_user_id") == session.userId.toString())
        require(row.has("envelope"))
        return if (row.isNull("envelope")) null else RecoveryEnvelope.decode(row.getString("envelope"))
    }

    private suspend fun request(
        session: BackendSession,
        method: String,
        path: String,
        expectedStatus: Int,
        payload: JSONObject? = null,
        revision: String? = null,
    ): String = withContext(Dispatchers.IO) {
        if (session.userId == null || !session.isActiveFor(origin, nowMillis())) throw VaultHttpException(401)
        val connection = openConnection(origin.resolve(path).toURL())
        try {
            connection.requestMethod = method
            connection.connectTimeout = 5_000
            connection.readTimeout = 15_000
            connection.instanceFollowRedirects = false
            connection.useCaches = false
            connection.setRequestProperty("Authorization", "Bearer ${session.token}")
            if (revision != null) connection.setRequestProperty("If-Match", revision)
            if (payload != null) {
                val body = payload.toString().toByteArray(Charsets.UTF_8)
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.setFixedLengthStreamingMode(body.size)
                connection.outputStream.use { it.write(body) }
            }
            val status = connection.responseCode
            if (status != expectedStatus) throw VaultHttpException(status)
            if (status == 204) "" else connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val response = StringBuilder()
                val buffer = CharArray(4_096)
                var count = reader.read(buffer)
                while (count != -1) {
                    require(response.length + count <= MAX_RESPONSE_CHARS)
                    response.append(buffer, 0, count)
                    count = reader.read(buffer)
                }
                response.toString()
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseItem(row: JSONObject, session: BackendSession, expectedId: UUID? = null): VaultEnvelope {
        require(row.getString("owner_user_id") == session.userId.toString())
        require(row.getString("type") in setOf("encrypted_text", "encrypted_file") && row.getString("status") == "active")
        return VaultEnvelope.decode(row.getString("content")).also {
            require(row.getString("id") == it.recordId.toString())
            require(expectedId == null || expectedId == it.recordId)
        }
    }

    private companion object {
        const val COLLECTION = "/api/vault-items"
        const val RECOVERY = "/api/vault-recovery"
        const val MAX_RESPONSE_CHARS = 8 * 1024 * 1024
    }
}

internal fun vaultRevision(envelope: String): String =
    MessageDigest.getInstance("SHA-256").digest(envelope.toByteArray(Charsets.UTF_8))
        .joinToString(separator = "", prefix = "\"", postfix = "\"") { "%02x".format(it.toInt() and 255) }
