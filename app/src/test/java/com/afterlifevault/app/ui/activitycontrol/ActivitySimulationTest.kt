package com.afterlifevault.app.ui.activitycontrol

import com.afterlifevault.app.ui.deadmansswitch.DeadMansSwitchPhase
import org.junit.Assert.assertEquals
import org.junit.Test

class ActivitySimulationTest {
    @Test
    fun demoRequiresTwoDistinctVerifiedFixturesAfterWaiting() {
        val settings = ActivityControlSettings(reminderCount = 2, lastActivityCheckMillis = 1_800_000_000_000)
        val active = ActivitySimulationRun(settings)
        val trustees = ActivitySimulationRun.simulatedTrustees
        assertEquals(DeadMansSwitchPhase.ACTIVE, active.state.phase)
        assertEquals(active, active.approve(trustees.first()))
        val reminder = active.advance()
        assertEquals(DeadMansSwitchPhase.REMINDER, reminder.state.phase)
        assertEquals(calculateNextActivityCheckMillis(settings), reminder.now)
        val waiting = reminder.advance().advance()
        assertEquals(DeadMansSwitchPhase.WAITING, waiting.state.phase)
        val approval = waiting.advance()
        assertEquals(DeadMansSwitchPhase.TRUSTEE_APPROVAL, approval.state.phase)
        assertEquals(approval, approval.approve("unverified"))
        val first = approval.approve(trustees.first())
        assertEquals(DeadMansSwitchPhase.TRUSTEE_APPROVAL, first.state.phase)
        assertEquals(first, first.approve(trustees.first()))
        val released = first.approve(trustees.last())
        assertEquals(DeadMansSwitchPhase.RELEASED, released.state.phase)
        assertEquals(DeadMansSwitchPhase.ACTIVE, ActivitySimulationRun(settings).state.phase)
    }
}
