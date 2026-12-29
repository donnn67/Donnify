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
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.sakura_petal
import com.metrolist.shared.generated.resources.sakura_petal_1
import com.metrolist.shared.ui.utils.PowerSaver
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import org.jetbrains.compose.resources.imageResource

val SakuraBackgroundBrush: Brush =
    Brush.verticalGradient(
        0f to Color(0xFFF3B7CA),
        0.22f to Color(0xFFF6C8D6),
        0.62f to Color(0xFFFFF9FB),
        1f to Color(0xFFFFFFFF),
    )

val SakuraText = Color(0xFF2C1A22)
val SakuraBlushMilk = Color(0xFFFFF9FB)
val SakuraRoseFrost = Color(0xFFF7D9E5)
val SakuraStrawberryMilk = Color(0xFFF3B7CA)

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

private class Petal(random: Random, val variant: Int) {
    val startX = random.nextFloat()
    val startY = random.nextFloat()
    val speed = 0.026f + random.nextFloat() * 0.034f
    val swayAmplitude = 10f + random.nextFloat() * 22f
    val swayFrequency = 0.55f + random.nextFloat() * 0.75f
    val swayPhase = random.nextFloat() * 2f * PI.toFloat()
    val rotationStart = random.nextFloat() * 360f
    val rotationSpeed = -16f + random.nextFloat() * 32f
    val tumbleSpeed = 1.1f + random.nextFloat() * 1.9f
    val tumblePhase = random.nextFloat() * 2f * PI.toFloat()
    val sizeDp = 15f + random.nextFloat() * 15f
    val alpha = (0.45f + random.nextFloat() * 0.35f).coerceAtMost(0.80f)
}

private fun DrawScope.drawPetal(
    image: ImageBitmap?,
    center: Offset,
    sizePx: Float,
    rotation: Float,
    scaleX: Float,
    alpha: Float,
) {
    if (image != null) {
        val aspect = image.width.toFloat() / image.height.toFloat()
        val width = (if (aspect >= 1f) sizePx else sizePx * aspect).roundToInt().coerceAtLeast(1)
        val height = (if (aspect >= 1f) sizePx / aspect else sizePx).roundToInt().coerceAtLeast(1)
        withTransform({
            translate(center.x, center.y)
            rotate(rotation, pivot = Offset.Zero)
            scale(scaleX, 1f, pivot = Offset.Zero)
        }) {
            drawImage(
                image = image,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(image.width, image.height),
                dstOffset = IntOffset(-width / 2, -height / 2),
                dstSize = IntSize(width, height),
                alpha = alpha,
                filterQuality = FilterQuality.Medium,
            )
        }
    } else {
        // Vector fallback: a curved pink-peach petal.
        val width = sizePx
        val height = sizePx * 1.12f
        withTransform({
            translate(center.x, center.y)
            rotate(rotation, pivot = Offset.Zero)
            scale(scaleX, 1f, pivot = Offset.Zero)
        }) {
            val path =
                Path().apply {
                    moveTo(0f, -height * 0.52f)
                    cubicTo(width * 0.42f, -height * 0.36f, width * 0.50f, height * 0.12f, 0f, height * 0.52f)
                    cubicTo(-width * 0.50f, height * 0.12f, -width * 0.42f, -height * 0.36f, 0f, -height * 0.52f)
                    close()
                }
            drawPath(
                path = path,
                brush =
                    Brush.linearGradient(
                        colors =
                            listOf(
                                Color(0xFFF4A8C0).copy(alpha = alpha),
                                Color(0xFFF7C2D2).copy(alpha = alpha),
                                Color(0xFFF6D4C2).copy(alpha = alpha),
                            ),
                        start = Offset(0f, -height * 0.5f),
                        end = Offset(0f, height * 0.5f),
                    ),
            )
        }
    }
}

private const val IdlePetalSpeedFactor = 0.65f

