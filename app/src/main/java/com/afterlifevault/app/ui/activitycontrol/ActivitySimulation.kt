package com.afterlifevault.app.ui.activitycontrol

import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.security.LocalMediaStore
import com.afterlifevault.app.ui.deadmansswitch.DeadMansSwitchPhase
import com.afterlifevault.app.ui.deadmansswitch.DeadMansSwitchState
import com.afterlifevault.app.ui.deadmansswitch.calculateDeadMansSwitchWaitingEndMillis
import com.afterlifevault.app.ui.deadmansswitch.refreshDeadMansSwitchState
import com.afterlifevault.app.ui.theme.VaultPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URI
import java.util.UUID

internal class ActivitySimulationStore(context: Context, origin: URI, owner: UUID) {
    private val storage = LocalMediaStore(context, origin, owner, "activity-simulation")

    fun load(): ActivityControlSettings {
        val bytes = storage.readBytes() ?: return ActivityControlSettings(lastActivityCheckMillis = System.currentTimeMillis())
        return try {
            val json = JSONObject(bytes.toString(Charsets.UTF_8))
            ActivityControlSettings(
                controlPeriodDays = json.getInt("interval"),
                waitingPeriodDays = json.getInt("wait"),
                reminderCount = json.getInt("reminders"),
                lastActivityCheckMillis = json.getLong("active"),
            )
        } finally { bytes.fill(0) }
    }

    fun save(settings: ActivityControlSettings) {
        val bytes = JSONObject().put("interval", settings.controlPeriodDays)
            .put("wait", settings.waitingPeriodDays).put("reminders", settings.reminderCount)
            .put("active", settings.lastActivityCheckMillis).toString().toByteArray()
        try { storage.saveBytes(bytes) } finally { bytes.fill(0) }
    }
}

internal data class ActivitySimulationRun(
    val settings: ActivityControlSettings,
    val now: Long = settings.lastActivityCheckMillis,
    val state: DeadMansSwitchState = DeadMansSwitchState(),
) {
    fun advance(): ActivitySimulationRun = when (state.phase) {
        DeadMansSwitchPhase.ACTIVE -> update(calculateNextActivityCheckMillis(settings))
        DeadMansSwitchPhase.REMINDER -> update(
            now, state.copy(remindersSent = state.remindersSent + 1),
        )
        DeadMansSwitchPhase.WAITING -> update(calculateDeadMansSwitchWaitingEndMillis(settings))
        else -> this
    }

    fun approve(verifiedFixture: String): ActivitySimulationRun {
        if (state.phase != DeadMansSwitchPhase.TRUSTEE_APPROVAL || verifiedFixture !in simulatedTrustees) return this
        return update(now, state.copy(approvedTrustedContactIds = state.approvedTrustedContactIds + verifiedFixture))
    }

    private fun update(time: Long, next: DeadMansSwitchState = state) =
        copy(now = time, state = refreshDeadMansSwitchState(settings, next, time))

    companion object {
        val simulatedTrustees = listOf("Demo Vekil A", "Demo Vekil B")
    }
}

