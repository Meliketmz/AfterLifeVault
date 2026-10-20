package com.afterlifevault.app.ui.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface

@Composable
fun CreateProfileScreen(
    modifier: Modifier = Modifier,
    onProfileCreated: (String, String, String) -> Unit,
    onBack: () -> Unit
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirm by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var hasAttemptedSubmit by remember { mutableStateOf(false) }

    // Doğrulama Kuralları
    val isFirstNameValid = firstName.trim().length >= 2
    val isLastNameValid = lastName.trim().length >= 2

    val hasMinLength = password.length >= 12
    val hasUppercase = password.any { it.isUpperCase() }
    val hasLowercase = password.any { it.isLowerCase() }
    val hasSpecialChar = password.any { !it.isLetterOrDigit() }
    val isPasswordValid = hasMinLength && hasUppercase && hasLowercase && hasSpecialChar

    val isPasswordConfirmValid = passwordConfirm.isNotEmpty() && passwordConfirm == password

    val isFormValid = isFirstNameValid && isLastNameValid && isPasswordValid && isPasswordConfirmValid

    val scrollState = rememberScrollState()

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
                .align(Alignment.Center)
                .verticalScroll(scrollState),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Kasanızı Oluşturun",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = VaultPrimary
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Verileriniz cihazınızda güvenle şifrelenir",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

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
                    // Ad Girdisi
                    val showFirstNameError = hasAttemptedSubmit && !isFirstNameValid
                    OutlinedTextField(
                        value = firstName,
                        onValueChange = { firstName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Adınız") },
                        singleLine = true,
                        isError = showFirstNameError,
                        supportingText = {
                            if (showFirstNameError) {
                                Text("Ad en az 2 karakter olmalıdır", color = Color(0xFFFF6B6B), fontSize = 12.sp)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = VaultPrimary)
                        },
                        colors = getCustomTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Soyad Girdisi
                    val showLastNameError = hasAttemptedSubmit && !isLastNameValid
                    OutlinedTextField(
                        value = lastName,
                        onValueChange = { lastName = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Soyadınız") },
                        singleLine = true,
                        isError = showLastNameError,
                        supportingText = {
                            if (showLastNameError) {
                                Text("Soyad en az 2 karakter olmalıdır", color = Color(0xFFFF6B6B), fontSize = 12.sp)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = VaultPrimary)
                        },
                        colors = getCustomTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Parola Girdisi
                    val showPasswordError = (hasAttemptedSubmit || password.isNotEmpty()) && !isPasswordValid
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Parola") },
                        singleLine = true,
                        isError = showPasswordError,
                        supportingText = {
                            if (showPasswordError) {
                                val errorMessages = mutableListOf<String>()
                                if (!hasMinLength) errorMessages.add("en az 12 karakter")
                                if (!hasUppercase) errorMessages.add("1 büyük harf")
                                if (!hasLowercase) errorMessages.add("1 küçük harf")
                                if (!hasSpecialChar) errorMessages.add("1 özel karakter")
                                Text(
                                    text = "Parola " + errorMessages.joinToString(", ") + " içermelidir.",
                                    color = Color(0xFFFF6B6B),
                                    fontSize = 12.sp
                                )
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = VaultPrimary)
                        },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = getCustomTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Parola Tekrar
                    val showConfirmError = (hasAttemptedSubmit || passwordConfirm.isNotEmpty()) && !isPasswordConfirmValid
                    OutlinedTextField(
                        value = passwordConfirm,
                        onValueChange = { passwordConfirm = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Parola Tekrar") },
                        singleLine = true,
                        isError = showConfirmError,
                        supportingText = {
                            if (showConfirmError) {
                                Text("Parolalar birbiriyle eşleşmiyor", color = Color(0xFFFF6B6B), fontSize = 12.sp)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = VaultPrimary)
                        },
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = getCustomTextFieldColors()
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    // Kaydet Butonu
                    Button(
                        onClick = {
                            hasAttemptedSubmit = true
                            if (isFormValid) {
                                onProfileCreated(firstName, lastName, password)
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
                            text = "Profilimi Oluştur",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun getCustomTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = VaultPrimary,
    unfocusedBorderColor = Color.Gray.copy(alpha = 0.4f),
    focusedLabelColor = VaultPrimary,
    unfocusedLabelColor = Color.Gray,
    focusedTextColor = MaterialTheme.colorScheme.onBackground,
    unfocusedTextColor = MaterialTheme.colorScheme.onBackground
)

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun CreateProfileScreenPreview() {
    com.afterlifevault.app.ui.theme.AfterLifeVaultTheme {
        CreateProfileScreen(onProfileCreated = { _, _, _ -> }, onBack = {})
    }
}
