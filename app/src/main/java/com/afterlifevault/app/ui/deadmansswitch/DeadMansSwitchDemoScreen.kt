package com.afterlifevault.app.ui.deadmansswitch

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.afterlifevault.app.ui.activitycontrol.ActivityControlSettings
import com.afterlifevault.app.ui.activitycontrol.createInitialActivityControlSettings
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import com.afterlifevault.app.ui.theme.VaultDarkBg
import com.afterlifevault.app.ui.theme.VaultPrimary
import com.afterlifevault.app.ui.theme.VaultSurface


// =============================================================
// DEAD MAN'S SWITCH DEMO EKRANI
//
// Bu ekran yalnızca geliştirme / sunum demosu içindir.
//
// Gerçek sistemde 30 gün + bekleme süresi geçmesi gerekir.
// Demo Mode ile bu aşamalar elle tetiklenebilir.
//
// Backend geldiğinde gerçek süre kontrolü backend tarafından
// yapılacaktır.
// =============================================================

@Composable
fun DeadMansSwitchDemoScreen(
    settings: ActivityControlSettings,
    state: DeadMansSwitchState,
    totalTrustedContactCount: Int,
    onBackClick: () -> Unit = {},
    onRefreshClick: () -> Unit = {},
    onSimulatePhase: (DeadMansSwitchPhase) -> Unit = {},
    onAddApprovalClick: () -> Unit = {},
    onResetClick: () -> Unit = {}
) {

    val phaseTitle =
        getDeadMansSwitchPhaseTitle(
            state.phase
        )


    val phaseDescription =
        getDeadMansSwitchPhaseDescription(
            state.phase
        )


    val approvalCount =
        state
            .approvedTrustedContactIds
            .size


    val requiredApprovalCount =
        settings.requiredApprovals


    AppBackgroundWrapper {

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


                Column(
                    modifier =
                        Modifier.weight(1f)
                ) {

                    Text(
                        text =
                            "Dead Man’s Switch",

                        fontSize =
                            22.sp,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            Color.White
                    )


                    Text(
                        text =
                            "Demo Mode",

                        fontSize =
                            12.sp,

                        fontWeight =
                            FontWeight.SemiBold,

                        color =
                            VaultPrimary
                    )
                }


                IconButton(
                    onClick =
                        onRefreshClick
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Refresh,

                        contentDescription =
                            "Durumu Yenile",

                        tint =
                            VaultPrimary
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(16.dp)
            )


            // =================================================
            // DEMO UYARISI
            // =================================================

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(16.dp),

                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            Color(
                                0xFFFFB74D
                            ).copy(
                                alpha = 0.12f
                            )
                    )
            ) {

                Text(
                    text =
                        "Bu ekran yalnızca geliştirme ve sunum testi içindir. " +
                                "Gerçek uygulamada süreç, belirlenen süreler doldukça " +
                                "otomatik ilerleyecektir.",

                    modifier =
                        Modifier.padding(14.dp),

                    fontSize =
                        12.sp,

                    lineHeight =
                        18.sp,

                    color =
                        Color.White.copy(
                            alpha = 0.82f
                        )
                )
            }


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )


            // =================================================
            // MEVCUT DURUM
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
                                    getPhaseIcon(
                                        state.phase
                                    ),

                                contentDescription =
                                    null,

                                tint =
                                    getPhaseColor(
                                        state.phase
                                    ),

                                modifier =
                                    Modifier.size(29.dp)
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
                                    "Mevcut Aşama",

                                fontSize =
                                    12.sp,

                                color =
                                    Color.White.copy(
                                        alpha = 0.58f
                                    )
                            )


                            Text(
                                text =
                                    phaseTitle,

                                fontSize =
                                    18.sp,

                                fontWeight =
                                    FontWeight.Bold,

                                color =
                                    getPhaseColor(
                                        state.phase
                                    )
                            )
                        }
                    }


                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )


                    Text(
                        text =
                            phaseDescription,

                        fontSize =
                            13.sp,

                        lineHeight =
                            19.sp,

                        color =
                            Color.White.copy(
                                alpha = 0.78f
                            )
                    )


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


                    DemoInfoRow(
                        label =
                            "Kontrol periyodu",

                        value =
                            "${settings.controlPeriodDays} gün"
                    )


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )


                    DemoInfoRow(
                        label =
                            "Ek bekleme süresi",

                        value =
                            "${settings.waitingPeriodDays} gün"
                    )


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )


                    DemoInfoRow(
                        label =
                            "Hatırlatma",

                        value =
                            "${state.remindersSent} / ${settings.reminderCount}"
                    )


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )


                    DemoInfoRow(
                        label =
                            "Vekil onayı",

                        value =
                            "$approvalCount / $requiredApprovalCount"
                    )


                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )


                    DemoInfoRow(
                        label =
                            "Toplam vekil",

                        value =
                            totalTrustedContactCount.toString()
                    )
                }
            }


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )


            // =================================================
            // SÜREÇ AKIŞI
            // =================================================

            Text(
                text =
                    "Süreç Akışı",

                fontSize =
                    17.sp,

                fontWeight =
                    FontWeight.Bold,

                color =
                    Color.White
            )


            Spacer(
                modifier =
                    Modifier.height(10.dp)
            )


            PhaseRow(
                number =
                    "1",

                title =
                    "ACTIVE",

                description =
                    "Kullanıcı normal kontrol süresi içinde.",

                selected =
                    state.phase ==
                            DeadMansSwitchPhase.ACTIVE
            )


            PhaseArrow()


            PhaseRow(
                number =
                    "2",

                title =
                    "REMINDER",

                description =
                    "Kontrol süresi doldu. Kullanıcıya hatırlatmalar gönderilir.",

                selected =
                    state.phase ==
                            DeadMansSwitchPhase.REMINDER
            )


            PhaseArrow()


            PhaseRow(
                number =
                    "3",

                title =
                    "WAITING",

                description =
                    "Hatırlatmalar tamamlandı. Ek bekleme süresi devam ediyor.",

                selected =
                    state.phase ==
                            DeadMansSwitchPhase.WAITING
            )


            PhaseArrow()


            PhaseRow(
                number =
                    "4",

                title =
                    "TRUSTEE APPROVAL",

                description =
                    "Bekleme sona erdi. Vekillerden süreç onayı istenir.",

                selected =
                    state.phase ==
                            DeadMansSwitchPhase.TRUSTEE_APPROVAL
            )


            PhaseArrow()


            PhaseRow(
                number =
                    "5",

                title =
                    "RELEASED",

                description =
                    "Gerekli onaylar tamamlandı. Alıcı erişimi açılabilir.",

                selected =
                    state.phase ==
                            DeadMansSwitchPhase.RELEASED
            )


            Spacer(
                modifier =
                    Modifier.height(18.dp)
            )


            // =================================================
            // DEMO KONTROLLERİ
            // =================================================

            Text(
                text =
                    "Demo Kontrolleri",

                fontSize =
                    17.sp,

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
                    "Aşamaları beklemeden test etmek için kullanılır.",

                fontSize =
                    12.sp,

                color =
                    Color.White.copy(
                        alpha = 0.58f
                    )
            )


            Spacer(
                modifier =
                    Modifier.height(12.dp)
            )


            DemoPhaseButton(
                text =
                    "1. ACTIVE Durumunu Göster",

                enabled =
                    state.phase !=
                            DeadMansSwitchPhase.ACTIVE,

                onClick = {

                    onSimulatePhase(
                        DeadMansSwitchPhase.ACTIVE
                    )
                }
            )


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            DemoPhaseButton(
                text =
                    "2. Kontrol Süresini Doldur → REMINDER",

                enabled =
                    state.phase !=
                            DeadMansSwitchPhase.REMINDER,

                onClick = {

                    onSimulatePhase(
                        DeadMansSwitchPhase.REMINDER
                    )
                }
            )


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            DemoPhaseButton(
                text =
                    "3. Hatırlatmaları Tamamla → WAITING",

                enabled =
                    state.phase !=
                            DeadMansSwitchPhase.WAITING,

                onClick = {

                    onSimulatePhase(
                        DeadMansSwitchPhase.WAITING
                    )
                }
            )


            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )


            DemoPhaseButton(
                text =
                    "4. Bekleme Süresini Doldur → VEKİL ONAYI",

                enabled =
                    state.phase !=
                            DeadMansSwitchPhase.TRUSTEE_APPROVAL,

                onClick = {

                    onSimulatePhase(
                        DeadMansSwitchPhase.TRUSTEE_APPROVAL
                    )
                }
            )


            Spacer(
                modifier =
                    Modifier.height(14.dp)
            )


            // =================================================
            // VEKİL ONAYI
            // =================================================

            Card(
                modifier =
                    Modifier.fillMaxWidth(),

                shape =
                    RoundedCornerShape(16.dp),

                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            VaultSurface.copy(
                                alpha = 0.92f
                            )
                    )
            ) {

                Column(
                    modifier =
                        Modifier.padding(14.dp)
                ) {

                    Row(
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
                                Modifier.width(9.dp)
                        )


                        Column(
                            modifier =
                                Modifier.weight(1f)
                        ) {

                            Text(
                                text =
                                    "Demo Vekil Onayı",

                                fontSize =
                                    15.sp,

                                fontWeight =
                                    FontWeight.Bold,

                                color =
                                    Color.White
                            )


                            Text(
                                text =
                                    "$approvalCount / $requiredApprovalCount onay",

                                fontSize =
                                    12.sp,

                                color =
                                    VaultPrimary
                            )
                        }
                    }


                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )


                    Button(
                        onClick =
                            onAddApprovalClick,

                        modifier =
                            Modifier.fillMaxWidth(),

                        enabled =
                            state.phase ==
                                    DeadMansSwitchPhase.TRUSTEE_APPROVAL &&
                                    approvalCount <
                                    requiredApprovalCount,

                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor =
                                    VaultPrimary,

                                contentColor =
                                    VaultDarkBg
                            ),

                        shape =
                            RoundedCornerShape(12.dp)
                    ) {

                        Text(
                            text =
                                "1 VEKİL ONAYI EKLE",

                            fontWeight =
                                FontWeight.Bold
                        )
                    }


                    if (
                        state.phase ==
                        DeadMansSwitchPhase.RELEASED
                    ) {

                        Spacer(
                            modifier =
                                Modifier.height(10.dp)
                        )


                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            verticalAlignment =
                                Alignment.CenterVertically,

                            horizontalArrangement =
                                Arrangement.Center
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.CheckCircle,

                                contentDescription =
                                    null,

                                tint =
                                    VaultPrimary
                            )


                            Spacer(
                                modifier =
                                    Modifier.width(7.dp)
                            )


                            Text(
                                text =
                                    "Gerekli onaylar tamamlandı.",

                                fontSize =
                                    13.sp,

                                fontWeight =
                                    FontWeight.SemiBold,

                                color =
                                    VaultPrimary
                            )
                        }
                    }
                }
            }


            Spacer(
                modifier =
                    Modifier.height(18.dp)
            )


            // =================================================
            // RESET
            // =================================================

            OutlinedButton(
                onClick =
                    onResetClick,

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(48.dp),

                shape =
                    RoundedCornerShape(13.dp)
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Refresh,

                    contentDescription =
                        null
                )


                Spacer(
                    modifier =
                        Modifier.width(8.dp)
                )


                Text(
                    text =
                        "DEMoyu BAŞTAN BAŞLAT",

                    fontWeight =
                        FontWeight.Bold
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
// BASİT ARKA PLAN WRAPPER
//
// Projedeki mevcut AppBackground yapısı kullanılır.
// =============================================================

@Composable
private fun AppBackgroundWrapper(
    content: @Composable () -> Unit
) {

    com.afterlifevault.app.ui.components.AppBackground {

        content()
    }
}


// =============================================================
// BİLGİ SATIRI
// =============================================================

@Composable
private fun DemoInfoRow(
    label: String,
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
                label,

            fontSize =
                13.sp,

            color =
                Color.White.copy(
                    alpha = 0.60f
                )
        )


        Text(
            text =
                value,

            fontSize =
                13.sp,

            fontWeight =
                FontWeight.SemiBold,

            color =
                Color.White
        )
    }
}


