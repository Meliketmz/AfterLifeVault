package com.afterlifevault.app.ui.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.activitycontrol.ActivityControlScreen
import com.afterlifevault.app.ui.activitycontrol.calculateDaysUntilNextActivityCheck
import com.afterlifevault.app.ui.deadmansswitch.DeadMansSwitchDemoScreen
import com.afterlifevault.app.ui.home.HomeScreen
import com.afterlifevault.app.ui.state.rememberAppState
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.trustedcontacts.TrustedContactVerification
import com.afterlifevault.app.ui.trustedcontacts.TrustedContactsCoordinator
import com.afterlifevault.app.ui.vault.AllVaultItemsScreen
import com.afterlifevault.app.ui.vault.VaultCoordinator
import com.afterlifevault.app.ui.vault.VaultItemDetailScreen


// =============================================================
// ANA UYGULAMA EKRANLARI
// =============================================================

private enum class MainDestination {

    HOME,

    VAULT,

    TRUSTED_CONTACTS,

    ALL_VAULT_ITEMS,

    VAULT_ITEM_DETAIL,

    ACTIVITY_CONTROL,

    DEAD_MANS_SWITCH_DEMO
}


// =============================================================
// ANA UYGULAMA COORDINATOR
// =============================================================

@Composable
fun MainCoordinator(
    onAddVaultItemClick: () -> Unit = {},
    onTrustedContactsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    // =========================================================
    // ORTAK STATE
    // =========================================================

    val appState =
        rememberAppState()


    // =========================================================
    // EKRAN
    // =========================================================

    var currentDestination by remember {

        mutableStateOf(
            MainDestination.HOME
        )
    }


    // =========================================================
    // SEÇİLEN EMANET
    // =========================================================

    var selectedVaultItemId by remember {

        mutableStateOf<String?>(
            null
        )
    }


    // =========================================================
    // EMANET DETAYINDAN DÖNÜLECEK EKRAN
    // =========================================================

    var vaultDetailBackDestination by remember {

        mutableStateOf(
            MainDestination.HOME
        )
    }


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (
        currentDestination
    ) {

        // =====================================================
        // ANA SAYFA
        // =====================================================

        MainDestination.HOME -> {

            val daysUntilNextActivityCheck =

                calculateDaysUntilNextActivityCheck(
                    appState.activityControlSettings
                )


            HomeScreen(

                activityDaysUntilNextCheck =
                    daysUntilNextActivityCheck,

                vaultItemCount =
                    appState.vaultItems.size,

                trustedContactCount =
                    appState.trustedContacts.size,


                onActivityControlClick = {

                    currentDestination =
                        MainDestination.ACTIVITY_CONTROL
                },


                onMarkActiveClick = {

                    appState.markUserActive()
                },


                onVaultClick = {

                    currentDestination =
                        MainDestination.VAULT
                },


                onTrustedContactsClick = {

                    currentDestination =
                        MainDestination.TRUSTED_CONTACTS
                },


                onViewAllVaultItemsClick = {

                    currentDestination =
                        MainDestination.ALL_VAULT_ITEMS
                },


                onVaultItemClick = { vaultItemId ->

                    selectedVaultItemId =
                        vaultItemId


                    vaultDetailBackDestination =
                        MainDestination.HOME


                    currentDestination =
                        MainDestination.VAULT_ITEM_DETAIL
                },


                onHomeClick = {

                    currentDestination =
                        MainDestination.HOME
                },


                onAddVaultItemClick =
                    onAddVaultItemClick,


                onProfileClick =
                    onProfileClick
            )
        }


        // =====================================================
        // KASAM
        // =====================================================

        MainDestination.VAULT -> {

            VaultCoordinator(

                appState =
                    appState,


                onHomeClick = {

                    currentDestination =
                        MainDestination.HOME
                },


                onAddVaultItemClick =
                    onAddVaultItemClick,


                onTrustedContactsClick = {

                    currentDestination =
                        MainDestination.TRUSTED_CONTACTS
                },


                onProfileClick =
                    onProfileClick
            )
        }


        // =====================================================
        // VEKİLLER
        // =====================================================

        MainDestination.TRUSTED_CONTACTS -> {

            TrustedContactsCoordinator(

                appState =
                    appState,


                onHomeClick = {

                    currentDestination =
                        MainDestination.HOME
                },


                onVaultClick = {

                    currentDestination =
                        MainDestination.VAULT
                },


                onAddVaultItemClick =
                    onAddVaultItemClick,


                onProfileClick =
                    onProfileClick
            )
        }


        // =====================================================
        // TÜM EMANETLER
        // =====================================================

        MainDestination.ALL_VAULT_ITEMS -> {

            AllVaultItemsScreen(

                onBackClick = {

                    currentDestination =
                        MainDestination.HOME
                },


                onVaultItemClick = { vaultItemId ->

                    selectedVaultItemId =
                        vaultItemId


                    vaultDetailBackDestination =
                        MainDestination.ALL_VAULT_ITEMS


                    currentDestination =
                        MainDestination.VAULT_ITEM_DETAIL
                }
            )
        }


        // =====================================================
        // EMANET DETAYI
        // =====================================================

        MainDestination.VAULT_ITEM_DETAIL -> {

            val selectedVaultItem =

                selectedVaultItemId?.let { id ->

                    appState.vaultItems
                        .firstOrNull { vaultItem ->

                            vaultItem.id ==
                                    id
                        }
                }


            if (
                selectedVaultItem != null
            ) {

                VaultItemDetailScreen(

                    item =
                        selectedVaultItem,


                    onBackClick = {

                        currentDestination =
                            vaultDetailBackDestination
                    }
                )

            } else {

                currentDestination =
                    MainDestination.HOME
            }
        }


        // =====================================================
        // AKTİFLİK KONTROLÜ
        // =====================================================

        MainDestination.ACTIVITY_CONTROL -> {

            val verifiedTrustedContactCount =

                appState.trustedContacts.count { contact ->

                    contact.verificationStatus ==
                            TrustedContactVerification.VERIFIED
                }


            ActivityControlScreen(

                settings =
                    appState.activityControlSettings,


                verifiedTrustedContactCount =
                    verifiedTrustedContactCount,


                totalTrustedContactCount =
                    appState.trustedContacts.size,


                onBackClick = {

                    currentDestination =
                        MainDestination.HOME
                },


                onMarkActiveClick = {

                    appState.markUserActive()
                },


                onDemoModeClick = {

                    currentDestination =
                        MainDestination.DEAD_MANS_SWITCH_DEMO
                },


                onSaveClick = { updatedSettings ->

                    appState.updateActivityControlSettings(
                        updatedSettings
                    )


                    currentDestination =
                        MainDestination.HOME
                }
            )
        }


        // =====================================================
        // DEAD MAN'S SWITCH - DEMO MODE
        // =====================================================

        MainDestination.DEAD_MANS_SWITCH_DEMO -> {

            DeadMansSwitchDemoScreen(

                settings =
                    appState.activityControlSettings,


                state =
                    appState.deadMansSwitchState,


                totalTrustedContactCount =
                    appState.trustedContacts.size,


                // Demo ekranından geri dönünce
                // Aktiflik Kontrolü ekranına dön.
                onBackClick = {

                    currentDestination =
                        MainDestination.ACTIVITY_CONTROL
                },


                // Gerçek tarih/süre değerlerine göre
                // durumu yeniden hesapla.
                onRefreshClick = {

                    appState.refreshDeadMansSwitch()
                },


                // ACTIVE / REMINDER / WAITING /
                // TRUSTEE_APPROVAL simülasyonu.
                onSimulatePhase = { phase ->

                    appState.simulateDeadMansSwitchPhase(
                        phase
                    )
                },


                // Demo vekil onayı.
                onAddApprovalClick = {

                    appState.addDemoTrustedContactApproval()
                },


                // Tüm demo sürecini başa al.
                onResetClick = {

                    appState.resetDeadMansSwitchDemo()
                }
            )
        }
    }
}


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    name = "Main App Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun MainCoordinatorPreview() {

    AfterLifeVaultTheme {

        MainCoordinator(

            onAddVaultItemClick =
                {},

            onTrustedContactsClick =
                {},

            onProfileClick =
                {}
        )
    }
}