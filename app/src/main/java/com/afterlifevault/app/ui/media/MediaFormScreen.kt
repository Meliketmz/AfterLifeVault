package com.afterlifevault.app.ui.media

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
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
fun MediaFormScreen(
    existingMedia: MediaItem? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (
        title: String,
        recipient: String,
        description: String,
        attachments: List<MediaAttachment>
    ) -> Unit = { _, _, _, _ -> }
) {

    val context =
        LocalContext.current


    val isEditMode =
        existingMedia != null


    var title by remember(
        existingMedia?.id
    ) {

        mutableStateOf(
            existingMedia
                ?.title
                .orEmpty()
        )
    }


    var recipient by remember(
        existingMedia?.id
    ) {

        mutableStateOf(
            existingMedia
                ?.recipient
                .orEmpty()
        )
    }


    var description by remember(
        existingMedia?.id
    ) {

        mutableStateOf(
            existingMedia
                ?.description
                .orEmpty()
        )
    }


    var hasAttemptedSubmit by remember {
        mutableStateOf(false)
    }


    var fileErrorMessage by remember {
        mutableStateOf<String?>(
            null
        )
    }


    var fileInfoMessage by remember {
        mutableStateOf<String?>(
            null
        )
    }


    var attachmentPendingRemoval by remember {

        mutableStateOf<MediaAttachment?>(
            null
        )
    }


    val selectedAttachments =
        remember(
            existingMedia?.id
        ) {

            mutableStateListOf<MediaAttachment>()
                .apply {

                    addAll(
                        existingMedia
                            ?.attachments
                            .orEmpty()
                    )
                }
        }


    // =========================================================
    // MEDYA SEÇİCİ
    // =========================================================

    val mediaPickerLauncher =
        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts
                    .OpenMultipleDocuments()

        ) { selectedUris ->

            fileErrorMessage =
                null

            fileInfoMessage =
                null


            val errors =
                mutableListOf<String>()

            var addedCount =
                0


            selectedUris.forEach { uri ->

                if (
                    selectedAttachments.size >=
                    MediaFileRules.MAX_FILE_COUNT
                ) {

                    errors.add(
                        "Bir emanete en fazla " +
                                "${MediaFileRules.MAX_FILE_COUNT} " +
                                "medya dosyası eklenebilir."
                    )

                    return@forEach
                }


                val alreadySelected =
                    selectedAttachments.any {

                        it.uriString ==
                                uri.toString()
                    }


                if (
                    alreadySelected
                ) {

                    errors.add(
                        "Bu medya dosyası zaten eklenmiş."
                    )

                    return@forEach
                }


                val validationResult =
                    validateMediaFile(
                        contentResolver =
                            context.contentResolver,
                        uri =
                            uri
                    )


                if (
                    !validationResult.isValid
                ) {

                    errors.add(
                        validationResult
                            .errorMessage
                            ?: "Medya dosyası doğrulanamadı."
                    )

                    return@forEach
                }


                val attachment =
                    validationResult
                        .attachment
                        ?: return@forEach


                val candidateAttachments =
                    selectedAttachments +
                            attachment


                if (
                    !MediaFileRules
                        .isTotalSizeAllowed(
                            candidateAttachments
                        )
                ) {

                    errors.add(
                        "Bu dosya eklendiğinde toplam medya boyutu " +
                                "100 MB sınırını aşıyor."
                    )

                    return@forEach
                }


                tryPersistMediaReadPermission(
                    contentResolver =
                        context.contentResolver,
                    uri =
                        uri
                )


                selectedAttachments.add(
                    attachment
                )

                addedCount++
            }


            if (
                addedCount > 0
            ) {

                fileInfoMessage =
                    "$addedCount medya dosyası eklendi."
            }


            if (
                errors.isNotEmpty()
            ) {

                fileErrorMessage =
                    errors
                        .distinct()
                        .joinToString(
                            "\n"
                        )
            }
        }


    val isTitleValid =
        title
            .trim()
            .isNotEmpty()


    val isRecipientValid =
        recipient
            .trim()
            .isNotEmpty()


    val hasMedia =
        selectedAttachments
            .isNotEmpty()


    val isFormValid =
        isTitleValid &&
                isRecipientValid &&
                hasMedia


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
                            if (
                                isEditMode
                            ) {
                                "Medyayı Düzenle"
                            } else {
                                "Yeni Fotoğraf / Video"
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
                            if (
                                isEditMode
                            ) {
                                "Medya emaneti bilgilerini güncelleyin."
                            } else {
                                "Fotoğraf veya video emaneti oluşturun."
                            },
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
                    Modifier.height(22.dp)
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
                                "Örn. Aile Fotoğrafları"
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
                            mediaFieldColors()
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
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            mediaFieldColors()
                    )


                    OutlinedTextField(
                        value =
                            description,
                        onValueChange = {

                            if (
                                it.length <= 1500
                            ) {

                                description =
                                    it
                            }
                        },
                        modifier =
                            Modifier.fillMaxWidth(),
                        label = {
                            Text(
                                "Açıklama"
                            )
                        },
                        placeholder = {
                            Text(
                                "Bu fotoğraf veya video hakkında açıklama yazın."
                            )
                        },
                        minLines =
                            4,
                        maxLines =
                            8,
                        supportingText = {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),
                                horizontalArrangement =
                                    Arrangement.End
                            ) {

                                Text(
                                    "${description.length} / 1500"
                                )
                            }
                        },
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            mediaFieldColors()
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(16.dp)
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

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            text =
                                "Fotoğraf / Video Dosyaları",
                            modifier =
                                Modifier.weight(
                                    1f
                                ),
                            fontSize =
                                17.sp,
                            fontWeight =
                                FontWeight.Bold,
                            color =
                                Color.White
                        )


                        Text(
                            text =
                                "${selectedAttachments.size} / " +
                                        "${MediaFileRules.MAX_FILE_COUNT}",
                            fontSize =
                                12.sp,
                            color =
                                Color.White.copy(
                                    alpha = 0.60f
                                )
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(
                                14.dp
                            )
                    )


                    if (
                        selectedAttachments
                            .isEmpty()
                    ) {

                        Text(
                            text =
                                "Henüz fotoğraf veya video eklenmedi.",
                            fontSize =
                                13.sp,
                            color =
                                Color.White.copy(
                                    alpha = 0.65f
                                )
                        )

                    } else {

                        selectedAttachments
                            .forEachIndexed {
                                    index,
                                    attachment ->

                                MediaAttachmentRow(
                                    attachment =
                                        attachment,

                                    onOpenClick = {

                                        fileErrorMessage =
                                            openMediaAttachment(
                                                context =
                                                    context,
                                                attachment =
                                                    attachment
                                            )
                                    },

                                    onRemoveClick = {

                                        attachmentPendingRemoval =
                                            attachment
                                    }
                                )


                                if (
                                    index !=
                                    selectedAttachments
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
                    }


                    if (
                        hasAttemptedSubmit &&
                        !hasMedia
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(
                                    10.dp
                                )
                        )


                        Text(
                            text =
                                "En az bir fotoğraf veya video eklemelisiniz.",
                            fontSize =
                                12.sp,
                            color =
                                Color(
                                    0xFFFF6B6B
                                )
                        )
                    }


                    if (
                        !fileInfoMessage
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
                                fileInfoMessage
                                    .orEmpty(),
                            fontSize =
                                12.sp,
                            color =
                                VaultPrimary
                        )
                    }


                    if (
                        !fileErrorMessage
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
                                fileErrorMessage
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


                    Spacer(
                        modifier =
                            Modifier.height(
                                14.dp
                            )
                    )


                    OutlinedButton(
                        onClick = {

                            fileErrorMessage =
                                null

                            fileInfoMessage =
                                null


                            if (
                                selectedAttachments.size >=
                                MediaFileRules
                                    .MAX_FILE_COUNT
                            ) {

                                fileErrorMessage =
                                    "En fazla " +
                                            "${MediaFileRules.MAX_FILE_COUNT} " +
                                            "medya dosyası ekleyebilirsiniz."

                            } else {

                                mediaPickerLauncher.launch(

                                    arrayOf(
                                        "image/jpeg",
                                        "image/png",
                                        "image/webp",
                                        "video/mp4"
                                    )
                                )
                            }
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
                                Icons.Default.Add,
                            contentDescription =
                                null,
                            tint =
                                VaultPrimary
                        )


                        Text(
                            text =
                                "Fotoğraf / Video Seç",
                            modifier =
                                Modifier.padding(
                                    start = 8.dp
                                ),
                            color =
                                VaultPrimary,
                            fontWeight =
                                FontWeight.SemiBold
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(
                                12.dp
                            )
                    )


                    Text(
                        text =
                            "JPG, JPEG, PNG, WEBP ve MP4",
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
                                4.dp
                            )
                    )


                    Text(
                        text =
                            "Fotoğraf: en fazla 10 MB • " +
                                    "Video: en fazla 50 MB • " +
                                    "En fazla 3 dosya • Toplam 100 MB",
                        fontSize =
                            11.sp,
                        lineHeight =
                            17.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.55f
                            )
                    )


                    Spacer(
                        modifier =
                            Modifier.height(
                                10.dp
                            )
                    )


                    Text(
                        text =
                            "Not: Bu frontend demo sürümünde seçilen medya cihazdaki dosya üzerinden açılır. " +
                                    "Backend aşamasında medya dosyalarının şifreli kopyası sunucuya aktarılacaktır.",
                        fontSize =
                            11.sp,
                        lineHeight =
                            17.sp,
                        color =
                            VaultPrimary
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
                            recipient.trim(),
                            description.trim(),
                            selectedAttachments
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
                            "Medya Emanetini Kaydet"
                        },
                    fontWeight =
                        FontWeight.Bold,
                    fontSize =
                        15.sp
                )
            }


            Spacer(
                modifier =
                    Modifier.height(
                        24.dp
                    )
            )
        }


        // =====================================================
        // DOSYA KALDIRMA
        // =====================================================

        val attachmentToRemove =
            attachmentPendingRemoval


        if (
            attachmentToRemove != null
        ) {

            AlertDialog(
                onDismissRequest = {

                    attachmentPendingRemoval =
                        null
                },

                title = {

                    Text(
                        text =
                            "Medyayı Kaldır",
                        fontWeight =
                            FontWeight.Bold
                    )
                },

                text = {

                    Text(
                        text =
                            "\"${attachmentToRemove.fileName}\" dosyasını " +
                                    "bu emanetten kaldırmak istediğinizden emin misiniz?\n\n" +
                                    "Bu işlem telefonunuzdaki orijinal dosyayı silmez."
                    )
                },

                confirmButton = {

                    Button(
                        onClick = {

                            selectedAttachments
                                .remove(
                                    attachmentToRemove
                                )

                            attachmentPendingRemoval =
                                null

                            fileErrorMessage =
                                null

                            fileInfoMessage =
                                "Medya dosyası emanetten kaldırıldı."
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
                            "Kaldır"
                        )
                    }
                },

                dismissButton = {

                    TextButton(
                        onClick = {

                            attachmentPendingRemoval =
                                null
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
private fun MediaAttachmentRow(
    attachment: MediaAttachment,
    onOpenClick: () -> Unit,
    onRemoveClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick =
                    onOpenClick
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
                    horizontal = 12.dp,
                    vertical = 10.dp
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
                    17.sp,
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
                        "Görüntülemek için dokunun",
                    fontSize =
                        10.sp,
                    color =
                        VaultPrimary
                )
            }


            IconButton(
                onClick =
                    onRemoveClick
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Delete,
                    contentDescription =
                        "Medyayı Kaldır",
                    tint =
                        Color(
                            0xFFFF6B6B
                        )
                )
            }
        }
    }
}


@Composable
private fun mediaFieldColors() =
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
private fun MediaFormPreview() {

    AfterLifeVaultTheme {

        MediaFormScreen()
    }
}