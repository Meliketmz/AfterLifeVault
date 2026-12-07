package com.afterlifevault.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test
import java.io.File
import java.net.URI
import java.net.URL
import java.security.KeyStore
import java.security.cert.CertificateFactory
import java.util.UUID
import javax.net.ssl.HttpsURLConnection
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManagerFactory

class EncryptedVaultHttpsTest {
    @Test
    fun syntheticSetupReopenDeviceRecoveryCrudAndOwnerIsolationOverTls() = runBlocking {
        val fixturePath = System.getenv("AFTERLIFE_VAULT_HTTPS_FIXTURE")
        assumeTrue(!fixturePath.isNullOrBlank())
        val fixture = JSONObject(File(requireNotNull(fixturePath)).readText())
        val origin = fixture.getString("origin")
        assertEquals("127.0.0.1", URI(origin).host)
        assertEquals("https", URI(origin).scheme)
        val connection = tlsConnection(File(fixture.getString("certificate")))
        val accounts = fixture.getJSONArray("accounts")
        val auth = BackendAccountClient(origin, openConnection = connection)
        suspend fun login(index: Int): BackendSession {
            val account = accounts.getJSONObject(index)
            return auth.login(account.getString("email"), account.getString("password"))
        }
        val user = login(0)
        val other = login(1)
        val client = EncryptedVaultClient(origin, openConnection = connection)
        val originalDevice = MemoryVaultKeyCache()
        fun manager(cache: MemoryVaultKeyCache, session: BackendSession = user) =
            VaultRecoveryManager(client, cache, { session })
        fun repo(session: BackendSession, state: VaultUnlockState.Unlocked) =
            EncryptedVaultRepository(client, state.ownerId, { session }, state.key)

        val first = manager(originalDevice)
        assertEquals(VaultUnlockState.NotConfigured, first.inspect())
        val setup = first.startSetup()
        assertTrue(runCatching { first.finishSetup(setup, "incorrect") }.exceptionOrNull() is RecoveryCodeRejected)
        val originalRepo = repo(user, first.finishSetup(setup, setup.code))
        assertEquals(VaultResult.Empty, originalRepo.list().last())
        val id = UUID.randomUUID()
        val title = "Sentetik başlık"
        val text = "Sentetik metin"
        assertEquals(id, value(originalRepo.create(id, title, text)).id)
        assertEquals(VaultFailure.CONFLICT, (originalRepo.create(id, title, text).last() as VaultResult.Failure).reason)
        assertEquals(id, value(originalRepo.list()).single().id)

        val reopened = manager(originalDevice).inspect() as VaultUnlockState.Unlocked
        assertEquals(text, value(repo(user, reopened).detail(id)).text)
        val fresh = manager(MemoryVaultKeyCache())
        assertEquals(VaultUnlockState.NeedsRecovery, fresh.inspect())
        assertTrue(runCatching { fresh.recover(fresh.startSetup().code) }.exceptionOrNull() is RecoveryCodeRejected)
        val recoveredRepo = repo(user, fresh.recover(setup.code))
        val original = value(recoveredRepo.detail(id))
        assertEquals(text, original.text)
        val updated = value(recoveredRepo.update(id, title, "Sentetik güncelleme", original.revision))
        assertEquals("Sentetik güncelleme", updated.text)
        assertEquals(VaultFailure.CONFLICT, (originalRepo.update(id, title, text, original.revision).last() as VaultResult.Failure).reason)
        assertEquals(VaultFailure.CONFLICT, (originalRepo.delete(id, original.revision).last() as VaultResult.Failure).reason)

        val second = manager(MemoryVaultKeyCache(), other)
        assertEquals(VaultUnlockState.NotConfigured, second.inspect())
        val otherSetup = second.startSetup()
        val otherRepo = repo(other, second.finishSetup(otherSetup, otherSetup.code))
        assertEquals(VaultResult.Empty, otherRepo.list().last())
        assertEquals(VaultFailure.NOT_FOUND, (otherRepo.detail(id).last() as VaultResult.Failure).reason)
        assertTrue(runCatching { second.recover(setup.code) }.exceptionOrNull() is RecoveryCodeRejected)

        value(recoveredRepo.delete(id, updated.revision))
        assertEquals(VaultResult.Empty, recoveredRepo.list().last())
        assertEquals(VaultFailure.NOT_FOUND, (originalRepo.detail(id).last() as VaultResult.Failure).reason)
    }

    private suspend fun <T> value(result: Flow<VaultResult<T>>): T =
        (result.last() as VaultResult.Success<T>).value

    private fun tlsConnection(certFile: File): (URL) -> HttpsURLConnection {
        val certificate = certFile.inputStream().use { CertificateFactory.getInstance("X.509").generateCertificate(it) }
        val anchors = KeyStore.getInstance(KeyStore.getDefaultType()).apply {
            load(null)
            setCertificateEntry("isolated-vault-test", certificate)
        }
        val trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm()).apply { init(anchors) }
        val tls = SSLContext.getInstance("TLS").apply { init(null, trust.trustManagers, null) }
        return { url ->
            (url.openConnection() as HttpsURLConnection).apply { sslSocketFactory = tls.socketFactory }
        }
    }
}
