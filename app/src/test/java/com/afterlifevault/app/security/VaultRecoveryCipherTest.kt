package com.afterlifevault.app.security

import com.afterlifevault.app.data.normalizeBackendOrigin
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.GeneralSecurityException
import java.util.UUID

class VaultRecoveryCipherTest {
    private val cipher = VaultRecoveryCipher()
    private val scope = VaultAccountScope(normalizeBackendOrigin("https://vault.example.invalid"), UUID.randomUUID())

    @Test
    fun confirmationRestoresSameKeyAndFreshSetupRotatesRandomInputs() {
        val setup = cipher.create(scope)
        val second = cipher.create(scope)
        val encoded = setup.envelope.encode()
        val restored = RecoveryEnvelope.decode(encoded)
        assertTrue(setup.matches(setup.code))
        assertFalse(setup.matches(second.code))
        assertFalse(encoded.contains(setup.code))
        assertFalse(setup.envelope.nonce.contentEquals(second.envelope.nonce))
        assertFalse(setup.envelope.salt.contentEquals(second.envelope.salt))
        assertArrayEquals(cipher.recover(scope, setup.envelope, setup.code).encoded, cipher.recover(scope, restored, setup.code).encoded)
    }

    @Test
    fun wrongAccountOriginCodeOrCiphertextFailsAuthentication() {
        val setup = cipher.create(scope)
        val envelope = setup.envelope
        val otherCode = cipher.create(scope).code
        val otherOwner = VaultAccountScope(scope.origin, UUID.randomUUID())
        val otherOrigin = VaultAccountScope(normalizeBackendOrigin("https://other.example.invalid"), scope.ownerId)
        assertThrows(GeneralSecurityException::class.java) { cipher.recover(scope, envelope, otherCode) }
        assertThrows(GeneralSecurityException::class.java) { cipher.recover(otherOwner, envelope, setup.code) }
        assertThrows(GeneralSecurityException::class.java) { cipher.recover(otherOrigin, envelope, setup.code) }
        for (part in listOf(envelope.ciphertext, envelope.nonce, envelope.salt)) {
            val original = part[0]
            part[0] = (original.toInt() xor 1).toByte()
            assertThrows(GeneralSecurityException::class.java) { cipher.recover(scope, envelope, setup.code) }
            part[0] = original
        }
        val changedId = RecoveryEnvelope.create(UUID.randomUUID(), envelope.salt, envelope.nonce, envelope.ciphertext)
        assertThrows(GeneralSecurityException::class.java) { cipher.recover(scope, changedId, setup.code) }
    }

    @Test
    fun rejectsUnsupportedVersionAndNonCanonicalFields() {
        val valid = cipher.create(scope).envelope.encode()
        assertThrows(IllegalArgumentException::class.java) { RecoveryEnvelope.decode(valid.replace("alr1.", "alr2.")) }
        assertThrows(IllegalArgumentException::class.java) { RecoveryEnvelope.decode(valid.dropLast(1) + "=") }
        assertThrows(IllegalArgumentException::class.java) { RecoveryEnvelope.decode(valid.dropLast(2)) }
    }
}
