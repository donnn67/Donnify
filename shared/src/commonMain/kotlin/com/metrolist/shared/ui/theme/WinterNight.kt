package com.metrolist.shared.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.metrolist.shared.settings.Settings

val WinterTop = Color(0xFF08111E)
val WinterMid = Color(0xFF0E1C30)
val WinterBottom = Color(0xFF162942)
val WinterSurface = Color(0xFF13233A)
val WinterAccent = Color(0xFF8EC5FC)
val WinterText = Color(0xFFF0F6FC)
val WinterTextSecondary = Color(0xFF9AB3CC)
val WinterHairline = WinterAccent.copy(alpha = 0.14f)

val WinterBackgroundBrush: Brush =
    Brush.verticalGradient(0f to WinterTop, 0.5f to WinterMid, 1f to WinterBottom)

private fun ColorScheme.winterNight(): ColorScheme =
    copy(
        primary = WinterAccent,
        onPrimary = WinterTop,
        primaryContainer = Color(0xFF1F4266),
        onPrimaryContainer = WinterText,
        secondary = WinterTextSecondary,
        onSecondary = WinterTop,
        secondaryContainer = Color(0xFF1D3452),
        onSecondaryContainer = WinterText,
        tertiary = Color(0xFFB9DCFF),
        onTertiary = WinterTop,
        tertiaryContainer = Color(0xFF213B5C),
        onTertiaryContainer = WinterText,
        background = WinterTop,
        onBackground = WinterText,
        surface = WinterMid,
        onSurface = WinterText,
        surfaceVariant = WinterSurface,
        onSurfaceVariant = WinterTextSecondary,
        surfaceDim = WinterTop,
        surfaceBright = Color(0xFF24405F),
        surfaceContainerLowest = WinterTop,
        surfaceContainerLow = WinterSurface.copy(alpha = 0.86f),
        // Stays opaque: the app reads this alpha to decide whether the player hides what is behind it.
        surfaceContainer = WinterSurface,
        surfaceContainerHigh = Color(0xFF182B46).copy(alpha = 0.90f),
        surfaceContainerHighest = Color(0xFF1E3452),
        surfaceTint = WinterAccent,
        outline = Color(0xFF5C7C9E),
        outlineVariant = Color(0xFF263E5C),
    )

/**
 * Overrides the app colors while Snow is active. MaterialTheme is always called, so toggling the preset
 * never rebuilds the subtree (navigation and scroll state survive).
 */
@Composable
fun WinterNightTheme(content: @Composable () -> Unit) {
    val base = MaterialTheme.colorScheme
    val snow = Settings.shared.isSnowTheme
    val scheme = remember(base, snow) { if (snow) base.winterNight() else base }
    MaterialTheme(colorScheme = scheme, content = content)
}
