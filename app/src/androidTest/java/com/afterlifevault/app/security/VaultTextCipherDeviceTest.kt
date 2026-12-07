package com.afterlifevault.app.security

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Test
import org.junit.runner.RunWith
import java.security.SecureRandom
import java.util.UUID
import javax.crypto.spec.SecretKeySpec

@RunWith(AndroidJUnit4::class)
class VaultTextCipherDeviceTest {
    @Test
    fun supportedAndroidProvidersRoundTripAndRotateDataKeys() {
        val owner = UUID.randomUUID()
        val record = UUID.randomUUID()
        val key = SecretKeySpec(ByteArray(32).also(SecureRandom()::nextBytes), "AES")
        val text = "Sentetik cihaz testi".toByteArray()
        val cipher = VaultTextCipher()
        val first = cipher.encrypt(owner, record, text, key)
        val revised = cipher.encrypt(owner, record, text, key)
        assertFalse(first.nonce.contentEquals(revised.nonce))
        assertFalse(first.wrappedKey.contentEquals(revised.wrappedKey))
        assertArrayEquals(text, cipher.decrypt(owner, VaultEnvelope.decode(first.encode()), key))
    }
}
