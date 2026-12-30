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

    @Test
    fun loopPagerPositionKeepsFractionForHugeVirtualPageIndex() {
        val startPage = (Int.MAX_VALUE / 2).let { it - it % 5 }
        assertEquals(0f, featuredIndicatorPosition(startPage, 0f, 5), 0.0001f)
        assertEquals(0.25f, featuredIndicatorPosition(startPage, 0.25f, 5), 0.0001f)
        assertEquals(0.5f, featuredIndicatorPosition(startPage, 0.5f, 5), 0.0001f)
        assertEquals(0.95f, featuredIndicatorPosition(startPage, 0.95f, 5), 0.0001f)
    }

    @Test
    fun loopSettleAcrossBoundaryMatchesPreSettleDotFractions() {
        val startPage = (Int.MAX_VALUE / 2).let { it - it % 5 }
        // 从逻辑第 4 张滑向第 0 张：拖动中 offset=0.9，落页后 currentPage 进一位、offset=-0.1
        val beforePos = featuredIndicatorPosition(startPage + 4, 0.9f, 5)
        val afterPos = featuredIndicatorPosition(startPage + 5, -0.1f, 5)
        for (index in 0 until 5) {
            assertEquals(
                featuredDotActiveFraction(index, beforePos, 5),
                featuredDotActiveFraction(index, afterPos, 5),
                0.0001f,
            )
        }
        assertEquals(0.9f, featuredDotActiveFraction(0, afterPos, 5), 0.0001f)
    }
}
