package com.afterlifevault.app.ui.vault

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.components.VaultEmptyState
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


@Composable
fun AllVaultItemsScreen(
    modifier: Modifier = Modifier,
    items: List<VaultItemUiModel> = emptyList(),
    onBackClick: () -> Unit = {},
    onVaultItemClick: (String) -> Unit = {}
) {

    AppBackground(
        modifier = modifier
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 14.dp,
                    bottom = 14.dp
                )
        ) {

            // =====================================================
            // ÜST BAR
            // =====================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Surface(
                    modifier = Modifier.size(42.dp),
                    shape = CircleShape,
                    color = VaultSurface.copy(alpha = 0.92f)
                ) {

                    IconButton(
                        onClick = onBackClick
                    ) {

                        Text(
                            text = "‹",
                            fontSize = 31.sp,
                            color = Color.White
                        )
                    }
                }


                Spacer(
                    modifier = Modifier.width(12.dp)
                )


                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Tüm Emanetler",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Kasanızdaki tüm kayıtlı emanetler",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.62f)
                    )
                }


                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = VaultPrimary.copy(alpha = 0.16f)
                ) {

                    Text(
                        text = "${items.size}",
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 5.dp
                        ),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = VaultPrimary
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // =====================================================
            // TÜM EMANETLER LİSTESİ
            // =====================================================

            if (items.isEmpty()) {
                VaultEmptyState("Henüz emanet yok", "Yeni Emanet ile ilk kaydını oluşturabilirsin.")
            } else LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(
                    items = items,
                    key = {
                        it.id
                    }
                ) { item ->

                    VaultListCard(
                        item = item,
                        onClick = {
                            onVaultItemClick(item.id)
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun VaultListCard(
    item: VaultItemUiModel,
    onClick: () -> Unit
) {

    val badgeColor =
        badgeColorForType(item.type)


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                VaultSurface.copy(alpha = 0.94f)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 14.dp,
                    vertical = 15.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(13.dp),
                color = badgeColor.copy(alpha = 0.20f)
            ) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = item.shortLabel,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor
                    )
                }
            }


            Spacer(
                modifier = Modifier.width(13.dp)
            )


            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = item.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )


                Spacer(
                    modifier = Modifier.height(4.dp)
                )


                Text(
                    text = "${item.type} • ${item.date}",
                    fontSize = 11.sp,
                    color = VaultPrimary
                )


                Spacer(
                    modifier = Modifier.height(6.dp)
                )


                Text(
                    text = item.description,
                    fontSize = 11.sp,
                    color = Color.White.copy(alpha = 0.58f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }


            Spacer(
                modifier = Modifier.width(8.dp)
            )


            Text(
                text = ">",
                fontSize = 20.sp,
                fontWeight = FontWeight.Light,
                color = Color.White.copy(alpha = 0.45f)
            )
        }
    }
}


internal fun badgeColorForType(
    type: String
): Color {

    return when (type) {

        "Özel Mesaj" ->
            Color(0xFFB56AE6)

        "Belge" ->
            Color(0xFF4D8EEB)

        "Dijital Hesap" ->
            Color(0xFFC56AE6)

        "Sigorta" ->
            Color(0xFF45B8AD)

        "Özel Not" ->
            Color(0xFFE9A23B)

        "Finans" ->
            Color(0xFF49B982)

        "Abonelik" ->
            Color(0xFFE86AA6)

        "Video" ->
            Color(0xFF7D79EB)

        "İletişim" ->
            Color(0xFF4AAAE8)

        else ->
            VaultPrimary
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun AllVaultItemsScreenPreview() {

    AfterLifeVaultTheme {

        AllVaultItemsScreen()
    }
}