package com.afterlifevault.app.ui.login

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultOnBackground
import com.afterlifevault.app.ui.theme.VaultPrimary

@Composable
internal fun RemoteAccountScreen(
    onBack: () -> Unit,
    account: RemoteAccountViewModel,
) {
    BackHandler(onBack = onBack)
    val step = account.step
    val signedInEmail = account.signedInEmail
    Box(Modifier.fillMaxSize().imePadding(), contentAlignment = Alignment.Center) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                if (signedInEmail != null) "Sunucu oturumu açık" else when (step) {
                    RemoteAccountStep.Login -> "Sunucu hesabına giriş"
                    RemoteAccountStep.RequestCode, RemoteAccountStep.ConfirmCode -> "E-posta doğrulama"
                    RemoteAccountStep.Register -> "Sunucu hesabı oluştur"
                },
                color = VaultPrimary,
                style = MaterialTheme.typography.headlineSmall,
            )
            if (signedInEmail != null) {
                Text(signedInEmail, color = VaultOnBackground)
                AccountButton("Oturumu kapat", !account.busy, account::logout)
            } else key(step) {
                val enabled = !account.busy
                when (step) {
                    RemoteAccountStep.Login -> {
                        var email by remember { mutableStateOf(account.email) }
                        var password by remember { mutableStateOf("") }
                        AccountField(email, { email = it }, "E-posta", KeyboardType.Email, enabled)
                        AccountField(password, { password = it }, "Parola", KeyboardType.Password, enabled)
                        AccountButton("Giriş yap", enabled && email.isNotBlank() && password.length in 1..128) {
                            account.login(email, password)
                        }
                        TextButton(onClick = account::showCodeRequest, enabled = enabled) {
                            Text("Hesap oluştur", color = VaultPrimary)
                        }
                        if (account.canRetrySession) {
                            TextButton(onClick = account::retrySession, enabled = enabled) {
                                Text("Oturumu yeniden kontrol et", color = VaultPrimary)
                            }
                        }
                    }
                    RemoteAccountStep.RequestCode -> {
                        var email by remember { mutableStateOf(account.email) }
                        AccountField(email, { email = it }, "E-posta", KeyboardType.Email, enabled)
                        AccountButton("Kod gönder", enabled && email.isNotBlank()) { account.requestCode(email) }
                        TextButton(onClick = account::showLogin, enabled = enabled) {
                            Text("Girişe dön", color = VaultPrimary)
                        }
                    }
                    RemoteAccountStep.ConfirmCode -> {
                        var code by remember { mutableStateOf("") }
                        Text(account.email, color = VaultOnBackground)
                        AccountField(code, { code = it.filter { char -> char in '0'..'9' }.take(6) },
                            "Altı haneli kod", KeyboardType.NumberPassword, enabled)
                        AccountButton("Kodu doğrula", enabled && code.length == 6) { account.confirmCode(code) }
                        TextButton(onClick = account::showCodeRequest, enabled = enabled) {
                            Text("Yeni kod iste", color = VaultPrimary)
                        }
                    }
                    RemoteAccountStep.Register -> {
                        var name by remember { mutableStateOf("") }
                        var password by remember { mutableStateOf("") }
                        Text(account.email, color = VaultOnBackground)
                        AccountField(name, { name = it }, "Ad soyad", KeyboardType.Text, enabled)
                        AccountField(password, { password = it }, "Parola (en az 12 karakter)",
                            KeyboardType.Password, enabled)
                        AccountButton("Kaydı tamamla", enabled && name.trim().length in 1..150 &&
                            password.length in 12..128) { account.register(name, password) }
                    }
                }
            }
            if (account.busy) Text("İşlem sürüyor…", color = VaultOnBackground)
            account.message?.let { Text(it, color = VaultOnBackground) }
            TextButton(onClick = onBack) { Text("Karşılamaya dön", color = VaultPrimary) }
        }
    }
}

@Composable
private fun AccountField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    keyboard: KeyboardType,
    enabled: Boolean,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        visualTransformation = if (keyboard == KeyboardType.Password || keyboard == KeyboardType.NumberPassword) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = VaultOnBackground,
            unfocusedTextColor = VaultOnBackground,
            focusedBorderColor = VaultPrimary,
            unfocusedBorderColor = VaultPrimary.copy(alpha = 0.6f),
            focusedLabelColor = VaultPrimary,
            unfocusedLabelColor = VaultOnBackground,
        ),
    )
}

@Composable
private fun AccountButton(label: String, enabled: Boolean, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = VaultPrimary, contentColor = VaultDarkBg),
    ) {
        Text(label)
    }
}
