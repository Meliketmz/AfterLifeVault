package com.afterlifevault.app.ui.trustedcontacts

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import com.afterlifevault.app.BuildConfig
import com.afterlifevault.app.data.AccountHttpException
import com.afterlifevault.app.data.AssignmentItem
import com.afterlifevault.app.data.BackendAccountClient
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.data.PeopleClient
import com.afterlifevault.app.data.PersonRole
import com.afterlifevault.app.data.ServerPerson
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.components.VaultEmptyState
import com.afterlifevault.app.ui.login.RemoteAccountViewModel
import com.afterlifevault.app.ui.theme.VaultOnBackground
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface
import com.afterlifevault.app.ui.vault.VaultCategory
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.UUID

@Composable
internal fun RemotePeopleScreen(
    account: RemoteAccountViewModel,
    onTrustedCount: (Int) -> Unit,
    onBack: () -> Unit,
) {
    val client = remember { PeopleClient(BackendAccountClient(BuildConfig.API_BASE_URL)) }
    val session = remember(account) { account.activeVaultSession() }
    val scope = rememberCoroutineScope()
    var role by remember { mutableStateOf(PersonRole.TRUSTED_CONTACT) }
    var rows by remember(role) { mutableStateOf<List<ServerPerson>?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var notice by remember { mutableStateOf<String?>(null) }
    var editor by remember { mutableStateOf<PersonDraft?>(null) }
    var deleting by remember { mutableStateOf<ServerPerson?>(null) }
    var inviting by remember { mutableStateOf<ServerPerson?>(null) }
    var selected by remember { mutableStateOf<ServerPerson?>(null) }
    var catalog by remember { mutableStateOf<List<AssignmentItem>?>(null) }
    var assigned by remember { mutableStateOf(emptySet<UUID>()) }
    var expanded by remember { mutableStateOf<String?>(null) }

    suspend fun <T> request(action: suspend (BackendSession) -> T): T {
        if (session == null || account.activeVaultSession() !== session) throw AccountHttpException(401)
        val result = action(session)
        if (account.activeVaultSession() !== session) throw AccountHttpException(401)
        return result
    }

    fun run(action: suspend () -> Unit) {
        if (busy) return
        busy = true
        error = null
        notice = null
        scope.launch {
            try {
                action()
            } catch (failure: AccountHttpException) {
                if (failure.statusCode == 401) account.invalidateVaultSession(session)
                error = when (failure.statusCode) {
                    401 -> "Oturum sona erdi. Yeniden giriş yap."
                    403 -> "Bu işleme erişim izni yok."
                    404 -> "Kayıt bulunamadı. Listeyi yenile."
                    409 -> if (editor?.id != null && role == PersonRole.RECIPIENT) {
                        "Adres kullanımda olabilir veya alıcıya bağlı emanet ya da erişim kodu bulunuyor."
                    } else "Bu e-posta adresi zaten kayıtlı."
                    422 -> "Adı ve e-posta adresini kontrol et."
                    429 -> "Yeniden davet göndermek için bir dakika bekle."
                    503 -> "Davet gönderilemedi. Daha sonra yeniden dene."
                    else -> "Sunucu işlemi tamamlayamadı."
                }
            } catch (_: SocketTimeoutException) {
                error = "Bağlantı zaman aşımına uğradı."
            } catch (_: IOException) {
                error = "Sunucuya bağlanılamadı. Yeniden dene."
            } catch (_: JSONException) {
                error = "Sunucu yanıtı okunamadı."
            } catch (_: IllegalArgumentException) {
                error = "Sunucu geçersiz veri gönderdi."
            } finally {
                busy = false
            }
        }
    }

    suspend fun loadPeople() {
        val people = request { client.list(it, role) }
        rows = people
        if (role == PersonRole.TRUSTED_CONTACT) onTrustedCount(people.size)
    }

    suspend fun loadAssignments(person: ServerPerson) {
        val items = request { client.catalog(it) }
        val selection = request { client.assigned(it, person.id) }
        assigned = selection
        catalog = items
    }

    LaunchedEffect(role) { run { loadPeople() } }
    val navigateBack: () -> Unit = {
        if (!busy && (editor != null || selected != null)) {
            editor = null
            selected = null
            error = null
            notice = null
        } else onBack()
    }
    BackHandler(onBack = navigateBack)

    AppBackground {
        val draft = editor
        val recipient = selected
        LazyColumn(
            Modifier.fillMaxSize().safeDrawingPadding().imePadding().padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                TextButton(onClick = navigateBack) { Text("Geri dön", color = VaultPrimary) }
                Text(
                    if (recipient != null) "Emanet atamaları" else if (role == PersonRole.RECIPIENT) "Alıcılar" else "Vekiller",
                    color = VaultOnBackground, style = MaterialTheme.typography.headlineSmall,
                )
            }
            if (busy) item { CircularProgressIndicator() }
            error?.let { message -> item { Text(message, color = MaterialTheme.colorScheme.error) } }
            notice?.let { message -> item { Text(message, color = VaultPrimary) } }
            when {
                draft != null -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            draft.name, { name -> editor = editor?.copy(name = name.take(150)) },
                            Modifier.fillMaxWidth().testTag("person-name"), enabled = !busy, singleLine = true, label = { Text("Ad soyad") },
                        )
                        OutlinedTextField(
                            draft.email, { email -> editor = editor?.copy(email = email.take(320)) },
                            Modifier.fillMaxWidth().testTag("person-email"), enabled = !busy, singleLine = true, label = { Text("E-posta") },
                        )
                        Button(
                            enabled = !busy && draft.name.isNotBlank() && draft.email.isNotBlank(),
                            onClick = {
                                val edited = editor ?: return@Button
                                run {
                                    val duplicate = request { client.save(it, role, edited.id, edited.name, edited.email) }
                                    editor = null
                                    notice = if (duplicate) "Bu kayıt zaten var." else "Kayıt kaydedildi."
                                    loadPeople()
                                }
                            },
                        ) { Text("Kaydet") }
                    }
                }
                recipient != null -> {
                    val categories = VaultCategory.entries.map { it.id to it.title } +
                        ("files" to "Dosya Emanetleri")
                    item {
                        Text(recipient.name, color = VaultOnBackground, style = MaterialTheme.typography.titleLarge)
                        Text("Atama, erişim veya anahtar teslimi sağlamaz.", color = VaultOnBackground)
                        TextButton(enabled = !busy, onClick = { run { loadAssignments(recipient) } }) { Text("Yenile") }
                    }
                    categories.forEach { (categoryId, categoryTitle) ->
                        item(key = "category-$categoryId") {
                            TextButton(
                                modifier = Modifier.fillMaxWidth(),
                                onClick = { expanded = if (expanded == categoryId) null else categoryId },
                            ) { Text("${if (expanded == categoryId) "▾" else "▸"} $categoryTitle", color = VaultPrimary) }
                        }
                        if (expanded == categoryId) {
                            val entries = catalog.orEmpty().filter { it.category == categoryId }
                            if (entries.isEmpty() && catalog != null) item { Text("Atanabilir kayıt yok.", color = VaultOnBackground) }
                            items(entries, key = { it.id }) { entry ->
                                val isAssigned = entry.id in assigned
                                Surface(color = VaultSurface, modifier = Modifier.fillMaxWidth()) {
                                    Column(Modifier.padding(12.dp)) {
                                        Text("Emanet ${entry.id.toString().take(8)}", color = VaultOnBackground)
                                        TextButton(enabled = !busy, onClick = {
                                            run {
                                                request { client.assign(it, recipient.id, entry.id, !isAssigned) }
                                                assigned = if (isAssigned) assigned - entry.id else assigned + entry.id
                                                notice = if (isAssigned) "Atama kaldırıldı." else "Emanet atandı."
                                            }
                                        }) { Text(if (isAssigned) "Atamayı kaldır" else "Ata") }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PersonRole.entries.forEach { choice ->
                                FilterChip(
                                    selected = role == choice, enabled = !busy,
                                    onClick = { if (role != choice) { role = choice; notice = null; error = null } },
                                    label = { Text(if (choice == PersonRole.TRUSTED_CONTACT) "Vekiller" else "Alıcılar") },
                                )
                            }
                        }
                        Text(
                            if (role == PersonRole.TRUSTED_CONTACT) "Vekil, gelecekteki hareketsizlik onayı için seçilir."
                            else "Alıcı, yalnızca kendisine açıkça atanmış emanetler için seçilir.",
                            color = VaultOnBackground,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(enabled = !busy, onClick = { editor = PersonDraft() }) {
                                Text(if (role == PersonRole.TRUSTED_CONTACT) "Vekil ekle" else "Alıcı ekle")
                            }
                            TextButton(enabled = !busy, onClick = { run { loadPeople() } }) { Text("Yenile") }
                        }
                    }
                    if (rows?.isEmpty() == true) item {
                        VaultEmptyState("Kayıt yok", "Bu hesap için henüz kişi eklenmedi.")
                    }
                    items(rows.orEmpty(), key = { it.id }) { person ->
                        Surface(color = VaultSurface, modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(12.dp)) {
                                Text(person.name, color = VaultOnBackground, style = MaterialTheme.typography.titleMedium)
                                Text(person.email, color = VaultOnBackground)
                                Text(
                                    when (person.status) {
                                        "verified" -> "Doğrulandı"
                                        "pending" -> "Davet bekliyor"
                                        else -> "Taslak · Etkin davet yok"
                                    },
                                    color = VaultPrimary,
                                )
                                Row {
                                    TextButton(enabled = !busy, onClick = {
                                        editor = PersonDraft(person.id, person.name, person.email)
                                    }) { Text("Düzenle") }
                                    TextButton(enabled = !busy, onClick = { deleting = person }) { Text("Sil") }
                                }
                                if (person.status != "verified") {
                                    TextButton(enabled = !busy, onClick = { inviting = person }) {
                                        Text(if (person.status == "pending") "Yeniden davet gönder" else "Davet gönder")
                                    }
                                }
                                if (role == PersonRole.RECIPIENT) {
                                    TextButton(enabled = !busy, onClick = {
                                        selected = person
                                        catalog = null
                                        assigned = emptySet()
                                        expanded = null
                                        run { loadAssignments(person) }
                                    }) { Text("Emanetleri ata") }
                                }
                            }
                        }
                    }
                }
            }
        }
        deleting?.let { person ->
            AlertDialog(
                onDismissRequest = { deleting = null },
                title = { Text("Kişi silinsin mi?") },
                text = { if (role == PersonRole.RECIPIENT) Text("Bu alıcının atamaları ve bağlı erişim kodları da silinir.") },
                confirmButton = {
                    TextButton(onClick = {
                        deleting = null
                        run {
                            request { client.delete(it, role, person.id) }
                            notice = "Kayıt silindi."
                            loadPeople()
                        }
                    }) { Text("Kişiyi sil") }
                },
                dismissButton = { TextButton(onClick = { deleting = null }) { Text("Vazgeç") } },
            )
        }
        inviting?.let { person ->
            AlertDialog(
                onDismissRequest = { inviting = null },
                title = { Text("Davet gönderilsin mi?") },
                text = { Text(person.email) },
                confirmButton = {
                    TextButton(onClick = {
                        inviting = null
                        run {
                            request { client.invite(it, role, person.id) }
                            notice = "Davet gönderildi."
                            loadPeople()
                        }
                    }) { Text("Gönder") }
                },
                dismissButton = { TextButton(onClick = { inviting = null }) { Text("Vazgeç") } },
            )
        }
    }
}

private data class PersonDraft(val id: UUID? = null, val name: String = "", val email: String = "")
