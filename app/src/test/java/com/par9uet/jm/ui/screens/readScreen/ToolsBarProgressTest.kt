package com.par9uet.jm.ui.screens.readScreen

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ToolsBarProgressTest {
    @Test
    fun progressXToPageIndexMapsBothEndsOfTheBar() {
        assertEquals(0, progressXToPageIndex(0f, 400, 5))
        assertEquals(4, progressXToPageIndex(400f, 400, 5))
    }

    @Test
    fun progressXToPageIndexSnapsToNearestPage() {
        assertEquals(1, progressXToPageIndex(60f, 400, 5))
        assertEquals(2, progressXToPageIndex(160f, 400, 5))
        assertEquals(2, progressXToPageIndex(150f, 400, 5))
    }

    @Test
    fun progressXToPageIndexClampsTouchesOutsideTheBar() {
        assertEquals(0, progressXToPageIndex(-80f, 400, 5))
        assertEquals(4, progressXToPageIndex(900f, 400, 5))
    }

    @Test
    fun progressXToPageIndexIsEmptyBeforeMeasuringOrOnSinglePage() {
        assertNull(progressXToPageIndex(120f, 0, 5))
        assertNull(progressXToPageIndex(120f, 400, 1))
        assertNull(progressXToPageIndex(120f, 400, 0))
    }

    @Test
    fun pageLabelTextStaysReadableWithoutPages() {
        assertEquals("0 / 0", pageLabelText(0, 0))
        assertEquals("1 / 200", pageLabelText(0, 200))
        assertEquals("200 / 200", pageLabelText(199, 200))
    }

    @Test
    fun progressPercentTextRoundsToWholePercent() {
        assertEquals("0%", progressPercentText(0, 0))
        assertEquals("50%", progressPercentText(1, 4))
        assertEquals("1%", progressPercentText(0, 200))
        assertEquals("100%", progressPercentText(199, 200))
    }
}
