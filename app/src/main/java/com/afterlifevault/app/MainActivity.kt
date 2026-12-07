package com.afterlifevault.app

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.afterlifevault.app.data.BackendHealthClient
import com.afterlifevault.app.ui.login.AuthCoordinator
import com.afterlifevault.app.ui.login.RemoteAccountViewModel
import com.afterlifevault.app.ui.main.MainCoordinator
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import kotlinx.coroutines.launch

private const val BACKEND_HEALTH_ACTION = "com.afterlifevault.app.CHECK_BACKEND_HEALTH"
private const val BACKEND_HEALTH_LOG_TAG = "AfterLifeHealth"


class MainActivity : ComponentActivity() {
    private val remoteAccount: RemoteAccountViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (savedInstanceState == null) checkBackendHealth(intent)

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
                            remoteAccount = if (BuildConfig.API_BASE_URL.isNotBlank()) remoteAccount else null,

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

    override fun onResume() {
        super.onResume()
        if (BuildConfig.API_BASE_URL.isNotBlank()) remoteAccount.onForeground()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        checkBackendHealth(intent)
    }

    private fun checkBackendHealth(intent: Intent) {
        if (!BuildConfig.DEBUG || intent.action != BACKEND_HEALTH_ACTION) return

        lifecycleScope.launch {
            val result = BackendHealthClient(BuildConfig.API_BASE_URL).check()
            Log.i(BACKEND_HEALTH_LOG_TAG, result.toString())
        }
    }
}
