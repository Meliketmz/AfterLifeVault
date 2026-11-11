package com.afterlifevault.app.ui.lastwishes


data class LastWishItem(
    val id: String,
    val title: String,
    val recipient: String,
    val date: String,
    val category: String,
    val content: String
)