package com.afterlifevault.app.ui.activitycontrol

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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


internal val CONTROL_PERIOD_OPTIONS =
    listOf(
        7,
        14,
        30,
        60,
        90
    )


internal val WAITING_PERIOD_OPTIONS =
    listOf(
        1,
        3,
        7,
        14,
        30
    )


// =============================================================
// AKTİFLİK KONTROLÜ
// =============================================================

@Composable
fun ActivityControlScreen(
    settings: ActivityControlSettings,
    verifiedTrustedContactCount: Int,
    totalTrustedContactCount: Int,
    onBackClick: () -> Unit = {},
    onMarkActiveClick: () -> Unit = {},
    onDemoModeClick: () -> Unit = {},
    onSaveClick: (ActivityControlSettings) -> Unit = {}
) {

    var controlPeriodDays by remember(
        settings.controlPeriodDays
    ) {

        mutableStateOf(
            settings.controlPeriodDays
        )
    }


    var waitingPeriodDays by remember(
        settings.waitingPeriodDays
    ) {

        mutableStateOf(
            settings.waitingPeriodDays
        )
    }


    var reminderCount by remember(
        settings.reminderCount
    ) {

        mutableStateOf(
            settings.reminderCount
        )
    }


    var emailNotificationEnabled by remember(
        settings.emailNotificationEnabled
    ) {

        mutableStateOf(
            settings.emailNotificationEnabled
        )
    }


    val nextCheckMillis =
        calculateNextActivityCheckMillis(
            settings.copy(
                controlPeriodDays =
                    controlPeriodDays
            )
        )


    val daysUntilNextCheck =
        calculateDaysUntilNextActivityCheck(
            settings.copy(
                controlPeriodDays =
                    controlPeriodDays
            )
        )


    AppBackground {

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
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
                            Icons.Default.ArrowBack,

                        contentDescription =
                            "Geri",

                        tint =
                            Color.White
                    )
                }


                Spacer(
                    modifier =
                        Modifier.width(4.dp)
                )


                Column {

                    Text(
                        text =
                            "Aktiflik Kontrolü",

                        fontSize =
                            22.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            Color.White
                    )


                    Text(
                        text =
                            "Hareketsizlik güvenlik sürecinizi yönetin.",

                        fontSize =
                            12.sp,

                        color =
                            Color.White.copy(
                                alpha = 0.62f
                            )
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )


            // =================================================
            // SİSTEM DURUMU
            // =================================================

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(20.dp),

                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            VaultSurface.copy(
                                alpha = 0.96f
                            )
                    )
            ) {

                Column(
                    modifier =
                        Modifier.padding(16.dp)
                ) {

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Box(
                            modifier =
                                Modifier.size(46.dp),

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
                                    Modifier.size(28.dp)
                            )
                        }


                        Spacer(
                            modifier =
                                Modifier.width(10.dp)
                        )


                        Column(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            Text(
                                text =
                                    "Sistem aktif",

                                fontSize =
                                    17.sp,

                                fontWeight =
                                    FontWeight.Bold,

                                color =
                                    Color.White
                            )


                            Text(
                                text =
                                    "Aktiflik durumunuz izleniyor.",

                                fontSize =
                                    12.sp,

                                color =
                                    Color.White.copy(
                                        alpha = 0.62f
                                    )
                            )
                        }


                        Icon(
                            imageVector =
                                Icons.Default.CheckCircle,

                            contentDescription =
                                null,

                            tint =
                                VaultPrimary,

                            modifier =
                                Modifier.size(25.dp)
                        )
                    }


                    Spacer(
                        modifier =
                            Modifier.height(14.dp)
                    )


                    HorizontalDivider(
                        color =
                            Color.White.copy(
                                alpha = 0.10f
                            )
                    )


                    Spacer(
                        modifier =
                            Modifier.height(14.dp)
                    )


                    ActivityDateRow(
                        title =
                            "Son kontrol",

                        value =
                            formatActivityControlDate(
                                settings.lastActivityCheckMillis
                            )
                    )


                    Spacer(
                        modifier =
                            Modifier.height(9.dp)
                    )


                    ActivityDateRow(
                        title =
                            "Sonraki kontrol",

                        value =
                            formatActivityControlDate(
                                nextCheckMillis
                            )
                    )


                    Spacer(
                        modifier =
                            Modifier.height(9.dp)
                    )


                    ActivityDateRow(
                        title =
                            "Kalan süre",

                        value =
                            "$daysUntilNextCheck gün"
                    )


                    Spacer(
                        modifier =
                            Modifier.height(16.dp)
                    )


                    Button(
                        onClick =
                            onMarkActiveClick,

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .height(48.dp),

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

                            fontWeight =
                                FontWeight.Bold,

                            fontSize =
                                14.sp
                        )
                    }
                }
            }


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )


            // =================================================
            // KONTROL PERİYODU
            // =================================================

            SettingsCard(
                title =
                    "Kontrol Periyodu",

                description =
                    "Sistem sizi ne sıklıkla aktiflik doğrulamasına çağıracak?"
            ) {

                StepperSetting(
                    label =
                        "Kontrol aralığı",

                    valueText =
                        "$controlPeriodDays gün",

                    onDecrease = {

                        controlPeriodDays =
                            previousOption(
                                current =
                                    controlPeriodDays,

                                options =
                                    CONTROL_PERIOD_OPTIONS
                            )
                    },

                    onIncrease = {

                        controlPeriodDays =
                            nextOption(
                                current =
                                    controlPeriodDays,

                                options =
                                    CONTROL_PERIOD_OPTIONS
                            )
                    }
                )
            }


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            // =================================================
            // BEKLEME VE HATIRLATMA
            // =================================================

            SettingsCard(
                title =
                    "Yanıt Alınamazsa",

                description =
                    "Kontrol süresi dolduktan sonra uygulanacak güvenlik adımları."
            ) {

                StepperSetting(
                    label =
                        "Ek bekleme süresi",

                    valueText =
                        "$waitingPeriodDays gün",

                    onDecrease = {

                        waitingPeriodDays =
                            previousOption(
                                current =
                                    waitingPeriodDays,

                                options =
                                    WAITING_PERIOD_OPTIONS
                            )
                    },

                    onIncrease = {

                        waitingPeriodDays =
                            nextOption(
                                current =
                                    waitingPeriodDays,

                                options =
                                    WAITING_PERIOD_OPTIONS
                            )
                    }
                )


                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )


                StepperSetting(
                    label =
                        "Tekrar hatırlatma",

                    valueText =
                        "$reminderCount kez",

                    onDecrease = {

                        reminderCount =
                            (
                                    reminderCount -
                                            1
                                    )
                                .coerceAtLeast(
                                    1
                                )
                    },

                    onIncrease = {

                        reminderCount =
                            (
                                    reminderCount +
                                            1
                                    )
                                .coerceAtMost(
                                    5
                                )
                    }
                )
            }


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            // =================================================
            // VEKİL ONAY KURALI
            // =================================================

            SettingsCard(
                title =
                    "Vekil Onay Kuralı",

                description =
                    "Hareketsizlik süreci tamamlanırsa gerekli vekil onayları istenir."
            ) {

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Person,

                        contentDescription =
                            null,

                        tint =
                            VaultPrimary
                    )


                    Spacer(
                        modifier =
                            Modifier.width(10.dp)
                    )


                    Column(
                        modifier =
                            Modifier.weight(1f)
                    ) {

                        Text(
                            text =
                                "Gerekli onay",

                            fontSize =
                                13.sp,

                            color =
                                Color.White.copy(
                                    alpha = 0.62f
                                )
                        )


                        Text(
                            text =
                                "${settings.requiredApprovals} vekil onayı",

                            fontSize =
                                15.sp,

                            fontWeight =
                                FontWeight.SemiBold,

                            color =
                                Color.White
                        )
                    }


                    Text(
                        text =
                            "$verifiedTrustedContactCount / " +
                                    "$totalTrustedContactCount doğrulandı",

                        fontSize =
                            12.sp,

                        fontWeight =
                            FontWeight.SemiBold,

                        color =
                            if (
                                verifiedTrustedContactCount >=
                                settings.requiredApprovals
                            ) {
                                VaultPrimary
                            } else {
                                Color(
                                    0xFFFFB74D
                                )
                            }
                    )
                }


                if (
                    verifiedTrustedContactCount <
                    settings.requiredApprovals
                ) {

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )


                    Card(
                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    Color(
                                        0xFFFFB74D
                                    ).copy(
                                        alpha = 0.12f
                                    )
                            ),

                        shape =
                            RoundedCornerShape(12.dp)
                    ) {

                        Text(
                            text =
                                "Dead Man’s Switch etkinleştirilmeden önce " +
                                        "en az ${settings.requiredApprovals} doğrulanmış " +
                                        "vekil gerekecek.",

                            modifier =
                                Modifier.padding(12.dp),

                            fontSize =
                                12.sp,

                            color =
                                Color.White.copy(
                                    alpha = 0.82f
                                )
                        )
                    }
                }
            }


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            // =================================================
            // BİLDİRİMLER
            // =================================================

            SettingsCard(
                title =
                    "Hatırlatma Ayarları",

                description =
                    "Aktiflik kontrolü yaklaşırken kullanılacak bildirim yöntemleri."
            ) {

                NotificationSettingRow(
                    icon = {

                        Icon(
                            imageVector =
                                Icons.Default.Notifications,

                            contentDescription =
                                null,

                            tint =
                                VaultPrimary
                        )
                    },

                    title =
                        "Uygulama bildirimi",

                    subtitle =
                        "Her zaman açık",

                    checked =
                        true,

                    enabled =
                        false,

                    onCheckedChange =
                        {}
                )


                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )


                NotificationSettingRow(
                    icon = {

                        Icon(
                            imageVector =
                                Icons.Default.Email,

                            contentDescription =
                                null,

                            tint =
                                VaultPrimary
                        )
                    },

                    title =
                        "E-posta bildirimi",

                    subtitle =
                        "Kontrol ve hatırlatma e-postaları",

                    checked =
                        emailNotificationEnabled,

                    enabled =
                        true,

                    onCheckedChange = {

                        emailNotificationEnabled =
                            it
                    }
                )


                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )


                NotificationSettingRow(
                    icon = {

                        Icon(
                            imageVector =
                                Icons.Default.Notifications,

                            contentDescription =
                                null,

                            tint =
                                Color.White.copy(
                                    alpha = 0.38f
                                )
                        )
                    },

                    title =
                        "SMS bildirimi",

                    subtitle =
                        "İleride eklenecek",

                    checked =
                        false,

                    enabled =
                        false,

                    onCheckedChange =
                        {}
                )
            }


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            // =================================================
            // SÜREÇ AÇIKLAMASI
            // =================================================

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(16.dp),

                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            VaultPrimary.copy(
                                alpha = 0.10f
                            )
                    )
            ) {

                Column(
                    modifier =
                        Modifier.padding(14.dp)
                ) {

                    Text(
                        text =
                            "Yanıt vermezsem ne olur?",

                        fontSize =
                            14.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            VaultPrimary
                    )


                    Spacer(
                        modifier =
                            Modifier.height(6.dp)
                    )


                    Text(
                        text =
                            "Kontrol periyodu dolduğunda sizden aktiflik " +
                                    "doğrulaması beklenir. Yanıt alınmazsa " +
                                    "hatırlatmalar ve ek bekleme süresi başlar. " +
                                    "Bu süreçte de yanıt alınamazsa vekil onayı " +
                                    "aşamasına geçilir.",

                        fontSize =
                            12.sp,

                        lineHeight =
                            18.sp,

                        color =
                            Color.White.copy(
                                alpha = 0.76f
                            )
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )


            // =================================================
            // DEMO MODE
            // =================================================

            OutlinedButton(
                onClick =
                    onDemoModeClick,

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(50.dp),

                shape =
                    RoundedCornerShape(14.dp)
            ) {

                Text(
                    text =
                        "DEAD MAN’S SWITCH DEMO MODE",

                    fontSize =
                        13.sp,

                    fontWeight =
                        FontWeight.Bold
                )
            }


            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )


            // =================================================
            // AYARLARI KAYDET
            // =================================================

            Button(
                onClick = {

                    onSaveClick(

                        settings.copy(

                            controlPeriodDays =
                                controlPeriodDays,

                            waitingPeriodDays =
                                waitingPeriodDays,

                            reminderCount =
                                reminderCount,

                            emailNotificationEnabled =
                                emailNotificationEnabled
                        )
                    )
                },

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(50.dp),

                shape =
                    RoundedCornerShape(14.dp),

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
                        "AYARLARI KAYDET",

                    fontWeight =
                        FontWeight.Bold,

                    fontSize =
                        14.sp
                )
            }


            Spacer(
                modifier =
                    Modifier.height(24.dp)
            )
        }
    }
}


