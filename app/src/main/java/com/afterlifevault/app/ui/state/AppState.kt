package com.afterlifevault.app.ui.state

import androidx.compose.runtime.Composable
import com.afterlifevault.app.security.LocalDraftSnapshot
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.afterlifevault.app.ui.activitycontrol.ActivityControlSettings
import com.afterlifevault.app.ui.activitycontrol.createInitialActivityControlSettings
import com.afterlifevault.app.ui.deadmansswitch.DeadMansSwitchPhase
import com.afterlifevault.app.ui.deadmansswitch.DeadMansSwitchState
import com.afterlifevault.app.ui.deadmansswitch.createInitialDeadMansSwitchState
import com.afterlifevault.app.ui.deadmansswitch.refreshDeadMansSwitchState
import com.afterlifevault.app.ui.deadmansswitch.resetDeadMansSwitchState
import com.afterlifevault.app.ui.digitalaccounts.DigitalAccountItem
import com.afterlifevault.app.ui.documents.DocumentAttachment
import com.afterlifevault.app.ui.documents.DocumentItem
import com.afterlifevault.app.ui.financial.FinancialItem
import com.afterlifevault.app.ui.insurance.InsuranceItem
import com.afterlifevault.app.ui.lastwishes.LastWishItem
import com.afterlifevault.app.ui.media.MediaAttachment
import com.afterlifevault.app.ui.media.MediaItem
import com.afterlifevault.app.ui.other.OtherItem
import com.afterlifevault.app.ui.subscriptions.SubscriptionItem
import com.afterlifevault.app.ui.trustedcontacts.TrustedContactItem
import com.afterlifevault.app.ui.trustedcontacts.TrustedContactVerification
import com.afterlifevault.app.ui.vault.VaultItemUiModel
import com.afterlifevault.app.ui.vault.demoVaultItems


