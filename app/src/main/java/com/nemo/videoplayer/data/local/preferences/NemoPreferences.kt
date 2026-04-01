package com.nemo.videoplayer.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.nemo.videoplayer.domain.model.SubtitleStyle
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "nemo_settings")

/**
 * DataStore-backed preferences for all app settings.
 */
@Singleton
class NemoPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val GESTURES_ENABLED = booleanPreferencesKey("gestures_enabled")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DEFAULT_SPEED = floatPreferencesKey("default_speed")
        val AUTO_ROTATE = booleanPreferencesKey("auto_rotate")
        val BACKGROUND_PLAYBACK = booleanPreferencesKey("background_playback")
        val RESUME_PLAYBACK = booleanPreferencesKey("resume_playback")
        val SUBTITLE_FONT_SIZE = floatPreferencesKey("subtitle_font_size")
        val SUBTITLE_FONT_COLOR = longPreferencesKey("subtitle_font_color")
        val SUBTITLE_BG_COLOR = longPreferencesKey("subtitle_bg_color")
        val SUBTITLE_SYNC_OFFSET = longPreferencesKey("subtitle_sync_offset")
        val IS_PREMIUM = booleanPreferencesKey("is_premium")
        val VIDEO_OPEN_COUNT = intPreferencesKey("video_open_count")
    }

    val isDarkMode: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[Keys.DARK_MODE] ?: true }

    val gesturesEnabled: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[Keys.GESTURES_ENABLED] ?: true }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[Keys.ONBOARDING_COMPLETED] ?: false }

    val defaultSpeed: Flow<Float> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[Keys.DEFAULT_SPEED] ?: 1.0f }

    val autoRotate: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[Keys.AUTO_ROTATE] ?: true }

    val backgroundPlayback: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[Keys.BACKGROUND_PLAYBACK] ?: false }

    val resumePlayback: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[Keys.RESUME_PLAYBACK] ?: true }

    val subtitleStyle: Flow<SubtitleStyle> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { prefs ->
            SubtitleStyle(
                fontSize = prefs[Keys.SUBTITLE_FONT_SIZE] ?: 16f,
                fontColor = prefs[Keys.SUBTITLE_FONT_COLOR] ?: 0xFFFFFFFF,
                backgroundColor = prefs[Keys.SUBTITLE_BG_COLOR] ?: 0x80000000,
                syncOffsetMs = prefs[Keys.SUBTITLE_SYNC_OFFSET] ?: 0L
            )
        }

    val isPremium: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[Keys.IS_PREMIUM] ?: false }

    val videoOpenCount: Flow<Int> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[Keys.VIDEO_OPEN_COUNT] ?: 0 }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setGesturesEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GESTURES_ENABLED] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setDefaultSpeed(speed: Float) {
        context.dataStore.edit { it[Keys.DEFAULT_SPEED] = speed }
    }

    suspend fun setAutoRotate(enabled: Boolean) {
        context.dataStore.edit { it[Keys.AUTO_ROTATE] = enabled }
    }

    suspend fun setBackgroundPlayback(enabled: Boolean) {
        context.dataStore.edit { it[Keys.BACKGROUND_PLAYBACK] = enabled }
    }

    suspend fun setResumePlayback(enabled: Boolean) {
        context.dataStore.edit { it[Keys.RESUME_PLAYBACK] = enabled }
    }

    suspend fun setSubtitleStyle(style: SubtitleStyle) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SUBTITLE_FONT_SIZE] = style.fontSize
            prefs[Keys.SUBTITLE_FONT_COLOR] = style.fontColor
            prefs[Keys.SUBTITLE_BG_COLOR] = style.backgroundColor
            prefs[Keys.SUBTITLE_SYNC_OFFSET] = style.syncOffsetMs
        }
    }

    suspend fun setPremium(premium: Boolean) {
        context.dataStore.edit { it[Keys.IS_PREMIUM] = premium }
    }

    suspend fun incrementVideoOpenCount(): Int {
        var count = 0
        context.dataStore.edit { prefs ->
            count = (prefs[Keys.VIDEO_OPEN_COUNT] ?: 0) + 1
            prefs[Keys.VIDEO_OPEN_COUNT] = count
        }
        return count
    }
}
