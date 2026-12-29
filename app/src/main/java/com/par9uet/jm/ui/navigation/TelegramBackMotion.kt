package com.par9uet.jm.ui.navigation

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * Telegram ActionBarLayout 预测性返回（newBackTransitions）的动画参数与曲线。
 *
 * 常量取自 Telegram：卡片缩放 1.0 → 0.90、缩放锚点距对侧 82dp、底层页遮罩最大
 * 0.8×120/255 黑；位移沿用手动返回的 5×56dp 作为兜底行程，并优先按触点位移 1:1
 * 跟随手指。松手后的收尾不是固定时长，而是以松手瞬间的拖动速度作初速度的临界阻尼
 * 弹簧（[telegramSpringValue]）：甩得越快收尾越短，慢拖则按剩余距离自然回落。
 */
internal const val TELEGRAM_BACK_PIVOT_INSET_DP = 82f
internal const val TELEGRAM_BACK_SCALE_DELTA = 0.10f
internal const val TELEGRAM_BACK_DRAG_TRAVEL_DP = 280f
internal const val TELEGRAM_BACK_MAX_SCRIM_OPACITY = 0.8f
internal const val TELEGRAM_BACK_SCRIM_ALPHA = 120f / 255f
internal const val TELEGRAM_BACK_PREVIEW_SCRIM_ALPHA =
    TELEGRAM_BACK_MAX_SCRIM_OPACITY * TELEGRAM_BACK_SCRIM_ALPHA
internal const val TELEGRAM_BACK_CORNER_FALLBACK_DP = 16f

/** 预览期间 SeekableTransitionState 固定 seek 的进度，只用于让上一页参与布局。 */
internal const val TELEGRAM_BACK_PREVIEW_FRACTION = 0.5f

/** 静止松手时的角频率（rad/s）：提交略软、取消略硬，满行程约 390ms / 320ms 落定。 */
internal const val TELEGRAM_BACK_COMMIT_OMEGA = 22f
internal const val TELEGRAM_BACK_CANCEL_OMEGA = 26f

/** 松手速度对角频率的增益：每 1 progress/秒 折算 6 rad/s，甩得越快收尾越短。 */
internal const val TELEGRAM_BACK_VELOCITY_OMEGA_GAIN = 6f

/** 角频率上限：再快的甩动也保留约 110ms 收尾，避免整段动画一帧闪完。 */
internal const val TELEGRAM_BACK_MAX_SPRING_OMEGA = 64f

/** 拖动速度估计的时间常数（秒）：越小越跟手，越大越平滑。 */
internal const val TELEGRAM_BACK_VELOCITY_TAU_S = 0.06f

/** 换算成补间初速度后的上限（每秒走完多少个 0→1 行程），避免快到一帧闪完。 */
internal const val TELEGRAM_BACK_MAX_FLING_VELOCITY = 10f

/** 弹簧落定判据：剩余距离与剩余速度同时足够小，或超过兜底时限。 */
internal const val TELEGRAM_BACK_SETTLE_EPSILON = 0.002f
internal const val TELEGRAM_BACK_SETTLE_SPEED = 0.05f
internal const val TELEGRAM_BACK_MAX_SPRING_SECONDS = 0.7f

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

/** 提交阶段缩放：从当前预览缩放连续收到 0.90。 */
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

/**
 * 松手收尾的临界阻尼弹簧解析解：从 [start] 走向 [target]，[velocity] 为初始速度
 * （单位/秒，正方向同 [start] → [target] 的取值方向），[omega] 为角频率（rad/s）。
 *
 * 临界阻尼在初速度指向目标时全程单调不过冲，所以快甩时靠初速度快速收尾、
 * 慢拖时靠 ω 平滑回落，实际时长由速度与剩余距离共同决定，而不是固定时长。
 */
