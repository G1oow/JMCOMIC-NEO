package com.par9uet.jm.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionEasing

/**
 * 浮层出现动画：轻微缩放 + 淡入，时长与曲线走 AppMotionPolicy。
 * 自定义内容的 Dialog / BottomSheet 统一套这一层；系统关闭动画时直接显示。
 * 说明：退出动画依赖调用方是否延迟移除浮层，这里只负责进场，离场保持系统/M3 默认行为。
 */
@Composable
fun DialogEnterAnimation(
    modifier: Modifier = Modifier,
    initialScale: Float = 0.92f,
    content: @Composable () -> Unit,
) {
    val motion = LocalAppMotion.current
    if (!motion.enabled) {
        Box(modifier = modifier) { content() }
        return
    }
    // 首帧置 false 再切到 true，确保进入动画从不可见开始播放
    val state = remember { MutableTransitionState(false).apply { targetState = true } }
    AnimatedVisibility(
        visibleState = state,
        modifier = modifier,
        enter = fadeIn(tween(durationMillis = motion.enterMs, easing = motionEasing)) +
            scaleIn(
                initialScale = initialScale,
                animationSpec = tween(durationMillis = motion.enterMs, easing = motionEasing),
            ),
        exit = ExitTransition.None,
    ) {
        content()
    }
}
