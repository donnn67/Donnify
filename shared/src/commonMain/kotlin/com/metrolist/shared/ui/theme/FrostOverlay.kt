package com.metrolist.shared.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.utils.PowerSaver
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.delay

private const val Haze = 0.3f
private const val DeepFreezeDelayMillis = 5_000L

/** Anchor on a screen edge (0..1), offset from it in dp, and the moment (0..1) the segment appears. */
private class Crack(val anchor: Offset, val from: Offset, val to: Offset, val at: Float)

private fun buildCracks(): List<Crack> {
    val random = Random(47)
    val pi = PI.toFloat()
    // Edge anchor to the direction pointing inwards.
    val roots =
        listOf(
            Offset(0f, 0.08f) to 0.25f,
            Offset(1f, 0.16f) to pi - 0.3f,
            Offset(0f, 0.62f) to -0.2f,
            Offset(1f, 0.74f) to pi + 0.25f,
            Offset(0.2f, 1f) to -pi / 2f,
            Offset(0.85f, 0f) to pi / 2f,
        )
    return buildList {
        roots.forEach { (anchor, heading) ->
            var tip = Offset.Zero
            repeat(5) { i ->
                val angle = heading + (random.nextFloat() - 0.5f) * 0.9f
                val next = tip + Offset(cos(angle), sin(angle)) * (10f + random.nextFloat() * 10f)
                add(Crack(anchor, tip, next, i / 5f))
                if (i % 2 == 1) {
                    val side = angle + if (random.nextBoolean()) 0.9f else -0.9f
                    add(Crack(anchor, next, next + Offset(cos(side), sin(side)) * 11f, (i + 1) / 6f))
                }
                tip = next
            }
        }
    }
}

/** Frost while a loaded song is paused; it shatters on resume. Never takes pointer input. */
@Composable
fun FrostOverlay(hasActiveMedia: Boolean, isPlaying: Boolean, modifier: Modifier = Modifier) {
    if (!Settings.shared.isSnowTheme) return
    val reduce = PowerSaver.reduceEffects
    val frost = remember { Animatable(0f) }
    val shatter = remember { Animatable(1f) }
    val shatterStrength = remember { Animatable(0f) }
    val cracks = remember { buildCracks() }
    val paths = remember { crystalPaths() }

    LaunchedEffect(hasActiveMedia, isPlaying, reduce) {
        shatter.snapTo(1f)
        when {
            !hasActiveMedia -> frost.snapTo(0f)
            reduce -> frost.snapTo(if (isPlaying) 0f else Haze)
            !isPlaying -> {
                // The short delay hides the pause blip between two tracks.
                frost.animateTo(Haze, tween(900, delayMillis = 600))
                delay(DeepFreezeDelayMillis - 1_500L)
                frost.animateTo(1f, tween(4_000, easing = LinearEasing))
            }
            frost.value > Haze + 0.05f -> {
                shatterStrength.snapTo(frost.value)
                frost.snapTo(0f)
                shatter.snapTo(0f)
                shatter.animateTo(1f, tween(650, easing = LinearEasing))
            }
            else -> frost.animateTo(0f, tween(600))
        }
    }

    Canvas(modifier) {
        val level = frost.value
        if (level > 0f) {
            val reach = size.minDimension * (0.34f + 0.22f * level)
            for (corner in listOf(Offset.Zero, Offset(size.width, 0f), Offset(0f, size.height), Offset(size.width, size.height))) {
                drawCircle(
                    Brush.radialGradient(
                        listOf(SnowIce.copy(alpha = 0.22f * level), Color.Transparent),
                        center = corner,
                        radius = reach,
                    ),
                    radius = reach,
                    center = corner,
                )
            }
            val grow = ((level - Haze) / (1f - Haze)).coerceIn(0f, 1f)
            cracks.forEach { crack ->
                val part = ((grow - crack.at) * 6f).coerceIn(0f, 1f)
                if (part > 0f) {
                    val origin = Offset(crack.anchor.x * size.width, crack.anchor.y * size.height)
                    val from = origin + crack.from * 1.dp.toPx()
                    val to = origin + (crack.from + (crack.to - crack.from) * part) * 1.dp.toPx()
                    drawLine(SnowIce, from, to, strokeWidth = 0.9.dp.toPx(), cap = StrokeCap.Round, alpha = 0.34f)
                }
            }
        }
        val p = shatter.value
        if (p < 1f) {
            val ease = p * (2f - p)
            val alpha = (1f - p) * shatterStrength.value * 0.75f
            cracks.forEachIndexed { i, crack ->
                val origin = Offset(crack.anchor.x * size.width, crack.anchor.y * size.height)
                val start = origin + crack.to * 1.dp.toPx()
                // Shards fly toward the middle of the screen and fall slightly.
                val push = (center - start) * (0.18f * ease * (0.4f + (i % 5) * 0.2f))
                val drop = Offset(0f, 36.dp.toPx() * p * p)
                crystal(paths, if (i % 3 == 0) 3 else 2, start + push + drop, (5 + i % 4 * 2).dp.toPx(), i * 37f + p * 160f, SnowIce, alpha)
            }
        }
    }
}
