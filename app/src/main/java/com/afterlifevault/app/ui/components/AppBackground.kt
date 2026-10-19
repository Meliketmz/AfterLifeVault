package com.afterlifevault.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.afterlifevault.app.R

@Composable
fun AppBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier.fillMaxSize()
    ) {

        // Uygulamanın ortak gece ormanı arka planı
        Image(
            painter = painterResource(
                id = R.drawable.afterlife_forest_background
            ),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Yazıların ve kartların daha rahat okunması için
        // görselin üzerine koyu bir katman eklenir.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Color(0xB8001020)
                )
        )

        // Ekranın kendi içeriği bu katmanın üzerinde gösterilir.
        content()
    }
}