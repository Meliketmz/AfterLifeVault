package com.afterlifevault.app.ui.documents

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import com.afterlifevault.app.ui.state.AppState
import com.afterlifevault.app.ui.state.rememberAppState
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
//
// Artık kendi ayrı mutableStateListOf listesini oluşturmaz.
//
// Bütün belgeler:
//
// appState.documents
//
// üzerinden yönetilir.
// =============================================================

@Composable
fun DocumentsCoordinator(
    appState: AppState,
    onBackToVault: () -> Unit = {},
    startCreating: Boolean = false,
) {

    // =========================================================
    // EKRAN
    // =========================================================

    var currentDestination by remember {

        mutableStateOf(
            if (startCreating) DocumentsDestination.FORM else DocumentsDestination.LIST
        )
    }


    // =========================================================
    // SEÇİLEN BELGE ID
    //
    // Nesnenin kopyasını değil benzersiz ID'yi tutuyoruz.
    // Böylece düzenleme sonrasında güncel veri doğrudan
    // AppState'ten alınır.
    // =========================================================

    var selectedDocumentId by remember {

        mutableStateOf<String?>(
            null
        )
    }


    var isEditingDocument by remember {

        mutableStateOf(
            false
        )
    }


    // =========================================================
    // SEÇİLEN BELGE
    // =========================================================

    val selectedDocument =

        selectedDocumentId?.let { id ->

            appState.documents
                .firstOrNull { document ->

                    document.id ==
                            id
                }
        }


    // =========================================================
    // EKRAN YÖNETİMİ
    // =========================================================

    when (
        currentDestination
    ) {

        // =====================================================
        // BELGE LİSTESİ
        // =====================================================

        DocumentsDestination.LIST -> {

            val goBack: () -> Unit = {
                onBackToVault()
            }
            BackHandler(onBack = goBack)
            DocumentsScreen(

                documents =
                    appState.documents,


                onBackClick = goBack,


                // =============================================
                // YENİ BELGE
                // =============================================

                onAddDocumentClick = {

                    selectedDocumentId =
                        null


                    isEditingDocument =
                        false


                    currentDestination =
                        DocumentsDestination.FORM
                },


                // =============================================
                // BELGE DETAYI
                // =============================================

                onDocumentClick = { document ->

                    selectedDocumentId =
                        document.id


                    isEditingDocument =
                        false


                    currentDestination =
                        DocumentsDestination.DETAIL
                }
            )
        }


        // =====================================================
        // BELGE DETAYI
        // =====================================================

        DocumentsDestination.DETAIL -> {

            val document =
                selectedDocument


            if (
                document != null
            ) {

                val goBack: () -> Unit = {
                    selectedDocumentId =
                        null


                    isEditingDocument =
                        false


                    currentDestination =
                        DocumentsDestination.LIST
                }
                BackHandler(onBack = goBack)
                DocumentDetailScreen(

                    document =
                        document,


                    onBackClick = goBack,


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

                        appState.removeDocument(
                            document.id
                        )


                        selectedDocumentId =
                            null


                        isEditingDocument =
                            false


                        currentDestination =
                            DocumentsDestination.LIST
                    }
                )

            } else {

                selectedDocumentId =
                    null


                isEditingDocument =
                    false


                currentDestination =
                    DocumentsDestination.LIST
            }
        }


        // =====================================================
        // YENİ BELGE / BELGE DÜZENLEME
        // =====================================================

        DocumentsDestination.FORM -> {

            val documentBeingEdited =

                if (
                    isEditingDocument
                ) {

                    selectedDocument

                } else {

                    null
                }


            val goBack: () -> Unit = {
                if (
                    isEditingDocument &&
                    selectedDocument != null
                ) {

                    currentDestination =
                        DocumentsDestination.DETAIL

                } else {

                    selectedDocumentId =
                        null


                    isEditingDocument =
                        false


                    currentDestination =
                        DocumentsDestination.LIST
                }
            }
            BackHandler(onBack = goBack)
            DocumentFormScreen(

                existingDocument =
                    documentBeingEdited,


                // =============================================
                // GERİ
                // =============================================

                onBackClick = goBack,


                // =============================================
                // KAYDET
                // =============================================

                onSaveClick = {
                        title,
                        recipient,
                        description,
                        attachments ->


                    // =========================================
                    // MEVCUT BELGEYİ DÜZENLE
                    // =========================================

                    if (
                        isEditingDocument &&
                        selectedDocument != null
                    ) {

                        val oldDocument =
                            selectedDocument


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


                        // Hem Documents listesi hem genel
                        // vaultItems listesi güncellenir.
                        appState.upsertDocument(
                            updatedDocument
                        )


                        selectedDocumentId =
                            updatedDocument.id


                        isEditingDocument =
                            false


                        currentDestination =
                            DocumentsDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ BELGE
                        // =====================================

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


                        // Tek işlemle hem belge modülüne
                        // hem genel Vekiller listesindeki
                        // emanetlere eklenir.
                        appState.upsertDocument(
                            newDocument
                        )


                        selectedDocumentId =
                            newDocument.id


                        isEditingDocument =
                            false


                        currentDestination =
                            DocumentsDestination.DETAIL
                    }
                }
            )
        }
    }
}


// =============================================================
// BUGÜNÜN TARİHİ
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
    name = "Documents Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun DocumentsCoordinatorPreview() {

    AfterLifeVaultTheme {

        val appState =
            rememberAppState()


        DocumentsCoordinator(

            appState =
                appState,

            onBackToVault = {}
        )
    }
}