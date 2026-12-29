package com.par9uet.jm.ui.navigation

import android.os.Build
import android.view.WindowManager
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.createGraph
import androidx.navigation.get
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.compose.ComposeNavigatorDestinationBuilder
import androidx.navigation.compose.LocalOwnersProvider
import com.par9uet.jm.ui.theme.AppMotionPolicy
import com.par9uet.jm.ui.theme.LocalAppMotion
import kotlin.coroutines.cancellation.CancellationException
import kotlin.coroutines.coroutineContext
import kotlin.math.abs

private const val COMPOSABLE_NAVIGATOR_NAME = "composable"

/** 速度采样的最小间隔：同一帧内到达的多个事件只取一次，避免除零与抖动。 */
private const val MIN_VELOCITY_SAMPLE_SECONDS = 0.004f

/**
 * 目的地注册表：保存每个路由的内容与自定义过渡。
 *
 * navigation-compose 只公开 [ComposeNavigatorDestinationBuilder]，目的地内部的 content 是
 * internal 的；自定义宿主渲染页面时通过这里按 destination id 取回内容，不再依赖其内部字段。
 */
internal class AppDestinationRegistry {
    private val destinations = mutableMapOf<Int, AppDestination>()

    fun clear() = destinations.clear()

    fun register(id: Int, destination: AppDestination) {
        destinations[id] = destination
    }

    operator fun get(id: Int): AppDestination? = destinations[id]
}

internal class AppDestination(
    val content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit,
    val enterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition?)?,
    val exitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition?)?,
    val popEnterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition?)?,
    val popExitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition?)?,
)

/** 自定义 NavHost 的图构建器，语法对齐 navigation-compose 的 composable。 */
class AppNavGraphBuilder internal constructor(
    private val graphBuilder: NavGraphBuilder,
    private val registry: AppDestinationRegistry,
) {
    fun appComposable(
        route: String,
        arguments: List<NamedNavArgument> = emptyList(),
        enterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition?)? = null,
        exitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition?)? = null,
        popEnterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition?)? = null,
        popExitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition?)? = null,
        content: @Composable AnimatedContentScope.(NavBackStackEntry) -> Unit,
    ) {
        val builder = ComposeNavigatorDestinationBuilder(
            graphBuilder.provider[ComposeNavigator::class],
            route,
            content,
        ).apply {
            arguments.forEach { (name, argument) -> argument(name, argument) }
        }
        val destination = builder.build()
        graphBuilder.addDestination(destination)
        registry.register(
            destination.id,
            AppDestination(
                content = content,
                enterTransition = enterTransition,
                exitTransition = exitTransition,
                popEnterTransition = popEnterTransition,
                popExitTransition = popExitTransition,
            ),
        )
    }
}

@Stable
internal class TelegramBackAnimationState {
    var phase by mutableStateOf(TelegramBackPhase.Idle)
        private set
    var fromEntryId by mutableStateOf<String?>(null)
        private set
    var toEntryId by mutableStateOf<String?>(null)
        private set
    var progress by mutableFloatStateOf(0f)
        private set
    var slide by mutableFloatStateOf(0f)
        private set
    var commitStartProgress by mutableFloatStateOf(0f)
        private set
    var touchY by mutableFloatStateOf(Float.NaN)
        private set
    var leftEdge by mutableStateOf(true)
        private set
    private var startTouchX by mutableFloatStateOf(Float.NaN)

    /** 触点位移（px）：优先跟手指 1:1 移动卡片；NaN 表示触点不可用，由进度兜底。 */
    var dragPx by mutableFloatStateOf(Float.NaN)
        private set

    /** 松手瞬间的拖动速度（progress/秒），作为收尾弹簧的初速度；不参与重组。 */
    var flingVelocity = 0f
        private set
    private var lastSampleNanos = 0L
    private var lastSampleProgress = 0f

    /** 只有闲置 / 非闲置需要驱动页面重组；提交与取消阶段切换不触发页面重组。 */
    private val activeState = derivedStateOf { phase != TelegramBackPhase.Idle }
    val active: Boolean get() = activeState.value

