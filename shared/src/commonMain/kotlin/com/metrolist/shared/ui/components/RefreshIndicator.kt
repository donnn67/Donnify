package com.metrolist.shared.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.pulltorefresh.PullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val SpinnerLineCount = 12

@Composable
fun RefreshIndicator(
    state: PullToRefreshState,
    isRefreshing: Boolean,
    modifier: Modifier = Modifier,
) {
    val pullProgress = state.distanceFraction.takeIf { it.isFinite() }?.coerceIn(0f, 1f) ?: 0f
    val idle = !isRefreshing && pullProgress == 0f

    val rotation = remember { Animatable(0f) }
    LaunchedEffect(isRefreshing) {
        if (isRefreshing) {
            while (isActive) {
                rotation.snapTo(0f)
                rotation.animateTo(360f, tween(durationMillis = 900, easing = LinearEasing))
            }
        } else {
            rotation.snapTo(0f)
        }
    }

    val indicatorOffset = if (isRefreshing) 56.dp else 8.dp + 48.dp * pullProgress
    val indicatorScale = if (isRefreshing) 1f else 0.72f + 0.28f * pullProgress
    val containerColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.92f)
    val borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    val spinnerColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier =
            modifier
                .zIndex(2f)
                .graphicsLayer {
                    translationY = indicatorOffset.toPx()
                    scaleX = indicatorScale
                    scaleY = indicatorScale
                    alpha = if (idle) 0f else if (isRefreshing) 1f else pullProgress.coerceIn(0.2f, 1f)
                }.then(if (idle) Modifier.clearAndSetSemantics {} else Modifier)
                .size(36.dp)
                .clip(CircleShape)
                .background(containerColor)
                .border(0.5.dp, borderColor, CircleShape)
                .padding(9.dp),
        contentAlignment = Alignment.Center,
    ) {
        val angle = rotation.value
        Canvas(Modifier.size(18.dp)) {
            val stroke = 2.dp.toPx()
            val center = this.center
            val outerRadius = size.minDimension / 2f - stroke / 2f
            val innerRadius = outerRadius * 0.45f
            val revealed = pullProgress * SpinnerLineCount
            repeat(SpinnerLineCount) { index ->
                val lineAlpha =
                    if (isRefreshing) {
                        1f - (index / SpinnerLineCount.toFloat()) * 0.78f
                    } else {
                        (revealed - index).coerceIn(0f, 1f)
                    }
                if (lineAlpha <= 0f) return@repeat
                val radians = (index * (360f / SpinnerLineCount) + angle) * PI / 180.0
                val dx = cos(radians).toFloat()
                val dy = sin(radians).toFloat()
                drawLine(
                    color = spinnerColor.copy(alpha = spinnerColor.alpha * lineAlpha),
                    start = Offset(center.x + dx * innerRadius, center.y + dy * innerRadius),
                    end = Offset(center.x + dx * outerRadius, center.y + dy * outerRadius),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
