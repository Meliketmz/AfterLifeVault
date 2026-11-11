package com.afterlifevault.app.ui.deadmansswitch

import com.afterlifevault.app.ui.activitycontrol.ActivityControlSettings
import com.afterlifevault.app.ui.activitycontrol.calculateNextActivityCheckMillis
import java.util.Calendar


// =============================================================
// DEAD MAN'S SWITCH AŞAMALARI
//
// ACTIVE
// Kullanıcı hâlâ normal kontrol süresi içinde.
//
// REMINDER
// Kontrol süresi doldu.
// Kullanıcıya tekrar aktiflik hatırlatmaları gönderilecek.
//
// WAITING
// Planlanan hatırlatmalar tamamlandı.
// Ek bekleme süresi devam ediyor.
//
// TRUSTEE_APPROVAL
// Ek bekleme süresi de sona erdi.
// Artık vekillerden onay alınması gerekiyor.
//
// RELEASED
// Gerekli vekil onayları tamamlandı.
// İlgili emanetlerin alıcılara açılabileceği aşama.
// =============================================================

enum class DeadMansSwitchPhase {

    ACTIVE,

    REMINDER,

    WAITING,

    TRUSTEE_APPROVAL,

    RELEASED
}


// =============================================================
// DEAD MAN'S SWITCH STATE
// =============================================================

data class DeadMansSwitchState(

    // Şu an sistem hangi aşamada?
    val phase: DeadMansSwitchPhase =
        DeadMansSwitchPhase.ACTIVE,

    // Bu kontrol döngüsünde kaç hatırlatma gönderildi?
    val remindersSent: Int =
        0,

    // Dead Man's Switch onayı veren vekiller.
    //
    // DİKKAT:
    // Bu liste TrustedContactVerification ile aynı şey değildir.
    //
    // Bir vekilin "Doğrulandı" olması:
    // kişinin kimliğinin / iletişim bilgisinin doğrulanmasıdır.
    //
    // Buradaki approval ise:
    // aktiflik kaybı oluştuğunda vekilin ayrıca verdiği süreç onayıdır.
    val approvedTrustedContactIds: Set<String> =
        emptySet(),

    // Süreci reddeden vekiller.
    val rejectedTrustedContactIds: Set<String> =
        emptySet(),

    // Sistem ilk kez normal ACTIVE durumundan çıktığı an.
    val triggeredAtMillis: Long? =
        null,

    // Gerekli onaylar tamamlanıp emanet erişimi açıldığı an.
    val releasedAtMillis: Long? =
        null
)


// =============================================================
// İLK DEAD MAN'S SWITCH STATE
// =============================================================

fun createInitialDeadMansSwitchState():
        DeadMansSwitchState {

    return DeadMansSwitchState(
        phase =
            DeadMansSwitchPhase.ACTIVE,

        remindersSent =
            0,

        approvedTrustedContactIds =
            emptySet(),

        rejectedTrustedContactIds =
            emptySet(),

        triggeredAtMillis =
            null,

        releasedAtMillis =
            null
    )
}


// =============================================================
// EK BEKLEME SÜRESİNİN BİTİŞ TARİHİ
//
// Örnek:
//
// Son aktiflik kontrolü: 12.11.2026
// Kontrol periyodu:      30 gün
//
// Normal kontrol tarihi:
// 12.12.2026
//
// Ek bekleme:
// 7 gün
//
// Vekil onayına geçilebilecek tarih:
// 19.12.2026
// =============================================================

fun calculateDeadMansSwitchWaitingEndMillis(
    settings: ActivityControlSettings
): Long {

    val nextActivityCheckMillis =
        calculateNextActivityCheckMillis(
            settings
        )


    val calendar =
        Calendar.getInstance()


    calendar.timeInMillis =
        nextActivityCheckMillis


    calendar.add(
        Calendar.DAY_OF_YEAR,
        settings.waitingPeriodDays
    )


    return calendar.timeInMillis
}


// =============================================================
// DEAD MAN'S SWITCH DURUMUNU HESAPLA
//
// Bu fonksiyon sistemin temel karar motorudur.
//
// Backend geldiğinde aynı mantık sunucu tarafında da
// uygulanabilecek şekilde bağımsız tutulmuştur.
// =============================================================

