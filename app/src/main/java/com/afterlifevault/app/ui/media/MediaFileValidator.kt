package com.afterlifevault.app.ui.media

import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import java.util.Locale


data class MediaFileValidationResult(
    val attachment: MediaAttachment? = null,
    val errorMessage: String? = null
) {

    val isValid: Boolean
        get() = attachment != null
}


fun validateMediaFile(
    contentResolver: ContentResolver,
    uri: Uri
): MediaFileValidationResult {

    // =========================================================
    // MIME TYPE
    // =========================================================

    val mimeType =
        contentResolver
            .getType(uri)
            ?.substringBefore(";")
            ?.trim()
            ?.lowercase(Locale.ROOT)

    if (mimeType == null) {

        return MediaFileValidationResult(
            errorMessage =
                "Dosyanın türü belirlenemedi."
        )
    }


    if (
        !MediaFileRules
            .isMimeTypeAllowed(mimeType)
    ) {

        return MediaFileValidationResult(
            errorMessage =
                "Bu dosya türüne izin verilmiyor. " +
                        "Yalnızca JPG, JPEG, PNG, WEBP ve MP4 kabul edilir."
        )
    }


    // =========================================================
    // DOSYA ADI
    // =========================================================

    val rawFileName =
        queryMediaDisplayName(
            contentResolver = contentResolver,
            uri = uri
        )

    if (
        rawFileName.isNullOrBlank()
    ) {

        return MediaFileValidationResult(
            errorMessage =
                "Dosya adı okunamadı."
        )
    }


    val fileName =
        sanitizeMediaFileName(
            rawFileName
        )


    // =========================================================
    // UZANTI + MIME TYPE
    // =========================================================

    if (
        !isMediaExtensionCompatible(
            fileName = fileName,
            mimeType = mimeType
        )
    ) {

        return MediaFileValidationResult(
            errorMessage =
                "Dosya uzantısı ile dosya türü uyuşmuyor."
        )
    }


    // =========================================================
    // DOSYA BOYUTU
    // =========================================================

    var fileSize =
        queryMediaSize(
            contentResolver = contentResolver,
            uri = uri
        )


    if (
        fileSize == null ||
        fileSize <= 0L
    ) {

        fileSize =
            calculateMediaSizeSafely(
                contentResolver = contentResolver,
                uri = uri,
                maximumSize =
                    MediaFileRules
                        .maximumFileSize(
                            mimeType
                        )
            )
    }


    if (fileSize == null) {

        return MediaFileValidationResult(
            errorMessage =
                "Dosya boyutu güvenli şekilde okunamadı."
        )
    }


    if (
        !MediaFileRules
            .isFileSizeAllowed(
                mimeType = mimeType,
                sizeBytes = fileSize
            )
    ) {

        val maximumMb =
            if (
                MediaFileRules.isVideo(
                    mimeType
                )
            ) {
                50
            } else {
                10
            }

        return MediaFileValidationResult(
            errorMessage =
                "Bu medya dosyası $maximumMb MB sınırını aşıyor."
        )
    }


    // =========================================================
    // GERÇEK DOSYA İMZASI
    // =========================================================

    if (
        !hasValidMediaSignature(
            contentResolver = contentResolver,
            uri = uri,
            mimeType = mimeType
        )
    ) {

        return MediaFileValidationResult(
            errorMessage =
                "Dosyanın gerçek içeriği bildirilen dosya türüyle uyuşmuyor."
        )
    }


    return MediaFileValidationResult(

        attachment =
            MediaAttachment(
                fileName = fileName,
                mimeType = mimeType,
                sizeBytes = fileSize,
                uriString = uri.toString()
            )
    )
}


// =============================================================
// DOSYA ADI
// =============================================================

private fun queryMediaDisplayName(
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

            if (
                !cursor.moveToFirst()
            ) {

                return@use null
            }


            val index =
                cursor.getColumnIndex(
                    OpenableColumns.DISPLAY_NAME
                )


            if (
                index < 0 ||
                cursor.isNull(index)
            ) {

                null

            } else {

                cursor.getString(
                    index
                )
            }
        }

    } catch (_: Exception) {

        null
    }
}


// =============================================================
// DOSYA BOYUTU
// =============================================================

private fun queryMediaSize(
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

            if (
                !cursor.moveToFirst()
            ) {

                return@use null
            }


            val index =
                cursor.getColumnIndex(
                    OpenableColumns.SIZE
                )


            if (
                index < 0 ||
                cursor.isNull(index)
            ) {

                null

            } else {

                cursor.getLong(
                    index
                )
            }
        }

    } catch (_: Exception) {

        null
    }
}