/** Purely decorative: a Canvas with no pointer input, so touches pass through. */
@Composable
fun SakuraPetalsOverlay(isPlaying: Boolean, modifier: Modifier = Modifier) {
    if (!Settings.shared.sakuraThemeEnabled || PowerSaver.reduceEffects) return
    val firstPetal = imageResource(Res.drawable.sakura_petal)
    val secondPetal = imageResource(Res.drawable.sakura_petal_1)
    val petalImages = remember(firstPetal, secondPetal) { listOf(firstPetal, secondPetal) }
    val petals =
        remember {
            Random(11).let { random ->
                List(20) { index -> Petal(random, variant = if (index % 3 == 0) 1 else 0) }
            }
        }
    val time = remember { mutableFloatStateOf(0f) }
    val playing by rememberUpdatedState(isPlaying)

    LaunchedEffect(Unit) {
        var last = 0L
        var rate = if (playing) 1f else IdlePetalSpeedFactor
        while (true) {
            withFrameNanos { now ->
                val delta = if (last == 0L) 0f else ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
                val targetRate = if (playing) 1f else IdlePetalSpeedFactor
                rate += (targetRate - rate) * (delta * 2f)
                time.floatValue += delta * rate
            }
        }
    }

    Canvas(modifier) {
        val t = time.floatValue // read in draw phase only: no recomposition per frame
        petals.forEach { petal ->
            val y = (petal.startY + t * petal.speed) % 1f
            val x =
                petal.startX * size.width +
                    sin(t * petal.swayFrequency + petal.swayPhase) * petal.swayAmplitude.dp.toPx()
            val rotation = (petal.rotationStart + t * petal.rotationSpeed) % 360f
            val rawScaleX = cos(t * petal.tumbleSpeed + petal.tumblePhase)
            val scaleX = if (rawScaleX >= 0f) rawScaleX.coerceAtLeast(0.22f) else rawScaleX.coerceAtMost(-0.22f)
            drawPetal(
                image = petalImages[petal.variant % petalImages.size],
                center = Offset(x, y * (size.height + 48.dp.toPx()) - 24.dp.toPx()),
                sizePx = petal.sizeDp.dp.toPx(),
                rotation = rotation,
                scaleX = scaleX,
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
    val snow = Settings.shared.isSnowTheme
    val crystals = remember { crystalPaths() }
    state.bursts.forEach { burst ->
        key(burst.id) {
            val progress = remember { Animatable(0f) }
            LaunchedEffect(Unit) {
                progress.animateTo(1f, tween(if (snow) 480 else 650, easing = LinearEasing))
                state.bursts.remove(burst)
            }
            Canvas(modifier) {
                val p = progress.value
                if (snow) {
                    // Ice shimmer: two quick rings of glints, no gravity.
                    repeat(burst.count) { i ->
                        val angle = 2f * PI.toFloat() * i / burst.count + if (i % 2 == 0) 0f else 0.3f
                        val distance = (if (i % 2 == 0) 34 else 22).dp.toPx() * p * (2f - p)
                        crystal(
                            paths = crystals,
                            variant = if (i % 3 == 0) 0 else 2,
                            center = burst.origin + Offset(cos(angle) * distance, sin(angle) * distance),
                            radius = (if (i % 2 == 0) 5 else 3).dp.toPx() * (1f - p * 0.5f),
                            rotation = p * 90f,
                            color = if (i % 2 == 0) SnowWhite else WinterAccent,
                            alpha = 0.95f * (1f - p),
                        )
                    }
                    return@Canvas
                }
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
        if (!Settings.shared.seasonalEffectEnabled) return
        val layout = textLayout?.invoke() ?: return
        val from = text?.takeIf { it.isAttached } ?: return
        val to = host?.takeIf { it.isAttached } ?: return
        val cursor = layout.getCursorRect(index.coerceIn(0, layout.layoutInput.text.length))
        bursts.burst(to.localPositionOf(from, Offset(cursor.left - scrollState.value, cursor.center.y)))
    }
}
