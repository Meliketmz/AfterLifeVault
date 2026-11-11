package com.afterlifevault.app.ui.insurance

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
fun InsuranceFormScreen(
    existingInsurance: InsuranceItem? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (
        title: String,
        company: String,
        insuranceType: String,
        policyNumber: String,
        insuredPerson: String,
        recipient: String,
        validityInfo: String,
        instructions: String
    ) -> Unit = { _, _, _, _, _, _, _, _ -> }
) {

    val isEditMode =
        existingInsurance != null


    var title by remember(
        existingInsurance?.id
    ) {

        mutableStateOf(
            existingInsurance
                ?.title
                .orEmpty()
        )
    }


    var company by remember(
        existingInsurance?.id
    ) {

        mutableStateOf(
            existingInsurance
                ?.company
                .orEmpty()
        )
    }


    var insuranceType by remember(
        existingInsurance?.id
    ) {

        mutableStateOf(
            existingInsurance
                ?.insuranceType
                ?: InsuranceTypes.items.first()
        )
    }


    var policyNumber by remember(
        existingInsurance?.id
    ) {

        mutableStateOf(
            existingInsurance
                ?.policyNumber
                .orEmpty()
        )
    }


    var insuredPerson by remember(
        existingInsurance?.id
    ) {

        mutableStateOf(
            existingInsurance
                ?.insuredPerson
                .orEmpty()
        )
    }


    var recipient by remember(
        existingInsurance?.id
    ) {

        mutableStateOf(
            existingInsurance
                ?.recipient
                .orEmpty()
        )
    }


    var validityInfo by remember(
        existingInsurance?.id
    ) {

        mutableStateOf(
            existingInsurance
                ?.validityInfo
                .orEmpty()
        )
    }


    var instructions by remember(
        existingInsurance?.id
    ) {

        mutableStateOf(
            existingInsurance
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


    val isTitleValid =
        title.trim().isNotEmpty()


    val isCompanyValid =
        company.trim().isNotEmpty()


    val isInsuredPersonValid =
        insuredPerson.trim().isNotEmpty()


    val isRecipientValid =
        recipient.trim().isNotEmpty()


    val isInstructionsValid =
        instructions.trim().isNotEmpty()


    val isFormValid =
        isTitleValid &&
                isCompanyValid &&
                isInsuredPersonValid &&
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
            // BAŞLIK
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
                            Icons.AutoMirrored.Filled.ArrowBack,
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
                                "Sigortayı Düzenle"
                            } else {
                                "Yeni Sigorta"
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
                            "Poliçe bilgilerini ve yapılmasını istediğiniz işlemleri tanımlayın.",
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
                                "Örn. Özel Sağlık Sigortam"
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
                            insuranceFieldColors()
                    )


                    // =========================================
                    // ŞİRKET
                    // =========================================

                    OutlinedTextField(
                        value =
                            company,
                        onValueChange = {
                            company = it
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                "Sigorta Şirketi"
                            )
                        },
                        placeholder = {
                            Text(
                                "Örn. Allianz"
                            )
                        },
                        singleLine =
                            true,
                        isError =
                            hasAttemptedSubmit &&
                                    !isCompanyValid,
                        supportingText = {

                            if (
                                hasAttemptedSubmit &&
                                !isCompanyValid
                            ) {

                                Text(
                                    "Sigorta şirketi boş bırakılamaz."
                                )
                            }
                        },
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            insuranceFieldColors()
                    )


                    // =========================================
                    // SİGORTA TÜRÜ
                    // =========================================

                    Column {

                        Text(
                            text =
                                "Sigorta Türü",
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
                                    insuranceType,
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

                            InsuranceTypes.items.forEach { type ->

                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            type
                                        )
                                    },
                                    onClick = {

                                        insuranceType =
                                            type

                                        showTypeMenu =
                                            false
                                    }
                                )
                            }
                        }
                    }


                    // =========================================
                    // POLİÇE NUMARASI
                    // =========================================

                    OutlinedTextField(
                        value =
                            policyNumber,
                        onValueChange = {

                            if (
                                it.length <= 100
                            ) {
                                policyNumber = it
                            }
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                "Poliçe Numarası"
                            )
                        },
                        placeholder = {
                            Text(
                                "Örn. POL-123456"
                            )
                        },
                        singleLine =
                            true,
                        supportingText = {
                            Text(
                                "${policyNumber.length} / 100"
                            )
                        },
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            insuranceFieldColors()
                    )


                    // =========================================
                    // SİGORTALI KİŞİ
                    // =========================================

                    OutlinedTextField(
                        value =
                            insuredPerson,
                        onValueChange = {
                            insuredPerson = it
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                "Sigortalı Kişi"
                            )
                        },
                        placeholder = {
                            Text(
                                "Örn. Melike Temiz"
                            )
                        },
                        singleLine =
                            true,
                        isError =
                            hasAttemptedSubmit &&
                                    !isInsuredPersonValid,
                        supportingText = {

                            if (
                                hasAttemptedSubmit &&
                                !isInsuredPersonValid
                            ) {

                                Text(
                                    "Sigortalı kişi boş bırakılamaz."
                                )
                            }
                        },
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            insuranceFieldColors()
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
                                "Örn. Ailem"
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
                            insuranceFieldColors()
                    )


                    // =========================================
                    // GEÇERLİLİK
                    // =========================================

                    OutlinedTextField(
                        value =
                            validityInfo,
                        onValueChange = {

                            if (
                                it.length <= 500
                            ) {
                                validityInfo = it
                            }
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                "Poliçe / Geçerlilik Bilgisi"
                            )
                        },
                        placeholder = {
                            Text(
                                "Örn. 31.12.2027 tarihine kadar geçerlidir."
                            )
                        },
                        minLines =
                            2,
                        maxLines =
                            4,
                        supportingText = {
                            Text(
                                "${validityInfo.length} / 500"
                            )
                        },
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            insuranceFieldColors()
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
                                instructions = it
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
                                "Gerekli durumda sigorta ile ilgili yapılmasını istediğiniz işlemleri açıklayın."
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
                            insuranceFieldColors()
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
                            "Sigorta şirketi hesabınıza ait şifre, kart bilgisi, doğrulama kodu veya benzeri hassas giriş bilgilerini buraya yazmayın.",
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
                            company.trim(),
                            insuranceType,
                            policyNumber.trim(),
                            insuredPerson.trim(),
                            recipient.trim(),
                            validityInfo.trim(),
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
                    ButtonDefaults.buttonColors(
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
                            "Sigortayı Kaydet"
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
private fun insuranceFieldColors() =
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
private fun InsuranceFormPreview() {

    AfterLifeVaultTheme {

        InsuranceFormScreen()
    }
}