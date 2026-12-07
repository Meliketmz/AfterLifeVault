package com.afterlifevault.app.security

import java.net.URI
import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

internal class VaultAccountScope(val origin: URI, val ownerId: UUID) {
    val context: String get() = "${origin.toASCIIString()}|$ownerId"
}

internal class RecoveryEnvelope private constructor(
    val keyId: UUID,
    val salt: ByteArray,
    val nonce: ByteArray,
    val ciphertext: ByteArray,
) {
    fun encode(): String = listOf(
        VERSION, keyId.toString(), recoveryBase64(salt), recoveryBase64(nonce), recoveryBase64(ciphertext),
    ).joinToString(".")

    companion object {
        const val VERSION = "alr1"
        fun create(keyId: UUID, salt: ByteArray, nonce: ByteArray, ciphertext: ByteArray): RecoveryEnvelope {
            require(keyId.version() == 4 && keyId.variant() == 2)
            require(salt.size == 32 && nonce.size == 12 && ciphertext.size == 48)
            return RecoveryEnvelope(keyId, salt, nonce, ciphertext)
        }

        fun decode(encoded: String): RecoveryEnvelope {
            require(encoded.length == 167)
            val parts = encoded.split('.')
            require(parts.size == 5 && parts[0] == VERSION)
            val keyId = UUID.fromString(parts[1])
            require(keyId.toString() == parts[1])
            return create(keyId, decodeRecoveryBase64(parts[2]), decodeRecoveryBase64(parts[3]), decodeRecoveryBase64(parts[4]))
        }
    }
}

internal class VaultRecoverySetup(val code: String, val envelope: RecoveryEnvelope) {
    fun matches(input: String): Boolean {
        val candidate = input.trim()
        if (candidate.length != code.length) return false
        val expectedBytes = code.toByteArray(Charsets.UTF_8)
        val suppliedBytes = candidate.toByteArray(Charsets.UTF_8)
        return try {
            MessageDigest.isEqual(expectedBytes, suppliedBytes)
        } finally {
            expectedBytes.fill(0)
            suppliedBytes.fill(0)
        }
    }
}

internal class VaultRecoveryCipher(private val random: SecureRandom = SecureRandom()) {
    fun create(scope: VaultAccountScope): VaultRecoverySetup {
        val secret = randomBytes(32)
        val accountKey = randomBytes(32)
        val salt = randomBytes(32)
        val nonce = randomBytes(12)
        val keyId = UUID.randomUUID()
        return try {
            val wrapped = cipher(Cipher.ENCRYPT_MODE, scope, keyId, secret, salt, nonce).doFinal(accountKey)
            VaultRecoverySetup(CODE_PREFIX + recoveryBase64(secret), RecoveryEnvelope.create(keyId, salt, nonce, wrapped))
        } finally {
            accountKey.fill(0)
            secret.fill(0)
        }
    }

    fun recover(scope: VaultAccountScope, envelope: RecoveryEnvelope, code: String): SecretKey {
        val normalized = code.trim()
        require(normalized.length == 48 && normalized.startsWith(CODE_PREFIX))
        val secret = decodeRecoveryBase64(normalized.removePrefix(CODE_PREFIX))
        try {
            require(secret.size == 32)
            val key = cipher(
                Cipher.DECRYPT_MODE, scope, envelope.keyId, secret, envelope.salt, envelope.nonce,
            ).doFinal(envelope.ciphertext)
            return try {
                require(key.size == 32)
                SecretKeySpec(key, "AES")
            } finally {
                key.fill(0)
            }
        } finally {
            secret.fill(0)
        }
    }

    private fun cipher(
        mode: Int, scope: VaultAccountScope, keyId: UUID, secret: ByteArray, salt: ByteArray, nonce: ByteArray,
    ): Cipher {
        val context = "${RecoveryEnvelope.VERSION}|${scope.context}|$keyId"
        val info = "afterlife-vault|recovery-kdf|$context".toByteArray(Charsets.UTF_8)
        val extract = Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec(salt, "HmacSHA256")) }
        val prk = extract.doFinal(secret)
        val aesKey = try {
            // HKDF-SHA-256, RFC 5869. 32 bayt çıktı için tek genişletme bloğu yeterlidir.
            Mac.getInstance("HmacSHA256").apply { init(SecretKeySpec(prk, "HmacSHA256")) }
                .doFinal(info + byteArrayOf(1))
        } finally {
            prk.fill(0)
        }
        return try {
            Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(mode, SecretKeySpec(aesKey, "AES"), GCMParameterSpec(128, nonce))
                updateAAD("afterlife-vault|recovery-envelope|$context".toByteArray(Charsets.UTF_8))
            }
        } finally {
            aesKey.fill(0)
        }
    }

    private fun randomBytes(size: Int) = ByteArray(size).also(random::nextBytes)

    private companion object {
        const val CODE_PREFIX = "ALR1-"
    }
}

private fun recoveryBase64(bytes: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)

private fun decodeRecoveryBase64(value: String): ByteArray = Base64.getUrlDecoder().decode(value).also {
    require(recoveryBase64(it) == value)
}
