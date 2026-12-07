package com.afterlifevault.app.ui.vault

import android.content.Intent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.io.RandomAccessFile

@RunWith(AndroidJUnit4::class)
class VaultFileSelectionDeviceTest {
    @Test
    fun systemDocumentUriSelectionValidatesSyntheticDocumentsImagesAndVideo() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.cacheDir, "vault-files/selection-test").apply { mkdirs() }
        val picker = ActivityResultContracts.OpenDocument().createIntent(context,
            arrayOf("application/pdf", "image/jpeg", "image/png", "image/webp", "video/mp4"))
        assertEquals(Intent.ACTION_OPEN_DOCUMENT, picker.action)
        val fixtures = listOf(
            "sample.pdf" to "%PDF-1.7 synthetic".toByteArray(),
            "sample.jpg" to byteArrayOf(0xff.toByte(), 0xd8.toByte(), 0xff.toByte(), 0x00),
            "sample.png" to byteArrayOf(0x89.toByte(), 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a),
            "sample.webp" to "RIFF\u0000\u0000\u0000\u0000WEBP".toByteArray(),
            "sample.mp4" to byteArrayOf(0x00, 0x00, 0x00, 0x18, 0x66, 0x74, 0x79, 0x70,
                0x69, 0x73, 0x6f, 0x6d, 0x00, 0x00, 0x00, 0x00),
        )
        try {
            for ((name, bytes) in fixtures) {
                val file = File(directory, name).apply { writeBytes(bytes) }
                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                val result = validateVaultFileSelection(context.contentResolver, uri)
                assertNotNull("$name should be accepted", result.selection)
                assertEquals(name, result.selection?.fileName)
                assertEquals(bytes.size.toLong(), result.selection?.sizeBytes)
            }

            val unsupported = File(directory, "sample.txt").apply { writeText("synthetic") }
            val unsupportedUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", unsupported)
            assertFalse(validateVaultFileSelection(context.contentResolver, unsupportedUri).selection != null)

            val oversized = File(directory, "oversized.pdf")
            RandomAccessFile(oversized, "rw").use { file ->
                file.write("%PDF-1.7".toByteArray())
                file.setLength(10L * 1024L * 1024L + 1)
            }
            val oversizedUri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", oversized)
            assertNotNull(validateVaultFileSelection(context.contentResolver, oversizedUri).error)
        } finally {
            directory.deleteRecursively()
        }
    }
}
