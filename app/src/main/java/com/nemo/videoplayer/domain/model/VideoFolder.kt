package com.nemo.videoplayer.domain.model

/**
 * Represents a folder containing videos.
 */
data class VideoFolder(
    val name: String,
    val path: String,
    val videoCount: Int,
    val totalSize: Long,
    val thumbnailUri: String? = null
) {
    val formattedSize: String
        get() {
            val mb = totalSize / (1024.0 * 1024.0)
            val gb = mb / 1024.0
            return if (gb >= 1) String.format("%.1f GB", gb) else String.format("%.1f MB", mb)
        }
}
