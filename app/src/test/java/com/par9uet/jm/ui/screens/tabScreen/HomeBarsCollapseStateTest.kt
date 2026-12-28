package com.par9uet.jm.ui.screens.tabScreen

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import com.par9uet.jm.ui.theme.AppMotionPolicy
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeBarsCollapseStateTest {
    private val dragDistance = 100f
    private val settleVelocity = 600f
    private val directionToggle = 12f

    private fun state() = HomeBarsCollapseState(
        scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined),
        motion = AppMotionPolicy(enabled = false, enterMs = 200, exitMs = 160),
        dragDistancePx = dragDistance,
        settleVelocityPx = settleVelocity,
        directionTogglePx = directionToggle,
    )

    private fun HomeBarsCollapseState.scroll(dy: Float) {
        nestedScrollConnection.onPreScroll(Offset(0f, dy), NestedScrollSource.UserInput)
    }

    @Test
    fun progressFollowsFingerAndReversesWithIt() {
        val state = state()
        // 手指上滑（available.y 为负）向前浏览 = 收起，半程就是半收
        state.scroll(-50f)
        assertEquals(0.5f, state.progress, 0.001f)
        assertFalse(state.collapsed)
        state.scroll(-50f)
        assertEquals(1f, state.progress, 0.001f)
        assertTrue(state.collapsed)
        // 手指下滑往回滚，进度跟着退回，不靠阈值瞬间跳
        state.scroll(30f)
        assertEquals(0.7f, state.progress, 0.001f)
        assertFalse(state.collapsed)
    }

    @Test
    fun progressIsClampedAtBothEnds() {
        val state = state()
        state.scroll(200f)
        assertEquals(0f, state.progress, 0.001f)
        state.scroll(-1000f)
        assertEquals(1f, state.progress, 0.001f)
    }

    @Test
    fun flingScrollDoesNotMoveProgress() {
        val state = state()
        state.nestedScrollConnection.onPreScroll(Offset(0f, -80f), NestedScrollSource.SideEffect)
        assertEquals(0f, state.progress, 0.001f)
    }

    @Test
    fun preScrollConsumesNothingSoListKeepsOneToOneScroll() {
        val state = state()
        val consumed = state.nestedScrollConnection.onPreScroll(
            Offset(0f, -40f),
            NestedScrollSource.UserInput,
        )
        assertEquals(Offset.Zero, consumed)
    }

    @Test
    fun releaseSettlesToNearestEnd() = runBlocking {
        val past = state()
        past.scroll(-60f)
        past.nestedScrollConnection.onPreFling(Velocity.Zero)
        assertEquals(1f, past.progress, 0.001f)

        val back = state()
        back.scroll(-10f)
        back.nestedScrollConnection.onPreFling(Velocity.Zero)
        assertEquals(0f, back.progress, 0.001f)
    }

    @Test
    fun fastFlingFollowsDragDirectionEvenBelowHalf() = runBlocking {
        val state = state()
        state.scroll(-20f)
        state.nestedScrollConnection.onPreFling(Velocity(0f, -settleVelocity * 2))
        assertEquals(1f, state.progress, 0.001f)
    }

    @Test
    fun syncFromScrollPositionSnapsWithoutAnimation() {
        val state = state()
        state.syncFromScrollPosition(true)
        assertEquals(1f, state.progress, 0.001f)
        assertTrue(state.collapsed)
        state.syncFromScrollPosition(false)
        assertEquals(0f, state.progress, 0.001f)
        assertFalse(state.collapsed)
    }

    @Test
    fun tracksLastUserDragDirection() {
        val state = state()
        assertFalse(state.scrollingBackward)
        // 手指上滑（继续往下翻）：不算往回滚
        state.scroll(-20f)
        assertFalse(state.scrollingBackward)
        // 手指下滑（往回滚），反方向累计够了才翻转
        state.scroll(20f)
        assertTrue(state.scrollingBackward)
        state.scroll(-20f)
        assertFalse(state.scrollingBackward)
    }

    @Test
    fun smallReverseJitterDoesNotFlipDirection() {
        val state = state()
        state.scroll(20f)
        assertTrue(state.scrollingBackward)
        // 手指抖动：反方向只移动了几像素，不算换向
        state.scroll(-5f)
        assertTrue(state.scrollingBackward)
        state.scroll(20f)
        assertTrue(state.scrollingBackward)
        // 真继续往下翻够一段才翻转
        state.scroll(-15f)
        assertFalse(state.scrollingBackward)
    }

    @Test
    fun showExpandsBarsBack() {
        val state = state()
        state.syncFromScrollPosition(true)
        state.show()
        assertEquals(0f, state.progress, 0.001f)
        assertFalse(state.collapsed)
    }
}
