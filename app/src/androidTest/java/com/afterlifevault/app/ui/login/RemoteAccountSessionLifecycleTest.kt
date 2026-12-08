package com.afterlifevault.app.ui.login

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import android.view.inspector.WindowInspector
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.afterlifevault.app.BuildConfig
import com.afterlifevault.app.MainActivity
import com.afterlifevault.app.data.AccountHttpException
import com.afterlifevault.app.data.BackendAccountClient
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.security.BackendSessionStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

@RunWith(AndroidJUnit4::class)
class RemoteAccountSessionLifecycleTest {
    @Test
    fun foregroundReturnHidesExpiredSessionAndClearsStorageBeforeTimerFires() {
        assumeTrue(BuildConfig.API_BASE_URL.isNotBlank())
        withActivityAndSession(600_000) { scenario, model, store, clock ->
            awaitModel(scenario) { !model.busy && model.signedInEmail != null }
            scenario.moveToState(Lifecycle.State.CREATED)
            clock.addAndGet(600_000)
            scenario.onActivity { assertNull(model.signedInEmail) }
            assertNotNull(store.read())

            scenario.moveToState(Lifecycle.State.RESUMED)
            awaitModel(scenario) { !model.busy && model.signedInEmail == null }
            scenario.onActivity { assertEquals(RemoteAccountStep.Login, model.step) }
            assertNull(store.read())

            scenario.moveToState(Lifecycle.State.STARTED)
            scenario.moveToState(Lifecycle.State.RESUMED)
            awaitModel(scenario) { !model.busy && model.signedInEmail == null }
        }
    }

    @Test
    fun timerClearsSessionWithoutLeavingActivity() {
        withActivityAndSession(8_000) { scenario, model, store, _ ->
            awaitModel(scenario) { !model.busy && model.signedInEmail != null }
            awaitModel(scenario) { !model.busy && model.signedInEmail == null }
            scenario.onActivity { assertEquals(RemoteAccountStep.Login, model.step) }
            assertNull(store.read())
        }
    }

    @Test
    fun expiredStoredSessionNeverBecomesVisible() {
        withActivityAndSession(0) { scenario, model, store, _ ->
            awaitModel(scenario) { !model.busy }
            scenario.onActivity {
                assertNull(model.signedInEmail)
                assertEquals(RemoteAccountStep.Login, model.step)
            }
            assertNull(store.read())
        }
    }

    @Test
    fun foregroundRejectionClearsUnexpiredSessionAndAccountProfile() {
        assumeTrue(BuildConfig.API_BASE_URL.isNotBlank())
        val revoke = AtomicBoolean(false)
        withActivityAndSession(600_000, checkSession = {
            if (revoke.get()) throw AccountHttpException(401)
        }) { scenario, model, store, _ ->
            awaitModel(scenario) { !model.busy && model.accountProfile != null }
            scenario.onActivity {
                assertEquals("Test User", model.accountProfile?.name)
                assertEquals("demo@example.invalid", model.accountProfile?.email)
            }
            scenario.moveToState(Lifecycle.State.CREATED)
            revoke.set(true)
            scenario.moveToState(Lifecycle.State.RESUMED)
            awaitModel(scenario) { !model.busy && model.accountProfile == null }
            assertNull(store.read())
        }
    }

