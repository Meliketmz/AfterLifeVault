package com.afterlifevault.app.ui.trustedcontacts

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
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import com.afterlifevault.app.ui.vault.VaultItemUiModel
import com.afterlifevault.app.ui.vault.demoVaultItems


@Composable
fun TrustedContactFormScreen(
    existingContact: TrustedContactItem? = null,

    availableVaultItems: List<VaultItemUiModel> =
        demoVaultItems,

    onBackClick: () -> Unit = {},

    onSaveClick: (
        fullName: String,
        email: String,
        relationship: String,
        note: String,
        assignedVaultItemIds: List<String>
    ) -> Unit = { _, _, _, _, _ -> }
) {

    val isEditMode =
        existingContact != null


    // =========================================================
    // FORM ALANLARI
    // =========================================================

    var fullName by remember(
        existingContact?.id
    ) {

        mutableStateOf(
            existingContact
                ?.fullName
                .orEmpty()
        )
    }


    var email by remember(
        existingContact?.id
    ) {

        mutableStateOf(
            existingContact
                ?.email
                .orEmpty()
        )
    }


    var relationship by remember(
        existingContact?.id
    ) {

        mutableStateOf(
            existingContact
                ?.relationship
                ?: TrustedContactRelationships
                    .items
                    .first()
        )
    }


    var note by remember(
        existingContact?.id
    ) {

        mutableStateOf(
            existingContact
                ?.note
                .orEmpty()
        )
    }


    // =========================================================
    // VEKİLE ATANMIŞ EMANET ID'LERİ
    //
    // Başlık değil benzersiz ID tutulur.
    //
    // Örnek:
    //
    // vault_2  = Tapu Belgesi / Elif / 05.08.2026
    // vault_11 = Tapu Belgesi / Resul / 04.11.2026
    //
    // =========================================================

    var selectedVaultItemIds by remember(
        existingContact?.id
    ) {

        mutableStateOf(
            existingContact
                ?.assignedVaultItemIds
                ?.toSet()
                ?: emptySet()
        )
    }


    var showRelationshipMenu by remember {
        mutableStateOf(false)
    }


    var hasAttemptedSubmit by remember {
        mutableStateOf(false)
    }


    // =========================================================
    // DOĞRULAMA
    // =========================================================

    val isNameValid =
        fullName
            .trim()
            .isNotEmpty()


    val isEmailValid =
        email
            .trim()
            .let {

                it.contains("@") &&
                        it.substringAfter("@")
                            .contains(".")
            }


    val isFormValid =
        isNameValid &&
                isEmailValid


    // =========================================================
    // EMANETLERİ KATEGORİLERİNE AYIR
    // =========================================================

    val groupedVaultItems =
        availableVaultItems.groupBy { vaultItem ->

            trustedContactVaultCategory(
                vaultItem
            )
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
                            if (isEditMode) {

                                "Vekili Düzenle"

                            } else {

                                "Yeni Vekil"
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
                            "Vekil bilgilerini ve erişebileceği emanetleri belirleyin.",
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
            // TEMEL BİLGİLER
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

                    // -----------------------------------------
                    // AD SOYAD
                    // -----------------------------------------

                    OutlinedTextField(
                        value =
                            fullName,

                        onValueChange = {

                            if (
                                it.length <= 100
                            ) {

                                fullName =
                                    it
                            }
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        label = {

                            Text(
                                "Ad Soyad"
                            )
                        },

                        placeholder = {

                            Text(
                                "Örn. Resul Yılmaz"
                            )
                        },

                        singleLine =
                            true,

                        isError =
                            hasAttemptedSubmit &&
                                    !isNameValid,

                        supportingText = {

                            if (
                                hasAttemptedSubmit &&
                                !isNameValid
                            ) {

                                Text(
                                    "Ad soyad boş bırakılamaz."
                                )

                            } else {

                                Text(
                                    "${fullName.length} / 100"
                                )
                            }
                        },

                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),

                        colors =
                            trustedContactFieldColors()
                    )


                    // -----------------------------------------
                    // E-POSTA
                    // -----------------------------------------

                    OutlinedTextField(
                        value =
                            email,

                        onValueChange = {

                            if (
                                it.length <= 250
                            ) {

                                email =
                                    it
                            }
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        label = {

                            Text(
                                "E-posta"
                            )
                        },

                        placeholder = {

                            Text(
                                "Örn. resul@example.com"
                            )
                        },

                        singleLine =
                            true,

                        isError =
                            hasAttemptedSubmit &&
                                    !isEmailValid,

                        supportingText = {

                            if (
                                hasAttemptedSubmit &&
                                !isEmailValid
                            ) {

                                Text(
                                    "Geçerli bir e-posta adresi girin."
                                )

                            } else {

                                Text(
                                    "${email.length} / 250"
                                )
                            }
                        },

                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),

                        colors =
                            trustedContactFieldColors()
                    )


                    // -----------------------------------------
                    // YAKINLIK
                    // -----------------------------------------

                    Column {

                        Text(
                            text =
                                "Yakınlık / İlişki",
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

                                showRelationshipMenu =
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
                                    relationship,
                                color =
                                    VaultPrimary
                            )
                        }


                        DropdownMenu(
                            expanded =
                                showRelationshipMenu,

                            onDismissRequest = {

                                showRelationshipMenu =
                                    false
                            }
                        ) {

                            TrustedContactRelationships
                                .items
                                .forEach { item ->

                                    DropdownMenuItem(

                                        text = {

                                            Text(
                                                item
                                            )
                                        },

                                        onClick = {

                                            relationship =
                                                item

                                            showRelationshipMenu =
                                                false
                                        }
                                    )
                                }
                        }
                    }


                    // -----------------------------------------
                    // NOT
                    // -----------------------------------------

                    OutlinedTextField(
                        value =
                            note,

                        onValueChange = {

                            if (
                                it.length <= 1000
                            ) {

                                note =
                                    it
                            }
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        label = {

                            Text(
                                "Açıklama / Not"
                            )
                        },

                        placeholder = {

                            Text(
                                "Vekilin rolüyle ilgili kısa bir not ekleyebilirsiniz."
                            )
                        },

                        minLines =
                            4,

                        maxLines =
                            8,

                        supportingText = {

                            Text(
                                "${note.length} / 1000"
                            )
                        },

                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),

                        colors =
                            trustedContactFieldColors()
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
            // EMANET ERİŞİM YETKİLERİ
            // =================================================

            Text(
                text =
                    "Emanet Erişim Yetkileri",
                fontSize =
                    18.sp,
                fontWeight =
                    FontWeight.Bold,
                color =
                    Color.White
            )


            Spacer(
                modifier =
                    Modifier.height(
                        5.dp
                    )
            )


            Text(
                text =
                    "Bu vekilin Dead Man’s Switch süreci tamamlandıktan sonra " +
                            "erişebileceği emanetleri tek tek seçin.",
                fontSize =
                    12.sp,
                lineHeight =
                    18.sp,
                color =
                    Color.White.copy(
                        alpha = 0.65f
                    )
            )


            Spacer(
                modifier =
                    Modifier.height(
                        8.dp
                    )
            )


            Text(
                text =
                    "${selectedVaultItemIds.size} emanet seçildi",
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
                        12.dp
                    )
            )


            // =================================================
            // KATEGORİLER VE GERÇEK EMANETLER
            // =================================================

            groupedVaultItems.forEach {
                    (
                        category,
                        items
                    ) ->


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
                                VaultSurface.copy(
                                    alpha = 0.90f
                                )
                        )
                ) {

                    Column(
                        modifier =
                            Modifier.padding(
                                14.dp
                            )
                    ) {

                        // -------------------------------------
                        // KATEGORİ BAŞLIĞI
                        // -------------------------------------

                        Text(
                            text =
                                category,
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
                                    8.dp
                                )
                        )


                        // -------------------------------------
                        // EMANETLER
                        // -------------------------------------

                        items.forEach { vaultItem ->

                            val isSelected =
                                vaultItem.id in
                                        selectedVaultItemIds


                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            vertical = 3.dp
                                        ),

                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Checkbox(
                                    checked =
                                        isSelected,

                                    onCheckedChange = { checked ->

                                        selectedVaultItemIds =

                                            if (checked) {

                                                selectedVaultItemIds +
                                                        vaultItem.id

                                            } else {

                                                selectedVaultItemIds -
                                                        vaultItem.id
                                            }
                                    },

                                    colors =
                                        CheckboxDefaults.colors(

                                            checkedColor =
                                                VaultPrimary,

                                            uncheckedColor =
                                                Color.White.copy(
                                                    alpha = 0.50f
                                                ),

                                            checkmarkColor =
                                                VaultDarkBg
                                        )
                                )


                                Column(
                                    modifier =
                                        Modifier.weight(
                                            1f
                                        )
                                ) {

                                    // ---------------------------------
                                    // EMANET BAŞLIĞI
                                    // ---------------------------------

                                    Text(
                                        text =
                                            vaultItem.title,
                                        fontSize =
                                            13.sp,
                                        fontWeight =
                                            FontWeight.SemiBold,
                                        color =
                                            Color.White
                                    )


                                    Spacer(
                                        modifier =
                                            Modifier.height(
                                                2.dp
                                            )
                                    )


                                    // ---------------------------------
                                    // AYNI İSİMLİ EMANETLERİN AYRIMI
                                    //
                                    // Kullanıcı ID görmez.
                                    // Alıcı + tarih görür.
                                    // ---------------------------------

                                    Text(
                                        text =
                                            "${vaultItem.recipient ?: "Alıcı belirtilmedi"} • ${vaultItem.date}",
                                        fontSize =
                                            11.sp,
                                        color =
                                            Color.White.copy(
                                                alpha = 0.58f
                                            )
                                    )


                                    Spacer(
                                        modifier =
                                            Modifier.height(
                                                2.dp
                                            )
                                    )


                                    // ---------------------------------
                                    // ERİŞİM DURUMU
                                    // ---------------------------------

                                    Text(
                                        text =
                                            if (isSelected) {

                                                "Erişim verilecek"

                                            } else {

                                                "Erişim yok"
                                            },
                                        fontSize =
                                            10.sp,
                                        fontWeight =
                                            FontWeight.Medium,
                                        color =
                                            if (isSelected) {

                                                VaultPrimary

                                            } else {

                                                Color.White.copy(
                                                    alpha = 0.40f
                                                )
                                            }
                                    )
                                }
                            }


                            Spacer(
                                modifier =
                                    Modifier.height(
                                        5.dp
                                    )
                            )
                        }
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(
                            10.dp
                        )
                )
            }


            // =================================================
            // ERİŞİM GÜVENLİĞİ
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
                            "Erişim Güvenliği",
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
                            "Vekil bu emanetleri hemen görüntüleyemez. " +
                                    "Buradaki seçim yalnızca yetkilendirmeyi belirler. " +
                                    "Erişim, aktiflik kontrolü ve Dead Man’s Switch " +
                                    "koşulları tamamlandıktan sonra açılır.",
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
                        16.dp
                    )
            )


            // =================================================
            // VEKİL DOĞRULAMASI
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
                            "Vekil Doğrulaması",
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
                            if (isEditMode) {

                                "Vekilin mevcut doğrulama durumu düzenleme sırasında korunur."

                            } else {

                                "Yeni vekil ilk olarak \"Doğrulanmadı\" durumunda kaydedilir. " +
                                        "Gerçek e-posta doğrulaması backend bağlantısında yapılacaktır."
                            },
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

                            fullName.trim(),

                            email.trim(),

                            relationship,

                            note.trim(),

                            selectedVaultItemIds
                                .toList()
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
                        if (isEditMode) {

                            "Değişiklikleri Kaydet"

                        } else {

                            "Vekili Kaydet"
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


// =============================================================
// TEXT FIELD RENKLERİ
// =============================================================

@Composable
private fun trustedContactFieldColors() =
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


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TrustedContactFormPreview() {

    AfterLifeVaultTheme {

        TrustedContactFormScreen()
    }
}