package com.afterlifevault.app.ui.other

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


private enum class OtherDestination {
    LIST,
    DETAIL,
    FORM
}


@Composable
fun OtherCoordinator(
    onBackToVault: () -> Unit = {}
) {

    var currentDestination by remember {
        mutableStateOf(
            OtherDestination.LIST
        )
    }


    var selectedItem by remember {
        mutableStateOf<OtherItem?>(
            null
        )
    }


    var isEditing by remember {
        mutableStateOf(false)
    }


    val otherItems = remember {

        mutableStateListOf(

            OtherItem(
                id = "other_1",
                title = "Aile Saatim",
                itemType = "Eşya / Varlık",
                recipient = "Elif Temiz",
                instructions =
                    "Dedemden kalan saatin Elif'e verilmesini istiyorum.",
                additionalNote =
                    "Saat çalışma odasındaki çekmecede bulunuyor.",
                date = "05.11.2026"
            ),

            OtherItem(
                id = "other_2",
                title = "Özel Aile Notu",
                itemType = "Kişisel Not",
                recipient = "Ailem",
                instructions =
                    "Bu notun yalnızca aile üyelerim tarafından okunmasını istiyorum.",
                additionalNote =
                    "Not içerisindeki bilgiler kişiseldir.",
                date = "01.11.2026"
            )
        )
    }


    when (
        currentDestination
    ) {

        // =====================================================
        // LİSTE
        // =====================================================

        OtherDestination.LIST -> {

            OtherScreen(
                otherItems =
                    otherItems,

                onBackClick = {
                    onBackToVault()
                },

                onAddClick = {

                    selectedItem =
                        null

                    isEditing =
                        false

                    currentDestination =
                        OtherDestination.FORM
                },

                onItemClick = { item ->

                    selectedItem =
                        item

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

                        selectedItem =
                            null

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

                        otherItems.removeAll {

                            it.id ==
                                    item.id
                        }


                        selectedItem =
                            null

                        isEditing =
                            false

                        currentDestination =
                            OtherDestination.LIST
                    }
                )

            } else {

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

                        selectedItem =
                            null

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
                            selectedItem!!


                        val updatedItem =
                            oldItem.copy(
                                title = title,
                                itemType = itemType,
                                recipient = recipient,
                                instructions = instructions,
                                additionalNote = additionalNote
                            )


                        val index =
                            otherItems.indexOfFirst {

                                it.id ==
                                        oldItem.id
                            }


                        if (
                            index >= 0
                        ) {

                            otherItems[index] =
                                updatedItem
                        }


                        selectedItem =
                            updatedItem

                        isEditing =
                            false

                        currentDestination =
                            OtherDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ KAYIT
                        // =====================================

                        val newItem =
                            OtherItem(
                                id =
                                    "other_${System.currentTimeMillis()}",
                                title = title,
                                itemType = itemType,
                                recipient = recipient,
                                instructions = instructions,
                                additionalNote = additionalNote,
                                date =
                                    getCurrentOtherDate()
                            )


                        otherItems.add(
                            0,
                            newItem
                        )


                        selectedItem =
                            null

                        isEditing =
                            false

                        currentDestination =
                            OtherDestination.LIST
                    }
                }
            )
        }
    }
}


private fun getCurrentOtherDate(): String {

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


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun OtherCoordinatorPreview() {

    AfterLifeVaultTheme {

        OtherCoordinator()
    }
}