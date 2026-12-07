package com.afterlifevault.app.ui.messages

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.state.AppState
import com.afterlifevault.app.ui.state.rememberAppState
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.vault.VaultItemUiModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


// =============================================================
// MESAJ VERİ MODELİ
// =============================================================

data class MessageItem(
    val id: String,
    val title: String,
    val recipient: String,
    val date: String,
    val category: String,
    val content: String
)


// =============================================================
// MESAJLAR MODÜLÜ EKRANLARI
// =============================================================

private enum class MessagesDestination {

    LIST,

    DETAIL,

    FORM
}


// =============================================================
// MESAJLAR COORDINATOR
//
// Artık kendi ayrı mutableStateListOf listesini oluşturmaz.
//
// Mesajlar doğrudan:
//
// appState.vaultItems
//
// içerisinden alınır.
// =============================================================

@Composable
fun MessagesCoordinator(
    appState: AppState,
    onBackToVault: () -> Unit = {},
    startCreating: Boolean = false,
) {

    // =========================================================
    // ORTAK EMANETLERDEN YALNIZCA MESAJLARI AL
    // =========================================================

    val messages =

        appState.vaultItems
            .filter { vaultItem ->

                vaultItem.type ==
                        "Özel Mesaj"
            }
            .map { vaultItem ->

                vaultItem.toMessageItem()
            }


    // =========================================================
    // ŞU ANDA HANGİ EKRANDAYIZ?
    // =========================================================

    var currentDestination by remember {

        mutableStateOf(
            if (startCreating) MessagesDestination.FORM else MessagesDestination.LIST
        )
    }


    // =========================================================
    // SEÇİLEN MESAJ ID
    // =========================================================

    var selectedMessageId by remember {

        mutableStateOf<String?>(
            null
        )
    }


    // =========================================================
    // SEÇİLEN MESAJ
    // =========================================================

    val selectedMessage =

        messages.firstOrNull {

            it.id ==
                    selectedMessageId
        }


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (
        currentDestination
    ) {

        // =====================================================
        // MESAJ LİSTESİ
        // =====================================================

        MessagesDestination.LIST -> {

            val goBack: () -> Unit = {
                onBackToVault()
            }
            BackHandler(onBack = goBack)
            MessagesScreen(

                messages =
                    messages,


                onBackClick = goBack,


                onMessageClick = { messageId ->

                    selectedMessageId =
                        messageId


                    currentDestination =
                        MessagesDestination.DETAIL
                },


                onCreateMessageClick = {

                    selectedMessageId =
                        null


                    currentDestination =
                        MessagesDestination.FORM
                }
            )
        }


        // =====================================================
        // MESAJ DETAYI
        // =====================================================

        MessagesDestination.DETAIL -> {

            if (
                selectedMessage != null
            ) {

                val goBack: () -> Unit = {
                    currentDestination =
                        MessagesDestination.LIST
                }
                BackHandler(onBack = goBack)
                MessageDetailScreen(

                    message =
                        selectedMessage,


                    onBackClick = goBack,


                    onEditClick = { messageId ->

                        selectedMessageId =
                            messageId


                        currentDestination =
                            MessagesDestination.FORM
                    },


                    onDeleteClick = { messageId ->

                        // -------------------------------------
                        // Ortak AppState'ten sil.
                        //
                        // Eğer bu mesaj bir vekile atanmışsa
                        // AppState otomatik olarak vekilin
                        // assignedVaultItemIds listesinden de
                        // kaldıracaktır.
                        // -------------------------------------

                        appState.removeVaultItem(
                            messageId
                        )


                        selectedMessageId =
                            null


                        currentDestination =
                            MessagesDestination.LIST
                    }
                )

            } else {

                selectedMessageId =
                    null


                currentDestination =
                    MessagesDestination.LIST
            }
        }


        // =====================================================
        // YENİ MESAJ / MESAJ DÜZENLEME
        // =====================================================

        MessagesDestination.FORM -> {

            val goBack: () -> Unit = {
                currentDestination =

                    if (
                        selectedMessageId != null
                    ) {

                        MessagesDestination.DETAIL

                    } else {

                        MessagesDestination.LIST
                    }
            }
            BackHandler(onBack = goBack)
            MessageFormScreen(

                message =
                    selectedMessage,


                onBackClick = goBack,


                onSaveClick = {
                        messageId,
                        title,
                        recipient,
                        content ->


                    // =========================================
                    // YENİ MESAJ
                    // =========================================

                    if (
                        messageId == null
                    ) {

                        val newId =

                            "vault_message_${System.currentTimeMillis()}"


                        val newVaultItem =

                            VaultItemUiModel(

                                id =
                                    newId,

                                title =
                                    title,

                                type =
                                    "Özel Mesaj",

                                date =
                                    getCurrentMessageDate(),

                                shortLabel =
                                    "M",

                                description =
                                    createMessageDescription(
                                        content
                                    ),

                                content =
                                    content,

                                recipient =
                                    recipient,

                                status =
                                    "Güvende"
                            )


                        // Ortak AppState'e ekle.
                        appState.upsertVaultItem(
                            newVaultItem
                        )


                        selectedMessageId =
                            newId

                    } else {

                        // =====================================
                        // MEVCUT MESAJI DÜZENLE
                        // =====================================

                        val oldVaultItem =

                            appState.vaultItems
                                .firstOrNull {

                                    it.id ==
                                            messageId
                                }


                        if (
                            oldVaultItem != null
                        ) {

                            val updatedVaultItem =

                                oldVaultItem.copy(

                                    title =
                                        title,

                                    recipient =
                                        recipient,

                                    description =
                                        createMessageDescription(
                                            content
                                        ),

                                    content =
                                        content
                                )


                            appState.upsertVaultItem(
                                updatedVaultItem
                            )
                        }


                        selectedMessageId =
                            messageId
                    }


                    // Yeni veya düzenlenmiş mesajın
                    // detay ekranını göster.
                    currentDestination =
                        MessagesDestination.DETAIL
                }
            )
        }
    }
}


// =============================================================
// VAULT ITEM -> MESSAGE ITEM
// =============================================================

private fun VaultItemUiModel.toMessageItem(): MessageItem {

    return MessageItem(

        id =
            id,

        title =
            title,

        recipient =
            recipient ?: "Alıcı belirtilmedi",

        date =
            date,

        category =
            "Özel Mesaj",

        content =
            content
    )
}


// =============================================================
// MESAJ AÇIKLAMASI
//
// Genel kasa / vekil ekranlarında kısa açıklama gerektiği için
// mesajın ilk kısmını kullanıyoruz.
// =============================================================

private fun createMessageDescription(
    content: String
): String {

    val cleanContent =

        content
            .replace(
                "\n",
                " "
            )
            .trim()


    return if (
        cleanContent.length <= 140
    ) {

        cleanContent

    } else {

        cleanContent
            .take(
                137
            ) +
                "..."
    }
}


// =============================================================
// BUGÜNÜN TARİHİ
// =============================================================

private fun getCurrentMessageDate(): String {

    return SimpleDateFormat(
        "dd.MM.yyyy",
        Locale(
            "tr",
            "TR"
        )
    ).format(
        Date()
    )
}


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    name = "Messages Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun MessagesCoordinatorPreview() {

    AfterLifeVaultTheme {

        val appState =
            rememberAppState()


        MessagesCoordinator(

            appState =
                appState,

            onBackToVault = {}
        )
    }
}