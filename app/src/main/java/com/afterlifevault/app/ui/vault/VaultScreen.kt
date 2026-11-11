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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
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
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


// =============================================================
// KASAM KATEGORİ SAYILARI
//
// Ekranda artık hiçbir kategori sayısı sabit yazılmayacak.
// VaultCoordinator gerçek sayıları buraya gönderecek.
// =============================================================

data class VaultCategoryCounts(
    val lastWishes: Int = 0,
    val messages: Int = 0,
    val media: Int = 0,
    val documents: Int = 0,
    val financial: Int = 0,
    val digitalAccounts: Int = 0,
    val subscriptions: Int = 0,
    val insurance: Int = 0,
    val other: Int = 0
)


@Composable
fun VaultScreen(
    modifier: Modifier = Modifier,

    categoryCounts: VaultCategoryCounts =
        VaultCategoryCounts(),

    onHomeClick: () -> Unit = {},
    onVaultClick: () -> Unit = {},
    onAddVaultItemClick: () -> Unit = {},
    onTrustedContactsClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},

    onModuleClick: (String) -> Unit = {}
) {

    val navigationColors =
        NavigationBarItemDefaults.colors(
            selectedIconColor = VaultPrimary,
            selectedTextColor = VaultPrimary,
            unselectedIconColor =
                Color.White.copy(alpha = 0.60f),
            unselectedTextColor =
                Color.White.copy(alpha = 0.60f),
            indicatorColor =
                VaultPrimary.copy(alpha = 0.12f)
        )


    AppBackground(
        modifier = modifier
    ) {

        Scaffold(
            modifier =
                Modifier.fillMaxSize(),

            containerColor =
                Color.Transparent,

            bottomBar = {

                NavigationBar(
                    containerColor =
                        VaultSurface.copy(alpha = 0.96f)
                ) {

                    // =================================================
                    // ANA SAYFA
                    // =================================================

                    NavigationBarItem(
                        selected = false,
                        onClick = onHomeClick,

                        icon = {

                            Icon(
                                imageVector =
                                    Icons.Default.Home,

                                contentDescription =
                                    "Ana Sayfa"
                            )
                        },

                        label = {

                            Text(
                                text =
                                    "Ana Sayfa",

                                fontSize =
                                    10.sp
                            )
                        },

                        colors =
                            navigationColors
                    )


                    // =================================================
                    // KASAM
                    // =================================================

                    NavigationBarItem(
                        selected = true,
                        onClick = onVaultClick,

                        icon = {

                            Icon(
                                imageVector =
                                    Icons.Default.Lock,

                                contentDescription =
                                    "Kasam"
                            )
                        },

                        label = {

                            Text(
                                text =
                                    "Kasam",

                                fontSize =
                                    10.sp
                            )
                        },

                        colors =
                            navigationColors
                    )


                    // =================================================
                    // YENİ EMANET
                    // =================================================

                    NavigationBarItem(
                        selected = false,
                        onClick =
                            onAddVaultItemClick,

                        icon = {

                            Surface(
                                modifier =
                                    Modifier.size(46.dp),

                                shape =
                                    CircleShape,

                                color =
                                    VaultPrimary
                            ) {

                                Box(
                                    modifier =
                                        Modifier.fillMaxSize(),

                                    contentAlignment =
                                        Alignment.Center
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Add,

                                        contentDescription =
                                            "Yeni Emanet",

                                        tint =
                                            VaultDarkBg,

                                        modifier =
                                            Modifier.size(27.dp)
                                    )
                                }
                            }
                        },

                        label = null,

                        colors =
                            NavigationBarItemDefaults.colors(
                                selectedIconColor =
                                    VaultPrimary,

                                unselectedIconColor =
                                    VaultPrimary,

                                indicatorColor =
                                    Color.Transparent
                            )
                    )


                    // =================================================
                    // VEKİLLER
                    // =================================================

                    NavigationBarItem(
                        selected = false,
                        onClick =
                            onTrustedContactsClick,

                        icon = {

                            Icon(
                                imageVector =
                                    Icons.Default.Person,

                                contentDescription =
                                    "Vekiller"
                            )
                        },

                        label = {

                            Text(
                                text =
                                    "Vekiller",

                                fontSize =
                                    10.sp
                            )
                        },

                        colors =
                            navigationColors
                    )


                    // =================================================
                    // PROFİL
                    // =================================================

                    NavigationBarItem(
                        selected = false,
                        onClick =
                            onProfileClick,

                        icon = {

                            Icon(
                                imageVector =
                                    Icons.Default.AccountCircle,

                                contentDescription =
                                    "Profil"
                            )
                        },

                        label = {

                            Text(
                                text =
                                    "Profil",

                                fontSize =
                                    10.sp
                            )
                        },

                        colors =
                            navigationColors
                    )
                }
            }

        ) { innerPadding ->

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(
                            start = 16.dp,
                            end = 16.dp,
                            top = 14.dp,
                            bottom = 10.dp
                        )
            ) {

                // =====================================================
                // BAŞLIK
                // =====================================================

                Text(
                    text =
                        "Kasam",

                    fontSize =
                        24.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        Color.White
                )


                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )


                Text(
                    text =
                        "Dijital emanetlerinizi güvenle saklayın.",

                    fontSize =
                        13.sp,

                    color =
                        Color.White.copy(alpha = 0.65f)
                )


                Spacer(
                    modifier =
                        Modifier.height(16.dp)
                )


                // =====================================================
                // 1. SATIR
                // =====================================================

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),

                    horizontalArrangement =
                        Arrangement.spacedBy(9.dp)
                ) {

                    VaultModuleCard(
                        modifier =
                            Modifier.weight(1f),

                        symbol =
                            "S",

                        title =
                            "Son İstekler",

                        count =
                            categoryCounts.lastWishes,

                        cardColor =
                            Color(0xFF513982),

                        symbolColor =
                            Color(0xFF8661C5),

                        onClick = {

                            onModuleClick(
                                "last_wishes"
                            )
                        }
                    )


                    VaultModuleCard(
                        modifier =
                            Modifier.weight(1f),

                        symbol =
                            "M",

                        title =
                            "Mesajlar",

                        count =
                            categoryCounts.messages,

                        cardColor =
                            Color(0xFF793653),

                        symbolColor =
                            Color(0xFFAD4D76),

                        onClick = {

                            onModuleClick(
                                "messages"
                            )
                        }
                    )


                    VaultModuleCard(
                        modifier =
                            Modifier.weight(1f),

                        symbol =
                            "F/V",

                        title =
                            "Fotoğraf / Video",

                        count =
                            categoryCounts.media,

                        cardColor =
                            Color(0xFF57418E),

                        symbolColor =
                            Color(0xFF7961B9),

                        onClick = {

                            onModuleClick(
                                "media"
                            )
                        }
                    )
                }


                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )


                // =====================================================
                // 2. SATIR
                // =====================================================

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),

                    horizontalArrangement =
                        Arrangement.spacedBy(9.dp)
                ) {

                    VaultModuleCard(
                        modifier =
                            Modifier.weight(1f),

                        symbol =
                            "B",

                        title =
                            "Belgeler",

                        count =
                            categoryCounts.documents,

                        cardColor =
                            Color(0xFF164A78),

                        symbolColor =
                            Color(0xFF2569A6),

                        onClick = {

                            onModuleClick(
                                "documents"
                            )
                        }
                    )


                    VaultModuleCard(
                        modifier =
                            Modifier.weight(1f),

                        symbol =
                            "F",

                        title =
                            "Finansal Bilgiler",

                        count =
                            categoryCounts.financial,

                        cardColor =
                            Color(0xFF12614D),

                        symbolColor =
                            Color(0xFF218D72),

                        onClick = {

                            onModuleClick(
                                "financial"
                            )
                        }
                    )


                    VaultModuleCard(
                        modifier =
                            Modifier.weight(1f),

                        symbol =
                            "D",

                        title =
                            "Dijital Hesaplar",

                        count =
                            categoryCounts.digitalAccounts,

                        cardColor =
                            Color(0xFF7A4A1F),

                        symbolColor =
                            Color(0xFFA96B2D),

                        onClick = {

                            onModuleClick(
                                "digital_accounts"
                            )
                        }
                    )
                }


                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )


                // =====================================================
                // 3. SATIR
                // =====================================================

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),

                    horizontalArrangement =
                        Arrangement.spacedBy(9.dp)
                ) {

                    VaultModuleCard(
                        modifier =
                            Modifier.weight(1f),

                        symbol =
                            "A",

                        title =
                            "Abonelikler",

                        count =
                            categoryCounts.subscriptions,

                        cardColor =
                            Color(0xFF4A4080),

                        symbolColor =
                            Color(0xFF695CB0),

                        onClick = {

                            onModuleClick(
                                "subscriptions"
                            )
                        }
                    )


                    VaultModuleCard(
                        modifier =
                            Modifier.weight(1f),

                        symbol =
                            "S",

                        title =
                            "Sigorta",

                        count =
                            categoryCounts.insurance,

                        cardColor =
                            Color(0xFF0F6670),

                        symbolColor =
                            Color(0xFF15909D),

                        onClick = {

                            onModuleClick(
                                "insurance"
                            )
                        }
                    )


                    VaultModuleCard(
                        modifier =
                            Modifier.weight(1f),

                        symbol =
                            "D",

                        title =
                            "Diğer",

                        count =
                            categoryCounts.other,

                        cardColor =
                            Color(0xFF29455F),

                        symbolColor =
                            Color(0xFF3E6486),

                        onClick = {

                            onModuleClick(
                                "other"
                            )
                        }
                    )
                }
            }
        }
    }
}


