@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.shared.ui.wrapped

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.wrapped_home_body
import com.metrolist.shared.generated.resources.wrapped_home_card_dismissed
import com.metrolist.shared.generated.resources.wrapped_home_title
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.rememberDecorativeAnimationPhase
import com.metrolist.shared.ui.glass.glassRim
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.utils.PowerSaver
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.todayIn
import org.jetbrains.compose.resources.stringResource
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.time.Clock

internal fun wrappedHomeCardPending(today: LocalDate): Boolean =
    today.month == Month.DECEMBER && Settings.shared.wrappedCardDismissedYear != today.year

/** The Home card runs from December 3 until it is swiped away or the recap is watched to its last chapter. */
internal fun wrappedHomeCardDue(today: LocalDate): Boolean = wrappedHomeCardPending(today) && today.day >= 3

/**
 * A December Home card announcing this year's Metrolist Wrapped. Tapping opens the recap; swiping it away
 * retires it for the year and reports where Wrapped stays available through [onDismissed].
 */
@Composable
fun WrappedHomeCard(
    onClick: () -> Unit,
    onDismissed: (message: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val today = Clock.System.todayIn(TimeZone.currentSystemDefault())
    var dismissed by remember { mutableStateOf(false) }
    if (dismissed || !wrappedHomeCardDue(today)) return
    val message = stringResource(Res.string.wrapped_home_card_dismissed, today.year.toString())
    val state =
        remember {
            SwipeToDismissBoxState(SwipeToDismissBoxValue.Settled, positionalThreshold = { it * 0.4f })
        }
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        backgroundContent = {},
        onDismiss = {
            Settings.shared.wrappedCardDismissedYear = today.year
            dismissed = true
            onDismissed(message)
        },
    ) {
        WrappedHomeCardContent(today.year.toString(), onClick)
    }
}

@Composable
private fun WrappedHomeCardContent(
    year: String,
    onClick: () -> Unit,
) {
    val c = MaterialTheme.colorScheme
    val dark = c.surface.luminance() < 0.5f
    val ink = c.onSurface
    val shape = RoundedCornerShape(28.dp)
    val fullTitle = stringResource(Res.string.wrapped_home_title, year)
    val motionEnabled = wrappedMotionEnabled() && !PowerSaver.reduceEffects
    val phase =
        rememberDecorativeAnimationPhase(
            cycleMillis = 18_000,
            running = motionEnabled,
            reverse = true,
        )
    val baseStart = if (dark) c.surfaceContainerHigh else c.surfaceContainerLow
    val baseEnd = if (dark) c.surfaceContainer else c.surfaceContainerHigh
    val auraAlpha = if (dark) 0.34f else 0.25f
    Surface(
        onClick = onClick,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .glassRim(shape)
                .semantics { contentDescription = fullTitle },
        shape = shape,
        color = Color.Transparent,
        contentColor = ink,
    ) {
        Box(Modifier.fillMaxWidth().height(166.dp).clip(shape)) {
            WrappedAuraBackground(
                phase = phase,
                baseStart = baseStart,
                baseEnd = baseEnd,
                auraA = c.primary,
                auraB = c.tertiary,
                auraC = c.secondary,
                auraAlpha = auraAlpha,
                modifier = Modifier.matchParentSize(),
            )
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = year,
                        color = ink,
                        style =
                            MaterialTheme.typography.displayMedium.copy(
                                fontWeight = FontWeight.Black,
                                fontSize = 50.sp,
                                lineHeight = 50.sp,
                                letterSpacing = (-0.04).em,
                                fontFeatureSettings = "tnum",
                            ),
                        maxLines = 1,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(Res.string.wrapped_home_body),
                        color = ink.copy(alpha = if (dark) 0.78f else 0.72f),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    modifier =
                        Modifier
                            .height(36.dp)
                            .clip(CircleShape)
                            .background(c.primary, CircleShape)
                            .border(0.75.dp, c.primary.copy(alpha = 0.35f), CircleShape)
                            .padding(horizontal = 15.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = MetrolistIcons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = c.onPrimary,
                        modifier =
                            Modifier.size(18.dp).graphicsLayer {
                                translationX = sin(phase.value * 2f * PI.toFloat()) * 1.5.dp.toPx()
                            },
                    )
                }
            }
        }
    }
}

@Composable
private fun WrappedAuraBackground(
    phase: State<Float>,
    baseStart: Color,
    baseEnd: Color,
    auraA: Color,
    auraB: Color,
    auraC: Color,
    auraAlpha: Float,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush =
                Brush.linearGradient(
                    colors = listOf(baseStart, baseEnd),
                    start = Offset.Zero,
                    end = Offset(w, h),
                ),
        )
        val angle = phase.value * 2f * PI.toFloat()
        val largeRadius = maxOf(w, h) * 0.58f
        val blobA =
            Offset(
                x = w * (0.16f + 0.10f * cos(angle * 0.85f)),
                y = h * (0.20f + 0.14f * sin(angle * 0.70f)),
            )
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(auraA.copy(alpha = auraAlpha), Color.Transparent),
                    center = blobA,
                    radius = largeRadius,
                ),
            radius = largeRadius,
            center = blobA,
        )
        val blobB =
            Offset(
                x = w * (0.84f + 0.10f * sin(angle * 0.78f + 1.3f)),
                y = h * (0.78f + 0.12f * cos(angle * 0.92f + 0.4f)),
            )
        val radiusB = largeRadius * 0.9f
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(auraB.copy(alpha = auraAlpha), Color.Transparent),
                    center = blobB,
                    radius = radiusB,
                ),
            radius = radiusB,
            center = blobB,
        )
        val blobC =
            Offset(
                x = w * (0.62f + 0.16f * cos(angle * 0.60f + 2.1f)),
                y = h * (0.12f + 0.18f * sin(angle * 0.74f + 0.8f)),
            )
        val radiusC = largeRadius * 0.72f
        drawCircle(
            brush =
                Brush.radialGradient(
                    colors = listOf(auraC.copy(alpha = auraAlpha * 0.8f), Color.Transparent),
                    center = blobC,
                    radius = radiusC,
                ),
            radius = radiusC,
            center = blobC,
        )
        drawCircle(
            color = auraA.copy(alpha = auraAlpha * 0.28f),
            radius = h * 0.42f,
            center = Offset(w * (0.9f + 0.05f * sin(angle * 0.7f)), h * 0.22f),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}
