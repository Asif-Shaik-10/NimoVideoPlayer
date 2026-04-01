package com.nemo.videoplayer.data.repository

import com.nemo.videoplayer.data.local.preferences.NemoPreferences
import com.nemo.videoplayer.domain.model.SubtitleStyle
import com.nemo.videoplayer.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val preferences: NemoPreferences
) : SettingsRepository {

    override val isDarkMode: Flow<Boolean> = preferences.isDarkMode
    override val subtitleStyle: Flow<SubtitleStyle> = preferences.subtitleStyle
    override val gesturesEnabled: Flow<Boolean> = preferences.gesturesEnabled
    override val isOnboardingCompleted: Flow<Boolean> = preferences.onboardingCompleted
    override val defaultPlaybackSpeed: Flow<Float> = preferences.defaultSpeed
    override val autoRotate: Flow<Boolean> = preferences.autoRotate
    override val backgroundPlayback: Flow<Boolean> = preferences.backgroundPlayback
    override val resumePlayback: Flow<Boolean> = preferences.resumePlayback

    override suspend fun setDarkMode(enabled: Boolean) = preferences.setDarkMode(enabled)
    override suspend fun setSubtitleStyle(style: SubtitleStyle) = preferences.setSubtitleStyle(style)
    override suspend fun setGesturesEnabled(enabled: Boolean) = preferences.setGesturesEnabled(enabled)
    override suspend fun setOnboardingCompleted(completed: Boolean) = preferences.setOnboardingCompleted(completed)
    override suspend fun setDefaultPlaybackSpeed(speed: Float) = preferences.setDefaultSpeed(speed)
    override suspend fun setAutoRotate(enabled: Boolean) = preferences.setAutoRotate(enabled)
    override suspend fun setBackgroundPlayback(enabled: Boolean) = preferences.setBackgroundPlayback(enabled)
    override suspend fun setResumePlayback(enabled: Boolean) = preferences.setResumePlayback(enabled)
}
