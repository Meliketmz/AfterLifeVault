package com.afterlifevault.app.ui.documents

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


@Composable
fun DocumentDetailScreen(
    document: DocumentItem,
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {

    val context =
        LocalContext.current


    // =========================================================
    // EMANET SİLME ONAYI
    // =========================================================

    var showDeleteDialog by remember {

        mutableStateOf(false)
    }


    // =========================================================
    // DOSYA AÇMA HATASI
    // =========================================================

    var fileOpenError by remember {

        mutableStateOf<String?>(
            null
        )
    }


    AppBackground {

        Column(
            modifier =
                Modifier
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
                            "Belge Detayı",

                        fontSize =
                            24.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            Color.White
                    )


                    Text(
                        text =
                            "Emanet bilgilerini görüntüleyin.",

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
                    Modifier.height(20.dp)
            )


            // =================================================
            // BELGE BİLGİLERİ
            // =================================================

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(18.dp),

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
                        Modifier.padding(18.dp)
                ) {

                    Text(
                        text =
                            document.title,

                        fontSize =
                            21.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            Color.White
                    )


                    Spacer(
                        modifier =
                            Modifier.height(18.dp)
                    )


                    DetailLabel(
                        label =
                            "Alıcı",

                        value =
                            document.recipient
                    )


                    Spacer(
                        modifier =
                            Modifier.height(14.dp)
                    )


                    DetailLabel(
                        label =
                            "Oluşturulma Tarihi",

                        value =
                            document.date
                    )


                    Spacer(
                        modifier =
                            Modifier.height(18.dp)
                    )


                    Text(
                        text =
                            "Açıklama / Yazılı Metin",

                        fontSize =
                            12.sp,

                        fontWeight =
                            FontWeight.SemiBold,

                        color =
                            VaultPrimary
                    )


                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )


                    if (
                        document.description
                            .isBlank()
                    ) {

                        Text(
                            text =
                                "Yazılı açıklama bulunmuyor.",

                            fontSize =
                                14.sp,

                            color =
                                Color.White.copy(
                                    alpha = 0.55f
                                )
                        )

                    } else {

                        Text(
                            text =
                                document.description,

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
                    Modifier.height(16.dp)
            )


            // =================================================
            // EKLENEN DOSYALAR
            // =================================================

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(18.dp),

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
                        Modifier.padding(18.dp)
                ) {

                    Text(
                        text =
                            "Eklenen Dosyalar",

                        fontSize =
                            17.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            Color.White
                    )


                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )


                    if (
                        document.attachments
                            .isEmpty()
                    ) {

                        Text(
                            text =
                                "Bu emanete herhangi bir dosya eklenmemiş.",

                            fontSize =
                                13.sp,

                            color =
                                Color.White.copy(
                                    alpha = 0.60f
                                )
                        )

                    } else {

                        document.attachments
                            .forEachIndexed {
                                    index,
                                    attachment ->

                                AttachmentRow(

                                    attachment =
                                        attachment,

                                    onClick = {

                                        fileOpenError =
                                            openDocumentAttachment(

                                                context =
                                                    context,

                                                attachment =
                                                    attachment
                                            )
                                    }
                                )


                                if (
                                    index !=
                                    document.attachments
                                        .lastIndex
                                ) {

                                    Spacer(
                                        modifier =
                                            Modifier.height(
                                                10.dp
                                            )
                                    )
                                }
                            }
                    }


                    // =========================================
                    // DOSYA AÇMA BİLGİSİ
                    // =========================================

                    if (
                        document.attachments
                            .isNotEmpty()
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(
                                    10.dp
                                )
                        )


                        Text(
                            text =
                                "Dosya içeriğini görüntülemek için " +
                                        "dosyanın üzerine dokunun.",

                            fontSize =
                                11.sp,

                            color =
                                VaultPrimary
                        )
                    }


                    // =========================================
                    // DOSYA AÇMA HATASI
                    // =========================================

                    if (
                        !fileOpenError
                            .isNullOrBlank()
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(
                                    10.dp
                                )
                        )


                        Text(
                            text =
                                fileOpenError
                                    .orEmpty(),

                            fontSize =
                                12.sp,

                            lineHeight =
                                17.sp,

                            color =
                                Color(
                                    0xFFFF6B6B
                                )
                        )
                    }
                }
            }


            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )


            // =================================================
            // DÜZENLE
            // =================================================

            Button(
                onClick =
                    onEditClick,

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
                            Color(
                                0xFF0D1726
                            )
                    )
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Edit,

                    contentDescription =
                        null
                )


                Text(
                    text =
                        "Düzenle",

                    modifier =
                        Modifier.padding(
                            start = 8.dp
                        ),

                    fontWeight =
                        FontWeight.Bold
                )
            }


            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )


            // =================================================
            // EMANETİ SİL
            // =================================================

            OutlinedButton(
                onClick = {

                    showDeleteDialog =
                        true
                },

                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(
                        12.dp
                    )
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Delete,

                    contentDescription =
                        null,

                    tint =
                        Color(
                            0xFFFF6B6B
                        )
                )


                Text(
                    text =
                        "Emaneti Sil",

                    modifier =
                        Modifier.padding(
                            start = 8.dp
                        ),

                    color =
                        Color(
                            0xFFFF6B6B
                        ),

                    fontWeight =
                        FontWeight.Bold
                )
            }


            Spacer(
                modifier =
                    Modifier.height(20.dp)
            )
        }


        // =====================================================
        // EMANET SİLME ONAY PENCERESİ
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
                            "Emaneti Sil",

                        fontWeight =
                            FontWeight.Bold
                    )
                },


                text = {

                    Text(
                        text =
                            "\"${document.title}\" isimli emaneti " +
                                    "silmek istediğinizden emin misiniz?"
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
// BİLGİ SATIRI
// =============================================================

@Composable
private fun DetailLabel(
    label: String,
    value: String
) {

    Column {

        Text(
            text =
                label,

            fontSize =
                12.sp,

            fontWeight =
                FontWeight.SemiBold,

            color =
                VaultPrimary
        )


        Spacer(
            modifier =
                Modifier.height(4.dp)
        )


        Text(
            text =
                value,

            fontSize =
                14.sp,

            color =
                Color.White.copy(
                    alpha = 0.86f
                )
        )
    }
}


// =============================================================
// DOSYA SATIRI
// =============================================================

@Composable
private fun AttachmentRow(
    attachment: DocumentAttachment,
    onClick: () -> Unit
) {

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(
                    onClick =
                        onClick
                ),

        shape =
            RoundedCornerShape(
                12.dp
            ),

        colors =
            CardDefaults.cardColors(

                containerColor =
                    Color.White.copy(
                        alpha = 0.05f
                    )
            )
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        12.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(
                imageVector =
                    Icons.Default.Description,

                contentDescription =
                    null,

                tint =
                    VaultPrimary
            )


            Column(
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(
                            start = 12.dp
                        )
            ) {

                Text(
                    text =
                        attachment.fileName,

                    fontSize =
                        14.sp,

                    fontWeight =
                        FontWeight.SemiBold,

                    color =
                        Color.White
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            3.dp
                        )
                )


                Text(
                    text =
                        "${formatFileSize(attachment.sizeBytes)} • " +
                                attachmentTypeText(
                                    attachment.mimeType
                                ),

                    fontSize =
                        11.sp,

                    color =
                        Color.White.copy(
                            alpha = 0.55f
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
                        "Görüntülemek için dokunun",

                    fontSize =
                        10.sp,

                    color =
                        VaultPrimary
                )
            }
        }
    }
}


