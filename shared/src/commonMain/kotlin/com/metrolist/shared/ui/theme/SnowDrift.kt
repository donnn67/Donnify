package com.metrolist.shared.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.utils.PowerSaver
import kotlin.math.sin
import kotlin.random.Random

/** Height of the pile zone; the bar's top edge sits [SnowPileBaseline] below the top of it. */
val SnowPileZone = 60.dp
val SnowPileBaseline = 40.dp

/**
 * Heightfield snow pile. Pure Kotlin, fixed-size arrays, no per-frame allocation.
 * x is 0..1 across the width; y is 0 at the top of the zone, [BASE] at the bar edge, 1.5 at the bottom.
 */
internal class SnowDrift(private val random: Random = Random(31)) {
    val heights = FloatArray(CELLS)
    val x = FloatArray(POOL)
    val y = FloatArray(POOL)
    private val velocity = FloatArray(POOL)
    val state = IntArray(POOL) // 0 free, 1 landing, 2 shed
    private var spawnClock = 0f

    fun step(dt: Float) {
        spawnClock += dt
        while (spawnClock >= SPAWN_EVERY) {
            spawnClock -= SPAWN_EVERY
            spawn(random.nextFloat(), random.nextFloat() * 0.4f, 1)
        }
        for (i in 0 until POOL) {
            when (state[i]) {
                1 -> {
                    y[i] += dt * 0.45f
                    val cell = cellOf(x[i])
                    if (y[i] >= BASE - heights[cell] * 0.15f) {
                        deposit(cell)
                        state[i] = 0
                    }
                }
                2 -> {
                    velocity[i] += dt * 1.6f
                    y[i] += velocity[i] * dt
                    if (y[i] >= 1.5f) state[i] = 0
                }
            }
        }
    }

    fun deposit(cell: Int) {
        for (offset in -2..2) {
            val c = cell + offset
            if (c in 0 until CELLS) heights[c] = (heights[c] + DEPOSIT / (1 + offset * offset)).coerceAtMost(1.02f)
        }
        if (heights[cell] > 1f) shed(cell)
    }

    /** Overloaded spot: a clump slides off and leaves a dip that fills again. */
    private fun shed(cell: Int) {
        for (offset in -4..4) {
            val c = cell + offset
            if (c in 0 until CELLS) heights[c] *= 0.35f + 0.13f * kotlin.math.abs(offset)
        }
        repeat(6) {
            spawn(((cell + random.nextInt(-3, 4)) / (CELLS - 1f)).coerceIn(0f, 1f), BASE, 2)
        }
    }

    private fun spawn(atX: Float, atY: Float, kind: Int) {
        val slot = state.indexOfFirst { it == 0 }
        if (slot < 0) return
        x[slot] = atX
        y[slot] = atY
        velocity[slot] = random.nextFloat() * 0.2f
        state[slot] = kind
    }

    private fun cellOf(atX: Float) = (atX * (CELLS - 1)).toInt().coerceIn(0, CELLS - 1)

    companion object {
        const val CELLS = 48
        const val POOL = 28
        const val BASE = 1f
        private const val SPAWN_EVERY = 0.14f
        private const val DEPOSIT = 0.05f
    }
}

/** Snow resting on the bar below. Draw it over the navigation bar; it has no pointer input. */
@Composable
fun SnowPileOverlay(isPlaying: Boolean, modifier: Modifier = Modifier) {
    if (!Settings.shared.isSnowTheme || !Settings.shared.snowEffectEnabled || PowerSaver.reduceEffects) return
    val drift = remember { SnowDrift() }
    val frame = remember { mutableIntStateOf(0) }
    val path = remember { Path() }
    val playing by rememberUpdatedState(isPlaying)

    LaunchedEffect(Unit) {
        var last = 0L
        while (true) {
            withFrameNanos { now ->
                val delta = if (last == 0L) 0f else ((now - last) / 1_000_000_000f).coerceAtMost(0.05f)
                last = now
                drift.step(delta * if (playing) 1f else 0.65f)
                frame.intValue++
            }
        }
    }

    Canvas(modifier) {
        frame.intValue // invalidates the draw phase only
        val baseline = SnowPileBaseline.toPx()
        val maxDepth = 7.dp.toPx()
        val cellWidth = size.width / (SnowDrift.CELLS - 1)
        path.reset()
        path.moveTo(0f, baseline)
        for (i in 0 until SnowDrift.CELLS) {
            // Taper both ends so the pile follows a pill-shaped bar.
            val taper = (minOf(i, SnowDrift.CELLS - 1 - i) / 5f).coerceAtMost(1f)
            val ripple = 0.08f * sin(i * 0.9f)
            val depth = (drift.heights[i] + ripple).coerceIn(0f, 1f) * taper * maxDepth
            path.lineTo(i * cellWidth, baseline - depth)
        }
        path.lineTo(size.width, baseline)
        path.lineTo(size.width * 0.5f, baseline + 1.5.dp.toPx())
        path.close()
        drawPath(path, SnowWhite, alpha = 0.82f)

        val unit = baseline / SnowDrift.BASE
        for (i in 0 until SnowDrift.POOL) {
            val kind = drift.state[i]
            if (kind == 0) continue
            val alpha = if (kind == 1) 0.6f else (1f - (drift.y[i] - 1f) * 2f).coerceIn(0f, 0.8f)
            drawCircle(SnowWhite, 1.8.dp.toPx(), Offset(drift.x[i] * size.width, drift.y[i] * unit), alpha = alpha)
        }
    }
}
