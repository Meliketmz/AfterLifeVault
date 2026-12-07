package com.afterlifevault.app.data

import com.afterlifevault.app.security.VaultFileCipher
import com.afterlifevault.app.security.VaultFileMetadata
import com.afterlifevault.app.security.VaultTextCipher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.EOFException
import java.io.IOException
import java.io.InputStream
import java.security.GeneralSecurityException
import java.util.UUID
import javax.crypto.SecretKey

internal class VaultFileClient(
    private val api: BackendAccountClient,
    private val vault: EncryptedVaultClient = EncryptedVaultClient(api.origin.toASCIIString()),
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    suspend fun create(
        session: BackendSession,
        ownerId: UUID,
        wrappingKey: SecretKey,
        title: String,
        fileName: String,
        mimeType: String,
        sizeBytes: Long,
        openInput: () -> InputStream,
    ): VaultText = upload(session, ownerId, wrappingKey, UUID.randomUUID(), title, fileName, mimeType,
        sizeBytes, null, openInput)

    suspend fun update(
        session: BackendSession,
        ownerId: UUID,
        wrappingKey: SecretKey,
        existing: VaultText,
        title: String,
        fileName: String,
        mimeType: String,
        sizeBytes: Long,
        openInput: () -> InputStream,
    ): VaultText {
        require(existing.file != null)
        return upload(session, ownerId, wrappingKey, existing.id, title, fileName, mimeType,
            sizeBytes, existing.revision, openInput)
    }

    suspend fun downloadOwner(
        session: BackendSession,
        ownerId: UUID,
        wrappingKey: SecretKey,
        item: VaultText,
        output: java.io.OutputStream,
    ) = withContext(Dispatchers.IO) {
        val metadata = requireNotNull(item.file)
        val envelope = requireNotNull(item.envelope)
        val dataKey = VaultTextCipher().unwrapDataKey(envelope, wrappingKey)
        try {
            downloadChunks(session, ownerId, item.id, item.revision.trim('"'), metadata, dataKey, output,
                "/api/vault-files/items/${item.id}/chunks")
        } finally {
            dataKey.fill(0)
        }
    }

    private suspend fun upload(
        session: BackendSession,
        ownerId: UUID,
        wrappingKey: SecretKey,
        itemId: UUID,
        title: String,
        fileName: String,
        mimeType: String,
        sizeBytes: Long,
        expectedRevision: String?,
        openInput: () -> InputStream,
    ): VaultText = withContext(Dispatchers.IO) {
        if (session.userId != ownerId || !session.isActiveFor(api.origin, nowMillis())) {
            throw AccountHttpException(401)
        }
        val fileCipher = VaultFileCipher()
        val prepared = fileCipher.prepare(ownerId, itemId, title, fileName, mimeType, sizeBytes, wrappingKey)
        val revision = vaultRevision(prepared.envelope.encode()).trim('"')
        var uploadId: String? = null
        try {
            val payload = JSONObject()
                .put("item_id", itemId.toString())
                .put("content", prepared.envelope.encode())
                .put("transfer_size_bytes", prepared.metadata.chunkCount.toLong() *
                    com.afterlifevault.app.security.VAULT_FILE_CHUNK_SIZE)
            val (startStatus, startBody) = if (expectedRevision == null) {
                api.peopleRequest(session, "POST", "/api/vault-files/uploads", setOf(201), payload)
            } else {
                api.peopleRequest(session, "PUT", "/api/vault-files/$itemId/uploads", setOf(200), payload, expectedRevision)
            }
            val start = JSONObject(startBody)
            uploadId = start.getString("upload_id")
            require(start.getInt("chunk_size") == com.afterlifevault.app.security.VAULT_FILE_CHUNK_SIZE)
            require(start.getInt("chunk_count") == prepared.metadata.chunkCount)

            openInput().use { input ->
                for (index in 0 until prepared.metadata.chunkCount) {
                    val remaining = sizeBytes - index.toLong() * com.afterlifevault.app.security.VAULT_FILE_CHUNK_SIZE
                    val length = minOf(com.afterlifevault.app.security.VAULT_FILE_CHUNK_SIZE.toLong(), remaining).toInt()
                    val plain = ByteArray(com.afterlifevault.app.security.VAULT_FILE_CHUNK_SIZE)
                    readFully(input, plain, length)
                    val encrypted = try {
                        fileCipher.encryptChunk(ownerId, itemId, revision, prepared.metadata, index, plain, prepared.dataKey)
                    } finally {
                        plain.fill(0)
                    }
                    try {
                        api.rawRequest("PUT", "/api/vault-files/uploads/$uploadId/chunks/$index", setOf(204),
                            "Bearer ${session.token}", encrypted, session)
                    } finally {
                        encrypted.fill(0)
                    }
                }
                if (input.read() != -1) throw IOException("Selected file changed while uploading.")
            }

            api.peopleRequest(session, "POST", "/api/vault-files/uploads/$uploadId/complete", setOf(200))
            val stored = vault.get(session, itemId)
            val manifest = VaultTextCipher().decrypt(ownerId, stored, wrappingKey)
            val metadata = try {
                fileCipher.parseManifest(manifest)
            } finally {
                manifest.fill(0)
            }
            VaultText(itemId, metadata.title, "", vaultRevision(stored.encode()), metadata, stored)
        } catch (failure: Throwable) {
            val pending = uploadId
            if (pending != null) {
                withContext(NonCancellable) {
                    try {
                        api.peopleRequest(session, "DELETE", "/api/vault-files/uploads/$pending", setOf(204))
                    } catch (_: Exception) {
                        Unit
                    }
                }
            }
            throw failure
        } finally {
            prepared.dataKey.fill(0)
        }
    }

    private suspend fun downloadChunks(
        session: BackendSession,
        ownerId: UUID,
        itemId: UUID,
        revision: String,
        metadata: VaultFileMetadata,
        dataKey: ByteArray,
        output: java.io.OutputStream,
        path: String,
    ) {
        val cipher = VaultFileCipher()
        var total = 0L
        for (index in 0 until metadata.chunkCount) {
            val encrypted = api.rawRequest("GET", "$path/$index", setOf(200), "Bearer ${session.token}", session = session)
            val plain = try {
                cipher.decryptChunk(ownerId, itemId, revision, metadata, index, encrypted, dataKey)
            } finally {
                encrypted.fill(0)
            }
            try {
                output.write(plain)
                total += plain.size
            } finally {
                plain.fill(0)
            }
        }
        output.flush()
        if (total != metadata.sizeBytes) throw GeneralSecurityException("File size does not match encrypted manifest.")
    }

    private fun readFully(input: InputStream, buffer: ByteArray, length: Int) {
        var offset = 0
        while (offset < length) {
            val count = input.read(buffer, offset, length - offset)
            if (count < 0) throw EOFException("Selected file ended before its declared size.")
            if (count > 0) offset += count
        }
    }
}