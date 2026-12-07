package com.afterlifevault.app.security

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.afterlifevault.app.data.normalizeBackendOrigin
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.security.KeyStore
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class AndroidVaultRecoveryDeviceTest {
    @Test
    fun recoversAfterReopenAndInASeparateEmptyKeystoreNamespace() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefix = "vault-recovery-device-test-${UUID.randomUUID()}"
        val owner = UUID.randomUUID()
        val scope = VaultAccountScope(normalizeBackendOrigin("https://vault.example.invalid"), owner)
        val recovery = VaultRecoveryCipher()
        val setup = recovery.create(scope)
        val key = recovery.recover(scope, setup.envelope, setup.code)
        val first = AndroidVaultKeyCache(context, "$prefix-first")
        val fresh = AndroidVaultKeyCache(context, "$prefix-fresh")
        try {
            first.save(scope, setup.envelope, key)
            val reopened = AndroidVaultKeyCache(context, "$prefix-first")
            assertArrayEquals(key.encoded, reopened.read(scope, setup.envelope)?.encoded)
            val stored = context.noBackupFilesDir.listFiles().orEmpty().single { it.name.startsWith("$prefix-first-") }
            assertFalse(stored.readBytes().toList().windowed(32).any { it == key.encoded.toList() })
            assertNull(reopened.read(VaultAccountScope(scope.origin, UUID.randomUUID()), setup.envelope))
            assertNull(reopened.read(scope, recovery.create(scope).envelope))
            assertNull(fresh.read(scope, setup.envelope))

            val recovered = recovery.recover(scope, RecoveryEnvelope.decode(setup.envelope.encode()), setup.code)
            fresh.save(scope, setup.envelope, recovered)
            val original = VaultTextCipher().encrypt(owner, UUID.randomUUID(), "Sentetik".toByteArray(), key)
            val cached = checkNotNull(fresh.read(scope, setup.envelope))
            assertArrayEquals("Sentetik".toByteArray(), VaultTextCipher().decrypt(owner, original, cached))
        } finally {
            val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            store.aliases().toList().filter { it.startsWith("$prefix-") }.forEach(store::deleteEntry)
            context.noBackupFilesDir.listFiles().orEmpty().filter { it.name.startsWith("$prefix-") }.forEach { it.delete() }
        }
    }
}
