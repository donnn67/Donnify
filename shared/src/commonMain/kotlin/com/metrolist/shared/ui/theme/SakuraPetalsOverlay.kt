package com.metrolist.shared.ui.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

val SakuraBackgroundBrush: Brush =
    Brush.verticalGradient(
        0f to Color(0xFFF3B7CA),
        0.22f to Color(0xFFF6C8D6),
        0.62f to Color(0xFFFFF9FB),
        1f to Color(0xFFFFFFFF),
    )

private val PetalColors = listOf(Color(0xFFE995B1), Color(0xFFF3B7CA), Color(0xFFD9789B))

// 5x4 pixel petal, drawn as horizontal runs: (x, y, width).
private val PetalShape = listOf(Triple(1, 0, 2), Triple(0, 1, 5), Triple(1, 2, 4), Triple(2, 3, 2))

private fun DrawScope.pixelPetal(origin: Offset, pixel: Float, color: Color, alpha: Float) {
    PetalShape.forEach { (x, y, width) ->
        drawRect(color, origin + Offset(x * pixel, y * pixel), Size(width * pixel, pixel), alpha)
    }
}

private class Petal(random: Random) {
    val x = random.nextFloat()
    val y = random.nextFloat()
    val speed = 0.035f + random.nextFloat() * 0.035f
    val sway = 8f + random.nextFloat() * 18f
    val phase = random.nextFloat() * 2f * PI.toFloat()
    val pixel = 1.6f + random.nextFloat() * 0.9f
    val alpha = 0.35f + random.nextFloat() * 0.2f
    val color = PetalColors[random.nextInt(PetalColors.size)]
}

/** Purely decorative: a Canvas with no pointer input, so touches pass through. */
@Composable
fun SakuraPetalsOverlay(isPlaying: Boolean, modifier: Modifier = Modifier) {
    val petals = remember { Random(7).let { random -> List(15) { Petal(random) } } }
    val time = remember { mutableFloatStateOf(0f) }
    val playing by rememberUpdatedState(isPlaying)

    LaunchedEffect(Unit) {
        var last = 0L
        var rate = if (playing) 1f else 0.06f
        while (true) {
            withFrameNanos { now ->
                val delta = if (last == 0L) 0f else ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
                rate += ((if (playing) 1f else 0.06f) - rate) * (delta * 2f)
                time.floatValue += delta * rate
            }
        }
    }

    Canvas(modifier) {
        val t = time.floatValue // read in draw phase only: no recomposition per frame
        petals.forEach { petal ->
            val y = (petal.y + t * petal.speed) % 1f
            val x = petal.x * size.width + sin(t * 0.9f + petal.phase) * petal.sway.dp.toPx()
            pixelPetal(
                origin = Offset(x, y * (size.height + 40.dp.toPx()) - 20.dp.toPx()),
                pixel = petal.pixel.dp.toPx(),
                color = petal.color,
                alpha = petal.alpha,
            )
        }
    }
}

@Stable
class SakuraBurstState {
    internal val bursts = mutableStateListOf<Burst>()
    private var nextId = 0

    internal class Burst(val id: Int, val origin: Offset, val count: Int)

    /** [origin] is in the overlay's local pixel coordinates. */
    fun burst(origin: Offset) {
        if (bursts.size >= 6) bursts.removeAt(0)
        bursts.add(Burst(nextId++, origin, Random.nextInt(6, 9)))
    }
}

@Composable
fun SakuraBurstOverlay(state: SakuraBurstState, modifier: Modifier = Modifier) {
    state.bursts.forEach { burst ->
        key(burst.id) {
            val progress = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                progress.animateTo(1f, tween(650, easing = LinearEasing))
                state.bursts.remove(burst)
            }
            Canvas(modifier) {
                val p = progress.value
                repeat(burst.count) { i ->
                    val angle = 2f * PI.toFloat() * i / burst.count
                    val distance = 42.dp.toPx() * p * (2f - p)
                    val offset = Offset(cos(angle) * distance, sin(angle) * distance + 20.dp.toPx() * p * p)
                    pixelPetal(burst.origin + offset, 2.dp.toPx(), PetalColors[i % PetalColors.size], 0.8f * (1f - p))
                }
            }
        }
    }
}

/** Remembers where the Like button is, so the player can burst petals around it. */
class SakuraAnchor {
    var coordinates: LayoutCoordinates? = null
}

val LocalSakuraAnchor = staticCompositionLocalOf<SakuraAnchor?> { null }

@Composable
fun Modifier.sakuraAnchor(): Modifier {
    val anchor = LocalSakuraAnchor.current ?: return this
    return onGloballyPositioned { anchor.coordinates = it }
}
