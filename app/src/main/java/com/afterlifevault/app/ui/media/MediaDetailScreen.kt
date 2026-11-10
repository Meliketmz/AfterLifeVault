package com.afterlifevault.app.ui.media

import androidx.compose.foundation.clickable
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
import androidx.compose.ui.platform.LocalContext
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
fun MediaDetailScreen(
    mediaItem: MediaItem,
    onBackClick: () -> Unit = {},
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {

    val context =
        LocalContext.current


    var showDeleteDialog by remember {
        mutableStateOf(false)
    }


    var fileOpenError by remember {
        mutableStateOf<String?>(
            null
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
            // ÜST BAR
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
                            "Medya Detayı",
                        fontSize =
                            24.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            Color.White
                    )


                    Text(
                        text =
                            "Fotoğraf ve video emaneti bilgilerini görüntüleyin.",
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
            // BİLGİLER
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
                        )
                ) {

                    Text(
                        text =
                            mediaItem.title,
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


                    MediaDetailLabel(
                        label =
                            "Alıcı",
                        value =
                            mediaItem.recipient
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                14.dp
                            )
                    )


                    MediaDetailLabel(
                        label =
                            "Oluşturulma Tarihi",
                        value =
                            mediaItem.date
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                18.dp
                            )
                    )


                    Text(
                        text =
                            "Açıklama",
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
                            if (
                                mediaItem.description
                                    .isBlank()
                            ) {
                                "Açıklama bulunmuyor."
                            } else {
                                mediaItem.description
                            },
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
                        16.dp
                    )
            )


            // =================================================
            // MEDYA DOSYALARI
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
                        )
                ) {

                    Text(
                        text =
                            "Eklenen Medya",
                        fontSize =
                            17.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            Color.White
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                12.dp
                            )
                    )


                    mediaItem.attachments
                        .forEachIndexed {
                                index,
                                attachment ->

                            MediaDetailAttachmentRow(
                                attachment =
                                    attachment,

                                onClick = {

                                    fileOpenError =
                                        openMediaAttachment(
                                            context =
                                                context,
                                            attachment =
                                                attachment
                                        )
                                }
                            )


                            if (
                                index !=
                                mediaItem
                                    .attachments
                                    .lastIndex
                            ) {

                                Spacer(
                                    modifier =
                                        Modifier.height(
                                            8.dp
                                        )
                                )
                            }
                        }


                    if (
                        !fileOpenError
                            .isNullOrBlank()
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(
                                    12.dp
                                )
                        )


                        Text(
                            text =
                                fileOpenError
                                    .orEmpty(),
                            fontSize =
                                12.sp,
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
                            "Medya Emaneti Silinsin mi?",
                        fontWeight =
                            FontWeight.Bold
                    )
                },

                text = {

                    Text(
                        text =
                            "\"${mediaItem.title}\" kaydını silmek istediğinizden emin misiniz?\n\n" +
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
                            ButtonDefaults
                                .buttonColors(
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
private fun MediaDetailLabel(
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


@Composable
private fun MediaDetailAttachmentRow(
    attachment: MediaAttachment,
    onClick: () -> Unit
) {

    Card(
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
        colors =
            CardDefaults.cardColors(
                containerColor =
                    Color.White.copy(
                        alpha = 0.05f
                    )
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    12.dp
                ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text =
                    if (
                        MediaFileRules.isVideo(
                            attachment.mimeType
                        )
                    ) {
                        "V"
                    } else {
                        "F"
                    },
                fontSize =
                    18.sp,
                fontWeight =
                    FontWeight.Bold,
                color =
                    VaultPrimary
            )


            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = 12.dp
                    )
            ) {

                Text(
                    text =
                        attachment.fileName,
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
                            3.dp
                        )
                )


                Text(
                    text =
                        "${mediaAttachmentTypeText(attachment.mimeType)} • " +
                                formatMediaFileSize(
                                    attachment.sizeBytes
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
                        "Açmak için dokunun",
                    fontSize =
                        10.sp,
                    color =
                        VaultPrimary
                )
            }
        }
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun MediaDetailPreview() {

    AfterLifeVaultTheme {

        MediaDetailScreen(

            mediaItem =
                MediaItem(
                    id =
                        "media_1",
                    title =
                        "Aile Fotoğrafları",
                    recipient =
                        "Elif Temiz",
                    description =
                        "Özel aile fotoğrafları.",
                    date =
                        "22.10.2026",
                    attachments =
                        listOf(

                            MediaAttachment(
                                fileName =
                                    "aile.jpg",
                                mimeType =
                                    "image/jpeg",
                                sizeBytes =
                                    2L *
                                            1024L *
                                            1024L
                            )
                        )
                )
        )
    }
}