// =============================================================
// AŞAMA SATIRI
// =============================================================

@Composable
private fun PhaseRow(
    number: String,
    title: String,
    description: String,
    selected: Boolean
) {

    Card(
        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(14.dp),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    if (
                        selected
                    ) {

                        VaultPrimary.copy(
                            alpha = 0.16f
                        )

                    } else {

                        VaultSurface.copy(
                            alpha = 0.88f
                        )
                    }
            )
    ) {

        Row(
            modifier =
                Modifier.padding(13.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Box(
                modifier =
                    Modifier.size(34.dp),

                contentAlignment =
                    Alignment.Center
            ) {

                Text(
                    text =
                        number,

                    fontSize =
                        15.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        if (
                            selected
                        ) {
                            VaultPrimary
                        } else {
                            Color.White.copy(
                                alpha = 0.55f
                            )
                        }
                )
            }


            Spacer(
                modifier =
                    Modifier.width(8.dp)
            )


            Column {

                Text(
                    text =
                        title,

                    fontSize =
                        13.sp,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        if (
                            selected
                        ) {
                            VaultPrimary
                        } else {
                            Color.White
                        }
                )


                Spacer(
                    modifier =
                        Modifier.height(2.dp)
                )


                Text(
                    text =
                        description,

                    fontSize =
                        11.sp,

                    lineHeight =
                        16.sp,

                    color =
                        Color.White.copy(
                            alpha = 0.58f
                        )
                )
            }
        }
    }
}