    fun startPreview(
        fromEntryId: String,
        toEntryId: String,
        progress: Float,
        touchX: Float,
        touchY: Float,
        leftEdge: Boolean,
    ) {
        this.fromEntryId = fromEntryId
        this.toEntryId = toEntryId
        this.progress = progress.coerceIn(0f, 1f)
        this.touchY = touchY
        this.leftEdge = leftEdge
        startTouchX = if (touchX.isFinite()) touchX else Float.NaN
        dragPx = if (touchX.isFinite()) 0f else Float.NaN
        slide = 0f
        commitStartProgress = 0f
        flingVelocity = 0f
        lastSampleNanos = 0L
        lastSampleProgress = this.progress
        phase = TelegramBackPhase.Preview
    }

    fun updatePreview(progress: Float, touchX: Float) {
        if (phase != TelegramBackPhase.Preview) return
        this.progress = progress.coerceIn(0f, 1f)
        if (startTouchX.isFinite() && touchX.isFinite()) {
            dragPx = abs(touchX - startTouchX)
        }
        sampleVelocity(this.progress)
    }

    /** 用相邻事件的时间差估计拖动速度（progress/秒），供松手后的弹簧补间取初速度。 */
    private fun sampleVelocity(progress: Float) {
        val now = System.nanoTime()
        if (lastSampleNanos == 0L) {
            lastSampleNanos = now
            lastSampleProgress = progress
            return
        }
        val deltaSeconds = (now - lastSampleNanos) / 1_000_000_000f
        if (deltaSeconds < MIN_VELOCITY_SAMPLE_SECONDS) return
        flingVelocity = telegramSmoothedVelocity(flingVelocity, progress - lastSampleProgress, deltaSeconds)
        lastSampleNanos = now
        lastSampleProgress = progress
    }

    fun updateProgress(progress: Float) {
        this.progress = progress.coerceIn(0f, 1f)
    }

    fun updateCancel(progress: Float, dragPx: Float) {
        this.progress = progress.coerceIn(0f, 1f)
        if (dragPx.isFinite()) this.dragPx = dragPx.coerceAtLeast(0f)
    }

    fun updateCommit(progress: Float, slide: Float) {
        this.progress = progress.coerceIn(0f, 1f)
        this.slide = slide.coerceIn(0f, 1f)
    }

    fun requestCommit() {
        if (phase != TelegramBackPhase.Preview) return
        decayVelocityForIdle()
        commitStartProgress = progress
        slide = 0f
        phase = TelegramBackPhase.Committing
    }

    fun requestCancel() {
        if (phase != TelegramBackPhase.Preview) return
        decayVelocityForIdle()
        phase = TelegramBackPhase.Cancelling
    }

    /** 手指停住一会儿再松手时，按停顿时长衰减残余速度，避免停住后仍被当作快甩。 */
    private fun decayVelocityForIdle() {
        if (lastSampleNanos == 0L) {
            flingVelocity = 0f
            return
        }
        val idleSeconds = (System.nanoTime() - lastSampleNanos) / 1_000_000_000f
        flingVelocity = telegramDecayedVelocity(flingVelocity, idleSeconds)
    }

    fun finish() {
        phase = TelegramBackPhase.Idle
        fromEntryId = null
        toEntryId = null
        progress = 0f
        slide = 0f
        commitStartProgress = 0f
        touchY = Float.NaN
        leftEdge = true
        startTouchX = Float.NaN
        dragPx = Float.NaN
        flingVelocity = 0f
        lastSampleNanos = 0L
        lastSampleProgress = 0f
    }
}

internal val LocalTelegramBackAnimation = compositionLocalOf<TelegramBackAnimationState?> { null }

/** 记录最近一次栈变化的来源，用来区分前进（压栈）与返回（出栈）过渡。 */
private class NavDirectionTracker {
    private var lastTopId: String? = null
    private var lastIds: List<String> = emptyList()
    var lastWasPop: Boolean = false
        private set

