package com.afterlifevault.app.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * AfterLife Vault Güvenli Parola Yönetimi ve Hash Modülü
 *
 * Bu sınıf, kullanıcı parolalarını güvenli bir şekilde tuzlamak (salt),
 * iteratif olarak hash'lemek (PBKDF2WithHmacSHA256) ve doğrulama
 * işlemlerini gerçekleştirmek için bağımsız bir modül olarak tasarlanmıştır.
 */
object PasswordManager {

    // Kriptografik Sabitler
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATION_COUNT = 100_000 // 100 Bin İterasyon (Key Stretching)
    private const val KEY_LENGTH_BITS = 256     // 256-bit Hash Çıktısı
    private const val SALT_BYTE_SIZE = 16       // 128-bit Kriptografik Rastgele Tuz

    /**
     * Parola Hash Sonucunu Temsil Eden Veri Sınıfı
     */
    data class HashedPassword(
        val hashBase64: String,
        val saltBase64: String
    )

    /**
     * Güvenli, rastgele 16-byte (128-bit) tuz (salt) üretir.
     */
    fun generateSalt(): ByteArray {
        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTE_SIZE)
        random.nextBytes(salt)
        return salt
    }

    /**
     * Düz metin parolayı ve tuzu alıp [ITERATION_COUNT] kez hash'ler.
     *
     * @param password Kullanıcının girdiği düz metin parola
     * @param salt Kriptografik rastgele tuz
     * @return HashedPassword (Base64 formatında hash ve tuz)
     */
    fun hashPassword(password: String, salt: ByteArray = generateSalt()): HashedPassword {
        val keySpec = PBEKeySpec(
            password.toCharArray(),
            salt,
            ITERATION_COUNT,
            KEY_LENGTH_BITS
        )
        val keyFactory = SecretKeyFactory.getInstance(ALGORITHM)
        val hashBytes = keyFactory.generateSecret(keySpec).encoded

        val hashBase64 = Base64.getEncoder().encodeToString(hashBytes)
        val saltBase64 = Base64.getEncoder().encodeToString(salt)

        return HashedPassword(
            hashBase64 = hashBase64,
            saltBase64 = saltBase64
        )
    }

    /**
     * Girilen düz metin parolayı, önceden kaydedilmiş tuz ve hash ile karşılaştırır.
     *
     * Zamanlama Saldırılarına (Timing Attack) karşı korunmak amacıyla [MessageDigest.isEqual] kullanılır.
     *
     * @param inputPassword Doğrulanacak parola
     * @param storedHashBase64 Saklanan Base64 formatındaki hash
     * @param storedSaltBase64 Saklanan Base64 formatındaki tuz
     * @return Parola doğru ise true, aksi halde false
     */
    fun verifyPassword(
        inputPassword: String,
        storedHashBase64: String,
        storedSaltBase64: String
    ): Boolean {
        return try {
            val storedSaltBytes = Base64.getDecoder().decode(storedSaltBase64)
            val storedHashBytes = Base64.getDecoder().decode(storedHashBase64)

            val computedHashResult = hashPassword(inputPassword, storedSaltBytes)
            val computedHashBytes = Base64.getDecoder().decode(computedHashResult.hashBase64)

            // Constant-time comparison (Zamanlama saldırılarına karşı güvenli)
            MessageDigest.isEqual(storedHashBytes, computedHashBytes)
        } catch (_: Exception) {
            false
        }
    }
}
