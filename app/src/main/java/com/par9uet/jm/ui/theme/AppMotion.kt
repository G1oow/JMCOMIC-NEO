package com.par9uet.jm.ui.theme

import android.database.ContentObserver
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/** M3 Emphasized Decelerate：用于页面进入与落位。 */
internal val motionEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)

/** M3 Emphasized Accelerate：用于页面快速离场，避免与新页重叠残影。 */
internal val motionExitEasing = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)

/** M3 Standard：用于控件状态变化（图标着色、页码切换、局部显隐）。 */
internal val motionStandardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

data class AppMotionPolicy(
    val enabled: Boolean,
    val enterMs: Int,
    val exitMs: Int,
    val pageTurnMs: Int = if (enabled) 180 else 0,
) {
    /** 共享元素（封面 → 详情）：上限 350ms，不随进入时长无限放大。 */
    val sharedElementMs: Int
        get() = if (!enabled) 0 else (enterMs * 1.25f).roundToInt().coerceIn(180, 350)

    /** 工具栏 / 系统返回键的普通出栈时长。 */
    val popMs: Int
        get() = if (!enabled) 0 else enterMs

    internal val predictiveBackCommitMs: Int get() = if (enabled) 380 else 0
    internal val predictiveBackCancelMs: Int get() = if (enabled) 320 else 0

    /** 页内元素状态变化（区块展开收起、Tab 指示器滑动）：与页内切换同一时长基准。 */
    val expandCollapseMs: Int
        get() = if (!enabled) 0 else enterMs

    /**
     * 首页精选自动轮换的滑动时长：比手动翻页慢一倍左右。
     * 手动翻页是跟手操作，180ms 刚好；自动轮换没有手势铺垫，用同样时长加强调减速
     * （起步即走完大半路程）会像瞬移，所以单独拉长并配标准缓动。
     */
    val autoCarouselTurnMs: Int
        get() = if (!enabled) 0 else (enterMs * 2).coerceIn(320, 520)

    /** 开屏加载页 Logo 花瓣层旋转一圈的时长；系统关闭动画时为 0，保持静止。 */
    val splashSpinMs: Int
        get() = if (!enabled) 0 else 4000

    /**
     * 前进（Push）：只有新页动，旧页原地铺底。
     *
     * 不再做「旧页先淡出、新页再淡入」的序贯交叉淡入：两页都接近全透明的那一刻会透出 NavHost
     * 底色，深色 / AMOLED 主题下就是一帧明显的闪黑。现在新页全程不透明、只从右侧滑入，
     * 旧页保持不透明垫在下面被逐步盖住，既不露底，也没有两页半透明叠加的残影。
     */
    fun pushEnter(): EnterTransition = if (!enabled) EnterTransition.None else
        slideInHorizontally(
            animationSpec = tween(durationMillis = enterMs, easing = motionEasing)
        ) { width ->
            sharedAxisOffsetPx(width, fraction = 10, maxPx = 96)
        }

    /** 前进时旧页只当垫底：任何位移或淡出都会在另一侧露出底色。 */
    fun pushExit(): ExitTransition = ExitTransition.None

    /**
     * 返回（Pop）：目标页从左侧视差跟进。
     *
     * NavHost 在返回 / 预测性返回时把目标页的 targetContentZIndex 设为当前页之下，
     * 当前页全程不透明地向右滑出，目标页不再需要淡入避让。位移用 LinearEasing 与手势
     * 进度 1:1 映射，拖动时页面跟手；取消回弹与提交补完由 NavHost 的
     * SeekableTransitionState 从当前进度继续。
     */
    fun popEnter(): EnterTransition = if (!enabled) EnterTransition.None else
        slideInHorizontally(
            animationSpec = tween(durationMillis = popMs, easing = LinearEasing)
        ) { width ->
            popEnterOffsetPx(width)
        }

    /**
     * 返回（Pop）：当前页向右滑出整屏，目标页在下方视差跟进。
     *
     * 位移直接按进度线性映射，不再用 160px 上限 + 缓动去「缓解」手势进度；两页全程
     * 不透明，不会在过渡中透出 NavHost 底色。
     */
    fun popExit(): ExitTransition = if (!enabled) ExitTransition.None else
        slideOutHorizontally(
            animationSpec = tween(durationMillis = popMs, easing = LinearEasing)
        ) { width ->
            popExitOffsetPx(width)
        }

    /**
     * 顶层底栏 Tab 切换：旧页原地铺底，新页以轻微缩放（0.97 -> 1.0）不透明地盖上来。
     * 与 Push / Pop 一样不做透明度过渡，避免两页同时半透明时露底。
     */
    fun tabEnter(): EnterTransition = if (!enabled) EnterTransition.None else
        scaleIn(
            initialScale = 0.97f,
            animationSpec = tween(durationMillis = enterMs, easing = motionEasing),
        )

    /** 切 Tab 时旧页原地铺底，等新页盖上来。 */
    fun tabExit(): ExitTransition = ExitTransition.None

    /** 返回首页：当前 Tab 向右滑出，首页从 0.94 缩放跟进，拖动时跟手。 */
    fun tabPopEnter(): EnterTransition = if (!enabled) EnterTransition.None else
        scaleIn(
            initialScale = 0.94f,
            animationSpec = tween(durationMillis = popMs, easing = LinearEasing),
        )

    fun tabPopExit(): ExitTransition = if (!enabled) ExitTransition.None else
        slideOutHorizontally(
            animationSpec = tween(durationMillis = popMs, easing = LinearEasing)
        ) { width ->
            popExitOffsetPx(width)
        }

    /** 沉浸式全屏页面（阅读页）进入：不透明地从 0.96 放大盖住下层页，与阅读内翻页手势正交。 */
    fun readerEnter(): EnterTransition = if (!enabled) EnterTransition.None else
        scaleIn(
            initialScale = 0.96f,
            animationSpec = tween(durationMillis = enterMs, easing = motionEasing),
        )

    /** 退出阅读页（章节切换等前进场景）：阅读页缩小让出下层页，全程不透明，不露底。 */
    fun readerExit(): ExitTransition = if (!enabled) ExitTransition.None else
        scaleOut(
            targetScale = 0.94f,
            animationSpec = tween(durationMillis = exitMs, easing = motionStandardEasing),
        )

    /**
     * 返回详情页：阅读页在向右滑出整屏的同时缩到 0.88，下层详情页从 0.94 放大跟进。
     * 全程不透明、位移与手势进度线性映射，幅度比原来 0.94 的缩放更可感知。
     */
    fun readerPopEnter(): EnterTransition = if (!enabled) EnterTransition.None else
        scaleIn(
            initialScale = 0.94f,
            animationSpec = tween(durationMillis = popMs, easing = LinearEasing),
        )

    fun readerPopExit(): ExitTransition = if (!enabled) ExitTransition.None else
        slideOutHorizontally(
            animationSpec = tween(durationMillis = popMs, easing = LinearEasing)
        ) { width ->
            popExitOffsetPx(width)
        } + scaleOut(
            targetScale = 0.88f,
            animationSpec = tween(durationMillis = popMs, easing = LinearEasing),
        )

    /** 页码/分段文字切换：带方向感的轻快上下微位移淡入淡出。 */
    fun pageLabelTransform(forward: Boolean = true): ContentTransform = if (!enabled) {
        EnterTransition.None togetherWith ExitTransition.None
    } else {
        val direction = if (forward) 1 else -1
        (fadeIn(tween(exitMs, easing = motionEasing)) +
            slideInVertically(tween(exitMs, easing = motionEasing)) { height ->
                (height / 3).coerceAtMost(16) * direction
            }) togetherWith
            (fadeOut(tween((exitMs * 0.7f).roundToInt().coerceAtLeast(1), easing = motionExitEasing)) +
                slideOutVertically(tween(exitMs, easing = motionExitEasing)) { height ->
                    -(height / 3).coerceAtMost(16) * direction
                })
    }

    /** 页内内容切换（骨架 → 内容、内容 ↔ 空 / 错误状态）：交叉淡入，不做位移避免布局跳动。 */
    fun contentCrossfade(): ContentTransform = if (!enabled) {
        EnterTransition.None togetherWith ExitTransition.None
    } else {
        fadeIn(tween((enterMs * 0.75f).roundToInt().coerceAtLeast(60), easing = motionEasing)) togetherWith
            fadeOut(tween((exitMs * 0.6f).roundToInt().coerceAtLeast(40), easing = motionExitEasing))
    }
}