// =============================================================
// TARİH SATIRI
// =============================================================

@Composable
internal fun ActivityDateRow(
    title: String,
    value: String
) {

    Row(
        modifier =
            Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(
            text =
                title,

            fontSize =
                13.sp,

            color =
                Color.White.copy(
                    alpha = 0.62f
                )
        )


        Text(
            text =
                value,

            fontSize =
                14.sp,

            fontWeight =
                FontWeight.SemiBold,

            color =
                Color.White
        )
    }
}


// =============================================================
// AYAR KARTI
// =============================================================

@Composable
internal fun SettingsCard(
    title: String,
    description: String,
    content: @Composable () -> Unit
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(18.dp),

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

            Text(
                text =
                    title,

                fontSize =
                    16.sp,

                fontWeight =
                    FontWeight.Bold,

                color =
                    Color.White
            )


            Spacer(
                modifier =
                    Modifier.height(3.dp)
            )


            Text(
                text =
                    description,

                fontSize =
                    12.sp,

                lineHeight =
                    17.sp,

                color =
                    Color.White.copy(
                        alpha = 0.58f
                    )
            )


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )


            content()
        }
    }
}


// =============================================================
// SAYISAL AYAR
// =============================================================

@Composable
internal fun StepperSetting(
    label: String,
    valueText: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit
) {

    Row(
        modifier =
            Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(
            text =
                label,

            modifier =
                Modifier.weight(1f),

            fontSize =
                14.sp,

            color =
                Color.White.copy(
                    alpha = 0.82f
                )
        )


        IconButton(
            onClick =
                onDecrease
        ) {

            Icon(
                imageVector =
                    Icons.Default.Remove,

                contentDescription =
                    "Azalt",

                tint =
                    VaultPrimary
            )
        }


        Text(
            text =
                valueText,

            modifier =
                Modifier.width(78.dp),

            textAlign =
                TextAlign.Center,

            fontSize =
                14.sp,

            fontWeight =
                FontWeight.Bold,

            color =
                Color.White
        )


        IconButton(
            onClick =
                onIncrease
        ) {

            Icon(
                imageVector =
                    Icons.Default.Add,

                contentDescription =
                    "Artır",

                tint =
                    VaultPrimary
            )
        }
    }
}


