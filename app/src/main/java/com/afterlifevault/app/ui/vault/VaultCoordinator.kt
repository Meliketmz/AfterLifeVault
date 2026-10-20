package com.afterlifevault.app.ui.vault

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.messages.MessagesCoordinator
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme


// =============================================================
// KASA MODÜLÜ İÇİN EKRANLAR
// =============================================================

private enum class VaultDestination {
    VAULT,
    MESSAGES
}


// =============================================================
// KASA MODÜLÜNÜ YÖNETEN COORDINATOR
//
// Şimdilik:
// Kasam → Mesajlar
// Mesajlar → Kasam
//
// bağlantısını yönetiyor.
//
// Diğer kategoriler hazırlandıkça buraya eklenecek.
// =============================================================

@Composable
fun VaultCoordinator(
    onHomeClick: () -> Unit = {},
    onAddVaultItemClick: () -> Unit = {},
    onTrustedContactsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    // ---------------------------------------------------------
    // ŞU ANDA HANGİ EKRANDAYIZ?
    // ---------------------------------------------------------

    var currentDestination by remember {
        mutableStateOf(VaultDestination.VAULT)
    }


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (currentDestination) {

        // -----------------------------------------------------
        // KASAM
        // -----------------------------------------------------

        VaultDestination.VAULT -> {

            VaultScreen(

                // Alt menü - Ana Sayfa
                onHomeClick = onHomeClick,

                // Zaten Kasam ekranındayız.
                onVaultClick = {
                    currentDestination =
                        VaultDestination.VAULT
                },

                // Ortadaki + butonu
                onAddVaultItemClick =
                    onAddVaultItemClick,

                // Alt menü - Vekiller
                onTrustedContactsClick =
                    onTrustedContactsClick,

                // Alt menü - Profil
                onProfileClick =
                    onProfileClick,

                // ---------------------------------------------
                // KASAM KATEGORİLERİ
                // ---------------------------------------------

                onModuleClick = { moduleId ->

                    when (moduleId) {

                        // MESAJLAR
                        "messages" -> {

                            currentDestination =
                                VaultDestination.MESSAGES
                        }


                        // Diğer kategorilerin ekranlarını
                        // hazırladığımızda buraya eklenecek.
                        else -> {
                            // Şimdilik işlem yok.
                        }
                    }
                }
            )
        }


        // -----------------------------------------------------
        // MESAJLAR MODÜLÜ
        // -----------------------------------------------------

        VaultDestination.MESSAGES -> {

            MessagesCoordinator(

                // Mesajlar ekranındaki geri butonuna
                // basıldığında tekrar Kasam açılır.
                onBackToVault = {

                    currentDestination =
                        VaultDestination.VAULT
                }
            )
        }
    }
}


// =============================================================
// KASAM → MESAJLAR AKIŞINI TEST ETMEK İÇİN PREVIEW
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