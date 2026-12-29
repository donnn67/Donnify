package com.metrolist.shared.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.utils.PowerSaver
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val SpinnerLineCount = 12

/** Spinner 12 garis membulat ala iOS yang mengikuti warna konten/tema aktif. */
@Composable
fun IosSpinner(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    color: Color = LocalContentColor.current,
) {
    val reduceMotion = PowerSaver.reduceEffects
    val motionScale = rememberCoroutineScope().coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(reduceMotion, motionScale) {
        if (reduceMotion || motionScale <= 0f) {
            rotation.snapTo(0f)
            return@LaunchedEffect
        }
        while (isActive) {
            rotation.snapTo(0f)
            rotation.animateTo(360f, tween(durationMillis = 900, easing = LinearEasing))
        }
    }

    val spinnerSize = size
    Canvas(modifier = modifier.size(spinnerSize).progressSemantics()) {
        val diameter = spinnerSize.toPx()
        val stroke = diameter * 0.09f
        val center = this.center
        val outerRadius = this.size.minDimension / 2f - stroke / 2f
        val innerRadius = outerRadius * 0.42f
        val angle = rotation.value
        repeat(SpinnerLineCount) { index ->
            val lineAlpha = 1f - (index / SpinnerLineCount.toFloat()) * 0.78f
            val radians = (index * (360f / SpinnerLineCount) + angle) * PI / 180.0
            val dx = cos(radians).toFloat()
            val dy = sin(radians).toFloat()
            drawLine(
                color = color.copy(alpha = color.alpha * lineAlpha),
                start = Offset(center.x + dx * innerRadius, center.y + dy * innerRadius),
                end = Offset(center.x + dx * outerRadius, center.y + dy * outerRadius),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
    }
}
