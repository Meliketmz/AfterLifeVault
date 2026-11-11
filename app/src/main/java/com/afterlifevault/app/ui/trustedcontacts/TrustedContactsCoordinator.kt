package com.afterlifevault.app.ui.trustedcontacts

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.state.AppState
import com.afterlifevault.app.ui.state.rememberAppState
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.vault.VaultItemDetailScreen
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
    appState: AppState,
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
    // benzersiz ID tutulur.
    // =========================================================

    var selectedVaultItemId by remember {

        mutableStateOf<String?>(
            null
        )
    }


    var isEditing by remember {

        mutableStateOf(
            false
        )
    }


    // =========================================================
    // ARTIK AYRI DEMO VEKİL LİSTESİ YOK
    //
    // Tüm vekiller:
    //
    // appState.trustedContacts
    //
    // içinden alınır.
    // =========================================================


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (
        currentDestination
    ) {

        // =====================================================
        // VEKİLLER LİSTESİ
        // =====================================================

        TrustedContactsDestination.LIST -> {

            TrustedContactsScreen(

                trustedContacts =
                    appState.trustedContacts,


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


            if (
                contact != null
            ) {

                TrustedContactDetailScreen(

                    contact =
                        contact,


                    // Artık demoVaultItems değil,
                    // ortak emanet listesi kullanılıyor.
                    availableVaultItems =
                        appState.vaultItems,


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

                        // Ortak state üzerinden sil.
                        appState.removeTrustedContact(
                            contact.id
                        )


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
                    // Benzersiz emanet ID'si tutulur.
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

                if (
                    isEditing
                ) {

                    selectedContact

                } else {

                    null
                }


            TrustedContactFormScreen(

                existingContact =
                    contactBeingEdited,


                // Vekil atama ekranı da artık
                // ortak emanet listesini kullanıyor.
                availableVaultItems =
                    appState.vaultItems,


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


                        // Ortak state içindeki vekili güncelle.
                        appState.upsertTrustedContact(
                            updatedContact
                        )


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


                        // Ortak state'e ekle.
                        appState.upsertTrustedContact(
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

            // Artık findDemoVaultItem kullanılmıyor.
            // Emanet doğrudan ortak state içinden bulunuyor.
            val selectedVaultItem =

                selectedVaultItemId?.let { id ->

                    appState.vaultItems
                        .firstOrNull {

                            it.id ==
                                    id
                        }
                }


            if (
                selectedVaultItem != null
            ) {

                VaultItemDetailScreen(

                    item =
                        selectedVaultItem,


                    // Geri basıldığında yine seçili
                    // vekilin detayına dön.
                    onBackClick = {

                        selectedVaultItemId =
                            null


                        currentDestination =
                            TrustedContactsDestination.DETAIL
                    }
                )

            } else {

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

        val appState =
            rememberAppState()


        TrustedContactsCoordinator(
            appState =
                appState
        )
    }
}