package com.afterlifevault.app.ui.vault

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.documents.DocumentsCoordinator
import com.afterlifevault.app.ui.lastwishes.LastWishesCoordinator
import com.afterlifevault.app.ui.messages.MessagesCoordinator
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme


// =============================================================
// KASA MODÜLÜ İÇİN EKRANLAR
// =============================================================

private enum class VaultDestination {

    // Kasam ana ekranı
    VAULT,

    // Son İstekler
    LAST_WISHES,

    // Mesaj emanetleri
    MESSAGES,

    // Belge emanetleri
    DOCUMENTS
}


// =============================================================
// KASA MODÜLÜNÜ YÖNETEN COORDINATOR
// =============================================================

@Composable
fun VaultCoordinator(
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


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (currentDestination) {

        // -----------------------------------------------------
        // KASAM ANA EKRANI
        // -----------------------------------------------------

        VaultDestination.VAULT -> {

            VaultScreen(

                onHomeClick = onHomeClick,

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

                    when (moduleId) {

                        // =====================================
                        // SON İSTEKLER
                        // =====================================

                        "last_wishes" -> {

                            currentDestination =
                                VaultDestination.LAST_WISHES
                        }


                        // =====================================
                        // MESAJLAR
                        // =====================================

                        "messages" -> {

                            currentDestination =
                                VaultDestination.MESSAGES
                        }


                        // =====================================
                        // BELGELER
                        // =====================================

                        "documents" -> {

                            currentDestination =
                                VaultDestination.DOCUMENTS
                        }


                        else -> {

                            // Diğer kategoriler hazırlandıkça
                            // buraya eklenecek.
                        }
                    }
                }
            )
        }


        // -----------------------------------------------------
        // SON İSTEKLER
        // -----------------------------------------------------

        VaultDestination.LAST_WISHES -> {

            LastWishesCoordinator(

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }


        // -----------------------------------------------------
        // MESAJLAR
        // -----------------------------------------------------

        VaultDestination.MESSAGES -> {

            MessagesCoordinator(

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }


        // -----------------------------------------------------
        // BELGELER
        // -----------------------------------------------------

        VaultDestination.DOCUMENTS -> {

            DocumentsCoordinator(

                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }
    }
}


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    name = "Vault Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun VaultCoordinatorPreview() {

    AfterLifeVaultTheme {

        VaultCoordinator(
            onHomeClick = {},
            onAddVaultItemClick = {},
            onTrustedContactsClick = {},
            onProfileClick = {}
        )
    }
}