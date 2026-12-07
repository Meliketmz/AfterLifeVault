package com.afterlifevault.app.security

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.data.normalizeBackendOrigin
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.security.KeyStore
import java.util.UUID
import javax.crypto.Cipher

@RunWith(AndroidJUnit4::class)
class BackendSessionStoreTest {
    private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val origin = normalizeBackendOrigin("https://auth.example.invalid")
    private val token = "synthetic-jwt-keystore-test"
    private val session = BackendSession(
        token, "demo@example.invalid", 901_000L, origin, name = "Test User", userId = UUID.randomUUID(),
    )

    @Test
    fun encryptsAndClearsSessionUsingRealAndroidKeystore() {
        withStore { store, name, file ->
            store.save(session)
            val bytes = file.readBytes()
            assertFalse(bytes.toString(Charsets.ISO_8859_1).contains(token))
            assertFalse(bytes.toString(Charsets.ISO_8859_1).contains(origin.toASCIIString()))
            assertFalse(bytes.toString(Charsets.ISO_8859_1).contains("Test User"))

            val equivalent = normalizeBackendOrigin("HTTPS://AUTH.EXAMPLE.INVALID:443/")
            val restored = BackendSessionStore(context, equivalent, name).read()
            assertTrue(restored?.token == token)
            assertEquals(901_000L, restored?.expiresAtMillis)
            assertEquals(origin, restored?.origin)
            assertEquals(session.name, restored?.name)
            assertEquals(session.userId, restored?.userId)

            store.clear()
            assertNull(store.read())
        }
    }

    @Test
    fun rejectsAndClearsSessionFromDifferentOrigin() {
        withStore { store, name, file ->
            store.save(session)
            val otherOrigin = normalizeBackendOrigin("https://auth.example.invalid:8443")
            assertNull(BackendSessionStore(context, otherOrigin, name).read())
            assertFalse(file.exists())
            assertNull(store.read())
        }
    }

    @Test
    fun rejectsAndClearsEncryptedSessionWithoutOrigin() {
        withStore { store, name, file ->
            store.save(session)
            // Önceki sürümün şifreli kayıt biçimini yalnızca sentetik test verisiyle üret.
            val key = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
                .getKey("afterlife_$name", null)
            val legacy = JSONObject()
                .put("token", token)
                .put("email", session.email)
                .put("expiresAt", session.expiresAtMillis)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, key)
            file.writeBytes(cipher.iv + cipher.doFinal(legacy.toString().toByteArray(Charsets.UTF_8)))

            assertNull(store.read())
            assertFalse(file.exists())
        }
    }

    private fun withStore(block: (BackendSessionStore, String, File) -> Unit) {
        val name = "backend-session-test-${UUID.randomUUID()}"
        val store = BackendSessionStore(context, origin, name)
        try {
            block(store, name, File(context.noBackupFilesDir, "$name.bin"))
        } finally {
            store.clear()
        }
    }
}
