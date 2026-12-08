package com.afterlifevault.app.ui.vault

import android.content.Intent
import android.content.ContextWrapper
import android.net.Uri
import android.os.Build
import android.view.View
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.LocalSaveableStateRegistry
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.afterlifevault.app.BuildConfig
import com.afterlifevault.app.data.EncryptedVaultClient
import com.afterlifevault.app.data.BackendAccountClient
import com.afterlifevault.app.data.AccountHttpException
import com.afterlifevault.app.data.RecipientReleaseClient
import com.afterlifevault.app.data.VaultFileClient
import android.os.SystemClock
import com.afterlifevault.app.data.EncryptedVaultRepository
import com.afterlifevault.app.data.RecoveryCodeRejected
import com.afterlifevault.app.data.RecoveryEnvelopeChanged
import com.afterlifevault.app.data.VaultCacheUnavailable
import com.afterlifevault.app.data.VaultFailure
import com.afterlifevault.app.data.VaultHttpException
import com.afterlifevault.app.data.VaultRecoveryManager
import com.afterlifevault.app.data.VaultResult
import com.afterlifevault.app.data.VaultText
import com.afterlifevault.app.data.VaultTextSummary
import com.afterlifevault.app.data.VaultUnlockState
import com.afterlifevault.app.security.AndroidVaultKeyCache
import com.afterlifevault.app.security.MAX_VAULT_TEXT_BYTES
import com.afterlifevault.app.ui.documents.tryPersistDocumentReadPermission
import com.afterlifevault.app.security.VaultRecoverySetup
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.components.VaultEmptyState
import com.afterlifevault.app.ui.login.RemoteAccountViewModel
import com.afterlifevault.app.ui.theme.VaultOnBackground
import com.afterlifevault.app.ui.theme.VaultPrimary
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException
import java.io.FileOutputStream
import java.net.SocketTimeoutException
import java.security.GeneralSecurityException
import java.security.ProviderException
import java.util.UUID

