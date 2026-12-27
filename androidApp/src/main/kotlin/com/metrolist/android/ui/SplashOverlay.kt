package com.metrolist.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.android.R
import kotlin.math.roundToInt

// Timeline dalam milidetik.
private const val TOTAL_MS: Int = 1950
private const val FADE_OUT_START: Int = 1700

private val DrawEasing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)
private val SettleEasing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)

// Ukuran diukur dari ikon aplikasi, relatif terhadap tinggi huruf D.
private val GlyphHeight = 112.dp
private val GlyphWidth = GlyphHeight * 0.906f
private val LogoCanvas = GlyphHeight / 0.512f // D mengisi 51,2% tinggi splash_d.png
private val WaifuX = GlyphHeight * 0.455f
private val WaifuY = GlyphHeight * 0.325f
private val WaifuWidth = GlyphHeight * 0.94f
private val WaifuHeight = WaifuWidth * (414f / 396f)
private val MarkWidth = WaifuX + WaifuWidth
private val MarkHeight = WaifuY + WaifuHeight

@Composable
internal fun DonnifySplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val time = remember { Animatable(0f) }
    val currentOnFinished by rememberUpdatedState(onFinished)
    val dBitmap = ImageBitmap.imageResource(R.drawable.splash_d)
    val waifuBitmap = ImageBitmap.imageResource(R.drawable.splash_waifu)

    LaunchedEffect(Unit) {
        time.animateTo(
            targetValue = TOTAL_MS.toFloat(),
            animationSpec = tween(durationMillis = TOTAL_MS, easing = LinearEasing),
        )
        currentOnFinished()
    }

    // Dibaca hanya di fase draw/layer, jadi tidak memicu recomposition.
    fun progress(start: Int, end: Int, easing: Easing): Float =
        easing.transform(((time.value - start) / (end - start)).coerceIn(0f, 1f))

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .graphicsLayer { alpha = 1f - progress(FADE_OUT_START, TOTAL_MS, DrawEasing) }
                .background(Color.Black)
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                },
        contentAlignment = Alignment.Center,
    ) {
        // Komposisi D + karakter.
        Box(
            modifier =
                Modifier
                    .size(MarkWidth, MarkHeight)
                    .graphicsLayer { translationY = -20.dp.toPx() * progress(800, 1400, DrawEasing) },
        ) {
            // D mulai tepat di tengah layar, lalu bergeser memberi ruang untuk karakter.
            Box(
                modifier =
                    Modifier
                        .size(GlyphWidth, GlyphHeight)
                        .graphicsLayer {
                            val remaining = 1f - progress(800, 1400, DrawEasing)
                            translationX = ((MarkWidth - GlyphWidth) / 2).toPx() * remaining
                            translationY = ((MarkHeight - GlyphHeight) / 2).toPx() * remaining
                        },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    modifier =
                        Modifier
                            .requiredSize(LogoCanvas)
                            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen },
                ) {
                    drawLetterD(
                        bitmap = dBitmap,
                        stem = progress(80, 420, DrawEasing),
                        bowl = progress(400, 880, DrawEasing),
                    )
                }
            }

            Canvas(
                modifier =
                    Modifier
                        .offset(x = WaifuX, y = WaifuY)
                        .size(WaifuWidth, WaifuHeight)
                        .graphicsLayer {
                            val enter = progress(860, 1420, SettleEasing)
                            alpha = progress(860, 1140, LinearEasing)
                            translationX = 22.dp.toPx() * (1f - enter)
                            translationY = 26.dp.toPx() * (1f - enter)
                            scaleX = 0.92f + 0.08f * enter
                            scaleY = scaleX
                            transformOrigin = TransformOrigin(0.7f, 1f)
                            compositingStrategy = CompositingStrategy.Offscreen
                        },
            ) {
                drawCharacter(waifuBitmap)
            }
        }

        Text(
            text = "Donnify",
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            letterSpacing = 1.sp,
            modifier =
                Modifier
                    .offset(y = 90.dp)
                    .graphicsLayer {
                        val enter = progress(1100, 1500, SettleEasing)
                        alpha = enter
                        translationY = 8.dp.toPx() * (1f - enter)
                    },
        )
    }
}

/** Memunculkan splash_d.png mengikuti goresan: batang kiri dulu, lalu lengkung kanan. */
private fun DrawScope.drawLetterD(
    bitmap: ImageBitmap,
    stem: Float,
    bowl: Float,
) {
    if (stem <= 0f) return
    val s = size.width
    val full = IntSize(size.width.roundToInt(), size.height.roundToInt())

    if (bowl >= 1f) {
        drawImage(image = bitmap, dstSize = full, filterQuality = FilterQuality.High)
        return
    }

    val stemPath =
        Path().apply {
            moveTo(s * 0.332f, s * 0.23f)
            lineTo(s * 0.332f, s * 0.77f)
        }
    reveal(stemPath, stem, s * 0.14f, StrokeCap.Butt)

    val bowlPath =
        Path().apply {
            moveTo(s * 0.36f, s * 0.30f)
            lineTo(s * 0.48f, s * 0.30f)
            cubicTo(s * 0.60f, s * 0.30f, s * 0.67f, s * 0.38f, s * 0.67f, s * 0.50f)
            cubicTo(s * 0.67f, s * 0.62f, s * 0.60f, s * 0.70f, s * 0.48f, s * 0.70f)
            lineTo(s * 0.36f, s * 0.70f)
        }
    reveal(bowlPath, bowl, s * 0.20f, StrokeCap.Round)

    // Gambar asli hanya tampil di area yang sudah digores.
    drawImage(
        image = bitmap,
        dstSize = full,
        blendMode = BlendMode.SrcIn,
        filterQuality = FilterQuality.High,
    )
}

private fun DrawScope.reveal(
    path: Path,
    progress: Float,
    width: Float,
    cap: StrokeCap,
) {
    if (progress <= 0f) return
    val measure = PathMeasure()
    measure.setPath(path, false)
    val partial = Path()
    measure.getSegment(0f, measure.length * progress, partial, true)
    drawPath(
        path = partial,
        color = Color.White,
        style = Stroke(width = width, cap = cap, join = StrokeJoin.Round),
    )
}

/** Siluet membulat mengikuti bentuk di ikon, dengan bagian bawah yang memudar halus. */
private fun DrawScope.drawCharacter(bitmap: ImageBitmap) {
    val w = size.width
    val h = size.height
    val silhouette =
        Path().apply {
            addRoundRect(
                RoundRect(
                    left = 0f,
                    top = 0f,
                    right = w,
                    bottom = h,
                    topLeftCornerRadius = CornerRadius(w * 0.48f),
                    topRightCornerRadius = CornerRadius(w * 0.44f),
                    bottomRightCornerRadius = CornerRadius(w * 0.46f),
                    bottomLeftCornerRadius = CornerRadius(w * 0.22f),
                ),
            )
        }
    clipPath(silhouette) {
        drawImage(
            image = bitmap,
            dstSize = IntSize(w.roundToInt(), h.roundToInt()),
            filterQuality = FilterQuality.High,
        )
    }
    drawRect(
        brush = Brush.verticalGradient(0.84f to Color.Black, 1f to Color.Transparent),
        blendMode = BlendMode.DstIn,
    )
}
