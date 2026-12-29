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
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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

private const val COMPOSABLE_NAVIGATOR_NAME = "composable"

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
private class TelegramBackAnimationState {
    var phase by mutableStateOf(TelegramBackPhase.Idle)
        private set
    var fromEntryId by mutableStateOf<String?>(null)
        private set
    var toEntryId by mutableStateOf<String?>(null)
        private set
    var amount by mutableFloatStateOf(0f)
        private set
    var slide by mutableFloatStateOf(0f)
        private set
    var touchY by mutableFloatStateOf(Float.NaN)
        private set
    var leftEdge by mutableStateOf(true)
        private set

    private val activeState = derivedStateOf { phase != TelegramBackPhase.Idle }
    val active: Boolean get() = activeState.value

    fun startPreview(fromEntryId: String, toEntryId: String, touchY: Float, leftEdge: Boolean) {
        this.fromEntryId = fromEntryId
        this.toEntryId = toEntryId
        this.touchY = touchY
        this.leftEdge = leftEdge
        slide = 0f
        phase = TelegramBackPhase.Preview
    }

    fun updatePreview(progress: Float) {
        amount = telegramDragEase(progress)
    }

    fun release(commit: Boolean) {
        if (phase != TelegramBackPhase.Preview) return
        phase = if (commit) TelegramBackPhase.Committing else TelegramBackPhase.Cancelling
    }

    suspend fun settle(motion: AppMotionPolicy) {
        if (phase == TelegramBackPhase.Committing) {
            Animatable(0f).animateTo(1f, tween(motion.predictiveBackCommitMs, easing = TelegramEaseOutQuint)) {
                slide = value
            }
        } else if (amount > 0f) {
            Animatable(amount).animateTo(0f, tween(motion.predictiveBackCancelMs, easing = TelegramEaseOutQuint)) {
                amount = value
            }
        }
    }

    fun finish() {
        phase = TelegramBackPhase.Idle
        fromEntryId = null
        toEntryId = null
        amount = 0f
        slide = 0f
    }

