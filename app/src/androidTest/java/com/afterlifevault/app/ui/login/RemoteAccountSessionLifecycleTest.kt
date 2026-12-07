package com.afterlifevault.app.ui.login

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.SystemClock
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.afterlifevault.app.BuildConfig
import com.afterlifevault.app.MainActivity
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
        withActivityAndSession(3_000) { scenario, model, store, _ ->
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

    private fun withActivityAndSession(
        expiresInMillis: Long,
        test: (ActivityScenario<MainActivity>, RemoteAccountViewModel, BackendSessionStore, AtomicLong) -> Unit,
    ) {
        val app = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Application
        val api = BackendAccountClient("https://auth.example.invalid")
        val name = "backend-session-lifecycle-test-" + UUID.randomUUID()
        val store = BackendSessionStore(app, api.origin, name)
        val clock = AtomicLong(100_000L)
        val session = BackendSession(
            "synthetic-lifecycle-token", "demo@example.invalid", clock.get() + expiresInMillis, api.origin,
        )
        lateinit var model: RemoteAccountViewModel
        val callbacks = object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
                if (activity is MainActivity) {
                    val factory = object : ViewModelProvider.Factory {
                        override fun <T : ViewModel> create(modelClass: Class<T>): T =
                            checkNotNull(modelClass.cast(RemoteAccountViewModel(app, api, store, clock::get)))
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
        val deadline = SystemClock.elapsedRealtime() + 8_000
        do {
            var ready = false
            scenario.onActivity { ready = condition() }
            if (ready) return
            SystemClock.sleep(25)
        } while (SystemClock.elapsedRealtime() < deadline)
        throw AssertionError("Oturum beklenen duruma geçmedi.")
    }
}
