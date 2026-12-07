package com.afterlifevault.app.ui.state

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStateTest {
    @Test
    fun serverAccountStartsWithoutDemoEntriesAndKeepsSeparateDrafts() {
        val demo = AppState()
        val account = AppState(includeDemoData = false)
        val initialDemoCount = demo.vaultItems.size
        assertTrue(initialDemoCount > 0)
        assertTrue(demo.trustedContacts.isNotEmpty())

        assertTrue(account.vaultItems.isEmpty())
        assertTrue(account.trustedContacts.isEmpty())
        assertTrue(
            listOf(
                account.documents, account.financialItems, account.digitalAccounts, account.subscriptions,
                account.insuranceItems, account.lastWishes, account.mediaItems, account.otherItems,
            ).all { it.isEmpty() },
        )

        account.upsertVaultItem(demo.vaultItems.first())
        assertEquals(1, account.vaultItems.size)
        assertEquals(initialDemoCount, demo.vaultItems.size)
        assertTrue(AppState(includeDemoData = false).vaultItems.isEmpty())
    }
}
