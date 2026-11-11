package com.afterlifevault.app.ui.financial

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


private enum class FinancialDestination {
    LIST,
    DETAIL,
    FORM
}


@Composable
fun FinancialCoordinator(
    onBackToVault: () -> Unit = {}
) {

    var currentDestination by remember {
        mutableStateOf(
            FinancialDestination.LIST
        )
    }


    var selectedFinancialItem by remember {
        mutableStateOf<FinancialItem?>(
            null
        )
    }


    var isEditing by remember {
        mutableStateOf(false)
    }


    val financialItems = remember {

        mutableStateListOf(

            FinancialItem(
                id = "financial_1",
                title = "Ana Banka Hesabım",
                financialType = "Banka Hesabı",
                institution = "Örnek Banka",
                accountInfo = "TR12 **** **** **** **** **** **",
                recipient = "Elif Temiz",
                instructions =
                    "Bu hesap günlük ödemeler ve birikimler için kullanılmaktadır. " +
                            "Gerekli durumda banka ile iletişime geçilmelidir.",
                date = "20.10.2026"
            ),


            FinancialItem(
                id = "financial_2",
                title = "Uzun Vadeli Yatırım",
                financialType = "Yatırım",
                institution = "Örnek Yatırım Kurumu",
                accountInfo = "Yatırım hesabı bilgisi",
                recipient = "Ailem",
                instructions =
                    "Yatırım hesabıyla ilgili güncel durum kurumdan teyit edilmelidir.",
                date = "12.10.2026"
            )
        )
    }


    when (
        currentDestination
    ) {

        FinancialDestination.LIST -> {

            FinancialScreen(
                financialItems =
                    financialItems,

                onBackClick = {
                    onBackToVault()
                },

                onAddClick = {

                    selectedFinancialItem =
                        null

                    isEditing =
                        false

                    currentDestination =
                        FinancialDestination.FORM
                },

                onItemClick = { item ->

                    selectedFinancialItem =
                        item

                    currentDestination =
                        FinancialDestination.DETAIL
                }
            )
        }


        FinancialDestination.DETAIL -> {

            val item =
                selectedFinancialItem


            if (
                item != null
            ) {

                FinancialDetailScreen(
                    item = item,

                    onBackClick = {

                        selectedFinancialItem =
                            null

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

                        financialItems.removeAll {
                            it.id == item.id
                        }

                        selectedFinancialItem =
                            null

                        isEditing =
                            false

                        currentDestination =
                            FinancialDestination.LIST
                    }
                )

            } else {

                currentDestination =
                    FinancialDestination.LIST
            }
        }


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

                        selectedFinancialItem =
                            null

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


                    if (
                        isEditing &&
                        selectedFinancialItem != null
                    ) {

                        val oldItem =
                            selectedFinancialItem!!


                        val updatedItem =
                            oldItem.copy(
                                title = title,
                                financialType = financialType,
                                institution = institution,
                                accountInfo = accountInfo,
                                recipient = recipient,
                                instructions = instructions
                            )


                        val index =
                            financialItems.indexOfFirst {

                                it.id ==
                                        oldItem.id
                            }


                        if (
                            index >= 0
                        ) {

                            financialItems[index] =
                                updatedItem
                        }


                        selectedFinancialItem =
                            updatedItem

                        isEditing =
                            false

                        currentDestination =
                            FinancialDestination.DETAIL

                    } else {

                        val newItem =
                            FinancialItem(
                                id =
                                    "financial_${System.currentTimeMillis()}",
                                title = title,
                                financialType = financialType,
                                institution = institution,
                                accountInfo = accountInfo,
                                recipient = recipient,
                                instructions = instructions,
                                date =
                                    getCurrentFinancialDate()
                            )


                        financialItems.add(
                            0,
                            newItem
                        )


                        selectedFinancialItem =
                            null

                        isEditing =
                            false

                        currentDestination =
                            FinancialDestination.LIST
                    }
                }
            )
        }
    }
}


private fun getCurrentFinancialDate(): String {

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
private fun FinancialCoordinatorPreview() {

    AfterLifeVaultTheme {

        FinancialCoordinator()
    }
}