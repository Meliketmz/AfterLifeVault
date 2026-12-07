package com.afterlifevault.app.data

import com.afterlifevault.app.security.RecipientReleaseCipher
import com.afterlifevault.app.security.ReleaseBinding
import com.afterlifevault.app.security.VaultFileCipher
import com.afterlifevault.app.security.VaultFileMetadata
import com.afterlifevault.app.security.VaultTextCipher
import com.afterlifevault.app.security.releaseDecode
import com.afterlifevault.app.security.releaseEncode
import com.afterlifevault.app.security.releaseFingerprint
import com.afterlifevault.app.security.releasePublicKey
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.security.GeneralSecurityException
import java.security.PrivateKey
import java.util.UUID
import javax.crypto.SecretKey

internal class ReleaseChallenge(val id: UUID, val encryptedProof: ByteArray)
internal class RecipientGrant(val token: String, val deadlineMillis: Long)
internal class RecipientAuthorization(val fingerprint: String, val grant: RecipientGrant?)
internal sealed interface OpenedRecipientItem
internal data class OpenedRecipientText(val title: String, val text: String) : OpenedRecipientItem
internal data class OpenedRecipientFile(val metadata: VaultFileMetadata, val temporaryFile: File) : OpenedRecipientItem
internal data class AssignedReleaseKey(
    val id: UUID,
    val name: String,
    val publicKey: String?,
    val fingerprint: String?,
    val prepared: Boolean,
)

