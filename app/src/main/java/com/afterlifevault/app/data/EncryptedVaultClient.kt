package com.afterlifevault.app.data

import com.afterlifevault.app.security.VaultEnvelope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.URL
import java.util.UUID
import javax.net.ssl.HttpsURLConnection

internal class VaultHttpException(val status: Int) : IOException()

internal class EncryptedVaultClient(
    baseUrl: String,
    private val openConnection: (URL) -> HttpsURLConnection = { it.openConnection() as HttpsURLConnection },
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    val origin = normalizeBackendOrigin(baseUrl)

    suspend fun create(session: BackendSession, envelope: VaultEnvelope): VaultEnvelope =
        parseItem(JSONObject(request(session, "POST", COLLECTION, 201, envelope)), session, envelope.recordId)

    suspend fun list(session: BackendSession): List<VaultEnvelope> {
        val rows = JSONArray(request(session, "GET", COLLECTION, 200))
        return List(rows.length()) { parseItem(rows.getJSONObject(it), session) }
    }

    suspend fun get(session: BackendSession, id: UUID): VaultEnvelope =
        parseItem(JSONObject(request(session, "GET", "$COLLECTION/$id", 200)), session, id)

    suspend fun update(session: BackendSession, envelope: VaultEnvelope): VaultEnvelope =
        parseItem(
            JSONObject(request(session, "PUT", "$COLLECTION/${envelope.recordId}", 200, envelope)),
            session, envelope.recordId,
        )

    suspend fun delete(session: BackendSession, id: UUID) {
        request(session, "DELETE", "$COLLECTION/$id", 204)
    }

    private suspend fun request(
        session: BackendSession,
        method: String,
        path: String,
        expectedStatus: Int,
        envelope: VaultEnvelope? = null,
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
            if (envelope != null) {
                val body = JSONObject().put("content", envelope.encode()).toString().toByteArray(Charsets.UTF_8)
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
        require(row.getString("type") == "encrypted_text" && row.getString("status") == "active")
        return VaultEnvelope.decode(row.getString("content")).also {
            require(row.getString("id") == it.recordId.toString())
            require(expectedId == null || expectedId == it.recordId)
        }
    }

    private companion object {
        const val COLLECTION = "/api/vault-items"
        const val MAX_RESPONSE_CHARS = 8 * 1024 * 1024
    }
}
