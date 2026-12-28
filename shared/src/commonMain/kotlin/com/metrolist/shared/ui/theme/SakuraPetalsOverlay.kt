package com.metrolist.shared.ui.theme

import androidx.compose.foundation.ScrollState
import androidx.compose.ui.text.TextLayoutResult
import com.metrolist.shared.settings.Settings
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

val SakuraText = Color(0xFF2C1A22)

private val SakuraPixelColors =
    mapOf(
        'o' to Color(0xFFD9789B), // outline
        'p' to Color(0xFFEDA9C0),
        'l' to Color(0xFFF8D3DF),
        'y' to Color(0xFFF2A91E), // centre
    )

private class PixelRun(val x: Int, val y: Int, val width: Int, val color: Color)

/** A sprite drawn from text rows; neighbouring pixels of one colour merge into one rect (no alpha seams). */
private class PixelSprite(vararg rows: String) {
    val width = rows.maxOf { it.length }
    val height = rows.size
    val runs =
        buildList {
            rows.forEachIndexed { y, row ->
                var x = 0
                while (x < row.length) {
                    var end = x + 1
                    while (end < row.length && row[end] == row[x]) end++
                    SakuraPixelColors[row[x]]?.let { add(PixelRun(x, y, end - x, it)) }
                    x = end
                }
            }
        }
}

private val FlowerSprite =
    PixelSprite(
        "....ooo....",
        "...olllo...",
        ".ooolllooo.",
        "olllppplllo",
        "ollpyyypllo",
        ".oopyyypoo.",
        ".olppypplo.",
        "olllpoplllo",
        "olllo.olllo",
        ".ooo...ooo.",
    )

private val PetalSprite =
    PixelSprite(
        ".oo.oo.",
        "ollolpo",
        "ollllpo",
        ".olppo.",
        "..opo..",
        "...o...",
    )

/** Draws [sprite] centred on [center]. */
private fun DrawScope.pixelSprite(sprite: PixelSprite, center: Offset, pixel: Float, alpha: Float) {
    val origin = center - Offset(sprite.width * pixel / 2f, sprite.height * pixel / 2f)
    sprite.runs.forEach { run ->
        drawRect(run.color, origin + Offset(run.x * pixel, run.y * pixel), Size(run.width * pixel, pixel), alpha)
    }
}

private class Petal(random: Random, val sprite: PixelSprite) {
    val x = random.nextFloat()
    val y = random.nextFloat()
    val speed = 0.035f + random.nextFloat() * 0.035f
    val sway = 8f + random.nextFloat() * 18f
    val phase = random.nextFloat() * 2f * PI.toFloat()
    val pixel = if (sprite === FlowerSprite) 1.7f + random.nextFloat() * 0.5f else 2f + random.nextFloat() * 0.6f
    val alpha = 0.65f + random.nextFloat() * 0.2f
}

/** Purely decorative: a Canvas with no pointer input, so touches pass through. */
@Composable
fun SakuraPetalsOverlay(isPlaying: Boolean, modifier: Modifier = Modifier) {
    val petals = remember { Random(7).let { random -> List(16) { Petal(random, if (it % 10 == 0 || it % 10 == 3 || it % 10 == 7) FlowerSprite else PetalSprite) } } }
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
            pixelSprite(
                sprite = petal.sprite,
                center = Offset(x, y * (size.height + 40.dp.toPx()) - 20.dp.toPx()),
                pixel = petal.pixel.dp.toPx(),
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
                    pixelSprite(PetalSprite, burst.origin + offset, 1.8.dp.toPx(), 0.85f * (1f - p))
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

/**
 * Places a burst on the deleted character of a state-based BasicTextField. Nothing here is Compose state
 * read by the field, so a burst never recomposes it.
 */
@Stable
class SakuraTextBurstState {
    val bursts = SakuraBurstState()
    val scrollState = ScrollState(0)
    var textLayout: (() -> TextLayoutResult?)? = null
    var text: LayoutCoordinates? = null
    var host: LayoutCoordinates? = null

    /** [index] is the cursor position where the removed character started. */
    fun burstAt(index: Int) {
        if (!Settings.shared.sakuraThemeEnabled || !Settings.shared.sakuraPetalsEnabled) return
        val layout = textLayout?.invoke() ?: return
        val from = text?.takeIf { it.isAttached } ?: return
        val to = host?.takeIf { it.isAttached } ?: return
        val cursor = layout.getCursorRect(index.coerceIn(0, layout.layoutInput.text.length))
        bursts.burst(to.localPositionOf(from, Offset(cursor.left - scrollState.value, cursor.center.y)))
    }
}
