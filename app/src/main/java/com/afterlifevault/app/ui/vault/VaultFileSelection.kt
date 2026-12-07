package com.afterlifevault.app.ui.vault

import android.content.ContentResolver
import android.net.Uri
import com.afterlifevault.app.security.VaultFileRules
import com.afterlifevault.app.ui.documents.tryPersistDocumentReadPermission
import com.afterlifevault.app.ui.documents.validateDocumentFile
import com.afterlifevault.app.ui.media.tryPersistMediaReadPermission
import com.afterlifevault.app.ui.media.validateMediaFile
import java.util.Locale

internal data class VaultFileSelection(
    val uri: Uri,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val persistedPermission: Boolean,
)

internal data class VaultFileSelectionResult(
    val selection: VaultFileSelection? = null,
    val error: String? = null,
)

internal fun validateVaultFileSelection(contentResolver: ContentResolver, uri: Uri): VaultFileSelectionResult {
    val mimeType = contentResolver.getType(uri)?.substringBefore(';')?.trim()?.lowercase(Locale.ROOT)
        ?: return VaultFileSelectionResult(error = "Dosyanın türü belirlenemedi.")
    if (!VaultFileRules.isSupported(mimeType)) {
        return VaultFileSelectionResult(error = "Yalnızca PDF, JPG, PNG, WEBP ve MP4 dosyaları desteklenir.")
    }

    val (name, size, persisted) = when (mimeType) {
        "video/mp4" -> {
            val result = validateMediaFile(contentResolver, uri)
            val attachment = result.attachment
                ?: return VaultFileSelectionResult(error = result.errorMessage ?: "Video doğrulanamadı.")
            Triple(attachment.fileName, attachment.sizeBytes, tryPersistMediaReadPermission(contentResolver, uri))
        }
        else -> {
            val result = validateDocumentFile(contentResolver, uri)
            val attachment = result.attachment
                ?: return VaultFileSelectionResult(error = result.errorMessage ?: "Dosya doğrulanamadı.")
            val safeName = attachment.fileName.substringAfterLast('/').substringAfterLast('\\')
                .filterNot(Char::isISOControl).trim().take(150)
            if (safeName.isBlank()) return VaultFileSelectionResult(error = "Dosya adı geçersiz.")
            Triple(safeName, attachment.sizeBytes, tryPersistDocumentReadPermission(contentResolver, uri))
        }
    }
    if (!VaultFileRules.isSizeAllowed(mimeType, size)) {
        return VaultFileSelectionResult(error = "Dosya türü için boyut sınırı aşıldı.")
    }
    return VaultFileSelectionResult(VaultFileSelection(uri, name, mimeType, size, persisted))
}