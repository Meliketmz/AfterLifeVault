package com.afterlifevault.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    userName: String = "Melike",

    // =========================================================
    // GERÇEK DASHBOARD VERİLERİ
    // =========================================================

    activityDaysUntilNextCheck: Int = 24,
    vaultItemCount: Int = 8,
    trustedContactCount: Int = 2,

    // =========================================================
    // AKTİFLİK KONTROLÜ
    // =========================================================

    onActivityControlClick: () -> Unit = {},
    onMarkActiveClick: () -> Unit = {},

    // =========================================================
    // DASHBOARD GEÇİŞLERİ
    // =========================================================

    onVaultClick: () -> Unit = {},
    onTrustedContactsClick: () -> Unit = {},
    onViewAllVaultItemsClick: () -> Unit = {},
    onVaultItemClick: (String) -> Unit = {},

    // =========================================================
    // ALT NAVİGASYON
    // =========================================================

    onHomeClick: () -> Unit = {},
    onAddVaultItemClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {

    val activityRemainingText =

        when {

            activityDaysUntilNextCheck <= 0 -> {

                "Bugün"
            }

            else -> {

                "$activityDaysUntilNextCheck gün sonra"
            }
        }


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
                        VaultSurface.copy(
                            alpha = 0.96f
                        )
                ) {

                    // =================================================
                    // ANA SAYFA
                    // =================================================

                    NavigationBarItem(
                        selected = true,

                        onClick =
                            onHomeClick,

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
                            navigationItemColors()
                    )


                    // =================================================
                    // KASAM
                    // =================================================

                    NavigationBarItem(
                        selected = false,

                        onClick =
                            onVaultClick,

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
                            navigationItemColors()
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

                        label =
                            null,

                        colors =
                            navigationItemColors(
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
                            navigationItemColors()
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
                            navigationItemColors()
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
                            top = 4.dp,
                            bottom = 4.dp
                        )
            ) {

                // =====================================================
                // KARŞILAMA
                // =====================================================

                Text(
                    text =
                        "İyi akşamlar,",

                    fontSize =
                        14.sp,

                    color =
                        Color.White.copy(
                            alpha = 0.72f
                        )
                )


                Text(
                    text =
                        userName,

                    fontSize =
                        23.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        Color.White
                )


                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )


                // =====================================================
                // KASA GÜVENLİĞİ / AKTİFLİK
                //
                // Kartın kendisine basılırsa Aktiflik Kontrolü
                // ekranına gidilir.
                // =====================================================

                Card(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable {

                                onActivityControlClick()
                            },

                    shape =
                        RoundedCornerShape(20.dp),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                VaultSurface.copy(
                                    alpha = 0.94f
                                )
                        )
                ) {

                    Column(
                        modifier =
                            Modifier.padding(15.dp)
                    ) {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Surface(
                                modifier =
                                    Modifier.size(44.dp),

                                shape =
                                    RoundedCornerShape(13.dp),

                                color =
                                    VaultPrimary.copy(
                                        alpha = 0.15f
                                    )
                            ) {

                                Box(
                                    modifier =
                                        Modifier.fillMaxSize(),

                                    contentAlignment =
                                        Alignment.Center
                                ) {

                                    Icon(
                                        imageVector =
                                            Icons.Default.Lock,

                                        contentDescription =
                                            null,

                                        tint =
                                            VaultPrimary,

                                        modifier =
                                            Modifier.size(24.dp)
                                    )
                                }
                            }


                            Spacer(
                                modifier =
                                    Modifier.width(12.dp)
                            )


                            Column {

                                Text(
                                    text =
                                        "Kasanız Güvende",

                                    fontSize =
                                        16.sp,

                                    fontWeight =
                                        FontWeight.Bold,

                                    color =
                                        Color.White
                                )


                                Spacer(
                                    modifier =
                                        Modifier.height(2.dp)
                                )


                                Text(
                                    text =
                                        "Sonraki aktiflik kontrolü",

                                    fontSize =
                                        12.sp,

                                    color =
                                        Color.White.copy(
                                            alpha = 0.65f
                                        )
                                )


                                // =====================================
                                // ARTIK SABİT "24 GÜN" DEĞİL
                                // =====================================

                                Text(
                                    text =
                                        activityRemainingText,

                                    fontSize =
                                        14.sp,

                                    fontWeight =
                                        FontWeight.Bold,

                                    color =
                                        VaultPrimary
                                )
                            }
                        }


                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )


                        // =============================================
                        // ŞİMDİ AKTİFİM
                        // =============================================

                        Button(
                            onClick = {

                                onMarkActiveClick()
                            },

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(46.dp),

                            shape =
                                RoundedCornerShape(13.dp),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        VaultPrimary,

                                    contentColor =
                                        VaultDarkBg
                                )
                        ) {

                            Text(
                                text =
                                    "ŞİMDİ AKTİFİM",

                                fontSize =
                                    14.sp,

                                fontWeight =
                                    FontWeight.Bold
                            )
                        }
                    }
                }


                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )


                // =====================================================
                // EMANET / VEKİL İSTATİSTİKLERİ
                //
                // Artık sabit 8 ve 2 değil.
                // =====================================================

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    StatCard(
                        value =
                            vaultItemCount.toString(),

                        title =
                            "Emanet",

                        modifier =
                            Modifier.weight(1f),

                        onClick =
                            onVaultClick
                    )


                    StatCard(
                        value =
                            trustedContactCount.toString(),

                        title =
                            "Vekil",

                        modifier =
                            Modifier.weight(1f),

                        onClick =
                            onTrustedContactsClick
                    )
                }


                Spacer(
                    modifier =
                        Modifier.height(7.dp)
                )


                // =====================================================
                // SON EMANETLER BAŞLIĞI
                // =====================================================

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(38.dp),

                    horizontalArrangement =
                        Arrangement.SpaceBetween,

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text =
                            "Son Emanetler",

                        fontSize =
                            17.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            Color.White
                    )


                    TextButton(
                        onClick =
                            onViewAllVaultItemsClick
                    ) {

                        Text(
                            text =
                                "Tümünü Gör",

                            fontSize =
                                12.sp,

                            fontWeight =
                                FontWeight.SemiBold,

                            color =
                                VaultPrimary
                        )
                    }
                }


                // =====================================================
                // SON EMANETLER
                // =====================================================

                RecentVaultSection(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(1f),

                    onVaultItemClick =
                        onVaultItemClick
                )
            }
        }
    }
}


