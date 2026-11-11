package com.afterlifevault.app.ui.digitalaccounts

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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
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
import com.afterlifevault.app.ui.components.AppBackground
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


private val DigitalAccountBrown =
    Color(0xFFB98968)


@Composable
fun DigitalAccountsScreen(
    accounts: List<DigitalAccountItem>,
    onBackClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onAccountClick: (DigitalAccountItem) -> Unit = {}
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
                            "Dijital Hesaplar",
                        fontSize =
                            24.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            Color.White
                    )


                    Text(
                        text =
                            "Dijital hesaplarınız için erişim sonrası talimatları saklayın.",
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
                    Modifier.height(
                        18.dp
                    )
            )


            // =================================================
            // SAYI + YENİ HESAP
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
                        "${accounts.size} emanet",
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
                            "Yeni Hesap",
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
                        accounts,
                    key = {
                        it.id
                    }
                ) { account ->

                    DigitalAccountCard(
                        account =
                            account,
                        onClick = {

                            onAccountClick(
                                account
                            )
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun DigitalAccountCard(
    account: DigitalAccountItem,
    onClick: () -> Unit
) {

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
                        alpha = 0.90f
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

            Card(
                modifier =
                    Modifier.size(
                        48.dp
                    ),
                shape =
                    RoundedCornerShape(
                        12.dp
                    ),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            DigitalAccountBrown.copy(
                                alpha = 0.16f
                            )
                    )
            ) {

                Column(
                    modifier =
                        Modifier.fillMaxSize(),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                    verticalArrangement =
                        Arrangement.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.AccountCircle,
                        contentDescription =
                            null,
                        tint =
                            DigitalAccountBrown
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
                        account.title,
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
                        account.platform,
                    fontSize =
                        12.sp,
                    fontWeight =
                        FontWeight.SemiBold,
                    color =
                        DigitalAccountBrown
                )


                if (
                    account.accountIdentifier
                        .isNotBlank()
                ) {

                    Spacer(
                        modifier =
                            Modifier.height(
                                4.dp
                            )
                    )


                    Text(
                        text =
                            account.accountIdentifier,
                        fontSize =
                            13.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.70f
                            ),
                        maxLines =
                            1,
                        overflow =
                            TextOverflow.Ellipsis
                    )
                }


                Spacer(
                    modifier =
                        Modifier.height(
                            8.dp
                        )
                )


                Row(
                    modifier =
                        Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {

                    Text(
                        text =
                            "Alıcı: ${account.recipient}",
                        fontSize =
                            11.sp,
                        color =
                            VaultPrimary
                    )


                    Text(
                        text =
                            account.date,
                        fontSize =
                            11.sp,
                        color =
                            Color.White.copy(
                                alpha = 0.50f
                            )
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
private fun DigitalAccountsScreenPreview() {

    AfterLifeVaultTheme {

        DigitalAccountsScreen(
            accounts =
                listOf(

                    DigitalAccountItem(
                        id =
                            "digital_1",
                        title =
                            "Ana Google Hesabım",
                        platform =
                            "Google",
                        accountIdentifier =
                            "melike@example.com",
                        recipient =
                            "Elif Temiz",
                        instructions =
                            "Gerekli durumda hesap kapatma süreci uygulanmalıdır.",
                        date =
                            "22.10.2026"
                    )
                )
        )
    }
}