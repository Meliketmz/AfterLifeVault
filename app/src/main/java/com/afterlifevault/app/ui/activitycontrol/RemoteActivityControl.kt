package com.afterlifevault.app.ui.activitycontrol

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.BuildConfig
import com.afterlifevault.app.data.AccountHttpException
import com.afterlifevault.app.data.ActivityControlClient
import com.afterlifevault.app.data.ActivityPhase
import com.afterlifevault.app.data.BackendAccountClient
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.data.ServerActivity
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.login.RemoteAccountViewModel
import com.afterlifevault.app.ui.theme.VaultPrimary
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException
import java.net.SocketTimeoutException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException

private val activityDate = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")

@Composable
internal fun RemoteActivityControl(account: RemoteAccountViewModel, onBack: () -> Unit) {
    val client = remember { ActivityControlClient(BackendAccountClient(BuildConfig.API_BASE_URL)) }
    val session = account.activeVaultSession()
    val scope = rememberCoroutineScope()
    var activity by remember(session) { mutableStateOf<ServerActivity?>(null) }
    var busy by remember(session) { mutableStateOf(false) }
    var error by remember(session) { mutableStateOf<String?>(null) }
    var notice by remember(session) { mutableStateOf<String?>(null) }

    var unsupported by remember(session) { mutableStateOf(false) }

    fun run(message: String? = null, probe: Boolean = false, request: suspend (BackendSession) -> ServerActivity) {
        if (busy || session == null || account.activeVaultSession() !== session) return
        busy = true
        error = null
        notice = null
        scope.launch {
            try {
                val updated = request(session)
                if (account.activeVaultSession() === session) {
                    unsupported = false
                    activity = updated
                    notice = message
                }
            } catch (failure: AccountHttpException) {
                if (failure.statusCode == 401) account.invalidateVaultSession(session)
                if (failure.statusCode == 404 && probe && account.activeVaultSession() === session) {
                    unsupported = true
                    activity = null
                }
                error = when (failure.statusCode) {
                    401 -> "Oturum sona erdi. Yeniden giriş yap."
                    403 -> "Bu işleme erişim izni yok."
                    404 -> if (probe) "Sunucu bu aktiflik yolunu desteklemiyor. Yerel demo kullanılabilir."
                        else "İşlem sunucuda bulunamadı. Sunucu durumu güncellenmedi."
                    409 -> "Önce aktiflik ayarlarını kaydet."
                    else -> "Sunucu işlemi tamamlayamadı."
                }
            } catch (_: SocketTimeoutException) {
                error = "Bağlantı zaman aşımına uğradı."
            } catch (_: IOException) {
                error = "Sunucuya bağlanılamadı. Yeniden dene."
            } catch (_: JSONException) {
                error = "Sunucu yanıtı okunamadı."
            } catch (_: DateTimeParseException) {
                error = "Sunucu zamanı okunamadı."
            } finally {
                busy = false
            }
        }
    }

    LaunchedEffect(session) { run(probe = true, request = client::load) }
    AppBackground {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri", tint = VaultPrimary)
                }
                Text("Aktiflik Kontrolü", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            if (busy) CircularProgressIndicator(color = VaultPrimary)
            error?.let { Text(it, color = Color(0xFFFF8585)) }
            notice?.let { Text(it, color = VaultPrimary) }
            if (unsupported && session != null && account.activeVaultSession() === session) {
                ActivitySimulation(session)
            }
            val current = activity
            if (current != null) {
                SettingsCard(current.phase.label, "Sunucu hesabı") {
                    ActivityDateRow("Son aktiflik", activityDate(current.lastActiveAt))
                    ActivityDateRow("Sonraki kontrol", activityDate(current.nextCheckAt))
                    ActivityDateRow("Hatırlatma", activityDate(current.reminderSentAt))
                    ActivityDateRow("Bekleme sonu", activityDate(current.waitUntil))
                    ActivityDateRow("Vekil onayı", "${current.approvedCount}/${current.requiredApprovals}")
                    ActivityDateRow("Uygun doğrulanmış vekiller", current.verifiedCount.toString())
                    if (current.phase == ActivityPhase.Approved) {
                        Text("Emanet erişimi henüz açılmadı.", color = VaultPrimary)
                    }
                    Button(
                        onClick = { run("Aktiflik doğrulandı.", request = client::markActive) },
                        enabled = !busy && current.phase != ActivityPhase.Unconfigured,
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    ) { Text("Şimdi Aktifim") }
                }
                ServerActivitySettings(current, busy) { interval, waiting ->
                    run("Aktiflik ayarları kaydedildi.") { client.save(it, interval, waiting) }
                }
            }
            TextButton(onClick = { run(probe = true, request = client::load) }, enabled = !busy) { Text("Yenile") }
        }
    }
}

@Composable
private fun ServerActivitySettings(activity: ServerActivity, busy: Boolean, onSave: (Int, Int) -> Unit) {
    var interval by remember(activity.intervalDays) { mutableStateOf(activity.intervalDays) }
    var waiting by remember(activity.waitingDays) { mutableStateOf(activity.waitingDays) }
    SettingsCard("Kontrol ayarları", "Bekleme süresi e-posta hatırlatması gönderilince başlar.") {
        StepperSetting("Kontrol aralığı", "$interval gün",
            { interval = previousOption(interval, CONTROL_PERIOD_OPTIONS) },
            { interval = nextOption(interval, CONTROL_PERIOD_OPTIONS) })
        StepperSetting("Bekleme süresi", "$waiting gün",
            { waiting = previousOption(waiting, WAITING_PERIOD_OPTIONS) },
            { waiting = nextOption(waiting, WAITING_PERIOD_OPTIONS) })
        Button(onClick = { onSave(interval, waiting) }, enabled = !busy, modifier = Modifier.fillMaxWidth()) {
            Text("Ayarları Kaydet")
        }
    }
}

private fun activityDate(moment: Instant?): String =
    moment?.atZone(ZoneId.systemDefault())?.format(activityDate) ?: "—"
