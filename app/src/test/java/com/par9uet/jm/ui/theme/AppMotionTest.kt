package com.par9uet.jm.ui.theme

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppMotionTest {
    @Test
    fun systemDisabledAnimationsRemainOffOnAllSupportedVersions() {
        listOf(23, 24, 35, 36).forEach {
            val policy = appMotionPolicy(it, 0f)
            assertFalse(policy.enabled)
            assertEquals(0, policy.enterMs)
            assertEquals(0, policy.exitMs)
            assertEquals(0, policy.pageTurnMs)
        }
    }

    @Test
    fun androidSixUsesShorterTransitions() {
        val legacy = appMotionPolicy(23, 1f)
        val modern = appMotionPolicy(35, 1f)
        assertTrue(legacy.enabled)
        assertTrue(legacy.enterMs < modern.enterMs)
        assertTrue(legacy.exitMs < legacy.enterMs)
        assertTrue(legacy.pageTurnMs < modern.pageTurnMs)
        assertTrue(modern.enterMs < 300)
    }

    @Test
    fun pageTransitionsKeepTheUnderlyingPageOpaque() {
        val policy = appMotionPolicy(35, 1f)
        // 垫底的旧页 / 下层页不做过渡：淡出或位移都会在其另一侧露出容器底色
        assertEquals(ExitTransition.None, policy.pushExit())
        assertEquals(ExitTransition.None, policy.tabExit())
    }

    @Test
    fun popTransitionsSlideFullWidthWithParallaxTarget() {
        val policy = appMotionPolicy(35, 1f)
        // 主 NavHost 返回：当前页整屏右滑，目标页只做 1/4 屏视差跟进
        assertTrue(policy.popEnter() != EnterTransition.None)
        assertTrue(policy.popExit() != ExitTransition.None)
        assertEquals(400, popExitOffsetPx(400))
        assertEquals(800, popExitOffsetPx(800))
        assertEquals(-100, popEnterOffsetPx(400))
        assertEquals(-200, popEnterOffsetPx(800))
        assertEquals(0, popExitOffsetPx(0))
        assertEquals(0, popEnterOffsetPx(0))
        assertTrue(-popEnterOffsetPx(1080) < popExitOffsetPx(1080))
    }

    @Test
    fun tabAndReaderPopTransitionsAreAnimatedWhenEnabled() {
        val policy = appMotionPolicy(35, 1f)
        assertTrue(policy.tabPopEnter() != EnterTransition.None)
        assertTrue(policy.tabPopExit() != ExitTransition.None)
        assertTrue(policy.readerPopEnter() != EnterTransition.None)
        assertTrue(policy.readerPopExit() != ExitTransition.None)
    }

    @Test
    fun popDurationIsSharedByPagesAndSharedCoverAndStopsWithAnimationsOff() {
        assertEquals(0, appMotionPolicy(35, 0f).popMs)
        val normal = appMotionPolicy(35, 1f)
        assertEquals(normal.enterMs, normal.popMs)
        assertEquals(normal.enterMs, appMotionPolicy(35, 2f).popMs)
    }

    @Test
    fun disabledAnimationsTurnEveryPageTransitionOff() {
        val policy = appMotionPolicy(35, 0f)
        assertEquals(EnterTransition.None, policy.pushEnter())
        assertEquals(ExitTransition.None, policy.pushExit())
        assertEquals(EnterTransition.None, policy.popEnter())
        assertEquals(ExitTransition.None, policy.popExit())
        assertEquals(EnterTransition.None, policy.tabEnter())
        assertEquals(ExitTransition.None, policy.tabExit())
        assertEquals(EnterTransition.None, policy.tabPopEnter())
        assertEquals(ExitTransition.None, policy.tabPopExit())
        assertEquals(EnterTransition.None, policy.readerEnter())
        assertEquals(ExitTransition.None, policy.readerExit())
        assertEquals(EnterTransition.None, policy.readerPopEnter())
        assertEquals(ExitTransition.None, policy.readerPopExit())
    }

    @Test
    fun durationsDependOnlyOnAnimationsOffNotOnSystemScale() {
        val half = appMotionPolicy(35, 0.5f)
        val normal = appMotionPolicy(35, 1f)
        val slow = appMotionPolicy(35, 2f)
        // 系统缩放由 Compose 的 MotionDurationScale 施加，策略里再乘会双重缩放
        assertEquals(normal.enterMs, half.enterMs)
        assertEquals(normal.enterMs, slow.enterMs)
        assertEquals(normal.exitMs, slow.exitMs)
        assertEquals(normal.pageTurnMs, half.pageTurnMs)
        assertFalse(appMotionPolicy(35, -1f).enabled)
    }

    @Test
    fun sharedAxisOffsetScalesWithViewportAndCapsAtMax() {
        assertEquals(0, sharedAxisOffsetPx(width = 0, fraction = 10, maxPx = 120))
        assertEquals(40, sharedAxisOffsetPx(width = 400, fraction = 10, maxPx = 120))
        assertEquals(120, sharedAxisOffsetPx(width = 2400, fraction = 10, maxPx = 120))
    }

    @Test
    fun sharedElementDurationIsCappedAndDisabledWithAnimationsOff() {
        assertEquals(0, appMotionPolicy(35, 0f).sharedElementMs)
        assertTrue(appMotionPolicy(35, 1f).sharedElementMs in 180..350)
        assertEquals(300, appMotionPolicy(35, 2f).sharedElementMs)
    }

    @Test
    fun carouselAutoTurnIsSlowerThanManualPageTurnAndStopsWithAnimationsOff() {
        val normal = appMotionPolicy(35, 1f)
        assertTrue(normal.autoCarouselTurnMs > normal.pageTurnMs)
        assertTrue(normal.autoCarouselTurnMs in 320..520)
        assertEquals(0, appMotionPolicy(35, 0f).autoCarouselTurnMs)
    }

    @Test
    fun splashPetalsSpinStopsWhenAnimationsAreOff() {
        assertEquals(0, appMotionPolicy(35, 0f).splashSpinMs)
        val normal = appMotionPolicy(35, 1f)
        assertTrue(normal.splashSpinMs > 0)
        assertEquals(normal.splashSpinMs, appMotionPolicy(35, 2f).splashSpinMs)
    }

    @Test
    fun expandCollapseFollowsEnterDuration() {
        assertEquals(0, appMotionPolicy(35, 0f).expandCollapseMs)
        val normal = appMotionPolicy(35, 1f)
        assertEquals(normal.enterMs, normal.expandCollapseMs)
    }

    @Test
    fun contentSlideOffsetOnlyMovesWhenDirectionIsKnown() {
        assertEquals(0f, contentSlideOffsetPx(direction = 0, distancePx = 24f, progress = 0f), 0f)
        assertEquals(24f, contentSlideOffsetPx(direction = 1, distancePx = 24f, progress = 0f), 0f)
        assertEquals(-12f, contentSlideOffsetPx(direction = -1, distancePx = 24f, progress = 0.5f), 0f)
        assertEquals(0f, contentSlideOffsetPx(direction = 1, distancePx = 24f, progress = 1f), 0f)
        assertEquals(0f, contentSlideOffsetPx(direction = 1, distancePx = 24f, progress = 2f), 0f)
    }
}
