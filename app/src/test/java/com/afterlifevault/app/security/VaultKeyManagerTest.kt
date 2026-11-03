package com.afterlifevault.app.security

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VaultKeyManagerTest {

    @Test
    fun `deriveAndStoreMasterKey should derive AES key and store in RAM`() {
        val password = "MyVaultPassword123!"
        val salt = PasswordManager.generateSalt()
        val hashedResult = PasswordManager.hashPassword(password, salt)

        // Ensure initially locked
        VaultKeyManager.lockVault()
        assertFalse(VaultKeyManager.isVaultUnlocked())
        assertNull(VaultKeyManager.getActiveMasterKey())

        // Derive Key
        val secretKey = VaultKeyManager.deriveAndStoreMasterKey(password, hashedResult.saltBase64)

        assertNotNull(secretKey)
        assertEquals("AES", secretKey.algorithm)
        assertTrue(VaultKeyManager.isVaultUnlocked())
        assertEquals(VaultKeyManager.getActiveMasterKey(), secretKey)

        // Lock vault and verify RAM is cleared
        VaultKeyManager.lockVault()
        assertFalse(VaultKeyManager.isVaultUnlocked())
        assertNull(VaultKeyManager.getActiveMasterKey())
    }
}
