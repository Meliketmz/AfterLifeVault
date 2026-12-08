package com.afterlifevault.app.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.afterlifevault.app.ui.media.MediaAttachment
import com.afterlifevault.app.ui.media.MediaItem
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.net.URI
import java.security.KeyStore
import java.security.MessageDigest
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal class LocalMediaStore(context: Context, origin: URI, userId: UUID, namespace: String = "media") {
    private val scope = "afterlife-local-$namespace-v1|$origin|$userId".toByteArray()
    private val alias = "media_" + MessageDigest.getInstance("SHA-256")
        .digest(scope).joinToString("") { "%02x".format(it.toInt() and 255) }
    private val file = AtomicFile(File(context.noBackupFilesDir, "$alias.bin"))

    internal fun readBytes(): ByteArray? {
        val encrypted = try { file.readFully() } catch (_: FileNotFoundException) { return null }
        val key = requireNotNull(keyStore().getKey(alias, null) as? SecretKey)
        require(encrypted.size > 12)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, encrypted, 0, 12))
        cipher.updateAAD(scope)
        return cipher.doFinal(encrypted, 12, encrypted.size - 12)
    }

    fun read(): List<MediaItem> {
        val bytes = readBytes() ?: return emptyList()
        return try {
            val rows = JSONArray(bytes.toString(Charsets.UTF_8))
            List(rows.length()) { i ->
                val row = rows.getJSONObject(i)
                val attachments = row.getJSONArray("attachments")
                MediaItem(row.getString("id"), row.getString("title"), row.getString("recipient"),
                    row.getString("description"), row.getString("date"), List(attachments.length()) { j ->
                        val a = attachments.getJSONObject(j)
                        MediaAttachment(a.getString("name"), a.getString("mime"), a.getLong("size"), a.getString("uri"))
                    })
            }
        } finally { bytes.fill(0) }
    }

    fun save(items: List<MediaItem>) {
        val rows = JSONArray()
        items.forEach { item ->
            val attachments = JSONArray()
            item.attachments.forEach { a ->
                attachments.put(JSONObject().put("name", a.fileName).put("mime", a.mimeType)
                    .put("size", a.sizeBytes).put("uri", a.uriString))
            }
            rows.put(JSONObject().put("id", item.id).put("title", item.title).put("recipient", item.recipient)
                .put("description", item.description).put("date", item.date).put("attachments", attachments))
        }
        val bytes = rows.toString().toByteArray(Charsets.UTF_8)
        try { saveBytes(bytes) } finally { bytes.fill(0) }
    }

    internal fun saveBytes(bytes: ByteArray) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val existing = keyStore().getKey(alias, null) as? SecretKey
        val key = existing ?: KeyGenerator.getInstance("AES", "AndroidKeyStore").run {
            init(KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setKeySize(256).setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE).build())
            generateKey()
        }
        cipher.init(Cipher.ENCRYPT_MODE, key)
        require(cipher.iv.size == 12)
        cipher.updateAAD(scope)
        val encrypted = cipher.iv + cipher.doFinal(bytes)
        val stream = file.startWrite()
        try {
            stream.write(encrypted)
            file.finishWrite(stream)
        } catch (failure: Exception) {
            file.failWrite(stream)
            throw failure
        }
    }

    private fun keyStore() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
}
