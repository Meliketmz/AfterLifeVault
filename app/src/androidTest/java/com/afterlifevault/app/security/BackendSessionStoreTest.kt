package com.afterlifevault.app.security

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.afterlifevault.app.data.BackendSession
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class BackendSessionStoreTest {
    @Test
    fun encryptsAndClearsSessionUsingRealAndroidKeystore() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "backend-session-test-${UUID.randomUUID()}"
        val store = BackendSessionStore(context, name)
        val token = "synthetic-jwt-keystore-test"
        try {
            store.save(BackendSession(token, "demo@example.invalid", 901_000L))
            val bytes = File(context.noBackupFilesDir, "$name.bin").readBytes()
            assertFalse(bytes.toString(Charsets.ISO_8859_1).contains(token))

            val restored = BackendSessionStore(context, name).read()
            assertEquals(token, restored?.token)
            assertEquals(901_000L, restored?.expiresAtMillis)

            store.clear()
            assertNull(store.read())
        } finally {
            store.clear()
        }
    }
}