fun evaluateDeadMansSwitchPhase(
    settings: ActivityControlSettings,
    state: DeadMansSwitchState,
    nowMillis: Long =
        System.currentTimeMillis()
): DeadMansSwitchPhase {

    // ---------------------------------------------------------
    // NORMAL AKTİFLİK KONTROL TARİHİ
    // ---------------------------------------------------------

    val nextActivityCheckMillis =
        calculateNextActivityCheckMillis(
            settings
        )


    // ---------------------------------------------------------
    // EK BEKLEME SÜRESİNİN BİTİŞİ
    // ---------------------------------------------------------

    val waitingEndMillis =
        calculateDeadMansSwitchWaitingEndMillis(
            settings
        )


    // ---------------------------------------------------------
    // 1. KULLANICI HÂLÂ NORMAL SÜRE İÇİNDE
    // ---------------------------------------------------------

    if (
        nowMillis <
        nextActivityCheckMillis
    ) {

        return DeadMansSwitchPhase.ACTIVE
    }


    // ---------------------------------------------------------
    // 2. EK BEKLEME SÜRESİ DE TAMAMLANDI
    //
    // Bu noktadan sonra hatırlatma sayısına bakılmaz.
    // Süre tamamen dolduğu için vekil onayı aşamasına geçilir.
    // ---------------------------------------------------------

    if (
        nowMillis >=
        waitingEndMillis
    ) {

        return if (
            state
                .approvedTrustedContactIds
                .size >=
            settings.requiredApprovals
        ) {

            DeadMansSwitchPhase.RELEASED

        } else {

            DeadMansSwitchPhase.TRUSTEE_APPROVAL
        }
    }


    // ---------------------------------------------------------
    // 3. HÂLÂ GÖNDERİLECEK HATIRLATMA VAR
    // ---------------------------------------------------------

    if (
        state.remindersSent <
        settings.reminderCount
    ) {

        return DeadMansSwitchPhase.REMINDER
    }


    // ---------------------------------------------------------
    // 4. HATIRLATMALAR TAMAMLANDI
    //
    // Fakat ek bekleme süresi henüz bitmedi.
    // ---------------------------------------------------------

    return DeadMansSwitchPhase.WAITING
}


// =============================================================
// STATE'İ GÜNCEL DURUMLA YENİLE
// =============================================================

fun refreshDeadMansSwitchState(
    settings: ActivityControlSettings,
    state: DeadMansSwitchState,
    nowMillis: Long =
        System.currentTimeMillis()
): DeadMansSwitchState {

    val newPhase =
        evaluateDeadMansSwitchPhase(
            settings =
                settings,

            state =
                state,

            nowMillis =
                nowMillis
        )


    // ---------------------------------------------------------
    // ACTIVE -> BAŞKA BİR AŞAMAYA İLK GEÇİŞ
    // ---------------------------------------------------------

    val newTriggeredAtMillis =

        if (
            state.triggeredAtMillis == null &&
            newPhase !=
            DeadMansSwitchPhase.ACTIVE
        ) {

            nowMillis

        } else {

            state.triggeredAtMillis
        }


    // ---------------------------------------------------------
    // RELEASED AŞAMASINA İLK GEÇİŞ
    // ---------------------------------------------------------

    val newReleasedAtMillis =

        if (
            state.releasedAtMillis == null &&
            newPhase ==
            DeadMansSwitchPhase.RELEASED
        ) {

            nowMillis

        } else {

            state.releasedAtMillis
        }


    return state.copy(

        phase =
            newPhase,

        triggeredAtMillis =
            newTriggeredAtMillis,

        releasedAtMillis =
            newReleasedAtMillis
    )
}


// =============================================================
// KULLANICI "ŞİMDİ AKTİFİM" DEDİĞİNDE
//
// Yeni bir kontrol döngüsü başlar.
//
// Önceki:
// - hatırlatma sayısı
// - vekil onayları
// - retler
// - tetiklenme zamanı
// - açılma zamanı
//
// temizlenir.
// =============================================================

fun resetDeadMansSwitchState():
        DeadMansSwitchState {

    return createInitialDeadMansSwitchState()
}