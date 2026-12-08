package com.afterlifevault.app.security

import android.content.Context
import org.json.JSONArray
import java.net.URI
import java.util.Locale
import java.util.UUID

internal class LocalAssignmentStore(
    context: Context, origin: URI, ownerId: UUID, recipientId: UUID, email: String,
) {
    private val storage = LocalMediaStore(
        context, origin, ownerId, "recipient-drafts-$recipientId|${email.trim().lowercase(Locale.ROOT)}",
    )

    fun read(): Set<String> {
        val bytes = storage.readBytes() ?: return emptySet()
        return try {
            val rows = JSONArray(bytes.toString(Charsets.UTF_8))
            (0 until rows.length()).mapTo(mutableSetOf()) { rows.getString(it) }
        } finally {
            bytes.fill(0)
        }
    }

    fun save(selection: Set<String>) {
        val bytes = JSONArray(selection.toList()).toString().toByteArray(Charsets.UTF_8)
        try {
            storage.saveBytes(bytes)
        } finally {
            bytes.fill(0)
        }
    }
}