@Composable
internal fun RemoteTextVaultScreen(
    account: RemoteAccountViewModel,
    startCreating: Boolean,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val hostView = LocalView.current
    val activity = remember(context) {
        generateSequence(context) { (it as? ContextWrapper)?.baseContext }
            .filterIsInstance<ComponentActivity>().firstOrNull()
    }
    val openedSession = remember(account) { account.activeVaultSession() }
    val client = remember { EncryptedVaultClient(BuildConfig.API_BASE_URL) }
    val releaseClient = remember {
        RecipientReleaseClient(BackendAccountClient(BuildConfig.API_BASE_URL), client, SystemClock::elapsedRealtime)
    }
    val fileClient = remember { VaultFileClient(BackendAccountClient(BuildConfig.API_BASE_URL), client) }
    val recovery = remember(account, context) {
        VaultRecoveryManager(client, AndroidVaultKeyCache(context), account::activeVaultSession)
    }
    val coroutineScope = rememberCoroutineScope()
    var active by remember { mutableStateOf(true) }
    var epoch by remember { mutableIntStateOf(0) }
    var task by remember { mutableStateOf<Job?>(null) }
    var busy by remember { mutableStateOf(false) }
    var failure by remember { mutableStateOf<String?>(null) }
    var unlock by remember { mutableStateOf<VaultUnlockState?>(null) }
    var repository by remember { mutableStateOf<EncryptedVaultRepository?>(null) }
    var setup by remember { mutableStateOf<VaultRecoverySetup?>(null) }
    var confirmSetup by remember { mutableStateOf(false) }
    var code by remember { mutableStateOf("") }
    var items by remember { mutableStateOf<List<VaultTextSummary>?>(null) }
    var detail by remember { mutableStateOf<VaultText?>(null) }
    var edit by remember { mutableStateOf<TextEdit?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var openEditorAfterUnlock by remember { mutableStateOf(startCreating) }
    var fileDraft by remember { mutableStateOf<VaultFileSelection?>(null) }
    var replacingFile by remember { mutableStateOf<VaultText?>(null) }
    var fileTitle by remember { mutableStateOf("") }
    var fileSelectionError by remember { mutableStateOf<String?>(null) }
    var filePickerOpen by remember { mutableStateOf(false) }

    val filePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        filePickerOpen = false
        if (uri == null) {
            replacingFile = null
        } else {
            val result = validateVaultFileSelection(context.contentResolver, uri)
            val selection = result.selection
            if (selection == null) {
                fileSelectionError = result.error
                replacingFile = null
            } else {
                fileDraft = selection
                fileTitle = replacingFile?.title ?: selection.fileName.substringBeforeLast('.', selection.fileName)
                fileSelectionError = null
            }
        }
    }

    fun clearFileDraft() {
        val selected = fileDraft
        if (selected?.persistedPermission == true) {
            runCatching {
                context.contentResolver.releasePersistableUriPermission(
                    selected.uri, Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
        }
        fileDraft = null
        replacingFile = null
        fileTitle = ""
    }

    fun launchFilePicker(target: VaultText? = null) {
        replacingFile = target
        fileSelectionError = null
        filePickerOpen = true
        filePickerLauncher.launch(arrayOf(
            "application/pdf", "image/jpeg", "image/png", "image/webp", "video/mp4",
        ))
    }

    fun forgetSensitiveState() {
        unlock = null
        repository = null
        setup = null
        confirmSetup = false
        code = ""
        items = null
        detail = null
        edit = null
        confirmDelete = false
        failure = null
        clearFileDraft()
    }

    DisposableEffect(activity, hostView) {
        val window = activity?.window
        val wasSecure = (window?.attributes?.flags?.and(WindowManager.LayoutParams.FLAG_SECURE) ?: 0) != 0
        window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        val oldAutofill = hostView.importantForAutofill
        hostView.importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS
        val oldContentCapture = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            hostView.importantForContentCapture.also {
                hostView.importantForContentCapture = View.IMPORTANT_FOR_CONTENT_CAPTURE_NO_EXCLUDE_DESCENDANTS
            }
        } else null
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    active = false
                    epoch++
                    task?.cancel()
                    busy = false
                    if (!filePickerOpen) forgetSensitiveState()
                }
                Lifecycle.Event.ON_START -> active = true
                else -> Unit
            }
        }
        activity?.lifecycle?.addObserver(observer)
        onDispose {
            activity?.lifecycle?.removeObserver(observer)
            task?.cancel()
            if (!wasSecure) window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            hostView.importantForAutofill = oldAutofill
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && oldContentCapture != null) {
                hostView.importantForContentCapture = oldContentCapture
            }
        }
    }

    fun runTask(action: suspend () -> Unit) {
        if (busy || !active) return
        val started = epoch
        busy = true
        failure = null
        task = coroutineScope.launch {
            try {
                action()
            } catch (error: VaultActionFailure) {
                if (error.reason == VaultFailure.SESSION_REQUIRED) account.invalidateVaultSession(openedSession)
                else failure = error.reason.message()
            } catch (error: VaultHttpException) {
                if (error.status == 401) account.invalidateVaultSession(openedSession)
                else failure = when (error.status) {
                    403 -> "Şifreli kasa bu sunucuda kapalı."
                    404, 503 -> "Sunucunun kurtarma API’si veya şeması henüz hazır değil."
                    409 -> "Başka bir kurulum tamamlanmış. Kasayı yeniden açıp mevcut kurtarma anahtarını kullan."
                    else -> "Sunucu işlemi tamamlayamadı."
                }
            } catch (error: AccountHttpException) {
                if (error.statusCode == 401) account.invalidateVaultSession(openedSession)
                failure = when (error.statusCode) {
                    403 -> "Şifreli dosya işlemi bu sunucuda kapalı."
                    404 -> "Dosya emaneti bulunamadı."
                    409 -> "Güncellemeden önce alıcı atamalarını kaldır veya emanet sürümünü yenile."
                    412 -> "Dosya emaneti değişti. Listeyi yenileyip yeniden dene."
                    413 -> "Dosya boyutu desteklenen sınırı aşıyor."
                    422 -> "Dosya veya şifreli parça doğrulanamadı."
                    else -> "Dosya işlemi tamamlanamadı."
                }
            } catch (_: RecoveryCodeRejected) {
                code = ""
                failure = "Kurtarma anahtarı doğrulanamadı."
            } catch (_: RecoveryEnvelopeChanged) {
                failure = "Kurtarma kaydı değişti. Kasayı yeniden aç."
            } catch (_: SocketTimeoutException) {
                failure = "Bağlantı zaman aşımına uğradı."
            } catch (_: IOException) {
                failure = "Bağlantı kurulamadı. Yeniden dene."
            } catch (_: VaultCacheUnavailable) {
                failure = "Anahtar cihazda güvenli biçimde saklanamadı. Kurtarma kopyanı sakla ve yeniden dene."
            } catch (_: GeneralSecurityException) {
                failure = "Kriptografik işlem tamamlanamadı."
            } catch (_: ProviderException) {
                failure = "Cihazın güvenli anahtar deposu kullanılamadı."
            } catch (_: JSONException) {
                failure = "Sunucudan geçersiz yanıt alındı."
            } catch (_: IllegalArgumentException) {
                failure = "Sunucudan geçersiz şifreli veri alındı."
            } finally {
                if (epoch == started) busy = false
            }
        }
    }

    suspend fun loadItems(repo: EncryptedVaultRepository) {
        items = repo.list().result().orEmpty()
    }

    suspend fun open(state: VaultUnlockState) {
        unlock = state
        if (state is VaultUnlockState.Unlocked) {
            val repo = EncryptedVaultRepository(client, state.ownerId, account::activeVaultSession, state.key)
            repository = repo
            if (openEditorAfterUnlock) {
                edit = TextEdit.new()
                openEditorAfterUnlock = false
            }
            loadItems(repo)
        }
    }

    LaunchedEffect(active) {
        if (active) runTask { open(recovery.inspect()) }
    }

    val back: () -> Unit = {
        when {
            edit != null && !busy -> {
                edit = null
                failure = null
            }
            detail != null && !busy -> {
                detail = null
                failure = null
            }
            setup != null && !busy -> {
                setup = null
                confirmSetup = false
                code = ""
                failure = null
            }
            else -> onBack()
        }
    }
    BackHandler(onBack = back)

    SensitiveVaultContent {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().imePadding()
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(onClick = back) { Text("Geri dön", color = VaultPrimary) }
            Text("Şifreli metin kasası", color = VaultOnBackground, style = MaterialTheme.typography.headlineSmall)
            if (busy) CircularProgressIndicator()
            failure?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            fileSelectionError?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            val draft = setup
            val repo = repository
            val editing = edit
            val selected = detail
            when {
                draft != null -> {
                    Text(
                        "Bu anahtarı çevrimdışı ve güvenli bir yerde sakla. Kaybedersen sunucu emanetlerini açamaz.",
                        color = VaultOnBackground,
                    )
                    if (!confirmSetup) {
                        Text(draft.code, color = VaultPrimary, style = MaterialTheme.typography.titleMedium)
                        Button(onClick = { confirmSetup = true }) { Text("Anahtarı sakladım") }
                    } else {
                        RecoveryCodeField(code, { code = it.take(64) }, !busy)
                        Button(
                            enabled = !busy && code.isNotBlank(),
                            onClick = {
                                runTask {
                                    val state = recovery.finishSetup(draft, code)
                                    setup = null
                                    confirmSetup = false
                                    code = ""
                                    open(state)
                                }
                            },
                        ) { Text("Anahtarı doğrula ve kasayı kur") }
                        if (failure != null) {
                            TextButton(
                                enabled = !busy,
                                onClick = {
                                    setup = null
                                    confirmSetup = false
                                    code = ""
                                    runTask { open(recovery.inspect()) }
                                },
                            ) { Text("Kurtarma durumunu yeniden kontrol et") }
                        }
                    }
                }
                unlock == VaultUnlockState.NotConfigured -> {
                    Text("Bu hesap için ayrı bir kurtarma anahtarı oluşturulacak.", color = VaultOnBackground)
                    Button(enabled = !busy, onClick = { runTask { setup = recovery.startSetup() } }) {
                        Text("Kurtarma anahtarını oluştur")
                    }
                }
                unlock == VaultUnlockState.NeedsRecovery -> {
                    Text("Yeni cihazda kasayı açmak için sakladığın anahtarı gir.", color = VaultOnBackground)
                    RecoveryCodeField(code, { code = it.take(64) }, !busy)
                    Button(
                        enabled = !busy && code.isNotBlank(),
                        onClick = {
                            runTask {
                                val state = recovery.recover(code)
                                code = ""
                                open(state)
                            }
                        },
                    ) { Text("Kasayı kurtar") }
                }
                repo != null && editing != null -> {
                    OutlinedTextField(
                        editing.title, { edit = edit?.withTitle(it.take(255)) }, Modifier.fillMaxWidth().testTag("vault-title"),
                        enabled = !busy, label = { Text("Başlık") }, singleLine = true,
                    )
                    OutlinedTextField(
                        editing.text, { edit = edit?.withText(it.take(MAX_VAULT_TEXT_BYTES)) },
                        Modifier.fillMaxWidth().testTag("vault-text"),
                        enabled = !busy, label = { Text("Emanet metni") }, minLines = 4,
                    )
                    Button(
                        enabled = !busy && editing.title.isNotBlank() && editing.text.isNotBlank(),
                        onClick = {
                            val draft = edit ?: return@Button
                            runTask {
                                val saved = saveText(repo, draft)
                                edit = null
                                detail = saved
                                loadItems(repo)
                            }
                        },
                    ) { Text("Şifrele ve kaydet") }
                }
                repo != null && fileDraft != null -> {
                    val selection = requireNotNull(fileDraft)
                    val unlocked = unlock as? VaultUnlockState.Unlocked
                    Text(if (replacingFile == null) "Yeni dosya emaneti" else "Dosya emanetini güncelle",
                        color = VaultPrimary, style = MaterialTheme.typography.titleLarge)
                    Text("${selection.fileName} · ${selection.mimeType} · ${formatVaultFileSize(selection.sizeBytes)}",
                        color = VaultOnBackground)
                    OutlinedTextField(
                        fileTitle, { fileTitle = it.take(255) }, Modifier.fillMaxWidth().testTag("vault-file-title"),
                        enabled = !busy, label = { Text("Emanet Başlığı") }, singleLine = true,
                    )
                    Button(
                        enabled = !busy && fileTitle.isNotBlank() && openedSession != null && unlocked != null,
                        onClick = {
                            val session = openedSession ?: return@Button
                            val keyState = unlocked ?: return@Button
                            runTask {
                                val existing = replacingFile
                                val openInput = {
                                    context.contentResolver.openInputStream(selection.uri)
                                        ?: throw IOException("Seçilen dosya açılamadı.")
                                }
                                val saved = if (existing == null) {
                                    fileClient.create(session, keyState.ownerId, keyState.key, fileTitle,
                                        selection.fileName, selection.mimeType, selection.sizeBytes, openInput)
                                } else {
                                    fileClient.update(session, keyState.ownerId, keyState.key, existing, fileTitle,
                                        selection.fileName, selection.mimeType, selection.sizeBytes, openInput)
                                }
                                detail = saved
                                clearFileDraft()
                                loadItems(repo)
                            }
                        },
                    ) { Text("Cihazda şifrele ve kaydet") }
                    TextButton(enabled = !busy, onClick = { clearFileDraft() }) { Text("Vazgeç") }
                }
                repo != null && selected != null -> {
                    Text(selected.title, color = VaultPrimary, style = MaterialTheme.typography.titleLarge)
                    val file = selected.file
                    if (file == null) {
                        Text(selected.text, color = VaultOnBackground)
                    } else {
                        Text("${file.fileName} · ${file.mimeType} · ${formatVaultFileSize(file.sizeBytes)}",
                            color = VaultOnBackground)
                        TextButton(enabled = !busy, onClick = {
                            val session = openedSession ?: return@TextButton
                            val unlocked = unlock as? VaultUnlockState.Unlocked ?: return@TextButton
                            runTask {
                                val temporary = VaultFileOpener.createTemporaryPlaintext(context, file)
                                try {
                                    FileOutputStream(temporary).use { output ->
                                        fileClient.downloadOwner(session, unlocked.ownerId, unlocked.key, selected, output)
                                    }
                                    VaultFileOpener.openAndScheduleCleanup(context, temporary, file)?.let { failure = it }
                                } catch (error: Throwable) {
                                    temporary.delete()
                                    throw error
                                }
                            }
                        }) { Text("Dosyayı güvenli biçimde aç") }
                    }
                    val unlocked = unlock as? VaultUnlockState.Unlocked
                    if (openedSession != null && unlocked != null) {
                        OwnerReleasePanel(releaseClient, selected.id, openedSession, unlocked.key) {
                            account.invalidateVaultSession(openedSession)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (file == null) {
                            TextButton(enabled = !busy, onClick = {
                                edit = TextEdit(selected.id, selected.title, selected.text, selected.revision)
                            }) { Text("Düzenle") }
                        } else {
                            TextButton(enabled = !busy, onClick = {
                                launchFilePicker(selected)
                            }) { Text("Dosyayı güncelle") }
                        }
                        TextButton(enabled = !busy, onClick = { confirmDelete = true }) { Text("Sil") }
                    }
                }
                repo != null -> {
                    Button(enabled = !busy, onClick = { edit = TextEdit.new() }) { Text("Yeni metin emaneti") }
                    TextButton(enabled = !busy, onClick = {
                        launchFilePicker()
                    }) { Text("Yeni dosya emaneti") }
                    TextButton(enabled = !busy, onClick = { runTask { loadItems(repo) } }) { Text("Yenile") }
                    val inventory = items
                    if (inventory?.isEmpty() == true) {
                        VaultEmptyState("Henüz emanet yok", "Yeni metin emaneti oluşturabilirsin.")
                    }
                    inventory.orEmpty().forEach { item ->
                        TextButton(
                            enabled = !busy,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                runTask {
                                    try {
                                        detail = repo.detail(item.id).result()
                                    } catch (error: VaultActionFailure) {
                                        if (error.reason == VaultFailure.NOT_FOUND) loadItems(repo)
                                        throw error
                                    }
                                }
                            },
                        ) { Text(if (item.isFile) "Dosya · ${item.title}" else item.title, color = VaultPrimary) }
                    }
                }
                !busy -> TextButton(onClick = { runTask { open(recovery.inspect()) } }) { Text("Yeniden dene") }
            }
            if (confirmDelete && repo != null && selected != null) {
                AlertDialog(
                    onDismissRequest = { confirmDelete = false },
                    title = { Text("Emanet silinsin mi?") },
                    confirmButton = {
                        TextButton(onClick = {
                            confirmDelete = false
                            runTask {
                                try {
                                    repo.delete(selected.id, selected.revision).result()
                                } catch (error: VaultActionFailure) {
                                    if (error.reason != VaultFailure.NOT_FOUND) throw error
                                }
                                detail = null
                                loadItems(repo)
                            }
                        }) { Text("Sil") }
                    },
                    dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Vazgeç") } },
                )
            }
        }
    }
}

