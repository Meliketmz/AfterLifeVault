package com.afterlifevault.app.security

import com.afterlifevault.app.data.vaultRevision
import org.json.JSONObject
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Test
import java.security.GeneralSecurityException
import java.util.UUID
import javax.crypto.spec.SecretKeySpec

class VaultFileCipherTest {
    @Test
    fun encryptedManifestAndChunksShareTheAlv1DataKeyAndAuthenticatePosition() {
        val owner = UUID.randomUUID()
        val item = UUID.randomUUID()
        val wrappingKey = SecretKeySpec(ByteArray(32) { 31 }, "AES")
        val fileCipher = VaultFileCipher()
        val prepared = fileCipher.prepare(owner, item, "Sentetik belge", "sample.pdf", "application/pdf",
            VAULT_FILE_CHUNK_SIZE.toLong() + 19, wrappingKey)
        val revision = vaultRevision(prepared.envelope.encode()).trim('"')
        val recoveredKey = VaultTextCipher().unwrapDataKey(prepared.envelope, wrappingKey)
        assertArrayEquals(prepared.dataKey, recoveredKey)

        val original = ByteArray(VAULT_FILE_CHUNK_SIZE + 19) { (it % 251).toByte() }
        val paddedFirst = original.copyOfRange(0, VAULT_FILE_CHUNK_SIZE)
        val paddedLast = ByteArray(VAULT_FILE_CHUNK_SIZE).also {
            original.copyInto(it, 0, VAULT_FILE_CHUNK_SIZE, original.size)
        }
        val first = fileCipher.encryptChunk(owner, item, revision, prepared.metadata, 0,
            paddedFirst, prepared.dataKey)
        val last = fileCipher.encryptChunk(owner, item, revision, prepared.metadata, 1,
            paddedLast, prepared.dataKey)
        assertFalse(first.contentEquals(original.copyOfRange(0, VAULT_FILE_CHUNK_SIZE)))
        assertArrayEquals(original.copyOfRange(0, VAULT_FILE_CHUNK_SIZE),
            fileCipher.decryptChunk(owner, item, revision, prepared.metadata, 0, first, recoveredKey))
        assertArrayEquals(original.copyOfRange(VAULT_FILE_CHUNK_SIZE, original.size),
            fileCipher.decryptChunk(owner, item, revision, prepared.metadata, 1, last, recoveredKey))
        assertThrows(GeneralSecurityException::class.java) {
            fileCipher.decryptChunk(owner, item, "0".repeat(64), prepared.metadata, 0, first, recoveredKey)
        }
        assertThrows(GeneralSecurityException::class.java) {
            fileCipher.decryptChunk(UUID.randomUUID(), item, revision, prepared.metadata, 0, first, recoveredKey)
        }
        val tampered = first.clone().also { it[it.lastIndex] = (it.last().toInt() xor 1).toByte() }
        assertThrows(GeneralSecurityException::class.java) {
            fileCipher.decryptChunk(owner, item, revision, prepared.metadata, 0, tampered, recoveredKey)
        }

        val manifest = VaultTextCipher().decrypt(owner, prepared.envelope, wrappingKey)
        try {
            val metadata = fileCipher.parseManifest(manifest)
            assertEquals("sample.pdf", metadata.fileName)
            assertEquals("application/pdf", metadata.mimeType)
            assertEquals(2, metadata.chunkCount)
            assertEquals("file", JSONObject(manifest.toString(Charsets.UTF_8)).getString("kind"))
        } finally {
            manifest.fill(0)
            paddedFirst.fill(0)
            paddedLast.fill(0)
            prepared.dataKey.fill(0)
            recoveredKey.fill(0)
        }
    }

    @Test
    fun supportedTypesHaveBoundedDocumentImageAndVideoSizes() {
        assertEquals(10L * 1024 * 1024, VaultFileRules.maximumSize("application/pdf"))
        assertEquals(10L * 1024 * 1024, VaultFileRules.maximumSize("image/jpeg"))
        assertEquals(50L * 1024 * 1024, VaultFileRules.maximumSize("video/mp4"))
        assertFalse(VaultFileRules.isSupported("application/zip"))
        assertFalse(VaultFileRules.isSizeAllowed("video/mp4", 50L * 1024 * 1024 + 1))
    }
}