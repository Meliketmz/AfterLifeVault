package com.afterlifevault.app.ui.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.login.ServerAccountProfile
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultOnBackground
import com.afterlifevault.app.ui.theme.VaultOnSurface
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
internal fun ProfileScreen(
    account: ServerAccountProfile?,
    demoName: String?,
    onHome: () -> Unit,
    onSignOut: () -> Unit,
) {
    val name = account?.name ?: if (account == null) demoName else null
    AppBackground {
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onHome) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Ana sayfaya dön", tint = VaultPrimary)
                }
                Text("Profil", style = MaterialTheme.typography.headlineSmall, color = VaultOnBackground)
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Default.AccountCircle, null, Modifier.size(52.dp), tint = VaultPrimary)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(name ?: "Hesabım", style = MaterialTheme.typography.titleLarge, color = VaultOnBackground)
                    Text(if (account == null) "Yerel demo" else "Sunucu hesabı", color = VaultPrimary)
                }
            }

            ProfileSection("Hesap bilgileri") {
                ProfileValue("Ad soyad", name ?: "Bilgi bulunmuyor")
                ProfileValue("E-posta", account?.email ?: "Yerel demoda kullanılmıyor")
                ProfileValue("Hesap durumu", if (account == null) "Yerel profil" else "E-posta doğrulandı")
            }
            ProfileSection("Güvenlik ve oturum") {
                if (account != null) {
                    ProfileValue("Oturum durumu", "Açık")
                    ProfileValue("Geçerlilik bitişi", formatSessionExpiry(account.expiresAtMillis))
                    Text("Oturum cihazda Android Keystore ile şifrelenir.", color = VaultOnSurface)
                } else {
                    ProfileValue("Oturum durumu", "Yerel demo oturumu")
                    Text("Yerel kasaya uygulamada belirlediğin parolayla erişilir.", color = VaultOnSurface)
                }
            }
            Button(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = VaultPrimary, contentColor = VaultDarkBg),
            ) { Text("Oturumu kapat") }
            OutlinedButton(onClick = onHome, modifier = Modifier.fillMaxWidth()) {
                Text("Ana sayfaya dön", color = VaultPrimary)
            }
        }
    }
}

@Composable
private fun ProfileSection(title: String, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = VaultSurface.copy(alpha = 0.94f),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = VaultPrimary)
            content()
        }
    }
}

@Composable
private fun ProfileValue(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = VaultOnSurface)
        Text(value, style = MaterialTheme.typography.bodyLarge, color = VaultOnBackground)
    }
}

private fun formatSessionExpiry(millis: Long): String =
    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(millis))