    fun update(backStack: List<NavBackStackEntry>) {
        val ids = backStack.map { it.id }
        val topId = ids.lastOrNull()
        if (topId != null && topId != lastTopId) {
            lastWasPop = navDirectionIsPop(lastIds, topId)
            lastTopId = topId
        }
        lastIds = ids
    }
}

/**
 * 对齐 navigation-compose 的 NavHost，但预测性返回改走 Telegram 的卡片式过渡：
 * 拖动期间当前页缩成圆角卡片、底层上一页压暗；松手提交时卡片滑出、取消时回弹，
 * 收尾时长由松手速度与剩余距离决定（临界阻尼弹簧），不再是固定时长。
 *
 * 普通压栈 / 出栈仍走 [AppMotionPolicy] 与各路由自定义的过渡；共享封面通过同一个
 * SeekableTransitionState 的 fraction 驱动，因此返回预览、取消与提交都保持跟手。
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier,
    enterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition) = {
        fadeIn(animationSpec = tween(700))
    },
    exitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition) = {
        fadeOut(animationSpec = tween(700))
    },
    popEnterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition) =
        enterTransition,
    popExitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition) =
        exitTransition,
    builder: AppNavGraphBuilder.() -> Unit,
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val viewModelStoreOwner = checkNotNull(LocalViewModelStoreOwner.current) {
        "AppNavHost requires a ViewModelStoreOwner to be provided via LocalViewModelStoreOwner"
    }
    navController.setViewModelStore(viewModelStoreOwner.viewModelStore)

    val registry = remember { AppDestinationRegistry() }
    val graph = remember(navController, startDestination, builder) {
        registry.clear()
        navController.createGraph(startDestination) {
            AppNavGraphBuilder(this, registry).apply(builder)
        }
    }
    navController.graph = graph

    DisposableEffect(lifecycleOwner) {
        navController.setLifecycleOwner(lifecycleOwner)
        onDispose {}
    }

    val composeNavigator = navController.navigatorProvider.get<ComposeNavigator>(COMPOSABLE_NAVIGATOR_NAME)
    val currentBackStack by composeNavigator.backStack.collectAsState()
    val directionTracker = remember { NavDirectionTracker() }
    directionTracker.update(currentBackStack)

    val allVisibleEntries by navController.visibleEntries.collectAsState()
    val visibleEntries by remember {
        derivedStateOf {
            allVisibleEntries.filter { entry ->
                entry.destination.navigatorName == COMPOSABLE_NAVIGATOR_NAME
            }
        }
    }
    val backStackEntry = visibleEntries.lastOrNull()
    val zIndices = remember { mutableMapOf<String, Float>() }
    val saveableStateHolder = rememberSaveableStateHolder()
    val motion = LocalAppMotion.current
    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenWidthPx = remember(configuration.screenWidthDp, density) {
        configuration.screenWidthDp * density.density
    }
    val backAnimation = remember { TelegramBackAnimationState() }

    PredictiveBackHandler(enabled = currentBackStack.size > 1) { events ->
        val stack = composeNavigator.backStack.value
        if (stack.size <= 1) return@PredictiveBackHandler
        if (backAnimation.phase != TelegramBackPhase.Idle) {
            // 上一次返回动画的提交 / 取消补间还没结束，吃掉这次事件
            events.collect { }
            return@PredictiveBackHandler
        }
        val from = stack.last()
        val to = stack[stack.size - 2]
        if (!motion.enabled) {
            // 系统关闭动画：不做卡片预览，松手直接按普通返回出栈
            var completed = false
            try {
                events.collect { }
                completed = true
            } catch (e: CancellationException) {
                throw e
            }
            if (completed) composeNavigator.popBackStack(from, false)
            return@PredictiveBackHandler
        }
        var sawEvent = false
        var completed = false
        try {
            events.collect { event ->
                if (!sawEvent) {
                    sawEvent = true
                    val leftEdge = when (event.swipeEdge) {
                        BackEventCompat.EDGE_LEFT -> true
                        BackEventCompat.EDGE_RIGHT -> false
                        else -> event.touchX < screenWidthPx / 2f
                    }
                    composeNavigator.prepareForTransition(from)
                    composeNavigator.prepareForTransition(to)
                    backAnimation.startPreview(
                        fromEntryId = from.id,
                        toEntryId = to.id,
                        progress = event.progress,
                        touchX = event.touchX,
                        touchY = event.touchY,
                        leftEdge = leftEdge,
                    )
                } else {
                    backAnimation.updatePreview(event.progress, event.touchX)
                }
            }
            completed = true
        } catch (e: CancellationException) {
            throw e
        } finally {
            if (sawEvent) {
                if (completed) backAnimation.requestCommit() else backAnimation.requestCancel()
            }
        }
        // 没有拖动进度事件：硬件 / 三键返回键，按普通返回出栈
        if (completed && !sawEvent) {
            composeNavigator.popBackStack(from, false)
        }
    }

    if (backStackEntry != null) {
        val transitionState = remember { SeekableTransitionState(backStackEntry) }
        val transition = rememberTransition(transitionState, label = "entry")

        // 进入预览时只 seek 一次，让上一页参与布局；拖动期间不再 seek，避免每帧重建过渡
        LaunchedEffect(backAnimation.phase, backAnimation.toEntryId) {
            if (backAnimation.phase == TelegramBackPhase.Preview) {
                val target = backAnimation.toEntryId?.let { id ->
                    composeNavigator.backStack.value.firstOrNull { it.id == id }
                } ?: return@LaunchedEffect
                transitionState.seekTo(TELEGRAM_BACK_PREVIEW_FRACTION, target)
            }
        }

        // 取消 / 提交补间（在宿主协程里跑，不随预测性返回手势协程被取消）
        LaunchedEffect(backAnimation.phase) {
            when (backAnimation.phase) {
                TelegramBackPhase.Cancelling -> {
                    val fromId = backAnimation.fromEntryId
                    val toId = backAnimation.toEntryId
                    val start = backAnimation.progress.coerceIn(0f, 1f)
                    val startDrag = backAnimation.dragPx
                    val targetEntry = toId?.let { id ->
                        composeNavigator.backStack.value.firstOrNull { it.id == id }
                    }
                    // 极快手势可能还没挂上上一页，取消回弹前保证底层页也已参与布局
                    if (targetEntry != null && transitionState.targetState != targetEntry) {
                        transitionState.seekTo(TELEGRAM_BACK_PREVIEW_FRACTION, targetEntry)
                    }
                    driveTelegramBackSpring(
                        start = 1f,
                        target = 0f,
                        velocity = telegramCancelVelocity(backAnimation.flingVelocity, start),
                        baseOmega = TELEGRAM_BACK_CANCEL_OMEGA,
                    ) { remaining ->
                        backAnimation.updateCancel(
                            progress = (start * remaining).coerceIn(0f, 1f),
                            dragPx = if (startDrag.isFinite()) startDrag * remaining else Float.NaN,
                        )
                    }
                    if (backAnimation.phase != TelegramBackPhase.Cancelling) return@LaunchedEffect
                    val fromEntry = fromId?.let { id ->
                        composeNavigator.backStack.value.firstOrNull { it.id == id }
                    } ?: backStackEntry
                    transitionState.snapTo(fromEntry)
                    backAnimation.finish()
                }
                TelegramBackPhase.Committing -> {
                    val fromId = backAnimation.fromEntryId
                    val toId = backAnimation.toEntryId
                    val startProgress = backAnimation.commitStartProgress.coerceIn(0f, 1f)
                    val stack = composeNavigator.backStack.value
                    val fromEntry = fromId?.let { id -> stack.firstOrNull { it.id == id } } ?: backStackEntry
                    val targetEntry = toId?.let { id -> stack.firstOrNull { it.id == id } }
                    // 极快手势可能还没挂上上一页，提交动画开始前保证底层页已参与布局
                    if (targetEntry != null && transitionState.targetState != targetEntry) {
                        transitionState.seekTo(TELEGRAM_BACK_PREVIEW_FRACTION, targetEntry)
                    }
                    // 提交一开始就把当前页真正出栈：滑出动画期间再点列表卡片，不会被旧提交一起弹掉
                    if (targetEntry != null && stack.lastOrNull() === fromEntry) {
                        composeNavigator.popBackStack(fromEntry, false)
                    }
                    driveTelegramBackSpring(
                        start = 0f,
                        target = 1f,
                        velocity = telegramCommitVelocity(backAnimation.flingVelocity, startProgress),
                        baseOmega = TELEGRAM_BACK_COMMIT_OMEGA,
                    ) { slide ->
                        backAnimation.updateCommit(
                            progress = startProgress + (1f - startProgress) * slide,
                            slide = slide.coerceIn(0f, 1f),
                        )
                    }
                    if (backAnimation.phase != TelegramBackPhase.Committing) return@LaunchedEffect
                    if (targetEntry != null) {
                        transitionState.snapTo(targetEntry)
                    }
                    backAnimation.finish()
                }
                TelegramBackPhase.Idle, TelegramBackPhase.Preview -> Unit
            }
        }

        // 普通导航（压栈 / 出栈）走默认的 SeekableTransitionState 补间
        LaunchedEffect(backStackEntry) {
            if (backAnimation.active) {
                if (backStackEntry.id == backAnimation.toEntryId) {
                    // 提交时把当前页出栈到返回目标：仍由返回补间协程收尾
                    return@LaunchedEffect
                }
                // 返回动画尚未结束时又发起了新导航：结束返回动画并按新目标过渡，
                // 避免旧提交把新页面一起弹掉、留下共享封面叠加层
                backAnimation.finish()
                val stack = composeNavigator.backStack.value
                val previousEntry = stack.dropLast(1).lastOrNull()
                if (previousEntry != null && !directionTracker.lastWasPop) {
                    transitionState.snapTo(previousEntry)
                    transitionState.animateTo(backStackEntry)
                } else {
                    transitionState.snapTo(backStackEntry)
                }
                return@LaunchedEffect
            }
            if (transitionState.currentState != backStackEntry) {
                transitionState.animateTo(backStackEntry)
            } else if (transitionState.fraction != 0f) {
                transitionState.snapTo(backStackEntry)
            }
        }

        LaunchedEffect(transition.currentState, transition.targetState) {
            if (
                transition.currentState == transition.targetState &&
                (navController.currentBackStackEntry == null || transition.targetState == backStackEntry)
            ) {
                visibleEntries.forEach { entry -> composeNavigator.onTransitionComplete(entry) }
                zIndices.keys.retainAll { key -> key == transition.targetState.id }
            }
        }

        CompositionLocalProvider(LocalTelegramBackAnimation provides backAnimation) {
            transition.AnimatedContent(
                modifier = modifier,
                transitionSpec = {
                    if (initialState in visibleEntries) {
                        val initialZIndex = zIndices.getOrPut(initialState.id) { 0f }
                        val targetDestination = registry[targetState.destination.id]
                        val initialDestination = registry[initialState.destination.id]
                        val predictive = isTelegramBackTransition(
                            phase = backAnimation.phase,
                            fromEntryId = backAnimation.fromEntryId,
                            toEntryId = backAnimation.toEntryId,
                            initialEntryId = initialState.id,
                            targetEntryId = targetState.id,
                        )
                        val returning = predictive || directionTracker.lastWasPop
                        val targetZIndex = when {
                            targetState.id == initialState.id -> initialZIndex
                            returning -> initialZIndex - 1f
                            else -> initialZIndex + 1f
                        }
                        zIndices[targetState.id] = targetZIndex
                        val enter = when {
                            predictive -> predictiveBackEnter(motion)
                            returning -> targetDestination?.popEnterTransition?.invoke(this)
                                ?: popEnterTransition.invoke(this)
                            else -> targetDestination?.enterTransition?.invoke(this)
                                ?: enterTransition.invoke(this)
                        }
                        val exit = when {
                            predictive -> predictiveBackExit(motion)
                            returning -> initialDestination?.popExitTransition?.invoke(this)
                                ?: popExitTransition.invoke(this)
                            else -> initialDestination?.exitTransition?.invoke(this)
                                ?: exitTransition.invoke(this)
                        }
                        ContentTransform(enter, exit, targetZIndex)
                    } else {
                        ContentTransform(EnterTransition.None, ExitTransition.None)
                    }
                },
                contentAlignment = Alignment.TopStart,
                contentKey = { it.id },
            ) { entry ->
                val inBackAnimation = backAnimation.active
                val currentEntry =
                    if (inBackAnimation) {
                        entry
                    } else {
                        visibleEntries.lastOrNull { visible -> visible == entry }
                    }
                currentEntry?.LocalOwnersProvider(saveableStateHolder) {
                    val destination = registry[currentEntry.destination.id]
                    Box(modifier = Modifier.fillMaxSize().telegramBackPage(currentEntry.id)) {
                        if (destination != null) {
                            destination.content(this@AnimatedContent, currentEntry)
                        }
                    }
                }
            }
        }
    }
}

/**
 * 用临界阻尼弹簧驱动返回收尾：初速度取自松手瞬间的拖动速度，实际时长由剩余距离与
 * 速度共同决定，甩得越快收尾越短；系统关闭动画时直接落到目标值。
 */
