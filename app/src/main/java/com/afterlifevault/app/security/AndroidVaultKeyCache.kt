package com.afterlifevault.app.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

internal interface VaultKeyCache {
    fun read(scope: VaultAccountScope, envelope: RecoveryEnvelope): SecretKey?
    fun save(scope: VaultAccountScope, envelope: RecoveryEnvelope, accountKey: SecretKey)
}

internal class AndroidVaultKeyCache(
    context: Context,
    private val prefix: String = "vault-account-key",
) : VaultKeyCache {
    private val directory = context.noBackupFilesDir

    override fun read(scope: VaultAccountScope, envelope: RecoveryEnvelope): SecretKey? = synchronized(cacheLock) {
        val name = name(scope)
        val sealed = try {
            file(name).readFully()
        } catch (_: FileNotFoundException) {
            return@synchronized null
        }
        if (sealed.size != 60) return@synchronized null
        val deviceKey = keyStore().getKey(name, null) as? SecretKey ?: return@synchronized null
        try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, deviceKey, GCMParameterSpec(128, sealed, 0, 12))
            cipher.updateAAD(aad(scope, envelope))
            val material = cipher.doFinal(sealed, 12, sealed.size - 12)
            try {
                SecretKeySpec(material, "AES")
            } finally {
                material.fill(0)
            }
        } catch (_: GeneralSecurityException) {
            null
        }
    }

    override fun save(scope: VaultAccountScope, envelope: RecoveryEnvelope, accountKey: SecretKey) = synchronized(cacheLock) {
        val name = name(scope)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateDeviceKey(name))
        require(cipher.iv.size == 12)
        cipher.updateAAD(aad(scope, envelope))
        val material = accountKey.encoded
        val encrypted = try {
            require(material.size == 32)
            cipher.iv + cipher.doFinal(material)
        } finally {
            material.fill(0)
        }
        val file = file(name)
        val stream = file.startWrite()
        try {
            stream.write(encrypted)
            file.finishWrite(stream)
        } catch (error: Exception) {
            file.failWrite(stream)
            throw error
        }
    }

    private fun getOrCreateDeviceKey(name: String): SecretKey {
        (keyStore().getKey(name, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(
                KeyGenParameterSpec.Builder(name, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setKeySize(256)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build(),
            )
        }.generateKey()
    }

    private fun file(name: String) = AtomicFile(File(directory, "$name.bin"))
    private fun keyStore() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
    private fun name(scope: VaultAccountScope): String =
        "$prefix-" + java.util.Base64.getUrlEncoder().withoutPadding().encodeToString(digest(scope.context))

    private fun aad(scope: VaultAccountScope, envelope: RecoveryEnvelope): ByteArray =
        digest("afterlife-vault|device-cache|1|${scope.context}|${envelope.encode()}")

    private fun digest(value: String): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))

    private companion object {
        val cacheLock = Any()
    }
}
