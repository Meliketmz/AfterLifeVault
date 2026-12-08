package com.afterlifevault.app.data

import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.net.URI
import java.net.URL
import java.util.Locale
import java.util.UUID
import javax.net.ssl.HttpsURLConnection

internal class AccountHttpException(val statusCode: Int, val routeMissing: Boolean = false) : Exception()

internal class BackendSession(
    val token: String,
    val email: String,
    val expiresAtMillis: Long,
    val origin: URI,
    val name: String? = null,
    val userId: UUID? = null,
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

    suspend fun verifyPersonInvitation(invitationId: UUID, code: String) {
        post("/api/person-invitations/verify", 204, JSONObject().put("invitation_id", invitationId.toString()).put("code", code))
    }

    suspend fun submitActivityApproval(eventId: UUID, approvalId: UUID, code: String) {
        post("/api/activity-control/approve", 204, JSONObject().put("event_id", eventId.toString())
            .put("approval_id", approvalId.toString()).put("code", code))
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
        val user = response.getJSONObject("user")
        val emailAddress = user.getString("email")
        if (expiresIn !in 1..900 || token.isBlank() || emailAddress.isBlank() ||
            response.getString("token_type") != "bearer"
        ) {
            throw JSONException("Geçersiz oturum yanıtı.")
        }
        return BackendSession(
            token, emailAddress,
            startedAt + expiresIn * 1_000L, origin,
            user.optString("name").takeUnless { user.isNull("name") || it.isBlank() },
            parseBackendUserId(user),
        )
    }

    suspend fun checkSession(session: BackendSession): Unit = withContext(Dispatchers.IO) {
        require(session.origin == origin)
        val connection = connect("/api/recipients")
        try {
            connection.requestMethod = "GET"
            connection.useCaches = false
            connection.setRequestProperty("Authorization", "Bearer " + session.token)
            val statusCode = connection.responseCode
            if (statusCode != 200) throw AccountHttpException(statusCode)
        } finally {
            connection.disconnect()
        }
    }

    internal suspend fun peopleRequest(
        session: BackendSession, method: String, path: String, statuses: Set<Int>, body: JSONObject? = null,
        ifMatch: String? = null,
    ): Pair<Int, String> {
        if (!session.isActiveFor(origin, nowMillis())) throw AccountHttpException(401)
        return scopedRequest(method, path, statuses, body, "Bearer ${session.token}", ifMatch)
    }

    internal suspend fun scopedRequest(
        method: String, path: String, statuses: Set<Int>, body: JSONObject? = null, authorization: String? = null,
        ifMatch: String? = null,
    ): Pair<Int, String> = withContext(Dispatchers.IO) {
        val connection = connect(path)
        try {
            connection.requestMethod = method
            connection.useCaches = false
            if (authorization != null) connection.setRequestProperty("Authorization", authorization)
            if (ifMatch != null) connection.setRequestProperty("If-Match", ifMatch)
            if (body != null) {
                val bytes = body.toString().toByteArray(Charsets.UTF_8)
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                connection.setFixedLengthStreamingMode(bytes.size)
                connection.outputStream.use { it.write(bytes) }
            }
            val status = connection.responseCode
            if (status !in statuses) {
                val routeMissing = status == 404 && runCatching {
                    connection.errorStream?.bufferedReader(Charsets.UTF_8)?.use { reader ->
                        val buffer = CharArray(256)
                        val count = reader.read(buffer)
                        count > 0 && JSONObject(String(buffer, 0, count)).optString("detail") == "Not Found"
                    } == true
                }.getOrDefault(false)
                throw AccountHttpException(status, routeMissing)
            }
            val result = if (status == 204) "" else connection.inputStream.bufferedReader(Charsets.UTF_8).use { reader ->
                val text = StringBuilder()
                val buffer = CharArray(4096)
                var count = reader.read(buffer)
                while (count != -1) {
                    require(text.length + count <= 2 * 1024 * 1024)
                    text.append(buffer, 0, count)
                    count = reader.read(buffer)
                }
                text.toString()
            }
            status to result
        } finally {
            connection.disconnect()
        }
    }

    internal suspend fun rawRequest(
        method: String,
        path: String,
        statuses: Set<Int>,
        authorization: String,
        body: ByteArray? = null,
        session: BackendSession? = null,
        ifMatch: String? = null,
    ): ByteArray = withContext(Dispatchers.IO) {
        if (session != null && !session.isActiveFor(origin, nowMillis())) throw AccountHttpException(401)
        val connection = connect(path)
        try {
            connection.requestMethod = method
            connection.useCaches = false
            connection.setRequestProperty("Authorization", authorization)
            connection.setRequestProperty("Accept", "application/octet-stream")
            if (ifMatch != null) connection.setRequestProperty("If-Match", ifMatch)
            if (body != null) {
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/octet-stream")
                connection.setFixedLengthStreamingMode(body.size)
                connection.outputStream.use { it.write(body) }
            }
            val status = connection.responseCode
            if (status !in statuses) throw AccountHttpException(status)
            if (status == 204) return@withContext ByteArray(0)
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(8_192)
            connection.inputStream.use { input ->
                var total = 0
                while (true) {
                    val count = input.read(buffer)
                    if (count == -1) break
                    total += count
                    require(total <= MAX_RAW_RESPONSE_BYTES)
                    output.write(buffer, 0, count)
                }
            }
            output.toByteArray()
        } finally {
            connection.disconnect()
        }
    }

    private suspend fun post(path: String, expectedStatus: Int, payload: JSONObject): JSONObject =
        withContext(Dispatchers.IO) {
            val connection = connect(path)
            try {
                connection.requestMethod = "POST"
                connection.doOutput = true
                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                val body = payload.toString().toByteArray(Charsets.UTF_8)
                connection.setFixedLengthStreamingMode(body.size)
                connection.outputStream.use { it.write(body) }
                val statusCode = connection.responseCode
                if (statusCode != expectedStatus) throw AccountHttpException(statusCode)
                if (statusCode == 204) JSONObject()
                else connection.inputStream.bufferedReader(Charsets.UTF_8).use { JSONObject(it.readText()) }
            } finally {
                connection.disconnect()
            }
        }

    private fun connect(path: String) = openConnection(origin.resolve(path).toURL()).apply {
        connectTimeout = 5_000
        readTimeout = 15_000
        instanceFollowRedirects = false
        useCaches = false
        setRequestProperty("Accept", "application/json")
    }

    private companion object {
        const val AUTH = "/api/auth"
        val PROOF_PATTERN = Regex("^[A-Za-z0-9_-]{43}$")
        const val MAX_RAW_RESPONSE_BYTES = 262_172
    }
}

internal fun parseBackendUserId(user: JSONObject): UUID? =
    runCatching { UUID.fromString(user.optString("id")) }
        .getOrNull()?.takeIf { it.toString() == user.optString("id") }
