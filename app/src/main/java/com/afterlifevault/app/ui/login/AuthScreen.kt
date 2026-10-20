package com.afterlifevault.app.ui.login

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

enum class AuthRoute {
    Welcome,
    CreateProfile,
    Login,
    InviteCode
}

@Composable
fun AuthCoordinator(
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel()
) {
    val hasProfile by viewModel.hasProfileState.collectAsState()
    var currentRoute by remember { mutableStateOf(AuthRoute.Welcome) }

    Box(modifier = modifier.fillMaxSize()) {
        // Ortak Arka Plan Görseli
        Image(
            painter = painterResource(id = R.drawable.login_background),
            contentDescription = "Vault Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Karartma katmani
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
                            if (hasProfile) {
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
                        onProfileCreated = { firstName, lastName, rawPassword ->
                            // Jetpack DataStore ve EncryptedSharedPreferences ile kaydet
                            viewModel.createProfile(firstName, lastName, rawPassword) {
                                currentRoute = AuthRoute.Login
                            }
                        },
                        onBack = { currentRoute = AuthRoute.Welcome }
                    )
                }
                AuthRoute.Login -> {
                    LoginScreen(
                        onLoginVerify = { inputPassword ->
                            viewModel.verifyPassword(inputPassword)
                        },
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
