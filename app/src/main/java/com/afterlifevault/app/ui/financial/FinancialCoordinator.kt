package com.afterlifevault.app.ui.financial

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
// FİNANSAL BİLGİLER EKRANLARI
// =============================================================

private enum class FinancialDestination {

    LIST,

    DETAIL,

    FORM
}


// =============================================================
// FINANCIAL COORDINATOR
// =============================================================

@Composable
fun FinancialCoordinator(
    appState: AppState,
    onBackToVault: () -> Unit = {}
) {

    var currentDestination by remember {

        mutableStateOf(
            FinancialDestination.LIST
        )
    }


    // =========================================================
    // SEÇİLEN FİNANSAL EMANET
    // =========================================================

    var selectedFinancialItemId by remember {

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

    val selectedFinancialItem =

        selectedFinancialItemId?.let { id ->

            appState.financialItems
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

        FinancialDestination.LIST -> {

            FinancialScreen(

                financialItems =
                    appState.financialItems,


                onBackClick = {

                    onBackToVault()
                },


                onAddClick = {

                    selectedFinancialItemId =
                        null


                    isEditing =
                        false


                    currentDestination =
                        FinancialDestination.FORM
                },


                onItemClick = { item ->

                    selectedFinancialItemId =
                        item.id


                    isEditing =
                        false


                    currentDestination =
                        FinancialDestination.DETAIL
                }
            )
        }


        // =====================================================
        // DETAY
        // =====================================================

        FinancialDestination.DETAIL -> {

            val item =
                selectedFinancialItem


            if (
                item != null
            ) {

                FinancialDetailScreen(

                    item =
                        item,


                    onBackClick = {

                        selectedFinancialItemId =
                            null


                        isEditing =
                            false


                        currentDestination =
                            FinancialDestination.LIST
                    },


                    onEditClick = {

                        isEditing =
                            true


                        currentDestination =
                            FinancialDestination.FORM
                    },


                    onDeleteClick = {

                        appState.removeFinancialItem(
                            item.id
                        )


                        selectedFinancialItemId =
                            null


                        isEditing =
                            false


                        currentDestination =
                            FinancialDestination.LIST
                    }
                )

            } else {

                selectedFinancialItemId =
                    null


                isEditing =
                    false


                currentDestination =
                    FinancialDestination.LIST
            }
        }


        // =====================================================
        // FORM
        // =====================================================

        FinancialDestination.FORM -> {

            val itemBeingEdited =

                if (
                    isEditing
                ) {

                    selectedFinancialItem

                } else {

                    null
                }


            FinancialFormScreen(

                existingItem =
                    itemBeingEdited,


                onBackClick = {

                    if (
                        isEditing &&
                        selectedFinancialItem != null
                    ) {

                        currentDestination =
                            FinancialDestination.DETAIL

                    } else {

                        selectedFinancialItemId =
                            null


                        isEditing =
                            false


                        currentDestination =
                            FinancialDestination.LIST
                    }
                },


                onSaveClick = {
                        title,
                        financialType,
                        institution,
                        accountInfo,
                        recipient,
                        instructions ->


                    // =========================================
                    // DÜZENLE
                    // =========================================

                    if (
                        isEditing &&
                        selectedFinancialItem != null
                    ) {

                        val oldItem =
                            selectedFinancialItem


                        val updatedItem =

                            oldItem.copy(

                                title =
                                    title,

                                financialType =
                                    financialType,

                                institution =
                                    institution,

                                accountInfo =
                                    accountInfo,

                                recipient =
                                    recipient,

                                instructions =
                                    instructions
                            )


                        appState.upsertFinancialItem(
                            updatedItem
                        )


                        selectedFinancialItemId =
                            updatedItem.id


                        isEditing =
                            false


                        currentDestination =
                            FinancialDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ FİNANSAL EMANET
                        // =====================================

                        val newItem =

                            FinancialItem(

                                id =
                                    "financial_${System.currentTimeMillis()}",

                                title =
                                    title,

                                financialType =
                                    financialType,

                                institution =
                                    institution,

                                accountInfo =
                                    accountInfo,

                                recipient =
                                    recipient,

                                instructions =
                                    instructions,

                                date =
                                    getCurrentFinancialDate()
                            )


                        appState.upsertFinancialItem(
                            newItem
                        )


                        selectedFinancialItemId =
                            newItem.id


                        isEditing =
                            false


                        currentDestination =
                            FinancialDestination.DETAIL
                    }
                }
            )
        }
    }
}


// =============================================================
// TARİH
// =============================================================

private fun getCurrentFinancialDate(): String {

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
    name = "Financial Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun FinancialCoordinatorPreview() {

    AfterLifeVaultTheme {

        val appState =
            rememberAppState()


        FinancialCoordinator(

            appState =
                appState,

            onBackToVault = {}
        )
    }
}