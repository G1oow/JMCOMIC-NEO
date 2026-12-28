package com.par9uet.jm.coil

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CoverCrossfadeTest {
    @Test
    fun disabledSystemAnimationsTurnOffCoverCrossfade() {
        assertEquals(0, coverCrossfadeMillis(0f))
        assertEquals(0, coverCrossfadeMillis(-1f))
    }

    @Test
    fun normalScaleUsesBaseDuration() {
        assertEquals(COVER_CROSSFADE_BASE_MS, coverCrossfadeMillis(1f))
    }

    @Test
    fun crossfadeFollowsAnimatorScaleWithinBounds() {
        val quarter = coverCrossfadeMillis(0.25f)
        val normal = coverCrossfadeMillis(1f)
        val double = coverCrossfadeMillis(2f)
        assertTrue(quarter < normal)
        assertEquals(normal * 2, double)
        assertEquals(360, coverCrossfadeMillis(5f))
    }

    @Test
    fun enabledCrossfadeKeepsPerceivableMinimum() {
        assertTrue(coverCrossfadeMillis(0.1f) >= 60)
    }
}
