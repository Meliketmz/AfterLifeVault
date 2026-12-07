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


internal enum class VaultCategory(val id: String, val title: String) {
    LAST_WISHES("last_wishes", "Son İstekler"),
    MESSAGES("messages", "Özel Mesajlar"),
    MEDIA("media", "Fotoğraf ve Video"),
    DOCUMENTS("documents", "Belgeler"),
    FINANCIAL("financial", "Finansal Bilgiler"),
    DIGITAL_ACCOUNTS("digital_accounts", "Dijital Hesaplar"),
    SUBSCRIPTIONS("subscriptions", "Abonelikler"),
    INSURANCE("insurance", "Sigorta"),
    OTHER("other", "Diğer"),
}


@Composable
internal fun VaultCoordinator(
    appState: AppState,
    initialCategory: VaultCategory? = null,
    onHomeClick: () -> Unit = {},
    onAddVaultItemClick: () -> Unit = {},
    onTrustedContactsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    var currentDestination by remember { mutableStateOf(initialCategory) }
    var startCreating by remember { mutableStateOf(initialCategory != null) }
    val showOverview = {
        currentDestination = null
        startCreating = false
    }


    when (
        currentDestination
    ) {

        // =====================================================
        // KASAM
        // =====================================================

        null -> {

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
                        null
                },


                onAddVaultItemClick =
                    onAddVaultItemClick,


                onTrustedContactsClick =
                    onTrustedContactsClick,


                onProfileClick =
                    onProfileClick,


                onModuleClick = { moduleId ->
                    startCreating = false
                    currentDestination = VaultCategory.entries.firstOrNull { it.id == moduleId }
                }
            )
        }


        // =====================================================
        // SON İSTEKLER
        // =====================================================

        VaultCategory.LAST_WISHES -> {

            LastWishesCoordinator(

                appState =
                    appState,

                onBackToVault = showOverview,
                startCreating = startCreating
            )
        }


        // =====================================================
        // MESAJLAR
        // =====================================================

        VaultCategory.MESSAGES -> {

            MessagesCoordinator(

                appState =
                    appState,

                onBackToVault = showOverview,
                startCreating = startCreating
            )
        }


        // =====================================================
        // FOTOĞRAF / VİDEO
        // =====================================================

        VaultCategory.MEDIA -> {

            MediaCoordinator(

                appState =
                    appState,

                onBackToVault = showOverview,
                startCreating = startCreating
            )
        }


        // =====================================================
        // BELGELER
        // =====================================================

        VaultCategory.DOCUMENTS -> {

            DocumentsCoordinator(

                appState =
                    appState,

                onBackToVault = showOverview,
                startCreating = startCreating
            )
        }


        // =====================================================
        // FİNANSAL BİLGİLER
        // =====================================================

        VaultCategory.FINANCIAL -> {

            FinancialCoordinator(

                appState =
                    appState,

                onBackToVault = showOverview,
                startCreating = startCreating
            )
        }


        // =====================================================
        // DİJİTAL HESAPLAR
        // =====================================================

        VaultCategory.DIGITAL_ACCOUNTS -> {

            DigitalAccountsCoordinator(

                appState =
                    appState,

                onBackToVault = showOverview,
                startCreating = startCreating
            )
        }


        // =====================================================
        // ABONELİKLER
        // =====================================================

        VaultCategory.SUBSCRIPTIONS -> {

            SubscriptionsCoordinator(

                appState =
                    appState,

                onBackToVault = showOverview,
                startCreating = startCreating
            )
        }


        // =====================================================
        // SİGORTA
        // =====================================================

        VaultCategory.INSURANCE -> {

            InsuranceCoordinator(

                appState =
                    appState,

                onBackToVault = showOverview,
                startCreating = startCreating
            )
        }


        // =====================================================
        // DİĞER
        // =====================================================

        VaultCategory.OTHER -> {

            OtherCoordinator(

                appState =
                    appState,

                onBackToVault = showOverview,
                startCreating = startCreating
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