// =============================================================
// BOYUT METADATA'DAN GELMEZSE
// =============================================================

private fun calculateMediaSizeSafely(
    contentResolver: ContentResolver,
    uri: Uri,
    maximumSize: Long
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


                    if (
                        bytesRead == -1
                    ) {

                        break
                    }


                    totalBytes +=
                        bytesRead


                    if (
                        totalBytes >
                        maximumSize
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
// DOSYA ADINI TEMİZLE
// =============================================================

private fun sanitizeMediaFileName(
    fileName: String
): String {

    val cleaned =
        fileName
            .substringAfterLast("/")
            .substringAfterLast("\\")
            .filterNot {
                it.isISOControl()
            }
            .trim()
            .take(150)


    return cleaned.ifBlank {
        "media_file"
    }
}


// =============================================================
// MIME / UZANTI UYUMU
// =============================================================

private fun isMediaExtensionCompatible(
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


    return when (
        mimeType
    ) {

        "image/jpeg" ->
            extension == "jpg" ||
                    extension == "jpeg"

        "image/png" ->
            extension == "png"

        "image/webp" ->
            extension == "webp"

        "video/mp4" ->
            extension == "mp4"

        else ->
            false
    }
}


// =============================================================
// DOSYA İMZASI
// =============================================================

private fun hasValidMediaSignature(
    contentResolver: ContentResolver,
    uri: Uri,
    mimeType: String
): Boolean {

    val header =
        try {

            contentResolver
                .openInputStream(uri)
                ?.use { stream ->

                    val buffer =
                        ByteArray(16)

                    val count =
                        stream.read(buffer)


                    if (
                        count <= 0
                    ) {

                        null

                    } else {

                        buffer.copyOf(
                            count
                        )
                    }
                }

        } catch (_: Exception) {

            null
        }
            ?: return false


    return when (
        mimeType
    ) {

        // JPEG: FF D8 FF
        "image/jpeg" ->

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


        // PNG
        "image/png" ->

            header.size >= 8 &&
                    unsignedByte(header[0]) == 0x89 &&
                    header[1] == 0x50.toByte() &&
                    header[2] == 0x4E.toByte() &&
                    header[3] == 0x47.toByte() &&
                    header[4] == 0x0D.toByte() &&
                    header[5] == 0x0A.toByte() &&
                    header[6] == 0x1A.toByte() &&
                    header[7] == 0x0A.toByte()


        // WEBP: RIFF .... WEBP
        "image/webp" ->

            header.size >= 12 &&
                    String(
                        header,
                        0,
                        4,
                        Charsets.US_ASCII
                    ) == "RIFF" &&
                    String(
                        header,
                        8,
                        4,
                        Charsets.US_ASCII
                    ) == "WEBP"


        // MP4: box type ftyp
        "video/mp4" ->

            header.size >= 8 &&
                    String(
                        header,
                        4,
                        4,
                        Charsets.US_ASCII
                    ) == "ftyp"


        else ->
            false
    }
}


private fun unsignedByte(
    value: Byte
): Int {

    return value
        .toInt() and 0xFF
}


// =============================================================
// URI OKUMA İZNİ
// =============================================================

fun tryPersistMediaReadPermission(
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


// =============================================================
// MEDYA DOSYASINI AÇ
// =============================================================

fun openMediaAttachment(
    context: Context,
    attachment: MediaAttachment
): String? {

    if (
        !MediaFileRules
            .isMimeTypeAllowed(
                attachment.mimeType
            )
    ) {

        return "Bu medya türünün açılmasına izin verilmiyor."
    }


    if (
        attachment.uriString
            .isBlank()
    ) {

        return "Bu demo kaydının cihazda açılabilir bir dosyası bulunmuyor."
    }


    val uri =
        Uri.parse(
            attachment.uriString
        )


    if (
        uri.scheme !=
        ContentResolver.SCHEME_CONTENT
    ) {

        return "Geçersiz medya adresi."
    }


    val intent =
        Intent(
            Intent.ACTION_VIEW
        ).apply {

            setDataAndType(
                uri,
                attachment.mimeType
            )

            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }


    return try {

        context.startActivity(
            Intent.createChooser(
                intent,
                "Medya dosyasını aç"
            )
        )

        null

    } catch (_: ActivityNotFoundException) {

        "Bu medya dosyasını açabilecek bir uygulama bulunamadı."

    } catch (_: SecurityException) {

        "Medya dosyasına erişim izni bulunmuyor."

    } catch (_: Exception) {

        "Medya dosyası açılamadı."
    }
}