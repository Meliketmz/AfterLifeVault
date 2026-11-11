package com.afterlifevault.app.ui.trustedcontacts

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.style.TextOverflow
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


private val DetailVerifiedGreen =
    Color(0xFF45C49A)

private val DetailPendingOrange =
    Color(0xFFF0A85A)


@Composable
fun TrustedContactDetailScreen(
    contact: TrustedContactItem,

    availableVaultItems: List<VaultItemUiModel> =
        demoVaultItems,

    onBackClick: () -> Unit = {},

    onEditClick: () -> Unit = {},

    onDeleteClick: () -> Unit = {},

    // ---------------------------------------------------------
    // Kullanıcı vekile atanmış emanete bastığında
    // o emanetin benzersiz ID'sini gönderir.
    //
    // Örnek:
    // vault_2
    // vault_11
    // ---------------------------------------------------------

    onVaultItemClick: (String) -> Unit = {}
) {

    var showDeleteDialog by remember {
        mutableStateOf(false)
    }


    val isVerified =
        contact.verificationStatus ==
                TrustedContactVerification.VERIFIED


    val statusColor =
        if (isVerified) {

            DetailVerifiedGreen

        } else {

            DetailPendingOrange
        }


    // =========================================================
    // BU VEKİLE ATANMIŞ GERÇEK EMANETLER
    //
    // Başlığa göre değil ID'ye göre filtrelenir.
    // =========================================================

    val assignedVaultItems =
        availableVaultItems.filter { vaultItem ->

            vaultItem.id in
                    contact.assignedVaultItemIds
        }


    // =========================================================
    // EMANETLERİ KATEGORİYE AYIR
    // =========================================================

    val groupedAssignedItems =
        assignedVaultItems.groupBy { vaultItem ->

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
                            "Vekil Detayı",

                        fontSize =
                            24.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            Color.White
                    )


                    Text(
                        text =
                            "Vekil bilgilerini ve erişim yetkilerini görüntüleyin.",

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
            // VEKİL BİLGİLERİ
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
                                alpha = 0.92f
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
                            contact.fullName,

                        fontSize =
                            22.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            Color.White
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                10.dp
                            )
                    )


                    Surface(
                        shape =
                            RoundedCornerShape(
                                50.dp
                            ),

                        color =
                            statusColor.copy(
                                alpha = 0.14f
                            )
                    ) {

                        Text(
                            text =
                                contact.verificationStatus,

                            modifier =
                                Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 6.dp
                                ),

                            fontSize =
                                12.sp,

                            fontWeight =
                                FontWeight.SemiBold,

                            color =
                                statusColor
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(
                                20.dp
                            )
                    )


                    TrustedContactDetailLabel(
                        label =
                            "E-posta",

                        value =
                            contact.email
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                14.dp
                            )
                    )


                    TrustedContactDetailLabel(
                        label =
                            "Yakınlık / İlişki",

                        value =
                            contact.relationship
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                14.dp
                            )
                    )


                    TrustedContactDetailLabel(
                        label =
                            "Eklenme Tarihi",

                        value =
                            contact.date
                    )


                    if (
                        contact.note
                            .isNotBlank()
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(
                                    20.dp
                                )
                        )


                        Text(
                            text =
                                "Açıklama / Not",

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
                                contact.note,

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
            }


            Spacer(
                modifier =
                    Modifier.height(
                        18.dp
                    )
            )


            // =================================================
            // YETKİLİ OLDUĞU EMANETLER
            // =================================================

            Text(
                text =
                    "Yetkili Olduğu Emanetler",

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
                    "${assignedVaultItems.size} emanet için erişim yetkisi tanımlandı.",

                fontSize =
                    12.sp,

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
            // HİÇ EMANET YOKSA
            // =================================================

            if (
                assignedVaultItems.isEmpty()
            ) {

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

                    Text(
                        text =
                            "Bu vekile henüz herhangi bir emanet için erişim yetkisi verilmedi.",

                        modifier =
                            Modifier.padding(
                                16.dp
                            ),

                        fontSize =
                            13.sp,

                        lineHeight =
                            19.sp,

                        color =
                            Color.White.copy(
                                alpha = 0.70f
                            )
                    )
                }

            } else {

                // =================================================
                // KATEGORİLER
                // =================================================

                groupedAssignedItems.forEach {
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
                                        10.dp
                                    )
                            )


                            // =====================================
                            // KATEGORİ İÇİNDEKİ EMANETLER
                            // =====================================

                            items.forEachIndexed { index, vaultItem ->

                                AssignedVaultItemRow(

                                    vaultItem =
                                        vaultItem,

                                    onClick = {

                                        // ---------------------------------
                                        // Başlığı değil doğrudan ID'yi
                                        // gönderiyoruz.
                                        // ---------------------------------

                                        onVaultItemClick(
                                            vaultItem.id
                                        )
                                    }
                                )


                                if (
                                    index <
                                    items.lastIndex
                                ) {

                                    Spacer(
                                        modifier =
                                            Modifier.height(
                                                8.dp
                                            )
                                    )
                                }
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
            }


            // =================================================
            // ERİŞİM AÇIKLAMASI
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
                                alpha = 0.09f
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
                            "Erişim Ne Zaman Açılır?",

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
                            "Bu vekil yukarıdaki emanetlere şu anda erişemez. " +
                                    "Buradaki liste kasa sahibinin yönetim ekranıdır. " +
                                    "Vekilin gerçek erişimi Dead Man’s Switch koşulları " +
                                    "ve gerekli doğrulama süreci tamamlandıktan sonra açılır.",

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
            // DOĞRULAMA DURUMU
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
                            statusColor.copy(
                                alpha = 0.09f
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
                            if (isVerified) {

                                "Doğrulanmış Vekil"

                            } else {

                                "Doğrulama Bekleniyor"
                            },

                        fontSize =
                            14.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            statusColor
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                6.dp
                            )
                    )


                    Text(
                        text =
                            if (isVerified) {

                                "Bu vekilin e-posta adresi doğrulanmış olarak gösterilmektedir."

                            } else {

                                "Bu vekil henüz doğrulanmamıştır. Gerçek doğrulama daveti " +
                                        "backend bağlantısında e-posta üzerinden gönderilecektir."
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
                        18.dp
                    )
            )


            // =================================================
            // DÜZENLE / SİL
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


        // =====================================================
        // SİLME ONAY PENCERESİ
        // =====================================================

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
                            "Vekil Silinsin mi?",

                        fontWeight =
                            FontWeight.Bold
                    )
                },

                text = {

                    Text(
                        text =
                            "\"${contact.fullName}\" isimli vekili silmek istediğinizden emin misiniz?\n\n" +
                                    "Bu vekile verilen emanet erişim yetkileri de kaldırılacaktır."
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


// =============================================================
// ATANMIŞ EMANET SATIRI
//
// Burada aynı isimli kayıtlar:
// başlık + alıcı + tarih ile kullanıcıya ayrılır.
//
// Sistem ise her zaman vaultItem.id kullanır.
// =============================================================

@Composable
private fun AssignedVaultItemRow(
    vaultItem: VaultItemUiModel,
    onClick: () -> Unit
) {

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick =
                    onClick
            ),

        shape =
            RoundedCornerShape(
                12.dp
            ),

        color =
            Color.White.copy(
                alpha = 0.045f
            )
    ) {

        Row(
            modifier =
                Modifier.padding(
                    horizontal = 13.dp,
                    vertical = 11.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier =
                    Modifier.weight(
                        1f
                    )
            ) {

                // ---------------------------------------------
                // EMANET ADI
                // ---------------------------------------------

                Text(
                    text =
                        vaultItem.title,

                    fontSize =
                        13.sp,

                    fontWeight =
                        FontWeight.SemiBold,

                    color =
                        Color.White,

                    maxLines =
                        1,

                    overflow =
                        TextOverflow.Ellipsis
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            3.dp
                        )
                )


                // ---------------------------------------------
                // AYNI İSİMLİ EMANETLERİ AYIRT EDEN BİLGİ
                // ---------------------------------------------

                Text(
                    text =
                        "${vaultItem.recipient ?: "Alıcı belirtilmedi"} • ${vaultItem.date}",

                    fontSize =
                        11.sp,

                    color =
                        Color.White.copy(
                            alpha = 0.58f
                        ),

                    maxLines =
                        1,

                    overflow =
                        TextOverflow.Ellipsis
                )
            }


            Text(
                text =
                    ">",

                fontSize =
                    20.sp,

                fontWeight =
                    FontWeight.Light,

                color =
                    VaultPrimary
            )
        }
    }
}


// =============================================================
// DETAY ALANI
// =============================================================

@Composable
private fun TrustedContactDetailLabel(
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
                Color.White
        )
    }
}


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TrustedContactDetailPreview() {

    AfterLifeVaultTheme {

        TrustedContactDetailScreen(

            contact =
                TrustedContactItem(

                    id =
                        "trusted_contact_1",

                    fullName =
                        "Resul Yılmaz",

                    email =
                        "resul@example.com",

                    relationship =
                        "Arkadaş",

                    note =
                        "İkinci vekil.",

                    verificationStatus =
                        TrustedContactVerification.VERIFIED,

                    date =
                        "05.11.2026",

                    assignedVaultItemIds =
                        listOf(
                            "vault_10",
                            "vault_11"
                        )
                )
        )
    }
}