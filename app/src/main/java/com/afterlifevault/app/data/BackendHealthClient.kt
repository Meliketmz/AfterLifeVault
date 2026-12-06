package com.afterlifevault.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.SocketTimeoutException
import java.net.URI
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal sealed interface BackendHealthResult {
    data object Healthy : BackendHealthResult
    data object NotConfigured : BackendHealthResult
    data object Timeout : BackendHealthResult
    data object ConnectionError : BackendHealthResult
    data object UnexpectedResponse : BackendHealthResult
    data class HttpError(val statusCode: Int) : BackendHealthResult
}

internal class BackendHealthClient(
    baseUrl: String,
    private val openConnection: (URL) -> HttpsURLConnection = {
        it.openConnection() as HttpsURLConnection
    },
) {
    private val healthUrl = baseUrl.takeIf(String::isNotBlank)?.let {
        val uri = URI(it)
        require(uri.scheme == "https" && uri.host != null && uri.userInfo == null)
        uri.resolve("/health").toURL()
    }

    suspend fun check(): BackendHealthResult = withContext(Dispatchers.IO) {
        val url = healthUrl ?: return@withContext BackendHealthResult.NotConfigured
        try {
            val connection = openConnection(url)
            try {
                connection.requestMethod = "GET"
                connection.connectTimeout = 5_000
                connection.readTimeout = 5_000
                connection.instanceFollowRedirects = false
                connection.setRequestProperty("Accept", "application/json")

                val statusCode = connection.responseCode
                if (statusCode != HttpURLConnection.HTTP_OK) {
                    return@withContext BackendHealthResult.HttpError(statusCode)
                }
                val payload = connection.inputStream.bufferedReader().use { JSONObject(it.readText()) }
                if (payload.optString("status") == "ok") {
                    BackendHealthResult.Healthy
                } else {
                    BackendHealthResult.UnexpectedResponse
                }
            } finally {
                connection.disconnect()
            }
        } catch (_: SocketTimeoutException) {
            BackendHealthResult.Timeout
        } catch (_: IOException) {
            BackendHealthResult.ConnectionError
        } catch (_: JSONException) {
            BackendHealthResult.UnexpectedResponse
        }
    }
}