// =============================================================
// BİLDİRİM SATIRI
// =============================================================

@Composable
private fun NotificationSettingRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier =
            Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier =
                Modifier.size(34.dp),

            contentAlignment =
                Alignment.Center
        ) {

            icon()
        }


        Spacer(
            modifier =
                Modifier.width(8.dp)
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

                color =
                    if (
                        enabled
                    ) {
                        Color.White
                    } else {
                        Color.White.copy(
                            alpha = 0.55f
                        )
                    }
            )


            Text(
                text =
                    subtitle,

                fontSize =
                    11.sp,

                color =
                    Color.White.copy(
                        alpha =
                            if (
                                enabled
                            ) {
                                0.55f
                            } else {
                                0.32f
                            }
                    )
            )
        }


        Switch(
            checked =
                checked,

            onCheckedChange =
                onCheckedChange,

            enabled =
                enabled
        )
    }
}


// =============================================================
// ÖNCEKİ SEÇENEK
// =============================================================

internal fun previousOption(
    current: Int,
    options: List<Int>
): Int {

    val currentIndex =
        options.indexOf(
            current
        )


    return when {

        currentIndex <= 0 -> {

            options.first()
        }


        else -> {

            options[
                currentIndex - 1
            ]
        }
    }
}


// =============================================================
// SONRAKİ SEÇENEK
// =============================================================

internal fun nextOption(
    current: Int,
    options: List<Int>
): Int {

    val currentIndex =
        options.indexOf(
            current
        )


    return when {

        currentIndex == -1 -> {

            options.first()
        }


        currentIndex >=
                options.lastIndex -> {

            options.last()
        }


        else -> {

            options[
                currentIndex + 1
            ]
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
private fun ActivityControlScreenPreview() {

    AfterLifeVaultTheme {

        ActivityControlScreen(

            settings =
                createInitialActivityControlSettings(),

            verifiedTrustedContactCount =
                1,

            totalTrustedContactCount =
                2,

            onBackClick =
                {},

            onMarkActiveClick =
                {},

            onDemoModeClick =
                {},

            onSaveClick =
                {}
        )
    }
}