private suspend fun driveTelegramBackSpring(
    start: Float,
    target: Float,
    velocity: Float,
    baseOmega: Float,
    onFrame: suspend (value: Float) -> Unit,
) {
    val durationScale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
    // 甩得越快等效角频率越高：初速度仍等于松手速度，但减速更利落、收尾更短
    val omega = telegramSpringOmega(baseOmega, velocity)
    if (durationScale <= 0f) {
        onFrame(target)
        return
    }
    val startFrame = withFrameNanos { it }
    while (true) {
        val frame = withFrameNanos { it }
        val seconds = ((frame - startFrame) / 1_000_000_000.0 * durationScale).toFloat()
        val settled = telegramSpringSettled(start, target, velocity, omega, seconds)
        onFrame(if (settled) target else telegramSpringValue(start, target, velocity, omega, seconds))
        if (settled) break
    }
}

private fun predictiveBackEnter(motion: AppMotionPolicy): EnterTransition =
    if (!motion.enabled) {
        EnterTransition.None
    } else {
        // 保持 1.0 的透明动画只用来撑起 popMs 的总时长，视觉全部交给 telegramBackPage
        fadeIn(
            animationSpec = tween(durationMillis = motion.popMs, easing = LinearEasing),
            initialAlpha = 1f,
        )
    }

