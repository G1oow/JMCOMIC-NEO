package com.par9uet.jm.ui.navigation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import kotlin.math.sqrt

/**
 * Telegram ActionBarLayout 预测性返回（newBackTransitions）的动画参数与曲线。
 *
 * 常量取自 Telegram：卡片缩放 1.0 → 0.90、缩放锚点距对侧 82dp、底层页遮罩最大
 * 0.8×120/255 黑、提交 380ms / 取消 320ms 的 EASE_OUT_QUINT；位移沿用手动返回的
 * 5×56dp 作为兜底行程，并优先按触点位移 1:1 跟随手指。
 */
internal const val TELEGRAM_BACK_PIVOT_INSET_DP = 82f
internal const val TELEGRAM_BACK_SCALE_DELTA = 0.10f
internal const val TELEGRAM_BACK_DRAG_TRAVEL_DP = 280f
internal const val TELEGRAM_BACK_MAX_SCRIM_OPACITY = 0.8f
internal const val TELEGRAM_BACK_SCRIM_ALPHA = 120f / 255f
internal const val TELEGRAM_BACK_PREVIEW_SCRIM_ALPHA =
    TELEGRAM_BACK_MAX_SCRIM_OPACITY * TELEGRAM_BACK_SCRIM_ALPHA
internal const val TELEGRAM_BACK_COMMIT_MS = 380
internal const val TELEGRAM_BACK_CANCEL_MS = 320
internal const val TELEGRAM_BACK_CORNER_FALLBACK_DP = 16f

/** 预览期间 SeekableTransitionState 固定 seek 的进度，只用于让上一页参与布局。 */
internal const val TELEGRAM_BACK_PREVIEW_FRACTION = 0.5f

/** Telegram CubicBezierInterpolator.EASE_OUT_QUINT。 */
internal val TelegramEaseOutQuint: Easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

internal enum class TelegramBackPhase { Idle, Preview, Cancelling, Committing }

internal enum class TelegramBackRole { None, Card, Underlay }

/** 拖动响应曲线：小进度就明显起步，又保持全程单调跟手。 */
internal fun telegramDragEase(progress: Float): Float = sqrt(progress.coerceIn(0f, 1f))

/** 拖动 / 取消回弹阶段：1.0 → 0.90，按 [telegramDragEase] 放大初始响应。 */
internal fun telegramPreviewScale(progress: Float): Float =
    1f - TELEGRAM_BACK_SCALE_DELTA * telegramDragEase(progress)

/** 没有触点位移时按进度估算的右移距离，最大 5×56dp（不超过屏宽）。 */
internal fun telegramPreviewTranslationX(progress: Float, widthPx: Float, travelPx: Float): Float {
    val width = widthPx.coerceAtLeast(0f)
    val travel = travelPx.coerceIn(0f, width)
    return telegramDragEase(progress) * travel
}

/** 提交阶段（380ms）缩放：从当前预览缩放连续收到 0.90。 */
internal fun telegramCommitScale(startProgress: Float, slide: Float): Float {
    val easedStart = telegramDragEase(startProgress)
    val eased = slide.coerceIn(0f, 1f)
    return 1f - TELEGRAM_BACK_SCALE_DELTA * (easedStart + (1f - easedStart) * eased)
}

/** 提交阶段卡片从当前拖动位移继续滑出整屏。 */
internal fun telegramCommitTranslationX(
    startTranslationPx: Float,
    slide: Float,
    widthPx: Float,
): Float {
    val width = widthPx.coerceAtLeast(0f)
    val start = startTranslationPx.coerceIn(0f, width)
    return start + (width - start) * slide.coerceIn(0f, 1f)
}

/** 底层页遮罩：提交滑出时按剩余宽度渐隐到 0；预览阶段使用固定 [TELEGRAM_BACK_PREVIEW_SCRIM_ALPHA]。 */
internal fun telegramScrimAlpha(translationX: Float, widthPx: Float): Float {
    if (widthPx <= 0f) return 0f
    val opacity = ((widthPx - translationX) / widthPx).coerceIn(0f, TELEGRAM_BACK_MAX_SCRIM_OPACITY)
    return opacity * TELEGRAM_BACK_SCRIM_ALPHA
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
