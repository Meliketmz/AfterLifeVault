package com.afterlifevault.app.ui.documents

import android.content.ActivityNotFoundException
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri


// =============================================================
// BELGE EKİNİ GÜVENLİ ŞEKİLDE AÇ
//
// Bu fonksiyon:
//
// - Dosyanın izin verilen türde olup olmadığını tekrar kontrol eder.
// - Yalnızca content:// URI kabul eder.
// - Dosyayı uygulama içinde çalıştırmaz.
// - Android'in uygun görüntüleyicisine gönderir.
//
// Başarılı olursa null döner.
// Hata olursa kullanıcıya gösterilecek mesajı döner.
// =============================================================

fun openDocumentAttachment(
    context: Context,
    attachment: DocumentAttachment
): String? {

    // =========================================================
    // 1. MIME TYPE KONTROLÜ
    // =========================================================

    if (
        !DocumentFileRules
            .isMimeTypeAllowed(
                attachment.mimeType
            )
    ) {

        return "Bu dosya türünün açılmasına izin verilmiyor."
    }


    // =========================================================
    // 2. GERÇEK DOSYA URI'Sİ VAR MI?
    //
    // Başlangıçta oluşturduğumuz:
    //
    // ev_tapusu.pdf
    // arac_ruhsati_on.jpg
    //
    // gibi demo kayıtların gerçek dosyası olmadığı için
    // uriString değerleri null olabilir.
    // =========================================================

    val uriString =
        attachment.uriString


    if (uriString.isNullOrBlank()) {

        return "Bu dosya demo verisidir. Gerçek dosya içeriği bulunmuyor."
    }


    // =========================================================
    // 3. URI OLUŞTUR
    // =========================================================

    val uri =

        try {

            Uri.parse(
                uriString
            )

        } catch (_: Exception) {

            return "Dosya bağlantısı geçersiz."
        }


    // =========================================================
    // 4. YALNIZCA content:// URI KABUL ET
    //
    // Şunları doğrudan açmıyoruz:
    //
    // file://
    // http://
    // https://
    //
    // Sistem dosya seçicisinin verdiği güvenli content://
    // URI'lerini kullanıyoruz.
    // =========================================================

    if (
        uri.scheme !=
        ContentResolver.SCHEME_CONTENT
    ) {

        return "Güvenlik nedeniyle bu dosya bağlantısı açılamıyor."
    }


    // =========================================================
    // 5. ANDROID DOSYA GÖRÜNTÜLEYİCİ
    // =========================================================

    val viewIntent =

        Intent(
            Intent.ACTION_VIEW
        ).apply {

            setDataAndType(
                uri,
                attachment.mimeType
            )


            addFlags(
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }


    // =========================================================
    // 6. DOSYAYI AÇ
    // =========================================================

    return try {

        val chooserIntent =

            Intent.createChooser(
                viewIntent,
                "Dosyayı Aç"
            )


        context.startActivity(
            chooserIntent
        )


        // null = başarılı
        null

    } catch (_: ActivityNotFoundException) {

        "Bu dosyayı açabilecek bir uygulama bulunamadı."

    } catch (_: SecurityException) {

        "Dosyaya erişim izni bulunmuyor."

    } catch (_: Exception) {

        "Dosya açılırken bir hata oluştu."
    }
}