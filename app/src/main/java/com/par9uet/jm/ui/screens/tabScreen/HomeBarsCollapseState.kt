package com.par9uet.jm.ui.screens.tabScreen

import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.par9uet.jm.ui.theme.AppMotionPolicy
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionEasing
import kotlin.math.abs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

/**
 * 首页顶栏 / 底栏的收起进度：0f 完全展开，1f 完全收起。
 *
 * 沿用旧版 TabChromeState 的策略——进度连续跟着手指走（只统计用户拖动，惯性不参与），松手再按
 * 位置和甩动方向补一段短动画收尾。收起过程不改列表视口：顶栏整体移出视口、底栏只抬内容区底边，
 * 滚动位移全部留给列表，滚动始终与手指 1:1，不会多出一段「额外的加速度」。
 */
@Stable
class HomeBarsCollapseState internal constructor(
    private val scope: CoroutineScope,
    private val motion: AppMotionPolicy,
    private val dragDistancePx: Float,
    private val settleVelocityPx: Float,
    private val directionTogglePx: Float,
) {
    /** 布局 / 绘制阶段读取，进度变化不触发重组。 */
    var progress by mutableFloatStateOf(0f)
        private set

    /** 是否已完全收起（吸顶行图标、内容底部避让用），只在跨过终点时触发重组。 */
    val collapsed: Boolean by derivedStateOf { progress >= 1f }

    /**
     * 最近一次滑动方向：true = 往回滚（页面往顶部方向走、手指下滑），false = 继续往下翻（手指上滑）。
     * 「回到顶部」按钮只在往回滚时出现。
     */
    var scrollingBackward by mutableStateOf(false)
        private set

    /** 换向要反方向累计到的位移，手指微抖不翻转方向，避免依赖方向的 UI 一闪一闪。 */
    private var reverseDragPx = 0f

    private var settleJob: Job? = null

    /** 最近一次手指拖动方向：1f 收起，-1f 展开，0f 本次手势尚未拖动。 */
    private var dragDirection = 0f

    val nestedScrollConnection: NestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            // available.y < 0 表示手指上滑、内容向前浏览，此时收起；只观察不消费，滚动量全部留给列表
            if (source == NestedScrollSource.UserInput) dragBy(-available.y)
            return Offset.Zero
        }

        override suspend fun onPreFling(available: Velocity): Velocity {
            settle(available.y)
            return Velocity.Zero
        }
    }

    /** 按当前滚动位置直接同步形态，不播动画（首次进入 / 切回首页）。 */
    fun syncFromScrollPosition(collapsed: Boolean) {
        settleJob?.cancel()
        settleJob = null
        dragDirection = 0f
        reverseDragPx = 0f
        progress = if (collapsed) 1f else 0f
    }

    /** 回到列表顶部等场景展开栏位。 */
    fun show() {
        animateTo(0f)
    }

    /** [deltaPx] 为正表示收起方向（手指上滑、内容向前翻）。 */
    private fun dragBy(deltaPx: Float) {
        if (deltaPx == 0f || dragDistancePx <= 0f) return
        settleJob?.cancel()
        settleJob = null
        val forward = deltaPx > 0f
        val backward = !forward
        if (backward == scrollingBackward) {
            reverseDragPx = 0f
        } else {
            reverseDragPx += abs(deltaPx)
            if (reverseDragPx >= directionTogglePx) {
                scrollingBackward = backward
                reverseDragPx = 0f
            }
        }
        dragDirection = if (forward) 1f else -1f
        val next = (progress + deltaPx / dragDistancePx).coerceIn(0f, 1f)
        if (next != progress) progress = next
    }

    /**
     * 松手时按位置和甩动方向补一段短动画收尾。
     * 甩动方向取最近一次拖动方向而不是速度的正负号：嵌套滚动的速度符号约定与拖动增量不一致。
     */
    private fun settle(velocityY: Float) {
        val fast = abs(velocityY) >= settleVelocityPx
        val target = when {
            fast && dragDirection > 0f -> 1f
            fast && dragDirection < 0f -> 0f
            progress >= 0.5f -> 1f
            else -> 0f
        }
        animateTo(target)
    }

    private fun animateTo(target: Float) {
        settleJob?.cancel()
        settleJob = null
        val clamped = target.coerceIn(0f, 1f)
        if (clamped == progress) return
        if (!motion.enabled) {
            progress = clamped
            return
        }
        val duration = if (clamped > progress) motion.exitMs else motion.enterMs
        settleJob = scope.launch {
            animate(
                initialValue = progress,
                targetValue = clamped,
                animationSpec = tween(durationMillis = duration, easing = motionEasing),
            ) { value, _ ->
                progress = value
            }
        }
    }
}

@Composable
fun rememberHomeBarsCollapseState(): HomeBarsCollapseState {
    val density = LocalDensity.current
    val motion = LocalAppMotion.current
    val scope = rememberCoroutineScope()
    return remember(density, motion, scope) {
        HomeBarsCollapseState(
            scope = scope,
            motion = motion,
            dragDistancePx = with(density) { HOME_BARS_DRAG_DISTANCE.toPx() },
            settleVelocityPx = with(density) { HOME_BARS_SETTLE_VELOCITY.toPx() },
            directionTogglePx = with(density) { HOME_BARS_DIRECTION_TOGGLE.toPx() },
        )
    }
}

/** 由 TabScreen 提供；独立使用 HomeScreen 时为 null，不启用滚动联动。 */
val LocalHomeBarsCollapseState = staticCompositionLocalOf<HomeBarsCollapseState?> { null }

/**
 * 从完全展开拖到完全收起需要滑过的距离：与底栏高度一致，底栏像被手指推出去一样 1:1 滑出；
 * 顶栏本体只有搜索那一栏（46dp），在这一段里更早滑干净。
 */
private val HOME_BARS_DRAG_DISTANCE = 64.dp

/** 松手时超过这个速度就顺着甩动方向收起或展开。 */
private val HOME_BARS_SETTLE_VELOCITY = 600.dp

/** 反向滑过这么多才算换向，手指抖动不翻转方向。 */
private val HOME_BARS_DIRECTION_TOGGLE = 12.dp
