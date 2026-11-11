package com.afterlifevault.app.ui.financial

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
fun FinancialFormScreen(
    existingItem: FinancialItem? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (
        title: String,
        financialType: String,
        institution: String,
        accountInfo: String,
        recipient: String,
        instructions: String
    ) -> Unit = { _, _, _, _, _, _ -> }
) {

    val isEditMode =
        existingItem != null


    var title by remember(
        existingItem?.id
    ) {

        mutableStateOf(
            existingItem
                ?.title
                .orEmpty()
        )
    }


    var financialType by remember(
        existingItem?.id
    ) {

        mutableStateOf(
            existingItem
                ?.financialType
                ?: FinancialTypes.items.first()
        )
    }


    var institution by remember(
        existingItem?.id
    ) {

        mutableStateOf(
            existingItem
                ?.institution
                .orEmpty()
        )
    }


    var accountInfo by remember(
        existingItem?.id
    ) {

        mutableStateOf(
            existingItem
                ?.accountInfo
                .orEmpty()
        )
    }


    var recipient by remember(
        existingItem?.id
    ) {

        mutableStateOf(
            existingItem
                ?.recipient
                .orEmpty()
        )
    }


    var instructions by remember(
        existingItem?.id
    ) {

        mutableStateOf(
            existingItem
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
        title
            .trim()
            .isNotEmpty()


    val isInstitutionValid =
        institution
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
                isInstitutionValid &&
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
                                "Finansal Bilgiyi Düzenle"
                            } else {
                                "Yeni Finansal Bilgi"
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
                            "Finansal emanet bilgilerini güvenli şekilde tanımlayın.",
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
                                "Örn. Ana Banka Hesabım"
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
                            financialFieldColors(),
                        shape =
                            RoundedCornerShape(
                                12.dp
                            )
                    )


                    Column {

                        Text(
                            text =
                                "Finansal Bilgi Türü",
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
                                    financialType,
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

                            FinancialTypes.items
                                .forEach { type ->

                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                type
                                            )
                                        },
                                        onClick = {

                                            financialType =
                                                type

                                            showTypeMenu =
                                                false
                                        }
                                    )
                                }
                        }
                    }


                    OutlinedTextField(
                        value =
                            institution,
                        onValueChange = {
                            institution = it
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                "Kurum / Banka"
                            )
                        },
                        placeholder = {
                            Text(
                                "Örn. ABC Bankası"
                            )
                        },
                        singleLine =
                            true,
                        isError =
                            hasAttemptedSubmit &&
                                    !isInstitutionValid,
                        supportingText = {

                            if (
                                hasAttemptedSubmit &&
                                !isInstitutionValid
                            ) {

                                Text(
                                    "Kurum bilgisi boş bırakılamaz."
                                )
                            }
                        },
                        colors =
                            financialFieldColors(),
                        shape =
                            RoundedCornerShape(
                                12.dp
                            )
                    )


                    OutlinedTextField(
                        value =
                            accountInfo,
                        onValueChange = {

                            if (
                                it.length <= 250
                            ) {

                                accountInfo =
                                    it
                            }
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                "IBAN / Hesap Bilgisi"
                            )
                        },
                        placeholder = {
                            Text(
                                "İsteğe bağlı hesap tanımlayıcı bilgisi"
                            )
                        },
                        minLines =
                            2,
                        maxLines =
                            4,
                        supportingText = {

                            Text(
                                "${accountInfo.length} / 250"
                            )
                        },
                        colors =
                            financialFieldColors(),
                        shape =
                            RoundedCornerShape(
                                12.dp
                            )
                    )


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
                            financialFieldColors(),
                        shape =
                            RoundedCornerShape(
                                12.dp
                            )
                    )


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
                                "Alıcının bilmesi gereken finansal açıklama veya talimatı yazın."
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
                            financialFieldColors(),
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
                            "Kart PIN'i, CVV, internet bankacılığı şifresi veya tek kullanımlık doğrulama kodu gibi giriş bilgilerini buraya yazmayın. " +
                                    "Bu bölüm finansal varlığın nerede bulunduğunu ve alıcının ne yapması gerektiğini belirtmek içindir.",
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


            Button(
                onClick = {

                    hasAttemptedSubmit =
                        true


                    if (
                        isFormValid
                    ) {

                        onSaveClick(
                            title.trim(),
                            financialType,
                            institution.trim(),
                            accountInfo.trim(),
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
                            "Finansal Emaneti Kaydet"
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
private fun financialFieldColors() =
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
private fun FinancialFormPreview() {

    AfterLifeVaultTheme {

        FinancialFormScreen()
    }
}