package com.par9uet.jm.ui.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TelegramBackMotionTest {
    @Test
    fun previewScaleShrinksToOneTenthWithDecelerateCurve() {
        assertEquals(1f, telegramPreviewScale(0f), 1e-4f)
        assertEquals(0.9f, telegramPreviewScale(1f), 1e-4f)
        assertEquals(telegramPreviewScale(1.2f), telegramPreviewScale(1f), 1e-4f)
        // StandardDecelerate 起步很快：半程已经走完大半缩放
        assertTrue(telegramPreviewScale(0.5f) < 0.935f)
        assertTrue(telegramPreviewScale(0.25f) > telegramPreviewScale(0.75f))
    }

    @Test
    fun commitScaleIsContinuousWithPreviewAndEndsAtNinetyPercent() {
        val width = 1080f
        val maxOffset = 168f
        listOf(0f, 0.3f, 0.6f, 1f).forEach { progress ->
            assertEquals(
                telegramPreviewScale(progress),
                telegramCommitScale(progress, 0f, width, maxOffset),
                1e-4f,
            )
        }
        assertEquals(0.9f, telegramCommitScale(0.4f, 1f, width, maxOffset), 1e-4f)
        assertTrue(
            telegramCommitScale(0.4f, 0.5f, width, maxOffset) >=
                telegramCommitScale(0.4f, 1f, width, maxOffset),
        )
    }

    @Test
    fun commitTranslationSlidesCardOffToTheRight() {
        val width = 1080f
        val maxOffset = 168f
        assertEquals(0f, telegramCommitTranslationX(0.5f, 0f, width, maxOffset), 1e-3f)
        assertEquals(width, telegramCommitTranslationX(0.5f, 1f, width, maxOffset), 1e-3f)
        assertTrue(
            telegramCommitTranslationX(0.5f, 0.25f, width, maxOffset) <
                telegramCommitTranslationX(0.5f, 0.75f, width, maxOffset),
        )
    }

    @Test
    fun scrimDimsUnderlayDuringPreviewAndFadesOnCommit() {
        val width = 1080f
        val maxOffset = 168f
        val preview = telegramScrimAlpha(0.5f, 0f, width, maxOffset)
        assertEquals(0.8f * (120f / 255f), preview, 1e-3f)
        assertEquals(0f, telegramScrimAlpha(0.5f, 1f, width, maxOffset), 1e-4f)
        assertTrue(
            telegramScrimAlpha(0.5f, 0.5f, width, maxOffset) <= preview,
        )
        assertEquals(0f, telegramScrimAlpha(0.5f, 0f, 0f, maxOffset), 1e-4f)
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
}
