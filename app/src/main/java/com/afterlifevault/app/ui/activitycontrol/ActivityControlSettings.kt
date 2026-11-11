package com.afterlifevault.app.ui.activitycontrol

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.ceil


// =============================================================
// AKTİFLİK KONTROLÜ AYARLARI
// =============================================================

data class ActivityControlSettings(

    // Kullanıcının kaç günde bir aktifliğini doğrulaması bekleniyor?
    val controlPeriodDays: Int = 30,

    // Kontrol süresi geçtikten sonra uygulanacak ek bekleme süresi.
    val waitingPeriodDays: Int = 7,

    // Bekleme sürecinde kaç kez tekrar hatırlatma yapılacak?
    val reminderCount: Int = 3,

    // Dead Man's Switch aşamasında gerekli vekil onayı.
    val requiredApprovals: Int = 2,

    // Bildirim tercihleri.
    val appNotificationEnabled: Boolean = true,
    val emailNotificationEnabled: Boolean = true,
    val smsNotificationEnabled: Boolean = false,

    // Kullanıcının en son yaptığı aktiflik doğrulaması.
    val lastActivityCheckMillis: Long
)


// =============================================================
// DEMO BAŞLANGIÇ AYARI
//
// Ana sayfadaki mevcut "24 gün sonra" görünümünü korumak için
// başlangıçta son aktiflik kontrolünü 6 gün önce kabul ediyoruz.
//
// 30 günlük periyot:
// 30 - 6 = yaklaşık 24 gün.
// =============================================================

fun createInitialActivityControlSettings():
        ActivityControlSettings {

    val calendar =
        Calendar.getInstance()

    calendar.add(
        Calendar.DAY_OF_YEAR,
        -6
    )


    return ActivityControlSettings(

        controlPeriodDays =
            30,

        waitingPeriodDays =
            7,

        reminderCount =
            3,

        requiredApprovals =
            2,

        appNotificationEnabled =
            true,

        emailNotificationEnabled =
            true,

        smsNotificationEnabled =
            false,

        lastActivityCheckMillis =
            calendar.timeInMillis
    )
}


// =============================================================
// SONRAKİ KONTROL TARİHİ
// =============================================================

fun calculateNextActivityCheckMillis(
    settings: ActivityControlSettings
): Long {

    val calendar =
        Calendar.getInstance()

    calendar.timeInMillis =
        settings.lastActivityCheckMillis


    calendar.add(
        Calendar.DAY_OF_YEAR,
        settings.controlPeriodDays
    )


    return calendar.timeInMillis
}


// =============================================================
// SONRAKİ KONTROLE KAÇ GÜN KALDI?
// =============================================================

fun calculateDaysUntilNextActivityCheck(
    settings: ActivityControlSettings,
    nowMillis: Long = System.currentTimeMillis()
): Int {

    val nextCheckMillis =
        calculateNextActivityCheckMillis(
            settings
        )


    val differenceMillis =
        nextCheckMillis -
                nowMillis


    if (
        differenceMillis <= 0L
    ) {

        return 0
    }


    val oneDayMillis =
        24L *
                60L *
                60L *
                1000L


    return ceil(
        differenceMillis.toDouble() /
                oneDayMillis.toDouble()
    )
        .toInt()
        .coerceAtLeast(0)
}


// =============================================================
// TARİH GÖSTERİMİ
// =============================================================

fun formatActivityControlDate(
    millis: Long
): String {

    return SimpleDateFormat(
        "dd.MM.yyyy",
        Locale(
            "tr",
            "TR"
        )
    ).format(
        Date(millis)
    )
}