// =============================================================
// OK
// =============================================================

@Composable
private fun PhaseArrow() {

    Text(
        text =
            "↓",

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 3.dp
                ),

        textAlign =
            TextAlign.Center,

        fontSize =
            18.sp,

        fontWeight =
            FontWeight.Bold,

        color =
            Color.White.copy(
                alpha = 0.38f
            )
    )
}


// =============================================================
// DEMO BUTONU
// =============================================================

@Composable
private fun DemoPhaseButton(
    text: String,
    enabled: Boolean,
    onClick: () -> Unit
) {

    Button(
        onClick =
            onClick,

        modifier =
            Modifier
                .fillMaxWidth()
                .height(48.dp),

        enabled =
            enabled,

        colors =
            ButtonDefaults.buttonColors(
                containerColor =
                    VaultSurface,

                contentColor =
                    Color.White,

                disabledContainerColor =
                    VaultSurface.copy(
                        alpha = 0.45f
                    ),

                disabledContentColor =
                    Color.White.copy(
                        alpha = 0.35f
                    )
            ),

        shape =
            RoundedCornerShape(12.dp)
    ) {

        Text(
            text =
                text,

            fontSize =
                12.sp,

            fontWeight =
                FontWeight.SemiBold
        )
    }
}


// =============================================================
// AŞAMA BAŞLIĞI
// =============================================================

