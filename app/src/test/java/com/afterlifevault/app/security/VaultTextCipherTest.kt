package com.afterlifevault.app.security

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test
import java.security.GeneralSecurityException
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.spec.SecretKeySpec

class VaultTextCipherTest {
    private val crypto = VaultTextCipher()
    private val owner = UUID.randomUUID()
    private val record = UUID.randomUUID()
    private val random = SecureRandom()
    private val wrappingKey = SecretKeySpec(ByteArray(32).also(random::nextBytes), "AES")
    private val text = "Sentetik emanet • Türkçe".toByteArray()

    @Test
    fun roundTripAndIndependentRevisions() {
        val first = crypto.encrypt(owner, record, text, wrappingKey)
        val second = crypto.encrypt(owner, record, text, wrappingKey)
        assertEquals(record, VaultEnvelope.decode(first.encode()).recordId)
        assertEquals(12, first.nonce.size)
        assertEquals(text.size + 16, first.ciphertext.size)
        assertFalse(first.nonce.contentEquals(second.nonce))
        assertFalse(first.wrappedKey.contentEquals(second.wrappedKey))
        assertFalse(first.ciphertext.contentEquals(second.ciphertext))
        assertArrayEquals(text, crypto.decrypt(owner, VaultEnvelope.decode(first.encode()), wrappingKey))
        assertArrayEquals(text, crypto.decrypt(owner, second, wrappingKey))
    }

    @Test
    fun wrongKeyOwnerAndRecordFailAuthentication() {
        val envelope = crypto.encrypt(owner, record, text, wrappingKey)
        val wrongKey = SecretKeySpec(ByteArray(32).also(random::nextBytes), "AES")
        assertThrows(GeneralSecurityException::class.java) { crypto.decrypt(owner, envelope, wrongKey) }
        assertThrows(GeneralSecurityException::class.java) { crypto.decrypt(UUID.randomUUID(), envelope, wrappingKey) }
        val moved = VaultEnvelope.decode(envelope.encode().replace(record.toString(), UUID.randomUUID().toString()))
        assertThrows(GeneralSecurityException::class.java) { crypto.decrypt(owner, moved, wrappingKey) }
    }

    @Test
    fun tamperedCiphertextNonceAndWrappedKeyCannotBeOpened() {
        val envelope = crypto.encrypt(owner, record, text, wrappingKey)
        for (part in listOf(envelope.ciphertext, envelope.nonce, envelope.wrappedKey)) {
            val original = part[0]
            part[0] = (original.toInt() xor 1).toByte()
            assertThrows(GeneralSecurityException::class.java) { crypto.decrypt(owner, envelope, wrappingKey) }
            part[0] = original
        }
    }

    @Test
    fun rejectsUnknownVersionAndNonCanonicalEncoding() {
        val envelope = crypto.encrypt(owner, record, text, wrappingKey).encode()
        val parts = envelope.split('.')
        assertThrows(IllegalArgumentException::class.java) { VaultEnvelope.decode(envelope.replace("alv1.", "alv2.")) }
        assertThrows(IllegalArgumentException::class.java) { VaultEnvelope.decode(envelope + "=") }
        assertThrows(IllegalArgumentException::class.java) {
            VaultEnvelope.decode(parts.toMutableList().apply { this[2] = "AA" }.joinToString("."))
        }
    }
}
