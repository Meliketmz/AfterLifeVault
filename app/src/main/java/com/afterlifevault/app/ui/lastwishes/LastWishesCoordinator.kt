package com.afterlifevault.app.ui.lastwishes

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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


// =============================================================
// SON İSTEKLER EKRANLARI
// =============================================================

private enum class LastWishesDestination {

    LIST,

    DETAIL,

    FORM
}


// =============================================================
// SON İSTEKLER COORDINATOR
// =============================================================

@Composable
fun LastWishesCoordinator(
    appState: AppState,
    onBackToVault: () -> Unit = {},
    startCreating: Boolean = false,
) {

    var currentDestination by remember {

        mutableStateOf(
            if (startCreating) LastWishesDestination.FORM else LastWishesDestination.LIST
        )
    }


    // =========================================================
    // SEÇİLEN SON İSTEK ID
    // =========================================================

    var selectedLastWishId by remember {

        mutableStateOf<String?>(
            null
        )
    }


    // =========================================================
    // SEÇİLEN SON İSTEĞİN GÜNCEL HALİ
    // =========================================================

    val selectedLastWish =

        selectedLastWishId?.let { id ->

            appState.lastWishes
                .firstOrNull { lastWish ->

                    lastWish.id ==
                            id
                }
        }


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (
        currentDestination
    ) {

        // =====================================================
        // LİSTE
        // =====================================================

        LastWishesDestination.LIST -> {

            val goBack: () -> Unit = {
                onBackToVault()
            }
            BackHandler(onBack = goBack)
            LastWishesScreen(

                lastWishes =
                    appState.lastWishes,


                onBackClick = goBack,


                onLastWishClick = { lastWishId ->

                    selectedLastWishId =
                        lastWishId


                    currentDestination =
                        LastWishesDestination.DETAIL
                },


                onCreateLastWishClick = {

                    selectedLastWishId =
                        null


                    currentDestination =
                        LastWishesDestination.FORM
                }
            )
        }


        // =====================================================
        // DETAY
        // =====================================================

        LastWishesDestination.DETAIL -> {

            if (
                selectedLastWish != null
            ) {

                val goBack: () -> Unit = {
                    currentDestination =
                        LastWishesDestination.LIST
                }
                BackHandler(onBack = goBack)
                LastWishDetailScreen(

                    lastWish =
                        selectedLastWish,


                    onBackClick = goBack,


                    onEditClick = { lastWishId ->

                        selectedLastWishId =
                            lastWishId


                        currentDestination =
                            LastWishesDestination.FORM
                    },


                    onDeleteClick = { lastWishId ->

                        appState.removeLastWish(
                            lastWishId
                        )


                        selectedLastWishId =
                            null


                        currentDestination =
                            LastWishesDestination.LIST
                    }
                )

            } else {

                selectedLastWishId =
                    null


                currentDestination =
                    LastWishesDestination.LIST
            }
        }


        // =====================================================
        // FORM
        // =====================================================

        LastWishesDestination.FORM -> {

            val goBack: () -> Unit = {
                currentDestination =

                    if (
                        selectedLastWishId != null
                    ) {

                        LastWishesDestination.DETAIL

                    } else {

                        LastWishesDestination.LIST
                    }
            }
            BackHandler(onBack = goBack)
            LastWishFormScreen(

                lastWish =
                    selectedLastWish,


                onBackClick = goBack,


                onSaveClick = {
                        lastWishId,
                        title,
                        recipient,
                        content ->


                    // =========================================
                    // YENİ SON İSTEK
                    // =========================================

                    if (
                        lastWishId == null
                    ) {

                        val newId =

                            "last_wish_${System.currentTimeMillis()}"


                        val newLastWish =

                            LastWishItem(

                                id =
                                    newId,

                                title =
                                    title,

                                recipient =
                                    recipient,

                                date =
                                    getCurrentLastWishDate(),

                                category =
                                    "Son İstek",

                                content =
                                    content
                            )


                        appState.upsertLastWish(
                            newLastWish
                        )


                        selectedLastWishId =
                            newId

                    } else {

                        // =====================================
                        // MEVCUT SON İSTEĞİ DÜZENLE
                        // =====================================

                        val oldLastWish =

                            appState.lastWishes
                                .firstOrNull {

                                    it.id ==
                                            lastWishId
                                }


                        if (
                            oldLastWish != null
                        ) {

                            val updatedLastWish =

                                oldLastWish.copy(

                                    title =
                                        title,

                                    recipient =
                                        recipient,

                                    content =
                                        content
                                )


                            appState.upsertLastWish(
                                updatedLastWish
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
// TARİH
// =============================================================

private fun getCurrentLastWishDate(): String {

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
    name = "Last Wishes Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun LastWishesCoordinatorPreview() {

    AfterLifeVaultTheme {

        val appState =
            rememberAppState()


        LastWishesCoordinator(

            appState =
                appState,

            onBackToVault = {}
        )
    }
}