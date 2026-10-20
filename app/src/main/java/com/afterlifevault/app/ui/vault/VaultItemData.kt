package com.afterlifevault.app.ui.vault


data class VaultItemUiModel(
    val id: String,
    val title: String,
    val type: String,
    val date: String,
    val shortLabel: String,
    val description: String,
    val content: String,
    val recipient: String? = null,
    val fileName: String? = null,
    val status: String = "Güvende"
)


val demoVaultItems = listOf(

    VaultItemUiModel(
        id = "vault_1",
        title = "Anneme Mektup",
        type = "Özel Mesaj",
        date = "12.09.2026",
        shortLabel = "M",
        description = "Anneme bırakılan özel mesaj.",
        content =
            "Canım annem,\n\n" +
                    "Bu mesaj sana ulaştığında bilmeni istediğim bazı şeyler var. " +
                    "Hayatım boyunca yanımda olduğun, beni desteklediğin ve her zor " +
                    "anımda bana güç verdiğin için sana teşekkür ederim.\n\n" +
                    "Birlikte geçirdiğimiz güzel zamanların benim için ne kadar " +
                    "değerli olduğunu her zaman bilmeni isterim.\n\n" +
                    "Seni çok seviyorum.",
        recipient = "Ayşe Şen"
    ),

    VaultItemUiModel(
        id = "vault_2",
        title = "Tapu Belgesi",
        type = "Belge",
        date = "05.08.2026",
        shortLabel = "B",
        description = "Önemli mülkiyet belgesinin güvenli kopyası.",
        content =
            "Bu emanet, gerektiğinde yetkilendirilmiş alıcının erişebilmesi " +
                    "için kasaya eklenen tapu belgesini içermektedir.",
        recipient = "Yetkili Alıcı",
        fileName = "tapu_belgesi.pdf"
    ),

    VaultItemUiModel(
        id = "vault_3",
        title = "Sosyal Medya Talimatları",
        type = "Dijital Hesap",
        date = "20.07.2026",
        shortLabel = "D",
        description = "Dijital hesaplar için bırakılan kullanım talimatları.",
        content =
            "Sosyal medya hesaplarım için doğrudan parola saklanmamaktadır. " +
                    "Bu emanet, hesaplarla ilgili hangi işlemlerin yapılmasını " +
                    "istediğimi açıklayan talimatları içermektedir.",
        recipient = "Yetkili Alıcı"
    ),

    VaultItemUiModel(
        id = "vault_4",
        title = "Sigorta Poliçesi",
        type = "Sigorta",
        date = "14.07.2026",
        shortLabel = "S",
        description = "Sigorta poliçesine ait güvenli belge.",
        content =
            "Acil durumda başvurulması gereken sigorta poliçesi ve ilgili " +
                    "bilgiler bu emanet içerisinde saklanmaktadır.",
        recipient = "Yetkili Alıcı",
        fileName = "sigorta_policesi.pdf"
    ),

    VaultItemUiModel(
        id = "vault_5",
        title = "Acil Durum Notu",
        type = "Özel Not",
        date = "02.07.2026",
        shortLabel = "N",
        description = "Acil durumda okunması için bırakılan not.",
        content =
            "Bu not yalnızca belirlenen güvenlik koşulları tamamlandığında " +
                    "yetkilendirilmiş kişiye açılmalıdır. Öncelikle ailemle " +
                    "iletişime geçilmesini istiyorum.",
        recipient = "Yetkili Alıcı"
    ),

    VaultItemUiModel(
        id = "vault_6",
        title = "Kripto Talimatı",
        type = "Finans",
        date = "27.06.2026",
        shortLabel = "K",
        description = "Dijital varlıklarla ilgili erişim ve işlem talimatları.",
        content =
            "Bu kayıt doğrudan özel anahtar veya parola içermez. Dijital " +
                    "varlıklara ilişkin izlenmesi gereken adımlar ve gerekli " +
                    "iletişim bilgileri açıklanmaktadır.",
        recipient = "Yetkili Alıcı"
    ),

    VaultItemUiModel(
        id = "vault_7",
        title = "Abonelik Listesi",
        type = "Abonelik",
        date = "18.06.2026",
        shortLabel = "A",
        description = "Takip edilmesi gereken aboneliklere ait talimatlar.",
        content =
            "Aktif aboneliklerimin kontrol edilmesi ve gerekli olanların " +
                    "sonlandırılması için hazırlanmış açıklamaları içerir.",
        recipient = "Yetkili Alıcı"
    ),

    VaultItemUiModel(
        id = "vault_8",
        title = "Özel Video Mesajı",
        type = "Video",
        date = "10.06.2026",
        shortLabel = "V",
        description = "Belirlenen alıcı için bırakılan özel video.",
        content =
            "Bu video yalnızca belirlenen erişim koşulları tamamlandıktan " +
                    "sonra yetkilendirilmiş alıcı tarafından görüntülenebilir.",
        recipient = "Yetkili Alıcı",
        fileName = "ozel_video_mesaji.mp4"
    ),

    VaultItemUiModel(
        id = "vault_9",
        title = "Avukat İletişim Bilgisi",
        type = "İletişim",
        date = "01.06.2026",
        shortLabel = "İ",
        description = "Gerekli durumda iletişime geçilecek hukuk danışmanı.",
        content =
            "Acil veya hukuki bir durumda öncelikle belirtilen hukuk " +
                    "danışmanı ile iletişime geçilmesi için bırakılmış bilgidir.",
        recipient = "Yetkili Alıcı"
    ),

    VaultItemUiModel(
        id = "vault_10",
        title = "Banka Talimatı",
        type = "Finans",
        date = "25.05.2026",
        shortLabel = "F",
        description = "Finansal hesaplarla ilgili işlem talimatları.",
        content =
            "Bu emanet banka parolası içermez. Gerekli durumda hangi banka " +
                    "ile iletişime geçileceği ve hangi işlemlerin takip edilmesi " +
                    "gerektiğine ilişkin talimatları içerir.",
        recipient = "Yetkili Alıcı"
    )
)


fun findDemoVaultItem(
    id: String
): VaultItemUiModel? {

    return demoVaultItems.firstOrNull {
        it.id == id
    }
}