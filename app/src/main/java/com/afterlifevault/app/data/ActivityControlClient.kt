package com.afterlifevault.app.data

import org.json.JSONException
import org.json.JSONObject
import java.time.Instant

internal enum class ActivityPhase(val wireValue: String, val label: String) {
    Unconfigured("unconfigured", "Kurulum bekliyor"),
    Scheduled("scheduled", "Aktiflik takibi açık"),
    Waiting("waiting", "Hatırlatma ve bekleme"),
    Approvals("approvals", "Vekil onayı bekleniyor"),
    Approved("approved", "Açılım onaylandı"),
}

internal data class ServerActivity(
    val intervalDays: Int,
    val waitingDays: Int,
    val lastActiveAt: Instant?,
    val nextCheckAt: Instant?,
    val reminderSentAt: Instant?,
    val waitUntil: Instant?,
    val phase: ActivityPhase,
    val approvedCount: Int,
    val verifiedCount: Int,
    val requiredApprovals: Int,
)

internal class ActivityControlClient(private val api: BackendAccountClient) {
    suspend fun load(session: BackendSession) = request(session, "GET", PATH)

    suspend fun save(session: BackendSession, interval: Int, waiting: Int) = request(
        session, "PUT", PATH, JSONObject().put("interval_days", interval).put("waiting_days", waiting),
    )

    suspend fun markActive(session: BackendSession) = request(session, "POST", "$PATH/active")

    private suspend fun request(
        session: BackendSession, method: String, path: String, body: JSONObject? = null,
    ): ServerActivity = decodeServerActivity(JSONObject(api.peopleRequest(session, method, path, setOf(200), body).second))

    private companion object {
        const val PATH = "/api/activity-control"
    }
}

internal fun decodeServerActivity(json: JSONObject): ServerActivity {
    fun timestamp(key: String) = if (json.isNull(key)) null else Instant.parse(json.getString(key))
    val phase = json.getString("phase")
    val decodedPhase = ActivityPhase.entries.firstOrNull { it.wireValue == phase }
        ?: throw JSONException("Bilinmeyen aktiflik durumu.")
    return ServerActivity(
        json.getInt("interval_days"), json.getInt("waiting_days"), timestamp("last_active_at"),
        timestamp("next_check_at"), timestamp("reminder_sent_at"), timestamp("wait_until"),
        decodedPhase, json.getInt("approved_count"),
        json.getInt("verified_contact_count"), json.getInt("required_approvals"),
    )
}
