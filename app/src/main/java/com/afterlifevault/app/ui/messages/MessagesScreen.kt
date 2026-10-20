package com.afterlifevault.app.ui.messages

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
fun MessagesScreen(
    messages: List<MessageItem>,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onMessageClick: (String) -> Unit = {},
    onCreateMessageClick: () -> Unit = {}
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
                        text = "Mesajlar",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Sakladığınız özel mesajları yönetin.",
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.62f)
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // =====================================================
            // YENİ MESAJ
            // =====================================================

            Button(
                onClick = onCreateMessageClick,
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
                    text = "Yeni Mesaj Oluştur",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // =====================================================
            // BAŞLIK / MESAJ SAYISI
            // =====================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Kayıtlı Mesajlar",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )


                Surface(
                    shape = RoundedCornerShape(50.dp),
                    color = VaultPrimary.copy(alpha = 0.16f)
                ) {

                    Text(
                        text = "${messages.size} mesaj",
                        modifier = Modifier.padding(
                            horizontal = 11.dp,
                            vertical = 5.dp
                        ),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VaultPrimary
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(10.dp)
            )


            // =====================================================
            // MESAJ LİSTESİ
            // =====================================================

            if (messages.isEmpty()) {

                EmptyMessagesContent(
                    modifier = Modifier.weight(1f)
                )

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    items(
                        items = messages,
                        key = { message ->
                            message.id
                        }
                    ) { message ->

                        MessageCard(
                            message = message,

                            onClick = {
                                onMessageClick(
                                    message.id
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
// MESAJ KARTI
// =============================================================

@Composable
private fun MessageCard(
    message: MessageItem,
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
                    Color(0xFFAD4D76)
                        .copy(alpha = 0.25f)
            ) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {

                    Text(
                        text = "M",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF8DB7)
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
                    text = message.title,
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
                    text = "Alıcı: ${message.recipient}",
                    fontSize = 11.sp,
                    color = VaultPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )


                Spacer(
                    modifier = Modifier.height(5.dp)
                )


                Text(
                    text = message.content,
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
                    text = message.date,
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
private fun EmptyMessagesContent(
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = "Henüz mesaj yok",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )


            Spacer(
                modifier = Modifier.height(6.dp)
            )


            Text(
                text =
                    "Yeni Mesaj Oluştur butonunu kullanarak " +
                            "ilk mesajınızı ekleyebilirsiniz.",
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
private fun MessagesScreenPreview() {

    AfterLifeVaultTheme {

        MessagesScreen(
            messages = listOf(

                MessageItem(
                    id = "message_1",
                    title = "Anneme Mektup",
                    recipient = "Ayşe Şen",
                    date = "12.09.2026",
                    category = "Özel Mesaj",
                    content =
                        "Bu mesaj sana ulaştığında " +
                                "bilmeni istediğim bazı şeyler var..."
                ),

                MessageItem(
                    id = "message_2",
                    title = "Kardeşime Mesaj",
                    recipient = "Elif Temiz",
                    date = "02.09.2026",
                    category = "Özel Mesaj",
                    content =
                        "Her zaman yanında olduğumu " +
                                "bilmeni isterim..."
                )
            )
        )
    }
}