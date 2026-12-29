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

/**
 * 当前导航过渡是否为返回（pop）：返回期间不登记共享封面，封面留在各自页面内，
 * 只有前进（push）进详情时才播放跨页飞行。
 */
val LocalSharedCoverReturning = compositionLocalOf { false }

/**
 * 判断当前导航过渡是否为返回（pop）。
 *
 * [order] 是当前返回栈里的目的地 id；[from] / [to] 是正在进行的导航过渡的起点与目标。
 * 目标页排在起点页之前（或起点页已经出栈）就是返回：预测性返回预览期间返回栈尚未出栈，
 * 返回提交后起点页已出栈，两种情况都返回 true；取消后 from == to 回到 false。
 */
internal fun sharedCoverReturning(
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
 * 漫画封面的共享元素：列表封面与详情封面用同一个 key。
 * 前进进详情走 sharedElementMs + motionEasing；返回（含预测性返回预览、取消、提交）
 * 期间不登记共享元素，封面跟着所在页面走，不再从详情页飞回列表。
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
    if (LocalSharedCoverReturning.current) return this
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
