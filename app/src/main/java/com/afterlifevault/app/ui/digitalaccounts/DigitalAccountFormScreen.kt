package com.afterlifevault.app.ui.digitalaccounts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


@Composable
fun DigitalAccountFormScreen(
    existingAccount: DigitalAccountItem? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (
        title: String,
        platform: String,
        accountIdentifier: String,
        recipient: String,
        instructions: String
    ) -> Unit = { _, _, _, _, _ -> }
) {

    val isEditMode =
        existingAccount != null


    var title by remember(
        existingAccount?.id
    ) {

        mutableStateOf(
            existingAccount
                ?.title
                .orEmpty()
        )
    }


    var platform by remember(
        existingAccount?.id
    ) {

        mutableStateOf(
            existingAccount
                ?.platform
                ?: DigitalAccountPlatforms
                    .items
                    .first()
        )
    }


    var accountIdentifier by remember(
        existingAccount?.id
    ) {

        mutableStateOf(
            existingAccount
                ?.accountIdentifier
                .orEmpty()
        )
    }


    var recipient by remember(
        existingAccount?.id
    ) {

        mutableStateOf(
            existingAccount
                ?.recipient
                .orEmpty()
        )
    }


    var instructions by remember(
        existingAccount?.id
    ) {

        mutableStateOf(
            existingAccount
                ?.instructions
                .orEmpty()
        )
    }


    var showPlatformMenu by remember {
        mutableStateOf(false)
    }


    var hasAttemptedSubmit by remember {
        mutableStateOf(false)
    }


    val isTitleValid =
        title
            .trim()
            .isNotEmpty()


    val isRecipientValid =
        recipient
            .trim()
            .isNotEmpty()


    val isInstructionsValid =
        instructions
            .trim()
            .isNotEmpty()


    val isFormValid =
        isTitleValid &&
                isRecipientValid &&
                isInstructionsValid


    AppBackground {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    horizontal = 16.dp,
                    vertical = 14.dp
                )
        ) {

            // =================================================
            // ÜST BAŞLIK
            // =================================================

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                IconButton(
                    onClick =
                        onBackClick
                ) {

                    Icon(
                        imageVector =
                            Icons.AutoMirrored
                                .Filled
                                .ArrowBack,
                        contentDescription =
                            "Geri",
                        tint =
                            VaultPrimary
                    )
                }


                Column {

                    Text(
                        text =
                            if (
                                isEditMode
                            ) {
                                "Dijital Hesabı Düzenle"
                            } else {
                                "Yeni Dijital Hesap"
                            },
                        fontSize =
                            24.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            Color.White
                    )


                    Text(
                        text =
                            "Hesabın varlığını ve erişim sonrası yapılacak işlemleri belirtin.",
                        fontSize =
                            13.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.65f
                            )
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        20.dp
                    )
            )


            // =================================================
            // FORM
            // =================================================

            Card(
                modifier =
                    Modifier.fillMaxWidth(),
                shape =
                    RoundedCornerShape(
                        18.dp
                    ),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            VaultSurface.copy(
                                alpha = 0.90f
                            )
                    )
            ) {

                Column(
                    modifier =
                        Modifier.padding(
                            18.dp
                        ),
                    verticalArrangement =
                        Arrangement.spacedBy(
                            16.dp
                        )
                ) {

                    // =========================================
                    // BAŞLIK
                    // =========================================

                    OutlinedTextField(
                        value =
                            title,
                        onValueChange = {
                            title = it
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {

                            Text(
                                "Emanet Başlığı"
                            )
                        },
                        placeholder = {

                            Text(
                                "Örn. Ana Google Hesabım"
                            )
                        },
                        singleLine =
                            true,
                        isError =
                            hasAttemptedSubmit &&
                                    !isTitleValid,
                        supportingText = {

                            if (
                                hasAttemptedSubmit &&
                                !isTitleValid
                            ) {

                                Text(
                                    "Başlık boş bırakılamaz."
                                )
                            }
                        },
                        colors =
                            digitalAccountFieldColors(),
                        shape =
                            RoundedCornerShape(
                                12.dp
                            )
                    )


                    // =========================================
                    // PLATFORM
                    // =========================================

                    Column {

                        Text(
                            text =
                                "Platform / Servis",
                            fontSize =
                                12.sp,
                            color =
                                Color.White.copy(
                                    alpha = 0.60f
                                )
                        )


                        Spacer(
                            modifier =
                                Modifier.height(
                                    6.dp
                                )
                        )


                        OutlinedButton(
                            onClick = {

                                showPlatformMenu =
                                    true
                            },
                            modifier =
                                Modifier.fillMaxWidth(),
                            shape =
                                RoundedCornerShape(
                                    12.dp
                                )
                        ) {

                            Text(
                                text =
                                    platform,
                                color =
                                    VaultPrimary
                            )
                        }


                        DropdownMenu(
                            expanded =
                                showPlatformMenu,
                            onDismissRequest = {

                                showPlatformMenu =
                                    false
                            }
                        ) {

                            DigitalAccountPlatforms
                                .items
                                .forEach { item ->

                                    DropdownMenuItem(
                                        text = {

                                            Text(
                                                item
                                            )
                                        },
                                        onClick = {

                                            platform =
                                                item

                                            showPlatformMenu =
                                                false
                                        }
                                    )
                                }
                        }
                    }


                    // =========================================
                    // HESAP TANIMLAYICI
                    // =========================================

                    OutlinedTextField(
                        value =
                            accountIdentifier,
                        onValueChange = {

                            if (
                                it.length <= 250
                            ) {

                                accountIdentifier =
                                    it
                            }
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {

                            Text(
                                "Kullanıcı Adı / E-posta"
                            )
                        },
                        placeholder = {

                            Text(
                                "Örn. @kullanici veya kullanici@example.com"
                            )
                        },
                        singleLine =
                            true,
                        supportingText = {

                            Text(
                                "${accountIdentifier.length} / 250"
                            )
                        },
                        colors =
                            digitalAccountFieldColors(),
                        shape =
                            RoundedCornerShape(
                                12.dp
                            )
                    )


                    // =========================================
                    // ALICI
                    // =========================================

                    OutlinedTextField(
                        value =
                            recipient,
                        onValueChange = {
                            recipient = it
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {

                            Text(
                                "Alıcı"
                            )
                        },
                        placeholder = {

                            Text(
                                "Örn. Elif Temiz"
                            )
                        },
                        singleLine =
                            true,
                        isError =
                            hasAttemptedSubmit &&
                                    !isRecipientValid,
                        supportingText = {

                            if (
                                hasAttemptedSubmit &&
                                !isRecipientValid
                            ) {

                                Text(
                                    "Alıcı boş bırakılamaz."
                                )
                            }
                        },
                        colors =
                            digitalAccountFieldColors(),
                        shape =
                            RoundedCornerShape(
                                12.dp
                            )
                    )


                    // =========================================
                    // TALİMAT
                    // =========================================

                    OutlinedTextField(
                        value =
                            instructions,
                        onValueChange = {

                            if (
                                it.length <= 3000
                            ) {

                                instructions =
                                    it
                            }
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {

                            Text(
                                "Açıklama / Talimat"
                            )
                        },
                        placeholder = {

                            Text(
                                "Bu hesap için yapılmasını istediğiniz işlemleri yazın."
                            )
                        },
                        minLines =
                            5,
                        maxLines =
                            10,
                        isError =
                            hasAttemptedSubmit &&
                                    !isInstructionsValid,
                        supportingText = {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {

                                if (
                                    hasAttemptedSubmit &&
                                    !isInstructionsValid
                                ) {

                                    Text(
                                        "Talimat boş bırakılamaz."
                                    )

                                } else {

                                    Text("")
                                }


                                Text(
                                    "${instructions.length} / 3000"
                                )
                            }
                        },
                        colors =
                            digitalAccountFieldColors(),
                        shape =
                            RoundedCornerShape(
                                12.dp
                            )
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        16.dp
                    )
            )


            // =================================================
            // GÜVENLİK NOTU
            // =================================================

            Card(
                modifier =
                    Modifier.fillMaxWidth(),
                shape =
                    RoundedCornerShape(
                        16.dp
                    ),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            VaultPrimary.copy(
                                alpha = 0.10f
                            )
                    )
            ) {

                Column(
                    modifier =
                        Modifier.padding(
                            16.dp
                        )
                ) {

                    Text(
                        text =
                            "Güvenlik Notu",
                        fontSize =
                            14.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            VaultPrimary
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                6.dp
                            )
                    )


                    Text(
                        text =
                            "Hesap şifresi, iki aşamalı doğrulama kodu, kurtarma kodu veya güvenlik sorusu cevabı gibi giriş bilgilerini buraya yazmayın. " +
                                    "Bu bölüm hesabın nerede bulunduğunu ve erişim sonrasında ne yapılması gerektiğini belirtmek içindir.",
                        fontSize =
                            12.sp,
                        lineHeight =
                            18.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.75f
                            )
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )


            // =================================================
            // KAYDET
            // =================================================

            Button(
                onClick = {

                    hasAttemptedSubmit =
                        true


                    if (
                        isFormValid
                    ) {

                        onSaveClick(
                            title.trim(),
                            platform,
                            accountIdentifier.trim(),
                            recipient.trim(),
                            instructions.trim()
                        )
                    }
                },
                modifier =
                    Modifier.fillMaxWidth(),
                shape =
                    RoundedCornerShape(
                        12.dp
                    ),
                colors =
                    ButtonDefaults
                        .buttonColors(
                            containerColor =
                                VaultPrimary,
                            contentColor =
                                VaultDarkBg
                        )
            ) {

                Text(
                    text =
                        if (
                            isEditMode
                        ) {
                            "Değişiklikleri Kaydet"
                        } else {
                            "Dijital Hesabı Kaydet"
                        },
                    fontWeight =
                        FontWeight.Bold
                )
            }


            Spacer(
                modifier =
                    Modifier.height(
                        24.dp
                    )
            )
        }
    }
}


@Composable
private fun digitalAccountFieldColors() =
    OutlinedTextFieldDefaults.colors(

        focusedBorderColor =
            VaultPrimary,

        unfocusedBorderColor =
            Color.White.copy(
                alpha = 0.25f
            ),

        errorBorderColor =
            Color(
                0xFFFF6B6B
            ),

        focusedLabelColor =
            VaultPrimary,

        unfocusedLabelColor =
            Color.White.copy(
                alpha = 0.60f
            ),

        focusedTextColor =
            Color.White,

        unfocusedTextColor =
            Color.White,

        cursorColor =
            VaultPrimary
    )


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun DigitalAccountFormPreview() {

    AfterLifeVaultTheme {

        DigitalAccountFormScreen()
    }
}