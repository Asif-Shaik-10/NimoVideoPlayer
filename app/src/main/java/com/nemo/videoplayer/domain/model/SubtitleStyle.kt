package com.nemo.videoplayer.domain.model

/**
 * Subtitle styling configuration.
 */
data class SubtitleStyle(
    val fontSize: Float = 16f,
    val fontColor: Long = 0xFFFFFFFF,
    val backgroundColor: Long = 0x80000000,
    val syncOffsetMs: Long = 0
)
