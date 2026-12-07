package com.afterlifevault.app.data

import com.afterlifevault.app.security.RecoveryEnvelope
import com.afterlifevault.app.security.VaultAccountScope
import com.afterlifevault.app.security.VaultKeyCache
import com.afterlifevault.app.security.VaultRecoveryCipher
import com.afterlifevault.app.security.VaultRecoverySetup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.security.GeneralSecurityException
import java.util.UUID
import javax.crypto.SecretKey

internal interface VaultRecoveryApi {
    suspend fun recovery(session: BackendSession): RecoveryEnvelope?
    suspend fun createRecovery(session: BackendSession, envelope: RecoveryEnvelope): RecoveryEnvelope
}

internal sealed interface VaultUnlockState {
    data object NotConfigured : VaultUnlockState
    data object NeedsRecovery : VaultUnlockState
    class Unlocked(val key: SecretKey, val ownerId: UUID) : VaultUnlockState
}

internal class RecoveryCodeRejected : Exception()
internal class RecoveryEnvelopeChanged : Exception()
internal class VaultCacheUnavailable : Exception()

internal class VaultRecoveryManager(
    private val api: VaultRecoveryApi,
    private val cache: VaultKeyCache,
    private val sessionProvider: () -> BackendSession?,
    private val cipher: VaultRecoveryCipher = VaultRecoveryCipher(),
    private val nowMillis: () -> Long = System::currentTimeMillis,
) {
    suspend fun inspect(): VaultUnlockState {
        val session = currentSession()
        val scope = scope(session)
        val envelope = api.recovery(session)
        ensureActive(session)
        if (envelope == null) return VaultUnlockState.NotConfigured
        val key = withContext(Dispatchers.IO) {
            try {
                cache.read(scope, envelope)
            } catch (_: GeneralSecurityException) {
                null
            } catch (_: IOException) {
                null
            }
        }
        ensureActive(session)
        return if (key == null) VaultUnlockState.NeedsRecovery else VaultUnlockState.Unlocked(key, scope.ownerId)
    }

    suspend fun startSetup(): VaultRecoverySetup {
        val session = currentSession()
        val scope = scope(session)
        val setup = withContext(Dispatchers.Default) { cipher.create(scope) }
        ensureActive(session)
        return setup
    }

    suspend fun finishSetup(setup: VaultRecoverySetup, typedCode: String): VaultUnlockState.Unlocked {
        val session = currentSession()
        val scope = scope(session)
        if (!setup.matches(typedCode)) throw RecoveryCodeRejected()
        val key = unlock(scope, setup.envelope, typedCode)
        ensureActive(session)
        val stored = api.createRecovery(session, setup.envelope)
        if (stored.encode() != setup.envelope.encode()) throw RecoveryEnvelopeChanged()
        return rememberKey(session, scope, stored, key)
    }

    suspend fun recover(code: String): VaultUnlockState.Unlocked {
        val session = currentSession()
        val scope = scope(session)
        val envelope = api.recovery(session) ?: throw RecoveryEnvelopeChanged()
        ensureActive(session)
        val key = unlock(scope, envelope, code)
        return rememberKey(session, scope, envelope, key)
    }

    private suspend fun unlock(scope: VaultAccountScope, envelope: RecoveryEnvelope, code: String): SecretKey =
        withContext(Dispatchers.Default) {
            try {
                cipher.recover(scope, envelope, code)
            } catch (_: GeneralSecurityException) {
                throw RecoveryCodeRejected()
            } catch (_: IllegalArgumentException) {
                throw RecoveryCodeRejected()
            }
        }

    private suspend fun rememberKey(
        session: BackendSession, scope: VaultAccountScope, envelope: RecoveryEnvelope, key: SecretKey,
    ): VaultUnlockState.Unlocked {
        ensureActive(session)
        withContext(Dispatchers.IO) {
            try {
                cache.save(scope, envelope, key)
            } catch (_: IOException) {
                throw VaultCacheUnavailable()
            } catch (_: GeneralSecurityException) {
                throw VaultCacheUnavailable()
            }
        }
        ensureActive(session)
        return VaultUnlockState.Unlocked(key, scope.ownerId)
    }

    private fun currentSession(): BackendSession =
        (sessionProvider() ?: throw VaultHttpException(401)).also(::ensureActive)

    private fun ensureActive(session: BackendSession) {
        if (sessionProvider() !== session || session.userId == null || !session.isActiveFor(session.origin, nowMillis())) {
            throw VaultHttpException(401)
        }
    }

    private fun scope(session: BackendSession) = VaultAccountScope(session.origin, requireNotNull(session.userId))
}
