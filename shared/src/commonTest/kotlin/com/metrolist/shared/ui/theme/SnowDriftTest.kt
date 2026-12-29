package com.metrolist.shared.ui.theme

import kotlin.test.Test
import kotlin.test.assertTrue

class SnowDriftTest {
    @Test
    fun pileGrowsShedsAndStaysBounded() {
        val drift = SnowDrift()
        var shed = false
        repeat(60 * 180) {
            drift.step(1f / 60f)
            if (drift.state.any { it == 2 }) shed = true
            assertTrue(drift.heights.all { it in 0f..1.05f })
        }
        assertTrue(shed)
        assertTrue(drift.heights.any { it > 0.2f })
    }
}
