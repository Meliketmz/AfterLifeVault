package com.afterlifevault.app.data

import com.afterlifevault.app.security.MAX_VAULT_TEXT_BYTES
import com.afterlifevault.app.security.VaultEnvelope
import com.afterlifevault.app.security.VaultTextCipher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.security.GeneralSecurityException
import java.util.UUID
import javax.crypto.SecretKey

internal class VaultText(val id: UUID, val title: String, val text: String)

internal sealed interface VaultResult<out T> {
    data object Loading : VaultResult<Nothing>
    data object Empty : VaultResult<Nothing>
    class Success<T>(val value: T) : VaultResult<T>
    class Failure(val reason: VaultFailure) : VaultResult<Nothing>
}

internal enum class VaultFailure {
    SESSION_REQUIRED, FORBIDDEN, NOT_FOUND, CONFLICT, INVALID_TEXT,
    NETWORK, TIMEOUT, INVALID_RESPONSE, CRYPTO, SERVER,
}

// Uygulama bu depoyu henüz oluşturmaz. Geçici sarma anahtarı yalnızca sentetik testlerden gelir.
internal class EncryptedVaultRepository(
    private val client: EncryptedVaultClient,
    private val ownerId: UUID,
    private val currentSession: () -> BackendSession?,
    private val wrappingKey: SecretKey,
    private val cipher: VaultTextCipher = VaultTextCipher(),
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    fun create(id: UUID, title: String, text: String): Flow<VaultResult<VaultText>> = operation { session ->
        VaultResult.Success(open(client.create(session, seal(id, title, text))))
    }

    fun list(): Flow<VaultResult<List<VaultText>>> = operation { session ->
        val items = client.list(session).map(::open)
        if (items.isEmpty()) VaultResult.Empty else VaultResult.Success(items)
    }

    fun detail(id: UUID): Flow<VaultResult<VaultText>> = operation { session ->
        VaultResult.Success(open(client.get(session, id)))
    }

    fun update(id: UUID, title: String, text: String): Flow<VaultResult<VaultText>> = operation { session ->
        VaultResult.Success(open(client.update(session, seal(id, title, text))))
    }

    fun delete(id: UUID): Flow<VaultResult<Unit>> = operation { session ->
        client.delete(session, id)
        VaultResult.Success(Unit)
    }

    private fun seal(id: UUID, title: String, text: String): VaultEnvelope {
        if (title.isBlank() || title.length > 255 || text.isBlank() || text.length > MAX_VAULT_TEXT_BYTES) {
            throw InvalidVaultTextException()
        }
        val plaintext = JSONObject().put("title", title).put("text", text).toString().toByteArray(Charsets.UTF_8)
        return try {
            if (plaintext.size > MAX_VAULT_TEXT_BYTES) throw InvalidVaultTextException()
            cipher.encrypt(ownerId, id, plaintext, wrappingKey)
        } finally {
            plaintext.fill(0)
        }
    }

    private fun open(envelope: VaultEnvelope): VaultText {
        val plaintext = cipher.decrypt(ownerId, envelope, wrappingKey)
        return try {
            val item = JSONObject(plaintext.toString(Charsets.UTF_8))
            VaultText(envelope.recordId, item.getString("title"), item.getString("text"))
        } finally {
            plaintext.fill(0)
        }
    }

    private fun isActive(session: BackendSession): Boolean =
        session.userId == ownerId && session.isActiveFor(client.origin, nowMillis()) && currentSession() === session

    private fun <T> operation(action: suspend (BackendSession) -> VaultResult<T>): Flow<VaultResult<T>> = flow {
        emit(VaultResult.Loading)
        val session = currentSession()
        if (session == null || !isActive(session)) {
            emit(VaultResult.Failure(VaultFailure.SESSION_REQUIRED))
            return@flow
        }
        val result = try {
            action(session)
        } catch (error: VaultHttpException) {
            VaultResult.Failure(when (error.status) {
                401 -> VaultFailure.SESSION_REQUIRED
                403 -> VaultFailure.FORBIDDEN
                404 -> VaultFailure.NOT_FOUND
                409 -> VaultFailure.CONFLICT
                422 -> VaultFailure.INVALID_RESPONSE
                else -> VaultFailure.SERVER
            })
        } catch (_: SocketTimeoutException) {
            VaultResult.Failure(VaultFailure.TIMEOUT)
        } catch (_: IOException) {
            VaultResult.Failure(VaultFailure.NETWORK)
        } catch (_: InvalidVaultTextException) {
            VaultResult.Failure(VaultFailure.INVALID_TEXT)
        } catch (_: GeneralSecurityException) {
            VaultResult.Failure(VaultFailure.CRYPTO)
        } catch (_: JSONException) {
            VaultResult.Failure(VaultFailure.INVALID_RESPONSE)
        } catch (_: IllegalArgumentException) {
            VaultResult.Failure(VaultFailure.INVALID_RESPONSE)
        }
        emit(if (isActive(session)) result else VaultResult.Failure(VaultFailure.SESSION_REQUIRED))
    }

    private class InvalidVaultTextException : Exception()
}
