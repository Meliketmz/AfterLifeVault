package com.afterlifevault.app.ui.documents


// =============================================================
// BELGE EMANETİ VERİ MODELİ
// =============================================================

data class DocumentItem(

    // Belgenin benzersiz kimliği
    val id: String,

    // Kullanıcının verdiği başlık
    val title: String,

    // Belgenin teslim edileceği kişi
    val recipient: String,

    // Yazılı açıklama / talimat
    val description: String,

    // Oluşturulma tarihi
    val date: String,

    // Belgeye eklenen dosyalar
    val attachments: List<DocumentAttachment> =
        emptyList()
)


// =============================================================
// BELGE DOSYASI
// =============================================================

data class DocumentAttachment(

    // Kullanıcıya gösterilen dosya adı
    val fileName: String,

    // Android tarafından bildirilen MIME türü
    val mimeType: String,

    // Dosya boyutu - byte
    val sizeBytes: Long,

    // Android sistem dosya seçicisinden gelen URI.
    //
    // Demo başlangıç verilerinde gerçek dosya olmadığı için
    // null olabilir.
    //
    // Gerçek seçilen dosyalarda:
    // content://...
    //
    // şeklinde olacaktır.
    val uriString: String? = null
)


// =============================================================
// DOSYA GÜVENLİK KURALLARI
// =============================================================

object DocumentFileRules {

    // ---------------------------------------------------------
    // TEK DOSYA:
    // Maksimum 10 MB
    // ---------------------------------------------------------

    const val MAX_FILE_SIZE_BYTES: Long =
        10L * 1024L * 1024L


    // ---------------------------------------------------------
    // TEK EMANET:
    // Maksimum 3 dosya
    // ---------------------------------------------------------

    const val MAX_FILE_COUNT: Int =
        3


    // ---------------------------------------------------------
    // TEK EMANET:
    // Dosyaların toplamı maksimum 25 MB
    // ---------------------------------------------------------

    const val MAX_TOTAL_SIZE_BYTES: Long =
        25L * 1024L * 1024L


    // ---------------------------------------------------------
    // İZİN VERİLEN MIME TÜRLERİ
    // ---------------------------------------------------------

    val allowedMimeTypes =
        setOf(

            "application/pdf",

            "image/jpeg",

            "image/png",

            "image/webp"
        )


    // =========================================================
    // MIME TYPE
    // =========================================================

    fun isMimeTypeAllowed(
        mimeType: String
    ): Boolean {

        return mimeType.lowercase() in
                allowedMimeTypes
    }


    // =========================================================
    // TEK DOSYA BOYUTU
    // =========================================================

    fun isFileSizeAllowed(
        sizeBytes: Long
    ): Boolean {

        return sizeBytes in
                1..MAX_FILE_SIZE_BYTES
    }


    // =========================================================
    // DOSYA SAYISI
    // =========================================================

    fun isFileCountAllowed(
        fileCount: Int
    ): Boolean {

        return fileCount in
                0..MAX_FILE_COUNT
    }


    // =========================================================
    // TOPLAM BOYUT
    // =========================================================

    fun isTotalSizeAllowed(
        attachments: List<DocumentAttachment>
    ): Boolean {

        val totalSize =
            attachments.sumOf {
                it.sizeBytes
            }


        return totalSize <=
                MAX_TOTAL_SIZE_BYTES
    }
}