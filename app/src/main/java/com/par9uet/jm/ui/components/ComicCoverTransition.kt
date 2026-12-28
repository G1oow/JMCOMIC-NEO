package com.par9uet.jm.ui.components

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.BoundsTransform
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.par9uet.jm.data.models.Comic
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionEasing

/** 由 AppScreen 在 NavHost 外层提供，供列表与详情登记同一张封面的共享元素。 */
@OptIn(ExperimentalSharedTransitionApi::class)
val LocalSharedTransitionScope = compositionLocalOf<SharedTransitionScope?> { null }

/** 当前路由的 AnimatedVisibilityScope，由 AppScreen 在各目的地里提供。 */
val LocalSharedElementHost = compositionLocalOf<AnimatedVisibilityScope?> { null }

/** 列表点进详情时暂存被点的漫画：详情接口返回前先用它渲染封面，共享元素才飞得过去。 */
object ComicDetailCoverPreview {
    var comic: Comic? = null
}

/**
 * 漫画封面的共享元素：列表封面与详情封面用同一个 key，
 * 时长走 AppMotionPolicy.sharedElementMs；系统关闭动画时瞬切。
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedComicCover(comicId: Int): Modifier {
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalSharedElementHost.current ?: return this
    val motion = LocalAppMotion.current
    val boundsTransform = remember(motion.sharedElementMs) {
        BoundsTransform { _, _ ->
            tween(durationMillis = motion.sharedElementMs, easing = motionEasing)
        }
    }
    return with(sharedScope) {
        this@sharedComicCover.sharedElement(
            sharedContentState = rememberSharedContentState(key = "comicCover-$comicId"),
            animatedVisibilityScope = visibilityScope,
            boundsTransform = boundsTransform,
        )
    }
}
