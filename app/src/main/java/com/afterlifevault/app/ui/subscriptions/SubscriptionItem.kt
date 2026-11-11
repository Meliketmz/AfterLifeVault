package com.afterlifevault.app.ui.subscriptions


data class SubscriptionItem(
    val id: String,
    val title: String,
    val service: String,
    val subscriptionType: String,
    val accountIdentifier: String,
    val recipient: String,
    val billingInfo: String,
    val instructions: String,
    val date: String
)


object SubscriptionTypes {

    val items =
        listOf(
            "Dijital Platform",
            "Yazılım",
            "Telefon / İnternet",
            "Bulut Hizmeti",
            "Üyelik",
            "Diğer"
        )
}