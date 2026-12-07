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
import androidx.compose.material3.TextButton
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
    approve: (suspend (UUID, UUID, String) -> Unit)? = null,
    onRecipientRelease: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isApproval by remember { mutableStateOf(false) }
    var eventIdText by remember { mutableStateOf("") }
    var invitationId by remember { mutableStateOf("") }
    var inviteCode by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var verified by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val id = parseCodeId(invitationId)
    val eventId = parseCodeId(eventIdText)
    val codeLength = if (isApproval) 12 else 6
    val available = if (isApproval) approve != null else verify != null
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
                text = if (isApproval) "Vekil Onayı" else "Davet Doğrulama",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = VaultPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = if (isApproval) "E-postadaki olay kimliğini, onay kimliğini ve kodu girin."
                else "E-postadaki davet kimliğini ve altı haneli kodu girin.",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            TextButton(
                onClick = {
                    isApproval = !isApproval
                    eventIdText = ""
                    invitationId = ""
                    inviteCode = ""
                    verified = false
                    error = null
                },
                enabled = !busy,
            ) { Text(if (isApproval) "Davet Doğrulama" else "Vekil Onayı") }
            if (onRecipientRelease != null) {
                TextButton(onClick = onRecipientRelease, enabled = !busy) { Text("Alıcı Açılımı") }
            }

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
                        Text(if (isApproval) "Vekil onayı kaydedildi." else "Davet doğrulandı.",
                            color = VaultPrimary, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(if (isApproval) "Emanet erişimi bu işlemle açılmaz."
                        else "E-posta adresiniz doğrulandı. Emanet erişimi bu işlemle açılmaz.", color = Color.White)
                        return@Column
                    }
                    if (isApproval) {
                        OutlinedTextField(
                            value = eventIdText, onValueChange = { eventIdText = it.take(40) },
                            modifier = Modifier.fillMaxWidth().testTag("approval-event-id"),
                            enabled = !busy, label = { Text("Olay kimliği") }, singleLine = true,
                            colors = getCustomTextFieldColors(),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    OutlinedTextField(
                        value = invitationId,
                        onValueChange = { invitationId = it.take(40) },
                        modifier = Modifier.fillMaxWidth().testTag("invitation-id"),
                        enabled = !busy,
                        label = { Text(if (isApproval) "Onay kimliği" else "Davet kimliği") },
                        singleLine = true,
                        colors = getCustomTextFieldColors(),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = inviteCode,
                        onValueChange = { inviteCode = it.filter { char -> char in '0'..'9' }.take(codeLength) },
                        modifier = Modifier.fillMaxWidth().testTag("invitation-code"),
                        enabled = !busy,
                        label = { Text(if (isApproval) "12 haneli onay kodu" else "Altı haneli kod") },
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
                    if (!available) Text("Doğrulama bu ortamda kullanılamıyor.", color = Color.White)
                    error?.let { Text(it, color = Color(0xFFFF6B6B)) }

                    Button(
                        onClick = {
                            val target = id ?: return@Button
                            busy = true
                            error = null
                            scope.launch {
                                try {
                                    if (isApproval) checkNotNull(approve)(checkNotNull(eventId), target, inviteCode)
                                    else checkNotNull(verify)(target, inviteCode)
                                    eventIdText = ""
                                    inviteCode = ""
                                    invitationId = ""
                                    verified = true
                                } catch (failure: AccountHttpException) {
                                    error = if (failure.statusCode == 400 || failure.statusCode == 422) {
                                        "Kod geçersiz, süresi dolmuş veya kullanılmış."
                                    } else "Kod şu anda doğrulanamadı."
                                } catch (_: SocketTimeoutException) {
                                    error = "Bağlantı zaman aşımına uğradı."
                                } catch (_: IOException) {
                                    error = "Sunucuya bağlanılamadı. Yeniden dene."
                                } finally {
                                    busy = false
                                }
                            }
                        },
                        enabled = available && id != null && (!isApproval || eventId != null) &&
                            inviteCode.length == codeLength && !busy,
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

private fun parseCodeId(input: String): UUID? = runCatching { UUID.fromString(input.trim()) }.getOrNull()
    ?.takeIf { it.toString().equals(input.trim(), ignoreCase = true) }

@Preview(showBackground = true)
@Composable
fun InviteCodeScreenPreview() {
    AfterLifeVaultTheme {
        InviteCodeScreen(onBack = {})
    }
}
