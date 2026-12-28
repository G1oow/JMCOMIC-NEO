package com.par9uet.jm.ui.screens.tabScreen

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeBarsCollapseStateTest {
    private val threshold = 144f

    @Test
    fun collapsesAfterAccumulatedDownwardScrollPassesThreshold() {
        val state = HomeBarsCollapseState()
        assertFalse(state.onScrollDelta(80f, threshold))
        assertFalse(state.collapsed)
        assertTrue(state.onScrollDelta(64f, threshold))
        assertTrue(state.collapsed)
    }

    @Test
    fun expandsAfterAccumulatedUpwardScrollPassesThreshold() {
        val state = HomeBarsCollapseState()
        state.onScrollDelta(threshold, threshold)
        assertTrue(state.collapsed)
        assertFalse(state.onScrollDelta(-50f, threshold))
        assertTrue(state.collapsed)
        assertTrue(state.onScrollDelta(-100f, threshold))
        assertFalse(state.collapsed)
    }

    @Test
    fun resetsAccumulationWhenDirectionReverses() {
        val state = HomeBarsCollapseState()
        assertFalse(state.onScrollDelta(100f, threshold))
        assertFalse(state.onScrollDelta(-100f, threshold))
        assertFalse(state.collapsed)
        assertFalse(state.onScrollDelta(60f, threshold))
        assertFalse(state.collapsed)
        assertTrue(state.onScrollDelta(84f, threshold))
        assertTrue(state.collapsed)
    }

    @Test
    fun ignoresZeroDelta() {
        val state = HomeBarsCollapseState()
        assertFalse(state.onScrollDelta(0f, threshold))
        assertFalse(state.collapsed)
    }

    @Test
    fun syncFromScrollPositionSetsCollapsedAndClearsAccumulation() {
        val state = HomeBarsCollapseState()
        state.onScrollDelta(100f, threshold)
        state.syncFromScrollPosition(true)
        assertTrue(state.collapsed)
        assertFalse(state.onScrollDelta(-10f, threshold))
        assertTrue(state.collapsed)
        state.syncFromScrollPosition(false)
        assertFalse(state.collapsed)
    }

    @Test
    fun expandReturnsToExpandedState() {
        val state = HomeBarsCollapseState()
        state.onScrollDelta(threshold, threshold)
        assertTrue(state.collapsed)
        state.expand()
        assertFalse(state.collapsed)
    }

    @Test
    fun nestedPostScrollCollapsesOnForwardScrollAndExpandsOnBackwardScroll() {
        val state = HomeBarsCollapseState()
        // Compose onPostScroll：手指上滑向下浏览时 consumed.y 为负
        assertTrue(state.onNestedPostScroll(-threshold, threshold))
        assertTrue(state.collapsed)
        // 手指下滑往回滚时 consumed.y 为正
        assertTrue(state.onNestedPostScroll(threshold, threshold))
        assertFalse(state.collapsed)
    }
}
