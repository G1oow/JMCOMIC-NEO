package com.par9uet.jm.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionEasing
import com.par9uet.jm.ui.theme.motionExitEasing
import kotlinx.coroutines.launch

/** 滚过这么多条目后「回到顶部」按钮才算滚得够深。 */
private const val DEEP_ENOUGH_ITEMS = 12

/**
 * 进入/退出动画会给内容建一个离屏图层，图层大小就是内容尺寸；
 * 预留一圈余量，FAB 的阴影才不会被图层边界裁成方块。
 */
val ScrollToTopButtonShadowRoom = 12.dp

@Composable
fun ScrollToTopButton(
    gridState: LazyGridState,
    modifier: Modifier = Modifier,
    scrollingBackward: () -> Boolean = { true },
) {
    val currentScrollingBackward by rememberUpdatedState(scrollingBackward)
    val visible by remember(gridState) {
        derivedStateOf {
            // 用固定条目数判断「已经滚够深」：可见条目数会随着行进出视口上下浮动，
            // 拿它当阈值会让按钮在滚动中反复显隐
            val scrolledDeepEnough = gridState.firstVisibleItemIndex >= DEEP_ENOUGH_ITEMS
            // 只在往回滚（页面向顶部方向滑动）时出现，继续往下翻时始终隐藏
            scrolledDeepEnough && currentScrollingBackward()
        }
    }
    val coroutineScope = rememberCoroutineScope()
    val motion = LocalAppMotion.current

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = if (motion.enabled) {
            fadeIn(tween(motion.exitMs, easing = motionEasing)) +
                scaleIn(initialScale = 0.88f, animationSpec = tween(motion.exitMs, easing = motionEasing))
        } else {
            EnterTransition.None
        },
        exit = if (motion.enabled) {
            fadeOut(tween(motion.exitMs, easing = motionExitEasing)) +
                scaleOut(targetScale = 0.88f, animationSpec = tween(motion.exitMs, easing = motionExitEasing))
        } else {
            ExitTransition.None
        },
    ) {
        Box(modifier = Modifier.padding(ScrollToTopButtonShadowRoom)) {
            FloatingActionButton(
                onClick = {
                    coroutineScope.launch {
                        if (motion.enabled) {
                            gridState.animateScrollToItem(0)
                        } else {
                            gridState.scrollToItem(0)
                        }
                    }
                },
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier,
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowUp,
                    contentDescription = "回到顶部",
                )
            }
        }
    }
}
