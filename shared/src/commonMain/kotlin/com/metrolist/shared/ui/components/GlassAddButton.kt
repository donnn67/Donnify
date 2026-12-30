package com.metrolist.shared.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.theme.WinterAccent
import com.metrolist.shared.ui.theme.WinterHairline
import com.metrolist.shared.ui.theme.WinterSurface
import com.metrolist.shared.ui.theme.WinterText

/** Liquid Glass "+" button (safe inside glassSource). [content] anchors a popup menu to the button. */
@Composable
fun GlassAddButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expanded: Boolean = true,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val bg = MaterialTheme.colorScheme.background
    val isDark = (bg.red + bg.green + bg.blue) / 3f < 0.5f
    val snow = Settings.shared.isSnowTheme

    val fill =
        when {
            snow -> WinterSurface.copy(alpha = 0.72f)
            isDark -> Color.Black.copy(alpha = 0.54f)
            else -> Color.White.copy(alpha = 0.72f)
        }
    val sheen =
        when {
            snow -> Brush.verticalGradient(listOf(WinterAccent.copy(alpha = 0.16f), Color.Transparent, WinterAccent.copy(alpha = 0.05f)))
            isDark -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.03f)))
            else -> Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.12f)))
        }
    val rim =
        when {
            snow -> Brush.linearGradient(listOf(WinterHairline, WinterAccent.copy(alpha = 0.04f), WinterHairline))
            isDark -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.50f), Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.28f)))
            else -> Brush.linearGradient(listOf(Color.White.copy(alpha = 0.95f), Color.Black.copy(alpha = 0.08f), Color.White.copy(alpha = 0.60f)))
        }
    val contentColor =
        when {
            snow -> WinterText
            isDark -> Color.White
            else -> Color(0xFF1C1C1E)
        }

    Box(modifier) {
        Row(
            Modifier
                .shadow(elevation = 8.dp, shape = CircleShape, clip = false)
                .clip(CircleShape)
                .background(fill, CircleShape)
                .background(sheen, CircleShape)
                .border(1.dp, rim, CircleShape)
                .clickable(onClick = onClick)
                .semantics { contentDescription = label }
                .height(52.dp)
                .widthIn(min = 52.dp)
                .padding(horizontal = 18.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("+", color = contentColor, style = MaterialTheme.typography.headlineSmall)
            AnimatedVisibility(visible = expanded) {
                Text(
                    label,
                    color = contentColor,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
        }
        content()
    }
}
