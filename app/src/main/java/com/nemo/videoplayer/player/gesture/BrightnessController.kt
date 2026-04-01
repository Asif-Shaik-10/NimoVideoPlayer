package com.nemo.videoplayer.player.gesture

import android.content.Context
import android.provider.Settings
import android.view.Window
import android.view.WindowManager
import kotlin.math.roundToInt

/**
 * Controls screen brightness via window parameters.
 */
class BrightnessController(private val window: Window) {

    /**
     * Gets the current brightness level (0f to 1f).
     */
    fun getBrightness(): Float {
        val layoutParams = window.attributes
        return if (layoutParams.screenBrightness < 0) {
            // System brightness
            try {
                Settings.System.getInt(
                    window.context.contentResolver,
                    Settings.System.SCREEN_BRIGHTNESS
                ) / 255f
            } catch (e: Exception) {
                0.5f
            }
        } else {
            layoutParams.screenBrightness
        }
    }

    /**
     * Sets the brightness level (0f to 1f).
     */
    fun setBrightness(level: Float) {
        val clamped = level.coerceIn(0.01f, 1f)
        val layoutParams = window.attributes
        layoutParams.screenBrightness = clamped
        window.attributes = layoutParams
    }

    /**
     * Adjusts brightness by a delta value.
     */
    fun adjustBrightness(delta: Float) {
        val current = getBrightness()
        setBrightness(current + delta)
    }

    /**
     * Gets brightness as a percentage (0-100).
     */
    fun getBrightnessPercent(): Int {
        return (getBrightness() * 100).roundToInt()
    }
}
