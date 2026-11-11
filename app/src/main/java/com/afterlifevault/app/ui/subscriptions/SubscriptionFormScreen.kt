package com.afterlifevault.app.ui.subscriptions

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
fun SubscriptionFormScreen(
    existingSubscription: SubscriptionItem? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (
        title: String,
        service: String,
        subscriptionType: String,
        accountIdentifier: String,
        recipient: String,
        billingInfo: String,
        instructions: String
    ) -> Unit = { _, _, _, _, _, _, _ -> }
) {

    val isEditMode =
        existingSubscription != null


    var title by remember(
        existingSubscription?.id
    ) {

        mutableStateOf(
            existingSubscription
                ?.title
                .orEmpty()
        )
    }


    var service by remember(
        existingSubscription?.id
    ) {

        mutableStateOf(
            existingSubscription
                ?.service
                .orEmpty()
        )
    }


    var subscriptionType by remember(
        existingSubscription?.id
    ) {

        mutableStateOf(
            existingSubscription
                ?.subscriptionType
                ?: SubscriptionTypes
                    .items
                    .first()
        )
    }


    var accountIdentifier by remember(
        existingSubscription?.id
    ) {

        mutableStateOf(
            existingSubscription
                ?.accountIdentifier
                .orEmpty()
        )
    }


    var recipient by remember(
        existingSubscription?.id
    ) {

        mutableStateOf(
            existingSubscription
                ?.recipient
                .orEmpty()
        )
    }


    var billingInfo by remember(
        existingSubscription?.id
    ) {

        mutableStateOf(
            existingSubscription
                ?.billingInfo
                .orEmpty()
        )
    }


    var instructions by remember(
        existingSubscription?.id
    ) {

        mutableStateOf(
            existingSubscription
                ?.instructions
                .orEmpty()
        )
    }


    var showTypeMenu by remember {
        mutableStateOf(false)
    }


    var hasAttemptedSubmit by remember {
        mutableStateOf(false)
    }


    // =========================================================
    // FORM DOĞRULAMA
    // =========================================================

    val isTitleValid =
        title
            .trim()
            .isNotEmpty()


    val isServiceValid =
        service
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
                isServiceValid &&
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
                                "Aboneliği Düzenle"
                            } else {
                                "Yeni Abonelik"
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
                            "Abonelik ve erişim sonrası yapılacak işlemleri tanımlayın.",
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
                                "Örn. Netflix Aboneliğim"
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
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            subscriptionFieldColors()
                    )


                    // =========================================
                    // SERVİS
                    // =========================================

                    OutlinedTextField(
                        value =
                            service,
                        onValueChange = {
                            service = it
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {

                            Text(
                                "Servis / Abonelik"
                            )
                        },
                        placeholder = {

                            Text(
                                "Örn. Netflix, Spotify, Google One"
                            )
                        },
                        singleLine =
                            true,
                        isError =
                            hasAttemptedSubmit &&
                                    !isServiceValid,
                        supportingText = {

                            if (
                                hasAttemptedSubmit &&
                                !isServiceValid
                            ) {

                                Text(
                                    "Servis adı boş bırakılamaz."
                                )
                            }
                        },
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            subscriptionFieldColors()
                    )


                    // =========================================
                    // ABONELİK TÜRÜ
                    // =========================================

                    Column {

                        Text(
                            text =
                                "Abonelik Türü",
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

                                showTypeMenu =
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
                                    subscriptionType,
                                color =
                                    VaultPrimary
                            )
                        }


                        DropdownMenu(
                            expanded =
                                showTypeMenu,
                            onDismissRequest = {

                                showTypeMenu =
                                    false
                            }
                        ) {

                            SubscriptionTypes
                                .items
                                .forEach { type ->

                                    DropdownMenuItem(
                                        text = {

                                            Text(
                                                type
                                            )
                                        },
                                        onClick = {

                                            subscriptionType =
                                                type

                                            showTypeMenu =
                                                false
                                        }
                                    )
                                }
                        }
                    }


                    // =========================================
                    // HESAP / E-POSTA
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
                                "Hesap / E-posta"
                            )
                        },
                        placeholder = {

                            Text(
                                "Örn. kullanici@example.com"
                            )
                        },
                        singleLine =
                            true,
                        supportingText = {

                            Text(
                                "${accountIdentifier.length} / 250"
                            )
                        },
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            subscriptionFieldColors()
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
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            subscriptionFieldColors()
                    )


                    // =========================================
                    // YENİLEME / ÖDEME BİLGİSİ
                    // =========================================

                    OutlinedTextField(
                        value =
                            billingInfo,
                        onValueChange = {

                            if (
                                it.length <= 500
                            ) {

                                billingInfo =
                                    it
                            }
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {

                            Text(
                                "Ödeme / Yenileme Bilgisi"
                            )
                        },
                        placeholder = {

                            Text(
                                "Örn. Her ayın 15'inde otomatik yenilenir."
                            )
                        },
                        minLines =
                            2,
                        maxLines =
                            4,
                        supportingText = {

                            Text(
                                "${billingInfo.length} / 500"
                            )
                        },
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            subscriptionFieldColors()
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
                                "İptal / Devam Talimatı"
                            )
                        },
                        placeholder = {

                            Text(
                                "Aboneliğin iptal edilmesini veya devam ettirilmesini istiyorsanız açıklayın."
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
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            subscriptionFieldColors()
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
                            "Kart numarası, CVV, hesap şifresi veya doğrulama kodu gibi hassas giriş bilgilerini buraya yazmayın. " +
                                    "Ödeme / yenileme alanında yalnızca aboneliğin yenilenme düzenini veya gerekli genel bilgiyi belirtin.",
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
                            service.trim(),
                            subscriptionType,
                            accountIdentifier.trim(),
                            recipient.trim(),
                            billingInfo.trim(),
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
                            "Aboneliği Kaydet"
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
private fun subscriptionFieldColors() =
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
private fun SubscriptionFormPreview() {

    AfterLifeVaultTheme {

        SubscriptionFormScreen()
    }
}