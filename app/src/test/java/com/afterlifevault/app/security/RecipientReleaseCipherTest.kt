package com.afterlifevault.app.security

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.security.GeneralSecurityException
import java.security.KeyPairGenerator
import java.util.UUID
import javax.crypto.spec.SecretKeySpec

class RecipientReleaseCipherTest {
    @Test
    fun unwrapRequiresRecipientAndBoundRevisionThenAuthenticatesContent() {
        val generator = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }
        val recipient = generator.generateKeyPair()
        val outsider = generator.generateKeyPair()
        val owner = UUID.randomUUID()
        val id = UUID.randomUUID()
        val person = UUID.randomUUID()
        val revision = "a".repeat(64)
        val fingerprint = releaseFingerprint(recipient.public)
        val binding = ReleaseBinding(owner, person, id, revision, fingerprint)
        val cipher = VaultTextCipher()
        val wrapping = SecretKeySpec(ByteArray(32) { 42 }, "AES")
        val plain = "Sentetik emanet".toByteArray()
        val envelope = cipher.encrypt(owner, id, plain, wrapping)
        val wrapped = RecipientReleaseCipher.wrapDataKey(recipient.public, cipher.unwrapDataKey(envelope, wrapping), binding)
        assertThrows(GeneralSecurityException::class.java) {
            RecipientReleaseCipher.unwrapDataKey(outsider.private, wrapped, binding)
        }
        for (invalid in listOf(
            ReleaseBinding(UUID.randomUUID(), person, id, revision, fingerprint),
            ReleaseBinding(owner, UUID.randomUUID(), id, revision, fingerprint),
            ReleaseBinding(owner, person, UUID.randomUUID(), revision, fingerprint),
            ReleaseBinding(owner, person, id, "b".repeat(64), fingerprint),
        )) {
            assertThrows(IllegalArgumentException::class.java) {
                RecipientReleaseCipher.unwrapDataKey(recipient.private, wrapped, invalid)
            }
        }
        val key = RecipientReleaseCipher.unwrapDataKey(recipient.private, wrapped, binding)
        assertArrayEquals(plain, cipher.decryptReleased(owner, id, envelope.nonce, envelope.ciphertext, key))
        val corrupted = envelope.ciphertext.clone().also { it[0] = (it[0].toInt() xor 1).toByte() }
        assertThrows(GeneralSecurityException::class.java) {
            cipher.decryptReleased(owner, id, envelope.nonce, corrupted, key)
        }
    }
}
