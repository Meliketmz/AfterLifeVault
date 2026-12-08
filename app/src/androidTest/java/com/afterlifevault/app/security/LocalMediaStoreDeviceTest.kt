package com.afterlifevault.app.security

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.afterlifevault.app.data.BackendSession
import com.afterlifevault.app.ui.media.MediaAttachment
import com.afterlifevault.app.ui.media.MediaItem
import com.afterlifevault.app.ui.state.AppState
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import java.net.URI
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LocalMediaStoreDeviceTest {
    @Test
    fun mediaSurvivesSessionClearAndIsIsolatedByAccountAndOrigin() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val origin = URI("https://media.example.invalid")
        val id = UUID.randomUUID()
        val sessionStore = BackendSessionStore(context, origin, "test-session-$id")
        val session = BackendSession("synthetic", "test@example.invalid", Long.MAX_VALUE, origin, userId = id)
        val item = MediaItem("test-$id", "Synthetic media", "", "", "01.01.2030",
            listOf(MediaAttachment("sample.png", "image/png", 100, "content://synthetic/test")))
        val store = LocalMediaStore(context, origin, id)
        sessionStore.save(session)
        val before = AppState(false, store.read()) { store.save(it); true }
        assertTrue(before.upsertMediaItem(item))
        sessionStore.clear()
        assertNull(sessionStore.read())
        sessionStore.save(session)
        try {
            val reopened = LocalMediaStore(context, origin, requireNotNull(sessionStore.read()?.userId))
            val after = AppState(false, reopened.read()) { reopened.save(it); true }
            assertEquals(item, after.mediaItems.single())
            assertEquals(item.id, after.vaultItems.single().id)
            assertTrue(LocalMediaStore(context, origin, UUID.randomUUID()).read().isEmpty())
            assertTrue(LocalMediaStore(context, URI("https://other.example.invalid"), id).read().isEmpty())
            assertTrue(after.removeMediaItem(item.id))
            assertTrue(reopened.read().isEmpty())
        } finally {
            sessionStore.clear()
        }
    }
}