// =============================================================
// DOSYA BOYUTUNU GÖSTER
// =============================================================

private fun formatFileSize(
    sizeBytes: Long
): String {

    val megabyte =
        1024.0 * 1024.0


    val sizeMb =
        sizeBytes / megabyte


    return if (
        sizeMb >= 1.0
    ) {

        String.format(
            "%.1f MB",
            sizeMb
        )

    } else {

        val sizeKb =
            sizeBytes / 1024.0


        String.format(
            "%.0f KB",
            sizeKb
        )
    }
}


// =============================================================
// DOSYA TÜRÜNÜ GÖSTER
// =============================================================

private fun attachmentTypeText(
    mimeType: String
): String {

    return when (
        mimeType.lowercase()
    ) {

        "application/pdf" ->
            "PDF"

        "image/jpeg" ->
            "JPG"

        "image/png" ->
            "PNG"

        "image/webp" ->
            "WEBP"

        else ->
            "Dosya"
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
private fun DocumentDetailScreenPreview() {

    AfterLifeVaultTheme {

        DocumentDetailScreen(

            document =
                DocumentItem(

                    id =
                        "document_1",

                    title =
                        "Ev Tapusu",

                    recipient =
                        "Elif Temiz",

                    description =
                        "Beylikdüzü'ndeki eve ait tapu belgesi.",

                    date =
                        "18.10.2026",

                    attachments =
                        listOf(

                            DocumentAttachment(

                                fileName =
                                    "ev_tapusu.pdf",

                                mimeType =
                                    "application/pdf",

                                sizeBytes =
                                    3L *
                                            1024L *
                                            1024L
                            )
                        )
                )
        )
    }
}