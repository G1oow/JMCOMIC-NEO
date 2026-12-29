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

/** 共享封面是否暂停跨页动画：返回（pop）过程中为 true，只有进入详情（push）才播放封面飞行。 */
val LocalSharedCoverSuspended = compositionLocalOf { false }

/**
 * 返回（pop）过程中暂停共享封面动画：从详情返回列表时封面不跨页飞行，只跟着详情页一起走。
 *
 * [order] 是当前返回栈里的目的地 id；[from] / [to] 是正在进行的导航过渡的起点与目标。
 * 目标页排在起点页之前（或起点页已经出栈）就是返回；进入详情时目标页排在返回栈更靠后，
 * 照常飞封面。共享元素的 bounds 动画是独立定时补间、不随手势进度走，预览态里放任它
 * 播放还会把封面提前挪到列表位置，看起来像封面卡在详情页上。
 */
internal fun sharedCoverSuspended(
    order: List<String>,
    from: String?,
    to: String?,
): Boolean {
    if (from == null || to == null || from == to) return false
    val toIndex = order.indexOf(to)
    if (toIndex < 0) return false
    val fromIndex = order.indexOf(from)
    return fromIndex < 0 || toIndex < fromIndex
}

/** 列表点进详情时暂存被点的漫画：详情接口返回前先用它渲染封面，共享元素才飞得过去。 */
object ComicDetailCoverPreview {
    var comic: Comic? = null
}

/**
 * 漫画封面的共享元素：列表封面与详情封面用同一个 key，
 * 时长走 AppMotionPolicy.sharedElementMs；系统关闭动画时瞬切。
 *
 * 返回（pop）期间（[LocalSharedCoverSuspended]）不登记共享元素：封面跟着所在页面一起走，
 * 只有前进（push）进详情时才播放跨页飞行。
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun Modifier.sharedComicCover(comicId: Int): Modifier {
    val sharedScope = LocalSharedTransitionScope.current ?: return this
    val visibilityScope = LocalSharedElementHost.current ?: return this
    val motion = LocalAppMotion.current
    val contentState = with(sharedScope) {
        rememberSharedContentState(key = "comicCover-$comicId")
    }
    if (LocalSharedCoverSuspended.current) return this
    val boundsTransform = remember(motion.sharedElementMs) {
        BoundsTransform { _, _ ->
            tween(durationMillis = motion.sharedElementMs, easing = motionEasing)
        }
    }
    return with(sharedScope) {
        this@sharedComicCover.sharedElement(
            sharedContentState = contentState,
            animatedVisibilityScope = visibilityScope,
            boundsTransform = boundsTransform,
        )
    }
}
