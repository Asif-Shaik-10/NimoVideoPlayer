package com.nemo.videoplayer.domain.repository

import com.nemo.videoplayer.domain.model.SubtitleStyle
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for user settings/preferences.
 */
interface SettingsRepository {
    val isDarkMode: Flow<Boolean>
    val subtitleStyle: Flow<SubtitleStyle>
    val gesturesEnabled: Flow<Boolean>
    val isOnboardingCompleted: Flow<Boolean>
    val defaultPlaybackSpeed: Flow<Float>
    val autoRotate: Flow<Boolean>
    val backgroundPlayback: Flow<Boolean>
    val resumePlayback: Flow<Boolean>

    suspend fun setDarkMode(enabled: Boolean)
    suspend fun setSubtitleStyle(style: SubtitleStyle)
    suspend fun setGesturesEnabled(enabled: Boolean)
    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setDefaultPlaybackSpeed(speed: Float)
    suspend fun setAutoRotate(enabled: Boolean)
    suspend fun setBackgroundPlayback(enabled: Boolean)
    suspend fun setResumePlayback(enabled: Boolean)
}
