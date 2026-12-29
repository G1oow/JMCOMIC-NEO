package com.par9uet.jm.ui.navigation

import androidx.compose.animation.core.CubicBezierEasing
import kotlin.math.cbrt

// Telegram ActionBarLayout: the first 56dp drives scale; only the remainder slides the card.
internal const val TELEGRAM_BACK_PIVOT_INSET_DP = 82f
internal const val TELEGRAM_BACK_DRAG_TRAVEL_DP = 56f
internal const val TELEGRAM_BACK_CORNER_FALLBACK_DP = 16f
private const val TELEGRAM_BACK_SCALE_DELTA = 0.10f
private const val TELEGRAM_BACK_MAX_SCRIM_OPACITY = 0.8f
private const val TELEGRAM_BACK_SCRIM_ALPHA = 120f / 255f

/** 预览期间 SeekableTransitionState 固定 seek 的进度，只用于让上一页参与布局。 */
internal const val TELEGRAM_BACK_PREVIEW_FRACTION = 0.5f

internal val TelegramEaseOutQuint = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

internal enum class TelegramBackPhase { Idle, Preview, Cancelling, Committing }

internal enum class TelegramBackRole { None, Card, Underlay }

/** StandardDecelerate (0, 0, 0, 1). x = t³, y = t²(3 - 2t). */
internal fun telegramDragEase(progress: Float): Float {
    val t = cbrt(progress.coerceIn(0f, 1f))
    return t * t * (3f - 2f * t)
}

internal fun telegramBackOffsetPx(amount: Float, slide: Float, widthPx: Float, travelPx: Float): Float {
    val width = widthPx.coerceAtLeast(0f)
    val travel = travelPx.coerceIn(0f, width)
    val start = amount.coerceIn(0f, 1f) * travel
    // The virtual offset ends one travel length past the screen, so the rendered card clears it.
    return start + (width + travel - start) * slide.coerceIn(0f, 1f)
}

internal fun telegramCardScale(offsetPx: Float, travelPx: Float): Float =
    1f - TELEGRAM_BACK_SCALE_DELTA * if (travelPx > 0f) (offsetPx / travelPx).coerceIn(0f, 1f) else 0f

internal fun telegramCardTranslationX(offsetPx: Float, travelPx: Float): Float =
    (offsetPx - travelPx).coerceAtLeast(0f)

internal fun telegramScrimAlpha(offsetPx: Float, widthPx: Float, travelPx: Float): Float {
    if (widthPx <= 0f || travelPx <= 0f) return 0f
    // Ease the scrim in/out at rest so rounded screen corners do not flash on start or cancel.
    val reveal = (offsetPx / (travelPx * 0.1f)).coerceIn(0f, 1f)
    val remaining = ((widthPx - offsetPx) / widthPx).coerceIn(0f, TELEGRAM_BACK_MAX_SCRIM_OPACITY)
    return reveal * remaining * TELEGRAM_BACK_SCRIM_ALPHA
}

/** 缩放锚点横向位置：从左半屏发起锚在右侧（距右边 82dp），反之锚在左侧。 */
internal fun telegramPivotX(widthPx: Float, leftEdge: Boolean, insetPx: Float): Float =
    if (leftEdge) widthPx - insetPx else insetPx

internal data class TelegramCornerRadii(
    val topLeftPx: Float,
    val topRightPx: Float,
    val bottomRightPx: Float,
    val bottomLeftPx: Float,
) {
    val maxPx: Float get() = maxOf(topLeftPx, topRightPx, bottomRightPx, bottomLeftPx)
}

internal fun telegramCornerRadii(
    topLeftPx: Float,
    topRightPx: Float,
    bottomRightPx: Float,
    bottomLeftPx: Float,
    fallbackPx: Float,
): TelegramCornerRadii {
    val radii = TelegramCornerRadii(topLeftPx, topRightPx, bottomRightPx, bottomLeftPx)
    return if (radii.maxPx > 0f) radii else TelegramCornerRadii(fallbackPx, fallbackPx, fallbackPx, fallbackPx)
}

internal fun telegramBackRole(
    phase: TelegramBackPhase,
    entryId: String,
    fromEntryId: String?,
    toEntryId: String?,
): TelegramBackRole = when {
    phase == TelegramBackPhase.Idle -> TelegramBackRole.None
    entryId == fromEntryId -> TelegramBackRole.Card
    entryId == toEntryId -> TelegramBackRole.Underlay
    else -> TelegramBackRole.None
}

internal fun isTelegramBackTransition(
    phase: TelegramBackPhase,
    fromEntryId: String?,
    toEntryId: String?,
    initialEntryId: String,
    targetEntryId: String,
): Boolean = phase != TelegramBackPhase.Idle &&
    initialEntryId == fromEntryId &&
    targetEntryId == toEntryId

/** 新栈顶是返回栈里已有的页面，说明这次栈变化来自出栈（返回），而不是压栈。 */
internal fun navDirectionIsPop(previousIds: List<String>, newTopId: String?): Boolean =
    newTopId != null && previousIds.isNotEmpty() && newTopId in previousIds

internal class NavDirectionTracker {
    private var lastIds: List<String> = emptyList()
    private var tabSelectionId: String? = null
    var lastWasPop: Boolean = false
        private set

    fun recordTabSelection(fromId: String?, toId: String?) {
        if (fromId != toId) tabSelectionId = toId
    }

    fun update(ids: List<String>) {
        val topId = ids.lastOrNull()
        if (topId != null && topId != lastIds.lastOrNull()) {
            lastWasPop = topId != tabSelectionId && navDirectionIsPop(lastIds, topId)
            tabSelectionId = null
        }
        lastIds = ids
    }
}
