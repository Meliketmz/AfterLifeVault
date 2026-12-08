package com.afterlifevault.app.ui.login

import android.app.Activity
import android.content.ContextWrapper
import android.os.SystemClock
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.afterlifevault.app.data.AccountHttpException
import com.afterlifevault.app.data.OpenedRecipientFile
import com.afterlifevault.app.data.OpenedRecipientItem
import com.afterlifevault.app.data.OpenedRecipientText
import com.afterlifevault.app.data.RecipientGrant
import com.afterlifevault.app.data.RecipientReleaseClient
import com.afterlifevault.app.data.ReleaseChallenge
import com.afterlifevault.app.security.RecipientDeviceKey
import com.afterlifevault.app.security.RecipientDeviceKeys
import com.afterlifevault.app.security.releaseFingerprint
import com.afterlifevault.app.ui.theme.VaultOnBackground
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.vault.VaultFileOpener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONException
import java.io.IOException
import java.io.File
import java.security.GeneralSecurityException
import java.security.ProviderException
import java.util.UUID

@Composable
internal fun RecipientReleaseScreen(client: RecipientReleaseClient, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val view = LocalView.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var invitation by remember { mutableStateOf("") }
    var challenge by remember { mutableStateOf<ReleaseChallenge?>(null) }
    var device by remember { mutableStateOf<RecipientDeviceKey?>(null) }
    var code by remember { mutableStateOf("") }
    var grant by remember { mutableStateOf<RecipientGrant?>(null) }
    var list by remember { mutableStateOf<List<UUID>?>(null) }
    var detail by remember { mutableStateOf<OpenedRecipientItem?>(null) }
    var openedTempFile by remember { mutableStateOf<File?>(null) }
    var fingerprint by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var task by remember { mutableStateOf<Job?>(null) }
    var busy by remember { mutableStateOf(false) }

    fun clearContent() {
        openedTempFile?.delete()
        openedTempFile = null
        grant = null
        list = null
        detail = null
        device = null
        challenge = null
        code = ""
    }

    DisposableEffect(lifecycle, context, view) {
        val window = generateSequence(context) { (it as? ContextWrapper)?.baseContext }
            .filterIsInstance<Activity>().firstOrNull()?.window
        val secure = (window?.attributes?.flags?.and(WindowManager.LayoutParams.FLAG_SECURE) ?: 0) != 0
        val autofill = view.importantForAutofill
        view.importantForAutofill = android.view.View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        val capture = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) view.importantForContentCapture else null
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
            view.importantForContentCapture = android.view.View.IMPORTANT_FOR_CONTENT_CAPTURE_NO_EXCLUDE_DESCENDANTS
        }
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                task?.cancel()
                val file = openedTempFile
                if (file == null) {
                    clearContent()
                } else {
                    grant = null
                    list = null
                    detail = null
                    device = null
                    challenge = null
                    code = ""
                }
            } else if (event == Lifecycle.Event.ON_START) {
                openedTempFile?.delete()
                openedTempFile = null
                if (detail is OpenedRecipientFile) detail = null
            }
        }
        lifecycle.addObserver(observer)
        onDispose {
            task?.cancel()
            lifecycle.removeObserver(observer)
            if (!secure) window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            view.importantForAutofill = autofill
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R && capture != null) view.importantForContentCapture = capture
        }
    }
    LaunchedEffect(grant) {
        val active = grant ?: return@LaunchedEffect
        delay((active.deadlineMillis - SystemClock.elapsedRealtime()).coerceAtLeast(0))
        if (grant === active) {
            task?.cancel()
            clearContent()
            error = "Alıcı oturumunun süresi doldu. Yeni kod iste."
        }
    }
    LaunchedEffect(openedTempFile) {
        val file = openedTempFile ?: return@LaunchedEffect
        delay(10 * 60 * 1000L)
        if (openedTempFile == file) {
            file.delete()
            openedTempFile = null
            detail = null
        }
    }

    fun run(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = null
        task = scope.launch {
            try {
                action()
            } catch (failure: AccountHttpException) {
                if (grant != null && failure.statusCode in listOf(401, 403)) clearContent()
                error = when (failure.statusCode) {
                    400 -> "Kod geçersiz, süresi dolmuş veya kullanılmış."
                    401, 403 -> "Alıcı açılım yetkisi bulunamadı veya sona erdi."
                    404 -> "Bu davet veya emanet artık kullanılamıyor."
                    409 -> "Erişim kayıtlı cihaz gerektiriyor. Başka cihaz mevcut anahtarı geri getiremez."
                    429 -> "Yeni kod istemeden önce bir dakika bekle."
                    503 -> "E-posta gönderilemedi. Daha sonra yeniden dene."
                    else -> "Alıcı işlemi tamamlanamadı."
                }
            } catch (_: IOException) {
                error = "Sunucuya bağlanılamadı."
            } catch (_: GeneralSecurityException) {
                error = "Cihaz anahtarı veya emanet doğrulanamadı."
            } catch (_: ProviderException) {
                error = "Cihazın güvenli anahtar deposu kullanılamadı."
            } catch (_: IllegalArgumentException) {
                error = "Emanet veya cihaz anahtarı doğrulanamadı."
            } catch (_: JSONException) {
                error = "Sunucudan geçersiz yanıt alındı."
            } finally {
                busy = false
            }
        }
    }

    val back = {
        val opened = detail
        if (opened is OpenedRecipientFile) {
            opened.temporaryFile.delete()
            openedTempFile = null
        }
        if (opened != null) detail = null else onBack()
    }
    BackHandler(onBack = back)
    CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().imePadding().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(onClick = back) { Text("Geri", color = VaultPrimary) }
            Text("Alıcı Açılımı", color = VaultPrimary)
            error?.let { Text(it, color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
            val opened = detail
            val active = grant
            val pending = challenge
            if (opened is OpenedRecipientText) {
                Text(opened.title, color = VaultPrimary)
                Text(opened.text, color = VaultOnBackground)
                Text("Daha önce görülmüş içerik geri alınamaz.", color = VaultOnBackground)
            } else if (opened is OpenedRecipientFile) {
                Text(opened.metadata.title, color = VaultPrimary)
                Text("${opened.metadata.fileName} · ${opened.metadata.mimeType} · " +
                    formatReleaseFileSize(opened.metadata.sizeBytes), color = VaultOnBackground)
                TextButton(enabled = !busy, onClick = {
                    VaultFileOpener.openAndScheduleCleanup(context, opened.temporaryFile, opened.metadata)
                        ?.let { error = it }
                }) { Text("Dosyayı güvenli biçimde aç") }
                Text("Açılmış geçici dosya en geç 10 dakika içinde silinir.", color = VaultOnBackground)
                TextButton(enabled = !busy, onClick = back) { Text("Dosyayı kapat") }
            } else if (active != null) {
                val inventory = list
                if (inventory?.isEmpty() == true) Text("Açılabilir emanet yok.", color = VaultOnBackground)
                inventory.orEmpty().forEach { item ->
                    TextButton(enabled = !busy, onClick = {
                        val key = device ?: return@TextButton
                        run {
                            val result = client.open(active, item, key.private, releaseFingerprint(key.public), context.cacheDir)
                            if (grant === active) {
                                detail = result
                                if (result is OpenedRecipientFile) openedTempFile = result.temporaryFile
                                else openedTempFile = null
                            } else if (result is OpenedRecipientFile) result.temporaryFile.delete()
                        }
                    }) { Text("Emanet " + item.toString().take(8)) }
                }
                TextButton(enabled = !busy, onClick = { run { list = client.list(active) } }) { Text("Listeyi yenile") }
                TextButton(enabled = !busy, onClick = { clearContent() }) { Text("Alıcı oturumunu kapat") }
            } else {
                fingerprint?.let {
                    Text("Cihaz anahtarı parmak izi\n$it", color = VaultOnBackground, modifier = Modifier.testTag("release-fingerprint"))
                    Text("Parmak izini emanet sahibiyle ayrı bir güvenilir kanaldan karşılaştır.", color = VaultOnBackground)
                    Text("Bu doğrulamada açılabilir bir olay bulunmadı.", color = VaultOnBackground)
                }
                Text("Yalnızca kayıtlı cihaz erişebilir. Uygulama silinir veya cihaz kaybolursa anahtar bu sürümde kurtarılamaz.",
                    color = VaultOnBackground)
                OutlinedTextField(invitation, { invitation = it.take(40) }, Modifier.fillMaxWidth().testTag("release-invitation"),
                    label = { Text("Doğrulanmış alıcı davet kimliği") }, enabled = !busy && pending == null, singleLine = true)
                if (pending == null) {
                    val id = runCatching { UUID.fromString(invitation.trim()) }.getOrNull()
                        ?.takeIf { it.toString().equals(invitation.trim(), ignoreCase = true) }
                    Button(enabled = id != null && !busy, onClick = {
                        val expected = id ?: return@Button
                        run {
                            fingerprint = null
                            val key = withContext(Dispatchers.IO) { RecipientDeviceKeys.loadOrCreate(client.origin, expected) }
                            challenge = client.challenge(expected, key.public)
                            device = key
                        }
                    }) { Text("Alıcı kodu iste") }
                } else {
                    OutlinedTextField(code, { code = it.filter { char -> char in '0'..'9' }.take(12) },
                        Modifier.fillMaxWidth().testTag("release-email-code"), enabled = !busy, singleLine = true,
                        label = { Text("12 haneli alıcı kodu") }, visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword))
                    Button(enabled = !busy && code.length == 12, onClick = {
                        val key = device ?: return@Button
                        run {
                            val result = client.authorize(pending, code, key.private)
                            require(result.fingerprint == releaseFingerprint(key.public))
                            fingerprint = result.fingerprint
                            code = ""
                            challenge = null
                            grant = result.grant
                            result.grant?.let { list = client.list(it) }
                        }
                    }) { Text("Alıcıyı doğrula") }
                    TextButton(enabled = !busy, onClick = { clearContent() }) { Text("Yeni kod iste") }
                }
            }
            if (busy) Text("İşleniyor…", color = VaultOnBackground)
        }
    }
}

private fun formatReleaseFileSize(sizeBytes: Long): String =
    if (sizeBytes >= 1024L * 1024L) {
        "%.1f MiB".format(sizeBytes / (1024.0 * 1024.0))
    } else {
        "%.0f KiB".format(sizeBytes / 1024.0)
    }
