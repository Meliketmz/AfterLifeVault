package com.afterlifevault.app.security

import android.os.SystemClock
import android.view.View
import android.view.ViewGroup
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ViewRootForTest
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getAllSemanticsNodes
import androidx.compose.ui.semantics.getOrNull
import androidx.test.core.app.ActivityScenario
import com.afterlifevault.app.MainActivity
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.ui.activitycontrol.ActivitySimulation
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.afterlifevault.app.ui.activitycontrol.ActivitySimulationStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.net.URI
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class ActivitySimulationStoreDeviceTest {
    @Test
    fun reloadsSettingsAfterSessionClearAndSeparatesAccountAndOrigin() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val origin = URI("https://activity.example.invalid")
        val owner = UUID.randomUUID()
        val first = ActivitySimulationStore(context, origin, owner)
        val saved = first.load().copy(controlPeriodDays = 60, waitingPeriodDays = 14, reminderCount = 1,
            lastActivityCheckMillis = 1_800_000_000_000)
        first.save(saved)
        fun openDemo(block: (ActivityScenario<MainActivity>) -> Unit) {
            val session = BackendSession("synthetic-activity-fixture", "activity@example.invalid",
                Long.MAX_VALUE, origin, userId = owner)
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                scenario.onActivity {
                    it.setContent {
                        AfterLifeVaultTheme {
                            Column(Modifier.verticalScroll(rememberScrollState())) { ActivitySimulation(session) }
                        }
                    }
                }
                block(scenario)
            }
        }
        openDemo { scenario ->
            find(scenario, "Demo / Simülasyon")
            find(scenario, "Artır", click = true)
            find(scenario, "90 gün")
            find(scenario, "Demo Ayarlarını Kaydet", click = true)
            find(scenario, "Demo ayarları bu cihazda kaydedildi.")
            find(scenario, "Demo zamanını kontrol sonuna ilerlet", click = true)
            find(scenario, "Bir hatırlatma simüle et", click = true)
            find(scenario, "Demo zamanını bekleme sonuna ilerlet", click = true)
            find(scenario, "Demo Vekil A · doğrulanmış örnek onayı", click = true)
            find(scenario, "1/2")
            find(scenario, "Demo Vekil B · doğrulanmış örnek onayı", click = true)
            find(scenario, "Demo alıcısına gösterilir")
            find(scenario, "Demo alıcısına kapalı")
            find(scenario, "Şimdi Aktifim (Demo)", click = true)
            find(scenario, "Demo aktifliği kaydedildi. Senaryo sıfırlandı.")
        }
        BackendSessionStore(context, origin).clear()
        openDemo { scenario ->
            find(scenario, "90 gün")
            find(scenario, "14 gün")
            find(scenario, "Demo zamanını kontrol sonuna ilerlet")
        }
        val restored = ActivitySimulationStore(context, origin, owner).load()
        assertNotEquals(saved.lastActivityCheckMillis, restored.lastActivityCheckMillis)
        assertEquals(saved.copy(controlPeriodDays = 90), restored.copy(lastActivityCheckMillis = saved.lastActivityCheckMillis))
        assertNotEquals(saved, ActivitySimulationStore(context, origin, UUID.randomUUID()).load())
        assertNotEquals(saved, ActivitySimulationStore(context, URI("https://other.example.invalid"), owner).load())
    }
}

private fun find(scenario: ActivityScenario<MainActivity>, label: String, click: Boolean = false) {
    val deadline = SystemClock.elapsedRealtime() + 8_000L
    do {
        var found = false
        scenario.onActivity { activity ->
            found = composeRoots(activity.window.decorView)
                .flatMap { it.semanticsOwner.getAllSemanticsNodes(mergingEnabled = true).asSequence() }
                .any { node ->
                    (node.config.getOrNull(SemanticsProperties.Text).orEmpty().any { it.text == label } ||
                        node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty().contains(label)) &&
                        (!click || node.config.getOrNull(SemanticsActions.OnClick)?.action?.invoke() == true)
                }
        }
        if (found) return
        SystemClock.sleep(50)
    } while (SystemClock.elapsedRealtime() < deadline)
    throw AssertionError("Demo öğesi bulunamadı: $label")
}

private fun composeRoots(view: View): Sequence<ViewRootForTest> = sequence {
    if (view is ViewRootForTest) yield(view)
    if (view is ViewGroup) for (index in 0 until view.childCount) yieldAll(composeRoots(view.getChildAt(index)))
}