internal fun sharedAxisOffsetPx(width: Int, fraction: Int, maxPx: Int): Int =
    if (width <= 0) 0 else (width / fraction).coerceIn(1, maxPx)

/** 返回时当前页滑出整屏，位移与手势进度 1:1。 */
internal fun popExitOffsetPx(width: Int): Int = width.coerceAtLeast(0)

/** 返回时目标页视差跟进的起点偏移：屏宽 1/4。 */
internal fun popEnterOffsetPx(width: Int): Int =
    if (width <= 0) 0 else -(width / POP_PARALLAX_FRACTION)

private const val POP_PARALLAX_FRACTION = 4

internal fun appMotionPolicy(api: Int, systemScale: Float): AppMotionPolicy {
    // 系统动画缩放由 Compose 运行时的 MotionDurationScale 施加到每个 tween 上，
    // 这里只判「动画是否关闭」；再乘一次会让 0.5x 变 0.25x、2x 变 4x。
    if (systemScale <= 0f) return AppMotionPolicy(enabled = false, enterMs = 0, exitMs = 0, pageTurnMs = 0)
    return AppMotionPolicy(
        enabled = true,
        enterMs = if (api <= 23) 180 else 240,
        exitMs = if (api <= 23) 110 else 140,
        pageTurnMs = if (api <= 23) 120 else 180,
    )
}

