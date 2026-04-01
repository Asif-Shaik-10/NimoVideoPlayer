package com.nemo.videoplayer.player.gesture

import android.content.Context
import android.media.AudioManager
import kotlin.math.roundToInt

/**
 * Controls system volume via AudioManager.
 */
class VolumeController(context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

    /**
     * Gets the current volume level (0f to 1f).
     */
    fun getVolume(): Float {
        val current = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        return current.toFloat() / maxVolume
    }

    /**
     * Sets volume level (0f to 1f).
     */
    fun setVolume(level: Float) {
        val clamped = level.coerceIn(0f, 1f)
        val volume = (clamped * maxVolume).roundToInt()
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volume, 0)
    }

    /**
     * Adjusts volume by a delta value.
     */
    fun adjustVolume(delta: Float) {
        val current = getVolume()
        setVolume(current + delta)
    }

    /**
     * Gets volume as a percentage (0-100).
     */
    fun getVolumePercent(): Int {
        return (getVolume() * 100).roundToInt()
    }

    /**
     * Toggles mute.
     */
    fun toggleMute(): Boolean {
        val isMuted = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
        if (isMuted) {
            setVolume(0.5f)
        } else {
            setVolume(0f)
        }
        return !isMuted
    }
}
