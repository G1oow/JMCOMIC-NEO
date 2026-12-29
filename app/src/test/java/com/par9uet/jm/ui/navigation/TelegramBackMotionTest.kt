package com.par9uet.jm.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class TelegramBackMotionTest {
    @Test
    fun dragEaseAmplifiesSmallProgress() {
        assertEquals(0f, telegramDragEase(0f), 1e-4f)
        assertEquals(1f, telegramDragEase(1f), 1e-4f)
        assertEquals(0.5f, telegramDragEase(0.25f), 1e-4f)
        assertEquals(1f, telegramDragEase(1.7f), 1e-4f)
        // 小进度响应快，但不提前饱和
        assertTrue(telegramDragEase(0.1f) > 0.3f)
    }

    @Test
    fun previewScaleRespondsEarlyAndEndsAtNinetyPercent() {
        assertEquals(1f, telegramPreviewScale(0f), 1e-4f)
        assertEquals(0.95f, telegramPreviewScale(0.25f), 1e-4f)
        assertEquals(0.9f, telegramPreviewScale(1f), 1e-4f)
        assertEquals(0.9f, telegramPreviewScale(1.4f), 1e-4f)
        assertTrue(telegramPreviewScale(0.25f) > telegramPreviewScale(0.75f))
    }

    @Test
    fun fallbackTranslationFollowsEasedProgressAndCapsAtScreenWidth() {
        assertEquals(0f, telegramPreviewTranslationX(0f, widthPx = 1080f, travelPx = 735f), 1e-3f)
        assertEquals(
            0.5f * 735f,
            telegramPreviewTranslationX(0.25f, widthPx = 1080f, travelPx = 735f),
            1e-3f,
        )
        assertEquals(735f, telegramPreviewTranslationX(1f, widthPx = 1080f, travelPx = 735f), 1e-3f)
        // 位移上限不超过屏宽
        assertEquals(
            200f,
            telegramPreviewTranslationX(0.25f, widthPx = 400f, travelPx = 800f),
            1e-3f,
        )
        assertEquals(0f, telegramPreviewTranslationX(0.5f, widthPx = 0f, travelPx = 100f), 1e-3f)
    }

    @Test
    fun commitScaleIsContinuousWithPreviewAndEndsAtNinetyPercent() {
        listOf(0f, 0.3f, 0.6f, 1f).forEach { progress ->
            assertEquals(
                telegramPreviewScale(progress),
                telegramCommitScale(progress, 0f),
                1e-4f,
            )
        }
        assertEquals(0.9f, telegramCommitScale(0.4f, 1f), 1e-4f)
        assertTrue(telegramCommitScale(0.4f, 0.5f) >= telegramCommitScale(0.4f, 1f))
    }

    @Test
    fun commitTranslationSlidesCardOffFromCurrentOffset() {
        val width = 1080f
        assertEquals(300f, telegramCommitTranslationX(300f, 0f, width), 1e-3f)
        assertEquals(width, telegramCommitTranslationX(300f, 1f, width), 1e-3f)
        assertTrue(
            telegramCommitTranslationX(300f, 0.25f, width) <
                telegramCommitTranslationX(300f, 0.75f, width),
        )
        // 起点超过屏宽会被夹回屏宽
        assertEquals(width, telegramCommitTranslationX(width * 2f, 0f, width), 1e-3f)
    }

    @Test
    fun scrimDimsUnderlayDuringPreviewAndFadesAsCardSlidesAway() {
        val width = 1080f
        val previewAlpha = TELEGRAM_BACK_PREVIEW_SCRIM_ALPHA
        assertEquals(0.8f * (120f / 255f), previewAlpha, 1e-3f)
        assertEquals(previewAlpha, telegramScrimAlpha(0f, width), 1e-3f)
        assertEquals(0.5f * (120f / 255f), telegramScrimAlpha(width * 0.5f, width), 1e-3f)
        assertEquals(0f, telegramScrimAlpha(width, width), 1e-4f)
        assertTrue(telegramScrimAlpha(width * 0.3f, width) < telegramScrimAlpha(width * 0.1f, width))
        assertEquals(0f, telegramScrimAlpha(0f, 0f), 1e-4f)
    }

    @Test
    fun pivotAnchorsOnOppositeSideOfSwipeEdge() {
        assertEquals(1080f - 246f, telegramPivotX(1080f, leftEdge = true, insetPx = 246f), 1e-3f)
        assertEquals(246f, telegramPivotX(1080f, leftEdge = false, insetPx = 246f), 1e-3f)
    }

    @Test
    fun cornerRadiiFallBackWhenDisplayHasNoRoundedCorners() {
        val fallback = telegramCornerRadii(0f, 0f, 0f, 0f, fallbackPx = 48f)
        assertEquals(48f, fallback.topLeftPx, 1e-3f)
        assertEquals(48f, fallback.bottomRightPx, 1e-3f)
        val display = telegramCornerRadii(90f, 90f, 80f, 80f, fallbackPx = 48f)
        assertEquals(90f, display.topLeftPx, 1e-3f)
        assertEquals(80f, display.bottomLeftPx, 1e-3f)
    }

    @Test
    fun backRoleMapsOnlyFromAndToEntries() {
        assertEquals(
            TelegramBackRole.Card,
            telegramBackRole(TelegramBackPhase.Preview, "detail", "detail", "list"),
        )
        assertEquals(
            TelegramBackRole.Underlay,
            telegramBackRole(TelegramBackPhase.Committing, "list", "detail", "list"),
        )
        assertEquals(
            TelegramBackRole.None,
            telegramBackRole(TelegramBackPhase.Idle, "detail", "detail", "list"),
        )
        assertEquals(
            TelegramBackRole.None,
            telegramBackRole(TelegramBackPhase.Preview, "other", "detail", "list"),
        )
    }

    @Test
    fun onlyTheActivePredictiveTransitionUsesTelegramStyle() {
        assertTrue(
            isTelegramBackTransition(
                phase = TelegramBackPhase.Preview,
                fromEntryId = "detail",
                toEntryId = "list",
                initialEntryId = "detail",
                targetEntryId = "list",
            ),
        )
        assertFalse(
            isTelegramBackTransition(
                phase = TelegramBackPhase.Idle,
                fromEntryId = "detail",
                toEntryId = "list",
                initialEntryId = "detail",
                targetEntryId = "list",
            ),
        )
        assertFalse(
            isTelegramBackTransition(
                phase = TelegramBackPhase.Preview,
                fromEntryId = "detail",
                toEntryId = "list",
                initialEntryId = "list",
                targetEntryId = "detail",
            ),
        )
    }

    @Test
    fun navigationDirectionDetectsPopOnlyWhenTargetAlreadyOnStack() {
        assertTrue(navDirectionIsPop(previousIds = listOf("list", "detail"), newTopId = "list"))
        assertFalse(navDirectionIsPop(previousIds = listOf("list"), newTopId = "detail"))
        assertFalse(navDirectionIsPop(previousIds = emptyList(), newTopId = "list"))
        assertFalse(navDirectionIsPop(previousIds = listOf("list"), newTopId = null))
    }
    @Test
    fun springSettlesOnTargetFromReleaseValue() {
        assertEquals(1f, telegramSpringValue(1f, 0f, 0f, TELEGRAM_BACK_CANCEL_OMEGA, 0f), 1e-4f)
        val remaining = telegramSpringValue(
            start = 1f,
            target = 0f,
            velocity = 0f,
            omega = TELEGRAM_BACK_CANCEL_OMEGA,
            seconds = 0.4f,
        )
        assertTrue(remaining in 0f..TELEGRAM_BACK_SETTLE_EPSILON)
        assertTrue(telegramSpringSettled(1f, 0f, 0f, TELEGRAM_BACK_CANCEL_OMEGA, 0.4f))
        // 兜底时限到了无论数值多少都要收尾，避免补间卡住
        assertTrue(telegramSpringSettled(0f, 1f, 0f, 1f, TELEGRAM_BACK_MAX_SPRING_SECONDS))
    }

    @Test
    fun springMovesMonotonicallyTowardTargetWithoutOvershoot() {
        val velocity = 5f
        val omega = telegramSpringOmega(TELEGRAM_BACK_COMMIT_OMEGA, velocity)
        var previous = 0f
        for (step in 1..600) {
            val value = telegramSpringValue(0f, 1f, velocity, omega, step / 1000f)
            assertTrue(value >= previous)
            assertTrue(value in 0f..1f)
            previous = value
        }
        assertTrue(previous > 0.99f)
    }

    @Test
    fun springKeepsReleaseVelocityAtStart() {
        val velocity = 3f
        val omega = telegramSpringOmega(TELEGRAM_BACK_COMMIT_OMEGA, velocity)
        val step = 1e-4f
        val slope = (telegramSpringValue(0f, 1f, velocity, omega, step) - 0f) / step
        assertEquals(velocity, slope, 0.2f)
    }

    @Test
    fun flingingFasterShortensTheFinishAnimation() {
        val slow = settleSeconds(velocity = 0f)
        val fast = settleSeconds(velocity = 6f)
        assertTrue(fast < slow * 0.7f)
        // 角频率有上限：再快的甩动也不会短到一帧闪完
        assertEquals(
            TELEGRAM_BACK_MAX_SPRING_OMEGA,
            telegramSpringOmega(TELEGRAM_BACK_COMMIT_OMEGA, 99f),
            1e-3f,
        )
        assertEquals(
            TELEGRAM_BACK_COMMIT_OMEGA,
            telegramSpringOmega(TELEGRAM_BACK_COMMIT_OMEGA, 0f),
            1e-3f,
        )
    }

    @Test
    fun commitVelocityOnlyAmplifiesForwardDrag() {
        assertEquals(0f, telegramCommitVelocity(-1.5f, 0.5f), 1e-4f)
        assertEquals(4f, telegramCommitVelocity(2f, 0.5f), 1e-4f)
        assertEquals(TELEGRAM_BACK_MAX_FLING_VELOCITY, telegramCommitVelocity(50f, 0.1f), 1e-4f)
        // 已拖过大半时，同样的拖动速度能更快走完剩下的行程
        assertTrue(telegramCommitVelocity(2f, 0.8f) > telegramCommitVelocity(2f, 0.2f))
    }

    @Test
    fun cancelVelocityOnlyAmplifiesBackwardDrag() {
        assertEquals(0f, telegramCancelVelocity(1.5f, 0.5f), 1e-4f)
        assertEquals(-4f, telegramCancelVelocity(-2f, 0.5f), 1e-4f)
        assertEquals(-TELEGRAM_BACK_MAX_FLING_VELOCITY, telegramCancelVelocity(-50f, 0.2f), 1e-4f)
        assertEquals(0f, telegramCancelVelocity(-2f, 0f), 1e-4f)
    }

    @Test
    fun dragVelocityIsSmoothedAndDecaysWhileHoldingStill() {
        val first = telegramSmoothedVelocity(0f, 0.06f, 0.06f)
        assertTrue(first > 0f && first < 1f)
        var steady = first
        repeat(9) { steady = telegramSmoothedVelocity(steady, 0.06f, 0.06f) }
        assertEquals(1f, steady, 0.02f)
        // 同一时间段没有进度变化，说明停手：速度衰减到接近 0
        assertEquals(0f, telegramSmoothedVelocity(1f, 0f, 0.6f), 0.01f)
        // 松手前停得越久，残余速度越小
        assertTrue(abs(telegramDecayedVelocity(2f, 0.2f)) < abs(telegramDecayedVelocity(2f, 0.05f)))
        assertEquals(2f, telegramDecayedVelocity(2f, 0f), 1e-4f)
    }

    /** 模拟补间的落帧循环，返回弹簧落到目标所用的秒数。 */
    private fun settleSeconds(velocity: Float): Float {
        val omega = telegramSpringOmega(TELEGRAM_BACK_COMMIT_OMEGA, velocity)
        var seconds = 0f
        while (
            seconds < TELEGRAM_BACK_MAX_SPRING_SECONDS &&
            !telegramSpringSettled(0f, 1f, velocity, omega, seconds)
        ) {
            seconds += 0.001f
        }
        return seconds
    }
}
