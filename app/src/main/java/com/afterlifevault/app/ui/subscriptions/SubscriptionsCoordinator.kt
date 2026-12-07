package com.afterlifevault.app.ui.subscriptions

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
// ABONELİKLER EKRANLARI
// =============================================================

private enum class SubscriptionsDestination {

    LIST,

    DETAIL,

    FORM
}


// =============================================================
// ABONELİKLER COORDINATOR
// =============================================================

@Composable
fun SubscriptionsCoordinator(
    appState: AppState,
    onBackToVault: () -> Unit = {},
    startCreating: Boolean = false,
) {

    var currentDestination by remember {

        mutableStateOf(
            if (startCreating) SubscriptionsDestination.FORM else SubscriptionsDestination.LIST
        )
    }


    // =========================================================
    // SEÇİLEN ABONELİK ID
    // =========================================================

    var selectedSubscriptionId by remember {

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
    // SEÇİLEN ABONELİĞİN GÜNCEL HALİ
    // =========================================================

    val selectedSubscription =

        selectedSubscriptionId?.let { id ->

            appState.subscriptions
                .firstOrNull { subscription ->

                    subscription.id ==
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

        SubscriptionsDestination.LIST -> {

            val goBack: () -> Unit = {
                onBackToVault()
            }
            BackHandler(onBack = goBack)
            SubscriptionsScreen(

                subscriptions =
                    appState.subscriptions,


                onBackClick = goBack,


                onAddClick = {

                    selectedSubscriptionId =
                        null


                    isEditing =
                        false


                    currentDestination =
                        SubscriptionsDestination.FORM
                },


                onSubscriptionClick = { subscription ->

                    selectedSubscriptionId =
                        subscription.id


                    isEditing =
                        false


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

                val goBack: () -> Unit = {
                    selectedSubscriptionId =
                        null


                    isEditing =
                        false


                    currentDestination =
                        SubscriptionsDestination.LIST
                }
                BackHandler(onBack = goBack)
                SubscriptionDetailScreen(

                    subscription =
                        subscription,


                    onBackClick = goBack,


                    onEditClick = {

                        isEditing =
                            true


                        currentDestination =
                            SubscriptionsDestination.FORM
                    },


                    onDeleteClick = {

                        appState.removeSubscription(
                            subscription.id
                        )


                        selectedSubscriptionId =
                            null


                        isEditing =
                            false


                        currentDestination =
                            SubscriptionsDestination.LIST
                    }
                )

            } else {

                selectedSubscriptionId =
                    null


                isEditing =
                    false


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


            val goBack: () -> Unit = {
                if (
                    isEditing &&
                    selectedSubscription != null
                ) {

                    currentDestination =
                        SubscriptionsDestination.DETAIL

                } else {

                    selectedSubscriptionId =
                        null


                    isEditing =
                        false


                    currentDestination =
                        SubscriptionsDestination.LIST
                }
            }
            BackHandler(onBack = goBack)
            SubscriptionFormScreen(

                existingSubscription =
                    subscriptionBeingEdited,


                onBackClick = goBack,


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
                            selectedSubscription


                        val updatedSubscription =

                            oldSubscription.copy(

                                title =
                                    title,

                                service =
                                    service,

                                subscriptionType =
                                    subscriptionType,

                                accountIdentifier =
                                    accountIdentifier,

                                recipient =
                                    recipient,

                                billingInfo =
                                    billingInfo,

                                instructions =
                                    instructions
                            )


                        appState.upsertSubscription(
                            updatedSubscription
                        )


                        selectedSubscriptionId =
                            updatedSubscription.id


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

                                title =
                                    title,

                                service =
                                    service,

                                subscriptionType =
                                    subscriptionType,

                                accountIdentifier =
                                    accountIdentifier,

                                recipient =
                                    recipient,

                                billingInfo =
                                    billingInfo,

                                instructions =
                                    instructions,

                                date =
                                    getCurrentSubscriptionDate()
                            )


                        appState.upsertSubscription(
                            newSubscription
                        )


                        selectedSubscriptionId =
                            newSubscription.id


                        isEditing =
                            false


                        currentDestination =
                            SubscriptionsDestination.DETAIL
                    }
                }
            )
        }
    }
}


// =============================================================
// TARİH
// =============================================================

private fun getCurrentSubscriptionDate(): String {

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
    name = "Subscriptions Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun SubscriptionsCoordinatorPreview() {

    AfterLifeVaultTheme {

        val appState =
            rememberAppState()


        SubscriptionsCoordinator(

            appState =
                appState,

            onBackToVault = {}
        )
    }
}