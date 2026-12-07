package com.afterlifevault.app.security

import org.json.JSONObject
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

internal const val VAULT_FILE_CHUNK_SIZE = 256 * 1024
internal const val MAX_VAULT_FILE_SIZE = 50L * 1024L * 1024L

internal data class VaultFileMetadata(
    val title: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val chunkCount: Int,
)

internal data class PreparedVaultFile(
    val envelope: VaultEnvelope,
    val dataKey: ByteArray,
    val metadata: VaultFileMetadata,
)

internal object VaultFileRules {
    private val documentTypes = setOf("application/pdf")
    private val imageTypes = setOf("image/jpeg", "image/png", "image/webp")
    private val videoTypes = setOf("video/mp4")

    fun isSupported(mimeType: String): Boolean = mimeType in documentTypes + imageTypes + videoTypes

    fun maximumSize(mimeType: String): Long = when {
        mimeType in documentTypes || mimeType in imageTypes -> 10L * 1024L * 1024L
        mimeType in videoTypes -> MAX_VAULT_FILE_SIZE
        else -> 0L
    }

    fun isSizeAllowed(mimeType: String, sizeBytes: Long): Boolean =
        sizeBytes in 1..maximumSize(mimeType)
}

internal class VaultFileCipher(private val random: SecureRandom = SecureRandom()) {
    fun prepare(
        ownerId: UUID,
        itemId: UUID,
        title: String,
        fileName: String,
        mimeType: String,
        sizeBytes: Long,
        wrappingKey: javax.crypto.SecretKey,
    ): PreparedVaultFile {
        require(title.isNotBlank() && title.length <= 255)
        require(fileName.isNotBlank() && fileName.length <= 150 && fileName.none(Char::isISOControl))
        require(VaultFileRules.isSupported(mimeType) && VaultFileRules.isSizeAllowed(mimeType, sizeBytes))
        val count = ((sizeBytes + VAULT_FILE_CHUNK_SIZE - 1) / VAULT_FILE_CHUNK_SIZE).toInt()
        val metadata = VaultFileMetadata(title, fileName, mimeType, sizeBytes, count)
        val dataKey = ByteArray(32).also(random::nextBytes)
        val plaintext = manifest(metadata).toByteArray(Charsets.UTF_8)
        return try {
            PreparedVaultFile(
                VaultTextCipher(random).encryptWithDataKey(ownerId, itemId, plaintext, wrappingKey, dataKey),
                dataKey,
                metadata,
            )
        } catch (failure: Throwable) {
            dataKey.fill(0)
            throw failure
        } finally {
            plaintext.fill(0)
        }
    }

    fun parseManifest(plaintext: ByteArray): VaultFileMetadata {
        return parseManifest(JSONObject(plaintext.toString(Charsets.UTF_8)))
    }

    fun parseManifest(json: JSONObject): VaultFileMetadata {
        require(json.getString("kind") == "file")
        val metadata = VaultFileMetadata(
            title = json.getString("title"),
            fileName = json.getString("fileName"),
            mimeType = json.getString("mimeType"),
            sizeBytes = json.getLong("sizeBytes"),
            chunkCount = json.getInt("chunkCount"),
        )
        require(metadata.title.isNotBlank() && metadata.title.length <= 255)
        require(metadata.fileName.isNotBlank() && metadata.fileName.length <= 150)
        require(VaultFileRules.isSupported(metadata.mimeType))
        require(VaultFileRules.isSizeAllowed(metadata.mimeType, metadata.sizeBytes))
        val expected = ((metadata.sizeBytes + VAULT_FILE_CHUNK_SIZE - 1) / VAULT_FILE_CHUNK_SIZE).toInt()
        require(metadata.chunkCount == expected)
        return metadata
    }

    fun encryptChunk(
        ownerId: UUID,
        itemId: UUID,
        revision: String,
        metadata: VaultFileMetadata,
        index: Int,
        plaintext: ByteArray,
        dataKey: ByteArray,
    ): ByteArray {
        require(dataKey.size == 32 && revision.matches(Regex("[a-f0-9]{64}")))
        require(index in 0 until metadata.chunkCount && plaintext.size == VAULT_FILE_CHUNK_SIZE)
        val nonce = ByteArray(12).also(random::nextBytes)
        val ciphertext = chunkCipher(Cipher.ENCRYPT_MODE, ownerId, itemId, revision, metadata, index, nonce, dataKey)
            .doFinal(plaintext)
        return nonce + ciphertext
    }

    fun decryptChunk(
        ownerId: UUID,
        itemId: UUID,
        revision: String,
        metadata: VaultFileMetadata,
        index: Int,
        encrypted: ByteArray,
        dataKey: ByteArray,
    ): ByteArray {
        require(dataKey.size == 32 && revision.matches(Regex("[a-f0-9]{64}")))
        require(index in 0 until metadata.chunkCount)
        require(encrypted.size == VAULT_FILE_CHUNK_SIZE + 28)
        val padded = try {
            chunkCipher(Cipher.DECRYPT_MODE, ownerId, itemId, revision, metadata, index,
                encrypted.copyOfRange(0, 12), dataKey).doFinal(encrypted, 12, encrypted.size - 12)
        } catch (failure: GeneralSecurityException) {
            throw failure
        }
        val plainSize = plainChunkSize(metadata, index)
        try {
            if (padded.copyOfRange(plainSize, padded.size).any { it != 0.toByte() }) {
                throw GeneralSecurityException("Final file chunk padding is invalid.")
            }
            return padded.copyOf(plainSize)
        } finally {
            padded.fill(0)
        }
    }

    private fun plainChunkSize(metadata: VaultFileMetadata, index: Int): Int =
        minOf(VAULT_FILE_CHUNK_SIZE.toLong(), metadata.sizeBytes - index.toLong() * VAULT_FILE_CHUNK_SIZE).toInt()

    private fun manifest(metadata: VaultFileMetadata) = JSONObject()
        .put("kind", "file")
        .put("title", metadata.title)
        .put("fileName", metadata.fileName)
        .put("mimeType", metadata.mimeType)
        .put("sizeBytes", metadata.sizeBytes)
        .put("chunkCount", metadata.chunkCount)
        .toString()

    private fun chunkCipher(
        mode: Int,
        ownerId: UUID,
        itemId: UUID,
        revision: String,
        metadata: VaultFileMetadata,
        index: Int,
        nonce: ByteArray,
        key: ByteArray,
    ) = Cipher.getInstance("AES/GCM/NoPadding").apply {
        init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(128, nonce))
        updateAAD("afterlife-vault|alv1-file|$ownerId|$itemId|$revision|${metadata.sizeBytes}|${metadata.chunkCount}|$index"
            .toByteArray(Charsets.UTF_8))
    }
}