package com.afterlifevault.app.ui.other


data class OtherItem(
    val id: String,
    val title: String,
    val itemType: String,
    val recipient: String,
    val instructions: String,
    val additionalNote: String,
    val date: String
)


object OtherItemTypes {

    val items =
        listOf(
            "Kişisel Not",
            "Özel Talimat",
            "Eşya / Varlık",
            "İletişim Bilgisi",
            "Hatıra",
            "Diğer"
        )
}