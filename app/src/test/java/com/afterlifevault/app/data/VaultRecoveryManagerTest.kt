package com.afterlifevault.app.data

import com.afterlifevault.app.security.RecoveryEnvelope
import com.afterlifevault.app.security.VaultAccountScope
import com.afterlifevault.app.security.VaultKeyCache
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.UUID
import javax.crypto.SecretKey

class VaultRecoveryManagerTest {
    private val origin = normalizeBackendOrigin("https://vault.example.invalid")
    private val owner = UUID.randomUUID()
    private val server = MemoryRecoveryApi()
    private var session: BackendSession? = testSession(owner)

    @Test
    fun confirmationEnablesReopeningAndRecoveryOnAnEmptyDevice() = runBlocking {
        val original = manager(MemoryVaultKeyCache())
        assertEquals(VaultUnlockState.NotConfigured, original.inspect())
        val setup = original.startSetup()
        assertEquals(0, server.writes)
        assertTrue(runCatching { original.finishSetup(setup, "incorrect") }.exceptionOrNull() is RecoveryCodeRejected)
        assertEquals(0, server.writes)
        val unlocked = original.finishSetup(setup, setup.code)
        assertEquals(1, server.writes)
        assertFalse(server.envelopes.getValue(owner).encode().contains(setup.code))
        assertArrayEquals(unlocked.key.encoded, (original.inspect() as VaultUnlockState.Unlocked).key.encoded)
        val fresh = manager(MemoryVaultKeyCache())
        assertEquals(VaultUnlockState.NeedsRecovery, fresh.inspect())
        assertTrue(runCatching { fresh.recover(original.startSetup().code) }.exceptionOrNull() is RecoveryCodeRejected)
        assertArrayEquals(unlocked.key.encoded, fresh.recover(setup.code).key.encoded)
        assertEquals(1, server.writes)
    }

    @Test
    fun refusesReplayedOrReplacedEnvelopeAndPreviousAccountsSetup() = runBlocking {
        val vault = manager(MemoryVaultKeyCache())
        val setup = vault.startSetup()
        val other = testSession(UUID.randomUUID())
        session = other
        assertTrue(runCatching { vault.finishSetup(setup, setup.code) }.exceptionOrNull() is RecoveryCodeRejected)
        assertEquals(0, server.writes)
        session = testSession(owner)
        server.alterResponse = vault.startSetup().envelope
        assertTrue(runCatching { vault.finishSetup(setup, setup.code) }.exceptionOrNull() is RecoveryEnvelopeChanged)
        assertEquals(VaultUnlockState.NeedsRecovery, vault.inspect())
        val failure = runCatching {
            val conflicting = vault.startSetup()
            vault.finishSetup(conflicting, conflicting.code)
        }.exceptionOrNull() as VaultHttpException
        assertEquals(409, failure.status)
    }

    @Test
    fun neverUsesCacheForExpiredOrReplacedSession() = runBlocking {
        val cache = MemoryVaultKeyCache()
        val vault = manager(cache)
        val draft = vault.startSetup()
        vault.finishSetup(draft, draft.code)
        server.onRead = { session = null }
        val expired = runCatching { vault.inspect() }.exceptionOrNull() as VaultHttpException
        assertEquals(401, expired.status)
        assertEquals(0, cache.reads)
        session = testSession(owner, 100)
        val local = runCatching { vault.inspect() }.exceptionOrNull() as VaultHttpException
        assertEquals(401, local.status)
    }

    private fun manager(cache: VaultKeyCache) =
        VaultRecoveryManager(server, cache, { session }, nowMillis = { 100L })

    private fun testSession(id: UUID, expires: Long = 10_000L) =
        BackendSession(UUID.randomUUID().toString(), "vault@example.invalid", expires, origin, userId = id)

    private class MemoryRecoveryApi : VaultRecoveryApi {
        val envelopes = mutableMapOf<UUID, RecoveryEnvelope>()
        var writes = 0
        var alterResponse: RecoveryEnvelope? = null
        var onRead: () -> Unit = {}

        override suspend fun recovery(session: BackendSession): RecoveryEnvelope? =
            envelopes[session.userId].also { onRead() }

        override suspend fun createRecovery(session: BackendSession, envelope: RecoveryEnvelope): RecoveryEnvelope {
            val stored = envelopes.getOrPut(requireNotNull(session.userId)) { envelope }
            if (stored.encode() != envelope.encode()) throw VaultHttpException(409)
            writes++
            return alterResponse ?: stored
        }
    }
}

internal class MemoryVaultKeyCache : VaultKeyCache {
    private val keys = mutableMapOf<Pair<String, String>, SecretKey>()
    var reads = 0

    override fun read(scope: VaultAccountScope, envelope: RecoveryEnvelope): SecretKey? {
        reads++
        return keys[scope.context to envelope.encode()]
    }

    override fun save(scope: VaultAccountScope, envelope: RecoveryEnvelope, accountKey: SecretKey) {
        keys[scope.context to envelope.encode()] = accountKey
    }
}