// =============================================================
// EMANET / VEKİL SAYI KARTI
// =============================================================

@Composable
private fun StatCard(
    value: String,
    title: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Card(
        modifier =
            modifier
                .clickable {

                    onClick()
                },

        shape =
            RoundedCornerShape(16.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    VaultSurface.copy(
                        alpha = 0.94f
                    )
            )
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 12.dp,
                        vertical = 11.dp
                    ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text =
                    value,

                fontSize =
                    22.sp,

                fontWeight =
                    FontWeight.Bold,

                color =
                    VaultPrimary,

                textAlign =
                    TextAlign.Center
            )


            Spacer(
                modifier =
                    Modifier.height(1.dp)
            )


            Text(
                text =
                    title,

                fontSize =
                    12.sp,

                fontWeight =
                    FontWeight.Medium,

                color =
                    Color.White.copy(
                        alpha = 0.78f
                    ),

                textAlign =
                    TextAlign.Center
            )
        }
    }
}


// =============================================================
// SON EMANETLER
// =============================================================

@Composable
private fun RecentVaultSection(
    modifier: Modifier = Modifier,
    onVaultItemClick: (String) -> Unit
) {

    val recentVaultItems = remember {

        listOf(

            RecentVaultUiItem(
                id = "vault_1",
                title = "Anneme Mektup",
                type = "Özel Mesaj",
                date = "12.09.2026",
                shortLabel = "M",
                badgeColor = Color(0xFF8B5CF6)
            ),

            RecentVaultUiItem(
                id = "vault_2",
                title = "Tapu Belgesi",
                type = "Belge",
                date = "05.08.2026",
                shortLabel = "B",
                badgeColor = Color(0xFF3B82F6)
            ),

            RecentVaultUiItem(
                id = "vault_3",
                title = "Sosyal Medya Talimatları",
                type = "Dijital Hesap",
                date = "20.07.2026",
                shortLabel = "D",
                badgeColor = Color(0xFFB45CE2)
            ),

            RecentVaultUiItem(
                id = "vault_4",
                title = "Sigorta Poliçesi",
                type = "Sigorta",
                date = "14.07.2026",
                shortLabel = "S",
                badgeColor = Color(0xFF14B8A6)
            ),

            RecentVaultUiItem(
                id = "vault_5",
                title = "Acil Durum Notu",
                type = "Özel Not",
                date = "02.07.2026",
                shortLabel = "N",
                badgeColor = Color(0xFFF59E0B)
            ),

            RecentVaultUiItem(
                id = "vault_6",
                title = "Kripto Talimatı",
                type = "Finans",
                date = "27.06.2026",
                shortLabel = "K",
                badgeColor = Color(0xFF10B981)
            ),

            RecentVaultUiItem(
                id = "vault_7",
                title = "Abonelik Listesi",
                type = "Abonelik",
                date = "18.06.2026",
                shortLabel = "A",
                badgeColor = Color(0xFFEC4899)
            ),

            RecentVaultUiItem(
                id = "vault_8",
                title = "Özel Video Mesajı",
                type = "Video",
                date = "10.06.2026",
                shortLabel = "V",
                badgeColor = Color(0xFF6366F1)
            ),

            RecentVaultUiItem(
                id = "vault_9",
                title = "Avukat İletişim Bilgisi",
                type = "İletişim",
                date = "01.06.2026",
                shortLabel = "İ",
                badgeColor = Color(0xFF0EA5E9)
            ),

            RecentVaultUiItem(
                id = "vault_10",
                title = "Banka Talimatı",
                type = "Finans",
                date = "25.05.2026",
                shortLabel = "F",
                badgeColor = Color(0xFF22C55E)
            )
        )
            .take(10)
    }


    val listState =
        rememberLazyListState()


    val scrollProgress by remember {

        derivedStateOf {

            if (
                recentVaultItems.size <= 3
            ) {

                0f

            } else {

                val maxFirstIndex =

                    (
                            recentVaultItems.size -
                                    3
                            )
                        .coerceAtLeast(1)


                (
                        listState
                            .firstVisibleItemIndex
                            .toFloat() /
                                maxFirstIndex.toFloat()
                        )
                    .coerceIn(
                        0f,
                        1f
                    )
            }
        }
    }


    Box(
        modifier =
            modifier
    ) {

        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        end =
                            if (
                                recentVaultItems.size > 3
                            ) {
                                9.dp
                            } else {
                                0.dp
                            }
                    ),

            state =
                listState,

            userScrollEnabled =
                recentVaultItems.size > 3
        ) {

            items(
                items =
                    recentVaultItems,

                key = { item ->

                    item.id
                }
            ) { item ->

                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .fillParentMaxHeight(
                                1f / 3f
                            )
                            .padding(
                                bottom = 6.dp
                            )
                ) {

                    RecentVaultItem(
                        modifier =
                            Modifier.fillMaxSize(),

                        id =
                            item.id,

                        title =
                            item.title,

                        type =
                            item.type,

                        date =
                            item.date,

                        shortLabel =
                            item.shortLabel,

                        badgeColor =
                            item.badgeColor,

                        onClick =
                            onVaultItemClick
                    )
                }
            }
        }


        if (
            recentVaultItems.size > 3
        ) {

            Column(
                modifier =
                    Modifier
                        .align(
                            Alignment.CenterEnd
                        )
                        .width(3.dp)
                        .fillMaxHeight()
                        .clip(
                            RoundedCornerShape(
                                100.dp
                            )
                        )
                        .background(
                            Color.White.copy(
                                alpha = 0.10f
                            )
                        )
            ) {

                if (
                    scrollProgress > 0f
                ) {

                    Spacer(
                        modifier =
                            Modifier.weight(
                                scrollProgress
                            )
                    )
                }


                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(
                                RoundedCornerShape(
                                    100.dp
                                )
                            )
                            .background(
                                VaultPrimary.copy(
                                    alpha = 0.90f
                                )
                            )
                )


                if (
                    scrollProgress < 1f
                ) {

                    Spacer(
                        modifier =
                            Modifier.weight(
                                1f -
                                        scrollProgress
                            )
                    )
                }
            }
        }
    }
}