    @Test
    fun rejectedStoredSessionNeverOpensAccount() {
        withActivityAndSession(600_000, checkSession = { throw AccountHttpException(401) }) { scenario, model, store, _ ->
            awaitModel(scenario) { !model.busy }
            scenario.onActivity { assertNull(model.accountProfile) }
            assertNull(store.read())
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 29)
    fun welcomeOpensLoginRegistrationAndInvitationDirectly() {
        assumeTrue(BuildConfig.API_BASE_URL.isNotBlank())
        withActivityAndSession(0) { scenario, model, _, _ ->
            awaitModel(scenario) { !model.busy }
            awaitScreenElement(scenario, "Hesap Oluştur", click = true)
            awaitScreenElement(scenario, "Hesabınızı oluşturmak için e-posta adresinizi doğrulayın.")
            awaitScreenElement(scenario, "Doğrulama Kodu Gönder")
            scenario.onActivity { assertEquals(RemoteAccountStep.RequestCode, model.step) }
            awaitScreenElement(scenario, "Geri", click = true)
            awaitScreenElement(scenario, "Davet / Erişim Kodum Var")

            awaitScreenElement(scenario, "Hesap Oluştur", click = true)
            awaitScreenElement(scenario, "Doğrulama Kodu Gönder")
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            awaitScreenElement(scenario, "Davet / Erişim Kodum Var")

            awaitScreenElement(scenario, "Giriş Yap", click = true)
            awaitScreenElement(scenario, "Parola")
            scenario.onActivity { assertEquals(RemoteAccountStep.Login, model.step) }
            awaitScreenElement(scenario, "Geri", click = true)
            awaitScreenElement(scenario, "Davet / Erişim Kodum Var")

            awaitScreenElement(scenario, "Giriş Yap", click = true)
            awaitScreenElement(scenario, "Parola")
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            awaitScreenElement(scenario, "Davet / Erişim Kodum Var", click = true)
            awaitScreenElement(scenario, "Davet Doğrulama")
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            awaitScreenElement(scenario, "Giriş Yap")
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 29)
    fun verifiedAccountShowsProfileAndSignsOutToWelcome() {
        assumeTrue(BuildConfig.API_BASE_URL.isNotBlank())
        withActivityAndSession(600_000) { scenario, model, store, _ ->
            awaitModel(scenario) { model.accountProfile != null }
            awaitScreenElement(scenario, "Test User")
            awaitScreenElement(scenario, "Henüz emanet yok")
            awaitScreenElement(scenario, "Yeni Emanet", click = true)
            awaitScreenElement(scenario, "Özel Mesajlar", click = true)
            awaitScreenElement(scenario, "Yeni Mesaj")
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            awaitScreenElement(scenario, "Yeni Mesaj Oluştur")
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            awaitScreenElement(scenario, "Son İstekler")
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            awaitScreenElement(scenario, "Henüz emanet yok")
            awaitScreenElement(scenario, "Profil", click = true)
            awaitScreenElement(scenario, "demo@example.invalid")
            scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
            awaitScreenElement(scenario, "Henüz emanet yok")
            awaitScreenElement(scenario, "Profil", click = true)
            awaitScreenElement(scenario, "Oturumu kapat", click = true)
            awaitModel(scenario) { !model.busy && model.accountProfile == null }
            assertNull(store.read())
            awaitScreenElement(scenario, "Giriş Yap")
        }
    }

    private fun withActivityAndSession(
        expiresInMillis: Long,
        checkSession: suspend (BackendSession) -> Unit = {},
        test: (ActivityScenario<MainActivity>, RemoteAccountViewModel, BackendSessionStore, AtomicLong) -> Unit,
    ) {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
        val api = BackendAccountClient("https://auth.example.invalid")
        val name = "backend-session-lifecycle-test-" + UUID.randomUUID()
        val store = BackendSessionStore(app, api.origin, name)
        val clock = AtomicLong(100_000L)
        val session = BackendSession(
            "synthetic-lifecycle-token", "demo@example.invalid", clock.get() + expiresInMillis, api.origin,
            name = "Test User",
        )
        lateinit var model: RemoteAccountViewModel
        val callbacks = object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                if (activity is MainActivity) {
                    val factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T =
                            checkNotNull(modelClass.cast(RemoteAccountViewModel(app, api, store, clock::get, checkSession)))
                    }
                    model = ViewModelProvider(activity, factory)[RemoteAccountViewModel::class.java]
                }
            }

            override fun onActivityStarted(activity: Activity) = Unit
            override fun onActivityResumed(activity: Activity) = Unit
            override fun onActivityPaused(activity: Activity) = Unit
            override fun onActivityStopped(activity: Activity) = Unit
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
            override fun onActivityDestroyed(activity: Activity) = Unit
        }
        app.registerActivityLifecycleCallbacks(callbacks)
        try {
            store.save(session)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                test(scenario, model, store, clock)
            }
        } finally {
            app.unregisterActivityLifecycleCallbacks(callbacks)
            store.clear()
        }
    }

    private fun awaitModel(scenario: ActivityScenario<MainActivity>, condition: () -> Boolean) {
        val deadline = SystemClock.elapsedRealtime() + 18_000
        do {
            var ready = false
            scenario.onActivity { ready = condition() }
            if (ready) return
            SystemClock.sleep(25)
        } while (SystemClock.elapsedRealtime() < deadline)
        throw AssertionError("Oturum beklenen duruma geçmedi.")
    }

    private fun awaitScreenElement(scenario: ActivityScenario<MainActivity>, label: String, click: Boolean = false) {
        val deadline = SystemClock.elapsedRealtime() + 10_000
        do {
            var found = false
            scenario.onActivity {
                found = WindowInspector.getGlobalWindowViews().asSequence()
                    .flatMap(::composeRoots)
                    .flatMap { it.semanticsOwner.getAllSemanticsNodes(mergingEnabled = true).asSequence() }
                    .filter { node ->
                        node.config.getOrNull(SemanticsProperties.Text)?.any { it.text == label } == true ||
                            node.config.getOrNull(SemanticsProperties.ContentDescription)?.contains(label) == true
                    }.any { node ->
                        !click || (!node.config.contains(SemanticsProperties.Disabled) &&
                            node.config.getOrNull(SemanticsActions.OnClick)?.action?.invoke() == true)
                    }
            }
            if (found) return
            SystemClock.sleep(50)
        } while (SystemClock.elapsedRealtime() < deadline)
        throw AssertionError("Ekran öğesi bulunamadı: $label")
    }

    private fun composeRoots(view: View): Sequence<ViewRootForTest> = sequence {
        if (view is ViewRootForTest) yield(view)
        if (view is ViewGroup) {
            for (index in 0 until view.childCount) yieldAll(composeRoots(view.getChildAt(index)))
        }
    }
}
