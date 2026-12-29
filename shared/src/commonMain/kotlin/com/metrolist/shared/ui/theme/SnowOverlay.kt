package com.metrolist.shared.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.utils.PowerSaver
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

internal val SnowWhite = Color(0xFFF4F9FF)
internal val SnowIce = Color(0xFFCFE6FF)
private const val IdleSnowSpeedFactor = 0.65f

/** Unit-radius crystal shapes: star, dendrite, 4-point sparkle, hexagon ring. */
internal fun crystalPaths(): List<Path> {
    fun Path.ray(angle: Float, from: Float, to: Float) {
        moveTo(cos(angle) * from, sin(angle) * from)
        lineTo(cos(angle) * to, sin(angle) * to)
    }
    val step = PI.toFloat() / 3f
    val star = Path().apply { repeat(6) { ray(it * step, 0f, 1f) } }
    val dendrite =
        Path().apply {
            repeat(6) { i ->
                val a = i * step
                ray(a, 0f, 1f)
                val jointX = cos(a) * 0.55f
                val jointY = sin(a) * 0.55f
                for (side in listOf(-0.75f, 0.75f)) {
                    moveTo(jointX, jointY)
                    lineTo(jointX + cos(a + side) * 0.34f, jointY + sin(a + side) * 0.34f)
                }
            }
        }
    val sparkle =
        Path().apply {
            moveTo(0f, -1f)
            quadraticTo(0.12f, -0.12f, 1f, 0f)
            quadraticTo(0.12f, 0.12f, 0f, 1f)
            quadraticTo(-0.12f, 0.12f, -1f, 0f)
            quadraticTo(-0.12f, -0.12f, 0f, -1f)
            close()
        }
    val hexagon =
        Path().apply {
            repeat(6) { i ->
                val x = cos(i * step)
                val y = sin(i * step)
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
    return listOf(star, dendrite, sparkle, hexagon)
}

internal fun DrawScope.crystal(
    paths: List<Path>,
    variant: Int,
    center: Offset,
    radius: Float,
    rotation: Float,
    color: Color,
    alpha: Float,
) {
    if (radius <= 0f || alpha <= 0f) return
    withTransform({
        translate(center.x, center.y)
        rotate(rotation, pivot = Offset.Zero)
        scale(radius, radius, pivot = Offset.Zero)
    }) {
        if (variant == 2) {
            drawPath(paths[variant], color, alpha = alpha)
        } else {
            // Divided by radius because the stroke is scaled together with the path.
            drawPath(paths[variant], color, alpha = alpha, style = Stroke(1.dp.toPx() / radius, cap = StrokeCap.Round))
        }
    }
}

private class Flake(random: Random, index: Int) {
    val variant = if (index % 4 == 0) (index / 4) % 4 else -1 // 25% crystals, -1 is bokeh
    private val near = index % 2 == 1
    val startX = random.nextFloat()
    val startY = random.nextFloat()
    val speed = (if (near) 0.052f else 0.028f) + random.nextFloat() * 0.022f
    val sway = 6f + random.nextFloat() * 16f
    val swayFrequency = 0.4f + random.nextFloat() * 0.7f
    val phase = random.nextFloat() * 2f * PI.toFloat()
    val spin = -20f + random.nextFloat() * 40f
    val radiusDp =
        when {
            variant >= 0 -> 4f + random.nextFloat() * 4f
            near -> 2.2f + random.nextFloat() * 1.4f
            else -> 1f + random.nextFloat() * 0.9f
        }
    val alpha = if (near) 0.55f + random.nextFloat() * 0.20f else 0.35f + random.nextFloat() * 0.18f
    val color = if (random.nextBoolean()) SnowWhite else SnowIce
}

/** Decorative only: no pointer input, so touches pass through. */
@Composable
fun SnowOverlay(isPlaying: Boolean, modifier: Modifier = Modifier) {
    if (!Settings.shared.isSnowTheme || !Settings.shared.snowEffectEnabled || PowerSaver.reduceEffects) return
    val flakes = remember { Random(23).let { random -> List(44) { Flake(random, it) } } }
    val paths = remember { crystalPaths() }
    val time = remember { mutableFloatStateOf(0f) }
    val playing by rememberUpdatedState(isPlaying)

    LaunchedEffect(Unit) {
        var last = 0L
        var rate = if (playing) 1f else IdleSnowSpeedFactor
        while (true) {
            withFrameNanos { now ->
                val delta = if (last == 0L) 0f else ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
                rate += ((if (playing) 1f else IdleSnowSpeedFactor) - rate) * (delta * 2f)
                time.floatValue += delta * rate
            }
        }
    }

    Canvas(modifier) {
        val t = time.floatValue // read in draw phase only: no recomposition per frame
        flakes.forEach { flake ->
            val y = (flake.startY + t * flake.speed) % 1f
            val center =
                Offset(
                    flake.startX * size.width + sin(t * flake.swayFrequency + flake.phase) * flake.sway.dp.toPx(),
                    y * (size.height + 32.dp.toPx()) - 16.dp.toPx(),
                )
            val radius = flake.radiusDp.dp.toPx()
            if (flake.variant < 0) {
                drawCircle(flake.color, radius * 2f, center, alpha = flake.alpha * 0.22f)
                drawCircle(flake.color, radius, center, alpha = flake.alpha)
            } else {
                crystal(paths, flake.variant, center, radius, t * flake.spin, flake.color, flake.alpha)
            }
        }
    }
}

/** A thin, softly uneven layer of snow along the top inner edge of a rounded surface. */
fun Modifier.snowCap(enabled: Boolean, cornerRadius: Dp): Modifier =
    if (!enabled) {
        this
    } else {
        drawWithCache {
            val r = minOf(cornerRadius.toPx(), size.height / 2f, size.width / 2f)
            val depth = 4.dp.toPx()
            val path =
                Path().apply {
                    moveTo(0f, r * 0.6f)
                    cubicTo(0f, r * 0.2f, r * 0.45f, 0f, r, 0f)
                    lineTo(size.width - r, 0f)
                    cubicTo(size.width - r * 0.45f, 0f, size.width, r * 0.2f, size.width, r * 0.6f)
                    cubicTo(size.width - r * 0.3f, depth, size.width - r * 0.7f, depth * 0.6f, size.width - r, depth * 0.8f)
                    val span = (size.width - 2f * r) / 4f
                    for (i in 0 until 4) {
                        val start = size.width - r - span * i
                        val dip = if (i % 2 == 0) depth * 1.35f else depth * 0.9f
                        quadraticTo(start - span / 2f, dip, start - span, depth * 0.7f)
                    }
                    cubicTo(r * 0.7f, depth * 0.6f, r * 0.3f, depth, 0f, r * 0.6f)
                    close()
                }
            onDrawWithContent {
                drawContent()
                drawPath(path, SnowWhite, alpha = 0.72f)
            }
        }
    }
