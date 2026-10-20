package com.afterlifevault.app.ui.messages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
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
// MESAJLAR MODÜLÜNDEKİ EKRANLAR
// =============================================================

private enum class MessagesDestination {
    LIST,
    DETAIL,
    FORM
}


// =============================================================
// MESAJLAR MODÜLÜNÜ YÖNETEN COORDINATOR
// =============================================================

@Composable
fun MessagesCoordinator(
    onBackToVault: () -> Unit = {}
) {

    // ---------------------------------------------------------
    // DEMO VERİLERİ
    //
    // Şimdilik yalnızca uygulama belleğinde tutuluyor.
    // Uygulama tamamen kapandığında yeniden başlangıç
    // verilerine döner.
    //
    // Backend bağlandığında bu yapı API / database ile
    // değiştirilecek.
    // ---------------------------------------------------------

    val messages = remember {

        mutableStateListOf(

            MessageItem(
                id = "message_1",
                title = "Anneme Mektup",
                recipient = "Ayşe Şen",
                date = "12.09.2026",
                category = "Özel Mesaj",
                content =
                    "Canım annem,\n\n" +
                            "Bu mesaj sana ulaştığında bilmeni istediğim bazı " +
                            "şeyler var. Hayatım boyunca yanımda olduğun, beni " +
                            "desteklediğin ve her zor anımda bana güç verdiğin " +
                            "için sana teşekkür ederim.\n\n" +
                            "Birlikte geçirdiğimiz güzel zamanların benim için " +
                            "ne kadar değerli olduğunu her zaman bilmeni isterim.\n\n" +
                            "Seni çok seviyorum."
            ),

            MessageItem(
                id = "message_2",
                title = "Kardeşime Mesaj",
                recipient = "Elif Temiz",
                date = "02.09.2026",
                category = "Özel Mesaj",
                content =
                    "Canım kardeşim,\n\n" +
                            "Her zaman yanında olduğumu ve seninle gurur " +
                            "duyduğumu bilmeni isterim. Hayatın boyunca kendi " +
                            "kararlarını verirken güçlü ol ve seni mutlu eden " +
                            "şeylerin peşinden git.\n\n" +
                            "Birbirimize kattığımız güzel anıları her zaman " +
                            "hatırlamanı istiyorum."
            ),

            MessageItem(
                id = "message_3",
                title = "Acil Durumda Okunacak Not",
                recipient = "Yetkili Alıcı",
                date = "26.08.2026",
                category = "Acil Durum Talimatı",
                content =
                    "Bu not yalnızca belirlediğim güvenlik koşulları " +
                            "gerçekleştiğinde açılmalıdır.\n\n" +
                            "Öncelikle ailemle iletişime geçilmesini ve gerekli " +
                            "belgelerin kasamdaki ilgili bölümlerden kontrol " +
                            "edilmesini istiyorum.\n\n" +
                            "Bu bilgiler yalnızca yetkilendirilmiş kişiler " +
                            "tarafından kullanılmalıdır."
            )
        )
    }


    // ---------------------------------------------------------
    // ŞU ANDA HANGİ EKRANDAYIZ?
    // ---------------------------------------------------------

    var currentDestination by remember {
        mutableStateOf(MessagesDestination.LIST)
    }


    // ---------------------------------------------------------
    // SEÇİLEN MESAJ ID
    //
    // null ise yeni mesaj oluşturuluyor olabilir.
    // ---------------------------------------------------------

    var selectedMessageId by remember {
        mutableStateOf<String?>(null)
    }


    // ---------------------------------------------------------
    // YENİ MESAJLARA BENZERSİZ ID VERMEK İÇİN
    // ---------------------------------------------------------

    var nextMessageNumber by remember {
        mutableStateOf(4)
    }


    // ---------------------------------------------------------
    // SEÇİLMİŞ MESAJ
    // ---------------------------------------------------------

    val selectedMessage =
        messages.find {
            it.id == selectedMessageId
        }


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (currentDestination) {

        // -----------------------------------------------------
        // MESAJ LİSTESİ
        // -----------------------------------------------------

        MessagesDestination.LIST -> {

            MessagesScreen(
                messages = messages,

                onBackClick = {
                    onBackToVault()
                },

                onMessageClick = { messageId ->

                    selectedMessageId = messageId

                    currentDestination =
                        MessagesDestination.DETAIL
                },

                onCreateMessageClick = {

                    selectedMessageId = null

                    currentDestination =
                        MessagesDestination.FORM
                }
            )
        }


        // -----------------------------------------------------
        // MESAJ DETAYI
        // -----------------------------------------------------

        MessagesDestination.DETAIL -> {

            if (selectedMessage != null) {

                MessageDetailScreen(
                    message = selectedMessage,

                    onBackClick = {

                        currentDestination =
                            MessagesDestination.LIST
                    },

                    onEditClick = { messageId ->

                        selectedMessageId = messageId

                        currentDestination =
                            MessagesDestination.FORM
                    },

                    onDeleteClick = { messageId ->

                        messages.removeAll {
                            it.id == messageId
                        }

                        selectedMessageId = null

                        currentDestination =
                            MessagesDestination.LIST
                    }
                )

            } else {

                // Mesaj herhangi bir nedenle bulunamazsa
                // güvenli biçimde liste ekranına dön.
                selectedMessageId = null

                currentDestination =
                    MessagesDestination.LIST
            }
        }


        // -----------------------------------------------------
        // YENİ MESAJ / MESAJ DÜZENLEME FORMU
        // -----------------------------------------------------

        MessagesDestination.FORM -> {

            MessageFormScreen(
                message = selectedMessage,

                onBackClick = {

                    currentDestination =
                        if (selectedMessageId != null) {

                            MessagesDestination.DETAIL

                        } else {

                            MessagesDestination.LIST
                        }
                },

                onSaveClick = {
                        messageId,
                        title,
                        recipient,
                        content ->

                    // ---------------------------------------------
                    // YENİ MESAJ OLUŞTUR
                    // ---------------------------------------------

                    if (messageId == null) {

                        val newId =
                            "message_$nextMessageNumber"

                        val newMessage =
                            MessageItem(
                                id = newId,
                                title = title,
                                recipient = recipient,
                                date = getCurrentDate(),
                                category = "Özel Mesaj",
                                content = content
                            )

                        // Yeni mesajı listenin en üstüne ekle.
                        messages.add(
                            index = 0,
                            element = newMessage
                        )

                        nextMessageNumber++

                        selectedMessageId =
                            newId

                    } else {

                        // -----------------------------------------
                        // MEVCUT MESAJI DÜZENLE
                        // -----------------------------------------

                        val index =
                            messages.indexOfFirst {
                                it.id == messageId
                            }

                        if (index != -1) {

                            val oldMessage =
                                messages[index]

                            messages[index] =
                                oldMessage.copy(
                                    title = title,
                                    recipient = recipient,
                                    content = content
                                )
                        }

                        selectedMessageId =
                            messageId
                    }


                    // Kaydetme işleminden sonra kullanıcının
                    // mesajın son halini görebilmesi için
                    // detay ekranına geç.
                    currentDestination =
                        MessagesDestination.DETAIL
                }
            )
        }
    }
}


// =============================================================
// BUGÜNÜN TARİHİ
// =============================================================

private fun getCurrentDate(): String {

    return SimpleDateFormat(
        "dd.MM.yyyy",
        Locale.getDefault()
    ).format(
        Date()
    )
}


// =============================================================
// MESAJLAR MODÜLÜNÜ UÇTAN UCA TEST ETMEK İÇİN PREVIEW
// =============================================================

@Preview(
    name = "Messages Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun MessagesCoordinatorPreview() {

    AfterLifeVaultTheme {

        MessagesCoordinator(
            onBackToVault = {}
        )
    }
}