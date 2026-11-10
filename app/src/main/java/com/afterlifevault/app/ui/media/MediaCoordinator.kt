package com.afterlifevault.app.ui.media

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


private enum class MediaDestination {
    LIST,
    DETAIL,
    FORM
}


@Composable
fun MediaCoordinator(
    onBackToVault: () -> Unit = {}
) {

    var currentDestination by remember {
        mutableStateOf(
            MediaDestination.LIST
        )
    }


    var selectedMedia by remember {
        mutableStateOf<MediaItem?>(
            null
        )
    }


    var isEditingMedia by remember {
        mutableStateOf(false)
    }


    // =========================================================
    // DEMO VERİLERİ
    // =========================================================

    val mediaItems = remember {

        mutableStateListOf(

            MediaItem(
                id = "media_1",
                title = "Aile Fotoğrafları",
                recipient = "Elif Temiz",
                description =
                    "Ailemiz için önemli olan bazı fotoğraflar.",
                date = "22.10.2026",
                attachments = listOf(

                    MediaAttachment(
                        fileName =
                            "aile_fotografi.jpg",
                        mimeType =
                            "image/jpeg",
                        sizeBytes =
                            3L * 1024L * 1024L
                    )
                )
            ),


            MediaItem(
                id = "media_2",
                title = "Özel Video Mesajı",
                recipient = "Ailem",
                description =
                    "Ailem için saklamak istediğim özel video kaydı.",
                date = "17.10.2026",
                attachments = listOf(

                    MediaAttachment(
                        fileName =
                            "aile_video_mesaji.mp4",
                        mimeType =
                            "video/mp4",
                        sizeBytes =
                            24L * 1024L * 1024L
                    )
                )
            )
        )
    }


    when (
        currentDestination
    ) {

        // =====================================================
        // LİSTE
        // =====================================================

        MediaDestination.LIST -> {

            MediaScreen(
                mediaItems = mediaItems,

                onBackClick = {
                    onBackToVault()
                },

                onAddMediaClick = {

                    selectedMedia = null

                    isEditingMedia = false

                    currentDestination =
                        MediaDestination.FORM
                },

                onMediaClick = { mediaItem ->

                    selectedMedia =
                        mediaItem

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

                MediaDetailScreen(
                    mediaItem = mediaItem,

                    onBackClick = {

                        selectedMedia =
                            null

                        currentDestination =
                            MediaDestination.LIST
                    },

                    onEditClick = {

                        isEditingMedia =
                            true

                        currentDestination =
                            MediaDestination.FORM
                    },

                    onDeleteClick = {

                        mediaItems.removeAll {
                            it.id ==
                                    mediaItem.id
                        }

                        selectedMedia =
                            null

                        currentDestination =
                            MediaDestination.LIST
                    }
                )

            } else {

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


            MediaFormScreen(
                existingMedia =
                    mediaBeingEdited,

                onBackClick = {

                    if (
                        isEditingMedia &&
                        selectedMedia != null
                    ) {

                        currentDestination =
                            MediaDestination.DETAIL

                    } else {

                        selectedMedia =
                            null

                        currentDestination =
                            MediaDestination.LIST
                    }
                },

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
                            selectedMedia!!


                        val updatedMedia =
                            oldMedia.copy(
                                title = title,
                                recipient = recipient,
                                description = description,
                                attachments = attachments
                            )


                        val index =
                            mediaItems
                                .indexOfFirst {

                                    it.id ==
                                            oldMedia.id
                                }


                        if (
                            index >= 0
                        ) {

                            mediaItems[index] =
                                updatedMedia
                        }


                        selectedMedia =
                            updatedMedia

                        isEditingMedia =
                            false

                        currentDestination =
                            MediaDestination.DETAIL

                    } else {

                        // =====================================
                        // YENİ MEDYA
                        // =====================================

                        val newMedia =
                            MediaItem(
                                id =
                                    "media_${System.currentTimeMillis()}",
                                title = title,
                                recipient = recipient,
                                description = description,
                                date =
                                    getCurrentMediaDate(),
                                attachments =
                                    attachments
                            )


                        mediaItems.add(
                            0,
                            newMedia
                        )


                        selectedMedia =
                            null

                        isEditingMedia =
                            false

                        currentDestination =
                            MediaDestination.LIST
                    }
                }
            )
        }
    }
}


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


@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun MediaCoordinatorPreview() {

    AfterLifeVaultTheme {

        MediaCoordinator()
    }
}