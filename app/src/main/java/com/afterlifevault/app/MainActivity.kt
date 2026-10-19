package com.afterlifevault.app

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.afterlifevault.app.ui.home.HomeScreen
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            AfterLifeVaultTheme {

                HomeScreen(

                    // Emanet kartı veya Kasam
                    onVaultClick = {
                        showTestMessage(
                            "Kasam sayfası açılacak"
                        )
                    },

                    // Vekiller
                    onTrustedContactsClick = {
                        showTestMessage(
                            "Vekiller sayfası açılacak"
                        )
                    },

                    // Tümünü Gör
                    onViewAllVaultItemsClick = {
                        showTestMessage(
                            "Tüm emanetler açılacak"
                        )
                    },

                    // Tek bir emanet
                    onVaultItemClick = { vaultId ->
                        showTestMessage(
                            "Emanet seçildi: $vaultId"
                        )
                    },

                    // Ana Sayfa
                    onHomeClick = {
                        showTestMessage(
                            "Ana Sayfadasınız"
                        )
                    },

                    // Yeni emanet
                    onAddVaultItemClick = {
                        showTestMessage(
                            "Yeni Emanet ekranı açılacak"
                        )
                    },

                    // Profil
                    onProfileClick = {
                        showTestMessage(
                            "Profil sayfası açılacak"
                        )
                    }
                )
            }
        }
    }

    private fun showTestMessage(message: String) {

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()
    }
}