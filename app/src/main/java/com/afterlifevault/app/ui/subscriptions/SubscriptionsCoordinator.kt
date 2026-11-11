package com.afterlifevault.app.ui.subscriptions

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


private enum class SubscriptionsDestination {
    LIST,
    DETAIL,
    FORM
}


@Composable
fun SubscriptionsCoordinator(
    onBackToVault: () -> Unit = {}
) {

    var currentDestination by remember {
        mutableStateOf(
            SubscriptionsDestination.LIST
        )
    }


    var selectedSubscription by remember {
        mutableStateOf<SubscriptionItem?>(
            null
        )
    }


    var isEditing by remember {
        mutableStateOf(false)
    }


    // =========================================================
    // DEMO VERİSİ
    // =========================================================

    val subscriptions = remember {

        mutableStateListOf(

            SubscriptionItem(
                id = "subscription_1",
                title = "Netflix Aboneliğim",
                service = "Netflix",
                subscriptionType = "Dijital Platform",
                accountIdentifier = "melike@example.com",
                recipient = "Ailem",
                billingInfo = "Aylık olarak yenilenmektedir.",
                instructions =
                    "Gerekli durumda abonelik hesabı kontrol edilmeli " +
                            "ve kullanılmayacaksa resmi hesap ayarları üzerinden iptal edilmelidir.",
                date = "25.10.2026"
            )
        )
    }


    when (
        currentDestination
    ) {

        // =====================================================
        // LİSTE
        // =====================================================

        SubscriptionsDestination.LIST -> {

            SubscriptionsScreen(
                subscriptions =
                    subscriptions,

                onBackClick = {
                    onBackToVault()
                },

                onAddClick = {

                    selectedSubscription =
                        null

                    isEditing =
                        false

                    currentDestination =
                        SubscriptionsDestination.FORM
                },

                onSubscriptionClick = { subscription ->

                    selectedSubscription =
                        subscription

                    currentDestination =
                        SubscriptionsDestination.DETAIL
                }
            )
        }


        // =====================================================
        // DETAY
        // =====================================================

        SubscriptionsDestination.DETAIL -> {

            val subscription =
                selectedSubscription


            if (
                subscription != null
            ) {

                SubscriptionDetailScreen(
                    subscription =
                        subscription,

                    onBackClick = {

                        selectedSubscription =
                            null

                        currentDestination =
                            SubscriptionsDestination.LIST
                    },

                    onEditClick = {

                        isEditing =
                            true

                        currentDestination =
                            SubscriptionsDestination.FORM
                    },

                    onDeleteClick = {

                        subscriptions.removeAll {

                            it.id ==
                                    subscription.id
                        }


                        selectedSubscription =
                            null

                        isEditing =
                            false

                        currentDestination =
                            SubscriptionsDestination.LIST
                    }
                )

            } else {

                currentDestination =
                    SubscriptionsDestination.LIST
            }
        }


        // =====================================================
        // FORM
        // =====================================================

        SubscriptionsDestination.FORM -> {

            val subscriptionBeingEdited =

                if (
                    isEditing
                ) {

                    selectedSubscription

                } else {

                    null
                }


            SubscriptionFormScreen(
                existingSubscription =
                    subscriptionBeingEdited,

                onBackClick = {

                    if (
                        isEditing &&
                        selectedSubscription != null
                    ) {

                        currentDestination =
                            SubscriptionsDestination.DETAIL

                    } else {

                        selectedSubscription =
                            null

                        currentDestination =
                            SubscriptionsDestination.LIST
                    }
                },

                onSaveClick = {
                        title,
                        service,
                        subscriptionType,
                        accountIdentifier,
                        recipient,
                        billingInfo,
                        instructions ->


                    // =========================================
                    // DÜZENLE
                    // =========================================

                    if (
                        isEditing &&
                        selectedSubscription != null
                    ) {

                        val oldSubscription =
                            selectedSubscription!!


                        val updatedSubscription =
                            oldSubscription.copy(
                                title = title,
                                service = service,
                                subscriptionType = subscriptionType,
                                accountIdentifier = accountIdentifier,
                                recipient = recipient,
                                billingInfo = billingInfo,
                                instructions = instructions
                            )


                        val index =
                            subscriptions.indexOfFirst {

                                it.id ==
                                        oldSubscription.id
                            }


                        if (
                            index >= 0
                        ) {

                            subscriptions[index] =
                                updatedSubscription
                        }


                        selectedSubscription =
                            updatedSubscription

                        isEditing =
                            false

                        currentDestination =
                            SubscriptionsDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ ABONELİK
                        // =====================================

                        val newSubscription =
                            SubscriptionItem(
                                id =
                                    "subscription_${System.currentTimeMillis()}",
                                title = title,
                                service = service,
                                subscriptionType = subscriptionType,
                                accountIdentifier = accountIdentifier,
                                recipient = recipient,
                                billingInfo = billingInfo,
                                instructions = instructions,
                                date =
                                    getCurrentSubscriptionDate()
                            )


                        subscriptions.add(
                            0,
                            newSubscription
                        )


                        selectedSubscription =
                            null

                        isEditing =
                            false

                        currentDestination =
                            SubscriptionsDestination.LIST
                    }
                }
            )
        }
    }
}


private fun getCurrentSubscriptionDate(): String {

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
private fun SubscriptionsCoordinatorPreview() {

    AfterLifeVaultTheme {

        SubscriptionsCoordinator()
    }
}