package com.afterlifevault.app.ui.login

import com.afterlifevault.app.BuildConfig
import com.afterlifevault.app.data.BackendAccountClient
import com.afterlifevault.app.data.RecipientReleaseClient
import android.os.SystemClock

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.afterlifevault.app.R
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme


// ============================================================
// AUTH EKRANLARI
// ============================================================

enum class AuthRoute {
    Welcome,
    CreateProfile,
    Login,
    InviteCode,
    RecipientRelease,
    RemoteAccount
}


// ============================================================
// AUTH COORDINATOR
// ============================================================

@Composable
internal fun AuthCoordinator(
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel(),
    remoteAccount: RemoteAccountViewModel? = null,

    // Şifre doğru olduğunda MainActivity'ye haber verir.
    onAuthenticated: () -> Unit = {},
    onRemoteAccountVisibilityChanged: (Boolean) -> Unit = {},
) {

    // Kullanıcının daha önce profil oluşturup oluşturmadığını dinler.
    val hasProfile by viewModel.hasProfileState.collectAsState()

    // Auth içerisindeki aktif ekran.
    var currentRoute by remember {
        mutableStateOf(AuthRoute.Welcome)
    }


    // ========================================================
    // ORTAK AUTH ARKA PLANI
    // ========================================================

    Box(
        modifier = modifier.fillMaxSize()
    ) {

        // Ortak arka plan görseli
        Image(
            painter = painterResource(
                id = R.drawable.login_background
            ),
            contentDescription = "Vault Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Arka plan karartma katmanı
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color(0xFF071B2E).copy(alpha = 0.6f)
                )
        )


        // ====================================================
        // AUTH SAYFA GEÇİŞLERİ
        // ====================================================

        Crossfade(
            targetState = currentRoute,
            label = "AuthRouting"
        ) { route ->

            when (route) {

                // ------------------------------------------------
                // KARŞILAMA EKRANI
                // ------------------------------------------------

                AuthRoute.Welcome -> {

                    WelcomeSelectionScreen(

                        onUseVaultClick = {

                            if (hasProfile) {
                                // Profil daha önce oluşturulmuşsa
                                // doğrudan login ekranına gider.
                                currentRoute = AuthRoute.Login
                            } else {
                                // Profil yoksa önce profil oluşturulur.
                                currentRoute = AuthRoute.CreateProfile
                            }
                        },

                        onInviteClick = {
                            currentRoute = AuthRoute.InviteCode
                        },
                        onRemoteAccountClick = if (remoteAccount != null) {
                            {
                                onRemoteAccountVisibilityChanged(true)
                                currentRoute = AuthRoute.RemoteAccount
                            }
                        } else {
                            null
                        },
                    )
                }


                // ------------------------------------------------
                // PROFİL OLUŞTURMA
                // ------------------------------------------------

                AuthRoute.CreateProfile -> {

                    CreateProfileScreen(

                        onProfileCreated = {
                                firstName,
                                lastName,
                                rawPassword ->

                            // Profil güvenli repository üzerinden kaydedilir.
                            viewModel.createProfile(
                                firstName = firstName,
                                lastName = lastName,
                                rawPassword = rawPassword
                            ) {

                                // Profil oluşturulduktan sonra
                                // kullanıcı Login ekranına yönlendirilir.
                                currentRoute = AuthRoute.Login
                            }
                        },

                        onBack = {
                            currentRoute = AuthRoute.Welcome
                        }
                    )
                }


                // ------------------------------------------------
                // LOGIN
                // ------------------------------------------------

                AuthRoute.Login -> {

                    LoginScreen(

                        onLoginVerify = { inputPassword ->

                            // AuthViewModel şifreyi doğrular.
                            val success =
                                viewModel.verifyPassword(inputPassword)

                            // Şifre doğruysa auth akışı tamamlanır.
                            if (success) {
                                onAuthenticated()
                            }

                            // LoginScreen bu sonucu da kullanır.
                            // false ise kendi hata mesajını gösterir.
                            success
                        },

                        onBack = {
                            currentRoute = AuthRoute.Welcome
                        }
                    )
                }


                // ------------------------------------------------
                // DAVET KODU
                // ------------------------------------------------

                AuthRoute.InviteCode -> {
                    val client = remember {
                        BuildConfig.API_BASE_URL.takeIf { it.isNotBlank() }?.let { BackendAccountClient(it) }
                    }
                    InviteCodeScreen(
                        verify = client?.let { it::verifyPersonInvitation },
                        approve = client?.let { it::submitActivityApproval },
                        onRecipientRelease = if (BuildConfig.VAULT_RECOVERY_TEST_ENABLED && client != null) {
                            { currentRoute = AuthRoute.RecipientRelease }
                        } else null,
                        onBack = {
                            currentRoute = AuthRoute.Welcome
                        }
                    )
                }

                AuthRoute.RecipientRelease -> {
                    val client = remember {
                        RecipientReleaseClient(BackendAccountClient(BuildConfig.API_BASE_URL),
                            elapsedMillis = SystemClock::elapsedRealtime)
                    }
                    RecipientReleaseScreen(client, onBack = { currentRoute = AuthRoute.InviteCode })
                }

                AuthRoute.RemoteAccount -> {
                    if (remoteAccount != null) {
                        RemoteAccountScreen(
                            onBack = {
                                onRemoteAccountVisibilityChanged(false)
                                currentRoute = AuthRoute.Welcome
                            },
                            account = remoteAccount,
                        )
                    }
                }
            }
        }
    }
}


// ============================================================
// PREVIEW
// ============================================================

@Preview(showBackground = true)
@Composable
fun AuthCoordinatorPreview() {

    AfterLifeVaultTheme {
        AuthCoordinator()
    }
}