val LocalAppMotion = staticCompositionLocalOf { AppMotionPolicy(enabled = true, enterMs = 240, exitMs = 140, pageTurnMs = 180) }

/** One observer at the app root; cards never register per-item system observers. */
@Composable
fun rememberAppMotionPolicy(): AppMotionPolicy {
    val resolver = LocalContext.current.contentResolver
    fun readScale() = runCatching {
        Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
    }.getOrDefault(1f)
    var scale by remember(resolver) { mutableStateOf(readScale()) }
    DisposableEffect(resolver) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { scale = readScale() }
        }
        resolver.registerContentObserver(Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE), false, observer)
        onDispose { resolver.unregisterContentObserver(observer) }
    }
    return appMotionPolicy(Build.VERSION.SDK_INT, scale)
}

/**
 * 列表翻页 / 切换分类时的轻量揭示：淡入，配合 [direction] 时带一点横向位移，
 * 与横向滑动切分类的手势方向一致（+1 表示切到右侧分类，内容从右侧滑入）。
 *
 * 首次数据就绪（[hasRevealed] == false）时只记录已展示的 key 而不播动画，
 * 避免切回 Tab 或 Paging 重连时整张列表闪一下。
 */
@Composable
fun Modifier.revealComicPage(
    contentKey: Any?,
    ready: Boolean,
    direction: Int = 0,
): Modifier {
    val motion = LocalAppMotion.current
    val slideDistancePx = with(LocalDensity.current) { REVEAL_SLIDE_DISTANCE_DP.dp.toPx() }
    val alpha = remember { Animatable(1f) }
    val slide = remember { Animatable(0f) }
    var hasRevealed by remember { mutableStateOf(false) }
    var shownKey by remember { mutableStateOf<Any?>(null) }
    LaunchedEffect(contentKey, ready, motion.enabled) {
        when {
            !motion.enabled -> {
                if (ready) {
                    hasRevealed = true
                    shownKey = contentKey
                }
                alpha.snapTo(1f)
                slide.snapTo(0f)
            }
            !ready -> Unit
            !hasRevealed -> {
                hasRevealed = true
                shownKey = contentKey
                alpha.snapTo(1f)
                slide.snapTo(0f)
            }
            shownKey == contentKey -> Unit
            else -> {
                shownKey = contentKey
                alpha.snapTo(0.35f)
                // 方向只在内容真正切换时读取一次，避免动画途中方向变化造成抖动
                slide.snapTo(contentSlideOffsetPx(direction, slideDistancePx, progress = 0f))
                coroutineScope {
                    launch { alpha.animateTo(1f, tween(motion.exitMs, easing = motionEasing)) }
                    launch { slide.animateTo(0f, tween(motion.exitMs, easing = motionEasing)) }
                }
            }
        }
    }
    return graphicsLayer {
        this.alpha = if (motion.enabled) alpha.value else 1f
        translationX = if (motion.enabled) slide.value else 0f
    }
}

/**
 * 内容切换时的方向位移像素：direction 为 +1（切到右侧分类）或 -1（切回左侧），
 * progress 从 0（刚换入）走到 1（落位）。
 */
internal fun contentSlideOffsetPx(direction: Int, distancePx: Float, progress: Float): Float {
    if (direction == 0) return 0f
    val remaining = 1f - progress.coerceIn(0f, 1f)
    return direction * distancePx * remaining
}

private const val REVEAL_SLIDE_DISTANCE_DP = 16
