package com.afterlifevault.app.ui.subscriptions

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.graphics.vector.ImageVector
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


private val SubscriptionPurple =
    Color(0xFF8C70C7)


@Composable
fun SubscriptionsScreen(
    subscriptions: List<SubscriptionItem>,
    onBackClick: () -> Unit = {},
    onAddClick: () -> Unit = {},
    onSubscriptionClick: (SubscriptionItem) -> Unit = {}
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
                            "Abonelikler",
                        fontSize =
                            24.sp,
                        fontWeight =
                            FontWeight.Bold,
                        color =
                            Color.White
                    )


                    Text(
                        text =
                            "Abonelik ve üyelikleriniz için devam veya iptal talimatları bırakın.",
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
            // SAYI + YENİ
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
                        "${subscriptions.size} emanet",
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
                            "Yeni Abonelik",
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


            // =================================================
            // ABONELİK LİSTESİ
            // =================================================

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
                        subscriptions,
                    key = {
                        it.id
                    }
                ) { subscription ->

                    SubscriptionCard(
                        subscription =
                            subscription,
                        onClick = {

                            onSubscriptionClick(
                                subscription
                            )
                        }
                    )
                }
            }
        }
    }
}


@Composable
private fun SubscriptionCard(
    subscription: SubscriptionItem,
    onClick: () -> Unit
) {

    val categoryIcon =
        getSubscriptionIcon(
            subscription.subscriptionType
        )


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

            // =================================================
            // KATEGORİ İKONU
            // =================================================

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
                            SubscriptionPurple.copy(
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
                            categoryIcon,
                        contentDescription =
                            subscription.subscriptionType,
                        tint =
                            SubscriptionPurple,
                        modifier =
                            Modifier.size(
                                25.dp
                            )
                    )
                }
            }


            // =================================================
            // ABONELİK BİLGİLERİ
            // =================================================

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        start = 14.dp
                    )
            ) {

                Text(
                    text =
                        subscription.title,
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
                        subscription.service,
                    fontSize =
                        13.sp,
                    fontWeight =
                        FontWeight.SemiBold,
                    color =
                        SubscriptionPurple
                )


                Spacer(
                    modifier =
                        Modifier.height(
                            4.dp
                        )
                )


                Text(
                    text =
                        subscription.subscriptionType,
                    fontSize =
                        12.sp,
                    color =
                        Color.White.copy(
                            alpha = 0.65f
                        )
                )


                if (
                    subscription.billingInfo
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
                            subscription.billingInfo,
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
                            "Alıcı: ${subscription.recipient}",
                        fontSize =
                            11.sp,
                        color =
                            VaultPrimary
                    )


                    Text(
                        text =
                            subscription.date,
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


// =============================================================
// ABONELİK TÜRÜNE GÖRE İKON
// =============================================================

private fun getSubscriptionIcon(
    subscriptionType: String
): ImageVector {

    return when (
        subscriptionType
    ) {

        "Dijital Platform" ->
            Icons.Default.PlayArrow

        "Yazılım" ->
            Icons.Default.Computer

        "Telefon / İnternet" ->
            Icons.Default.PhoneAndroid

        "Bulut Hizmeti" ->
            Icons.Default.Cloud

        "Üyelik" ->
            Icons.Default.CreditCard

        else ->
            Icons.Default.MoreHoriz
    }
}


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun SubscriptionsScreenPreview() {

    AfterLifeVaultTheme {

        SubscriptionsScreen(

            subscriptions =
                listOf(

                    SubscriptionItem(
                        id =
                            "subscription_1",
                        title =
                            "Netflix Aboneliğim",
                        service =
                            "Netflix",
                        subscriptionType =
                            "Dijital Platform",
                        accountIdentifier =
                            "melike@example.com",
                        recipient =
                            "Ailem",
                        billingInfo =
                            "Aylık yenilenmektedir.",
                        instructions =
                            "Gerekli durumda iptal edilmelidir.",
                        date =
                            "25.10.2026"
                    ),


                    SubscriptionItem(
                        id =
                            "subscription_2",
                        title =
                            "Google One",
                        service =
                            "Google One",
                        subscriptionType =
                            "Bulut Hizmeti",
                        accountIdentifier =
                            "melike@example.com",
                        recipient =
                            "Ailem",
                        billingInfo =
                            "Aylık yenilenmektedir.",
                        instructions =
                            "Gerekli durumda abonelik kontrol edilmelidir.",
                        date =
                            "20.10.2026"
                    ),


                    SubscriptionItem(
                        id =
                            "subscription_3",
                        title =
                            "Telefon Hattım",
                        service =
                            "Mobil Operatör",
                        subscriptionType =
                            "Telefon / İnternet",
                        accountIdentifier =
                            "",
                        recipient =
                            "Elif Temiz",
                        billingInfo =
                            "Aylık faturalıdır.",
                        instructions =
                            "Gerekli durumda hat kapatılmalıdır.",
                        date =
                            "15.10.2026"
                    )
                )
        )
    }
}