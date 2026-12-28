package com.par9uet.jm.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ComicTitleLayoutTest {
    @Test
    fun keepsHeadlineSizeForShortTitles() {
        assertEquals(24, comicTitleFontSizeSp(0))
        assertEquals(24, comicTitleFontSizeSp(12))
    }

    @Test
    fun usesSmallerTiersForLongTitles() {
        assertEquals(21, comicTitleFontSizeSp(13))
        assertEquals(21, comicTitleFontSizeSp(24))
        assertEquals(18, comicTitleFontSizeSp(25))
        assertEquals(18, comicTitleFontSizeSp(40))
        assertEquals(16, comicTitleFontSizeSp(41))
        assertEquals(16, comicTitleFontSizeSp(120))
    }

    @Test
    fun fontSizeNeverGrowsWithLongerTitles() {
        var previous = comicTitleFontSizeSp(0)
        for (length in 1..200) {
            val current = comicTitleFontSizeSp(length)
            assertTrue(current <= previous)
            previous = current
        }
    }
}
