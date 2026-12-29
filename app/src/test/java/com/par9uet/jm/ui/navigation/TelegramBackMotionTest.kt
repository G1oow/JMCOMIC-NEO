package com.par9uet.jm.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TelegramBackMotionTest {
    @Test
    fun dragUsesTelegramStandardDecelerateAndClampsEndpoints() {
        assertEquals(0f, telegramDragEase(-0.1f), 1e-4f)
        assertEquals(0.5f, telegramDragEase(0.125f), 1e-4f)
        assertEquals(0.84375f, telegramDragEase(0.421875f), 1e-4f)
        assertEquals(1f, telegramDragEase(1.7f), 1e-4f)
    }

    @Test
    fun previewScalesAroundThePivotInsteadOfSlidingAcrossTheScreen() {
        val width = 1080f
        val travel = 56f
        val offset = telegramBackOffsetPx(telegramDragEase(0.125f), 0f, width, travel)
        assertEquals(28f, offset, 1e-3f)
        assertEquals(0.95f, telegramCardScale(offset, travel), 1e-4f)
        assertEquals(0f, telegramCardTranslationX(offset, travel), 1e-4f)
        assertEquals(0.9f, telegramCardScale(travel, travel), 1e-4f)
    }

    @Test
    fun commitContinuesFromThePreviewOffsetThenClearsTheScreen() {
        val width = 1080f
        val travel = 56f
        for (amount in listOf(0f, 0.5f, 1f)) {
            var previous = travel * amount
            for (sample in 0..20) {
                val slide = TelegramEaseOutQuint.transform(sample / 20f)
                val offset = telegramBackOffsetPx(amount, slide, width, travel)
                assertTrue(offset >= previous)
                if (sample == 0) assertEquals(previous, offset, 1e-4f)
                previous = offset
            }
            assertEquals(width, telegramCardTranslationX(previous, travel), 1e-3f)
        }
        assertEquals(1f, telegramCardScale(0f, 0f), 1e-4f)
    }

    @Test
    fun releaseUsesFastDecelerationForTheMoveAndSlowFinalSettle() {
        val early = TelegramEaseOutQuint.transform(0.25f)
        val late = TelegramEaseOutQuint.transform(0.75f)
        assertTrue(early > 0.65f)
        assertTrue(late > 0.97f)
        assertTrue(1f - late < early)
    }

    @Test
    fun cancellingRestoresScaleAndRemovesScrimWithoutSliding() {
        val width = 1080f
        val travel = 56f
        val offset = telegramBackOffsetPx(0f, 0f, width, travel)
        assertEquals(1f, telegramCardScale(offset, travel), 1e-4f)
        assertEquals(0f, telegramCardTranslationX(offset, travel), 1e-4f)
        assertEquals(0f, telegramScrimAlpha(offset, width, travel), 1e-4f)
    }

    @Test
    fun underlayScrimFollowsTheSameOffsetAndFadesOnCommit() {
        val width = 1080f
        val travel = 56f
        val start = telegramBackOffsetPx(0.5f, 0f, width, travel)
        assertEquals(0.8f * (120f / 255f), telegramScrimAlpha(start, width, travel), 1e-3f)
        assertEquals(0.5f * (120f / 255f), telegramScrimAlpha(width * 0.5f, width, travel), 1e-3f)
        assertEquals(0f, telegramScrimAlpha(width, width, travel), 1e-4f)
        assertTrue(telegramScrimAlpha(1f, width, travel) < telegramScrimAlpha(start, width, travel))
        assertEquals(0f, telegramScrimAlpha(0f, 0f, 0f), 1e-4f)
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
    fun selectingHomeDoesNotPlayTheReturnTransition() {
        val direction = NavDirectionTracker()
        direction.update(listOf("home", "user"))
        direction.recordTabSelection(fromId = "user", toId = "home")
        direction.update(listOf("home"))
        assertFalse(direction.lastWasPop)

        direction.update(listOf("home", "user"))
        direction.update(listOf("home"))
        assertTrue(direction.lastWasPop)
    }

    @Test
    fun navigationDirectionDetectsPopOnlyWhenTargetAlreadyOnStack() {
        assertTrue(navDirectionIsPop(previousIds = listOf("list", "detail"), newTopId = "list"))
        assertFalse(navDirectionIsPop(previousIds = listOf("list"), newTopId = "detail"))
        assertFalse(navDirectionIsPop(previousIds = emptyList(), newTopId = "list"))
        assertFalse(navDirectionIsPop(previousIds = listOf("list"), newTopId = null))
    }
}
