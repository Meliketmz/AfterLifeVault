package com.afterlifevault.app.ui.main

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.home.HomeScreen
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.trustedcontacts.TrustedContactsCoordinator
import com.afterlifevault.app.ui.vault.AllVaultItemsScreen
import com.afterlifevault.app.ui.vault.VaultCoordinator
import com.afterlifevault.app.ui.vault.VaultItemDetailScreen
import com.afterlifevault.app.ui.vault.findDemoVaultItem


// =============================================================
// ANA UYGULAMA EKRANLARI
// =============================================================

private enum class MainDestination {

    HOME,

    VAULT,

    TRUSTED_CONTACTS,

    ALL_VAULT_ITEMS,

    VAULT_ITEM_DETAIL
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

    // ---------------------------------------------------------
    // UYGULAMA İLK AÇILDIĞINDA ANA SAYFA
    // ---------------------------------------------------------

    var currentDestination by remember {
        mutableStateOf(
            MainDestination.HOME
        )
    }


    // ---------------------------------------------------------
    // AÇILAN EMANETİN ID'Sİ
    // ---------------------------------------------------------

    var selectedVaultItemId by remember {
        mutableStateOf<String?>(
            null
        )
    }


    // ---------------------------------------------------------
    // EMANET DETAYINDAN GERİ DÖNÜLECEK EKRAN
    // ---------------------------------------------------------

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

            HomeScreen(

                // Kasam
                onVaultClick = {

                    currentDestination =
                        MainDestination.VAULT
                },


                // Vekiller
                onTrustedContactsClick = {

                    currentDestination =
                        MainDestination.TRUSTED_CONTACTS
                },


                // Tüm Emanetler
                onViewAllVaultItemsClick = {

                    currentDestination =
                        MainDestination.ALL_VAULT_ITEMS
                },


                // Ana sayfadaki emanetlerden biri
                onVaultItemClick = { vaultItemId ->

                    selectedVaultItemId =
                        vaultItemId

                    vaultDetailBackDestination =
                        MainDestination.HOME

                    currentDestination =
                        MainDestination.VAULT_ITEM_DETAIL
                },


                // Ana Sayfa
                onHomeClick = {

                    currentDestination =
                        MainDestination.HOME
                },


                // Yeni Emanet
                onAddVaultItemClick =
                    onAddVaultItemClick,


                // Profil
                onProfileClick =
                    onProfileClick
            )
        }


        // =====================================================
        // KASAM
        // =====================================================

        MainDestination.VAULT -> {

            VaultCoordinator(

                onHomeClick = {

                    currentDestination =
                        MainDestination.HOME
                },


                onAddVaultItemClick =
                    onAddVaultItemClick,


                // Kasam alt menüsündeki Vekiller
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

                // Alt menü - Ana Sayfa
                onHomeClick = {

                    currentDestination =
                        MainDestination.HOME
                },


                // Alt menü - Kasam
                onVaultClick = {

                    currentDestination =
                        MainDestination.VAULT
                },


                // Alt menü - Yeni Emanet
                onAddVaultItemClick =
                    onAddVaultItemClick,


                // Alt menü - Profil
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

                    findDemoVaultItem(
                        id
                    )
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

                // Herhangi bir nedenle emanet bulunamazsa
                // kullanıcı güvenli şekilde ana sayfaya döner.

                HomeScreen(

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
        }
    }
}


// =============================================================
// ANA UYGULAMA AKIŞI PREVIEW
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
            onAddVaultItemClick = {},
            onTrustedContactsClick = {},
            onProfileClick = {}
        )
    }
}