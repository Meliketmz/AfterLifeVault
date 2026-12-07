package com.afterlifevault.app.ui.trustedcontacts

import android.os.SystemClock
import java.security.KeyPairGenerator
import com.afterlifevault.app.data.ActivityControlClient
import android.view.View
import android.view.ViewGroup
import android.view.inspector.WindowInspector
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.text.AnnotatedString
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.afterlifevault.app.BuildConfig
import com.afterlifevault.app.MainActivity
import com.afterlifevault.app.data.AssignmentItem
import com.afterlifevault.app.data.BackendAccountClient
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.data.EncryptedVaultClient
import com.afterlifevault.app.data.EncryptedVaultRepository
import com.afterlifevault.app.data.OpenedRecipientFile
import com.afterlifevault.app.data.PeopleClient
import com.afterlifevault.app.data.RecipientReleaseClient
import com.afterlifevault.app.data.VaultFileClient
import com.afterlifevault.app.data.VaultRecoveryManager
import com.afterlifevault.app.data.AccountHttpException
import com.afterlifevault.app.data.VaultResult
import com.afterlifevault.app.data.VaultText
import com.afterlifevault.app.security.BackendSessionStore
import com.afterlifevault.app.security.AndroidVaultKeyCache
import com.afterlifevault.app.security.RecipientDeviceKeys
import com.afterlifevault.app.security.releaseFingerprint
import org.json.JSONObject
import javax.net.ssl.HttpsURLConnection
import com.afterlifevault.app.security.VaultAccountScope
import com.afterlifevault.app.security.VaultRecoveryCipher
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.net.URI
import java.io.ByteArrayInputStream
import java.security.KeyStore
import java.security.cert.CertificateFactory
import java.util.Base64
import java.util.UUID
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 29)
class RemotePeopleDeviceTest {
    @Test
    fun releasesOnlyPreparedTextToBoundRecipientAfterBothApprovals() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val args = InstrumentationRegistry.getArguments()
        val guard = args.getString("releaseGuard")
        assumeTrue(guard != null && context.packageName.endsWith(".peopleaudit"))
        check(BuildConfig.VAULT_RECOVERY_TEST_ENABLED && URI(BuildConfig.API_BASE_URL).host == "127.0.0.1")
        val api = BackendAccountClient(BuildConfig.API_BASE_URL)
        val release = RecipientReleaseClient(api, elapsedMillis = SystemClock::elapsedRealtime)
        val store = BackendSessionStore(context, api.origin)
        fun fixture(path: String, method: String = "GET"): JSONObject {
            val connection = api.origin.resolve(path).toURL().openConnection() as HttpsURLConnection
            return try {
                connection.requestMethod = method
                connection.connectTimeout = 5_000
                connection.readTimeout = 15_000
                connection.instanceFollowRedirects = false
                connection.setRequestProperty("X-Test-Guard", requireNotNull(guard))
                check(connection.responseCode == 200)
                JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            } finally {
                connection.disconnect()
            }
        }
        fun lastCode(): String = fixture("/__release_test/codes").getJSONArray("codes").let { it.getString(it.length() - 1) }
        fun enterRecipient(screen: PeopleScreen, invite: UUID) {
            screen.click("Davet / Erişim Kodum Var")
            screen.click("Alıcı Açılımı")
            screen.edit("release-invitation", invite.toString())
            screen.click("Alıcı kodu iste")
            screen.show("Alıcıyı doğrula")
            screen.edit("release-email-code", lastCode(), checkValue = false)
            screen.click("Alıcıyı doğrula")
        }
        val invite = UUID.fromString(requireNotNull(args.getString("releaseInvite")))
        val otherInvite = UUID.fromString(requireNotNull(args.getString("releaseOtherInvite")))
        val person = UUID.fromString(requireNotNull(args.getString("releaseRecipient")))
        val item = UUID.randomUUID()
        val unassigned = UUID.randomUUID()
        val title = "Sentetik açılım başlığı"
        val text = "Sentetik açılım metni"
        val fileSamples = listOf(
            Triple("sample.pdf", "application/pdf", "%PDF-1.7 synthetic document".toByteArray()),
            Triple("sample.jpg", "image/jpeg", byteArrayOf(0xff.toByte(), 0xd8.toByte(), 0xff.toByte(), 0x00)),
            Triple("sample.mp4", "video/mp4", byteArrayOf(0, 0, 0, 0x18, 0x66, 0x74, 0x79, 0x70,
                0x69, 0x73, 0x6f, 0x6d, 0, 0, 0, 0)),
        )
        val previousSocketFactory = HttpsURLConnection.getDefaultSSLSocketFactory()
        val certificate = CertificateFactory.getInstance("X.509").generateCertificate(
            ByteArrayInputStream(Base64.getDecoder().decode(requireNotNull(args.getString("releaseCertificate")))),
        )
        val trustStore = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
            load(null)
            setCertificateEntry("isolated-release-test", certificate)
        }
        val trustManagers = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply {
            init(trustStore)
        }
        val testTls = SSLContext.getInstance("TLS").apply { init(null, trustManagers.trustManagers, null) }
        try {
            HttpsURLConnection.setDefaultSSLSocketFactory(testTls.socketFactory)
            store.clear()
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val screen = PeopleScreen(scenario)
                enterRecipient(screen, invite)
                screen.show("Bu doğrulamada açılabilir bir olay bulunmadı.")
            }
            check(store.read() == null)
            val fingerprint = releaseFingerprint(RecipientDeviceKeys.loadOrCreate(api.origin, invite).public)
            val owner = runBlocking {
                api.login(requireNotNull(args.getString("peopleEmail")), requireNotNull(args.getString("peoplePassword")))
            }
            val vault = EncryptedVaultClient(BuildConfig.API_BASE_URL)
            val fileIds = runBlocking {
                val recovery = VaultRecoveryManager(vault, AndroidVaultKeyCache(context), { owner })
                val setup = recovery.startSetup()
                val state = recovery.finishSetup(setup, setup.code)
                val repo = EncryptedVaultRepository(vault, requireNotNull(owner.userId), { owner }, state.key)
                check(repo.create(item, title, text).last() is VaultResult.Success)
                check(repo.create(unassigned, "Atanmamış test", "Sentetik metin").last() is VaultResult.Success)
                val people = PeopleClient(api)
                people.assign(owner, person, item, true)
                val files = VaultFileClient(api, vault)
                fileSamples.map { (name, mimeType, bytes) ->
                    val stored = files.create(owner, requireNotNull(owner.userId), state.key,
                        "Sentetik ${mimeType.substringBefore('/')}", name, mimeType, bytes.size.toLong()) {
                        ByteArrayInputStream(bytes)
                    }
                    people.assign(owner, person, stored.id, true)
                    val assigned = release.ownerKeys(owner, stored.id).single { it.id == person }
                    release.prepare(owner, stored.id, assigned, fingerprint, state.key)
                    stored.id
                }
            }
            store.save(owner)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val screen = PeopleScreen(scenario)
                screen.click("Kasam")
                screen.click(title)
                screen.click("Sentetik alıcı için zarf hazırla")
                screen.edit("release-key-comparison", fingerprint)
                screen.click("Alıcı zarfını kaydet")
                screen.show("Alıcı zarfı hazırlandı.")
            }
            store.clear()
            fixture("/__release_test/tick?step=interval", "POST")
            fixture("/__release_test/tick?step=waiting", "POST")
            val offers = fixture("/__release_test/codes").getJSONArray("offers")
            check(offers.length() == 2)
            runBlocking {
                for (i in 0..1) {
                    val offer = offers.getJSONObject(i)
                    api.submitActivityApproval(UUID.fromString(offer.getString("event_id")),
                        UUID.fromString(offer.getString("approval_id")), offer.getString("code"))
                }
            }
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val screen = PeopleScreen(scenario)
                enterRecipient(screen, invite)
                screen.click("Emanet " + item.toString().take(8))
                screen.show(title)
                screen.show(text)
            }
            check(store.read() == null)
            runBlocking {
                val other = RecipientDeviceKeys.loadOrCreate(api.origin, otherInvite)
                val challenge = release.challenge(otherInvite, other.public)
                val grant = requireNotNull(release.authorize(challenge, lastCode(), other.private).grant)
                check(release.list(grant).isEmpty())
                val denied = runCatching { release.open(grant, item, other.private, releaseFingerprint(other.public)) }
                check((denied.exceptionOrNull() as? AccountHttpException)?.statusCode == 404)
                fixture("/__release_test/tick?step=resend", "POST")
                val recipient = RecipientDeviceKeys.loadOrCreate(api.origin, invite)
                val prior = release.challenge(invite, recipient.public)
                val auth = requireNotNull(release.authorize(prior, lastCode(), recipient.private).grant)
                check(release.list(auth).toSet() == (listOf(item) + fileIds).toSet())
                for ((index, fileId) in fileIds.withIndex()) {
                    val opened = release.open(auth, fileId, recipient.private, fingerprint, context.cacheDir)
                    check(opened is OpenedRecipientFile)
                    check(opened.metadata.fileName == fileSamples[index].first)
                    check(opened.temporaryFile.readBytes().contentEquals(fileSamples[index].third))
                    opened.temporaryFile.delete()
                }
                val missing = runCatching { release.open(auth, unassigned, recipient.private, fingerprint) }
                check((missing.exceptionOrNull() as? AccountHttpException)?.statusCode == 404)
                val replacement = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
                val refused = runCatching { release.challenge(invite, replacement.public) }
                check((refused.exceptionOrNull() as? AccountHttpException)?.statusCode == 409)
                val wrongKey = runCatching {
                    release.open(auth, fileIds.first(), replacement.private, fingerprint, context.cacheDir)
                }
                check(wrongKey.exceptionOrNull() is java.security.GeneralSecurityException)
                ActivityControlClient(api).markActive(owner)
                val revoked = runCatching { release.list(auth) }
                check((revoked.exceptionOrNull() as? AccountHttpException)?.statusCode == 403)
            }
        } finally {
            store.clear()
            HttpsURLConnection.setDefaultSSLSocketFactory(previousSocketFactory)
        }
    }

    @Test
    fun approvesActivityTwiceWithoutOwnerSessionThenMarksActive() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val args = InstrumentationRegistry.getArguments()
        val event = args.getString("activityEvent")
        assumeTrue(event != null && context.packageName.endsWith(".peopleaudit"))
        check(!BuildConfig.VAULT_RECOVERY_TEST_ENABLED && URI(BuildConfig.API_BASE_URL).host == "127.0.0.1")
        val account = BackendAccountClient(BuildConfig.API_BASE_URL)
        val store = BackendSessionStore(context, account.origin)
        store.clear()
        try {
            for (index in 0..1) {
                ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                    val screen = PeopleScreen(scenario)
                    screen.click("Davet / Erişim Kodum Var")
                    screen.click("Vekil Onayı")
                    screen.edit("approval-event-id", requireNotNull(event))
                    screen.edit("invitation-id", requireNotNull(args.getString("approvalId$index")))
                    screen.edit("invitation-code", requireNotNull(args.getString("approvalCode$index")), checkValue = false)
                    screen.click("Doğrula")
                    screen.show("Vekil onayı kaydedildi.")
                }
                check(store.read() == null)
            }
            store.save(runBlocking {
                account.login(requireNotNull(args.getString("peopleEmail")), requireNotNull(args.getString("peoplePassword")))
            })
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val screen = PeopleScreen(scenario)
                screen.click("Aktiflik Kontrolü")
                screen.show("Açılım onaylandı")
                screen.click("Aktifim")
                screen.show("Aktiflik takibi açık")
                screen.click("Ayarları Kaydet")
                screen.show("Aktiflik ayarları kaydedildi.")
            }
        } finally {
            store.clear()
        }
    }

    @Test
    fun verifiesInvitationFromWelcomeAndShowsOwnerStatuses() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val arguments = InstrumentationRegistry.getArguments()
        val invitationId = arguments.getString("invitationId")
        val code = arguments.getString("invitationCode")
        assumeTrue(invitationId != null && code != null && context.packageName.endsWith(".peopleaudit"))
        check(!BuildConfig.VAULT_RECOVERY_TEST_ENABLED && URI(BuildConfig.API_BASE_URL).host == "127.0.0.1")
        val account = BackendAccountClient(BuildConfig.API_BASE_URL)
        val store = BackendSessionStore(context, account.origin)
        store.clear()
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val screen = PeopleScreen(scenario)
                screen.click("Davet / Erişim Kodum Var")
                screen.edit("invitation-id", requireNotNull(invitationId))
                screen.edit("invitation-code", requireNotNull(code), checkValue = false)
                screen.click("Doğrula")
                screen.show("Davet doğrulandı.")
            }
            check(store.read() == null) { "Davet doğrulaması oturum oluşturmamalı." }
            store.save(runBlocking {
                account.login(requireNotNull(arguments.getString("peopleEmail")), requireNotNull(arguments.getString("peoplePassword")))
            })
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val screen = PeopleScreen(scenario)
                screen.click("Vekiller")
                screen.show("Doğrulandı")
                screen.click("Alıcılar")
                screen.show("Taslak · Etkin davet yok")
                screen.click("Davet gönder")
                screen.click("Gönder")
                screen.show("Davet bekliyor")
            }
        } finally {
            store.clear()
        }
    }

    @Test
    fun managesPeopleAndAssignmentsThroughRealHttps() {
        val arguments = InstrumentationRegistry.getArguments()
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val email = arguments.getString("peopleEmail")
        val password = arguments.getString("peoplePassword")
        assumeTrue(email != null && password != null && context.packageName.endsWith(".peopleaudit"))
        check(!BuildConfig.VAULT_RECOVERY_TEST_ENABLED && URI(BuildConfig.API_BASE_URL).host == "127.0.0.1")
        val account = BackendAccountClient(BuildConfig.API_BASE_URL)
        val vault = EncryptedVaultClient(BuildConfig.API_BASE_URL)
        val store = BackendSessionStore(context, account.origin)
        val contact = "Sentetik vekil"
        val recipient = "Sentetik alıcı"
        val address = "${UUID.randomUUID()}@example.test"
        var seeded: Pair<BackendSession, VaultText>? = null
        try {
            val session = runBlocking { account.login(requireNotNull(email), requireNotNull(password)) }
            val item = runBlocking { seedAssignableMessage(vault, session) }
            seeded = session to item
            assertTrue(
                "Sentetik emanet Özel Mesajlar kataloğunda bulunamadı.",
                runBlocking { AssignmentItem(item.id, "messages") in PeopleClient(account).catalog(session) },
            )
            store.save(session)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val screen = PeopleScreen(scenario)
                screen.click("Vekiller")
                screen.click("Vekil ekle")
                screen.edit("person-name", contact)
                screen.edit("person-email", address)
                screen.click("Kaydet")
                screen.show("Taslak · Etkin davet yok")
                screen.click("Düzenle")
                screen.edit("person-name", "Güncel sentetik vekil")
                screen.click("Kaydet")
                screen.show("Güncel sentetik vekil")
                screen.click("Alıcılar")
                screen.click("Alıcı ekle")
                screen.edit("person-name", recipient)
                screen.edit("person-email", address)
                screen.click("Kaydet")
                screen.show(recipient)
                screen.click("Emanetleri ata")
                screen.click("▸ Özel Mesajlar")
                screen.show("▾ Özel Mesajlar")
                screen.show("Emanet ${item.id.toString().take(8)}")
                screen.click("Ata")
                screen.show("Emanet atandı.")
                screen.click("Atamayı kaldır")
                screen.show("Atama kaldırıldı.")
                screen.click("Geri dön")
                screen.click("Sil")
                screen.click("Kişiyi sil")
                screen.show("Kayıt yok")
                screen.click("Vekiller")
                screen.click("Sil")
                screen.click("Kişiyi sil")
                screen.show("Kayıt yok")
            }
        } finally {
            try {
                seeded?.let { (session, item) ->
                    runBlocking { vault.delete(session, item.id, item.revision) }
                }
            } finally {
                store.clear()
            }
        }
    }

    private suspend fun seedAssignableMessage(vault: EncryptedVaultClient, session: BackendSession): VaultText {
        check(vault.recovery(session) == null) { "Ekran testi için yeni bir sentetik hesap gerekli." }
        val ownerId = requireNotNull(session.userId)
        val scope = VaultAccountScope(session.origin, ownerId)
        val cipher = VaultRecoveryCipher()
        val setup = cipher.create(scope)
        val envelope = vault.createRecovery(session, setup.envelope)
        val wrappingKey = cipher.recover(scope, envelope, setup.code)
        val repository = EncryptedVaultRepository(vault, ownerId, { session }, wrappingKey)
        val id = UUID.randomUUID()
        val saved = repository.create(id, "Sentetik atama", "Sentetik emanet").last()
        check(saved is VaultResult.Success) { "Sentetik şifreli emanet oluşturulamadı." }
        return saved.value
    }

    private class PeopleScreen(private val scenario: ActivityScenario<MainActivity>) {
        fun click(label: String) = await(label) { node ->
            node.hasLabel(label) && !node.config.contains(SemanticsProperties.Disabled) &&
                node.config.getOrNull(SemanticsActions.OnClick)?.action?.invoke() == true
        }

        fun show(label: String) = await(label) { it.hasLabel(label) }

        fun edit(tag: String, value: String, checkValue: Boolean = true) {
            await(tag) {
                it.config.getOrNull(SemanticsProperties.TestTag) == tag &&
                    it.config.getOrNull(SemanticsActions.SetText)?.action?.invoke(AnnotatedString(value)) == true
            }
            if (checkValue) {
                await(tag) {
                    it.config.getOrNull(SemanticsProperties.TestTag) == tag &&
                        it.config.getOrNull(SemanticsProperties.EditableText)?.text == value
                }
            }
        }

        private fun await(label: String, predicate: (SemanticsNode) -> Boolean) {
            val deadline = SystemClock.elapsedRealtime() + 15_000L
            do {
                var found = false
                scenario.onActivity {
                    found = WindowInspector.getGlobalWindowViews().asReversed().asSequence()
                        .flatMap(::roots)
                        .flatMap { it.semanticsOwner.getAllSemanticsNodes(mergingEnabled = true).asSequence() }
                        .any(predicate)
                }
                if (found) return
                SystemClock.sleep(50)
            } while (SystemClock.elapsedRealtime() < deadline)
            throw AssertionError("Ekran öğesi bulunamadı: $label")
        }

        private fun SemanticsNode.hasLabel(label: String) =
            config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text == label } ||
                config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().contains(label)

        private fun roots(view: View): Sequence<ViewRootForTest> = sequence {
            if (view is ViewRootForTest) yield(view)
            if (view is ViewGroup) for (i in 0 until view.childCount) yieldAll(roots(view.getChildAt(i)))
        }
    }
}
