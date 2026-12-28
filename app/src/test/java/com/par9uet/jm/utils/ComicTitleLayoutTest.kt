package com.par9uet.jm.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ComicTitleLayoutTest {
    @Test
    fun keepsThemeScaleForShortTitles() {
        assertEquals(1f, comicTitleScale(0), 0.0001f)
        assertEquals(1f, comicTitleScale(12), 0.0001f)
    }

    @Test
    fun usesSmallerTiersForLongTitles() {
        assertEquals(0.9f, comicTitleScale(13), 0.0001f)
        assertEquals(0.9f, comicTitleScale(24), 0.0001f)
        assertEquals(0.8f, comicTitleScale(25), 0.0001f)
        assertEquals(0.8f, comicTitleScale(40), 0.0001f)
        assertEquals(0.7f, comicTitleScale(41), 0.0001f)
        assertEquals(0.7f, comicTitleScale(120), 0.0001f)
    }

    @Test
    fun scaleNeverGrowsWithLongerTitles() {
        var previous = comicTitleScale(0)
        for (length in 1..200) {
            val current = comicTitleScale(length)
            assertTrue(current <= previous)
            previous = current
        }
    }
}
