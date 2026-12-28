package com.par9uet.jm.ui.screens

import org.junit.Assert.assertEquals
import org.junit.Test

class FeaturedCarouselStackTest {
    @Test
    fun restingPageShowsFullSizeAndOpacity() {
        assertEquals(1f, featuredPageScale(0f), 0.0001f)
        assertEquals(1f, featuredPageAlpha(0f), 0.0001f)
    }

    @Test
    fun adjacentPageShrinksAndFadesByOneStep() {
        assertEquals(0.93f, featuredPageScale(1f), 0.0001f)
        assertEquals(0.70f, featuredPageAlpha(1f), 0.0001f)
        assertEquals(0.93f, featuredPageScale(-1f), 0.0001f)
        assertEquals(0.70f, featuredPageAlpha(-1f), 0.0001f)
    }

    @Test
    fun halfwayThroughSwipeIsHalfwayBetweenRestAndNeighbour() {
        assertEquals(0.965f, featuredPageScale(0.5f), 0.0001f)
        assertEquals(0.85f, featuredPageAlpha(0.5f), 0.0001f)
        assertEquals(featuredPageScale(0.5f), featuredPageScale(-0.5f), 0.0001f)
    }

    @Test
    fun offsetBeyondOnePageIsClamped() {
        assertEquals(featuredPageScale(1f), featuredPageScale(2.5f), 0.0001f)
        assertEquals(featuredPageAlpha(1f), featuredPageAlpha(-3f), 0.0001f)
    }
}
