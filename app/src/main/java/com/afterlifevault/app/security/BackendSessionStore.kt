package com.afterlifevault.app.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.AtomicFile
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.data.parseBackendUserId
import org.json.JSONObject
import java.io.File
import java.io.FileNotFoundException
import java.net.URI
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

internal class BackendSessionStore(
    context: Context,
    private val origin: URI,
    name: String = "backend-session",
) {
    private val file = AtomicFile(File(context.noBackupFilesDir, "$name.bin"))
    private val keyAlias = "afterlife_$name"

    @Synchronized
    fun read(): BackendSession? {
        val encrypted = try {
            file.readFully()
        } catch (_: FileNotFoundException) {
            return null
        }
        require(encrypted.size > IV_SIZE)
        val key = keyStore().getKey(keyAlias, null) as? SecretKey
        if (key == null) {
            file.delete()
            return null
        }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, encrypted, 0, IV_SIZE))
        val plain = cipher.doFinal(encrypted, IV_SIZE, encrypted.size - IV_SIZE)
        val json = JSONObject(plain.toString(Charsets.UTF_8))
        if (json.optString("origin") != origin.toASCIIString()) {
            clear()
            return null
        }
        return BackendSession(
            json.getString("token"), json.getString("email"), json.getLong("expiresAt"), origin,
            json.optString("name").takeUnless { json.isNull("name") || it.isBlank() },
            parseBackendUserId(json),
        )
    }

    @Synchronized
    fun save(session: BackendSession) {
        require(session.origin == origin)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
        val json = JSONObject()
            .put("token", session.token)
            .put("email", session.email)
            .put("expiresAt", session.expiresAtMillis)
            .put("origin", session.origin.toASCIIString())
            .put("name", session.name)
            .put("id", session.userId?.toString())
        require(cipher.iv.size == IV_SIZE)
        val encrypted = cipher.iv + cipher.doFinal(json.toString().toByteArray(Charsets.UTF_8))
        val stream = file.startWrite()
        try {
            stream.write(encrypted)
            file.finishWrite(stream)
        } catch (error: Exception) {
            file.failWrite(stream)
            throw error
        }
    }

    @Synchronized
    fun clear() {
        file.delete()
        keyStore().deleteEntry(keyAlias)
    }

    private fun getOrCreateKey(): SecretKey {
        (keyStore().getKey(keyAlias, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore").apply {
            init(
                KeyGenParameterSpec.Builder(keyAlias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build(),
            )
        }.generateKey()
    }

    private fun keyStore() = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private companion object {
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val IV_SIZE = 12
    }
}
