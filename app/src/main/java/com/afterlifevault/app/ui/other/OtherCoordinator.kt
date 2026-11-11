package com.afterlifevault.app.ui.other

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
// DİĞER EKRANLARI
// =============================================================

private enum class OtherDestination {

    LIST,

    DETAIL,

    FORM
}


// =============================================================
// OTHER COORDINATOR
// =============================================================

@Composable
fun OtherCoordinator(
    appState: AppState,
    onBackToVault: () -> Unit = {}
) {

    var currentDestination by remember {

        mutableStateOf(
            OtherDestination.LIST
        )
    }


    // =========================================================
    // SEÇİLEN EMANET
    // =========================================================

    var selectedItemId by remember {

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
    // SEÇİLEN KAYDIN GÜNCEL HALİ
    // =========================================================

    val selectedItem =

        selectedItemId?.let { id ->

            appState.otherItems
                .firstOrNull { item ->

                    item.id ==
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

        OtherDestination.LIST -> {

            OtherScreen(

                otherItems =
                    appState.otherItems,


                onBackClick = {

                    onBackToVault()
                },


                onAddClick = {

                    selectedItemId =
                        null


                    isEditing =
                        false


                    currentDestination =
                        OtherDestination.FORM
                },


                onItemClick = { item ->

                    selectedItemId =
                        item.id


                    isEditing =
                        false


                    currentDestination =
                        OtherDestination.DETAIL
                }
            )
        }


        // =====================================================
        // DETAY
        // =====================================================

        OtherDestination.DETAIL -> {

            val item =
                selectedItem


            if (
                item != null
            ) {

                OtherDetailScreen(

                    item =
                        item,


                    onBackClick = {

                        selectedItemId =
                            null


                        isEditing =
                            false


                        currentDestination =
                            OtherDestination.LIST
                    },


                    onEditClick = {

                        isEditing =
                            true


                        currentDestination =
                            OtherDestination.FORM
                    },


                    onDeleteClick = {

                        appState.removeOtherItem(
                            item.id
                        )


                        selectedItemId =
                            null


                        isEditing =
                            false


                        currentDestination =
                            OtherDestination.LIST
                    }
                )

            } else {

                selectedItemId =
                    null


                isEditing =
                    false


                currentDestination =
                    OtherDestination.LIST
            }
        }


        // =====================================================
        // FORM
        // =====================================================

        OtherDestination.FORM -> {

            val itemBeingEdited =

                if (
                    isEditing
                ) {

                    selectedItem

                } else {

                    null
                }


            OtherFormScreen(

                existingItem =
                    itemBeingEdited,


                onBackClick = {

                    if (
                        isEditing &&
                        selectedItem != null
                    ) {

                        currentDestination =
                            OtherDestination.DETAIL

                    } else {

                        selectedItemId =
                            null


                        isEditing =
                            false


                        currentDestination =
                            OtherDestination.LIST
                    }
                },


                onSaveClick = {
                        title,
                        itemType,
                        recipient,
                        instructions,
                        additionalNote ->


                    // =========================================
                    // DÜZENLE
                    // =========================================

                    if (
                        isEditing &&
                        selectedItem != null
                    ) {

                        val oldItem =
                            selectedItem


                        val updatedItem =

                            oldItem.copy(

                                title =
                                    title,

                                itemType =
                                    itemType,

                                recipient =
                                    recipient,

                                instructions =
                                    instructions,

                                additionalNote =
                                    additionalNote
                            )


                        appState.upsertOtherItem(
                            updatedItem
                        )


                        selectedItemId =
                            updatedItem.id


                        isEditing =
                            false


                        currentDestination =
                            OtherDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ DİĞER EMANET
                        // =====================================

                        val newItem =

                            OtherItem(

                                id =
                                    "other_${System.currentTimeMillis()}",

                                title =
                                    title,

                                itemType =
                                    itemType,

                                recipient =
                                    recipient,

                                instructions =
                                    instructions,

                                additionalNote =
                                    additionalNote,

                                date =
                                    getCurrentOtherDate()
                            )


                        appState.upsertOtherItem(
                            newItem
                        )


                        selectedItemId =
                            newItem.id


                        isEditing =
                            false


                        currentDestination =
                            OtherDestination.DETAIL
                    }
                }
            )
        }
    }
}


// =============================================================
// TARİH
// =============================================================

private fun getCurrentOtherDate(): String {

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
    name = "Other Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun OtherCoordinatorPreview() {

    AfterLifeVaultTheme {

        val appState =
            rememberAppState()


        OtherCoordinator(

            appState =
                appState,

            onBackToVault = {}
        )
    }
}