package com.afterlifevault.app.ui.digitalaccounts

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
// DİJİTAL HESAPLAR EKRANLARI
// =============================================================

private enum class DigitalAccountsDestination {

    LIST,

    DETAIL,

    FORM
}


// =============================================================
// DİJİTAL HESAPLAR COORDINATOR
// =============================================================

@Composable
fun DigitalAccountsCoordinator(
    appState: AppState,
    onBackToVault: () -> Unit = {},
    startCreating: Boolean = false,
) {

    // =========================================================
    // EKRAN
    // =========================================================

    var currentDestination by remember {

        mutableStateOf(
            if (startCreating) DigitalAccountsDestination.FORM else DigitalAccountsDestination.LIST
        )
    }


    // =========================================================
    // SEÇİLEN DİJİTAL HESAP ID
    // =========================================================

    var selectedAccountId by remember {

        mutableStateOf<String?>(
            null
        )
    }


    // =========================================================
    // DÜZENLEME MODU
    // =========================================================

    var isEditing by remember {

        mutableStateOf(
            false
        )
    }


    // =========================================================
    // SEÇİLEN HESABIN GÜNCEL HALİ
    // =========================================================

    val selectedAccount =

        selectedAccountId?.let { id ->

            appState.digitalAccounts
                .firstOrNull { account ->

                    account.id ==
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

        DigitalAccountsDestination.LIST -> {

            val goBack: () -> Unit = {
                onBackToVault()
            }
            BackHandler(onBack = goBack)
            DigitalAccountsScreen(

                accounts =
                    appState.digitalAccounts,


                onBackClick = goBack,


                onAddClick = {

                    selectedAccountId =
                        null


                    isEditing =
                        false


                    currentDestination =
                        DigitalAccountsDestination.FORM
                },


                onAccountClick = { account ->

                    selectedAccountId =
                        account.id


                    isEditing =
                        false


                    currentDestination =
                        DigitalAccountsDestination.DETAIL
                }
            )
        }


        // =====================================================
        // DETAY
        // =====================================================

        DigitalAccountsDestination.DETAIL -> {

            val account =
                selectedAccount


            if (
                account != null
            ) {

                val goBack: () -> Unit = {
                    selectedAccountId =
                        null


                    isEditing =
                        false


                    currentDestination =
                        DigitalAccountsDestination.LIST
                }
                BackHandler(onBack = goBack)
                DigitalAccountDetailScreen(

                    account =
                        account,


                    onBackClick = goBack,


                    onEditClick = {

                        isEditing =
                            true


                        currentDestination =
                            DigitalAccountsDestination.FORM
                    },


                    onDeleteClick = {

                        appState.removeDigitalAccount(
                            account.id
                        )


                        selectedAccountId =
                            null


                        isEditing =
                            false


                        currentDestination =
                            DigitalAccountsDestination.LIST
                    }
                )

            } else {

                selectedAccountId =
                    null


                isEditing =
                    false


                currentDestination =
                    DigitalAccountsDestination.LIST
            }
        }


        // =====================================================
        // FORM
        // =====================================================

        DigitalAccountsDestination.FORM -> {

            val accountBeingEdited =

                if (
                    isEditing
                ) {

                    selectedAccount

                } else {

                    null
                }


            val goBack: () -> Unit = {
                if (
                    isEditing &&
                    selectedAccount != null
                ) {

                    currentDestination =
                        DigitalAccountsDestination.DETAIL

                } else {

                    selectedAccountId =
                        null


                    isEditing =
                        false


                    currentDestination =
                        DigitalAccountsDestination.LIST
                }
            }
            BackHandler(onBack = goBack)
            DigitalAccountFormScreen(

                existingAccount =
                    accountBeingEdited,


                onBackClick = goBack,


                onSaveClick = {
                        title,
                        platform,
                        accountIdentifier,
                        recipient,
                        instructions ->


                    // =========================================
                    // DÜZENLE
                    // =========================================

                    if (
                        isEditing &&
                        selectedAccount != null
                    ) {

                        val oldAccount =
                            selectedAccount


                        val updatedAccount =

                            oldAccount.copy(

                                title =
                                    title,

                                platform =
                                    platform,

                                accountIdentifier =
                                    accountIdentifier,

                                recipient =
                                    recipient,

                                instructions =
                                    instructions
                            )


                        appState.upsertDigitalAccount(
                            updatedAccount
                        )


                        selectedAccountId =
                            updatedAccount.id


                        isEditing =
                            false


                        currentDestination =
                            DigitalAccountsDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ DİJİTAL HESAP
                        // =====================================

                        val newAccount =

                            DigitalAccountItem(

                                id =
                                    "digital_${System.currentTimeMillis()}",

                                title =
                                    title,

                                platform =
                                    platform,

                                accountIdentifier =
                                    accountIdentifier,

                                recipient =
                                    recipient,

                                instructions =
                                    instructions,

                                date =
                                    getCurrentDigitalAccountDate()
                            )


                        appState.upsertDigitalAccount(
                            newAccount
                        )


                        selectedAccountId =
                            newAccount.id


                        isEditing =
                            false


                        currentDestination =
                            DigitalAccountsDestination.DETAIL
                    }
                }
            )
        }
    }
}


// =============================================================
// TARİH
// =============================================================

private fun getCurrentDigitalAccountDate(): String {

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
    name = "Digital Accounts Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun DigitalAccountsCoordinatorPreview() {

    AfterLifeVaultTheme {

        val appState =
            rememberAppState()


        DigitalAccountsCoordinator(

            appState =
                appState,

            onBackToVault = {}
        )
    }
}