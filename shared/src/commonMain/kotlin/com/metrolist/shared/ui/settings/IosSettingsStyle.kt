/*
 * Donnify (C) 2026
 * Licensed under GPL-3.0
 */

package com.metrolist.shared.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.shared.ui.icons.MetrolistIcons

/** True inside settings, so shared widgets (switch, top bar, row shapes) draw the iOS way. */
val LocalIosSettingsStyle = staticCompositionLocalOf { false }

private val IosTypography =
    Typography().run {
        fun TextStyle.ios(size: Int, line: Int, weight: FontWeight = FontWeight.Normal) =
            copy(fontSize = size.sp, lineHeight = line.sp, fontWeight = weight, letterSpacing = 0.sp)
        copy(
            displaySmall = displaySmall.ios(34, 41, FontWeight.Bold),
            titleLarge = titleLarge.ios(17, 22, FontWeight.SemiBold),
            titleMedium = titleMedium.ios(17, 22),
            titleSmall = titleSmall.ios(13, 18),
            bodyLarge = bodyLarge.ios(17, 22),
            bodyMedium = bodyMedium.ios(15, 20),
            bodySmall = bodySmall.ios(13, 18),
            labelLarge = labelLarge.ios(17, 22),
        )
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun IosSettingsTheme(content: @Composable () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalIosSettingsStyle provides true) {
        MaterialExpressiveTheme(colorScheme = colorScheme, typography = IosTypography, content = content)
    }
}

/** Inset-grouped corners: only the ends of a group are rounded. */
fun iosGroupShape(first: Boolean, last: Boolean): RoundedCornerShape {
    val top = if (first) 16.dp else 0.dp
    val bottom = if (last) 16.dp else 0.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

@Composable
fun Modifier.iosSeparator(show: Boolean, inset: Dp = 16.dp): Modifier {
    val dividerColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    return if (!show) {
        this
    } else {
        drawWithContent {
            drawContent()
            val height = 0.5.dp.toPx()
            val x = if (layoutDirection == LayoutDirection.Rtl) 0f else inset.toPx()
            drawRect(dividerColor, Offset(x, size.height - height), Size(size.width - inset.toPx(), height))
        }
    }
}

@Composable
fun settingsBackIcon(): ImageVector =
    when {
        !LocalIosSettingsStyle.current -> MetrolistIcons.AutoMirrored.Filled.ArrowBack
        LocalLayoutDirection.current == LayoutDirection.Rtl -> MetrolistIcons.Outlined.ChevronRight
        else -> MetrolistIcons.Filled.ChevronLeft
    }

@Composable
internal fun IosIconTile(color: Color, content: @Composable () -> Unit) {
    Box(
        Modifier.size(32.dp).background(color, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
internal fun iosIconTileColors(page: SettingsPageId): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (page) {
        SettingsPageId.PLAYER,
        SettingsPageId.LYRICS,
        SettingsPageId.PLAYBACK_PLUS,
        SettingsPageId.EQUALIZER,
        SettingsPageId.CONTENT,
        -> scheme.primaryContainer to scheme.onPrimaryContainer

        SettingsPageId.APPEARANCE,
        SettingsPageId.GLASS_CUSTOM,
        -> scheme.tertiaryContainer to scheme.onTertiaryContainer

        else -> scheme.secondaryContainer to scheme.onSecondaryContainer
    }
}
