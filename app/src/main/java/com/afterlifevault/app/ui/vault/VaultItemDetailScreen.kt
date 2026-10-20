package com.afterlifevault.app.ui.vault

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


@Composable
fun VaultItemDetailScreen(
    item: VaultItemUiModel,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {}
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


                Column {

                    Text(
                        text = "Emanet Detayı",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Kasanızda güvenle saklanıyor",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.62f)
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // =====================================================
            // EMANET İÇERİĞİ
            // =====================================================

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        VaultSurface.copy(alpha = 0.94f)
                )
            ) {

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(
                            rememberScrollState()
                        )
                        .padding(18.dp)
                ) {

                    // -------------------------------------------------
                    // EMANET BAŞLIĞI
                    // -------------------------------------------------

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Surface(
                            modifier = Modifier.size(50.dp),
                            shape = RoundedCornerShape(14.dp),
                            color =
                                VaultPrimary.copy(alpha = 0.16f)
                        ) {

                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment =
                                    Alignment.Center
                            ) {

                                Text(
                                    text = item.shortLabel,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VaultPrimary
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
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )

                            Spacer(
                                modifier = Modifier.height(3.dp)
                            )

                            Text(
                                text = item.type,
                                fontSize = 12.sp,
                                fontWeight =
                                    FontWeight.SemiBold,
                                color = VaultPrimary
                            )
                        }
                    }


                    Spacer(
                        modifier = Modifier.height(22.dp)
                    )


                    DetailRow(
                        label = "Tür",
                        value = item.type
                    )


                    Spacer(
                        modifier = Modifier.height(11.dp)
                    )


                    DetailRow(
                        label = "Oluşturulma",
                        value = item.date
                    )


                    Spacer(
                        modifier = Modifier.height(11.dp)
                    )


                    DetailRow(
                        label = "Durum",
                        value = item.status
                    )


                    if (item.recipient != null) {

                        Spacer(
                            modifier = Modifier.height(11.dp)
                        )

                        DetailRow(
                            label = "Alıcı",
                            value = item.recipient
                        )
                    }


                    if (item.fileName != null) {

                        Spacer(
                            modifier = Modifier.height(11.dp)
                        )

                        DetailRow(
                            label = "Dosya",
                            value = item.fileName
                        )
                    }


                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )


                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp),
                        color =
                            Color.White.copy(alpha = 0.10f)
                    ) {
                    }


                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )


                    Text(
                        text = "Açıklama",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VaultPrimary
                    )


                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )


                    Text(
                        text = item.description,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = Color.White.copy(alpha = 0.78f)
                    )


                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )


                    Text(
                        text = "Emanet İçeriği",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VaultPrimary
                    )


                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )


                    Text(
                        text = item.content,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color = Color.White.copy(alpha = 0.90f)
                    )
                }
            }
        }
    }
}


@Composable
private fun DetailRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = "$label:",
            modifier = Modifier.width(115.dp),
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.50f)
        )


        Text(
            text = value,
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.88f)
        )
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun VaultItemDetailScreenPreview() {

    AfterLifeVaultTheme {

        VaultItemDetailScreen(
            item = demoVaultItems.first()
        )
    }
}