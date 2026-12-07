package com.afterlifevault.app.ui.login

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface
import com.afterlifevault.app.data.AccountHttpException
import kotlinx.coroutines.launch
import java.io.IOException
import java.net.SocketTimeoutException
import java.util.UUID

@Composable
fun InviteCodeScreen(
    modifier: Modifier = Modifier,
    verify: (suspend (UUID, String) -> Unit)? = null,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var invitationId by remember { mutableStateOf("") }
    var inviteCode by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var verified by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val id = runCatching { UUID.fromString(invitationId.trim()) }.getOrNull()
        ?.takeIf { it.toString().equals(invitationId.trim(), ignoreCase = true) }
    BackHandler(onBack = onBack)

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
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
                .align(Alignment.Center)
                .padding(top = 40.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Davet Doğrulama",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = VaultPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "E-postadaki davet kimliğini ve altı haneli kodu girin.",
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
                    if (verified) {
                        Text("Davet doğrulandı.", color = VaultPrimary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("E-posta adresiniz doğrulandı. Emanet erişimi bu işlemle açılmaz.", color = Color.White)
                        return@Column
                    }
                    OutlinedTextField(
                        value = invitationId,
                        onValueChange = { invitationId = it.take(40) },
                        modifier = Modifier.fillMaxWidth().testTag("invitation-id"),
                        enabled = !busy,
                        label = { Text("Davet kimliği") },
                        singleLine = true,
                        colors = getCustomTextFieldColors(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = inviteCode,
                        onValueChange = { inviteCode = it.filter { char -> char in '0'..'9' }.take(6) },
                        modifier = Modifier.fillMaxWidth().testTag("invitation-code"),
                        enabled = !busy,
                        label = { Text("Altı haneli kod") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Default.VpnKey, contentDescription = null, tint = VaultPrimary)
                        },
                        colors = getCustomTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    if (verify == null) Text("Davet doğrulaması bu ortamda kullanılamıyor.", color = Color.White)
                    error?.let { Text(it, color = Color(0xFFFF6B6B)) }

                    Button(
                        onClick = {
                            val action = verify ?: return@Button
                            val target = id ?: return@Button
                            busy = true
                            error = null
                            scope.launch {
                                try {
                                    action(target, inviteCode)
                                    inviteCode = ""
                                    invitationId = ""
                                    verified = true
                                } catch (failure: AccountHttpException) {
                                    error = if (failure.statusCode == 400 || failure.statusCode == 422) {
                                        "Davet kodu geçersiz, süresi dolmuş veya kullanılmış."
                                    } else "Davet şu anda doğrulanamadı."
                                } catch (_: SocketTimeoutException) {
                                    error = "Bağlantı zaman aşımına uğradı."
                                } catch (_: IOException) {
                                    error = "Sunucuya bağlanılamadı. Yeniden dene."
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = verify != null && id != null && inviteCode.length == 6 && !busy,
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
                            text = if (busy) "Doğrulanıyor…" else "Doğrula",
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