class AppState(
    private val includeDemoData: Boolean = true,
    initialMedia: List<MediaItem> = emptyList(),
    private val saveDrafts: ((String, List<Any>) -> Boolean)? = null,
    drafts: LocalDraftSnapshot = LocalDraftSnapshot(),
    private val saveMedia: ((List<MediaItem>) -> Boolean)? = null,
) {
    private inline fun <T> demoList(seed: SnapshotStateList<T>.() -> Unit): SnapshotStateList<T> =
        mutableStateListOf<T>().apply { if (includeDemoData) seed() }


    // =========================================================
    // TÜM EMANETLER
    // =========================================================

    val vaultItems =
        demoList<VaultItemUiModel> {

            addAll(
                demoVaultItems
            )


            // =================================================
            // MESAJ DEMO KAYITLARI
            // =================================================

            if (
                none {
                    it.id == "vault_message_2"
                }
            ) {

                add(
                    VaultItemUiModel(
                        id = "vault_message_2",
                        title = "Kardeşime Mesaj",
                        type = "Özel Mesaj",
                        date = "02.09.2026",
                        shortLabel = "M",

                        description =
                            "Kardeşime bırakılan özel mesaj.",

                        content =
                            "Canım kardeşim,\n\n" +
                                    "Her zaman yanında olduğumu ve seninle gurur " +
                                    "duyduğumu bilmeni isterim. Hayatın boyunca kendi " +
                                    "kararlarını verirken güçlü ol ve seni mutlu eden " +
                                    "şeylerin peşinden git.\n\n" +
                                    "Birbirimize kattığımız güzel anıları her zaman " +
                                    "hatırlamanı istiyorum.",

                        recipient = "Elif Temiz",
                        status = "Güvende"
                    )
                )
            }


            if (
                none {
                    it.id == "vault_message_3"
                }
            ) {

                add(
                    VaultItemUiModel(
                        id = "vault_message_3",
                        title = "Acil Durumda Okunacak Not",
                        type = "Özel Mesaj",
                        date = "26.08.2026",
                        shortLabel = "M",

                        description =
                            "Acil durumda yetkili kişi tarafından okunması için bırakılan özel mesaj.",

                        content =
                            "Bu not yalnızca belirlediğim güvenlik koşulları " +
                                    "gerçekleştiğinde açılmalıdır.\n\n" +
                                    "Öncelikle ailemle iletişime geçilmesini ve gerekli " +
                                    "belgelerin kasamdaki ilgili bölümlerden kontrol " +
                                    "edilmesini istiyorum.\n\n" +
                                    "Bu bilgiler yalnızca yetkilendirilmiş kişiler " +
                                    "tarafından kullanılmalıdır.",

                        recipient = "Yetkili Alıcı",
                        status = "Güvende"
                    )
                )
            }
        }


    // =========================================================
    // BELGELER
    // =========================================================

    val documents =
        demoList<DocumentItem> {

            add(
                DocumentItem(
                    id = "vault_2",
                    title = "Ev Tapusu",
                    recipient = "Elif Temiz",

                    description =
                        "Beylikdüzü'ndeki eve ait tapu belgesi. " +
                                "Gerekli durumda ilgili alıcı tarafından " +
                                "erişilmesi için saklanmaktadır.",

                    date = "18.10.2026",

                    attachments =
                        listOf(
                            DocumentAttachment(
                                fileName = "ev_tapusu.pdf",
                                mimeType = "application/pdf",
                                sizeBytes =
                                    3L * 1024L * 1024L
                            )
                        )
                )
            )


            add(
                DocumentItem(
                    id = "document_2",
                    title = "Araç Ruhsatı",
                    recipient = "Yetkili Alıcı",

                    description =
                        "Araca ait ruhsat belgesi ve gerekli " +
                                "durumlarda izlenecek işlemler.",

                    date = "11.10.2026",

                    attachments =
                        listOf(
                            DocumentAttachment(
                                fileName =
                                    "arac_ruhsati_on.jpg",

                                mimeType =
                                    "image/jpeg",

                                sizeBytes =
                                    2L * 1024L * 1024L
                            ),

                            DocumentAttachment(
                                fileName =
                                    "arac_ruhsati_arka.jpg",

                                mimeType =
                                    "image/jpeg",

                                sizeBytes =
                                    2L * 1024L * 1024L
                            )
                        )
                )
            )


            add(
                DocumentItem(
                    id = "document_3",
                    title = "Özel Sigorta Belgesi",
                    recipient = "Elif Temiz",

                    description =
                        "Özel sağlık sigortasına ait poliçe " +
                                "ve gerekli açıklamalar.",

                    date = "03.10.2026",

                    attachments =
                        listOf(
                            DocumentAttachment(
                                fileName =
                                    "sigorta_policesi.pdf",

                                mimeType =
                                    "application/pdf",

                                sizeBytes =
                                    1L * 1024L * 1024L
                            )
                        )
                )
            )


            add(
                DocumentItem(
                    id = "document_4",
                    title = "Önemli Belge Talimatı",
                    recipient = "Yetkili Alıcı",

                    description =
                        "Evde bulunan fiziksel evrakların " +
                                "konumu ve yapılması gereken işlemler " +
                                "hakkındaki yazılı açıklama.",

                    date = "28.09.2026",

                    attachments =
                        emptyList()
                )
            )


            add(
                DocumentItem(
                    id = "vault_11",
                    title = "Tapu Belgesi",
                    recipient = "Resul Yılmaz",

                    description =
                        "Çatalca'daki taşınmaza ait tapu belgesi.",

                    date = "04.11.2026",

                    attachments =
                        listOf(
                            DocumentAttachment(
                                fileName =
                                    "catalca_tapu_belgesi.pdf",

                                mimeType =
                                    "application/pdf",

                                sizeBytes =
                                    1L * 1024L * 1024L
                            )
                        )
                )
            )
        }


    // =========================================================
    // FİNANSAL BİLGİLER
    // =========================================================

    val financialItems =
        demoList<FinancialItem> {

            add(
                FinancialItem(
                    id = "vault_6",
                    title = "Kripto Talimatı",
                    financialType = "Kasa / Varlık",
                    institution = "Dijital Varlık",

                    accountInfo =
                        "Varlık bilgileri güvenli talimat içinde saklanmaktadır.",

                    recipient =
                        "Yetkili Alıcı",

                    instructions =
                        "Bu dijital varlıklarla ilgili işlem yalnızca " +
                                "gerekli güvenlik ve doğrulama süreci tamamlandıktan " +
                                "sonra yapılmalıdır.",

                    date =
                        "27.06.2026"
                )
            )


            add(
                FinancialItem(
                    id = "vault_10",
                    title = "Banka Talimatı",
                    financialType = "Banka Hesabı",
                    institution = "Banka",

                    accountInfo =
                        "Hesaba ilişkin temel bilgi ve işlem talimatı.",

                    recipient =
                        "Resul Yılmaz",

                    instructions =
                        "Gerekli durumda banka ile iletişime geçilerek " +
                                "kasada belirtilen talimatlar uygulanmalıdır.",

                    date =
                        "25.05.2026"
                )
            )
        }


    // =========================================================
    // DİJİTAL HESAPLAR
    // =========================================================

    val digitalAccounts =
        demoList<DigitalAccountItem> {

            add(
                DigitalAccountItem(
                    id = "digital_1",
                    title = "Google Hesabım",
                    platform = "Google",
                    accountIdentifier = "melike@example.com",
                    recipient = "Elif Temiz",

                    instructions =
                        "Bu hesaba ilişkin gerekli işlemler yalnızca " +
                                "yetkilendirilmiş kişi tarafından yapılmalıdır. " +
                                "Şifre veya doğrulama kodu bu alanda saklanmamalıdır.",

                    date =
                        "22.10.2026"
                )
            )


            add(
                DigitalAccountItem(
                    id = "vault_3",
                    title = "Sosyal Medya Talimatları",
                    platform = "Instagram",
                    accountIdentifier = "@melike",
                    recipient = "Ailem",

                    instructions =
                        "Gerekli durumda sosyal medya hesabımla ilgili " +
                                "işlemler bu talimat doğrultusunda yapılmalıdır. " +
                                "Şifre veya iki aşamalı doğrulama kodu burada saklanmamalıdır.",

                    date =
                        "15.10.2026"
                )
            )


            add(
                DigitalAccountItem(
                    id = "digital_3",
                    title = "GitHub Hesabım",
                    platform = "GitHub",
                    accountIdentifier = "Meliketmz",
                    recipient = "Yetkili Alıcı",

                    instructions =
                        "Gerekli durumda hesabın ve projelerin durumu " +
                                "kontrol edilerek bu talimatlara göre işlem yapılmalıdır. " +
                                "Şifre veya kurtarma kodu bu alanda saklanmamalıdır.",

                    date =
                        "09.10.2026"
                )
            )
        }


    // =========================================================
    // ABONELİKLER
    // =========================================================

    val subscriptions =
        demoList<SubscriptionItem> {

            add(
                SubscriptionItem(
                    id = "vault_7",
                    title = "Netflix Aboneliğim",
                    service = "Netflix",
                    subscriptionType = "Dijital Platform",
                    accountIdentifier = "melike@example.com",
                    recipient = "Ailem",

                    billingInfo =
                        "Aylık olarak yenilenmektedir.",

                    instructions =
                        "Gerekli durumda aboneliğin devam ettirilmesine " +
                                "veya iptal edilmesine bu talimata göre karar verilmelidir. " +
                                "Ödeme kartı veya parola bilgileri burada saklanmamalıdır.",

                    date =
                        "25.10.2026"
                )
            )
        }


    // =========================================================
    // SİGORTA
    // =========================================================

    val insuranceItems =
        demoList<InsuranceItem> {

            add(
                InsuranceItem(
                    id = "vault_4",
                    title = "Sigorta Poliçesi",
                    company = "Allianz",
                    insuranceType = "Sağlık Sigortası",
                    policyNumber = "POL-2026-001",
                    insuredPerson = "Melike Temiz",
                    recipient = "Elif Temiz",

                    validityInfo =
                        "Poliçe geçerlilik bilgileri sigorta şirketi üzerinden kontrol edilmelidir.",

                    instructions =
                        "Gerekli durumda Allianz ile iletişime geçilerek " +
                                "poliçenin güncel durumu kontrol edilmelidir. " +
                                "Yetkilendirilmiş kişi gerekli işlemleri bu bilgi " +
                                "doğrultusunda gerçekleştirmelidir.",

                    date =
                        "14.07.2026"
                )
            )


            add(
                InsuranceItem(
                    id = "insurance_2",
                    title = "Araç Sigortası",
                    company = "AXA Sigorta",
                    insuranceType = "Araç Sigortası",
                    policyNumber = "AXA-2026-002",
                    insuredPerson = "Melike Temiz",
                    recipient = "Yetkili Alıcı",

                    validityInfo =
                        "Araç sigortasının güncel geçerlilik tarihi şirket üzerinden kontrol edilmelidir.",

                    instructions =
                        "Araçla ilgili gerekli durumda AXA Sigorta ile " +
                                "iletişime geçilmeli ve poliçe bilgileri üzerinden " +
                                "gerekli süreç takip edilmelidir.",

                    date =
                        "06.10.2026"
                )
            )
        }


    // =========================================================
    // SON İSTEKLER
    // =========================================================

    val lastWishes =
        demoList<LastWishItem> {

            add(
                LastWishItem(
                    id = "vault_12",
                    title = "Aileme Son İsteklerim",
                    recipient = "Ailem",
                    date = "18.10.2026",
                    category = "Son İstek",

                    content =
                        "Ailem için bırakmak istediğim bazı önemli isteklerim var.\n\n" +
                                "Öncelikle herkesin birbirine destek olmaya devam etmesini " +
                                "ve önemli kararların birlikte alınmasını istiyorum.\n\n" +
                                "Kasamda bulunan diğer emanetlerin de yalnızca ilgili kişiler " +
                                "tarafından değerlendirilmesini rica ediyorum."
                )
            )


            add(
                LastWishItem(
                    id = "last_wish_2",
                    title = "Kişisel Eşyalarım Hakkında",
                    recipient = "Elif Temiz",
                    date = "05.10.2026",
                    category = "Kişisel Talimat",

                    content =
                        "Benim için manevi değeri bulunan kişisel eşyalarımın " +
                                "aile içerisinde saklanmasını istiyorum.\n\n" +
                                "Özellikle özel olarak belirttiğim eşyaların ilgili " +
                                "kişilere ulaştırılmasını rica ediyorum."
                )
            )
        }


    // =========================================================
    // FOTOĞRAF / VİDEO
    // =========================================================

    val mediaItems =
        demoList<MediaItem> {

            add(
                MediaItem(
                    id =
                        "media_1",

                    title =
                        "Aile Fotoğrafları",

                    recipient =
                        "Elif Temiz",

                    description =
                        "Ailemizle birlikte geçirdiğimiz özel anlardan seçilmiş fotoğraflar.",

                    date =
                        "20.10.2026",

                    attachments =
                        listOf(
                            MediaAttachment(
                                fileName =
                                    "aile_fotografi.jpg",

                                mimeType =
                                    "image/jpeg",

                                sizeBytes =
                                    3L * 1024L * 1024L,

                                uriString =
                                    ""
                            )
                        )
                )
            )


            add(
                MediaItem(
                    id =
                        "vault_8",

                    title =
                        "Özel Video Mesajı",

                    recipient =
                        "Ailem",

                    description =
                        "Ailem için bırakılmış özel video mesajı.",

                    date =
                        "10.06.2026",

                    attachments =
                        listOf(
                            MediaAttachment(
                                fileName =
                                    "aile_video_mesaji.mp4",

                                mimeType =
                                    "video/mp4",

                                sizeBytes =
                                    24L * 1024L * 1024L,

                                uriString =
                                    ""
                            )
                        )
                )
            )
        }


    // =========================================================
    // DİĞER
    //
    // vault_5 ve vault_9 mevcut genel emanetlerle
    // birleştiriliyor.
    // =========================================================

    val otherItems =
        demoList<OtherItem> {

            add(
                OtherItem(
                    id =
                        "vault_5",

                    title =
                        "Acil Durum Notu",

                    itemType =
                        "Özel Talimat",

                    recipient =
                        "Ailem",

                    instructions =
                        "Acil bir durumda öncelikle ailemle iletişime " +
                                "geçilmesini ve kasamda bulunan ilgili belgelerin " +
                                "kontrol edilmesini istiyorum.",

                    additionalNote =
                        "Bu talimat yalnızca gerekli güvenlik süreci " +
                                "tamamlandıktan sonra değerlendirilmelidir.",

                    date =
                        "02.07.2026"
                )
            )


            add(
                OtherItem(
                    id =
                        "vault_9",

                    title =
                        "Avukat İletişim Bilgisi",

                    itemType =
                        "İletişim Bilgisi",

                    recipient =
                        "Yetkili Alıcı",

                    instructions =
                        "Gerekli hukuki işlemlerde öncelikle belirtilen " +
                                "avukatla iletişime geçilmelidir.",

                    additionalNote =
                        "İletişim bilgilerinin güncelliği işlem öncesinde " +
                                "kontrol edilmelidir.",

                    date =
                        "01.06.2026"
                )
            )
        }


    // =========================================================
    // AKTİFLİK KONTROLÜ
    //
    // Bu state uygulama açık kaldığı sürece ortak olarak korunur.
    // Backend / kalıcı veri katmanı bağlandığında aynı ayarlar
    // sunucu veya veritabanından yüklenecektir.
    // =========================================================

    var activityControlSettings by
    mutableStateOf(
        createInitialActivityControlSettings()
    )
        private set


    // =========================================================
    // DEAD MAN'S SWITCH
    //
    // Aktiflik kontrolünden ayrı olarak sistemin güvenlik
    // sürecinde hangi aşamada olduğunu tutar.
    // =========================================================

    var deadMansSwitchState by
    mutableStateOf<DeadMansSwitchState>(
        createInitialDeadMansSwitchState()
    )
        private set


    // =========================================================
    // VEKİLLER
    // =========================================================

    val trustedContacts =
        demoList<TrustedContactItem> {

            add(
                TrustedContactItem(
                    id = "trusted_contact_1",
                    fullName = "Elif Temiz",
                    email = "elif@example.com",
                    relationship = "Aile",

                    note =
                        "Acil durum sürecinde iletişime geçilecek birincil vekil.",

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


            add(
                TrustedContactItem(
                    id = "trusted_contact_2",
                    fullName = "Resul Yılmaz",
                    email = "resul@example.com",
                    relationship = "Arkadaş",

                    note =
                        "Gerekli durumda ikinci vekil olarak iletişime geçilebilir.",

                    verificationStatus =
                        TrustedContactVerification.PENDING,

                    date =
                        "07.11.2026",

                    assignedVaultItemIds =
                        listOf(
                            "vault_10",
                            "vault_11"
                        )
                )
            )
        }


    // =========================================================
    // BAŞLANGIÇ SENKRONİZASYONU
    // =========================================================

    init {
        mediaItems.addAll(initialMedia)
        vaultItems.addAll(drafts.messages)
        documents.addAll(drafts.documents)
        financialItems.addAll(drafts.financial)
        digitalAccounts.addAll(drafts.accounts)
        subscriptions.addAll(drafts.subscriptions)
        insuranceItems.addAll(drafts.insurance)
        lastWishes.addAll(drafts.wishes)
        otherItems.addAll(drafts.other)

        documents.forEach {

            upsertVaultItem(
                it.toVaultItemUiModel()
            )
        }


        financialItems.forEach {

            upsertVaultItem(
                it.toVaultItemUiModel()
            )
        }


        digitalAccounts.forEach {

            upsertVaultItem(
                it.toVaultItemUiModel()
            )
        }


        subscriptions.forEach {

            upsertVaultItem(
                it.toVaultItemUiModel()
            )
        }


        insuranceItems.forEach {

            upsertVaultItem(
                it.toVaultItemUiModel()
            )
        }


        lastWishes.forEach {

            upsertVaultItem(
                it.toVaultItemUiModel()
            )
        }


        mediaItems.forEach {

            upsertVaultItem(
                it.toVaultItemUiModel()
            )
        }


        otherItems.forEach {

            upsertVaultItem(
                it.toVaultItemUiModel()
            )
        }
    }


    // =========================================================
    // GENEL EMANET
    // =========================================================

    fun upsertVaultItem(
        item: VaultItemUiModel
    ): Boolean {
        if (item.type == "Özel Mesaj" && !persistDraft("messages",
                vaultItems.filter { it.type == "Özel Mesaj" }, item, item.id) { it.id }) return false

        val index =
            vaultItems.indexOfFirst {

                it.id ==
                        item.id
            }


        if (
            index >= 0
        ) {

            vaultItems[index] =
                item

        } else {

            vaultItems.add(
                0,
                item
            )
        }
        return true
    }


    fun removeVaultItem(
        vaultItemId: String
    ): Boolean {
        val messages = vaultItems.filter { it.type == "Özel Mesaj" }
        if (messages.any { it.id == vaultItemId } &&
            saveDrafts?.invoke("messages", messages.filterNot { it.id == vaultItemId }) == false) return false

        vaultItems.removeAll {

            it.id ==
                    vaultItemId
        }


        trustedContacts.forEachIndexed {
                index,
                contact ->

            if (
                vaultItemId in
                contact.assignedVaultItemIds
            ) {

                trustedContacts[index] =

                    contact.copy(

                        assignedVaultItemIds =
                            contact
                                .assignedVaultItemIds
                                .filterNot {

                                    it ==
                                            vaultItemId
                                }
                    )
            }
        }
        return true
    }

    private fun <T : Any> persistDraft(
        section: String, current: List<T>, item: T, id: String, itemId: (T) -> String,
    ): Boolean {
        val save = saveDrafts ?: return true
        val updated = current.toMutableList()
        val index = updated.indexOfFirst { itemId(it) == id }
        if (index >= 0) updated[index] = item else updated.add(0, item)
        return save(section, updated)
    }

    // =========================================================
    // BELGELER
    // =========================================================

    fun upsertDocument(
        document: DocumentItem
    ): Boolean {
        if (!persistDraft("documents", documents, document, document.id) { it.id }) return false

        val index =
            documents.indexOfFirst {
                it.id == document.id
            }


        if (
            index >= 0
        ) {

            documents[index] =
                document

        } else {

            documents.add(
                0,
                document
            )
        }


        upsertVaultItem(
            document.toVaultItemUiModel()
        )
        return true
    }


    fun removeDocument(
        documentId: String
    ): Boolean {
        if (saveDrafts?.invoke("documents", documents.filterNot { it.id == documentId }) == false) return false

        documents.removeAll {
            it.id == documentId
        }

        removeVaultItem(
            documentId
        )
        return true
    }


    // =========================================================
    // FİNANSAL
    // =========================================================

    fun upsertFinancialItem(
        financialItem: FinancialItem
    ): Boolean {
        if (!persistDraft("financial", financialItems, financialItem, financialItem.id) { it.id }) return false

        val index =
            financialItems.indexOfFirst {
                it.id == financialItem.id
            }


        if (
            index >= 0
        ) {

            financialItems[index] =
                financialItem

        } else {

            financialItems.add(
                0,
                financialItem
            )
        }


        upsertVaultItem(
            financialItem.toVaultItemUiModel()
        )
        return true
    }


    fun removeFinancialItem(
        financialItemId: String
    ): Boolean {
        if (saveDrafts?.invoke("financial", financialItems.filterNot { it.id == financialItemId }) == false) return false

        financialItems.removeAll {
            it.id == financialItemId
        }

        removeVaultItem(
            financialItemId
        )
        return true
    }


    // =========================================================
    // DİJİTAL HESAPLAR
    // =========================================================

    fun upsertDigitalAccount(
        digitalAccount: DigitalAccountItem
    ): Boolean {
        if (!persistDraft("accounts", digitalAccounts, digitalAccount, digitalAccount.id) { it.id }) return false

        val index =
            digitalAccounts.indexOfFirst {
                it.id == digitalAccount.id
            }


        if (
            index >= 0
        ) {

            digitalAccounts[index] =
                digitalAccount

        } else {

            digitalAccounts.add(
                0,
                digitalAccount
            )
        }


        upsertVaultItem(
            digitalAccount.toVaultItemUiModel()
        )
        return true
    }


    fun removeDigitalAccount(
        digitalAccountId: String
    ): Boolean {
        if (saveDrafts?.invoke("accounts", digitalAccounts.filterNot { it.id == digitalAccountId }) == false) return false

        digitalAccounts.removeAll {
            it.id == digitalAccountId
        }

        removeVaultItem(
            digitalAccountId
        )
        return true
    }


    // =========================================================
    // ABONELİK
    // =========================================================

    fun upsertSubscription(
        subscription: SubscriptionItem
    ): Boolean {
        if (!persistDraft("subscriptions", subscriptions, subscription, subscription.id) { it.id }) return false

        val index =
            subscriptions.indexOfFirst {
                it.id == subscription.id
            }


        if (
            index >= 0
        ) {

            subscriptions[index] =
                subscription

        } else {

            subscriptions.add(
                0,
                subscription
            )
        }


        upsertVaultItem(
            subscription.toVaultItemUiModel()
        )
        return true
    }


    fun removeSubscription(
        subscriptionId: String
    ): Boolean {
        if (saveDrafts?.invoke("subscriptions", subscriptions.filterNot { it.id == subscriptionId }) == false) return false

        subscriptions.removeAll {
            it.id == subscriptionId
        }

        removeVaultItem(
            subscriptionId
        )
        return true
    }


    // =========================================================
    // SİGORTA
    // =========================================================

    fun upsertInsurance(
        insurance: InsuranceItem
    ): Boolean {
        if (!persistDraft("insurance", insuranceItems, insurance, insurance.id) { it.id }) return false

        val index =
            insuranceItems.indexOfFirst {
                it.id == insurance.id
            }


        if (
            index >= 0
        ) {

            insuranceItems[index] =
                insurance

        } else {

            insuranceItems.add(
                0,
                insurance
            )
        }


        upsertVaultItem(
            insurance.toVaultItemUiModel()
        )
        return true
    }


    fun removeInsurance(
        insuranceId: String
    ): Boolean {
        if (saveDrafts?.invoke("insurance", insuranceItems.filterNot { it.id == insuranceId }) == false) return false

        insuranceItems.removeAll {
            it.id == insuranceId
        }

        removeVaultItem(
            insuranceId
        )
        return true
    }


    // =========================================================
    // SON İSTEKLER
    // =========================================================

    fun upsertLastWish(
        lastWish: LastWishItem
    ): Boolean {
        if (!persistDraft("wishes", lastWishes, lastWish, lastWish.id) { it.id }) return false

        val index =
            lastWishes.indexOfFirst {
                it.id == lastWish.id
            }


        if (
            index >= 0
        ) {

            lastWishes[index] =
                lastWish

        } else {

            lastWishes.add(
                0,
                lastWish
            )
        }


        upsertVaultItem(
            lastWish.toVaultItemUiModel()
        )
        return true
    }


    fun removeLastWish(
        lastWishId: String
    ): Boolean {
        if (saveDrafts?.invoke("wishes", lastWishes.filterNot { it.id == lastWishId }) == false) return false

        lastWishes.removeAll {
            it.id == lastWishId
        }

        removeVaultItem(
            lastWishId
        )
        return true
    }


    // =========================================================
    // FOTOĞRAF / VİDEO
    // =========================================================

    fun upsertMediaItem(
        mediaItem: MediaItem
    ): Boolean {
        val updated = mediaItems.toMutableList()
        val existing = updated.indexOfFirst { it.id == mediaItem.id }
        if (existing >= 0) updated[existing] = mediaItem else updated.add(0, mediaItem)
        if (saveMedia?.invoke(updated) == false) return false

        val index =
            mediaItems.indexOfFirst {
                it.id == mediaItem.id
            }


        if (
            index >= 0
        ) {

            mediaItems[index] =
                mediaItem

        } else {

            mediaItems.add(
                0,
                mediaItem
            )
        }


        upsertVaultItem(
            mediaItem.toVaultItemUiModel()
        )
        return true
    }


    fun removeMediaItem(
        mediaItemId: String
    ): Boolean {
        if (saveMedia?.invoke(mediaItems.filterNot { it.id == mediaItemId }) == false) return false

        mediaItems.removeAll {
            it.id == mediaItemId
        }

        removeVaultItem(
            mediaItemId
        )
        return true
    }


    // =========================================================
    // DİĞER
    // =========================================================

    fun upsertOtherItem(
        otherItem: OtherItem
    ): Boolean {
        if (!persistDraft("other", otherItems, otherItem, otherItem.id) { it.id }) return false

        val index =
            otherItems.indexOfFirst {
                it.id == otherItem.id
            }


        if (
            index >= 0
        ) {

            otherItems[index] =
                otherItem

        } else {

            otherItems.add(
                0,
                otherItem
            )
        }


        upsertVaultItem(
            otherItem.toVaultItemUiModel()
        )
        return true
    }


    fun removeOtherItem(
        otherItemId: String
    ): Boolean {
        if (saveDrafts?.invoke("other", otherItems.filterNot { it.id == otherItemId }) == false) return false

        otherItems.removeAll {
            it.id == otherItemId
        }

        removeVaultItem(
            otherItemId
        )
        return true
    }


    // =========================================================
    // AKTİFLİK KONTROLÜ AYARLARINI GÜNCELLE
    // =========================================================

    fun updateActivityControlSettings(
        settings: ActivityControlSettings
    ) {

        activityControlSettings =
            settings


        // Ayarlar değiştiğinde yeni kontrol ve bekleme sürelerine
        // göre Dead Man's Switch durumu tekrar değerlendirilir.
        refreshDeadMansSwitch()
    }


    // =========================================================
    // DEAD MAN'S SWITCH DURUMUNU YENİLE
    //
    // Bu fonksiyon herhangi bir ekran tarafından çağrılabilir.
    // Şimdilik frontend demo state'ini günceller. Backend geldiğinde
    // aynı karar sunucu tarafında da doğrulanacaktır.
    // =========================================================

    fun refreshDeadMansSwitch(
        nowMillis: Long =
            System.currentTimeMillis()
    ) {

        deadMansSwitchState =
            refreshDeadMansSwitchState(
                settings =
                    activityControlSettings,

                state =
                    deadMansSwitchState,

                nowMillis =
                    nowMillis
            )
    }


    // =========================================================
    // DEAD MAN'S SWITCH DEMO AŞAMASI SİMÜLE ET
    //
    // Bu fonksiyon yalnızca geliştirme / sunum demosu içindir.
    // Gerçek uygulamada faz geçişleri süreler ve backend
    // kontrolleri tarafından yapılacaktır.
    // =========================================================

    fun simulateDeadMansSwitchPhase(
        phase: DeadMansSwitchPhase
    ) {

        val nowMillis =
            System.currentTimeMillis()


        deadMansSwitchState =
            when (
                phase
            ) {

                DeadMansSwitchPhase.ACTIVE -> {

                    resetDeadMansSwitchState()
                }


                DeadMansSwitchPhase.REMINDER -> {

                    deadMansSwitchState.copy(
                        phase =
                            DeadMansSwitchPhase.REMINDER,

                        remindersSent =
                            0,

                        approvedTrustedContactIds =
                            emptySet(),

                        rejectedTrustedContactIds =
                            emptySet(),

                        triggeredAtMillis =
                            deadMansSwitchState.triggeredAtMillis
                                ?: nowMillis,

                        releasedAtMillis =
                            null
                    )
                }


                DeadMansSwitchPhase.WAITING -> {

                    deadMansSwitchState.copy(
                        phase =
                            DeadMansSwitchPhase.WAITING,

                        remindersSent =
                            activityControlSettings.reminderCount,

                        approvedTrustedContactIds =
                            emptySet(),

                        rejectedTrustedContactIds =
                            emptySet(),

                        triggeredAtMillis =
                            deadMansSwitchState.triggeredAtMillis
                                ?: nowMillis,

                        releasedAtMillis =
                            null
                    )
                }


                DeadMansSwitchPhase.TRUSTEE_APPROVAL -> {

                    deadMansSwitchState.copy(
                        phase =
                            DeadMansSwitchPhase.TRUSTEE_APPROVAL,

                        remindersSent =
                            activityControlSettings.reminderCount,

                        approvedTrustedContactIds =
                            emptySet(),

                        rejectedTrustedContactIds =
                            emptySet(),

                        triggeredAtMillis =
                            deadMansSwitchState.triggeredAtMillis
                                ?: nowMillis,

                        releasedAtMillis =
                            null
                    )
                }


                DeadMansSwitchPhase.RELEASED -> {

                    // RELEASED doğrudan simüle edilmez.
                    // Demo ekranında gerekli sayıda vekil onayı
                    // eklendiğinde sistem bu aşamaya geçer.
                    deadMansSwitchState
                }
            }
    }


    // =========================================================
    // DEMO VEKİL ONAYI EKLE
    //
    // Bu yalnızca demo amaçlı sentetik bir onaydır.
    // Gerçek vekil onayı ileride doğrulanmış vekilin kendi
    // erişim kodu / onay ekranından gelecektir.
    // =========================================================

    fun addDemoTrustedContactApproval() {

        if (
            deadMansSwitchState.phase !=
            DeadMansSwitchPhase.TRUSTEE_APPROVAL
        ) {

            return
        }


        val currentApprovalCount =
            deadMansSwitchState
                .approvedTrustedContactIds
                .size


        if (
            currentApprovalCount >=
            activityControlSettings.requiredApprovals
        ) {

            return
        }


        val demoApprovalId =
            "demo_approval_${currentApprovalCount + 1}"


        val updatedApprovals =
            deadMansSwitchState
                .approvedTrustedContactIds +
                    demoApprovalId


        val hasRequiredApprovals =
            updatedApprovals.size >=
                    activityControlSettings.requiredApprovals


        deadMansSwitchState =
            deadMansSwitchState.copy(
                phase =
                    if (
                        hasRequiredApprovals
                    ) {
                        DeadMansSwitchPhase.RELEASED
                    } else {
                        DeadMansSwitchPhase.TRUSTEE_APPROVAL
                    },

                approvedTrustedContactIds =
                    updatedApprovals,

                releasedAtMillis =
                    if (
                        hasRequiredApprovals
                    ) {
                        System.currentTimeMillis()
                    } else {
                        null
                    }
            )
    }


    // =========================================================
    // DEAD MAN'S SWITCH DEMO RESET
    // =========================================================

    fun resetDeadMansSwitchDemo() {

        deadMansSwitchState =
            resetDeadMansSwitchState()
    }


    // =========================================================
    // KULLANICI "ŞİMDİ AKTİFİM" DEDİĞİNDE
    //
    // 1. Son aktiflik zamanı şu an olarak güncellenir.
    // 2. Kontrol periyodu ve diğer kullanıcı ayarları korunur.
    // 3. Eski Dead Man's Switch döngüsü tamamen temizlenir ve
    //    sistem tekrar ACTIVE durumuna döner.
    // =========================================================

    fun markUserActive() {

        activityControlSettings =
            activityControlSettings.copy(
                lastActivityCheckMillis =
                    System.currentTimeMillis()
            )


        deadMansSwitchState =
            resetDeadMansSwitchState()
    }


    // =========================================================
    // VEKİLLER
    // =========================================================

    fun upsertTrustedContact(
        contact: TrustedContactItem
    ) {

        val index =
            trustedContacts.indexOfFirst {
                it.id == contact.id
            }


        if (
            index >= 0
        ) {

            trustedContacts[index] =
                contact

        } else {

            trustedContacts.add(
                0,
                contact
            )
        }
    }


    fun removeTrustedContact(
        contactId: String
    ) {

        trustedContacts.removeAll {
            it.id == contactId
        }
    }
}


// =============================================================
// DOCUMENT -> VAULT
// =============================================================

private fun DocumentItem.toVaultItemUiModel():
        VaultItemUiModel {

    return VaultItemUiModel(
        id = id,
        title = title,
        type = "Belge",
        date = date,
        shortLabel = "B",
        description = description,
        content = description,
        recipient = recipient,

        fileName =
            attachments
                .firstOrNull()
                ?.fileName,

        status = "Güvende"
    )
}


// =============================================================
// FINANCIAL -> VAULT
// =============================================================

private fun FinancialItem.toVaultItemUiModel():
        VaultItemUiModel {

    val descriptionText =

        listOf(
            financialType,
            institution
        )
            .filter {
                it.isNotBlank()
            }
            .joinToString(
                " • "
            )


    return VaultItemUiModel(
        id = id,
        title = title,
        type = "Finans",
        date = date,
        shortLabel = "F",

        description =
            if (
                descriptionText.isNotBlank()
            ) {
                descriptionText
            } else {
                "Finansal bilgi"
            },

        content = instructions,
        recipient = recipient,
        status = "Güvende"
    )
}


// =============================================================
// DIGITAL ACCOUNT -> VAULT
// =============================================================

private fun DigitalAccountItem.toVaultItemUiModel():
        VaultItemUiModel {

    val descriptionText =

        listOf(
            platform,
            accountIdentifier
        )
            .filter {
                it.isNotBlank()
            }
            .joinToString(
                " • "
            )


    return VaultItemUiModel(
        id = id,
        title = title,
        type = "Dijital Hesap",
        date = date,
        shortLabel = "D",

        description =
            if (
                descriptionText.isNotBlank()
            ) {
                descriptionText
            } else {
                "Dijital hesap"
            },

        content = instructions,
        recipient = recipient,
        status = "Güvende"
    )
}


// =============================================================
// SUBSCRIPTION -> VAULT
// =============================================================

private fun SubscriptionItem.toVaultItemUiModel():
        VaultItemUiModel {

    val descriptionText =

        listOf(
            service,
            subscriptionType,
            billingInfo
        )
            .filter {
                it.isNotBlank()
            }
            .joinToString(
                " • "
            )


    return VaultItemUiModel(
        id = id,
        title = title,
        type = "Abonelik",
        date = date,
        shortLabel = "A",

        description =
            if (
                descriptionText.isNotBlank()
            ) {
                descriptionText
            } else {
                "Abonelik bilgisi"
            },

        content = instructions,
        recipient = recipient,
        status = "Güvende"
    )
}


// =============================================================
// INSURANCE -> VAULT
// =============================================================

private fun InsuranceItem.toVaultItemUiModel():
        VaultItemUiModel {

    val descriptionText =

        listOf(
            company,
            insuranceType,
            policyNumber
        )
            .filter {
                it.isNotBlank()
            }
            .joinToString(
                " • "
            )


    return VaultItemUiModel(
        id = id,
        title = title,
        type = "Sigorta",
        date = date,
        shortLabel = "S",

        description =
            if (
                descriptionText.isNotBlank()
            ) {
                descriptionText
            } else {
                "Sigorta bilgisi"
            },

        content = instructions,
        recipient = recipient,
        status = "Güvende"
    )
}


// =============================================================
// LAST WISH -> VAULT
// =============================================================

private fun LastWishItem.toVaultItemUiModel():
        VaultItemUiModel {

    return VaultItemUiModel(
        id = id,
        title = title,
        type = "Son İstek",
        date = date,
        shortLabel = "S",
        description = category,
        content = content,
        recipient = recipient,
        status = "Güvende"
    )
}


// =============================================================
// MEDIA -> VAULT
// =============================================================

private fun MediaItem.toVaultItemUiModel():
        VaultItemUiModel {

    val hasVideo =

        attachments.any {

            it.mimeType
                .startsWith(
                    "video/"
                )
        }


    return VaultItemUiModel(
        id = id,
        title = title,

        type =
            if (
                hasVideo
            ) {
                "Video"
            } else {
                "Fotoğraf"
            },

        date = date,

        shortLabel =
            if (
                hasVideo
            ) {
                "V"
            } else {
                "F"
            },

        description = description,
        content = description,
        recipient = recipient,

        fileName =
            attachments
                .firstOrNull()
                ?.fileName,

        status = "Güvende"
    )
}


// =============================================================
// OTHER -> VAULT
//
// Trusted Contacts tarafındaki mevcut kategori eşlemesine göre:
//
// Özel Not    -> Diğer
// İletişim    -> Diğer
// =============================================================

private fun OtherItem.toVaultItemUiModel():
        VaultItemUiModel {

    val vaultType =

        if (
            itemType ==
            "İletişim Bilgisi"
        ) {

            "İletişim"

        } else {

            "Özel Not"
        }


    val descriptionText =

        listOf(
            itemType,
            additionalNote
        )
            .filter {
                it.isNotBlank()
            }
            .joinToString(
                " • "
            )


    val contentText =

        if (
            additionalNote.isNotBlank()
        ) {

            instructions +
                    "\n\nEk Not:\n" +
                    additionalNote

        } else {

            instructions
        }


    return VaultItemUiModel(
        id = id,
        title = title,
        type = vaultType,
        date = date,
        shortLabel = "D",

        description =
            if (
                descriptionText.isNotBlank()
            ) {
                descriptionText
            } else {
                "Diğer emanet"
            },

        content = contentText,
        recipient = recipient,
        status = "Güvende"
    )
}


// =============================================================
// APP STATE
// =============================================================

@Composable
fun rememberAppState(includeDemoData: Boolean = true): AppState =
    remember(includeDemoData) { AppState(includeDemoData) }
