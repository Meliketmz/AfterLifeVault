package com.afterlifevault.app.security

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.afterlifevault.app.ui.state.AppState
import com.afterlifevault.app.ui.vault.VaultItemUiModel
import com.afterlifevault.app.ui.documents.DocumentItem
import com.afterlifevault.app.ui.financial.FinancialItem
import com.afterlifevault.app.ui.digitalaccounts.DigitalAccountItem
import com.afterlifevault.app.ui.subscriptions.SubscriptionItem
import com.afterlifevault.app.ui.insurance.InsuranceItem
import com.afterlifevault.app.ui.lastwishes.LastWishItem
import com.afterlifevault.app.ui.other.OtherItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.net.URI
import java.util.UUID

@RunWith(AndroidJUnit4::class)
class LocalDraftStoreDeviceTest {
    @Test
    fun recipientDraftSurvivesReopeningAndIsBoundToOwnerOriginAndRecipient() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val origin = URI("https://draft.example.invalid")
        val owner = UUID.randomUUID()
        val recipient = UUID.randomUUID()
        val email = "recipient@example.invalid"
        fun store(
            ownerId: UUID = owner, api: URI = origin, recipientId: UUID = recipient,
            address: String = email,
        ) = LocalAssignmentStore(context, api, ownerId, recipientId, address)

        val item = "messages:${UUID.randomUUID()}"
        assertTrue(store().read().isEmpty())
        store().save(setOf(item))
        assertEquals(setOf(item), store(address = " RECIPIENT@example.invalid ").read())
        assertTrue(store(ownerId = UUID.randomUUID()).read().isEmpty())
        assertTrue(store(api = URI("https://other.example.invalid")).read().isEmpty())
        assertTrue(store(recipientId = UUID.randomUUID()).read().isEmpty())
        assertTrue(store(address = "changed@example.invalid").read().isEmpty())
        assertEquals(setOf(item), store().read())
        store().save(emptySet())
        assertTrue(store().read().isEmpty())
    }

    @Test
    fun allDraftCategoriesSurviveNewStateAndKeepAccountsSeparate() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val origin = URI("https://draft.example.invalid")
        val owner = UUID.randomUUID()
        fun load(id: UUID): AppState {
            val store = LocalDraftStore(context, origin, id)
            return AppState(false, drafts = store.read(), saveDrafts = { section, rows ->
                store.save(section, rows)
                true
            })
        }
        val first = load(owner)
        val messages = VaultItemUiModel("messages", "Synthetic title", "Özel Mesaj", "Synthetic date", "Synthetic shortLabel", "Synthetic description", "Synthetic content", "Synthetic recipient", "Synthetic fileName", "Synthetic status")
        assertTrue(first.upsertVaultItem(messages))
        val documents = DocumentItem("documents", "Synthetic title", "Synthetic recipient", "Synthetic description", "Synthetic date", emptyList())
        assertTrue(first.upsertDocument(documents))
        val financial = FinancialItem("financial", "Synthetic title", "Synthetic financialType", "Synthetic institution", "Synthetic accountInfo", "Synthetic recipient", "Synthetic instructions", "Synthetic date")
        assertTrue(first.upsertFinancialItem(financial))
        val accounts = DigitalAccountItem("accounts", "Synthetic title", "Synthetic platform", "Synthetic accountIdentifier", "Synthetic recipient", "Synthetic instructions", "Synthetic date")
        assertTrue(first.upsertDigitalAccount(accounts))
        val subscriptions = SubscriptionItem("subscriptions", "Synthetic title", "Synthetic service", "Synthetic subscriptionType", "Synthetic accountIdentifier", "Synthetic recipient", "Synthetic billingInfo", "Synthetic instructions", "Synthetic date")
        assertTrue(first.upsertSubscription(subscriptions))
        val insurance = InsuranceItem("insurance", "Synthetic title", "Synthetic company", "Synthetic insuranceType", "Synthetic policyNumber", "Synthetic insuredPerson", "Synthetic recipient", "Synthetic validityInfo", "Synthetic instructions", "Synthetic date")
        assertTrue(first.upsertInsurance(insurance))
        val wishes = LastWishItem("wishes", "Synthetic title", "Synthetic recipient", "Synthetic date", "Synthetic category", "Synthetic content")
        assertTrue(first.upsertLastWish(wishes))
        val other = OtherItem("other", "Synthetic title", "Synthetic itemType", "Synthetic recipient", "Synthetic instructions", "Synthetic additionalNote", "Synthetic date")
        assertTrue(first.upsertOtherItem(other))
        assertTrue(load(UUID.randomUUID()).vaultItems.isEmpty())
        val reopened = load(owner)
        assertEquals(8, reopened.vaultItems.size)
        assertEquals(messages, reopened.vaultItems.first { it.id == "messages" })
        assertTrue(reopened.upsertVaultItem(messages.copy(title = "Edited")))
        assertEquals("Edited", load(owner).vaultItems.first { it.id == "messages" }.title)
        assertTrue(reopened.removeVaultItem("messages"))
        assertEquals(documents, reopened.documents.first { it.id == "documents" })
        assertTrue(reopened.upsertDocument(documents.copy(title = "Edited")))
        assertEquals("Edited", load(owner).documents.first { it.id == "documents" }.title)
        assertTrue(reopened.removeDocument("documents"))
        assertEquals(financial, reopened.financialItems.first { it.id == "financial" })
        assertTrue(reopened.upsertFinancialItem(financial.copy(title = "Edited")))
        assertEquals("Edited", load(owner).financialItems.first { it.id == "financial" }.title)
        assertTrue(reopened.removeFinancialItem("financial"))
        assertEquals(accounts, reopened.digitalAccounts.first { it.id == "accounts" })
        assertTrue(reopened.upsertDigitalAccount(accounts.copy(title = "Edited")))
        assertEquals("Edited", load(owner).digitalAccounts.first { it.id == "accounts" }.title)
        assertTrue(reopened.removeDigitalAccount("accounts"))
        assertEquals(subscriptions, reopened.subscriptions.first { it.id == "subscriptions" })
        assertTrue(reopened.upsertSubscription(subscriptions.copy(title = "Edited")))
        assertEquals("Edited", load(owner).subscriptions.first { it.id == "subscriptions" }.title)
        assertTrue(reopened.removeSubscription("subscriptions"))
        assertEquals(insurance, reopened.insuranceItems.first { it.id == "insurance" })
        assertTrue(reopened.upsertInsurance(insurance.copy(title = "Edited")))
        assertEquals("Edited", load(owner).insuranceItems.first { it.id == "insurance" }.title)
        assertTrue(reopened.removeInsurance("insurance"))
        assertEquals(wishes, reopened.lastWishes.first { it.id == "wishes" })
        assertTrue(reopened.upsertLastWish(wishes.copy(title = "Edited")))
        assertEquals("Edited", load(owner).lastWishes.first { it.id == "wishes" }.title)
        assertTrue(reopened.removeLastWish("wishes"))
        assertEquals(other, reopened.otherItems.first { it.id == "other" })
        assertTrue(reopened.upsertOtherItem(other.copy(title = "Edited")))
        assertEquals("Edited", load(owner).otherItems.first { it.id == "other" }.title)
        assertTrue(reopened.removeOtherItem("other"))
        assertTrue(load(owner).vaultItems.isEmpty())
    }
}
