package com.afterlifevault.app.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface

@Composable
fun InviteCodeScreen(
    modifier: Modifier = Modifier,
    onBack: () -> Unit
) {
    var inviteCode by remember { mutableStateOf("") }
    var hasAttemptedSubmit by remember { mutableStateOf(false) }

    val isCodeValid = inviteCode.trim().length >= 8
    val showCodeError = hasAttemptedSubmit && !isCodeValid

    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        // Geri Butonu
        IconButton(
            onClick = onBack,
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Geri",
                tint = VaultPrimary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Erişim Kodu",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = VaultPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Size iletilen davet kodunu veya erişim anahtarını girin",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = VaultSurface.copy(alpha = 0.85f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = inviteCode,
                        onValueChange = { inviteCode = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Davet / Erişim Kodu") },
                        placeholder = { Text("XXXX-XXXX-XXXX") },
                        singleLine = true,
                        isError = showCodeError,
                        supportingText = {
                            if (showCodeError) {
                                Text(
                                    text = "Davet kodu en az 8 haneli olmalıdır",
                                    color = Color(0xFFFF6B6B),
                                    fontSize = 12.sp
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Default.VpnKey, contentDescription = null, tint = VaultPrimary)
                        },
                        colors = getCustomTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            hasAttemptedSubmit = true
                            if (isCodeValid) {
                                // Kod Doğrulama İşlemi
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VaultPrimary,
                            contentColor = VaultDarkBg
                        )
                    ) {
                        Text(
                            text = "Doğrula",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun InviteCodeScreenPreview() {
    AfterLifeVaultTheme {
        InviteCodeScreen(onBack = {})
    }
}
