package com.afterlifevault.app.ui.other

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
fun OtherFormScreen(
    existingItem: OtherItem? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (
        title: String,
        itemType: String,
        recipient: String,
        instructions: String,
        additionalNote: String
    ) -> Unit = { _, _, _, _, _ -> }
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


    var itemType by remember(
        existingItem?.id
    ) {

        mutableStateOf(
            existingItem
                ?.itemType
                ?: OtherItemTypes.items.first()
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


    var additionalNote by remember(
        existingItem?.id
    ) {

        mutableStateOf(
            existingItem
                ?.additionalNote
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


    val isRecipientValid =
        recipient.trim().isNotEmpty()


    val isInstructionsValid =
        instructions.trim().isNotEmpty()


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
                                "Emaneti Düzenle"
                            } else {
                                "Yeni Emanet"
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
                            "Diğer kategorilere uymayan emanetinizi tanımlayın.",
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
                                "Örn. Aile Saatim"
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
                            otherFieldColors()
                    )


                    // =========================================
                    // KONU / TÜR
                    // =========================================

                    Column {

                        Text(
                            text =
                                "Konu / Tür",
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
                                    itemType,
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

                            OtherItemTypes
                                .items
                                .forEach { type ->

                                    DropdownMenuItem(
                                        text = {

                                            Text(
                                                type
                                            )
                                        },
                                        onClick = {

                                            itemType =
                                                type

                                            showTypeMenu =
                                                false
                                        }
                                    )
                                }
                        }
                    }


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
                            otherFieldColors()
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
                                "Bu emanetle ilgili yapılmasını istediğiniz işlemi açıklayın."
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
                            otherFieldColors()
                    )


                    // =========================================
                    // EK NOT
                    // =========================================

                    OutlinedTextField(
                        value =
                            additionalNote,
                        onValueChange = {

                            if (
                                it.length <= 1500
                            ) {

                                additionalNote =
                                    it
                            }
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                "Ek Not"
                            )
                        },
                        placeholder = {
                            Text(
                                "İsterseniz ek bilgi bırakabilirsiniz."
                            )
                        },
                        minLines =
                            3,
                        maxLines =
                            7,
                        supportingText = {

                            Text(
                                "${additionalNote.length} / 1500"
                            )
                        },
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            otherFieldColors()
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
            // BİLGİLENDİRME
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
                            "Bilgilendirme",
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
                            "Bu alan diğer kategorilere uymayan özel emanetler içindir. " +
                                    "Şifre, kart bilgisi veya doğrulama kodu gibi hassas erişim bilgilerini doğrudan yazmayın.",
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
                            itemType,
                            recipient.trim(),
                            instructions.trim(),
                            additionalNote.trim()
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
                            "Emaneti Kaydet"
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
private fun otherFieldColors() =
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
private fun OtherFormPreview() {

    AfterLifeVaultTheme {

        OtherFormScreen()
    }
}