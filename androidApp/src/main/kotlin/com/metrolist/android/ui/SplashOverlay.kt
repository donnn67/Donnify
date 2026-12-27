package com.metrolist.android.ui

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.android.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
internal fun DonnifySplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stemProgress = remember { Animatable(0f) }
    val curveProgress = remember { Animatable(0f) }
    val glyphAlpha = remember { Animatable(1f) }
    val dBitmapAlpha = remember { Animatable(0f) }
    val waifuProgress = remember { Animatable(0f) }
    val textProgress = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            launch {
                stemProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                )
            }
            launch {
                delay(220L)
                curveProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = (560 - 220).toInt(), easing = LinearOutSlowInEasing),
                )
            }
            launch {
                delay(500L)
                launch {
                    dBitmapAlpha.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                    )
                }
                glyphAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
                )
            }
            launch {
                delay(520L)
                waifuProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing),
                )
            }
            launch {
                delay(820L)
                textProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
                )
            }
            launch {
                delay(1450L)
                overlayAlpha.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(durationMillis = 250, easing = LinearOutSlowInEasing),
                )
            }
        }
        onFinished()
    }

    val waifuBitmap = ImageBitmap.imageResource(R.drawable.splash_waifu)
    val logoSize = 140.dp
    val waifuWidth = logoSize * 0.28f
    val waifuHeight = waifuWidth * (414f / 396f)
    // Visible glyph bounds within splash_d.png (2048x2048).
    val glyphRight = logoSize * 0.732f
    val glyphBottom = logoSize * 0.756f

    Box(
        modifier =
            modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = overlayAlpha.value))
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            awaitPointerEvent().changes.forEach { it.consume() }
                        }
                    }
                },
    ) {
        val layerAlpha = overlayAlpha.value

        Box(
            modifier = Modifier.align(Alignment.Center).size(logoSize),
        ) {
            Canvas(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = layerAlpha * glyphAlpha.value },
            ) {
                val left = size.width * 0.268f
                val right = size.width * 0.732f
                val top = size.height * 0.244f
                val bottom = size.height * 0.756f
                val midY = (top + bottom) / 2f
                val glyphWidth = right - left
                val glyphHeight = bottom - top
                val strokeWidth = size.minDimension * 0.085f

                val stemPath =
                    Path().apply {
                        moveTo(left, top)
                        lineTo(left, bottom)
                    }
                drawPartialPath(
                    path = stemPath,
                    progress = stemProgress.value,
                    strokeWidth = strokeWidth,
                )

                val curvePath =
                    Path().apply {
                        moveTo(left, top)
                        cubicTo(
                            left + glyphWidth * 0.62f,
                            top,
                            right,
                            top + glyphHeight * 0.18f,
                            right,
                            midY,
                        )
                        cubicTo(
                            right,
                            bottom - glyphHeight * 0.18f,
                            left + glyphWidth * 0.62f,
                            bottom,
                            left,
                            bottom,
                        )
                    }
                drawPartialPath(
                    path = curvePath,
                    progress = curveProgress.value,
                    strokeWidth = strokeWidth,
                )
            }

            Image(
                painter = painterResource(R.drawable.splash_d),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = layerAlpha * dBitmapAlpha.value },
            )

            Box(
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = glyphRight - waifuWidth / 2,
                            y = glyphBottom - waifuHeight / 2,
                        )
                        .size(waifuWidth, waifuHeight)
                        .graphicsLayer {
                            alpha = layerAlpha * waifuProgress.value
                            val remaining = 1f - waifuProgress.value
                            translationX = 72.dp.toPx() * remaining
                            translationY = 56.dp.toPx() * remaining
                        },
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    drawIntoCanvas { canvas ->
                        canvas.saveLayer(Rect(0f, 0f, canvasWidth, canvasHeight), Paint())
                    }
                    drawImage(
                        image = waifuBitmap,
                        dstSize = IntSize(canvasWidth.roundToInt(), canvasHeight.roundToInt()),
                        filterQuality = FilterQuality.High,
                    )
                    drawRect(
                        brush =
                            Brush.radialGradient(
                                colorStops =
                                    arrayOf(
                                        0f to Color.Black,
                                        0.68f to Color.Black,
                                        1f to Color.Transparent,
                                    ),
                                center = Offset(canvasWidth / 2f, canvasHeight / 2f),
                                radius = maxOf(canvasWidth, canvasHeight) * 0.72f,
                            ),
                        topLeft = Offset.Zero,
                        size = Size(canvasWidth, canvasHeight),
                        blendMode = BlendMode.DstIn,
                    )
                    drawIntoCanvas { canvas -> canvas.restore() }
                }
            }

            Text(
                text = "Donnify",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = glyphBottom + 2.dp)
                        .graphicsLayer {
                            alpha = layerAlpha * textProgress.value
                            translationY = (1f - textProgress.value) * 8.dp.toPx()
                        },
            )
        }
    }
}

private fun DrawScope.drawPartialPath(
    path: Path,
    progress: Float,
    strokeWidth: Float,
) {
    if (progress <= 0f) return
    val measure = PathMeasure()
    measure.setPath(path, false)
    val length = measure.length
    if (length <= 0f) return
    val partial = Path()
    measure.getSegment(0f, length * progress.coerceIn(0f, 1f), partial, true)
    drawPath(
        path = partial,
        color = Color.White,
        style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round),
    )
}
