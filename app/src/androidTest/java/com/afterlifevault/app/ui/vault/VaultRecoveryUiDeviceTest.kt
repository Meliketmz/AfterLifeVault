package com.afterlifevault.app.ui.vault

import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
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
import com.afterlifevault.app.data.BackendAccountClient
import com.afterlifevault.app.security.BackendSessionStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.net.URI
import java.io.File
import java.security.KeyStore

@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 29)
class VaultRecoveryUiDeviceTest {
    @Test
    fun createsConfirmsEditsAndReopensThroughScreens() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val arguments = InstrumentationRegistry.getArguments()
        val email = arguments.getString("vaultEmail")
        val password = arguments.getString("vaultPassword")
        assumeTrue(BuildConfig.VAULT_RECOVERY_TEST_ENABLED && email != null && password != null)
        val context = instrumentation.targetContext
        assumeTrue(context.packageName.endsWith(".vaultrecoveryui"))
        assertTrue(URI(BuildConfig.API_BASE_URL).host == "127.0.0.1")
        val api = BackendAccountClient(BuildConfig.API_BASE_URL)
        val store = BackendSessionStore(context, api.origin)
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val prefix = "vault-account-key-"
        val clearDeviceVault = {
            keyStore.aliases().toList().filter { it.startsWith(prefix) }.forEach(keyStore::deleteEntry)
            context.noBackupFilesDir.listFiles().orEmpty().filter { it.name.startsWith(prefix) }.forEach { it.delete() }
        }
        var preparedForReset = false
        try {
            store.save(runBlocking { api.login(requireNotNull(email), requireNotNull(password)) })
            val code = ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val ui = TestScreen(scenario)
                ui.click("Kasam")
                ui.click("Kurtarma anahtarını oluştur")
                val key = ui.recoveryCode()
                scenario.onActivity {
                    assertTrue(it.window.attributes.flags and WindowManager.LayoutParams.FLAG_SECURE != 0)
                }
                ui.click("Anahtarı sakladım")
                ui.show("Anahtarı doğrula ve kasayı kur")
                ui.assertRecoveryCodeHidden()
                ui.enter("vault-recovery-code", "incorrect")
                ui.click("Anahtarı doğrula ve kasayı kur")
                ui.show("Kurtarma anahtarı doğrulanamadı.")
                ui.enter("vault-recovery-code", key)
                ui.click("Anahtarı doğrula ve kasayı kur")
                ui.show("Henüz emanet yok")
                ui.click("Yeni metin emaneti")
                ui.enter("vault-title", "Sentetik cihaz başlığı")
                ui.enter("vault-text", "Sentetik cihaz metni")
                ui.click("Şifrele ve kaydet")
                ui.show("Sentetik cihaz metni")
                ui.click("Düzenle")
                ui.enter("vault-text", "Sentetik güncel metin")
                ui.click("Şifrele ve kaydet")
                ui.show("Sentetik güncel metin")
                key
            }
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val ui = TestScreen(scenario)
                ui.click("Kasam")
                ui.click("Sentetik cihaz başlığı")
                ui.show("Sentetik güncel metin")
            }
            // Yalnızca sentetik test sırrı, özel uygulama dizininden sürücüye aktarılır.
            File(context.noBackupFilesDir, HANDOFF).writeText(code)
            preparedForReset = true
        } finally {
            if (!preparedForReset) {
                clearDeviceVault()
                store.clear()
            }
        }
    }

    @Test
    fun recoversAfterAppDataResetAndIsolatesSecondAccount() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val args = InstrumentationRegistry.getArguments()
        val code = args.getString("vaultCode")
        val context = instrumentation.targetContext
        assumeTrue(BuildConfig.VAULT_RECOVERY_TEST_ENABLED && code != null)
        assumeTrue(context.packageName.endsWith(".vaultrecoveryui"))
        assertTrue(URI(BuildConfig.API_BASE_URL).host == "127.0.0.1")
        val api = BackendAccountClient(BuildConfig.API_BASE_URL)
        val store = BackendSessionStore(context, api.origin)
        fun login(email: String, password: String) = store.save(runBlocking {
            api.login(requireNotNull(args.getString(email)), requireNotNull(args.getString(password)))
        })
        assertTrue(store.read() == null)
        assertTrue(context.noBackupFilesDir.listFiles().orEmpty().none {
            it.name == HANDOFF || it.name.startsWith("vault-account-key-")
        })
        try {
            login("vaultEmail", "vaultPassword")
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val ui = TestScreen(scenario)
                ui.click("Kasam")
                ui.show("Yeni cihazda kasayı açmak için sakladığın anahtarı gir.")
                ui.enter("vault-recovery-code", "incorrect")
                ui.click("Kasayı kurtar")
                ui.show("Kurtarma anahtarı doğrulanamadı.")
                ui.enter("vault-recovery-code", requireNotNull(code))
                ui.click("Kasayı kurtar")
                ui.click("Sentetik cihaz başlığı")
                ui.show("Sentetik güncel metin")
                ui.click("Sil")
                ui.show("Emanet silinsin mi?")
                ui.click("Sil")
                ui.show("Henüz emanet yok")
                ui.click("Geri dön")
                ui.click("Profil")
                ui.click("Oturumu kapat")
                ui.show("Dijital Kasamı Kullan")
            }
            val logoutDeadline = SystemClock.elapsedRealtime() + 5_000L
            while (store.read() != null && SystemClock.elapsedRealtime() < logoutDeadline) {
                SystemClock.sleep(25)
            }
            assertTrue(store.read() == null)
            login("otherVaultEmail", "otherVaultPassword")
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                val ui = TestScreen(scenario)
                ui.click("Kasam")
                ui.click("Kurtarma anahtarını oluştur")
                ui.recoveryCode()
            }
        } finally {
            store.clear()
        }
    }

    private companion object {
        const val HANDOFF = "synthetic-vault-test-handoff"
    }

    private class TestScreen(private val scenario: ActivityScenario<MainActivity>) {
        private val codePattern = Regex("ALR1-[A-Za-z0-9_-]{43}")

        fun click(label: String) = waitFor("Tıklama: $label") { nodes ->
            nodes.any {
                it.matches(label) && !it.config.contains(SemanticsProperties.Disabled) &&
                    it.config.getOrNull(SemanticsActions.OnClick)?.action?.invoke() == true
            }
        }

        fun enter(tag: String, value: String) {
            waitFor("Alan: $tag") { nodes ->
                nodes.any {
                    it.config.getOrNull(SemanticsProperties.TestTag) == tag &&
                        it.config.getOrNull(SemanticsActions.SetText)?.action?.invoke(AnnotatedString(value)) == true
                }
            }
            if (tag != "vault-recovery-code") {
                waitFor("Alan güncellendi: $tag") { nodes ->
                    nodes.any {
                        it.config.getOrNull(SemanticsProperties.TestTag) == tag &&
                            it.config.getOrNull(SemanticsProperties.EditableText)?.text == value
                    }
                }
            }
        }

        fun show(label: String) = waitFor("Ekran öğesi: $label") { nodes -> nodes.any { it.matches(label) } }

        fun recoveryCode(): String {
            var code: String? = null
            waitFor("Kurtarma anahtarı görünümü") { nodes ->
                code = nodes.flatMap { it.labels() }.firstOrNull(codePattern::matches)
                code != null
            }
            return checkNotNull(code)
        }

        fun assertRecoveryCodeHidden() = waitFor("Kurtarma anahtarı gizlendi") { nodes ->
            nodes.flatMap { it.labels() }.none(codePattern::matches)
        }

        private fun waitFor(description: String, match: (List<SemanticsNode>) -> Boolean) {
            val deadline = SystemClock.elapsedRealtime() + 15_000
            val statusLabels = setOf(
                "Düzenle", "Şifrele ve kaydet", "Yeni metin emaneti", "Henüz emanet yok",
                "Başlık ve metin boş olamaz. Metin kutusunu kısaltıp yeniden dene.",
                "Emanet doğrulanamadı veya şifresi açılamadı.", "Sunucudan geçersiz şifreli veri alındı.",
                "Sunucu işlemi tamamlayamadı.", "Bağlantı kurulamadı. Yeniden dene.",
                "Bağlantı zaman aşımına uğradı.", "Emanet başka bir istekle değişti.",
            )
            var status = emptySet<String>()
            do {
                var ready = false
                scenario.onActivity {
                    val nodes = WindowInspector.getGlobalWindowViews().asReversed().asSequence()
                        .flatMap(::rootViews)
                        .flatMap { it.semanticsOwner.getAllSemanticsNodes(mergingEnabled = true).asSequence() }
                        .toList()
                    ready = match(nodes)
                    status = nodes.flatMap { it.labels() }.filter { it in statusLabels }.toSet()
                }
                if (ready) return
                SystemClock.sleep(50)
            } while (SystemClock.elapsedRealtime() < deadline)
            throw AssertionError("$description. Ekran durumu: $status")
        }

        private fun SemanticsNode.labels(): List<String> =
            config.getOrNull(SemanticsProperties.Text).orEmpty().map { it.text } +
                config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()

        private fun SemanticsNode.matches(label: String): Boolean = label in labels()

        private fun rootViews(view: View): Sequence<ViewRootForTest> = sequence {
            if (view is ViewRootForTest) yield(view)
            if (view is ViewGroup) for (index in 0 until view.childCount) yieldAll(rootViews(view.getChildAt(index)))
        }
    }
}
