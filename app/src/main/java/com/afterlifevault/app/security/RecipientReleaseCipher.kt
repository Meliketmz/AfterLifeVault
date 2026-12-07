package com.afterlifevault.app.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.net.URI
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.KeyStore
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.PublicKey
import java.security.interfaces.RSAPublicKey
import java.security.spec.MGF1ParameterSpec
import java.security.spec.X509EncodedKeySpec
import java.util.Base64
import java.util.UUID
import javax.crypto.Cipher
import javax.crypto.spec.OAEPParameterSpec
import javax.crypto.spec.PSource

internal fun releaseEncode(data: ByteArray): String = Base64.getUrlEncoder().withoutPadding().encodeToString(data)
internal fun releaseDecode(encoded: String): ByteArray =
    Base64.getUrlDecoder().decode(encoded).also { require(releaseEncode(it) == encoded) }

private fun sha256(bytes: ByteArray) = MessageDigest.getInstance("SHA-256").digest(bytes)
private fun ByteArray.hex() = joinToString("") { "%02x".format(it.toInt() and 255) }

internal fun releasePublicKey(encoded: String): PublicKey {
    val key = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(releaseDecode(encoded))) as RSAPublicKey
    require(key.modulus.bitLength() == 2048 && key.publicExponent.toInt() == 65537 &&
        encoded == releaseEncode(key.encoded))
    return key
}

internal fun releaseFingerprint(key: PublicKey) = sha256(key.encoded).hex()

internal class ReleaseBinding(
    private val owner: UUID,
    private val recipient: UUID,
    private val item: UUID,
    private val revision: String,
    private val fingerprint: String,
) {
    fun digest(): ByteArray {
        require(revision.matches(Regex("[a-f0-9]{64}")) && fingerprint.matches(Regex("[a-f0-9]{64}")))
        return sha256("alv-release-v1|$owner|$recipient|$item|$revision|$fingerprint".toByteArray(Charsets.UTF_8))
    }
}

internal object RecipientReleaseCipher {
    // Android Keystore'un varsayılan MGF1 özetiyle eski Android sürümlerini de destekle.
    private val params = OAEPParameterSpec("SHA-256", "MGF1", MGF1ParameterSpec.SHA1, PSource.PSpecified.DEFAULT)

    fun unwrap(key: PrivateKey, ciphertext: ByteArray): ByteArray {
        require(ciphertext.size == 256)
        return Cipher.getInstance("RSA/ECB/OAEPPadding").run {
            init(Cipher.DECRYPT_MODE, key, params)
            doFinal(ciphertext)
        }
    }

    fun wrapDataKey(key: PublicKey, dataKey: ByteArray, binding: ReleaseBinding): ByteArray {
        require(dataKey.size == 32)
        val payload = dataKey + binding.digest()
        return try {
            Cipher.getInstance("RSA/ECB/OAEPPadding").run {
                init(Cipher.ENCRYPT_MODE, key, params)
                doFinal(payload)
            }
        } finally {
            payload.fill(0)
        }
    }

    fun unwrapDataKey(key: PrivateKey, encrypted: ByteArray, binding: ReleaseBinding): ByteArray {
        val payload = unwrap(key, encrypted)
        return try {
            require(payload.size == 64 && MessageDigest.isEqual(payload.copyOfRange(32, 64), binding.digest()))
            payload.copyOfRange(0, 32)
        } finally {
            payload.fill(0)
        }
    }
}

internal class RecipientDeviceKey(val public: PublicKey, val private: PrivateKey)

internal object RecipientDeviceKeys {
    @Synchronized
    fun loadOrCreate(origin: URI, invitationId: UUID): RecipientDeviceKey {
        val alias = "alv_recipient_" + sha256("$origin|$invitationId".toByteArray(Charsets.UTF_8)).hex()
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        if (!store.containsAlias(alias)) {
            KeyPairGenerator.getInstance("RSA", "AndroidKeyStore").apply {
                initialize(
                    KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_DECRYPT)
                        .setKeySize(2048)
                        .setDigests(KeyProperties.DIGEST_SHA256)
                        .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_RSA_OAEP)
                        .build(),
                )
            }.generateKeyPair()
        }
        return RecipientDeviceKey(store.getCertificate(alias).publicKey, store.getKey(alias, null) as PrivateKey)
    }
}