private fun getDeadMansSwitchPhaseTitle(
    phase: DeadMansSwitchPhase
): String {

    return when (
        phase
    ) {

        DeadMansSwitchPhase.ACTIVE -> {

            "ACTIVE"
        }


        DeadMansSwitchPhase.REMINDER -> {

            "REMINDER"
        }


        DeadMansSwitchPhase.WAITING -> {

            "WAITING"
        }


        DeadMansSwitchPhase.TRUSTEE_APPROVAL -> {

            "VEKİL ONAYI"
        }


        DeadMansSwitchPhase.RELEASED -> {

            "RELEASED"
        }
    }
}


// =============================================================
// AŞAMA AÇIKLAMASI
// =============================================================

private fun getDeadMansSwitchPhaseDescription(
    phase: DeadMansSwitchPhase
): String {

    return when (
        phase
    ) {

        DeadMansSwitchPhase.ACTIVE -> {

            "Kullanıcının aktiflik kontrol süresi henüz dolmadı. " +
                    "Sistem normal şekilde çalışıyor."
        }


        DeadMansSwitchPhase.REMINDER -> {

            "Aktiflik kontrol süresi doldu. Kullanıcıya yeniden " +
                    "aktiflik doğrulaması yapması için hatırlatmalar gönderilecek."
        }


        DeadMansSwitchPhase.WAITING -> {

            "Planlanan hatırlatmalar tamamlandı ancak kullanıcıdan " +
                    "yanıt alınamadı. Ek bekleme süresi devam ediyor."
        }


        DeadMansSwitchPhase.TRUSTEE_APPROVAL -> {

            "Ek bekleme süresi de sona erdi. Sistemin ilerleyebilmesi " +
                    "için gerekli sayıdaki vekilden onay bekleniyor."
        }


        DeadMansSwitchPhase.RELEASED -> {

            "Gerekli vekil onayları tamamlandı. Yalnızca ilgili " +
                    "alıcılara atanmış emanetlerin erişime açılması mümkün."
        }
    }
}


// =============================================================
// AŞAMA RENGİ
// =============================================================

private fun getPhaseColor(
    phase: DeadMansSwitchPhase
): Color {

    return when (
        phase
    ) {

        DeadMansSwitchPhase.ACTIVE -> {

            VaultPrimary
        }


        DeadMansSwitchPhase.REMINDER -> {

            Color(
                0xFFFFC107
            )
        }


        DeadMansSwitchPhase.WAITING -> {

            Color(
                0xFFFF9800
            )
        }


        DeadMansSwitchPhase.TRUSTEE_APPROVAL -> {

            Color(
                0xFFAB7CFF
            )
        }


        DeadMansSwitchPhase.RELEASED -> {

            Color(
                0xFF4CAF50
            )
        }
    }
}


// =============================================================
// AŞAMA İKONU
// =============================================================

private fun getPhaseIcon(
    phase: DeadMansSwitchPhase
) = when (
    phase
) {

    DeadMansSwitchPhase.ACTIVE -> {

        Icons.Default.Lock
    }


    DeadMansSwitchPhase.REMINDER -> {

        Icons.Default.Refresh
    }


    DeadMansSwitchPhase.WAITING -> {

        Icons.Default.Refresh
    }


    DeadMansSwitchPhase.TRUSTEE_APPROVAL -> {

        Icons.Default.Person
    }


    DeadMansSwitchPhase.RELEASED -> {

        Icons.Default.CheckCircle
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
private fun DeadMansSwitchDemoScreenPreview() {

    AfterLifeVaultTheme {

        DeadMansSwitchDemoScreen(

            settings =
                createInitialActivityControlSettings(),

            state =
                createInitialDeadMansSwitchState(),

            totalTrustedContactCount =
                2,

            onBackClick =
                {},

            onRefreshClick =
                {},

            onSimulatePhase =
                {},

            onAddApprovalClick =
                {},

            onResetClick =
                {}
        )
    }
}