package com.par9uet.jm.ui.navigation

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing

/**
 * Telegram Android ActionBarLayout 预测性返回（newBackTransitions）的动画参数与曲线。
 *
 * 参数取自 Telegram 源码：位移驱动上限 56dp、卡片缩放 1.0 → 0.90、缩放锚点距对侧 82dp、
 * 底层页遮罩最大 0.8×120/255 黑、提交 380ms / 取消 320ms 的 EASE_OUT_QUINT。
 */
internal const val TELEGRAM_BACK_MAX_OFFSET_DP = 56f
internal const val TELEGRAM_BACK_PIVOT_INSET_DP = 82f
internal const val TELEGRAM_BACK_SCALE_DELTA = 0.10f
internal const val TELEGRAM_BACK_MAX_SCRIM_OPACITY = 0.8f
internal const val TELEGRAM_BACK_SCRIM_ALPHA = 120f / 255f
internal const val TELEGRAM_BACK_COMMIT_MS = 380
internal const val TELEGRAM_BACK_CANCEL_MS = 320
internal const val TELEGRAM_BACK_CORNER_FALLBACK_DP = 16f

/** Telegram CubicBezierInterpolator.StandardDecelerate = PathInterpolator(0, 0, 0, 1)。 */
internal val TelegramStandardDecelerate: Easing = CubicBezierEasing(0f, 0f, 0f, 1f)

/** Telegram CubicBezierInterpolator.EASE_OUT_QUINT。 */
internal val TelegramEaseOutQuint: Easing = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

internal enum class TelegramBackPhase { Idle, Preview, Cancelling, Committing }

internal enum class TelegramBackRole { None, Card, Underlay }

internal fun telegramDecelerate(progress: Float): Float =
    TelegramStandardDecelerate.transform(progress.coerceIn(0f, 1f))

/** 手势拖动 / 取消回弹阶段：1.0 → 0.90，按 StandardDecelerate 跟手。 */
internal fun telegramPreviewScale(progress: Float): Float =
    1f - TELEGRAM_BACK_SCALE_DELTA * telegramDecelerate(progress)

/** Telegram 用 innerTranslationX 驱动缩放：预览时从 0 走到 56dp，提交时继续走到屏宽。 */
private fun telegramInnerOffsetPx(
    progress: Float,
    slide: Float,
    widthPx: Float,
    maxOffsetPx: Float,
): Float {
    val startOffset = maxOffsetPx * telegramDecelerate(progress)
    val easedSlide = slide.coerceIn(0f, 1f)
    return startOffset + (widthPx - startOffset) * easedSlide
}

/** 提交阶段（380ms）卡片缩放：从当前预览缩放连续收到 0.90，位移过 56dp 后保持 0.90。 */
internal fun telegramCommitScale(
    progress: Float,
    slide: Float,
    widthPx: Float,
    maxOffsetPx: Float,
): Float {
    if (maxOffsetPx <= 0f) return 1f - TELEGRAM_BACK_SCALE_DELTA
    val inner = telegramInnerOffsetPx(progress, slide, widthPx.coerceAtLeast(0f), maxOffsetPx)
    val scaleProgress = (inner / maxOffsetPx).coerceIn(0f, 1f)
    return 1f - TELEGRAM_BACK_SCALE_DELTA * scaleProgress
}

/**
 * 提交阶段卡片在屏幕上的净位移：0 → 屏宽。
 *
 * Telegram 同时动画 containerView.translationX（到 width + 56dp）与 innerTranslationX（到 width），
 * 绘制时再用 clamp(innerTranslationX, 56dp) 抵消最多 56dp，最终净位移从 0 平滑走到 width。
 */
internal fun telegramCommitTranslationX(
    progress: Float,
    slide: Float,
    widthPx: Float,
    maxOffsetPx: Float,
): Float {
    val width = widthPx.coerceAtLeast(0f)
    val startOffset = maxOffsetPx * telegramDecelerate(progress)
    val easedSlide = slide.coerceIn(0f, 1f)
    val containerTranslationX = startOffset + (width + maxOffsetPx - startOffset) * easedSlide
    val inner = startOffset + (width - startOffset) * easedSlide
    return (containerTranslationX - inner.coerceIn(0f, maxOffsetPx)).coerceAtLeast(0f)
}

/** 底层页遮罩透明度：预览时约 0.8×120/255，提交滑出时按露出的宽度渐隐到 0。 */
internal fun telegramScrimAlpha(
    progress: Float,
    slide: Float,
    widthPx: Float,
    maxOffsetPx: Float,
): Float {
    if (widthPx <= 0f) return 0f
    val inner = telegramInnerOffsetPx(progress, slide, widthPx, maxOffsetPx)
    val opacity = ((widthPx - inner) / widthPx).coerceIn(0f, TELEGRAM_BACK_MAX_SCRIM_OPACITY)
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
