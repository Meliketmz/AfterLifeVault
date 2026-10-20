package com.afterlifevault.app.ui.documents

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


@Composable
fun DocumentsScreen(
    documents: List<DocumentItem>,
    onBackClick: () -> Unit = {},
    onAddDocumentClick: () -> Unit = {},
    onDocumentClick: (DocumentItem) -> Unit = {}
) {

    AppBackground {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 16.dp,
                    vertical = 14.dp
                )
        ) {

            // =================================================
            // ÜST BAŞLIK
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = onBackClick
                ) {

                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kasaya Dön",
                        tint = VaultPrimary
                    )
                }


                Column(
                    modifier = Modifier.weight(1f)
                ) {

                    Text(
                        text = "Belgeler",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Belge ve önemli kayıtlarınızı saklayın.",
                        fontSize = 13.sp,
                        color = Color.White.copy(
                            alpha = 0.65f
                        )
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(18.dp)
            )


            // =================================================
            // BELGE SAYISI + YENİ BELGE
            // =================================================

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text = "${documents.size} emanet",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White.copy(
                        alpha = 0.80f
                    )
                )


                Button(
                    onClick = onAddDocumentClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VaultPrimary,
                        contentColor = VaultDarkBg
                    )
                ) {

                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null
                    )

                    Text(
                        text = "Yeni Belge",
                        modifier = Modifier.padding(
                            start = 6.dp
                        ),
                        fontWeight = FontWeight.Bold
                    )
                }
            }


            Spacer(
                modifier = Modifier.height(14.dp)
            )


            // =================================================
            // BELGE LİSTESİ
            // =================================================

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                items(
                    items = documents,
                    key = { document ->
                        document.id
                    }
                ) { document ->

                    DocumentCard(
                        document = document,
                        onClick = {
                            onDocumentClick(document)
                        }
                    )
                }
            }
        }
    }
}


// =============================================================
// BELGE KARTI
// =============================================================

@Composable
private fun DocumentCard(
    document: DocumentItem,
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
                VaultSurface.copy(alpha = 0.90f)
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            // =================================================
            // BELGE İKONU
            // =================================================

            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor =
                        VaultPrimary.copy(alpha = 0.15f)
                )
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Description,
                    contentDescription = null,
                    tint = VaultPrimary,
                    modifier = Modifier.padding(12.dp)
                )
            }


            // =================================================
            // BELGE BİLGİLERİ
            // =================================================

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 14.dp)
            ) {

                Text(
                    text = document.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )


                Spacer(
                    modifier = Modifier.height(5.dp)
                )


                Text(
                    text = document.description,
                    fontSize = 13.sp,
                    color = Color.White.copy(
                        alpha = 0.72f
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )


                Spacer(
                    modifier = Modifier.height(8.dp)
                )


                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text =
                            "Alıcı: ${document.recipient}",
                        fontSize = 11.sp,
                        color = VaultPrimary
                    )


                    Text(
                        text = document.date,
                        fontSize = 11.sp,
                        color = Color.White.copy(
                            alpha = 0.50f
                        )
                    )
                }


                if (document.attachments.isNotEmpty()) {

                    Spacer(
                        modifier = Modifier.height(7.dp)
                    )


                    Text(
                        text =
                            "${document.attachments.size} dosya eki",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(
                            alpha = 0.65f
                        )
                    )
                }
            }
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
private fun DocumentsScreenPreview() {

    AfterLifeVaultTheme {

        DocumentsScreen(

            documents = listOf(

                DocumentItem(
                    id = "document_1",
                    title = "Ev Tapusu",
                    recipient = "Elif Temiz",
                    description =
                        "Beylikdüzü'ndeki eve ait tapu belgesi.",
                    date = "18.10.2026",
                    attachments = listOf(

                        DocumentAttachment(
                            fileName = "ev_tapusu.pdf",
                            mimeType =
                                "application/pdf",
                            sizeBytes =
                                3L * 1024L * 1024L
                        )
                    )
                ),

                DocumentItem(
                    id = "document_2",
                    title = "Araç Ruhsatı",
                    recipient = "Yetkili Alıcı",
                    description =
                        "Araca ait ruhsat belgesi ve açıklamalar.",
                    date = "11.10.2026"
                )
            )
        )
    }
}