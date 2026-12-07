package com.afterlifevault.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.net.URI
import java.net.URL
import java.util.Locale
import javax.net.ssl.HttpsURLConnection

internal class AccountHttpException(val statusCode: Int) : Exception()

internal class BackendSession(
    val token: String,
    val email: String,
    val expiresAtMillis: Long,
    val origin: URI,
) {
    fun remainingMillis(now: Long = System.currentTimeMillis()): Long =
        if (expiresAtMillis <= now) 0 else expiresAtMillis - now

    fun isActiveFor(serverOrigin: URI, now: Long): Boolean =
        origin == serverOrigin && token.isNotBlank() && remainingMillis(now) > 0
}

internal fun normalizeBackendOrigin(baseUrl: String): URI {
    val uri = URI(baseUrl.trim())
    val host = uri.host
    require(uri.scheme.equals("https", ignoreCase = true) && host != null && uri.userInfo == null)
    require(uri.query == null && uri.fragment == null && uri.path in listOf("", "/"))
    require(uri.port == -1 || uri.port in 1..65535)

    val port = if (uri.port == 443) -1 else uri.port
    return URI("https", null, host.lowercase(Locale.ROOT), port, null, null, null)
}

internal class BackendAccountClient(
    baseUrl: String,
    private val openConnection: (URL) -> HttpsURLConnection = {
        it.openConnection() as HttpsURLConnection
    },
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    val origin = normalizeBackendOrigin(baseUrl)

    suspend fun requestCode(email: String) {
        post("$AUTH/email-verification/request", 202, JSONObject().put("email", email))
    }

    suspend fun confirmCode(email: String, code: String): String {
        val response = post(
            "$AUTH/email-verification/confirm", 200,
            JSONObject().put("email", email).put("code", code),
        )
        return response.getString("registration_proof").also {
            if (!PROOF_PATTERN.matches(it)) throw JSONException("Geçersiz kayıt kanıtı.")
        }
    }

    suspend fun register(name: String, email: String, password: String, proof: String) {
        post(
            "$AUTH/register", 201,
            JSONObject().put("name", name).put("email", email).put("password", password)
                .put("registration_proof", proof),
        )
    }

    suspend fun login(email: String, password: String): BackendSession {
        val startedAt = nowMillis()
        val response = post(
            "$AUTH/login", 200, JSONObject().put("email", email).put("password", password),
        )
        val expiresIn = response.getInt("expires_in")
        val token = response.getString("access_token")
        if (expiresIn !in 1..900 || token.isBlank() || response.getString("token_type") != "bearer") {
            throw JSONException("Geçersiz oturum yanıtı.")
        }
        return BackendSession(
            token, response.getJSONObject("user").getString("email"),
            startedAt + expiresIn * 1_000L, origin,
        )
    }

    private suspend fun post(path: String, expectedStatus: Int, payload: JSONObject): JSONObject =
        withContext(Dispatchers.IO) {
            val connection = openConnection(origin.resolve(path).toURL())
            try {
                connection.requestMethod = "POST"
                connection.connectTimeout = 5_000
                connection.readTimeout = 15_000
                connection.instanceFollowRedirects = false
                connection.useCaches = false
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.setRequestProperty("Accept", "application/json")
                val body = payload.toString().toByteArray(Charsets.UTF_8)
                connection.setFixedLengthStreamingMode(body.size)
                connection.outputStream.use { it.write(body) }
                val statusCode = connection.responseCode
                if (statusCode != expectedStatus) throw AccountHttpException(statusCode)
                connection.inputStream.bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }
            } finally {
                connection.disconnect()
            }
        }

    private companion object {
        const val AUTH = "/api/auth"
        val PROOF_PATTERN = Regex("^[A-Za-z0-9_-]{43}$")
    }
}
