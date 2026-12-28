package com.par9uet.jm.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionEasing
import com.par9uet.jm.ui.theme.motionExitEasing

/**
 * 条件子项显隐：高度伸缩 + 淡入淡出，时长与曲线统一走 AppMotionPolicy，
 * 系统关闭动画时瞬切。用于设置项关联子项、登录后才出现的菜单项等。
 */
@Composable
fun ExpandableContent(
    visible: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val motion = LocalAppMotion.current
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (motion.enabled) {
            expandVertically(
                animationSpec = tween(durationMillis = motion.expandCollapseMs, easing = motionEasing)
            ) + fadeIn(tween(durationMillis = motion.expandCollapseMs, easing = motionEasing))
        } else {
            EnterTransition.None
        },
        exit = if (motion.enabled) {
            shrinkVertically(
                animationSpec = tween(durationMillis = motion.expandCollapseMs, easing = motionExitEasing)
            ) + fadeOut(tween(durationMillis = motion.expandCollapseMs, easing = motionExitEasing))
        } else {
            ExitTransition.None
        },
    ) {
        Column(content = content)
    }
}
