package com.afterlifevault.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = VaultPrimary,
    secondary = VaultSecondary,
    background = VaultDarkBg,
    surface = VaultSurface,
    onPrimary = VaultOnPrimary,
    onBackground = VaultOnBackground,
    onSurface = VaultOnSurface
)

@Composable
fun AfterLifeVaultTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
