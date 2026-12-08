package com.afterlifevault.app.security

import android.content.Context
import com.afterlifevault.app.ui.vault.VaultItemUiModel
import com.afterlifevault.app.ui.documents.DocumentItem
import com.afterlifevault.app.ui.financial.FinancialItem
import com.afterlifevault.app.ui.digitalaccounts.DigitalAccountItem
import com.afterlifevault.app.ui.subscriptions.SubscriptionItem
import com.afterlifevault.app.ui.insurance.InsuranceItem
import com.afterlifevault.app.ui.lastwishes.LastWishItem
import com.afterlifevault.app.ui.other.OtherItem
import com.afterlifevault.app.ui.documents.DocumentAttachment
import org.json.JSONArray
import org.json.JSONObject
import java.net.URI
import java.util.UUID

class LocalDraftSnapshot(
    val messages: List<VaultItemUiModel> = emptyList(),
    val documents: List<DocumentItem> = emptyList(),
    val financial: List<FinancialItem> = emptyList(),
    val accounts: List<DigitalAccountItem> = emptyList(),
    val subscriptions: List<SubscriptionItem> = emptyList(),
    val insurance: List<InsuranceItem> = emptyList(),
    val wishes: List<LastWishItem> = emptyList(),
    val other: List<OtherItem> = emptyList(),
)

internal class LocalDraftStore(private val context: Context, private val origin: URI, private val owner: UUID) {
    fun read() = LocalDraftSnapshot(
        messages = readRows("messages", ::decode_messages),
        documents = readRows("documents", ::decode_documents),
        financial = readRows("financial", ::decode_financial),
        accounts = readRows("accounts", ::decode_accounts),
        subscriptions = readRows("subscriptions", ::decode_subscriptions),
        insurance = readRows("insurance", ::decode_insurance),
        wishes = readRows("wishes", ::decode_wishes),
        other = readRows("other", ::decode_other),
    )

    fun save(section: String, items: List<Any>) {
        val rows = JSONArray()
        items.forEach {
            rows.put(when (section) {
                "messages" -> encode_messages(it as VaultItemUiModel)
                "documents" -> encode_documents(it as DocumentItem)
                "financial" -> encode_financial(it as FinancialItem)
                "accounts" -> encode_accounts(it as DigitalAccountItem)
                "subscriptions" -> encode_subscriptions(it as SubscriptionItem)
                "insurance" -> encode_insurance(it as InsuranceItem)
                "wishes" -> encode_wishes(it as LastWishItem)
                "other" -> encode_other(it as OtherItem)
                else -> error("Bilinmeyen emanet kategorisi")
            })
        }
        val bytes = rows.toString().toByteArray(Charsets.UTF_8)
        try { storage(section).saveBytes(bytes) } finally { bytes.fill(0) }
    }

    private fun storage(section: String) = LocalMediaStore(context, origin, owner, "draft-$section")

    private fun <T> readRows(section: String, decode: (JSONObject) -> T): List<T> {
        val bytes = storage(section).readBytes() ?: return emptyList()
        return try {
            val rows = JSONArray(bytes.toString(Charsets.UTF_8))
            List(rows.length()) { decode(rows.getJSONObject(it)) }
        } finally { bytes.fill(0) }
    }

    private fun encode_messages(item: VaultItemUiModel) = JSONObject()
        .put("id", item.id)
        .put("title", item.title)
        .put("type", item.type)
        .put("date", item.date)
        .put("shortLabel", item.shortLabel)
        .put("description", item.description)
        .put("content", item.content)
        .put("recipient", item.recipient ?: JSONObject.NULL)
        .put("fileName", item.fileName ?: JSONObject.NULL)
        .put("status", item.status)

    private fun decode_messages(row: JSONObject) = VaultItemUiModel(
        id = row.getString("id"),
        title = row.getString("title"),
        type = row.getString("type"),
        date = row.getString("date"),
        shortLabel = row.getString("shortLabel"),
        description = row.getString("description"),
        content = row.getString("content"),
        recipient = row.optString("recipient").takeUnless { row.isNull("recipient") },
        fileName = row.optString("fileName").takeUnless { row.isNull("fileName") },
        status = row.getString("status"),
    )

    private fun encode_documents(item: DocumentItem) = JSONObject()
        .put("id", item.id)
        .put("title", item.title)
        .put("recipient", item.recipient)
        .put("description", item.description)
        .put("date", item.date)
        .put("attachments", JSONArray().apply {
            item.attachments.forEach { a -> put(JSONObject().put("name", a.fileName).put("mime", a.mimeType)
                .put("size", a.sizeBytes).put("uri", a.uriString ?: JSONObject.NULL)) }
        })

