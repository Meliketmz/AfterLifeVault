package com.afterlifevault.app.ui.main

import com.afterlifevault.app.ui.vault.VaultCategory

internal enum class MainDestination {
    HOME, VAULT, TRUSTED_CONTACTS, PROFILE, ALL_VAULT_ITEMS, VAULT_ITEM_DETAIL,
    ACTIVITY_CONTROL, DEAD_MANS_SWITCH_DEMO,
}

internal data class MainNavigation(
    val destination: MainDestination = MainDestination.HOME,
    val selectedItemId: String? = null,
    val creationCategory: VaultCategory? = null,
    val creationRevision: Int = 0,
    private val detailParent: MainDestination = MainDestination.HOME,
) {
    fun go(destination: MainDestination) =
        MainNavigation(destination, creationRevision = creationRevision)

    fun openItem(id: String) = copy(
        destination = MainDestination.VAULT_ITEM_DETAIL,
        selectedItemId = id,
        detailParent = destination,
    )

    fun createItem(category: VaultCategory) = copy(
        destination = MainDestination.VAULT,
        selectedItemId = null,
        creationCategory = category,
        creationRevision = creationRevision + 1,
    )

    fun back() = go(
        when (destination) {
            MainDestination.VAULT_ITEM_DETAIL -> detailParent
            MainDestination.DEAD_MANS_SWITCH_DEMO -> MainDestination.ACTIVITY_CONTROL
            else -> MainDestination.HOME
        },
    )
}
