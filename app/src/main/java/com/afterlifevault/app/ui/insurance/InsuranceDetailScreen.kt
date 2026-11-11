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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
fun InsuranceDetailScreen(
    insurance: InsuranceItem,
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }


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
                            "Sigorta Detayı",
                        fontSize =
                            24.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            Color.White
                    )


                    Text(
                        text =
                            "Poliçe bilgilerini ve bırakılan talimatları görüntüleyin.",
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
                        )
                ) {

                    Text(
                        text =
                            insurance.title,
                        fontSize =
                            21.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            Color.White
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                18.dp
                            )
                    )


                    InsuranceDetailLabel(
                        label =
                            "Sigorta Şirketi",
                        value =
                            insurance.company
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                14.dp
                            )
                    )


                    InsuranceDetailLabel(
                        label =
                            "Sigorta Türü",
                        value =
                            insurance.insuranceType
                    )


                    if (
                        insurance.policyNumber.isNotBlank()
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(
                                    14.dp
                                )
                        )


                        InsuranceDetailLabel(
                            label =
                                "Poliçe Numarası",
                            value =
                                insurance.policyNumber
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(
                                14.dp
                            )
                    )


                    InsuranceDetailLabel(
                        label =
                            "Sigortalı Kişi",
                        value =
                            insurance.insuredPerson
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                14.dp
                            )
                    )


                    InsuranceDetailLabel(
                        label =
                            "Alıcı",
                        value =
                            insurance.recipient
                    )


                    if (
                        insurance.validityInfo.isNotBlank()
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(
                                    14.dp
                                )
                        )


                        InsuranceDetailLabel(
                            label =
                                "Poliçe / Geçerlilik Bilgisi",
                            value =
                                insurance.validityInfo
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(
                                14.dp
                            )
                    )


                    InsuranceDetailLabel(
                        label =
                            "Oluşturulma Tarihi",
                        value =
                            insurance.date
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                20.dp
                            )
                    )


                    Text(
                        text =
                            "Açıklama / Talimat",
                        fontSize =
                            12.sp,
                        fontWeight =
                            FontWeight.SemiBold,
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
                            insurance.instructions,
                        fontSize =
                            14.sp,
                        lineHeight =
                            21.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.86f
                            )
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        18.dp
                    )
            )


            // =================================================
            // BUTONLAR
            // =================================================

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(
                        10.dp
                    )
            ) {

                OutlinedButton(
                    onClick = {
                        showDeleteDialog =
                            true
                    },
                    modifier =
                        Modifier.weight(
                            1f
                        ),
                    shape =
                        RoundedCornerShape(
                            12.dp
                        )
                ) {

                    Text(
                        text =
                            "Sil",
                        color =
                            Color(
                                0xFFFF6B6B
                            ),
                        fontWeight =
                            FontWeight.SemiBold
                    )
                }


                Button(
                    onClick =
                        onEditClick,
                    modifier =
                        Modifier.weight(
                            1.5f
                        ),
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
                            "Düzenle",
                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        24.dp
                    )
            )
        }


        if (
            showDeleteDialog
        ) {

            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog =
                        false
                },

                title = {
                    Text(
                        text =
                            "Sigorta Kaydı Silinsin mi?",
                        fontWeight =
                            FontWeight.Bold
                    )
                },

                text = {
                    Text(
                        text =
                            "\"${insurance.title}\" kaydını silmek istediğinizden emin misiniz?\n\n" +
                                    "Bu işlem geri alınamaz."
                    )
                },

                confirmButton = {

                    Button(
                        onClick = {

                            showDeleteDialog =
                                false

                            onDeleteClick()
                        },
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    Color(
                                        0xFFB3261E
                                    ),
                                contentColor =
                                    Color.White
                            )
                    ) {

                        Text(
                            "Sil"
                        )
                    }
                },

                dismissButton = {

                    TextButton(
                        onClick = {
                            showDeleteDialog =
                                false
                        }
                    ) {

                        Text(
                            "Vazgeç"
                        )
                    }
                }
            )
        }
    }
}


@Composable
private fun InsuranceDetailLabel(
    label: String,
    value: String
) {

    Column {

        Text(
            text =
                label,
            fontSize =
                11.sp,
            color =
                Color.White.copy(
                    alpha = 0.50f
                )
        )


        Spacer(
            modifier =
                Modifier.height(
                    3.dp
                )
        )


        Text(
            text =
                value,
            fontSize =
                14.sp,
            fontWeight =
                FontWeight.SemiBold,
            color =
                if (
                    label == "Alıcı"
                ) {
                    VaultPrimary
                } else {
                    Color.White
                }
        )
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun InsuranceDetailPreview() {

    AfterLifeVaultTheme {

        InsuranceDetailScreen(

            insurance =
                InsuranceItem(
                    id =
                        "insurance_1",
                    title =
                        "Özel Sağlık Sigortam",
                    company =
                        "Allianz",
                    insuranceType =
                        "Sağlık Sigortası",
                    policyNumber =
                        "POL-123456",
                    insuredPerson =
                        "Melike Temiz",
                    recipient =
                        "Ailem",
                    validityInfo =
                        "31.12.2027 tarihine kadar geçerlidir.",
                    instructions =
                        "Gerekli durumda sigorta şirketiyle iletişime geçilerek poliçe bilgileri öğrenilsin.",
                    date =
                        "02.11.2026"
                )
        )
    }
}