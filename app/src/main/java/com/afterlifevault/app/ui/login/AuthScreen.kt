package com.afterlifevault.app.ui.login

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.R
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme

enum class AuthRoute {
    Welcome,
    CreateProfile,
    Login,
    InviteCode
}

@Composable
fun AuthCoordinator(
    modifier: Modifier = Modifier,
    // TODO: Bu deger ileride ViewModel veya DataStore üzerinden gelecek
    hasExistingProfile: Boolean = false 
) {
    var currentRoute by remember { mutableStateOf(AuthRoute.Welcome) }

    Box(modifier = modifier.fillMaxSize()) {
        // Ortak Arka Plan Görseli (background.svg'den dönüştürüldü)
        Image(
            painter = painterResource(id = R.drawable.login_background),
            contentDescription = "Vault Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        
        // Metinlerin okunabilirliğini artırmak için yarı saydam karartma
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF071B2E).copy(alpha = 0.6f))
        )

        Crossfade(targetState = currentRoute, label = "AuthRouting") { route ->
            when (route) {
                AuthRoute.Welcome -> {
                    WelcomeSelectionScreen(
                        onUseVaultClick = {
                            if (hasExistingProfile) {
                                currentRoute = AuthRoute.Login
                            } else {
                                currentRoute = AuthRoute.CreateProfile
                            }
                        },
                        onInviteClick = {
                            currentRoute = AuthRoute.InviteCode
                        }
                    )
                }
                AuthRoute.CreateProfile -> {
                    CreateProfileScreen(
                        onProfileCreated = {
                            // Profil olusturulduktan sonra girise yonlendir
                            currentRoute = AuthRoute.Login
                        },
                        onBack = { currentRoute = AuthRoute.Welcome }
                    )
                }
                AuthRoute.Login -> {
                    LoginScreen(
                        onBack = { currentRoute = AuthRoute.Welcome }
                    )
                }
                AuthRoute.InviteCode -> {
                    InviteCodeScreen(
                        onBack = { currentRoute = AuthRoute.Welcome }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthCoordinatorPreview() {
    AfterLifeVaultTheme {
        AuthCoordinator()
    }
}