// =============================================================
// TEK KATEGORİ KARTI
// =============================================================

@Composable
private fun VaultModuleCard(
    modifier: Modifier = Modifier,
    symbol: String,
    title: String,
    count: Int,
    cardColor: Color,
    symbolColor: Color,
    onClick: () -> Unit
) {

    Card(
        modifier =
            modifier
                .fillMaxSize()
                .clickable(
                    onClick =
                        onClick
                ),

        shape =
            RoundedCornerShape(18.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    cardColor.copy(alpha = 0.88f)
            )
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(11.dp),

            verticalArrangement =
                Arrangement.SpaceBetween
        ) {

            Surface(
                modifier =
                    Modifier.size(36.dp),

                shape =
                    RoundedCornerShape(10.dp),

                color =
                    symbolColor
            ) {

                Box(
                    modifier =
                        Modifier.fillMaxSize(),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text =
                            symbol,

                        fontSize =
                            if (
                                symbol == "F/V"
                            ) {
                                9.sp
                            } else {
                                14.sp
                            },

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            Color.White
                    )
                }
            }


            Column {

                Text(
                    text =
                        title,

                    fontSize =
                        12.sp,

                    fontWeight =
                        FontWeight.SemiBold,

                    color =
                        Color.White,

                    maxLines =
                        2
                )


                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )


                Text(
                    text =
                        "$count emanet",

                    fontSize =
                        10.sp,

                    color =
                        Color.White.copy(alpha = 0.68f)
                )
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
private fun VaultScreenPreview() {

    AfterLifeVaultTheme {

        VaultScreen(

            categoryCounts =
                VaultCategoryCounts(
                    lastWishes = 2,
                    messages = 4,
                    media = 2,
                    documents = 4,
                    financial = 2,
                    digitalAccounts = 3,
                    subscriptions = 1,
                    insurance = 2,
                    other = 2
                ),

            onHomeClick = {},

            onVaultClick = {},

            onAddVaultItemClick = {},

            onTrustedContactsClick = {},

            onProfileClick = {},

            onModuleClick = {}
        )
    }
}