private fun predictiveBackExit(motion: AppMotionPolicy): ExitTransition =
    if (!motion.enabled) {
        ExitTransition.None
    } else {
        fadeOut(
            animationSpec = tween(durationMillis = motion.popMs, easing = LinearEasing),
            targetAlpha = 1f,
        )
    }

/** 预览位移优先跟手指 1:1（触点位移），触点不可用时退回按进度估算。 */
private fun TelegramBackAnimationState.previewTranslationPx(
    progress: Float,
    widthPx: Float,
    travelPx: Float,
): Float {
    val width = widthPx.coerceAtLeast(0f)
    return if (dragPx.isFinite()) {
        dragPx.coerceIn(0f, width)
    } else {
        telegramPreviewTranslationX(progress, width, travelPx)
    }
}

/**
 * 给目的地页面套上 Telegram 预测性返回的卡片变换：
 * - 当前页：随拖动线性缩成圆角卡片并右移跟手；提交时继续滑出整屏
 * - 上一页：全屏垫底，盖一层遮罩（提交滑出时按露出宽度渐隐）
 *
 * 修饰符始终挂在页面上，所有状态只在 graphicsLayer / draw 阶段读取，
 * 拖动过程中既不重组页面，也不每帧重建层节点。
 */
@Composable
private fun Modifier.telegramBackPage(entryId: String): Modifier {
    val back = LocalTelegramBackAnimation.current
    val localDensity = LocalDensity.current
    val cornerRadii = rememberTelegramCornerRadii()
    val cornerShape = remember(cornerRadii, localDensity) {
        RoundedCornerShape(
            topStart = with(localDensity) { cornerRadii.topLeftPx.toDp() },
            topEnd = with(localDensity) { cornerRadii.topRightPx.toDp() },
            bottomEnd = with(localDensity) { cornerRadii.bottomRightPx.toDp() },
            bottomStart = with(localDensity) { cornerRadii.bottomLeftPx.toDp() },
        )
    }
    if (back == null) return this
    return this
        .graphicsLayer {
            val role = telegramBackRole(back.phase, entryId, back.fromEntryId, back.toEntryId)
            if (role == TelegramBackRole.Card) {
                val width = size.width
                val height = size.height
                val travelPx = TELEGRAM_BACK_DRAG_TRAVEL_DP * this.density
                val scale: Float
                val translation: Float
                if (back.phase == TelegramBackPhase.Committing) {
                    scale = telegramCommitScale(back.commitStartProgress, back.slide)
                    translation = telegramCommitTranslationX(
                        startTranslationPx = back.previewTranslationPx(
                            progress = back.commitStartProgress,
                            widthPx = width,
                            travelPx = travelPx,
                        ),
                        slide = back.slide,
                        widthPx = width,
                    )
                } else {
                    scale = telegramPreviewScale(back.progress)
                    translation = back.previewTranslationPx(back.progress, width, travelPx)
                }
                val touchY = back.touchY
                    .takeIf { it.isFinite() }
                    ?.coerceIn(0f, height)
                    ?: (height / 2f)
                val pivotX = if (width > 0f) {
                    (telegramPivotX(width, back.leftEdge, TELEGRAM_BACK_PIVOT_INSET_DP * this.density) / width)
                        .coerceIn(0f, 1f)
                } else {
                    0.5f
                }
                val pivotY = if (height > 0f) (touchY / height).coerceIn(0f, 1f) else 0.5f
                scaleX = scale
                scaleY = scale
                translationX = translation
                transformOrigin = TransformOrigin(pivotX, pivotY)
                shape = cornerShape
                clip = true
            } else {
                scaleX = 1f
                scaleY = 1f
                translationX = 0f
                clip = false
            }
        }
        .drawWithContent {
            drawContent()
            val role = telegramBackRole(back.phase, entryId, back.fromEntryId, back.toEntryId)
            if (role == TelegramBackRole.Underlay) {
                val alpha = if (back.phase == TelegramBackPhase.Committing) {
                    val startTranslation = back.previewTranslationPx(
                        progress = back.commitStartProgress,
                        widthPx = size.width,
                        travelPx = TELEGRAM_BACK_DRAG_TRAVEL_DP * density,
                    )
                    telegramScrimAlpha(
                        translationX = telegramCommitTranslationX(startTranslation, back.slide, size.width),
                        widthPx = size.width,
                    )
                } else {
                    TELEGRAM_BACK_PREVIEW_SCRIM_ALPHA
                }
                if (alpha > 0f) {
                    drawRect(color = Color.Black, alpha = alpha)
                }
            }
        }
}

