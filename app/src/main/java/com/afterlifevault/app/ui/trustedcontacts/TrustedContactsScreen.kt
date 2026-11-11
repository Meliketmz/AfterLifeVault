package com.afterlifevault.app.ui.trustedcontacts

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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


private val VerifiedGreen =
    Color(0xFF45C49A)

private val PendingOrange =
    Color(0xFFF0A85A)


@Composable
fun TrustedContactsScreen(
    trustedContacts: List<TrustedContactItem>,
    onHomeClick: () -> Unit = {},
    onVaultClick: () -> Unit = {},
    onAddVaultItemClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onContactClick: (TrustedContactItem) -> Unit = {}
) {

    val navigationColors =
        NavigationBarItemDefaults.colors(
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
                VaultPrimary.copy(
                    alpha = 0.12f
                )
        )


    AppBackground {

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

                    NavigationBarItem(
                        selected = false,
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
                            navigationColors
                    )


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
                            navigationColors
                    )


                    NavigationBarItem(
                        selected = false,
                        onClick =
                            onAddVaultItemClick,
                        icon = {

                            Surface(
                                modifier =
                                    Modifier.size(
                                        46.dp
                                    ),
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
                                            Modifier.size(
                                                27.dp
                                            )
                                    )
                                }
                            }
                        },
                        label =
                            null,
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


                    NavigationBarItem(
                        selected = true,
                        onClick = {},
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        innerPadding
                    )
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 14.dp,
                        bottom = 10.dp
                    )
            ) {

                Text(
                    text =
                        "Vekiller",
                    fontSize =
                        24.sp,
                    fontWeight =
                        FontWeight.Bold,
                    color =
                        Color.White
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            4.dp
                        )
                )


                Text(
                    text =
                        "Güvenilir kişileri ve emanet erişim yetkilerini yönetin.",
                    fontSize =
                        13.sp,
                    color =
                        Color.White.copy(
                            alpha = 0.65f
                        )
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            18.dp
                        )
                )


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
                            "${trustedContacts.size} vekil",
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
                            onAddClick,
                        shape =
                            RoundedCornerShape(
                                12.dp
                            ),
                        colors =
                            ButtonDefaults.buttonColors(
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
                                "Yeni Vekil",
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
                        Modifier.height(
                            14.dp
                        )
                )


                Card(
                    modifier =
                        Modifier.fillMaxWidth(),
                    shape =
                        RoundedCornerShape(
                            16.dp
                        ),
                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                VaultPrimary.copy(
                                    alpha = 0.10f
                                )
                        )
                ) {

                    Text(
                        text =
                            "Her vekile yalnızca görmesine izin verdiğiniz emanetleri atayabilirsiniz. " +
                                    "Vekiller atanmadıkları emanetlere erişemez.",
                        modifier =
                            Modifier.padding(
                                14.dp
                            ),
                        fontSize =
                            12.sp,
                        lineHeight =
                            18.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.78f
                            )
                    )
                }


                Spacer(
                    modifier =
                        Modifier.height(
                            14.dp
                        )
                )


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
                            trustedContacts,
                        key = {
                            it.id
                        }
                    ) { contact ->

                        TrustedContactCard(
                            contact =
                                contact,
                            onClick = {

                                onContactClick(
                                    contact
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
private fun TrustedContactCard(
    contact: TrustedContactItem,
    onClick: () -> Unit
) {

    val isVerified =
        contact.verificationStatus ==
                TrustedContactVerification.VERIFIED


    val statusColor =
        if (isVerified) {
            VerifiedGreen
        } else {
            PendingOrange
        }


    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                onClick =
                    onClick
            ),
        shape =
            RoundedCornerShape(
                18.dp
            ),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    VaultSurface.copy(
                        alpha = 0.92f
                    )
            )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    16.dp
                ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Surface(
                modifier =
                    Modifier.size(
                        50.dp
                    ),
                shape =
                    RoundedCornerShape(
                        14.dp
                    ),
                color =
                    VaultPrimary.copy(
                        alpha = 0.13f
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
                            Icons.Default.Person,
                        contentDescription =
                            null,
                        tint =
                            VaultPrimary,
                        modifier =
                            Modifier.size(
                                28.dp
                            )
                    )
                }
            }


            Column(
                modifier = Modifier
                    .weight(
                        1f
                    )
                    .padding(
                        start = 14.dp
                    )
            ) {

                Text(
                    text =
                        contact.fullName,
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
                        Modifier.height(
                            4.dp
                        )
                )


                Text(
                    text =
                        contact.relationship,
                    fontSize =
                        13.sp,
                    fontWeight =
                        FontWeight.SemiBold,
                    color =
                        VaultPrimary
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            3.dp
                        )
                )


                Text(
                    text =
                        contact.email,
                    fontSize =
                        12.sp,
                    color =
                        Color.White.copy(
                            alpha = 0.65f
                        ),
                    maxLines =
                        1,
                    overflow =
                        TextOverflow.Ellipsis
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            6.dp
                        )
                )


                Text(
                    text =
                        "${contact.assignedVaultItemIds.size} emanet yetkisi",
                    fontSize =
                        11.sp,
                    fontWeight =
                        FontWeight.SemiBold,
                    color =
                        Color.White.copy(
                            alpha = 0.65f
                        )
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            8.dp
                        )
                )


                Surface(
                    shape =
                        RoundedCornerShape(
                            50.dp
                        ),
                    color =
                        statusColor.copy(
                            alpha = 0.14f
                        )
                ) {

                    Text(
                        text =
                            contact.verificationStatus,
                        modifier =
                            Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 5.dp
                            ),
                        fontSize =
                            11.sp,
                        fontWeight =
                            FontWeight.SemiBold,
                        color =
                            statusColor
                    )
                }
            }
        }
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun TrustedContactsScreenPreview() {

    AfterLifeVaultTheme {

        TrustedContactsScreen(
            trustedContacts =
                listOf(

                    TrustedContactItem(
                        id =
                            "trusted_contact_1",
                        fullName =
                            "Elif Temiz",
                        email =
                            "elif@example.com",
                        relationship =
                            "Aile",
                        note =
                            "Birincil vekil.",
                        verificationStatus =
                            TrustedContactVerification.VERIFIED,
                        date =
                            "05.11.2026",
                        assignedVaultItemIds =
                            listOf(
                                "vault_1",
                                "vault_2"
                            )
                    )
                )
        )
    }
}