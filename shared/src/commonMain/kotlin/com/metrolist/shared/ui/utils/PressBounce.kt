package com.metrolist.shared.ui.utils

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput

/**
 * Subtle press feedback that scales content to 97%. Pointer events are only observed on the initial
 * pass, so clicking, scrolling, dragging and swipe gestures keep working unchanged.
 */
fun Modifier.pressBounce(enabled: Boolean = true): Modifier =
    composed {
        val reduceMotion = PowerSaver.reduceEffects
        if (!enabled || reduceMotion) {
            this
        } else {
            var pressed by remember { mutableStateOf(false) }
            val scale by
                animateFloatAsState(
                    targetValue = if (pressed) 0.97f else 1f,
                    animationSpec =
                        spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium,
                        ),
                    label = "pressBounce",
                )
            this
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        pressed = true
                        try {
                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                            } while (event.changes.any { it.pressed })
                        } finally {
                            pressed = false
                        }
                    }
                }
        }
    }
