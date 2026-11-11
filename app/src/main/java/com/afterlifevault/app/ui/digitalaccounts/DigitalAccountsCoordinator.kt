package com.afterlifevault.app.ui.digitalaccounts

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


private enum class DigitalAccountsDestination {
    LIST,
    DETAIL,
    FORM
}


@Composable
fun DigitalAccountsCoordinator(
    onBackToVault: () -> Unit = {}
) {

    var currentDestination by remember {
        mutableStateOf(
            DigitalAccountsDestination.LIST
        )
    }


    var selectedAccount by remember {
        mutableStateOf<DigitalAccountItem?>(
            null
        )
    }


    var isEditing by remember {
        mutableStateOf(false)
    }


    // =========================================================
    // DEMO VERİLERİ
    // =========================================================

    val digitalAccounts = remember {

        mutableStateListOf(

            DigitalAccountItem(
                id = "digital_1",
                title = "Ana Google Hesabım",
                platform = "Google",
                accountIdentifier = "melike@example.com",
                recipient = "Elif Temiz",
                instructions =
                    "Bu hesapta önemli e-postalar ve bazı dijital hizmetler bulunmaktadır. " +
                            "Gerekli durumda hesabın kapatılması için Google'ın resmi hesap işlemleri kullanılmalıdır.",
                date = "22.10.2026"
            ),


            DigitalAccountItem(
                id = "digital_2",
                title = "Instagram Hesabım",
                platform = "Instagram",
                accountIdentifier = "@melike",
                recipient = "Ailem",
                instructions =
                    "Gerekli durumda hesabın anıtlaştırılması veya kapatılması için platformun resmi süreci kullanılmalıdır.",
                date = "15.10.2026"
            ),


            DigitalAccountItem(
                id = "digital_3",
                title = "GitHub Hesabım",
                platform = "GitHub",
                accountIdentifier = "Meliketmz",
                recipient = "Yetkili Alıcı",
                instructions =
                    "Projelerimin bulunduğu hesabımdır. Gerekli durumda açık kaynak depoları ve önemli projeler incelenmelidir.",
                date = "09.10.2026"
            )
        )
    }


    when (
        currentDestination
    ) {

        // =====================================================
        // LİSTE
        // =====================================================

        DigitalAccountsDestination.LIST -> {

            DigitalAccountsScreen(
                accounts =
                    digitalAccounts,

                onBackClick = {
                    onBackToVault()
                },

                onAddClick = {

                    selectedAccount =
                        null

                    isEditing =
                        false

                    currentDestination =
                        DigitalAccountsDestination.FORM
                },

                onAccountClick = { account ->

                    selectedAccount =
                        account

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

                DigitalAccountDetailScreen(
                    account = account,

                    onBackClick = {

                        selectedAccount =
                            null

                        currentDestination =
                            DigitalAccountsDestination.LIST
                    },

                    onEditClick = {

                        isEditing =
                            true

                        currentDestination =
                            DigitalAccountsDestination.FORM
                    },

                    onDeleteClick = {

                        digitalAccounts.removeAll {

                            it.id ==
                                    account.id
                        }


                        selectedAccount =
                            null

                        isEditing =
                            false

                        currentDestination =
                            DigitalAccountsDestination.LIST
                    }
                )

            } else {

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


            DigitalAccountFormScreen(
                existingAccount =
                    accountBeingEdited,

                onBackClick = {

                    if (
                        isEditing &&
                        selectedAccount != null
                    ) {

                        currentDestination =
                            DigitalAccountsDestination.DETAIL

                    } else {

                        selectedAccount =
                            null

                        currentDestination =
                            DigitalAccountsDestination.LIST
                    }
                },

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
                            selectedAccount!!


                        val updatedAccount =
                            oldAccount.copy(
                                title = title,
                                platform = platform,
                                accountIdentifier = accountIdentifier,
                                recipient = recipient,
                                instructions = instructions
                            )


                        val index =
                            digitalAccounts.indexOfFirst {

                                it.id ==
                                        oldAccount.id
                            }


                        if (
                            index >= 0
                        ) {

                            digitalAccounts[index] =
                                updatedAccount
                        }


                        selectedAccount =
                            updatedAccount

                        isEditing =
                            false

                        currentDestination =
                            DigitalAccountsDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ HESAP
                        // =====================================

                        val newAccount =
                            DigitalAccountItem(
                                id =
                                    "digital_${System.currentTimeMillis()}",
                                title = title,
                                platform = platform,
                                accountIdentifier = accountIdentifier,
                                recipient = recipient,
                                instructions = instructions,
                                date =
                                    getCurrentDigitalAccountDate()
                            )


                        digitalAccounts.add(
                            0,
                            newAccount
                        )


                        selectedAccount =
                            null

                        isEditing =
                            false

                        currentDestination =
                            DigitalAccountsDestination.LIST
                    }
                }
            )
        }
    }
}


private fun getCurrentDigitalAccountDate(): String {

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
private fun DigitalAccountsCoordinatorPreview() {

    AfterLifeVaultTheme {

        DigitalAccountsCoordinator()
    }
}