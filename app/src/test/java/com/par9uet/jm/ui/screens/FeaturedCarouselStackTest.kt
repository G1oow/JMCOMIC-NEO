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

    @Test
    fun dotActivationInterpolatesBetweenNeighbours() {
        assertEquals(1f, featuredDotActiveFraction(0, 0f, 5), 0.0001f)
        assertEquals(0f, featuredDotActiveFraction(1, 0f, 5), 0.0001f)
        assertEquals(0.5f, featuredDotActiveFraction(0, 0.5f, 5), 0.0001f)
        assertEquals(0.5f, featuredDotActiveFraction(1, 0.5f, 5), 0.0001f)
        assertEquals(0.25f, featuredDotActiveFraction(0, 0.75f, 5), 0.0001f)
        assertEquals(0.75f, featuredDotActiveFraction(1, 0.75f, 5), 0.0001f)
    }

    @Test
    fun dotActivationIsContinuousAcrossLoopBoundary() {
        assertEquals(0.8f, featuredDotActiveFraction(0, 4.8f, 5), 0.0001f)
        assertEquals(0.95f, featuredDotActiveFraction(0, 4.95f, 5), 0.0001f)
        assertEquals(1f, featuredDotActiveFraction(0, 5f, 5), 0.0001f)
        assertEquals(0.95f, featuredDotActiveFraction(0, 5.05f, 5), 0.0001f)
        assertEquals(0.8f, featuredDotActiveFraction(0, 5.2f, 5), 0.0001f)
        assertEquals(0.2f, featuredDotActiveFraction(4, 4.8f, 5), 0.0001f)
    }

    @Test
    fun singleItemDotStaysFullyActive() {
        assertEquals(1f, featuredDotActiveFraction(0, 0f, 1), 0.0001f)
        assertEquals(1f, featuredDotActiveFraction(0, 3.4f, 1), 0.0001f)
    }
}
