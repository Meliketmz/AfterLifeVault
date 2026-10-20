package com.afterlifevault.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.afterlifevault.app.ui.login.AuthCoordinator
import com.afterlifevault.app.ui.main.MainCoordinator
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            AfterLifeVaultTheme {

                // =================================================
                // UYGULAMANIN ANA AUTH DURUMU
                // =================================================
                //
                // false:
                // Kullanıcı henüz doğrulanmadı.
                //
                // true:
                // Kullanıcı doğru parola ile giriş yaptı.
                //
                // rememberSaveable sayesinde ekran yeniden
                // oluşturulursa oturum durumu korunur.
                // =================================================

                var isAuthenticated by rememberSaveable {
                    mutableStateOf(false)
                }


                // =================================================
                // GİRİŞ BAŞARILIYSA ANA UYGULAMA
                // =================================================

                if (isAuthenticated) {

                    MainCoordinator()

                } else {

                    // =============================================
                    // GİRİŞ YAPILMADIYSA AUTH AKIŞI
                    // =============================================

                    Scaffold(
                        modifier = Modifier.fillMaxSize()
                    ) { innerPadding ->

                        AuthCoordinator(
                            modifier = Modifier.padding(innerPadding),

                            onAuthenticated = {

                                // Şifre doğrulaması başarılı olduğunda
                                // AuthCoordinator burayı çağırır.
                                //
                                // Bu değer true olunca Compose otomatik
                                // olarak AuthCoordinator yerine
                                // MainCoordinator ekranını gösterir.

                                isAuthenticated = true
                            }
                        )
                    }
                }
            }
        }
    }
}