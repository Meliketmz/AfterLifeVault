package com.afterlifevault.app.ui.trustedcontacts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.vault.VaultItemDetailScreen
import com.afterlifevault.app.ui.vault.demoVaultItems
import com.afterlifevault.app.ui.vault.findDemoVaultItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


// =============================================================
// VEKİLLER MODÜLÜ EKRANLARI
// =============================================================

private enum class TrustedContactsDestination {

    LIST,

    DETAIL,

    FORM,

    VAULT_ITEM_DETAIL
}


// =============================================================
// VEKİLLER COORDINATOR
// =============================================================

@Composable
fun TrustedContactsCoordinator(
    onHomeClick: () -> Unit = {},
    onVaultClick: () -> Unit = {},
    onAddVaultItemClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    var currentDestination by remember {
        mutableStateOf(
            TrustedContactsDestination.LIST
        )
    }


    // =========================================================
    // SEÇİLEN VEKİL
    // =========================================================

    var selectedContact by remember {
        mutableStateOf<TrustedContactItem?>(
            null
        )
    }


    // =========================================================
    // SEÇİLEN EMANET ID'Sİ
    //
    // Vekil detayından bir emanete tıklandığında
    // başlığı değil benzersiz ID'si tutulur.
    // =========================================================

    var selectedVaultItemId by remember {
        mutableStateOf<String?>(
            null
        )
    }


    var isEditing by remember {
        mutableStateOf(false)
    }


    // =========================================================
    // FRONTEND DEMO VEKİLLERİ
    // =========================================================

    val trustedContacts = remember {

        mutableStateListOf(

            TrustedContactItem(
                id = "trusted_contact_1",
                fullName = "Elif Temiz",
                email = "elif@example.com",
                relationship = "Aile",
                note =
                    "Acil durum sürecinde iletişime geçilecek birincil vekil.",
                verificationStatus =
                    TrustedContactVerification.VERIFIED,
                date = "05.11.2026",

                assignedVaultItemIds =
                    listOf(
                        "vault_1",
                        "vault_2"
                    )
            ),

            TrustedContactItem(
                id = "trusted_contact_2",
                fullName = "Resul Yılmaz",
                email = "resul@example.com",
                relationship = "Arkadaş",
                note =
                    "Gerekli durumda ikinci vekil olarak iletişime geçilebilir.",
                verificationStatus =
                    TrustedContactVerification.PENDING,
                date = "07.11.2026",

                assignedVaultItemIds =
                    listOf(
                        "vault_10",
                        "vault_11"
                    )
            )
        )
    }


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (currentDestination) {

        // =====================================================
        // VEKİLLER LİSTESİ
        // =====================================================

        TrustedContactsDestination.LIST -> {

            TrustedContactsScreen(

                trustedContacts =
                    trustedContacts,

                onHomeClick =
                    onHomeClick,

                onVaultClick =
                    onVaultClick,

                onAddVaultItemClick =
                    onAddVaultItemClick,

                onProfileClick =
                    onProfileClick,

                onAddClick = {

                    selectedContact =
                        null

                    selectedVaultItemId =
                        null

                    isEditing =
                        false

                    currentDestination =
                        TrustedContactsDestination.FORM
                },

                onContactClick = { contact ->

                    selectedContact =
                        contact

                    selectedVaultItemId =
                        null

                    currentDestination =
                        TrustedContactsDestination.DETAIL
                }
            )
        }


        // =====================================================
        // VEKİL DETAYI
        // =====================================================

        TrustedContactsDestination.DETAIL -> {

            val contact =
                selectedContact


            if (contact != null) {

                TrustedContactDetailScreen(

                    contact =
                        contact,

                    availableVaultItems =
                        demoVaultItems,

                    onBackClick = {

                        selectedVaultItemId =
                            null

                        selectedContact =
                            null

                        currentDestination =
                            TrustedContactsDestination.LIST
                    },

                    onEditClick = {

                        isEditing =
                            true

                        currentDestination =
                            TrustedContactsDestination.FORM
                    },

                    onDeleteClick = {

                        trustedContacts.removeAll {

                            it.id ==
                                    contact.id
                        }


                        selectedVaultItemId =
                            null

                        selectedContact =
                            null

                        isEditing =
                            false


                        currentDestination =
                            TrustedContactsDestination.LIST
                    },

                    // =========================================
                    // VEKİL DETAYINDAKİ EMANETE BASILDI
                    //
                    // Örneğin:
                    //
                    // vault_11
                    // Tapu Belgesi
                    // Resul Yılmaz
                    // 04.11.2026
                    //
                    // =========================================

                    onVaultItemClick = { vaultItemId ->

                        selectedVaultItemId =
                            vaultItemId

                        currentDestination =
                            TrustedContactsDestination.VAULT_ITEM_DETAIL
                    }
                )

            } else {

                currentDestination =
                    TrustedContactsDestination.LIST
            }
        }


        // =====================================================
        // YENİ VEKİL / VEKİL DÜZENLEME
        // =====================================================

        TrustedContactsDestination.FORM -> {

            val contactBeingEdited =

                if (isEditing) {

                    selectedContact

                } else {

                    null
                }


            TrustedContactFormScreen(

                existingContact =
                    contactBeingEdited,

                availableVaultItems =
                    demoVaultItems,

                onBackClick = {

                    if (
                        isEditing &&
                        selectedContact != null
                    ) {

                        currentDestination =
                            TrustedContactsDestination.DETAIL

                    } else {

                        selectedContact =
                            null

                        selectedVaultItemId =
                            null

                        currentDestination =
                            TrustedContactsDestination.LIST
                    }
                },

                onSaveClick = {
                        fullName,
                        email,
                        relationship,
                        note,
                        assignedVaultItemIds ->


                    // =========================================
                    // MEVCUT VEKİLİ DÜZENLE
                    // =========================================

                    if (
                        isEditing &&
                        selectedContact != null
                    ) {

                        val oldContact =
                            selectedContact!!


                        val updatedContact =
                            oldContact.copy(

                                fullName =
                                    fullName,

                                email =
                                    email,

                                relationship =
                                    relationship,

                                note =
                                    note,

                                assignedVaultItemIds =
                                    assignedVaultItemIds
                            )


                        val index =
                            trustedContacts.indexOfFirst {

                                it.id ==
                                        oldContact.id
                            }


                        if (index >= 0) {

                            trustedContacts[index] =
                                updatedContact
                        }


                        selectedContact =
                            updatedContact

                        isEditing =
                            false


                        currentDestination =
                            TrustedContactsDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ VEKİL OLUŞTUR
                        // =====================================

                        val newContact =
                            TrustedContactItem(

                                id =
                                    "trusted_contact_${System.currentTimeMillis()}",

                                fullName =
                                    fullName,

                                email =
                                    email,

                                relationship =
                                    relationship,

                                note =
                                    note,

                                verificationStatus =
                                    TrustedContactVerification.PENDING,

                                date =
                                    getCurrentTrustedContactDate(),

                                assignedVaultItemIds =
                                    assignedVaultItemIds
                            )


                        trustedContacts.add(
                            0,
                            newContact
                        )


                        selectedContact =
                            null

                        selectedVaultItemId =
                            null

                        isEditing =
                            false


                        currentDestination =
                            TrustedContactsDestination.LIST
                    }
                }
            )
        }


        // =====================================================
        // VEKİL ÜZERİNDEN AÇILAN EMANET DETAYI
        // =====================================================

        TrustedContactsDestination.VAULT_ITEM_DETAIL -> {

            val selectedVaultItem =
                selectedVaultItemId?.let { id ->

                    findDemoVaultItem(
                        id
                    )
                }


            if (
                selectedVaultItem != null
            ) {

                VaultItemDetailScreen(

                    item =
                        selectedVaultItem,

                    // -----------------------------------------
                    // Buradaki en önemli kısım:
                    //
                    // Geri basılınca Kasam'a veya Vekiller
                    // listesine değil, tekrar seçili vekilin
                    // detayına dönüyoruz.
                    // -----------------------------------------

                    onBackClick = {

                        selectedVaultItemId =
                            null

                        currentDestination =
                            TrustedContactsDestination.DETAIL
                    }
                )

            } else {

                // ---------------------------------------------
                // Herhangi bir nedenle emanet bulunamazsa
                // güvenli biçimde vekil detayına dön.
                // ---------------------------------------------

                selectedVaultItemId =
                    null

                currentDestination =
                    TrustedContactsDestination.DETAIL
            }
        }
    }
}


// =============================================================
// TARİH
// =============================================================

private fun getCurrentTrustedContactDate(): String {

    val formatter =
        SimpleDateFormat(
            "dd.MM.yyyy",
            Locale(
                "tr",
                "TR"
            )
        )


    return formatter.format(
        Date()
    )
}


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TrustedContactsCoordinatorPreview() {

    AfterLifeVaultTheme {

        TrustedContactsCoordinator()
    }
}