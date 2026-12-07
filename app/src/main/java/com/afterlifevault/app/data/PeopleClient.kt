package com.afterlifevault.app.data

import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

internal enum class PersonRole(val path: String) {
    TRUSTED_CONTACT("trusted-contacts"), RECIPIENT("recipients")
}

internal class ServerPerson(val id: UUID, val name: String, val email: String, val status: String)
internal data class AssignmentItem(val id: UUID, val category: String)

internal class PeopleClient(private val api: BackendAccountClient) {
    suspend fun list(session: BackendSession, role: PersonRole): List<ServerPerson> =
        array(api.peopleRequest(session, "GET", "/api/${role.path}", setOf(200)).second, ::person)

    suspend fun invite(session: BackendSession, role: PersonRole, id: UUID) {
        api.peopleRequest(session, "POST", "/api/person-invitations/${role.path}/$id", setOf(204))
    }

    suspend fun save(session: BackendSession, role: PersonRole, id: UUID?, name: String, email: String): Boolean {
        val path = "/api/${role.path}"
        val body = JSONObject().put("name", name.trim()).put("email", email.trim())
        val (status, _) = if (id == null) api.peopleRequest(session, "POST", path, setOf(200, 201), body)
        else api.peopleRequest(session, "PUT", "$path/$id", setOf(200), body)
        return id == null && status == 200
    }

    suspend fun delete(session: BackendSession, role: PersonRole, id: UUID) {
        api.peopleRequest(session, "DELETE", "/api/${role.path}/$id", setOf(204))
    }

    suspend fun catalog(session: BackendSession): List<AssignmentItem> =
        assignments(api.peopleRequest(session, "GET", "$ASSIGNMENTS/catalog", setOf(200)).second)

    suspend fun assigned(session: BackendSession, recipientId: UUID): Set<UUID> =
        assignments(api.peopleRequest(session, "GET", "$ASSIGNMENTS/$recipientId", setOf(200)).second)
            .mapTo(mutableSetOf(), AssignmentItem::id)

    suspend fun assign(session: BackendSession, recipientId: UUID, itemId: UUID, selected: Boolean) {
        api.peopleRequest(session, if (selected) "PUT" else "DELETE", "$ASSIGNMENTS/$recipientId/$itemId", setOf(204))
    }

    private fun person(row: JSONObject) = ServerPerson(
        UUID.fromString(row.getString("id")), row.getString("name"), row.getString("email"),
        row.optString("status", "draft"),
    )

    private fun assignments(body: String) = array(body) {
        AssignmentItem(UUID.fromString(it.getString("id")), it.getString("category"))
    }

    private fun <T> array(body: String, transform: (JSONObject) -> T): List<T> {
        val rows = JSONArray(body)
        return List(rows.length()) { transform(rows.getJSONObject(it)) }
    }

    private companion object {
        const val ASSIGNMENTS = "/api/recipient-assignments"
    }
}
