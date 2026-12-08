package com.afterlifevault.app.ui.main

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.afterlifevault.app.ui.activitycontrol.ActivityControlScreen
import com.afterlifevault.app.ui.activitycontrol.RemoteActivityControl
import com.afterlifevault.app.ui.activitycontrol.calculateDaysUntilNextActivityCheck
import com.afterlifevault.app.ui.deadmansswitch.DeadMansSwitchDemoScreen
import com.afterlifevault.app.ui.home.HomeScreen
import com.afterlifevault.app.ui.login.ServerAccountProfile
import com.afterlifevault.app.ui.login.RemoteAccountViewModel
import com.afterlifevault.app.ui.profile.ProfileScreen
import com.afterlifevault.app.ui.state.AppState
import com.afterlifevault.app.ui.state.rememberAppState
import com.afterlifevault.app.ui.theme.VaultOnBackground
import com.afterlifevault.app.ui.theme.VaultSurface
import com.afterlifevault.app.ui.trustedcontacts.TrustedContactVerification
import com.afterlifevault.app.ui.trustedcontacts.TrustedContactsCoordinator
import com.afterlifevault.app.ui.trustedcontacts.RemotePeopleScreen
import com.afterlifevault.app.ui.vault.AllVaultItemsScreen
import com.afterlifevault.app.ui.vault.RemoteTextVaultScreen
import com.afterlifevault.app.ui.vault.VaultCategory
import com.afterlifevault.app.ui.vault.VaultCoordinator
import com.afterlifevault.app.ui.vault.VaultItemDetailScreen

