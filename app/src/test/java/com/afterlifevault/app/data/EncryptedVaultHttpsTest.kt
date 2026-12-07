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

    @Test
    fun peopleRolesAndAssignmentsUseOwnerScopedHttps() = runBlocking {
        val fixturePath = System.getenv("AFTERLIFE_VAULT_HTTPS_FIXTURE")
        assumeTrue(!fixturePath.isNullOrBlank())
        val fixture = JSONObject(File(requireNotNull(fixturePath)).readText())
        val origin = fixture.getString("origin")
        assertEquals("127.0.0.1", URI(origin).host)
        assertEquals("https", URI(origin).scheme)
        val connection = tlsConnection(File(fixture.getString("certificate")))
        val auth = BackendAccountClient(origin, openConnection = connection)
        val accounts = fixture.getJSONArray("accounts")
        val ownerFixture = accounts.getJSONObject(2)
        val otherFixture = accounts.getJSONObject(3)
        val owner = auth.login(ownerFixture.getString("email"), ownerFixture.getString("password"))
        val other = auth.login(otherFixture.getString("email"), otherFixture.getString("password"))
        val people = PeopleClient(auth)
        val contactRole = PersonRole.TRUSTED_CONTACT
        val recipientRole = PersonRole.RECIPIENT
        val email = "person-${UUID.randomUUID()}@example.invalid"
        assertEquals(false, people.save(owner, contactRole, null, "Sentetik kişi", email))
        assertEquals(true, people.save(owner, contactRole, null, "Sentetik kişi", email))
        assertEquals(false, people.save(owner, recipientRole, null, "Sentetik kişi", email))
        val contact = people.list(owner, contactRole).single()
        val recipient = people.list(owner, recipientRole).single()
        assertEquals("draft", contact.status)
        assertTrue(contact.id != recipient.id)
        assertEquals(emptyList<ServerPerson>(), people.list(other, recipientRole))
        assertEquals(false, people.save(owner, contactRole, contact.id, "Güncel vekil", email))
        assertEquals(false, people.save(owner, recipientRole, recipient.id, "Güncel alıcı", email))
        assertEquals("Güncel vekil", people.list(owner, contactRole).single().name)
        assertEquals("Güncel alıcı", people.list(owner, recipientRole).single().name)

        val vault = EncryptedVaultClient(origin, openConnection = connection)
        val recovery = VaultRecoveryManager(vault, MemoryVaultKeyCache(), { owner })
        val setup = recovery.startSetup()
        val unlocked = recovery.finishSetup(setup, setup.code)
        val repo = EncryptedVaultRepository(vault, unlocked.ownerId, { owner }, unlocked.key)
        val item = value(repo.create(UUID.randomUUID(), "Sentetik başlık", "Sentetik içerik"))
        assertEquals(listOf(AssignmentItem(item.id, "messages")), people.catalog(owner))
        assertEquals(emptyList<AssignmentItem>(), people.catalog(other))
        val wrongRole = runCatching { people.assign(owner, contact.id, item.id, true) }.exceptionOrNull() as AccountHttpException
        assertEquals(404, wrongRole.statusCode)
        val crossAccount = runCatching { people.assign(other, recipient.id, item.id, true) }.exceptionOrNull() as AccountHttpException
        assertEquals(404, crossAccount.statusCode)
        people.assign(owner, recipient.id, item.id, true)
        people.assign(owner, recipient.id, item.id, true)
        assertEquals(setOf(item.id), people.assigned(owner, recipient.id))
        people.assign(owner, recipient.id, item.id, false)
        assertEquals(emptySet<UUID>(), people.assigned(owner, recipient.id))
        people.delete(owner, recipientRole, recipient.id)
        people.delete(owner, contactRole, contact.id)
        assertTrue(people.list(owner, recipientRole).isEmpty())
        assertTrue(people.list(owner, contactRole).isEmpty())
    }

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
