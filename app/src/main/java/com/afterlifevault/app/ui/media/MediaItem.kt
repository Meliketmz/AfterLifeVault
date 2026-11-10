package com.afterlifevault.app.ui.media


data class MediaAttachment(
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val uriString: String = ""
)


data class MediaItem(
    val id: String,
    val title: String,
    val recipient: String,
    val description: String,
    val date: String,
    val attachments: List<MediaAttachment> = emptyList()
)


object MediaFileRules {

    const val MAX_FILE_COUNT = 3

    const val MAX_IMAGE_SIZE_BYTES =
        10L * 1024L * 1024L

    const val MAX_VIDEO_SIZE_BYTES =
        50L * 1024L * 1024L

    const val MAX_TOTAL_SIZE_BYTES =
        100L * 1024L * 1024L


    private val allowedMimeTypes =
        setOf(
            "image/jpeg",
            "image/png",
            "image/webp",
            "video/mp4"
        )


    fun isMimeTypeAllowed(
        mimeType: String
    ): Boolean {

        return mimeType
            .lowercase() in allowedMimeTypes
    }


    fun isVideo(
        mimeType: String
    ): Boolean {

        return mimeType
            .lowercase() == "video/mp4"
    }


    fun maximumFileSize(
        mimeType: String
    ): Long {

        return if (
            isVideo(mimeType)
        ) {

            MAX_VIDEO_SIZE_BYTES

        } else {

            MAX_IMAGE_SIZE_BYTES
        }
    }


    fun isFileSizeAllowed(
        mimeType: String,
        sizeBytes: Long
    ): Boolean {

        return sizeBytes > 0L &&
                sizeBytes <= maximumFileSize(
            mimeType
        )
    }


    fun isTotalSizeAllowed(
        attachments: List<MediaAttachment>
    ): Boolean {

        return attachments.sumOf {
            it.sizeBytes
        } <= MAX_TOTAL_SIZE_BYTES
    }
}


fun formatMediaFileSize(
    sizeBytes: Long
): String {

    val megabyte =
        1024.0 * 1024.0

    val sizeMb =
        sizeBytes / megabyte

    return if (
        sizeMb >= 1.0
    ) {

        String.format(
            "%.1f MB",
            sizeMb
        )

    } else {

        String.format(
            "%.0f KB",
            sizeBytes / 1024.0
        )
    }
}


fun mediaAttachmentTypeText(
    mimeType: String
): String {

    return when (
        mimeType.lowercase()
    ) {

        "image/jpeg" ->
            "JPG"

        "image/png" ->
            "PNG"

        "image/webp" ->
            "WEBP"

        "video/mp4" ->
            "MP4"

        else ->
            "Medya"
    }
}