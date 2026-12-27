package com.metrolist.android.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.metrolist.android.R
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val SPLASH_DURATION_MS = 800L

@Composable
internal fun DonnifySplashOverlay(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dAlpha = remember { Animatable(0f) }
    val dScale = remember { Animatable(0.92f) }
    val waifuAlpha = remember { Animatable(0f) }
    val waifuSlide = remember { Animatable(0f) }
    val overlayAlpha = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        coroutineScope {
            launch { dAlpha.animateTo(1f, tween(durationMillis = 220, easing = FastOutSlowInEasing)) }
            launch { dScale.animateTo(1f, tween(durationMillis = 260, easing = FastOutSlowInEasing)) }
            launch {
                delay(180L)
                launch { waifuAlpha.animateTo(1f, tween(durationMillis = 200, easing = FastOutSlowInEasing)) }
                waifuSlide.animateTo(1f, tween(durationMillis = 360, easing = FastOutSlowInEasing))
            }
        }
        delay(60L)
        overlayAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = (SPLASH_DURATION_MS - 600L).toInt(), easing = LinearOutSlowInEasing),
        )
        onFinished()
    }

    BoxWithConstraints(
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
        val dBoxSize = (minOf(maxWidth, maxHeight) * 0.62f).coerceAtMost(260.dp)
        val waifuWidth = dBoxSize * 0.28f
        val waifuHeight = waifuWidth * (414f / 396f)
        // Visible glyph bounds within splash_d.png (2048x2048).
        val glyphRight = dBoxSize * 0.732f
        val glyphBottom = dBoxSize * 0.756f

        Box(
            modifier = Modifier.align(Alignment.Center).size(dBoxSize),
        ) {
            Image(
                painter = painterResource(R.drawable.splash_d),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier =
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            alpha = layerAlpha * dAlpha.value
                            scaleX = dScale.value
                            scaleY = dScale.value
                        },
            )
            Image(
                painter = painterResource(R.drawable.splash_waifu),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier =
                    Modifier
                        .align(Alignment.TopStart)
                        .offset(
                            x = glyphRight - waifuWidth / 2,
                            y = glyphBottom - waifuHeight / 2,
                        )
                        .size(waifuWidth, waifuHeight)
                        .graphicsLayer {
                            alpha = layerAlpha * waifuAlpha.value
                            val remaining = 1f - waifuSlide.value
                            translationX = 72.dp.toPx() * remaining
                            translationY = 56.dp.toPx() * remaining
                        },
            )
        }
    }
}
