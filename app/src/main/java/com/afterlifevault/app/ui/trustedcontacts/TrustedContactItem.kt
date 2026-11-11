package com.afterlifevault.app.ui.trustedcontacts

import com.afterlifevault.app.ui.vault.VaultItemUiModel


// =============================================================
// VEKİL VERİ MODELİ
// =============================================================

data class TrustedContactItem(
    val id: String,
    val fullName: String,
    val email: String,
    val relationship: String,
    val note: String,
    val verificationStatus: String,
    val date: String,

    // ---------------------------------------------------------
    // Vekile atanmış emanetlerin benzersiz ID'leri.
    //
    // Burada emanet başlığı tutulmaz.
    //
    // Örneğin:
    //
    // vault_2  -> Tapu Belgesi / Elif Temiz
    // vault_11 -> Tapu Belgesi / Resul Yılmaz
    //
    // İkisinin başlığı aynı olsa bile ID farklı olduğu için
    // sistem doğru emaneti ayırt eder.
    // ---------------------------------------------------------

    val assignedVaultItemIds: List<String>
)


// =============================================================
// VEKİL YAKINLIK / İLİŞKİ SEÇENEKLERİ
// =============================================================

object TrustedContactRelationships {

    val items = listOf(
        "Aile",
        "Eş",
        "Kardeş",
        "Arkadaş",
        "Avukat",
        "Diğer"
    )
}


// =============================================================
// VEKİL DOĞRULAMA DURUMLARI
// =============================================================

object TrustedContactVerification {

    const val VERIFIED =
        "Doğrulandı"

    const val PENDING =
        "Doğrulanmadı"
}


// =============================================================
// EMANET TÜRÜNÜ VEKİL EKRANINDA GÖSTERİLECEK
// KATEGORİ BAŞLIĞINA DÖNÜŞTÜRÜR
//
// Kasam tarafındaki gerçek emanet modeli VaultItemUiModel'dir.
// Burada ikinci bir emanet modeli oluşturmuyoruz.
// =============================================================

fun trustedContactVaultCategory(
    vaultItem: VaultItemUiModel
): String {

    return when (
        vaultItem.type
    ) {

        "Son İstek" ->
            "Son İstekler"

        "Özel Mesaj" ->
            "Mesajlar"

        "Video",
        "Fotoğraf",
        "Fotoğraf / Video" ->
            "Fotoğraf / Video"

        "Belge" ->
            "Belgeler"

        "Finans" ->
            "Finansal Bilgiler"

        "Dijital Hesap" ->
            "Dijital Hesaplar"

        "Abonelik" ->
            "Abonelikler"

        "Sigorta" ->
            "Sigorta"

        "Özel Not",
        "İletişim" ->
            "Diğer"

        else ->
            vaultItem.type
    }
}