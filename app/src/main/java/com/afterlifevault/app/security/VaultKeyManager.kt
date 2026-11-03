package com.afterlifevault.app.security

import java.util.Base64
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * AfterLife Vault In-Memory KDF & AES Master Key Yönetim Modülü
 *
 * Bu modül, kullanıcının parolası ve tuzundan (salt) KDF (PBKDF2) kullanarak
 * 256-bit AES Şifreleme Anahtarı (SecretKey) türetir.
 *
 * Üretilen anahtar diske KESİNLİKLE yazılmaz, yalnızca uygulama açıkken RAM bellekte saklanır.
 * İleride veri şifreleme/çözme (AES-GCM) işlemlerinde bu anahtar kullanılacaktır.
 */
object VaultKeyManager {

    private const val KDF_ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val KEY_ALGORITHM = "AES"
    private const val ITERATIONS = 100_000
    private const val KEY_LENGTH_BITS = 256

    // Yalnızca RAM bellekte tutulan aktif Master Şifreleme Anahtarı
    @Volatile
    private var activeMasterKey: SecretKey? = null

    /**
     * Kullanıcı parolası ve tuzundan KDF (PBKDF2) ile 256-bit AES anahtarı türetir
     * ve bellek (RAM) üzerinde aktif oturum anahtarı olarak saklar.
     */
    fun deriveAndStoreMasterKey(password: String, saltBase64: String): SecretKey {
        val saltBytes = Base64.getDecoder().decode(saltBase64)
        val pbeKeySpec = PBEKeySpec(
            password.toCharArray(),
            saltBytes,
            ITERATIONS,
            KEY_LENGTH_BITS
        )

        val factory = SecretKeyFactory.getInstance(KDF_ALGORITHM)
        val secretKeyBytes = factory.generateSecret(pbeKeySpec).encoded

        val aesSecretKey = SecretKeySpec(secretKeyBytes, KEY_ALGORITHM)

        // RAM üzerinde sakla
        this.activeMasterKey = aesSecretKey

        return aesSecretKey
    }

    /**
     * RAM üzerinde saklanan aktif AES Şifreleme Anahtarını döndürür.
     * Kasa kilitliyse veya anahtar türetilmediyse null döner.
     */
    fun getActiveMasterKey(): SecretKey? {
        return activeMasterKey
    }

    /**
     * Kasanın kilitli olup olmadığını (RAM'de geçerli bir anahtar olup olmadığını) kontrol eder.
     */
    fun isVaultUnlocked(): Boolean {
        return activeMasterKey != null
    }

    /**
     * Oturumu kapatır veya kasayı kilitler.
     * Anahtarı RAM bellekten tamamen siler (temizler).
     */
    fun lockVault() {
        activeMasterKey = null
    }
}
