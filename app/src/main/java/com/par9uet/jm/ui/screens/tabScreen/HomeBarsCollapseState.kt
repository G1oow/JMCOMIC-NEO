package com.par9uet.jm.ui.screens.tabScreen

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 首页顶栏/底栏的收缩状态：首页滚动驱动，顶栏与 Tab 壳层底栏共用同一份，
 * 避免两边各算一遍阈值。滚动位移按方向累计，跨过阈值才切换形态。
 */
@Stable
class HomeBarsCollapseState {
    var collapsed by mutableStateOf(false)
        private set

    private var accumulatedPx = 0f

    /** 累计同一方向的滚动位移；返回本次调用是否切换了形态。 */
    fun onScrollDelta(deltaPx: Float, thresholdPx: Float): Boolean {
        if (deltaPx == 0f || thresholdPx <= 0f) return false
        if (accumulatedPx != 0f && (accumulatedPx > 0f) != (deltaPx > 0f)) {
            accumulatedPx = 0f
        }
        accumulatedPx += deltaPx
        return when {
            !collapsed && accumulatedPx >= thresholdPx -> {
                collapsed = true
                accumulatedPx = 0f
                true
            }
            collapsed && accumulatedPx <= -thresholdPx -> {
                collapsed = false
                accumulatedPx = 0f
                true
            }
            else -> false
        }
    }
    /** Compose onPostScroll 的 consumed.y 在手指下滑（往回滚）时为正，这里换算成「向下浏览为正」。 */
    fun onNestedPostScroll(consumedY: Float, thresholdPx: Float): Boolean =
        onScrollDelta(-consumedY, thresholdPx)

    /** 按当前滚动位置直接设定形态（切回首页或重建时同步）。 */
    fun syncFromScrollPosition(scrolledBeyondThreshold: Boolean) {
        accumulatedPx = 0f
        collapsed = scrolledBeyondThreshold
    }

    /** 回到列表顶部时无条件展开。 */
    fun expand() {
        accumulatedPx = 0f
        if (collapsed) collapsed = false
    }
}

/** 由 TabScreen 提供；独立使用 HomeScreen 时为 null，不启用收缩联动。 */
val LocalHomeBarsCollapseState = staticCompositionLocalOf<HomeBarsCollapseState?> { null }
