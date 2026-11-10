package com.afterlifevault.app.ui.lastwishes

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


@Composable
fun LastWishesScreen(
    lastWishes: List<LastWishItem>,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onLastWishClick: (String) -> Unit = {},
    onCreateLastWishClick: () -> Unit = {}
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

            // =================================================
            // ÜST BAR
            // =================================================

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
                        text = "Son İstekler",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Önemli istek ve kişisel talimatlarınızı yönetin.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.62f)
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // =================================================
            // YENİ SON İSTEK
            // =================================================

            Button(
                onClick = onCreateLastWishClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VaultPrimary,
                    contentColor = VaultDarkBg
                )
            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )


                Spacer(
                    modifier = Modifier.width(7.dp)
                )


                Text(
                    text = "Yeni Son İstek Oluştur",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // =================================================
            // BAŞLIK / SAYI
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Kayıtlı Son İstekler",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )


                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = Color(0xFF8661C5).copy(alpha = 0.20f)
                ) {

                    Text(
                        text = "${lastWishes.size} emanet",
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 5.dp
                        ),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFC3A8FF)
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(10.dp)
            )


            // =================================================
            // LİSTE
            // =================================================

            if (lastWishes.isEmpty()) {

                EmptyLastWishesContent(
                    modifier = Modifier.weight(1f)
                )

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    items(
                        items = lastWishes,
                        key = { lastWish ->
                            lastWish.id
                        }
                    ) { lastWish ->

                        LastWishCard(
                            lastWish = lastWish,

                            onClick = {
                                onLastWishClick(
                                    lastWish.id
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}


// =============================================================
// SON İSTEK KARTI
// =============================================================

@Composable
private fun LastWishCard(
    lastWish: LastWishItem,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            ),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                VaultSurface.copy(alpha = 0.93f)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Surface(
                modifier = Modifier.size(46.dp),
                shape = RoundedCornerShape(13.dp),
                color =
                    Color(0xFF8661C5)
                        .copy(alpha = 0.25f)
            ) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "S",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC3A8FF)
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
                    text = lastWish.title,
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
                    text = "Alıcı: ${lastWish.recipient}",
                    fontSize = 11.sp,
                    color = VaultPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )


                Spacer(
                    modifier = Modifier.height(5.dp)
                )


                Text(
                    text = lastWish.content,
                    fontSize = 11.sp,
                    color =
                        Color.White.copy(alpha = 0.62f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )


                Spacer(
                    modifier = Modifier.height(7.dp)
                )


                Text(
                    text = lastWish.date,
                    fontSize = 10.sp,
                    color =
                        Color.White.copy(alpha = 0.42f)
                )
            }


            Spacer(
                modifier = Modifier.width(7.dp)
            )


            Text(
                text = ">",
                fontSize = 20.sp,
                fontWeight = FontWeight.Light,
                color =
                    Color.White.copy(alpha = 0.45f)
            )
        }
    }
}


// =============================================================
// BOŞ LİSTE
// =============================================================

@Composable
private fun EmptyLastWishesContent(
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = "Henüz son istek yok",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )


            Spacer(
                modifier = Modifier.height(6.dp)
            )


            Text(
                text =
                    "Yeni Son İstek Oluştur butonunu kullanarak " +
                            "ilk kaydınızı ekleyebilirsiniz.",
                fontSize = 12.sp,
                color =
                    Color.White.copy(alpha = 0.55f)
            )
        }
    }
}


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun LastWishesScreenPreview() {

    AfterLifeVaultTheme {

        LastWishesScreen(
            lastWishes = listOf(

                LastWishItem(
                    id = "last_wish_1",
                    title = "Aileme Son İsteklerim",
                    recipient = "Ailem",
                    date = "18.10.2026",
                    category = "Son İstek",
                    content =
                        "Ailem için bırakmak istediğim bazı önemli isteklerim var."
                )
            )
        )
    }
}