@Composable
private fun SensitiveVaultContent(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSaveableStateRegistry provides null) {
        AppBackground { content() }
    }
}

@Composable
private fun RecoveryCodeField(code: String, onChange: (String) -> Unit, enabled: Boolean) {
    val clipboard = LocalClipboardManager.current
    val pasteOnly = remember(clipboard) { RecoveryInputClipboard(clipboard) }
    CompositionLocalProvider(LocalClipboardManager provides pasteOnly) {
        OutlinedTextField(
            code, onChange, Modifier.fillMaxWidth().testTag("vault-recovery-code"),
            enabled = enabled, singleLine = true, label = { Text("Kurtarma anahtarı") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        )
    }
}

// Parola görünümü menüyü gizler ancak fiziksel klavye doğrudan pano yazmayı çağırabilir.
internal class RecoveryInputClipboard(private val clipboard: ClipboardManager) : ClipboardManager {
    override fun setText(annotatedString: AnnotatedString) = Unit
    override fun getText(): AnnotatedString? = clipboard.getText()
}

private class TextEdit(val id: UUID, val title: String, val text: String, val revision: String?) {
    fun withTitle(value: String) = TextEdit(id, value, text, revision)
    fun withText(value: String) = TextEdit(id, title, value, revision)

    companion object {
        fun new() = TextEdit(UUID.randomUUID(), "", "", null)
    }
}

private suspend fun saveText(repo: EncryptedVaultRepository, draft: TextEdit): VaultText =
    try {
        val revision = draft.revision
        val write = if (revision == null) repo.create(draft.id, draft.title, draft.text)
        else repo.update(draft.id, draft.title, draft.text, revision)
        requireNotNull(write.result())
    } catch (error: VaultActionFailure) {
        if (error.reason != VaultFailure.CONFLICT) throw error
        val existing = repo.detail(draft.id).result()
        if (existing == null || existing.title != draft.title || existing.text != draft.text) throw error
        existing
    }

private class VaultActionFailure(val reason: VaultFailure) : Exception()

private suspend fun <T> Flow<VaultResult<T>>.result(): T? = when (val result = last()) {
    VaultResult.Empty -> null
    is VaultResult.Success -> result.value
    is VaultResult.Failure -> throw VaultActionFailure(result.reason)
    VaultResult.Loading -> error("İşlem tamamlanmadı.")
}

private fun VaultFailure.message() = when (this) {
    VaultFailure.SESSION_REQUIRED -> "Devam etmek için yeniden giriş yap."
    VaultFailure.FORBIDDEN -> "Bu kasaya erişilemiyor."
    VaultFailure.NOT_FOUND -> "Bu emanet silinmiş veya artık erişilebilir değil."
    VaultFailure.CONFLICT -> "Emanet başka bir istekle değişti."
    VaultFailure.RELEASE_PREPARED -> "Düzenlemeden önce alıcı atamalarını kaldır. Ardından yeni zarflar hazırla."
    VaultFailure.INVALID_TEXT -> "Başlık ve metin boş olamaz. Metin kutusunu kısaltıp yeniden dene."
    VaultFailure.NETWORK -> "Bağlantı kurulamadı. Yeniden dene."
    VaultFailure.TIMEOUT -> "Bağlantı zaman aşımına uğradı."
    VaultFailure.INVALID_RESPONSE -> "Sunucudan geçersiz şifreli veri alındı."
    VaultFailure.CRYPTO -> "Emanet doğrulanamadı veya şifresi açılamadı."
    VaultFailure.SERVER -> "Sunucu işlemi tamamlayamadı."
}

private fun formatVaultFileSize(sizeBytes: Long): String =
    if (sizeBytes >= 1024L * 1024L) {
        "%.1f MiB".format(sizeBytes / (1024.0 * 1024.0))
    } else {
        "%.0f KiB".format(sizeBytes / 1024.0)
    }
