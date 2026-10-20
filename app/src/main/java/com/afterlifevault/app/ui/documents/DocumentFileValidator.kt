package com.afterlifevault.app.ui.documents

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import java.util.Locale


// =============================================================
// DOSYA DOĞRULAMA SONUCU
//
// attachment:
// Dosya güvenliyse ve kontrollerden geçtiyse dolu.
//
// errorMessage:
// Dosya reddedildiyse kullanıcıya gösterilecek açıklama.
// =============================================================

data class DocumentFileValidationResult(

    val attachment: DocumentAttachment? = null,

    val errorMessage: String? = null
) {

    val isValid: Boolean
        get() = attachment != null
}


// =============================================================
// SEÇİLEN DOSYAYI DOĞRULA
// =============================================================

fun validateDocumentFile(
    contentResolver: ContentResolver,
    uri: Uri
): DocumentFileValidationResult {

    // =========================================================
    // 1. MIME TYPE
    // =========================================================

    val mimeType =

        contentResolver
            .getType(uri)
            ?.substringBefore(";")
            ?.trim()
            ?.lowercase(Locale.ROOT)


    if (mimeType == null) {

        return DocumentFileValidationResult(
            errorMessage =
                "Dosyanın türü belirlenemedi."
        )
    }


    if (
        !DocumentFileRules
            .isMimeTypeAllowed(mimeType)
    ) {

        return DocumentFileValidationResult(
            errorMessage =
                "Bu dosya türüne izin verilmiyor. " +
                        "Yalnızca PDF, JPG, JPEG, PNG ve WEBP " +
                        "dosyaları kabul edilir."
        )
    }


    // =========================================================
    // 2. DOSYA ADI
    // =========================================================

    val rawFileName =

        queryDocumentDisplayName(
            contentResolver = contentResolver,
            uri = uri
        )


    if (rawFileName.isNullOrBlank()) {

        return DocumentFileValidationResult(
            errorMessage =
                "Dosya adı okunamadı."
        )
    }


    val fileName =
        sanitizeDocumentFileName(
            rawFileName
        )


    // =========================================================
    // 3. UZANTI + MIME TYPE UYUMU
    //
    // Sadece dosya adının .pdf olması yeterli değildir.
    // Ancak uzantı da MIME türüyle uyumlu olmalıdır.
    // =========================================================

    if (
        !isExtensionCompatibleWithMimeType(
            fileName = fileName,
            mimeType = mimeType
        )
    ) {

        return DocumentFileValidationResult(
            errorMessage =
                "Dosya uzantısı ile dosya türü uyuşmuyor."
        )
    }


    // =========================================================
    // 4. DOSYA BOYUTU
    // =========================================================

    var fileSize =

        queryDocumentSize(
            contentResolver = contentResolver,
            uri = uri
        )


    // Bazı Android dosya sağlayıcıları dosya boyutunu
    // metadata üzerinden bildirmeyebilir.
    //
    // Böyle bir durumda dosyayı kontrollü biçimde okuyup
    // boyutunu hesaplıyoruz.
    if (
        fileSize == null ||
        fileSize <= 0L
    ) {

        fileSize =

            calculateDocumentSizeSafely(
                contentResolver = contentResolver,
                uri = uri
            )
    }


    if (fileSize == null) {

        return DocumentFileValidationResult(
            errorMessage =
                "Dosya boyutu güvenli şekilde okunamadı."
        )
    }


    if (
        !DocumentFileRules
            .isFileSizeAllowed(fileSize)
    ) {

        return DocumentFileValidationResult(
            errorMessage =
                "Dosya boyutu 10 MB sınırını aşıyor."
        )
    }


    // =========================================================
    // 5. GERÇEK DOSYA İMZASI
    //
    // Burada yalnızca:
    //
    // dosya.jpg
    // veya
    // MIME = image/jpeg
    //
    // bilgisine güvenmiyoruz.
    //
    // Dosyanın gerçek ilk byte'larını kontrol ediyoruz.
    // =========================================================

    val hasValidSignature =

        hasValidDocumentSignature(
            contentResolver = contentResolver,
            uri = uri,
            mimeType = mimeType
        )


    if (!hasValidSignature) {

        return DocumentFileValidationResult(
            errorMessage =
                "Dosyanın gerçek içeriği bildirilen " +
                        "dosya türüyle uyuşmuyor."
        )
    }


    // =========================================================
    // TÜM KONTROLLER BAŞARILI
    // =========================================================

    return DocumentFileValidationResult(

        attachment = DocumentAttachment(

            fileName =
                fileName,

            mimeType =
                mimeType,

            sizeBytes =
                fileSize,

            uriString =
                uri.toString()
        )
    )
}


