package com.afterlifevault.app.ui.vault

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.afterlifevault.app.data.AccountHttpException
import com.afterlifevault.app.data.AssignedReleaseKey
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.data.RecipientReleaseClient
import com.afterlifevault.app.data.VaultHttpException
import com.afterlifevault.app.ui.theme.VaultOnBackground
import com.afterlifevault.app.ui.theme.VaultPrimary
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException
import java.security.GeneralSecurityException
import java.util.UUID
import javax.crypto.SecretKey

@Composable
internal fun OwnerReleasePanel(
    client: RecipientReleaseClient,
    item: UUID,
    session: BackendSession,
    ownerKey: SecretKey,
    onSessionExpired: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var rows by remember(item) { mutableStateOf<List<AssignedReleaseKey>?>(null) }
    var selected by remember(item) { mutableStateOf<AssignedReleaseKey?>(null) }
    var comparison by remember(item) { mutableStateOf("") }
    var busy by remember(item) { mutableStateOf(false) }
    var message by remember(item) { mutableStateOf<String?>(null) }

    suspend fun request(action: suspend () -> Unit) {
        busy = true
        message = null
        try {
            action()
        } catch (failure: AccountHttpException) {
            if (failure.statusCode == 401) onSessionExpired()
            message = when (failure.statusCode) {
                409 -> "Açık olay, emanet sürümü veya alıcı anahtarı nedeniyle zarf hazırlanamadı."
                404 -> "Alıcı ataması artık kullanılamıyor."
                else -> "Alıcı zarfı işlemi tamamlanamadı."
            }
        } catch (failure: VaultHttpException) {
            if (failure.status == 401) onSessionExpired()
            message = "Emanetin güncel şifreli zarfı alınamadı."
        } catch (_: IOException) {
            message = "Sunucuya bağlanılamadı."
        } catch (_: GeneralSecurityException) {
            message = "Alıcı anahtarı doğrulanamadı."
        } catch (_: IllegalArgumentException) {
            message = "Alıcı anahtarı doğrulanamadı."
        } catch (_: JSONException) {
            message = "Sunucudan geçersiz yanıt alındı."
        } finally {
            busy = false
        }
    }

    LaunchedEffect(item) { request { rows = client.ownerKeys(session, item) } }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Alıcı açılım zarfları", color = VaultPrimary)
        message?.let { Text(it, color = VaultOnBackground) }
        if (busy) Text("İşleniyor…", color = VaultOnBackground)
        if (rows?.isEmpty() == true) Text("Önce Vekiller ve Alıcılar bölümünde bu emaneti bir alıcıya ata.",
            color = VaultOnBackground)
        rows.orEmpty().forEach { recipient ->
            when {
                recipient.prepared -> Text(recipient.name + " · zarf hazır", color = VaultOnBackground)
                recipient.publicKey == null -> Text(recipient.name + " · cihaz doğrulaması bekleniyor", color = VaultOnBackground)
                else -> TextButton(enabled = !busy, onClick = { selected = recipient; comparison = "" }) {
                    Text(recipient.name + " için zarf hazırla")
                }
            }
        }
        val target = selected
        if (target != null) {
            Text("Alıcının ayrı bir güvenilir kanaldan verdiği SHA-256 parmak izini gir.", color = VaultOnBackground)
            OutlinedTextField(comparison, { comparison = it.trim().lowercase().take(64) },
                Modifier.fillMaxWidth().testTag("release-key-comparison"), enabled = !busy, singleLine = true,
                label = { Text("Alıcı parmak izi") })
            TextButton(enabled = !busy && comparison == target.fingerprint, onClick = {
                scope.launch {
                    request {
                        client.prepare(session, item, target, comparison, ownerKey)
                        selected = null
                        comparison = ""
                        rows = client.ownerKeys(session, item)
                        message = "Alıcı zarfı hazırlandı."
                    }
                }
            }) { Text("Alıcı zarfını kaydet") }
        }
        TextButton(enabled = !busy, onClick = { scope.launch { request { rows = client.ownerKeys(session, item) } } }) {
            Text("Alıcı anahtarlarını yenile")
        }
    }
}
