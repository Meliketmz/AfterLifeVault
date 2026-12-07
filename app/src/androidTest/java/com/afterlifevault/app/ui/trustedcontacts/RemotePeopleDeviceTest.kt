package com.afterlifevault.app.ui.trustedcontacts

import android.os.SystemClock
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
import com.afterlifevault.app.data.PeopleClient
import com.afterlifevault.app.data.VaultResult
import com.afterlifevault.app.data.VaultText
import com.afterlifevault.app.security.BackendSessionStore
import com.afterlifevault.app.security.VaultAccountScope
import com.afterlifevault.app.security.VaultRecoveryCipher
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.net.URI
import java.util.UUID

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 29)
class RemotePeopleDeviceTest {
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