// =============================================================
// DOSYA ADINI OKU
// =============================================================

private fun queryDocumentDisplayName(
    contentResolver: ContentResolver,
    uri: Uri
): String? {

    return try {

        contentResolver.query(
            uri,
            arrayOf(
                OpenableColumns.DISPLAY_NAME
            ),
            null,
            null,
            null
        )?.use { cursor ->

            if (!cursor.moveToFirst()) {

                return@use null
            }


            val columnIndex =
                cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )


            if (
                columnIndex < 0 ||
                cursor.isNull(columnIndex)
            ) {

                null

            } else {

                cursor.getString(
                    columnIndex
                )
            }
        }

    } catch (_: Exception) {

        null
    }
}


// =============================================================
// DOSYA BOYUTUNU METADATA'DAN OKU
// =============================================================

private fun queryDocumentSize(
    contentResolver: ContentResolver,
    uri: Uri
): Long? {

    return try {

        contentResolver.query(
            uri,
            arrayOf(
                OpenableColumns.SIZE
            ),
            null,
            null,
            null
        )?.use { cursor ->

            if (!cursor.moveToFirst()) {

                return@use null
            }


            val columnIndex =
                cursor.getColumnIndex(
                    OpenableColumns.SIZE
                )


            if (
                columnIndex < 0 ||
                cursor.isNull(columnIndex)
            ) {

                null

            } else {

                cursor.getLong(
                    columnIndex
                )
            }
        }

    } catch (_: Exception) {

        null
    }
}


// =============================================================
// BOYUT METADATA'DAN GELMEZSE KONTROLLÜ OKUMA
//
// Burada dosyayı sınırsız biçimde okumuyoruz.
//
// 10 MB sınırı aşılır aşılmaz okumayı bırakıyoruz.
// =============================================================

private fun calculateDocumentSizeSafely(
    contentResolver: ContentResolver,
    uri: Uri
): Long? {

    return try {

        contentResolver
            .openInputStream(uri)
            ?.use { inputStream ->

                val buffer =
                    ByteArray(8192)


                var totalBytes =
                    0L


                while (true) {

                    val bytesRead =
                        inputStream.read(
                            buffer
                        )


                    if (bytesRead == -1) {

                        break
                    }


                    totalBytes +=
                        bytesRead


                    // Dosya zaten maksimum boyutu geçti.
                    // Devamını okumaya gerek yok.
                    if (
                        totalBytes >
                        DocumentFileRules
                            .MAX_FILE_SIZE_BYTES
                    ) {

                        break
                    }
                }


                totalBytes
            }

    } catch (_: Exception) {

        null
    }
}


// =============================================================
// DOSYA ADINI GÖSTERİM İÇİN TEMİZLE
// =============================================================

private fun sanitizeDocumentFileName(
    fileName: String
): String {

    val cleanedName =

        fileName
            .filter {
                !it.isISOControl()
            }
            .trim()
            .take(120)


    return if (
        cleanedName.isBlank()
    ) {

        "belge"

    } else {

        cleanedName
    }
}


// =============================================================
// UZANTI + MIME TYPE KONTROLÜ
// =============================================================

private fun isExtensionCompatibleWithMimeType(
    fileName: String,
    mimeType: String
): Boolean {

    val extension =

        fileName
            .substringAfterLast(
                ".",
                ""
            )
            .lowercase(
                Locale.ROOT
            )


    return when (mimeType) {

        "application/pdf" ->

            extension == "pdf"


        "image/jpeg" ->

            extension == "jpg" ||
                    extension == "jpeg"


        "image/png" ->

            extension == "png"


        "image/webp" ->

            extension == "webp"


        else ->

            false
    }
}


// =============================================================
// GERÇEK DOSYA İMZASI KONTROLÜ
// =============================================================

