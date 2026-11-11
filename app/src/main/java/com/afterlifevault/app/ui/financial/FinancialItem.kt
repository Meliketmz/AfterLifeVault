package com.afterlifevault.app.ui.financial


data class FinancialItem(
    val id: String,
    val title: String,
    val financialType: String,
    val institution: String,
    val accountInfo: String,
    val recipient: String,
    val instructions: String,
    val date: String
)


object FinancialTypes {

    val items =
        listOf(
            "Banka Hesabı",
            "Yatırım",
            "Borç / Kredi",
            "Kasa / Varlık",
            "Diğer"
        )
}