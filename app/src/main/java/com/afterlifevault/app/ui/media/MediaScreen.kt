package com.afterlifevault.app.ui.media

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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


private val MediaPurple =
    Color(0xFF7961B9)


@Composable
fun MediaScreen(
    mediaItems: List<MediaItem>,
    onBackClick: () -> Unit = {},
    onAddMediaClick: () -> Unit = {},
    onMediaClick: (MediaItem) -> Unit = {}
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
            // ÜST BAR
            // =================================================

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                IconButton(
                    onClick =
                        onBackClick
                ) {

                    Icon(
                        imageVector =
                            Icons.AutoMirrored
                                .Filled
                                .ArrowBack,
                        contentDescription =
                            "Kasaya Dön",
                        tint =
                            VaultPrimary
                    )
                }


                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text =
                            "Fotoğraf / Video",
                        fontSize =
                            24.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            Color.White
                    )


                    Text(
                        text =
                            "Özel fotoğraf ve videolarınızı dijital emanet olarak saklayın.",
                        fontSize =
                            13.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.65f
                            )
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(18.dp)
            )


            // =================================================
            // SAYI + EKLE
            // =================================================

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text =
                        "${mediaItems.size} emanet",
                    fontSize =
                        14.sp,
                    fontWeight =
                        FontWeight.SemiBold,
                    color =
                        Color.White.copy(
                            alpha = 0.80f
                        )
                )


                Button(
                    onClick =
                        onAddMediaClick,
                    shape =
                        RoundedCornerShape(
                            12.dp
                        ),
                    colors =
                        ButtonDefaults
                            .buttonColors(
                                containerColor =
                                    VaultPrimary,
                                contentColor =
                                    VaultDarkBg
                            )
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Add,
                        contentDescription =
                            null
                    )


                    Text(
                        text =
                            "Yeni Medya",
                        modifier =
                            Modifier.padding(
                                start = 6.dp
                            ),
                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )


            // =================================================
            // LİSTE
            // =================================================

            if (
                mediaItems.isEmpty()
            ) {

                Surface(
                    modifier =
                        Modifier.fillMaxWidth(),
                    shape =
                        RoundedCornerShape(
                            18.dp
                        ),
                    color =
                        VaultSurface.copy(
                            alpha = 0.90f
                        )
                ) {

                    Column(
                        modifier =
                            Modifier.padding(
                                20.dp
                            )
                    ) {

                        Text(
                            text =
                                "Henüz medya emaneti yok",
                            fontSize =
                                16.sp,
                            fontWeight =
                                FontWeight.Bold,
                            color =
                                Color.White
                        )


                        Spacer(
                            modifier =
                                Modifier.height(
                                    6.dp
                                )
                        )


                        Text(
                            text =
                                "Yeni Medya butonuyla ilk fotoğraf veya videonuzu ekleyebilirsiniz.",
                            fontSize =
                                13.sp,
                            color =
                                Color.White.copy(
                                    alpha = 0.60f
                                )
                        )
                    }
                }

            } else {

                LazyColumn(
                    modifier =
                        Modifier.fillMaxSize(),
                    verticalArrangement =
                        Arrangement.spacedBy(
                            10.dp
                        )
                ) {

                    items(
                        items =
                            mediaItems,
                        key = {
                            it.id
                        }
                    ) { mediaItem ->

                        MediaCard(
                            mediaItem =
                                mediaItem,
                            onClick = {
                                onMediaClick(
                                    mediaItem
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}


@Composable
private fun MediaCard(
    mediaItem: MediaItem,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick
            ),
        shape =
            RoundedCornerShape(
                18.dp
            ),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    VaultSurface.copy(
                        alpha = 0.90f
                    )
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Surface(
                modifier =
                    Modifier.size(
                        48.dp
                    ),
                shape =
                    RoundedCornerShape(
                        13.dp
                    ),
                color =
                    MediaPurple.copy(
                        alpha = 0.25f
                    )
            ) {

                Column(
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.Center
                ) {

                    val hasVideo = mediaItem.attachments.any { MediaFileRules.isVideo(it.mimeType) }
                    Icon(
                        if (hasVideo) Icons.Default.Videocam else Icons.Default.Photo,
                        contentDescription = if (hasVideo) "Video" else "Fotoğraf",
                        tint = Color(0xFFCAB8FF),
                    )
                }
            }


            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = 14.dp
                    )
            ) {

                Text(
                    text =
                        mediaItem.title,
                    fontSize =
                        16.sp,
                    fontWeight =
                        FontWeight.Bold,
                    color =
                        Color.White,
                    maxLines =
                        1,
                    overflow =
                        TextOverflow.Ellipsis
                )


                Spacer(
                    modifier =
                        Modifier.height(5.dp)
                )


                if (
                    mediaItem.description
                        .isNotBlank()
                ) {

                    Text(
                        text =
                            mediaItem.description,
                        fontSize =
                            13.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.72f
                            ),
                        maxLines =
                            2,
                        overflow =
                            TextOverflow.Ellipsis
                    )


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )
                }


                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text =
                            "Alıcı: ${mediaItem.recipient}",
                        fontSize =
                            11.sp,
                        color =
                            VaultPrimary
                    )


                    Text(
                        text =
                            mediaItem.date,
                        fontSize =
                            11.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.50f
                            )
                    )
                }


                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )


                Text(
                    text =
                        "${mediaItem.attachments.size} medya dosyası",
                    fontSize =
                        11.sp,
                    color =
                        MediaPurple
                )
            }
        }
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun MediaScreenPreview() {

    AfterLifeVaultTheme {

        MediaScreen(
            mediaItems =
                listOf(

                    MediaItem(
                        id =
                            "media_1",
                        title =
                            "Aile Fotoğrafları",
                        recipient =
                            "Elif Temiz",
                        description =
                            "Özel aile fotoğrafları.",
                        date =
                            "22.10.2026",
                        attachments =
                            listOf(

                                MediaAttachment(
                                    fileName =
                                        "aile.jpg",
                                    mimeType =
                                        "image/jpeg",
                                    sizeBytes =
                                        2L *
                                                1024L *
                                                1024L
                                )
                            )
                    )
                )
        )
    }
}