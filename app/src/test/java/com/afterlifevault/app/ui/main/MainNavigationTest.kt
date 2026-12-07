package com.afterlifevault.app.ui.main

import com.afterlifevault.app.ui.vault.VaultCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MainNavigationTest {
    @Test
    fun backFromPrimarySectionsReturnsHome() {
        for (destination in listOf(MainDestination.PROFILE, MainDestination.VAULT, MainDestination.TRUSTED_CONTACTS)) {
            assertEquals(MainDestination.HOME, MainNavigation().go(destination).back().destination)
        }
    }

    @Test
    fun backFromDetailsReturnsToTheOpeningList() {
        val home = MainNavigation()
        val allItems = home.go(MainDestination.ALL_VAULT_ITEMS)
        assertEquals(home, home.openItem("sample").back())
        assertEquals(allItems, allItems.openItem("sample").back())
    }

    @Test
    fun newItemSelectsItsCategoryAndCanBeReopened() {
        val navigation = MainNavigation().go(MainDestination.TRUSTED_CONTACTS)
        val first = navigation.createItem(VaultCategory.entries.first())
        assertEquals(MainDestination.VAULT, first.destination)
        assertEquals(VaultCategory.entries.first(), first.creationCategory)
        assertNotEquals(first, first.createItem(VaultCategory.entries.first()))
        assertNull(first.back().creationCategory)
        assertEquals(9, VaultCategory.entries.size)
    }

    @Test
    fun backFromDemoReturnsToActivityControl() {
        val demo = MainNavigation().go(MainDestination.DEAD_MANS_SWITCH_DEMO)
        assertEquals(MainDestination.ACTIVITY_CONTROL, demo.back().destination)
    }
}
