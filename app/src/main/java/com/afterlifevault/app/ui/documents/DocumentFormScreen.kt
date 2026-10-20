package com.afterlifevault.app.ui.documents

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
import androidx.compose.material.icons.filled.Description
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
fun DocumentFormScreen(
    existingDocument: DocumentItem? = null,
    onBackClick: () -> Unit = {},
    onSaveClick: (
        title: String,
        recipient: String,
        description: String,
        attachments: List<DocumentAttachment>
    ) -> Unit = { _, _, _, _ -> }
) {

    val context =
        LocalContext.current


    val isEditMode =
        existingDocument != null


    // =========================================================
    // FORM VERİLERİ
    // =========================================================

    var title by remember(existingDocument?.id) {

        mutableStateOf(
            existingDocument
                ?.title
                .orEmpty()
        )
    }


    var recipient by remember(existingDocument?.id) {

        mutableStateOf(
            existingDocument
                ?.recipient
                .orEmpty()
        )
    }


    var description by remember(existingDocument?.id) {

        mutableStateOf(
            existingDocument
                ?.description
                .orEmpty()
        )
    }


    var hasAttemptedSubmit by remember {

        mutableStateOf(false)
    }


    // =========================================================
    // DOSYA MESAJLARI
    // =========================================================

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


    // =========================================================
    // KALDIRILMAK İSTENEN DOSYA
    //
    // null değilse onay penceresi gösterilir.
    // =========================================================

    var attachmentPendingRemoval by remember {

        mutableStateOf<DocumentAttachment?>(
            null
        )
    }


    // =========================================================
    // FORMDA BULUNAN DOSYALAR
    //
    // Düzenleme modunda mevcut dosyalar korunur.
    // =========================================================

    val selectedAttachments =
        remember(existingDocument?.id) {

            mutableStateListOf<DocumentAttachment>().apply {

                addAll(
                    existingDocument
                        ?.attachments
                        .orEmpty()
                )
            }
        }


    // =========================================================
    // ANDROID SİSTEM DOSYA SEÇİCİ
    // =========================================================

    val filePickerLauncher =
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


            selectedUris.forEach { uri ->

                // =============================================
                // EN FAZLA 3 DOSYA
                // =============================================

                if (
                    selectedAttachments.size >=
                    DocumentFileRules.MAX_FILE_COUNT
                ) {

                    errors.add(
                        "Bir emanete en fazla " +
                                "${DocumentFileRules.MAX_FILE_COUNT} " +
                                "dosya eklenebilir."
                    )

                    return@forEach
                }


                // =============================================
                // AYNI DOSYA TEKRAR EKLENMESİN
                // =============================================

                val alreadySelected =
                    selectedAttachments.any {

                        it.uriString ==
                                uri.toString()
                    }


                if (alreadySelected) {

                    errors.add(
                        "Bu dosya zaten eklenmiş."
                    )

                    return@forEach
                }


                // =============================================
                // DOSYA DOĞRULAMA
                // =============================================

                val validationResult =
                    validateDocumentFile(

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
                            ?: "Dosya doğrulanamadı."
                    )

                    return@forEach
                }


                val attachment =
                    validationResult
                        .attachment
                        ?: return@forEach


                // =============================================
                // TOPLAM 25 MB
                // =============================================

                val candidateAttachments =
                    selectedAttachments +
                            attachment


                if (
                    !DocumentFileRules
                        .isTotalSizeAllowed(
                            candidateAttachments
                        )
                ) {

                    errors.add(
                        "Bu dosya eklendiğinde toplam dosya " +
                                "boyutu 25 MB sınırını aşıyor."
                    )

                    return@forEach
                }


                // =============================================
                // URI OKUMA İZNİNİ KORUMAYA ÇALIŞ
                // =============================================

                tryPersistDocumentReadPermission(

                    contentResolver =
                        context.contentResolver,

                    uri =
                        uri
                )


                // =============================================
                // DOSYAYI FORMA EKLE
                // =============================================

                selectedAttachments.add(
                    attachment
                )
            }


            if (
                errors.isNotEmpty()
            ) {

                fileErrorMessage =
                    errors
                        .distinct()
                        .joinToString("\n")
            }
        }


    // =========================================================
    // FORM DOĞRULAMA
    // =========================================================

    val isTitleValid =
        title
            .trim()
            .isNotEmpty()


    val isRecipientValid =
        recipient
            .trim()
            .isNotEmpty()


    // Kullanıcı:
    //
    // yalnızca yazılı metin
    // veya
    // yalnızca dosya
    // veya
    // her ikisini birden
    //
    // bırakabilir.
    val hasContent =
        description
            .trim()
            .isNotEmpty() ||
                selectedAttachments
                    .isNotEmpty()


    val isFormValid =
        isTitleValid &&
                isRecipientValid &&
                hasContent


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
                            if (isEditMode) {

                                "Belgeyi Düzenle"

                            } else {

                                "Yeni Belge"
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
                            if (isEditMode) {

                                "Emanet bilgilerini güncelleyin."

                            } else {

                                "Yeni bir belge emaneti oluşturun."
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
            // FORM KARTI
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
                        Modifier.padding(18.dp),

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
                                "Örn. Ev Tapusu"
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
                            documentFieldColors()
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
                            documentFieldColors()
                    )


                    // =========================================
                    // AÇIKLAMA / YAZILI METİN
                    // =========================================

                    OutlinedTextField(
                        value =
                            description,

                        onValueChange = {

                            if (
                                it.length <=
                                3000
                            ) {

                                description =
                                    it
                            }
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        label = {

                            Text(
                                "Açıklama / Yazılı Metin"
                            )
                        },

                        placeholder = {

                            Text(
                                "Belge hakkında açıklama veya " +
                                        "alıcıya bırakmak istediğiniz " +
                                        "talimatı yazın."
                            )
                        },

                        minLines =
                            5,

                        maxLines =
                            10,

                        isError =
                            hasAttemptedSubmit &&
                                    !hasContent,

                        supportingText = {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.SpaceBetween
                            ) {

                                if (
                                    hasAttemptedSubmit &&
                                    !hasContent
                                ) {

                                    Text(
                                        "Yazılı metin veya en az " +
                                                "bir dosya ekleyin."
                                    )

                                } else {

                                    Text("")
                                }


                                Text(
                                    "${description.length} / 3000"
                                )
                            }
                        },

                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),

                        colors =
                            documentFieldColors()
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )


            // =================================================
            // DOSYA EKLERİ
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

                    // =========================================
                    // DOSYA BAŞLIĞI
                    // =========================================

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),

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


                        Text(
                            text =
                                "Dosya Ekleri",

                            modifier =
                                Modifier
                                    .weight(1f)
                                    .padding(
                                        start = 10.dp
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
                                        "${DocumentFileRules.MAX_FILE_COUNT}",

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
                            Modifier.height(14.dp)
                    )


                    // =========================================
                    // DOSYA LİSTESİ
                    // =========================================

                    if (
                        selectedAttachments
                            .isEmpty()
                    ) {

                        Text(
                            text =
                                "Henüz dosya eklenmedi.",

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

                                SelectedAttachmentRow(

                                    attachment =
                                        attachment,


                                    // ---------------------------------
                                    // DOSYAYA BAS → AÇ
                                    // ---------------------------------

                                    onOpenClick = {

                                        fileErrorMessage =
                                            openDocumentAttachment(

                                                context =
                                                    context,

                                                attachment =
                                                    attachment
                                            )
                                    },


                                    // ---------------------------------
                                    // ÇÖP → ONAY PENCERESİ
                                    // ---------------------------------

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


                    // =========================================
                    // BİLGİ MESAJI
                    // =========================================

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

                            lineHeight =
                                17.sp,

                            color =
                                VaultPrimary
                        )
                    }


                    // =========================================
                    // HATA MESAJI
                    // =========================================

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


                    // =========================================
                    // DOSYA SEÇ
                    // =========================================

                    OutlinedButton(
                        onClick = {

                            fileErrorMessage =
                                null

                            fileInfoMessage =
                                null


                            if (
                                selectedAttachments.size >=
                                DocumentFileRules
                                    .MAX_FILE_COUNT
                            ) {

                                fileErrorMessage =
                                    "En fazla " +
                                            "${DocumentFileRules.MAX_FILE_COUNT} " +
                                            "dosya ekleyebilirsiniz."

                            } else {

                                filePickerLauncher.launch(

                                    arrayOf(

                                        "application/pdf",

                                        "image/jpeg",

                                        "image/png",

                                        "image/webp"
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
                                "Dosya Seç",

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
                            "PDF, JPG, JPEG, PNG ve WEBP",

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
                            "Dosya başına en fazla 10 MB • " +
                                    "En fazla 3 dosya • " +
                                    "Toplam en fazla 25 MB",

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
                                6.dp
                            )
                    )


                    Text(
                        text =
                            "Dosyayı görüntülemek için " +
                                    "dosyanın üzerine dokunun.",

                        fontSize =
                            11.sp,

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

                            "Emaneti Kaydet"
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
        // DOSYA KALDIRMA ONAY PENCERESİ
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
                            "Dosyayı Kaldır",

                        fontWeight =
                            FontWeight.Bold
                    )
                },


                text = {

                    Text(
                        text =
                            "\"${attachmentToRemove.fileName}\" " +
                                    "dosyasını bu emanetten kaldırmak " +
                                    "istediğinizden emin misiniz?\n\n" +
                                    "Bu işlem telefonunuzdaki orijinal " +
                                    "dosyayı silmez."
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

                                if (
                                    isEditMode
                                ) {

                                    "Dosya emanetten kaldırıldı. " +
                                            "Değişikliği uygulamak için " +
                                            "\"Değişiklikleri Kaydet\" " +
                                            "butonuna basın."

                                } else {

                                    "Dosya eklerden kaldırıldı."
                                }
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


// =============================================================
// SEÇİLEN DOSYA SATIRI
// =============================================================

@Composable
private fun SelectedAttachmentRow(
    attachment: DocumentAttachment,
    onOpenClick: () -> Unit,
    onRemoveClick: () -> Unit
) {

    Card(
        modifier =
            Modifier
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
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 12.dp,
                        vertical = 10.dp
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
                            start = 10.dp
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
                        "${attachmentTypeText(attachment.mimeType)} • " +
                                formatDocumentFileSize(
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
                        VaultPrimary.copy(
                            alpha = 0.85f
                        )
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
                        "Dosyayı Kaldır",

                    tint =
                        Color(
                            0xFFFF6B6B
                        )
                )
            }
        }
    }
}


// =============================================================
// DOSYA BOYUTU
// =============================================================

private fun formatDocumentFileSize(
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
// DOSYA TÜRÜ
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
// TEXT FIELD RENKLERİ
// =============================================================

@Composable
private fun documentFieldColors() =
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
private fun NewDocumentFormPreview() {

    AfterLifeVaultTheme {

        DocumentFormScreen()
    }
}