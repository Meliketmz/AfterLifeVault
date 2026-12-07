package com.afterlifevault.app.ui.media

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
// FOTOĞRAF / VİDEO EKRANLARI
// =============================================================

private enum class MediaDestination {

    LIST,

    DETAIL,

    FORM
}


// =============================================================
// MEDIA COORDINATOR
// =============================================================

@Composable
fun MediaCoordinator(
    appState: AppState,
    onBackToVault: () -> Unit = {},
    startCreating: Boolean = false,
) {

    var currentDestination by remember {

        mutableStateOf(
            if (startCreating) MediaDestination.FORM else MediaDestination.LIST
        )
    }


    // =========================================================
    // SEÇİLEN MEDYA ID
    // =========================================================

    var selectedMediaId by remember {

        mutableStateOf<String?>(
            null
        )
    }


    // =========================================================
    // DÜZENLEME MODU
    // =========================================================

    var isEditingMedia by remember {

        mutableStateOf(
            false
        )
    }


    // =========================================================
    // SEÇİLEN MEDYANIN GÜNCEL HALİ
    // =========================================================

    val selectedMedia =

        selectedMediaId?.let { id ->

            appState.mediaItems
                .firstOrNull { mediaItem ->

                    mediaItem.id ==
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
        // LİSTE
        // =====================================================

        MediaDestination.LIST -> {

            val goBack: () -> Unit = {
                onBackToVault()
            }
            BackHandler(onBack = goBack)
            MediaScreen(

                mediaItems =
                    appState.mediaItems,


                onBackClick = goBack,


                onAddMediaClick = {

                    selectedMediaId =
                        null


                    isEditingMedia =
                        false


                    currentDestination =
                        MediaDestination.FORM
                },


                onMediaClick = { mediaItem ->

                    selectedMediaId =
                        mediaItem.id


                    isEditingMedia =
                        false


                    currentDestination =
                        MediaDestination.DETAIL
                }
            )
        }


        // =====================================================
        // DETAY
        // =====================================================

        MediaDestination.DETAIL -> {

            val mediaItem =
                selectedMedia


            if (
                mediaItem != null
            ) {

                val goBack: () -> Unit = {
                    selectedMediaId =
                        null


                    isEditingMedia =
                        false


                    currentDestination =
                        MediaDestination.LIST
                }
                BackHandler(onBack = goBack)
                MediaDetailScreen(

                    mediaItem =
                        mediaItem,


                    onBackClick = goBack,


                    onEditClick = {

                        isEditingMedia =
                            true


                        currentDestination =
                            MediaDestination.FORM
                    },


                    onDeleteClick = {

                        appState.removeMediaItem(
                            mediaItem.id
                        )


                        selectedMediaId =
                            null


                        isEditingMedia =
                            false


                        currentDestination =
                            MediaDestination.LIST
                    }
                )

            } else {

                selectedMediaId =
                    null


                isEditingMedia =
                    false


                currentDestination =
                    MediaDestination.LIST
            }
        }


        // =====================================================
        // FORM
        // =====================================================

        MediaDestination.FORM -> {

            val mediaBeingEdited =

                if (
                    isEditingMedia
                ) {

                    selectedMedia

                } else {

                    null
                }


            val goBack: () -> Unit = {
                if (
                    isEditingMedia &&
                    selectedMedia != null
                ) {

                    currentDestination =
                        MediaDestination.DETAIL

                } else {

                    selectedMediaId =
                        null


                    isEditingMedia =
                        false


                    currentDestination =
                        MediaDestination.LIST
                }
            }
            BackHandler(onBack = goBack)
            MediaFormScreen(

                existingMedia =
                    mediaBeingEdited,


                onBackClick = goBack,


                onSaveClick = {
                        title,
                        recipient,
                        description,
                        attachments ->


                    // =========================================
                    // DÜZENLE
                    // =========================================

                    if (
                        isEditingMedia &&
                        selectedMedia != null
                    ) {

                        val oldMedia =
                            selectedMedia


                        val updatedMedia =

                            oldMedia.copy(

                                title =
                                    title,

                                recipient =
                                    recipient,

                                description =
                                    description,

                                attachments =
                                    attachments
                            )


                        appState.upsertMediaItem(
                            updatedMedia
                        )


                        selectedMediaId =
                            updatedMedia.id


                        isEditingMedia =
                            false


                        currentDestination =
                            MediaDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ FOTOĞRAF / VİDEO
                        // =====================================

                        val newMedia =

                            MediaItem(

                                id =
                                    "media_${System.currentTimeMillis()}",

                                title =
                                    title,

                                recipient =
                                    recipient,

                                description =
                                    description,

                                date =
                                    getCurrentMediaDate(),

                                attachments =
                                    attachments
                            )


                        appState.upsertMediaItem(
                            newMedia
                        )


                        selectedMediaId =
                            newMedia.id


                        isEditingMedia =
                            false


                        currentDestination =
                            MediaDestination.DETAIL
                    }
                }
            )
        }
    }
}


// =============================================================
// TARİH
// =============================================================

private fun getCurrentMediaDate(): String {

    return SimpleDateFormat(
        "dd.MM.yyyy",
        Locale(
            "tr",
            "TR"
        )
    ).format(
        Date()
    )
}


// =============================================================
// PREVIEW
// =============================================================

@Preview(
    name = "Media Demo",
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun MediaCoordinatorPreview() {

    AfterLifeVaultTheme {

        val appState =
            rememberAppState()


        MediaCoordinator(

            appState =
                appState,

            onBackToVault = {}
        )
    }
}