internal fun telegramSpringValue(
    start: Float,
    target: Float,
    velocity: Float,
    omega: Float,
    seconds: Float,
): Float {
    if (seconds <= 0f) return start
    val offset = start - target
    val slope = velocity + omega * offset
    return target + (offset + slope * seconds) * exp(-omega * seconds)
}

/** 上面弹簧解在 [seconds] 时刻的速度（单位/秒），供落定判据使用。 */
internal fun telegramSpringVelocity(
    start: Float,
    target: Float,
    velocity: Float,
    omega: Float,
    seconds: Float,
): Float {
    val offset = start - target
    val slope = velocity + omega * offset
    return (slope - omega * (offset + slope * seconds)) * exp(-omega * seconds)
}

/** 弹簧是否已经落到目标（剩余距离与速度都足够小），或超出兜底时限。 */
internal fun telegramSpringSettled(
    start: Float,
    target: Float,
    velocity: Float,
    omega: Float,
    seconds: Float,
): Boolean {
    if (seconds >= TELEGRAM_BACK_MAX_SPRING_SECONDS) return true
    val remaining = abs(target - telegramSpringValue(start, target, velocity, omega, seconds))
    val speed = abs(telegramSpringVelocity(start, target, velocity, omega, seconds))
    return remaining <= TELEGRAM_BACK_SETTLE_EPSILON && speed <= TELEGRAM_BACK_SETTLE_SPEED
}

/** 指数平滑拖动速度：按时间常数 [TELEGRAM_BACK_VELOCITY_TAU_S] 滤掉单帧抖动（单位：progress/秒）。 */
internal fun telegramSmoothedVelocity(
    previousVelocity: Float,
    progressDelta: Float,
    deltaSeconds: Float,
): Float {
    if (deltaSeconds <= 0f) return previousVelocity
    val instant = progressDelta / deltaSeconds
    val alpha = 1f - exp(-deltaSeconds / TELEGRAM_BACK_VELOCITY_TAU_S)
    return previousVelocity + alpha * (instant - previousVelocity)
}

/** 松手前停顿越久，残留的拖动速度衰减越多，避免手指停住再抬起时仍按快甩处理。 */
internal fun telegramDecayedVelocity(velocity: Float, idleSeconds: Float): Float =
    if (idleSeconds <= 0f) velocity else velocity * exp(-idleSeconds / TELEGRAM_BACK_VELOCITY_TAU_S)

/**
 * 提交补间的初速度：把拖动速度（progress/秒）换算成 slide 0 → 1 的速度。
 * 只取指向提交方向的分量，反向速度按 0 处理，避免补间先倒退再前进。
 */
internal fun telegramCommitVelocity(progressVelocity: Float, startProgress: Float): Float {
    val remaining = (1f - startProgress.coerceIn(0f, 1f)).coerceAtLeast(0.05f)
    return (progressVelocity / remaining).coerceIn(0f, TELEGRAM_BACK_MAX_FLING_VELOCITY)
}

/**
 * 取消补间的初速度：把拖动速度换算成回弹系数 1 → 0 的速度。
 * 往回（负方向）甩得越快回弹越快，仍在往前拖则按 0 处理，让弹簧自然回落。
 */
internal fun telegramCancelVelocity(progressVelocity: Float, startProgress: Float): Float {
    val start = startProgress.coerceIn(0f, 1f)
    if (start <= 0.01f) return 0f
    return (progressVelocity / start).coerceIn(-TELEGRAM_BACK_MAX_FLING_VELOCITY, 0f)
}

/**
 * 收尾弹簧的等效角频率：静止松手用基准值，带速度松手时按 [telegramSpringOmega] 抬高，
 * 让实际收尾时长随甩动速度缩短；初速度本身不受影响，仍精确等于松手速度。
 */
internal fun telegramSpringOmega(baseOmega: Float, velocity: Float): Float =
    (baseOmega + TELEGRAM_BACK_VELOCITY_OMEGA_GAIN * abs(velocity))
        .coerceAtMost(TELEGRAM_BACK_MAX_SPRING_OMEGA)
