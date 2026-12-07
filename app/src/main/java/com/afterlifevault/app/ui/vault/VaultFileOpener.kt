package com.afterlifevault.app.ui.vault

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import androidx.core.content.FileProvider
import com.afterlifevault.app.security.VaultFileMetadata
import java.io.File
import java.util.UUID

internal object VaultFileOpener {
    private const val CLEANUP_DELAY_MILLIS = 10 * 60 * 1000L
    private val handler = Handler(Looper.getMainLooper())

    fun createTemporaryPlaintext(context: Context, metadata: VaultFileMetadata): File {
        val directory = File(context.cacheDir, "vault-files").apply { mkdirs() }
        directory.listFiles().orEmpty().filter { System.currentTimeMillis() - it.lastModified() > CLEANUP_DELAY_MILLIS }
            .forEach(File::delete)
        val extension = metadata.fileName.substringAfterLast('.', "bin")
            .filter { it.isLetterOrDigit() }.take(8).ifBlank { "bin" }
        return File.createTempFile("opened-${UUID.randomUUID()}-", ".$extension", directory)
            .apply { setReadable(false, false); setReadable(true, true) }
    }

    fun openAndScheduleCleanup(context: Context, file: File, metadata: VaultFileMetadata): String? {
        return try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val view = Intent(Intent.ACTION_VIEW).setDataAndType(uri, metadata.mimeType)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            context.startActivity(Intent.createChooser(view, "Emanet dosyasını aç"))
            handler.postDelayed({ file.delete() }, CLEANUP_DELAY_MILLIS)
            null
        } catch (_: ActivityNotFoundException) {
            file.delete()
            "Bu dosyayı açabilecek bir uygulama bulunamadı."
        } catch (_: IllegalArgumentException) {
            file.delete()
            "Geçici dosya güvenli şekilde paylaşılamadı."
        } catch (_: SecurityException) {
            file.delete()
            "Dosyayı açma izni verilemedi."
        }
    }
}