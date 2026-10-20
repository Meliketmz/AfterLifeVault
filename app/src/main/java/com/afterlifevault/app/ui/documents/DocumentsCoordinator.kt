package com.afterlifevault.app.ui.documents

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.theme.AfterLifeVaultTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


// =============================================================
// BELGELER MODÜLÜ EKRANLARI
// =============================================================

private enum class DocumentsDestination {

    LIST,

    DETAIL,

    FORM
}


// =============================================================
// BELGELER MODÜLÜ COORDINATOR
// =============================================================

@Composable
fun DocumentsCoordinator(
    onBackToVault: () -> Unit = {}
) {

    var currentDestination by remember {

        mutableStateOf(
            DocumentsDestination.LIST
        )
    }


    var selectedDocument by remember {

        mutableStateOf<DocumentItem?>(
            null
        )
    }


    var isEditingDocument by remember {

        mutableStateOf(false)
    }


    // =========================================================
    // DEMO VERİLERİ
    // =========================================================

    val documents = remember {

        mutableStateListOf(

            DocumentItem(
                id = "document_1",

                title = "Ev Tapusu",

                recipient = "Elif Temiz",

                description =
                    "Beylikdüzü'ndeki eve ait tapu belgesi. " +
                            "Gerekli durumda ilgili alıcı tarafından " +
                            "erişilmesi için saklanmaktadır.",

                date = "18.10.2026",

                attachments = listOf(

                    DocumentAttachment(
                        fileName =
                            "ev_tapusu.pdf",

                        mimeType =
                            "application/pdf",

                        sizeBytes =
                            3L * 1024L * 1024L
                    )
                )
            ),


            DocumentItem(
                id = "document_2",

                title = "Araç Ruhsatı",

                recipient = "Yetkili Alıcı",

                description =
                    "Araca ait ruhsat belgesi ve gerekli " +
                            "durumlarda izlenecek işlemler.",

                date = "11.10.2026",

                attachments = listOf(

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
            ),


            DocumentItem(
                id = "document_3",

                title =
                    "Özel Sigorta Belgesi",

                recipient =
                    "Elif Temiz",

                description =
                    "Özel sağlık sigortasına ait poliçe " +
                            "ve gerekli açıklamalar.",

                date =
                    "03.10.2026",

                attachments = listOf(

                    DocumentAttachment(
                        fileName =
                            "sigorta_policesi.pdf",

                        mimeType =
                            "application/pdf",

                        sizeBytes =
                            1L * 1024L * 1024L
                    )
                )
            ),


            DocumentItem(
                id = "document_4",

                title =
                    "Önemli Belge Talimatı",

                recipient =
                    "Yetkili Alıcı",

                description =
                    "Evde bulunan fiziksel evrakların " +
                            "konumu ve yapılması gereken işlemler " +
                            "hakkındaki yazılı açıklama.",

                date =
                    "28.09.2026",

                attachments =
                    emptyList()
            )
        )
    }


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (currentDestination) {

        // -----------------------------------------------------
        // LİSTE
        // -----------------------------------------------------

        DocumentsDestination.LIST -> {

            DocumentsScreen(

                documents =
                    documents,


                onBackClick = {

                    onBackToVault()
                },


                // =============================================
                // YENİ BELGE
                // =============================================

                onAddDocumentClick = {

                    selectedDocument =
                        null

                    isEditingDocument =
                        false

                    currentDestination =
                        DocumentsDestination.FORM
                },


                // =============================================
                // DETAY
                // =============================================

                onDocumentClick = { document ->

                    selectedDocument =
                        document

                    currentDestination =
                        DocumentsDestination.DETAIL
                }
            )
        }


        // -----------------------------------------------------
        // DETAY
        // -----------------------------------------------------

        DocumentsDestination.DETAIL -> {

            val document =
                selectedDocument


            if (document != null) {

                DocumentDetailScreen(

                    document =
                        document,


                    onBackClick = {

                        selectedDocument =
                            null

                        currentDestination =
                            DocumentsDestination.LIST
                    },


                    // =========================================
                    // DÜZENLE
                    // =========================================

                    onEditClick = {

                        isEditingDocument =
                            true

                        currentDestination =
                            DocumentsDestination.FORM
                    },


                    // =========================================
                    // SİL
                    // =========================================

                    onDeleteClick = {

                        documents.removeAll {

                            it.id ==
                                    document.id
                        }


                        selectedDocument =
                            null


                        currentDestination =
                            DocumentsDestination.LIST
                    }
                )

            } else {

                currentDestination =
                    DocumentsDestination.LIST
            }
        }


        // -----------------------------------------------------
        // FORM
        // -----------------------------------------------------

        DocumentsDestination.FORM -> {

            val documentBeingEdited =

                if (isEditingDocument) {

                    selectedDocument

                } else {

                    null
                }


            DocumentFormScreen(

                existingDocument =
                    documentBeingEdited,


                // =============================================
                // GERİ
                // =============================================

                onBackClick = {

                    if (
                        isEditingDocument &&
                        selectedDocument != null
                    ) {

                        currentDestination =
                            DocumentsDestination.DETAIL

                    } else {

                        selectedDocument =
                            null

                        currentDestination =
                            DocumentsDestination.LIST
                    }
                },


                // =============================================
                // KAYDET
                // =============================================

                onSaveClick = {
                        title,
                        recipient,
                        description,
                        attachments ->


                    // -----------------------------------------
                    // DÜZENLE
                    // -----------------------------------------

                    if (
                        isEditingDocument &&
                        selectedDocument != null
                    ) {

                        val oldDocument =
                            selectedDocument!!


                        val updatedDocument =

                            oldDocument.copy(

                                title =
                                    title,

                                recipient =
                                    recipient,

                                description =
                                    description,

                                attachments =
                                    attachments
                            )


                        val index =
                            documents.indexOfFirst {

                                it.id ==
                                        oldDocument.id
                            }


                        if (index >= 0) {

                            documents[index] =
                                updatedDocument
                        }


                        selectedDocument =
                            updatedDocument


                        isEditingDocument =
                            false


                        currentDestination =
                            DocumentsDestination.DETAIL

                    } else {

                        // -------------------------------------
                        // YENİ BELGE
                        // -------------------------------------

                        val newDocument =

                            DocumentItem(

                                id =
                                    "document_${System.currentTimeMillis()}",

                                title =
                                    title,

                                recipient =
                                    recipient,

                                description =
                                    description,

                                date =
                                    getCurrentDocumentDate(),

                                attachments =
                                    attachments
                            )


                        documents.add(
                            0,
                            newDocument
                        )


                        selectedDocument =
                            null


                        isEditingDocument =
                            false


                        currentDestination =
                            DocumentsDestination.LIST
                    }
                }
            )
        }
    }
}


// =============================================================
// TARİH
// =============================================================

private fun getCurrentDocumentDate(): String {

    val formatter =
        SimpleDateFormat(
            "dd.MM.yyyy",
            Locale(
                "tr",
                "TR"
            )
        )


    return formatter.format(
        Date()
    )
}


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun DocumentsCoordinatorPreview() {

    AfterLifeVaultTheme {

        DocumentsCoordinator()
    }
}