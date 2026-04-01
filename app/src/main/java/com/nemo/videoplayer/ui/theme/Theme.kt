package com.nemo.videoplayer.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Dark color scheme — Ocean blue on black.
 */
private val DarkColorScheme = darkColorScheme(
    primary = NemoBlue,
    onPrimary = DarkOnSurface,
    primaryContainer = NemoBlueDark,
    onPrimaryContainer = NemoCyan,
    secondary = NemoBlueLight,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = NemoTeal,
    tertiary = NemoGold,
    onTertiary = DarkBackground,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkDivider,
    error = ErrorRed,
    onError = DarkOnSurface
)

/**
 * Light color scheme — Ocean blue on white.
 */
private val LightColorScheme = lightColorScheme(
    primary = NemoBlue,
    onPrimary = LightSurface,
    primaryContainer = NemoCyan,
    onPrimaryContainer = NemoBlueDark,
    secondary = NemoBlueLight,
    onSecondary = LightSurface,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = NemoBlueDark,
    tertiary = NemoGold,
    onTertiary = LightOnSurface,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightDivider,
    error = ErrorRed,
    onError = LightSurface
)

@Composable
fun NemoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NemoTypography,
        content = content
    )
}
