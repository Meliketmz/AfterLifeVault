package com.afterlifevault.app.security

import java.nio.charset.StandardCharsets.UTF_8
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

internal const val MAX_VAULT_TEXT_BYTES = 64 * 1024

internal class VaultEnvelope private constructor(
    val recordId: UUID,
    val nonce: ByteArray,
    val ciphertext: ByteArray,
    val wrappedKey: ByteArray,
) {
    fun encode(): String = listOf(
        VERSION, recordId.toString(), encodePart(nonce), encodePart(ciphertext), encodePart(wrappedKey),
    ).joinToString(".")

    companion object {
        const val VERSION = "alv1"
        private const val MAX_ENVELOPE_LENGTH = 87_520
        private val encoder = Base64.getUrlEncoder().withoutPadding()
        private val decoder = Base64.getUrlDecoder()

        fun create(recordId: UUID, nonce: ByteArray, ciphertext: ByteArray, wrappedKey: ByteArray): VaultEnvelope {
            require(recordId.version() == 4 && recordId.variant() == 2)
            require(nonce.size == 12 && wrappedKey.size == 40)
            require(ciphertext.size in 17..MAX_VAULT_TEXT_BYTES + 16)
            return VaultEnvelope(recordId, nonce, ciphertext, wrappedKey)
        }

        fun decode(value: String): VaultEnvelope {
            require(value.length <= MAX_ENVELOPE_LENGTH)
            val parts = value.split('.')
            require(parts.size == 5 && parts[0] == VERSION)
            val id = UUID.fromString(parts[1])
            require(id.toString() == parts[1])
            return create(id, decodePart(parts[2]), decodePart(parts[3]), decodePart(parts[4]))
        }

        private fun encodePart(bytes: ByteArray): String = encoder.encodeToString(bytes)

        private fun decodePart(value: String): ByteArray = decoder.decode(value).also {
            require(encodePart(it) == value)
        }
    }
}

internal class VaultTextCipher(private val random: SecureRandom = SecureRandom()) {
    fun encrypt(ownerId: UUID, recordId: UUID, plaintext: ByteArray, wrappingKey: SecretKey): VaultEnvelope {
        require(plaintext.size in 1..MAX_VAULT_TEXT_BYTES)
        val dataKey = ByteArray(32).also(random::nextBytes)
        return try {
            encryptWithDataKey(ownerId, recordId, plaintext, wrappingKey, dataKey)
        } finally {
            dataKey.fill(0)
        }
    }

    fun encryptWithDataKey(
        ownerId: UUID, recordId: UUID, plaintext: ByteArray, wrappingKey: SecretKey, dataKey: ByteArray,
    ): VaultEnvelope {
        require(plaintext.size in 1..MAX_VAULT_TEXT_BYTES && dataKey.size == 32)
        val nonce = ByteArray(12).also(random::nextBytes)
        val cipher = contentCipher(Cipher.ENCRYPT_MODE, dataKey, nonce, ownerId, recordId)
        val wrapped = keyCipher(Cipher.WRAP_MODE, wrappingKey).wrap(SecretKeySpec(dataKey, "AES"))
        return VaultEnvelope.create(recordId, nonce, cipher.doFinal(plaintext), wrapped)
    }

    fun decrypt(ownerId: UUID, envelope: VaultEnvelope, wrappingKey: SecretKey): ByteArray {
        val dataKey = unwrapDataKey(envelope, wrappingKey)
        return try {
            require(dataKey.size == 32)
            decryptReleased(ownerId, envelope.recordId, envelope.nonce, envelope.ciphertext, dataKey)
        } finally {
            dataKey.fill(0)
        }
    }

    fun unwrapDataKey(envelope: VaultEnvelope, wrappingKey: SecretKey): ByteArray =
        keyCipher(Cipher.UNWRAP_MODE, wrappingKey)
            .unwrap(envelope.wrappedKey, "AES", Cipher.SECRET_KEY).encoded

    fun decryptReleased(ownerId: UUID, itemId: UUID, nonce: ByteArray, ciphertext: ByteArray, key: ByteArray): ByteArray {
        require(nonce.size == 12 && ciphertext.size in 17..MAX_VAULT_TEXT_BYTES + 16 && key.size == 32)
        return contentCipher(Cipher.DECRYPT_MODE, key, nonce, ownerId, itemId).doFinal(ciphertext)
    }

    private fun keyCipher(mode: Int, key: SecretKey): Cipher {
        // RFC 3394 anahtar sarmalama bu aşamada yalnızca bellekteki test anahtarıyla kullanılır.
        val material = requireNotNull(key.encoded)
        return try {
            require(material.size == 32)
            Cipher.getInstance("AESWrap").apply { init(mode, SecretKeySpec(material, "AES")) }
        } finally {
            material.fill(0)
        }
    }

    private fun contentCipher(mode: Int, key: ByteArray, nonce: ByteArray, ownerId: UUID, itemId: UUID): Cipher =
        Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(128, nonce))
            updateAAD("afterlife-vault|${VaultEnvelope.VERSION}|$ownerId|$itemId".toByteArray(UTF_8))
        }
}