    fun offsetPx(width: Float, travel: Float): Float = telegramBackOffsetPx(amount, slide, width, travel)
}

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
 * 自定义 NavHost：系统手势直接驱动短程卡片预览，松手后沿 Telegram 的减速曲线提交或取消。
 * SeekableTransitionState 只负责让上一页参与布局；普通导航保留各路由原有过渡。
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
        val from = stack.last()
        val to = stack[stack.size - 2]
        if (backAnimation.phase == TelegramBackPhase.Committing) {
            val previousPopApplied = from.id == backAnimation.toEntryId
            events.collect { }
            if (previousPopApplied && composeNavigator.backStack.value.lastOrNull() == from) {
                navController.popBackStack()
            }
            return@PredictiveBackHandler
        }
        if (!motion.enabled) {
            events.collect { }
            if (composeNavigator.backStack.value.lastOrNull() == from) {
                composeNavigator.popBackStack(from, false)
            }
            return@PredictiveBackHandler
        }
        var sawEvent = false
        var completed = false
        try {
            events.collect { event ->
                if (!sawEvent && event.progress > 0f && composeNavigator.backStack.value.lastOrNull() == from) {
                    sawEvent = true
                    val leftEdge = when (event.swipeEdge) {
                        BackEventCompat.EDGE_LEFT -> true
                        BackEventCompat.EDGE_RIGHT -> false
                        else -> event.touchX < screenWidthPx / 2f
                    }
                    if (backAnimation.fromEntryId != from.id || backAnimation.toEntryId != to.id) {
                        composeNavigator.prepareForTransition(from)
                        composeNavigator.prepareForTransition(to)
                    }
                    backAnimation.startPreview(from.id, to.id, event.touchY, leftEdge)
                }
                if (sawEvent && backAnimation.fromEntryId == from.id) {
                    backAnimation.updatePreview(event.progress)
                }
            }
            completed = true
        } finally {
            if (sawEvent && backAnimation.fromEntryId == from.id) {
                backAnimation.release(completed)
            }
        }
        // 没有拖动进度事件：硬件 / 三键返回键，按普通返回出栈
        if (completed && !sawEvent && composeNavigator.backStack.value.lastOrNull() == from) {
            composeNavigator.popBackStack(from, false)
        }
    }

    if (backStackEntry != null) {
        val transitionState = remember { SeekableTransitionState(backStackEntry) }
        val transition = rememberTransition(transitionState, label = "entry")

        // The settle animation belongs to the host: cancelling the system flow must not cancel it.
        LaunchedEffect(backAnimation.phase) {
            val phase = backAnimation.phase
            if (phase == TelegramBackPhase.Idle) return@LaunchedEffect
            val stack = composeNavigator.backStack.value
            val from = stack.lastOrNull()?.takeIf { it.id == backAnimation.fromEntryId }
                ?: return@LaunchedEffect
            val target = stack.getOrNull(stack.lastIndex - 1)?.takeIf { it.id == backAnimation.toEntryId }
                ?: return@LaunchedEffect
            if (transitionState.targetState != target) {
                transitionState.seekTo(TELEGRAM_BACK_PREVIEW_FRACTION, target)
            }
            if (phase == TelegramBackPhase.Preview) return@LaunchedEffect
            if (phase == TelegramBackPhase.Committing) {
                if (composeNavigator.backStack.value.lastOrNull() != from) return@LaunchedEffect
                // Pop before settling so a click on the revealed list cannot be popped by this gesture.
                composeNavigator.popBackStack(from, false)
            }
            backAnimation.settle(motion)
            if (backAnimation.phase != phase || backAnimation.fromEntryId != from.id) return@LaunchedEffect
            transitionState.snapTo(if (phase == TelegramBackPhase.Committing) target else from)
            backAnimation.finish()
        }

        // 普通导航（压栈 / 出栈）走默认的 SeekableTransitionState 补间
        LaunchedEffect(backStackEntry) {
            if (backAnimation.active) {
                if (backAnimation.phase == TelegramBackPhase.Committing && backStackEntry.id == backAnimation.toEntryId) {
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
                Box(modifier = Modifier.fillMaxSize().telegramBackPage(currentEntry.id, backAnimation)) {
                    if (destination != null) {
                        destination.content(this@AnimatedContent, currentEntry)
                    }
                }
            }
        }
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

/**
 * 卡片与底层遮罩共用位移，进度只在图层和绘制阶段读取，不触发逐帧页面重组。
 */
@Composable
private fun Modifier.telegramBackPage(entryId: String, back: TelegramBackAnimationState): Modifier {
    val cornerRadii = rememberTelegramCornerRadii()
    val cornerShape = remember(cornerRadii) {
        AbsoluteRoundedCornerShape(
            topLeft = cornerRadii.topLeftPx,
            topRight = cornerRadii.topRightPx,
            bottomRight = cornerRadii.bottomRightPx,
            bottomLeft = cornerRadii.bottomLeftPx,
        )
    }
    return this
        .graphicsLayer {
            val role = telegramBackRole(back.phase, entryId, back.fromEntryId, back.toEntryId)
            if (role == TelegramBackRole.Card) {
                val width = size.width
                val height = size.height
                val travelPx = (TELEGRAM_BACK_DRAG_TRAVEL_DP * density).coerceAtMost(width)
                val offset = back.offsetPx(width, travelPx)
                val scale = telegramCardScale(offset, travelPx)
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
                translationX = telegramCardTranslationX(offset, travelPx)
                transformOrigin = TransformOrigin(pivotX, pivotY)
                shape = cornerShape
                clip = offset > 0f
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
                val width = size.width
                val travelPx = (TELEGRAM_BACK_DRAG_TRAVEL_DP * density).coerceAtMost(width)
                val alpha = telegramScrimAlpha(back.offsetPx(width, travelPx), width, travelPx)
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
