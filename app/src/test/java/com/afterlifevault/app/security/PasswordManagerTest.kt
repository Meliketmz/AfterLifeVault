package com.afterlifevault.app.security

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordManagerTest {

    @Test
    fun `correct password should verify successfully`() {
        val rawPassword = "MySecretVaultPassword123!"

        // Hash the password
        val hashedResult = PasswordManager.hashPassword(rawPassword)

        // Verify with the correct password
        val isVerified = PasswordManager.verifyPassword(
            inputPassword = rawPassword,
            storedHashBase64 = hashedResult.hashBase64,
            storedSaltBase64 = hashedResult.saltBase64
        )

        assertTrue(isVerified)
    }

    @Test
    fun `incorrect password should fail verification`() {
        val rawPassword = "MySecretVaultPassword123!"
        val wrongPassword = "WrongPassword321!"

        // Hash the password
        val hashedResult = PasswordManager.hashPassword(rawPassword)

        // Verify with wrong password
        val isVerified = PasswordManager.verifyPassword(
            inputPassword = wrongPassword,
            storedHashBase64 = hashedResult.hashBase64,
            storedSaltBase64 = hashedResult.saltBase64
        )

        assertFalse(isVerified)
    }

    @Test
    fun `different salts should generate different hashes for same password`() {
        val rawPassword = "SamePassword123!"

        val result1 = PasswordManager.hashPassword(rawPassword)
        val result2 = PasswordManager.hashPassword(rawPassword)

        // Hashes and salts must be different due to SecureRandom
        assertNotEquals(result1.saltBase64, result2.saltBase64)
        assertNotEquals(result1.hashBase64, result2.hashBase64)
    }
}