@Composable
internal fun MainCoordinator(
    onSignOut: () -> Unit,
    account: ServerAccountProfile? = null,
    remotePeopleAccount: RemoteAccountViewModel? = null,
    remoteVaultAccount: RemoteAccountViewModel? = null,
    demoName: String? = null,
    appState: AppState = rememberAppState(includeDemoData = account == null),
) {
    var navigation by remember { mutableStateOf(MainNavigation()) }
    var pickingCategory by remember { mutableStateOf(false) }
    var remoteTrustedCount by remember { mutableStateOf<Int?>(null) }

    val goHome = { navigation = navigation.go(MainDestination.HOME) }
    val goVault = { navigation = navigation.go(MainDestination.VAULT) }
    val goContacts = { navigation = navigation.go(MainDestination.TRUSTED_CONTACTS) }
    val goProfile = { navigation = navigation.go(MainDestination.PROFILE) }
    val addItem = {
        if (remoteVaultAccount == null) pickingCategory = true
        else navigation = navigation.createItem(VaultCategory.MESSAGES)
    }
    val goBack = { navigation = navigation.back() }
    val openItem = { id: String -> navigation = navigation.openItem(id) }

    BackHandler(enabled = navigation.destination != MainDestination.HOME && !pickingCategory, onBack = goBack)

    when (navigation.destination) {
        MainDestination.HOME -> HomeScreen(
            userName = if (account == null) demoName else account.name,
            recentVaultItems = appState.vaultItems.take(10),
            showDemoActivity = account == null,
            showRemoteTextVault = remoteVaultAccount != null,
            activityDaysUntilNextCheck = calculateDaysUntilNextActivityCheck(appState.activityControlSettings),
            vaultItemCount = appState.vaultItems.size,
            trustedContactCount = if (remotePeopleAccount == null) appState.trustedContacts.size else remoteTrustedCount,
            onActivityControlClick = { navigation = navigation.go(MainDestination.ACTIVITY_CONTROL) },
            onMarkActiveClick = appState::markUserActive,
            onVaultClick = goVault,
            onTrustedContactsClick = goContacts,
            onViewAllVaultItemsClick = {
                if (remoteVaultAccount != null) goVault()
                else navigation = navigation.go(MainDestination.ALL_VAULT_ITEMS)
            },
            onVaultItemClick = openItem,
            onHomeClick = goHome,
            onAddVaultItemClick = addItem,
            onProfileClick = goProfile,
        )
        MainDestination.VAULT -> key(navigation.creationRevision) {
            if (remoteVaultAccount != null) {
                RemoteTextVaultScreen(
                    account = remoteVaultAccount,
                    startCreating = navigation.creationCategory != null,
                    onBack = goHome,
                )
            } else {
                VaultCoordinator(
                    appState = appState,
                    initialCategory = navigation.creationCategory,
                    onHomeClick = goHome,
                    onAddVaultItemClick = addItem,
                    onTrustedContactsClick = goContacts,
                    onProfileClick = goProfile,
                )
            }
        }
        MainDestination.TRUSTED_CONTACTS -> {
            if (remotePeopleAccount != null) {
                RemotePeopleScreen(remotePeopleAccount, appState, { remoteTrustedCount = it }, goHome)
            } else {
                TrustedContactsCoordinator(
                    appState = appState,
                    onHomeClick = goHome,
                    onVaultClick = goVault,
                    onAddVaultItemClick = addItem,
                    onProfileClick = goProfile,
                )
            }
        }
        MainDestination.PROFILE -> ProfileScreen(account, demoName, goHome, onSignOut)
        MainDestination.ALL_VAULT_ITEMS -> AllVaultItemsScreen(
            items = appState.vaultItems,
            onBackClick = goBack,
            onVaultItemClick = openItem,
        )
        MainDestination.VAULT_ITEM_DETAIL -> {
            val item = appState.vaultItems.firstOrNull { it.id == navigation.selectedItemId }
            if (item == null) {
                LaunchedEffect(navigation.selectedItemId) { goBack() }
            } else {
                VaultItemDetailScreen(item, onBackClick = goBack)
            }
        }
        MainDestination.ACTIVITY_CONTROL -> if (remotePeopleAccount != null) {
            RemoteActivityControl(remotePeopleAccount, goBack)
        } else ActivityControlScreen(
            settings = appState.activityControlSettings,
            verifiedTrustedContactCount = appState.trustedContacts.count {
                it.verificationStatus == TrustedContactVerification.VERIFIED
            },
            totalTrustedContactCount = appState.trustedContacts.size,
            onBackClick = goBack,
            onMarkActiveClick = appState::markUserActive,
            onDemoModeClick = { navigation = navigation.go(MainDestination.DEAD_MANS_SWITCH_DEMO) },
            onSaveClick = {
                appState.updateActivityControlSettings(it)
                goHome()
            },
        )
        MainDestination.DEAD_MANS_SWITCH_DEMO -> DeadMansSwitchDemoScreen(
            settings = appState.activityControlSettings,
            state = appState.deadMansSwitchState,
            totalTrustedContactCount = appState.trustedContacts.size,
            onBackClick = goBack,
            onRefreshClick = { appState.refreshDeadMansSwitch() },
            onSimulatePhase = { appState.simulateDeadMansSwitchPhase(it) },
            onAddApprovalClick = appState::addDemoTrustedContactApproval,
            onResetClick = appState::resetDeadMansSwitchDemo,
        )
    }

    if (pickingCategory) {
        VaultCategorySheet(onDismiss = { pickingCategory = false }) { category ->
            pickingCategory = false
            navigation = navigation.createItem(category)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VaultCategorySheet(
    onDismiss: () -> Unit,
    onSelect: (VaultCategory) -> Unit,
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = VaultSurface) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
            Text("Yeni emanet kategorisi", color = VaultOnBackground)
            LazyColumn(Modifier.fillMaxWidth().heightIn(max = 420.dp)) {
                items(VaultCategory.entries, key = { it.id }) { category ->
                    TextButton(onClick = { onSelect(category) }, modifier = Modifier.fillMaxWidth()) {
                        Text(category.title)
                    }
                }
            }
        }
    }
}
