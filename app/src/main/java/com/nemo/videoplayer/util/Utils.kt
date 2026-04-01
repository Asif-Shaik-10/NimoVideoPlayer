package com.nemo.videoplayer.util

import android.Manifest
import android.os.Build

/**
 * Utility constants and helper functions.
 */
object PermissionUtil {

    /**
     * Returns the required permissions based on Android version.
     */
    fun getRequiredPermissions(): List<String> {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            listOf(Manifest.permission.READ_MEDIA_VIDEO)
        } else {
            listOf(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }
}

/**
 * Feature flags for Premium vs Free tier.
 */
object FeatureFlags {
    // Set to true for premium users
    var isPremium: Boolean = false

    val shouldShowAds: Boolean get() = !isPremium
    val advancedSubtitleStyling: Boolean get() = isPremium
    val enhancedGestures: Boolean get() = isPremium
    val backgroundPlaybackEnabled: Boolean get() = isPremium
}
