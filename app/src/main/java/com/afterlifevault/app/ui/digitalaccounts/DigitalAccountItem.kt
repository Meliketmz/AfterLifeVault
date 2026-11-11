package com.afterlifevault.app.ui.digitalaccounts


data class DigitalAccountItem(
    val id: String,
    val title: String,
    val platform: String,
    val accountIdentifier: String,
    val recipient: String,
    val instructions: String,
    val date: String
)


object DigitalAccountPlatforms {

    val items =
        listOf(
            "Google",
            "Instagram",
            "GitHub",
            "LinkedIn",
            "X / Twitter",
            "Facebook",
            "Apple",
            "Microsoft",
            "Diğer"
        )
}