@Composable
internal fun ActivitySimulation(session: BackendSession) {
    val context = LocalContext.current
    val store = remember(session) {
        session.userId?.let { ActivitySimulationStore(context, session.origin, it) }
    }
    var run by remember(store) { mutableStateOf<ActivitySimulationRun?>(null) }
    var error by remember(store) { mutableStateOf<String?>(null) }
    var notice by remember(store) { mutableStateOf<String?>(null) }
    var saving by remember(store) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(store) {
        val saved = withContext(Dispatchers.IO) { runCatching { store?.load() }.getOrNull() }
        if (saved != null) run = ActivitySimulationRun(saved)
        else error = "Yerel demo ayarları okunamadı."
    }
    fun persist(settings: ActivityControlSettings, message: String) {
        if (saving || store == null) return
        saving = true
        error = null
        notice = null
        scope.launch {
            try {
                val saved = withContext(Dispatchers.IO) { runCatching { store.save(settings) }.isSuccess }
                if (saved) {
                    run = ActivitySimulationRun(settings)
                    notice = message
                } else error = "Yerel demo kaydedilemedi."
            } finally {
                saving = false
            }
        }
    }

    SettingsCard("Demo / Simülasyon", "Bu cihazda çalışır. Sunucu durumu değişmez, e-posta gönderilmez.") {
        error?.let { Text(it, color = Color(0xFFFF8585)) }
        notice?.let { Text(it, color = VaultPrimary) }
        val current = run
        if (current != null) {
            val saved = current.settings
            var interval by remember(saved) { mutableStateOf(saved.controlPeriodDays) }
            var waiting by remember(saved) { mutableStateOf(saved.waitingPeriodDays) }
            var reminders by remember(saved) { mutableStateOf(saved.reminderCount) }
            StepperSetting("Kontrol aralığı", "$interval gün",
                { interval = previousOption(interval, CONTROL_PERIOD_OPTIONS) },
                { interval = nextOption(interval, CONTROL_PERIOD_OPTIONS) })
            StepperSetting("Bekleme süresi", "$waiting gün",
                { waiting = previousOption(waiting, WAITING_PERIOD_OPTIONS) },
                { waiting = nextOption(waiting, WAITING_PERIOD_OPTIONS) })
            val reminderOptions = listOf(0, 1, 2, 3)
            StepperSetting("Simüle edilen hatırlatmalar", reminders.toString(),
                { reminders = previousOption(reminders, reminderOptions) },
                { reminders = nextOption(reminders, reminderOptions) })
            Button(enabled = !saving, onClick = {
                persist(saved.copy(controlPeriodDays = interval, waitingPeriodDays = waiting, reminderCount = reminders),
                    "Demo ayarları bu cihazda kaydedildi.")
            }, modifier = Modifier.fillMaxWidth()) { Text("Demo Ayarlarını Kaydet") }
            ActivityDateRow("Son demo aktifliği", formatActivityControlDate(saved.lastActivityCheckMillis))
            ActivityDateRow("Sonraki demo kontrolü", formatActivityControlDate(calculateNextActivityCheckMillis(saved)))
            ActivityDateRow("Demo zamanı", formatActivityControlDate(current.now))
            Button(enabled = !saving, onClick = {
                persist(saved.copy(lastActivityCheckMillis = System.currentTimeMillis()),
                    "Demo aktifliği kaydedildi. Senaryo sıfırlandı.")
            }, modifier = Modifier.fillMaxWidth()) { Text("Şimdi Aktifim (Demo)") }
            ActivityDateRow("Demo durumu", when (current.state.phase) {
                DeadMansSwitchPhase.ACTIVE -> "Aktif"
                DeadMansSwitchPhase.REMINDER -> "Hatırlatma aşaması"
                DeadMansSwitchPhase.WAITING -> "Bekleme süresi"
                DeadMansSwitchPhase.TRUSTEE_APPROVAL -> "Vekil onayı bekleniyor"
                DeadMansSwitchPhase.RELEASED -> "İki demo onayı tamamlandı"
            })
            when (current.state.phase) {
                DeadMansSwitchPhase.TRUSTEE_APPROVAL -> {
                    ActivityDateRow("Simüle edilen onaylar", "${current.state.approvedTrustedContactIds.size}/2")
                    ActivitySimulationRun.simulatedTrustees.forEach { trustee ->
                        Button(enabled = !saving && trustee !in current.state.approvedTrustedContactIds,
                            onClick = { run = run?.approve(trustee) }, modifier = Modifier.fillMaxWidth()) {
                            Text("$trustee · doğrulanmış örnek onayı")
                        }
                    }
                }
                DeadMansSwitchPhase.RELEASED -> {
                    Text("Örnek sonuç · Alıcı yalnızca kendisine atanmış örnek emaneti görebilir.", color = VaultPrimary)
                    ActivityDateRow("Örnek mesaj A · atanmış", "Demo alıcısına gösterilir")
                    ActivityDateRow("Örnek mesaj B · atanmamış", "Demo alıcısına kapalı")
                    Text("Gerçek emanet veya erişim izni oluşturulmadı.", color = Color.White)
                }
                else -> {
                    if (current.state.phase == DeadMansSwitchPhase.REMINDER) {
                        ActivityDateRow("Simüle edilen hatırlatma", "${current.state.remindersSent}/${saved.reminderCount}")
                    }
                    Button(enabled = !saving, onClick = { run = run?.advance() }, modifier = Modifier.fillMaxWidth()) {
                        Text(when (current.state.phase) {
                            DeadMansSwitchPhase.ACTIVE -> "Demo zamanını kontrol sonuna ilerlet"
                            DeadMansSwitchPhase.REMINDER -> "Bir hatırlatma simüle et"
                            else -> "Demo zamanını bekleme sonuna ilerlet"
                        })
                    }
                }
            }
        }
    }
}