    private fun decode_documents(row: JSONObject) = DocumentItem(
        id = row.getString("id"),
        title = row.getString("title"),
        recipient = row.getString("recipient"),
        description = row.getString("description"),
        date = row.getString("date"),
        attachments = row.getJSONArray("attachments").let { rows ->
            List(rows.length()) { i ->
                val a = rows.getJSONObject(i)
                DocumentAttachment(a.getString("name"), a.getString("mime"), a.getLong("size"),
                    a.optString("uri").takeUnless { a.isNull("uri") })
            }
        },
    )

    private fun encode_financial(item: FinancialItem) = JSONObject()
        .put("id", item.id)
        .put("title", item.title)
        .put("financialType", item.financialType)
        .put("institution", item.institution)
        .put("accountInfo", item.accountInfo)
        .put("recipient", item.recipient)
        .put("instructions", item.instructions)
        .put("date", item.date)

    private fun decode_financial(row: JSONObject) = FinancialItem(
        id = row.getString("id"),
        title = row.getString("title"),
        financialType = row.getString("financialType"),
        institution = row.getString("institution"),
        accountInfo = row.getString("accountInfo"),
        recipient = row.getString("recipient"),
        instructions = row.getString("instructions"),
        date = row.getString("date"),
    )

    private fun encode_accounts(item: DigitalAccountItem) = JSONObject()
        .put("id", item.id)
        .put("title", item.title)
        .put("platform", item.platform)
        .put("accountIdentifier", item.accountIdentifier)
        .put("recipient", item.recipient)
        .put("instructions", item.instructions)
        .put("date", item.date)

    private fun decode_accounts(row: JSONObject) = DigitalAccountItem(
        id = row.getString("id"),
        title = row.getString("title"),
        platform = row.getString("platform"),
        accountIdentifier = row.getString("accountIdentifier"),
        recipient = row.getString("recipient"),
        instructions = row.getString("instructions"),
        date = row.getString("date"),
    )

    private fun encode_subscriptions(item: SubscriptionItem) = JSONObject()
        .put("id", item.id)
        .put("title", item.title)
        .put("service", item.service)
        .put("subscriptionType", item.subscriptionType)
        .put("accountIdentifier", item.accountIdentifier)
        .put("recipient", item.recipient)
        .put("billingInfo", item.billingInfo)
        .put("instructions", item.instructions)
        .put("date", item.date)

    private fun decode_subscriptions(row: JSONObject) = SubscriptionItem(
        id = row.getString("id"),
        title = row.getString("title"),
        service = row.getString("service"),
        subscriptionType = row.getString("subscriptionType"),
        accountIdentifier = row.getString("accountIdentifier"),
        recipient = row.getString("recipient"),
        billingInfo = row.getString("billingInfo"),
        instructions = row.getString("instructions"),
        date = row.getString("date"),
    )

    private fun encode_insurance(item: InsuranceItem) = JSONObject()
        .put("id", item.id)
        .put("title", item.title)
        .put("company", item.company)
        .put("insuranceType", item.insuranceType)
        .put("policyNumber", item.policyNumber)
        .put("insuredPerson", item.insuredPerson)
        .put("recipient", item.recipient)
        .put("validityInfo", item.validityInfo)
        .put("instructions", item.instructions)
        .put("date", item.date)

    private fun decode_insurance(row: JSONObject) = InsuranceItem(
        id = row.getString("id"),
        title = row.getString("title"),
        company = row.getString("company"),
        insuranceType = row.getString("insuranceType"),
        policyNumber = row.getString("policyNumber"),
        insuredPerson = row.getString("insuredPerson"),
        recipient = row.getString("recipient"),
        validityInfo = row.getString("validityInfo"),
        instructions = row.getString("instructions"),
        date = row.getString("date"),
    )

    private fun encode_wishes(item: LastWishItem) = JSONObject()
        .put("id", item.id)
        .put("title", item.title)
        .put("recipient", item.recipient)
        .put("date", item.date)
        .put("category", item.category)
        .put("content", item.content)

    private fun decode_wishes(row: JSONObject) = LastWishItem(
        id = row.getString("id"),
        title = row.getString("title"),
        recipient = row.getString("recipient"),
        date = row.getString("date"),
        category = row.getString("category"),
        content = row.getString("content"),
    )

    private fun encode_other(item: OtherItem) = JSONObject()
        .put("id", item.id)
        .put("title", item.title)
        .put("itemType", item.itemType)
        .put("recipient", item.recipient)
        .put("instructions", item.instructions)
        .put("additionalNote", item.additionalNote)
        .put("date", item.date)

    private fun decode_other(row: JSONObject) = OtherItem(
        id = row.getString("id"),
        title = row.getString("title"),
        itemType = row.getString("itemType"),
        recipient = row.getString("recipient"),
        instructions = row.getString("instructions"),
        additionalNote = row.getString("additionalNote"),
        date = row.getString("date"),
    )
}