private fun hasValidDocumentSignature(
    contentResolver: ContentResolver,
    uri: Uri,
    mimeType: String
): Boolean {

    val header =

        readDocumentHeader(
            contentResolver = contentResolver,
            uri = uri
        )
            ?: return false


    return when (mimeType) {

        // -----------------------------------------------------
        // PDF
        //
        // %PDF-
        // -----------------------------------------------------

        "application/pdf" -> {

            containsByteSequence(

                data =
                    header,

                sequence =
                    byteArrayOf(
                        0x25,
                        0x50,
                        0x44,
                        0x46,
                        0x2D
                    )
            )
        }


        // -----------------------------------------------------
        // JPEG
        //
        // FF D8 FF
        // -----------------------------------------------------

        "image/jpeg" -> {

            header.size >= 3 &&

                    unsignedByte(
                        header[0]
                    ) == 0xFF &&

                    unsignedByte(
                        header[1]
                    ) == 0xD8 &&

                    unsignedByte(
                        header[2]
                    ) == 0xFF
        }


        // -----------------------------------------------------
        // PNG
        //
        // 89 50 4E 47 0D 0A 1A 0A
        // -----------------------------------------------------

        "image/png" -> {

            startsWithBytes(

                data =
                    header,

                expected =
                    byteArrayOf(

                        0x89.toByte(),

                        0x50,

                        0x4E,

                        0x47,

                        0x0D,

                        0x0A,

                        0x1A,

                        0x0A
                    )
            )
        }


        // -----------------------------------------------------
        // WEBP
        //
        // RIFF....WEBP
        // -----------------------------------------------------

        "image/webp" -> {

            header.size >= 12 &&

                    header[0] ==
                    'R'.code.toByte() &&

                    header[1] ==
                    'I'.code.toByte() &&

                    header[2] ==
                    'F'.code.toByte() &&

                    header[3] ==
                    'F'.code.toByte() &&

                    header[8] ==
                    'W'.code.toByte() &&

                    header[9] ==
                    'E'.code.toByte() &&

                    header[10] ==
                    'B'.code.toByte() &&

                    header[11] ==
                    'P'.code.toByte()
        }


        else -> {

            false
        }
    }
}


// =============================================================
// DOSYANIN İLK 1024 BYTE'INI OKU
//
// Dosyanın tamamını belleğe almıyoruz.
// =============================================================

private fun readDocumentHeader(
    contentResolver: ContentResolver,
    uri: Uri
): ByteArray? {

    return try {

        contentResolver
            .openInputStream(uri)
            ?.use { inputStream ->

                val buffer =
                    ByteArray(1024)


                var totalRead =
                    0


                while (
                    totalRead <
                    buffer.size
                ) {

                    val bytesRead =

                        inputStream.read(

                            buffer,

                            totalRead,

                            buffer.size -
                                    totalRead
                        )


                    if (bytesRead <= 0) {

                        break
                    }


                    totalRead +=
                        bytesRead
                }


                buffer.copyOf(
                    totalRead
                )
            }

    } catch (_: Exception) {

        null
    }
}


// =============================================================
// BYTE DİZİSİ BAŞLANGIÇ KONTROLÜ
// =============================================================

private fun startsWithBytes(
    data: ByteArray,
    expected: ByteArray
): Boolean {

    if (
        data.size <
        expected.size
    ) {

        return false
    }


    expected.indices.forEach {
            index ->

        if (
            data[index] !=
            expected[index]
        ) {

            return false
        }
    }


    return true
}


// =============================================================
// BYTE DİZİSİ İÇİNDE İMZA ARA
//
// PDF imzasının ilk 1024 byte içinde bulunmasına izin veriyoruz.
// =============================================================

private fun containsByteSequence(
    data: ByteArray,
    sequence: ByteArray
): Boolean {

    if (
        sequence.isEmpty() ||
        data.size <
        sequence.size
    ) {

        return false
    }


    for (
    startIndex in
    0..data.size - sequence.size
    ) {

        var matches =
            true


        for (
        sequenceIndex in
        sequence.indices
        ) {

            if (
                data[
                    startIndex +
                            sequenceIndex
                ] !=
                sequence[
                    sequenceIndex
                ]
            ) {

                matches =
                    false

                break
            }
        }


        if (matches) {

            return true
        }
    }


    return false
}


// =============================================================
// BYTE'I 0-255 ARALIĞINDA KARŞILAŞTIRMAK İÇİN
// =============================================================

private fun unsignedByte(
    value: Byte
): Int {

    return value
        .toInt() and 0xFF
}


// =============================================================
// URI OKUMA İZNİNİ KORUMAYA ÇALIŞ
//
// ACTION_OPEN_DOCUMENT üzerinden seçilen dosyalarda Android
// izin veriyorsa uygulamanın URI okuma yetkisini korur.
//
// Sağlayıcı desteklemiyorsa uygulama çökmez.
// =============================================================

fun tryPersistDocumentReadPermission(
    contentResolver: ContentResolver,
    uri: Uri
): Boolean {

    return try {

        contentResolver
            .takePersistableUriPermission(

                uri,

                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )


        true

    } catch (_: SecurityException) {

        false

    } catch (_: IllegalArgumentException) {

        false
    }
}