// =============================================================
// TEK SON EMANET
// =============================================================

@Composable
private fun RecentVaultItem(
    modifier: Modifier = Modifier,
    id: String,
    title: String,
    type: String,
    date: String,
    shortLabel: String,
    badgeColor: Color,
    onClick: (String) -> Unit
) {

    Card(
        modifier =
            modifier
                .clickable {

                    onClick(
                        id
                    )
                },

        shape =
            RoundedCornerShape(15.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    VaultSurface.copy(
                        alpha = 0.94f
                    )
            )
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = 13.dp,
                        vertical = 8.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Surface(
                modifier =
                    Modifier.size(42.dp),

                shape =
                    RoundedCornerShape(11.dp),

                color =
                    badgeColor.copy(
                        alpha = 0.20f
                    )
            ) {

                Box(
                    modifier =
                        Modifier.fillMaxSize(),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text =
                            shortLabel,

                        fontSize =
                            16.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            badgeColor
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.width(12.dp)
            )


            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(
                    text =
                        title,

                    fontSize =
                        14.sp,

                    fontWeight =
                        FontWeight.SemiBold,

                    color =
                        Color.White,

                    maxLines =
                        1
                )


                Spacer(
                    modifier =
                        Modifier.height(3.dp)
                )


                Text(
                    text =
                        "$type • $date",

                    fontSize =
                        11.sp,

                    color =
                        Color.White.copy(
                            alpha = 0.60f
                        ),

                    maxLines =
                        1
                )
            }


            Spacer(
                modifier =
                    Modifier.width(7.dp)
            )


            Text(
                text =
                    ">",

                fontSize =
                    20.sp,

                fontWeight =
                    FontWeight.Light,

                color =
                    Color.White.copy(
                        alpha = 0.45f
                    )
            )
        }
    }
}


