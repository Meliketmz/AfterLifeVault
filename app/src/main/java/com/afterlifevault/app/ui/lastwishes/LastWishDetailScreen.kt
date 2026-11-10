package com.afterlifevault.app.ui.lastwishes

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


@Composable
fun LastWishDetailScreen(
    lastWish: LastWishItem,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onEditClick: (String) -> Unit = {},
    onDeleteClick: (String) -> Unit = {}
) {

    var showDeleteDialog by remember(lastWish.id) {
        mutableStateOf(false)
    }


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
                        text = "Son İstek Detayı",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Kasanızdaki kayıtlı kişisel talimat",
                        fontSize = 12.sp,
                        color =
                            Color.White.copy(alpha = 0.62f)
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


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
                        .padding(18.dp)
                        .verticalScroll(
                            rememberScrollState()
                        )
                ) {

                    Text(
                        text = lastWish.title,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )


                    Spacer(
                        modifier = Modifier.height(14.dp)
                    )


                    LastWishInformationRow(
                        label = "Alıcı",
                        value = lastWish.recipient
                    )


                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )


                    LastWishInformationRow(
                        label = "Tür",
                        value = lastWish.category
                    )


                    Spacer(
                        modifier = Modifier.height(10.dp)
                    )


                    LastWishInformationRow(
                        label = "Oluşturulma Tarihi",
                        value = lastWish.date
                    )


                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )


                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp),
                        color =
                            Color.White.copy(alpha = 0.10f)
                    ) {}


                    Spacer(
                        modifier = Modifier.height(20.dp)
                    )


                    Text(
                        text = "Son İstek / Talimat",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFC3A8FF)
                    )


                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )


                    Text(
                        text = lastWish.content,
                        fontSize = 14.sp,
                        lineHeight = 22.sp,
                        color =
                            Color.White.copy(alpha = 0.88f)
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(12.dp)
            )


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                OutlinedButton(
                    onClick = {
                        showDeleteDialog = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {

                    Text(
                        text = "Sil",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFFF6B6B)
                    )
                }


                Button(
                    onClick = {
                        onEditClick(lastWish.id)
                    },
                    modifier = Modifier
                        .weight(1.5f)
                        .height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VaultPrimary,
                        contentColor = VaultDarkBg
                    )
                ) {

                    Text(
                        text = "Son İsteği Düzenle",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }


        // =====================================================
        // SİLME ONAYI
        // =====================================================

        if (showDeleteDialog) {

            AlertDialog(
                onDismissRequest = {
                    showDeleteDialog = false
                },

                shape = RoundedCornerShape(20.dp),

                containerColor = VaultSurface,

                title = {

                    Text(
                        text = "Son İstek Silinsin mi?",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },

                text = {

                    Column {

                        Text(
                            text =
                                "\"${lastWish.title}\" kaydını silmek " +
                                        "istediğinizden emin misiniz?",
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            color =
                                Color.White.copy(alpha = 0.82f)
                        )


                        Spacer(
                            modifier = Modifier.height(10.dp)
                        )


                        Text(
                            text = "Bu işlem geri alınamaz.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFF8A8A)
                        )
                    }
                },

                dismissButton = {

                    TextButton(
                        onClick = {
                            showDeleteDialog = false
                        }
                    ) {

                        Text(
                            text = "Vazgeç",
                            color =
                                Color.White.copy(alpha = 0.75f)
                        )
                    }
                },

                confirmButton = {

                    Button(
                        onClick = {

                            showDeleteDialog = false

                            onDeleteClick(
                                lastWish.id
                            )
                        },
                        shape = RoundedCornerShape(11.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor =
                                Color(0xFFD94B4B),
                            contentColor = Color.White
                        )
                    ) {

                        Text(
                            text = "Sil",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            )
        }
    }
}


// =============================================================
// BİLGİ SATIRI
// =============================================================

@Composable
private fun LastWishInformationRow(
    label: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            text = "$label:",
            modifier = Modifier.width(120.dp),
            fontSize = 12.sp,
            color =
                Color.White.copy(alpha = 0.55f)
        )


        Text(
            text = value,
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color =
                if (label == "Alıcı") {
                    VaultPrimary
                } else {
                    Color.White.copy(alpha = 0.84f)
                }
        )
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
private fun LastWishDetailScreenPreview() {

    AfterLifeVaultTheme {

        LastWishDetailScreen(
            lastWish = LastWishItem(
                id = "last_wish_1",
                title = "Aileme Son İsteklerim",
                recipient = "Ailem",
                date = "18.10.2026",
                category = "Son İstek",
                content =
                    "Ailem için bırakmak istediğim bazı önemli isteklerim var."
            )
        )
    }
}