internal class RecipientReleaseClient(
    private val api: BackendAccountClient,
    private val vault: EncryptedVaultClient = EncryptedVaultClient(api.origin.toASCIIString()),
    private val elapsedMillis: () -> Long,
) {
    val origin = api.origin

    suspend fun challenge(invitationId: UUID, key: java.security.PublicKey): ReleaseChallenge {
        val row = json("POST", "$PATH/challenge", JSONObject().put("invitation_id", invitationId.toString())
            .put("public_key", releaseEncode(key.encoded)))
        return ReleaseChallenge(row.uuid("challenge_id"), releaseDecode(row.getString("encrypted_proof")))
    }

    suspend fun authorize(challenge: ReleaseChallenge, code: String, key: PrivateKey): RecipientAuthorization {
        val proof = withContext(Dispatchers.Default) {
            val material = RecipientReleaseCipher.unwrap(key, challenge.encryptedProof)
            try {
                require(material.size == 32)
                releaseEncode(material)
            } finally {
                material.fill(0)
            }
        }
        val started = elapsedMillis()
        val row = json("POST", "$PATH/authorize",
            JSONObject().put("challenge_id", challenge.id.toString()).put("code", code).put("proof", proof))
        val grant = if (row.isNull("token")) null else {
            val seconds = row.getInt("expires_in")
            require(seconds in 1..300)
            RecipientGrant(row.getString("token"), started + seconds * 1000L)
        }
        return RecipientAuthorization(row.getString("fingerprint"), grant)
    }

    suspend fun list(grant: RecipientGrant): List<UUID> {
        val rows = JSONArray(api.scopedRequest("GET", "$PATH/items", setOf(200), authorization = auth(grant)).second)
        return List(rows.length()) { rows.getJSONObject(it).uuid("item_id") }
    }

    suspend fun open(
        grant: RecipientGrant,
        item: UUID,
        key: PrivateKey,
        fingerprint: String,
        cacheDirectory: File? = null,
    ): OpenedRecipientItem {
        val row = json("GET", "$PATH/items/$item", authorization = auth(grant))
        return withContext(Dispatchers.IO) {
            require(row.uuid("item_id") == item && row.getString("version") == "alv1")
            val ownerId = row.uuid("owner_id")
            val binding = ReleaseBinding(ownerId, row.uuid("recipient_id"), item, row.getString("revision"), fingerprint)
            val dataKey = RecipientReleaseCipher.unwrapDataKey(key, releaseDecode(row.getString("wrapped_key")), binding)
            try {
                val plain = VaultTextCipher().decryptReleased(ownerId, item, releaseDecode(row.getString("nonce")),
                    releaseDecode(row.getString("ciphertext")), dataKey)
                try {
                    val decoded = JSONObject(plain.toString(Charsets.UTF_8))
                    if (decoded.optString("kind") != "file") {
                        OpenedRecipientText(decoded.getString("title"), decoded.getString("text"))
                    } else {
                        val metadata = VaultFileCipher().parseManifest(decoded)
                        val directory = File(requireNotNull(cacheDirectory), "vault-files").apply { mkdirs() }
                        directory.listFiles().orEmpty()
                            .filter { System.currentTimeMillis() - it.lastModified() > 10 * 60 * 1000L }
                            .forEach(File::delete)
                        val temporary = File.createTempFile("recipient-opened-", ".tmp", directory)
                            .apply { setReadable(false, false); setReadable(true, true) }
                        try {
                            temporary.outputStream().buffered().use { output ->
                                val cipher = VaultFileCipher()
                                for (index in 0 until metadata.chunkCount) {
                                    val encrypted = api.rawRequest("GET", "$PATH/items/$item/chunks/$index", setOf(200),
                                        authorization = auth(grant))
                                    val decrypted = try {
                                        cipher.decryptChunk(ownerId, item, row.getString("revision"), metadata,
                                            index, encrypted, dataKey)
                                    } finally {
                                        encrypted.fill(0)
                                    }
                                    try {
                                        output.write(decrypted)
                                    } finally {
                                        decrypted.fill(0)
                                    }
                                }
                            }
                            if (temporary.length() != metadata.sizeBytes) {
                                throw GeneralSecurityException("File size does not match encrypted manifest.")
                            }
                            OpenedRecipientFile(metadata, temporary)
                        } catch (failure: Throwable) {
                            temporary.delete()
                            throw failure
                        }
                    }
                } finally {
                    plain.fill(0)
                }
            } finally {
                dataKey.fill(0)
            }
        }
    }

    suspend fun ownerKeys(session: BackendSession, item: UUID): List<AssignedReleaseKey> {
        val rows = JSONArray(api.peopleRequest(session, "GET", "$PATH/owner/$item", setOf(200)).second)
        return List(rows.length()) { index ->
            val row = rows.getJSONObject(index)
            AssignedReleaseKey(row.uuid("recipient_id"), row.getString("name"),
                row.optString("public_key").takeUnless { row.isNull("public_key") },
                row.optString("fingerprint").takeUnless { row.isNull("fingerprint") }, row.getBoolean("prepared"))
        }
    }

    suspend fun prepare(
        session: BackendSession, item: UUID, recipient: AssignedReleaseKey, checkedFingerprint: String, ownerKey: SecretKey,
    ) {
        val key = releasePublicKey(requireNotNull(recipient.publicKey))
        val fingerprint = releaseFingerprint(key)
        require(fingerprint == checkedFingerprint && fingerprint == recipient.fingerprint)
        val owner = requireNotNull(session.userId)
        val envelope = vault.get(session, item)
        val revision = vaultRevision(envelope.encode()).trim('"')
        val wrapped = withContext(Dispatchers.Default) {
            val dataKey = VaultTextCipher().unwrapDataKey(envelope, ownerKey)
            try {
                releaseEncode(RecipientReleaseCipher.wrapDataKey(key, dataKey,
                    ReleaseBinding(owner, recipient.id, item, revision, fingerprint)))
            } finally {
                dataKey.fill(0)
            }
        }
        api.peopleRequest(session, "PUT", "$PATH/owner/$item/${recipient.id}", setOf(204),
            JSONObject().put("revision", revision).put("fingerprint", fingerprint).put("wrapped_key", wrapped))
    }

    private suspend fun json(method: String, path: String, body: JSONObject? = null, authorization: String? = null) =
        JSONObject(api.scopedRequest(method, path, setOf(200), body, authorization).second)

    private fun auth(grant: RecipientGrant): String {
        if (elapsedMillis() >= grant.deadlineMillis) throw AccountHttpException(401)
        return "Recipient ${grant.token}"
    }

    private fun JSONObject.uuid(key: String): UUID = UUID.fromString(getString(key))

    private companion object {
        const val PATH = "/api/vault-release"
    }
}
