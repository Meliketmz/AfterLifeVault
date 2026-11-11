package com.afterlifevault.app.ui.vault

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.digitalaccounts.DigitalAccountsCoordinator
import com.afterlifevault.app.ui.documents.DocumentsCoordinator
import com.afterlifevault.app.ui.financial.FinancialCoordinator
import com.afterlifevault.app.ui.insurance.InsuranceCoordinator
import com.afterlifevault.app.ui.lastwishes.LastWishesCoordinator
import com.afterlifevault.app.ui.media.MediaCoordinator
import com.afterlifevault.app.ui.messages.MessagesCoordinator
import com.afterlifevault.app.ui.other.OtherCoordinator
import com.afterlifevault.app.ui.state.AppState
import com.afterlifevault.app.ui.state.rememberAppState
import com.afterlifevault.app.ui.subscriptions.SubscriptionsCoordinator
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme


private enum class VaultDestination {

    VAULT,

    LAST_WISHES,

    MESSAGES,

    MEDIA,

    DOCUMENTS,

    FINANCIAL,

    DIGITAL_ACCOUNTS,

    SUBSCRIPTIONS,

    INSURANCE,

    OTHER
}


@Composable
fun VaultCoordinator(
    appState: AppState,
    onHomeClick: () -> Unit = {},
    onAddVaultItemClick: () -> Unit = {},
    onTrustedContactsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    var currentDestination by remember {

        mutableStateOf(
            VaultDestination.VAULT
        )
    }


    when (
        currentDestination
    ) {

        // =====================================================
        // KASAM
        // =====================================================

        VaultDestination.VAULT -> {

            val lastWishCount =
                appState.lastWishes.size


            val messageCount =

                appState.vaultItems.count {

                    it.type ==
                            "Özel Mesaj"
                }


            val mediaCount =
                appState.mediaItems.size


            val documentCount =
                appState.documents.size


            val financialCount =
                appState.financialItems.size


            val digitalAccountCount =
                appState.digitalAccounts.size


            val subscriptionCount =
                appState.subscriptions.size


            val insuranceCount =
                appState.insuranceItems.size


            val otherCount =
                appState.otherItems.size


            val categoryCounts =

                VaultCategoryCounts(

                    lastWishes =
                        lastWishCount,

                    messages =
                        messageCount,

                    media =
                        mediaCount,

                    documents =
                        documentCount,

                    financial =
                        financialCount,

                    digitalAccounts =
                        digitalAccountCount,

                    subscriptions =
                        subscriptionCount,

                    insurance =
                        insuranceCount,

                    other =
                        otherCount
                )


            VaultScreen(

                categoryCounts =
                    categoryCounts,


                onHomeClick =
                    onHomeClick,


                onVaultClick = {

                    currentDestination =
                        VaultDestination.VAULT
                },


                onAddVaultItemClick =
                    onAddVaultItemClick,


                onTrustedContactsClick =
                    onTrustedContactsClick,


                onProfileClick =
                    onProfileClick,


                onModuleClick = { moduleId ->

                    when (
                        moduleId
                    ) {

                        "last_wishes" -> {

                            currentDestination =
                                VaultDestination.LAST_WISHES
                        }


                        "messages" -> {

                            currentDestination =
                                VaultDestination.MESSAGES
                        }


                        "media" -> {

                            currentDestination =
                                VaultDestination.MEDIA
                        }


                        "documents" -> {

                            currentDestination =
                                VaultDestination.DOCUMENTS
                        }


                        "financial" -> {

                            currentDestination =
                                VaultDestination.FINANCIAL
                        }


                        "digital_accounts" -> {

                            currentDestination =
                                VaultDestination.DIGITAL_ACCOUNTS
                        }


                        "subscriptions" -> {

                            currentDestination =
                                VaultDestination.SUBSCRIPTIONS
                        }


                        "insurance" -> {

                            currentDestination =
                                VaultDestination.INSURANCE
                        }


                        "other" -> {

                            currentDestination =
                                VaultDestination.OTHER
                        }
                    }
                }
            )
        }


        // =====================================================
        // SON İSTEKLER
        // =====================================================

        VaultDestination.LAST_WISHES -> {

            LastWishesCoordinator(

                appState =
                    appState,

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }


        // =====================================================
        // MESAJLAR
        // =====================================================

        VaultDestination.MESSAGES -> {

            MessagesCoordinator(

                appState =
                    appState,

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }


        // =====================================================
        // FOTOĞRAF / VİDEO
        // =====================================================

        VaultDestination.MEDIA -> {

            MediaCoordinator(

                appState =
                    appState,

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }


        // =====================================================
        // BELGELER
        // =====================================================

        VaultDestination.DOCUMENTS -> {

            DocumentsCoordinator(

                appState =
                    appState,

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }


        // =====================================================
        // FİNANSAL BİLGİLER
        // =====================================================

        VaultDestination.FINANCIAL -> {

            FinancialCoordinator(

                appState =
                    appState,

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }


        // =====================================================
        // DİJİTAL HESAPLAR
        // =====================================================

        VaultDestination.DIGITAL_ACCOUNTS -> {

            DigitalAccountsCoordinator(

                appState =
                    appState,

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }


        // =====================================================
        // ABONELİKLER
        // =====================================================

        VaultDestination.SUBSCRIPTIONS -> {

            SubscriptionsCoordinator(

                appState =
                    appState,

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }


        // =====================================================
        // SİGORTA
        // =====================================================

        VaultDestination.INSURANCE -> {

            InsuranceCoordinator(

                appState =
                    appState,

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }


        // =====================================================
        // DİĞER
        // =====================================================

        VaultDestination.OTHER -> {

            OtherCoordinator(

                appState =
                    appState,

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }
    }
}


@Preview(
    name = "Vault Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun VaultCoordinatorPreview() {

    AfterLifeVaultTheme {

        val appState =
            rememberAppState()


        VaultCoordinator(

            appState =
                appState,

            onHomeClick = {},

            onAddVaultItemClick = {},

            onTrustedContactsClick = {},

            onProfileClick = {}
        )
    }
}