/** 读取屏幕物理圆角半径（Telegram 用 display corner radius 裁卡片）；没有圆角时退回 16dp。 */
@Composable
private fun rememberTelegramCornerRadii(): TelegramCornerRadii {
    val context = LocalContext.current
    val density = LocalDensity.current
    return remember(context, density) {
        val fallbackPx = TELEGRAM_BACK_CORNER_FALLBACK_DP * density.density
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val insets = runCatching {
                context.getSystemService(WindowManager::class.java)?.currentWindowMetrics?.windowInsets
            }.getOrNull()
            fun radius(position: Int): Float =
                insets?.getRoundedCorner(position)?.radius?.toFloat() ?: 0f
            telegramCornerRadii(
                topLeftPx = radius(android.view.RoundedCorner.POSITION_TOP_LEFT),
                topRightPx = radius(android.view.RoundedCorner.POSITION_TOP_RIGHT),
                bottomRightPx = radius(android.view.RoundedCorner.POSITION_BOTTOM_RIGHT),
                bottomLeftPx = radius(android.view.RoundedCorner.POSITION_BOTTOM_LEFT),
                fallbackPx = fallbackPx,
            )
        } else {
            TelegramCornerRadii(fallbackPx, fallbackPx, fallbackPx, fallbackPx)
        }
    }
}
