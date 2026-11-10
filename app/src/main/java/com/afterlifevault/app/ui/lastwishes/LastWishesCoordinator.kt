package com.afterlifevault.app.ui.lastwishes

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
// SON İSTEK VERİ MODELİ
// =============================================================

data class LastWishItem(
    val id: String,
    val title: String,
    val recipient: String,
    val date: String,
    val category: String,
    val content: String
)


// =============================================================
// SON İSTEKLER MODÜLÜNDEKİ EKRANLAR
// =============================================================

private enum class LastWishesDestination {
    LIST,
    DETAIL,
    FORM
}


// =============================================================
// SON İSTEKLER MODÜLÜNÜ YÖNETEN COORDINATOR
// =============================================================

@Composable
fun LastWishesCoordinator(
    onBackToVault: () -> Unit = {}
) {

    // ---------------------------------------------------------
    // DEMO VERİLERİ
    //
    // Backend bağlanana kadar yalnızca uygulama belleğinde
    // tutulacaktır.
    // ---------------------------------------------------------

    val lastWishes = remember {

        mutableStateListOf(

            LastWishItem(
                id = "last_wish_1",
                title = "Aileme Son İsteklerim",
                recipient = "Ailem",
                date = "18.10.2026",
                category = "Son İstek",
                content =
                    "Ailem için bırakmak istediğim bazı önemli isteklerim var.\n\n" +
                            "Öncelikle herkesin birbirine destek olmaya devam etmesini " +
                            "ve önemli kararların birlikte alınmasını istiyorum.\n\n" +
                            "Kasamda bulunan diğer emanetlerin de yalnızca ilgili " +
                            "kişiler tarafından değerlendirilmesini rica ediyorum."
            ),

            LastWishItem(
                id = "last_wish_2",
                title = "Kişisel Eşyalarım Hakkında",
                recipient = "Elif Temiz",
                date = "05.10.2026",
                category = "Kişisel Talimat",
                content =
                    "Benim için manevi değeri bulunan kişisel eşyalarımın aile " +
                            "içerisinde saklanmasını istiyorum.\n\n" +
                            "Özellikle özel olarak belirttiğim eşyaların ilgili " +
                            "kişilere ulaştırılmasını rica ediyorum."
            )
        )
    }


    // ---------------------------------------------------------
    // ŞU ANDA HANGİ EKRANDAYIZ?
    // ---------------------------------------------------------

    var currentDestination by remember {
        mutableStateOf(LastWishesDestination.LIST)
    }


    // ---------------------------------------------------------
    // SEÇİLEN SON İSTEK
    // ---------------------------------------------------------

    var selectedLastWishId by remember {
        mutableStateOf<String?>(null)
    }


    // ---------------------------------------------------------
    // YENİ KAYITLAR İÇİN ID
    // ---------------------------------------------------------

    var nextLastWishNumber by remember {
        mutableStateOf(3)
    }


    val selectedLastWish =
        lastWishes.find {
            it.id == selectedLastWishId
        }


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (currentDestination) {

        // -----------------------------------------------------
        // SON İSTEKLER LİSTESİ
        // -----------------------------------------------------

        LastWishesDestination.LIST -> {

            LastWishesScreen(
                lastWishes = lastWishes,

                onBackClick = {
                    onBackToVault()
                },

                onLastWishClick = { lastWishId ->

                    selectedLastWishId = lastWishId

                    currentDestination =
                        LastWishesDestination.DETAIL
                },

                onCreateLastWishClick = {

                    selectedLastWishId = null

                    currentDestination =
                        LastWishesDestination.FORM
                }
            )
        }


        // -----------------------------------------------------
        // SON İSTEK DETAYI
        // -----------------------------------------------------

        LastWishesDestination.DETAIL -> {

            if (selectedLastWish != null) {

                LastWishDetailScreen(
                    lastWish = selectedLastWish,

                    onBackClick = {

                        currentDestination =
                            LastWishesDestination.LIST
                    },

                    onEditClick = { lastWishId ->

                        selectedLastWishId = lastWishId

                        currentDestination =
                            LastWishesDestination.FORM
                    },

                    onDeleteClick = { lastWishId ->

                        lastWishes.removeAll {
                            it.id == lastWishId
                        }

                        selectedLastWishId = null

                        currentDestination =
                            LastWishesDestination.LIST
                    }
                )

            } else {

                selectedLastWishId = null

                currentDestination =
                    LastWishesDestination.LIST
            }
        }


        // -----------------------------------------------------
        // YENİ SON İSTEK / DÜZENLEME FORMU
        // -----------------------------------------------------

        LastWishesDestination.FORM -> {

            LastWishFormScreen(
                lastWish = selectedLastWish,

                onBackClick = {

                    currentDestination =
                        if (selectedLastWishId != null) {

                            LastWishesDestination.DETAIL

                        } else {

                            LastWishesDestination.LIST
                        }
                },

                onSaveClick = {
                        lastWishId,
                        title,
                        recipient,
                        content ->

                    // -----------------------------------------
                    // YENİ SON İSTEK
                    // -----------------------------------------

                    if (lastWishId == null) {

                        val newId =
                            "last_wish_$nextLastWishNumber"

                        val newLastWish =
                            LastWishItem(
                                id = newId,
                                title = title,
                                recipient = recipient,
                                date = getCurrentLastWishDate(),
                                category = "Son İstek",
                                content = content
                            )

                        lastWishes.add(
                            index = 0,
                            element = newLastWish
                        )

                        nextLastWishNumber++

                        selectedLastWishId = newId

                    } else {

                        // -------------------------------------
                        // MEVCUT SON İSTEĞİ DÜZENLE
                        // -------------------------------------

                        val index =
                            lastWishes.indexOfFirst {
                                it.id == lastWishId
                            }

                        if (index != -1) {

                            val oldLastWish =
                                lastWishes[index]

                            lastWishes[index] =
                                oldLastWish.copy(
                                    title = title,
                                    recipient = recipient,
                                    content = content
                                )
                        }

                        selectedLastWishId =
                            lastWishId
                    }


                    currentDestination =
                        LastWishesDestination.DETAIL
                }
            )
        }
    }
}


// =============================================================
// BUGÜNÜN TARİHİ
// =============================================================

private fun getCurrentLastWishDate(): String {

    return SimpleDateFormat(
        "dd.MM.yyyy",
        Locale.getDefault()
    ).format(
        Date()
    )
}


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    name = "Son İstekler Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun LastWishesCoordinatorPreview() {

    AfterLifeVaultTheme {

        LastWishesCoordinator(
            onBackToVault = {}
        )
    }
}