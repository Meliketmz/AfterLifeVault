package com.afterlifevault.app.ui.insurance


data class InsuranceItem(
    val id: String,
    val title: String,
    val company: String,
    val insuranceType: String,
    val policyNumber: String,
    val insuredPerson: String,
    val recipient: String,
    val validityInfo: String,
    val instructions: String,
    val date: String
)


object InsuranceTypes {

    val items =
        listOf(
            "Sağlık Sigortası",
            "Hayat Sigortası",
            "Araç Sigortası",
            "Konut Sigortası",
            "Seyahat Sigortası",
            "Bireysel Emeklilik",
            "Diğer"
        )
}