// =============================================================
// SON EMANET UI MODELİ
// =============================================================

private data class RecentVaultUiItem(
    val id: String,
    val title: String,
    val type: String,
    val date: String,
    val shortLabel: String,
    val badgeColor: Color
)


// =============================================================
// ALT MENÜ RENKLERİ
// =============================================================

@Composable
private fun navigationItemColors(
    indicatorColor: Color =
        VaultPrimary.copy(
            alpha = 0.12f
        )
) = NavigationBarItemDefaults.colors(

    selectedIconColor =
        VaultPrimary,

    selectedTextColor =
        VaultPrimary,

    unselectedIconColor =
        Color.White.copy(
            alpha = 0.60f
        ),

    unselectedTextColor =
        Color.White.copy(
            alpha = 0.60f
        ),

    indicatorColor =
        indicatorColor
)


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun HomeScreenPreview() {

    AfterLifeVaultTheme {

        HomeScreen(

            activityDaysUntilNextCheck =
                24,

            vaultItemCount =
                22,

            trustedContactCount =
                2,

            onActivityControlClick =
                {},

            onMarkActiveClick =
                {},

            onVaultClick =
                {},

            onTrustedContactsClick =
                {},

            onViewAllVaultItemsClick =
                {},

            onVaultItemClick =
                {},

            onHomeClick =
                {},

            onAddVaultItemClick =
                {},

            onProfileClick =
                {}
        )
    }
}