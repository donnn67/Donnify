package com.metrolist.shared.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.metrolist.shared.ui.utils.PowerSaver

@Composable
fun PlayingEqualizerBars(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    color: Color = MaterialTheme.colorScheme.primary,
) {
    val reduceMotion = PowerSaver.reduceEffects
    val heights =
        if (isPlaying && !reduceMotion) {
            val transition = rememberInfiniteTransition(label = "playingEqualizer")
            listOf(
                transition.animateFloat(
                    initialValue = 0.35f,
                    targetValue = 0.35f,
                    animationSpec =
                        infiniteRepeatable(
                            animation =
                                keyframes {
                                    durationMillis = 760
                                    0.35f at 0
                                    1f at 220
                                    0.5f at 470
                                    0.85f at 760
                                },
                            repeatMode = RepeatMode.Reverse,
                        ),
                    label = "equalizerBar0",
                ).value,
                transition.animateFloat(
                    initialValue = 0.55f,
                    targetValue = 0.55f,
                    animationSpec =
                        infiniteRepeatable(
                            animation =
                                keyframes {
                                    durationMillis = 920
                                    0.4f at 0
                                    1f at 300
                                    0.55f at 610
                                    0.95f at 920
                                },
                            repeatMode = RepeatMode.Reverse,
                        ),
                    label = "equalizerBar1",
                ).value,
                transition.animateFloat(
                    initialValue = 0.35f,
                    targetValue = 0.35f,
                    animationSpec =
                        infiniteRepeatable(
                            animation =
                                keyframes {
                                    durationMillis = 840
                                    0.3f at 0
                                    0.9f at 250
                                    0.45f at 540
                                    1f at 840
                                },
                            repeatMode = RepeatMode.Reverse,
                        ),
                    label = "equalizerBar2",
                ).value,
            )
        } else {
            listOf(0.35f, 0.55f, 0.35f)
        }

    Canvas(modifier.size(width = 16.dp, height = 14.dp)) {
        val barWidth = size.width / 7f
        val gap = (size.width - barWidth * 3f) / 2f
        val cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
        heights.forEachIndexed { index, fraction ->
            val barHeight = size.height * fraction
            val left = index * (barWidth + gap)
            val top = (size.height - barHeight) / 2f
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = cornerRadius,
            )
        }
    }
}
