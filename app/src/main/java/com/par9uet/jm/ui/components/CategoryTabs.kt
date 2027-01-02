package com.par9uet.jm.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.snap
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionStandardEasing
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first

/** 分类数量不超过该值时等分排布，保证每个分类名完整可见，不被边缘裁掉。 */
private const val EVEN_TAB_MAX_COUNT = 5

private const val TAB_HEIGHT_DP = 46
private const val TAB_INDICATOR_WIDTH_DP = 18
private const val TAB_INDICATOR_HEIGHT_DP = 3
private const val TAB_INDICATOR_BOTTOM_GAP_DP = 6

@Composable
fun CategoryTabs(
    items: List<Pair<String, String>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    onSort: (() -> Unit)? = null,
    /** 外部传入连续分页位置（如 Pager 的 currentPage + currentPageOffsetFraction）时，下划线按位置实时插值 */
    positionProvider: (() -> Float)? = null,
) {
    val motion = LocalAppMotion.current
    val density = LocalDensity.current
    val indicatorWidthPx = with(density) { TAB_INDICATOR_WIDTH_DP.dp.toPx() }
    val indicatorTopPx = with(density) {
        (TAB_HEIGHT_DP - TAB_INDICATOR_BOTTOM_GAP_DP - TAB_INDICATOR_HEIGHT_DP).dp.toPx()
    }
    // 分类项在根坐标系里的水平中心：选中项换人时用来把指示器滑过去，手动滚动分类栏时跟手
    val tabCenterInRoot = remember { mutableStateMapOf<String, Float>() }
    var containerLeftInRoot by remember { mutableFloatStateOf(0f) }
    var containerWidthPx by remember { mutableFloatStateOf(0f) }
    val currentItems by rememberUpdatedState(items)
    val currentIndex by rememberUpdatedState(selectedIndex)

    val indicatorCenter = remember { Animatable(0f) }
    var indicatorVisible by remember { mutableStateOf(false) }
    var shownIndex by remember { mutableStateOf(selectedIndex) }

    val currentPositionProvider by rememberUpdatedState(positionProvider)

    // 内容区横滑或点击切换分类后，把选中项滚入分类栏可见范围；不超过 EVEN_TAB_MAX_COUNT 时等分布局无需滚动
    LaunchedEffect(selectedIndex) {
        val items = currentItems
        if (items.size <= EVEN_TAB_MAX_COUNT) return@LaunchedEffect
        val id = items.getOrNull(selectedIndex)?.first ?: return@LaunchedEffect
        // 坐标与容器宽度首帧布局后才会上报，等待一次
        val centerInRoot = snapshotFlow {
            if (containerWidthPx > 0f) tabCenterInRoot[id] else null
        }.filterNotNull().first()
        val target = (scrollState.value + centerInRoot - containerLeftInRoot - containerWidthPx / 2f)
            .roundToInt()
            .coerceIn(0, scrollState.maxValue)
        if (target == scrollState.value) return@LaunchedEffect
        if (motion.enabled) {
            scrollState.animateScrollTo(
                value = target,
                animationSpec = tween(
                    durationMillis = motion.expandCollapseMs,
                    easing = motionStandardEasing,
                ),
            )
        } else {
            scrollState.scrollTo(target)
        }
    }

    LaunchedEffect(motion.enabled) {
        if (currentPositionProvider != null) return@LaunchedEffect
        snapshotFlow {
            val id = currentItems.getOrNull(currentIndex)?.first
            if (id == null) null else tabCenterInRoot[id]
        }.collect { centerInRoot ->
            if (centerInRoot == null) {
                indicatorVisible = false
                shownIndex = currentIndex
                return@collect
            }
            val target = centerInRoot - containerLeftInRoot
            // 只有选中项真的换人才滑动；滚动、布局变化等直接落位，避免拖尾
            val animate = motion.enabled && indicatorVisible && shownIndex != currentIndex
            if (animate) {
                indicatorCenter.animateTo(
                    targetValue = target,
                    animationSpec = tween(
                        durationMillis = motion.expandCollapseMs,
                        easing = motionStandardEasing,
                    ),
                )
            } else {
                indicatorCenter.snapTo(target)
            }
            indicatorVisible = true
            shownIndex = currentIndex
        }
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .onGloballyPositioned {
                    containerLeftInRoot = it.positionInRoot().x
                    containerWidthPx = it.size.width.toFloat()
                },
        ) {
            if (items.size <= EVEN_TAB_MAX_COUNT) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, (id, title) ->
                        androidx.compose.runtime.key(id) {
                            CategoryTabItem(
                                modifier = Modifier
                                    .weight(1f)
                                    .reportTabCenter(id, tabCenterInRoot),
                                title = title,
                                selected = selectedIndex == index,
                                scrollState = scrollState,
                                onClick = { onSelect(index) },
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(scrollState)
                        .padding(start = 16.dp, end = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items.forEachIndexed { index, (id, title) ->
                        androidx.compose.runtime.key(id) {
                            CategoryTabItem(
                                modifier = Modifier.reportTabCenter(id, tabCenterInRoot),
                                title = title,
                                selected = selectedIndex == index,
                                scrollState = scrollState,
                                onClick = { onSelect(index) },
                            )
                        }
                    }
                }
            }
            if (positionProvider != null || indicatorVisible) {
                // 只读图层位移与透明度：跟手插值与 Animatable 都不在拖动帧触发重组
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .graphicsLayer {
                            val provider = currentPositionProvider
                            if (provider != null) {
                                val last = (currentItems.size - 1).coerceAtLeast(0)
                                val pos = provider().coerceIn(0f, last.toFloat())
                                val i0 = pos.toInt().coerceIn(0, last)
                                val i1 = (i0 + 1).coerceAtMost(last)
                                val c0 = currentItems.getOrNull(i0)?.let { tabCenterInRoot[it.first] }
                                val c1 = currentItems.getOrNull(i1)?.let { tabCenterInRoot[it.first] }
                                val center: Float? = when {
                                    c0 != null && c1 != null -> c0 + (c1 - c0) * (pos - i0)
                                    c0 != null -> c0
                                    else -> c1
                                }
                                if (center == null) {
                                    alpha = 0f
                                } else {
                                    alpha = 1f
                                    translationX = center - containerLeftInRoot - indicatorWidthPx / 2f
                                    translationY = indicatorTopPx
                                }
                            } else {
                                alpha = 1f
                                translationX = indicatorCenter.value - indicatorWidthPx / 2f
                                translationY = indicatorTopPx
                            }
                        }
                        .width(TAB_INDICATOR_WIDTH_DP.dp)
                        .height(TAB_INDICATOR_HEIGHT_DP.dp)
                        .background(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(2.dp),
                        ),
                )
            }
        }
        if (onSort != null) {
            IconButton(
                onClick = onSort,
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.SwapVert,
                    contentDescription = "分类排序",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** 上报分类项在根坐标系里的中心位置，供滑动指示器对齐。 */
private fun Modifier.reportTabCenter(id: String, centers: MutableMap<String, Float>): Modifier =
    onGloballyPositioned { coordinates ->
        val center = coordinates.positionInRoot().x + coordinates.size.width / 2f
        if (centers[id] != center) centers[id] = center
    }

@Composable
private fun CategoryTabItem(
    title: String,
    selected: Boolean,
    scrollState: ScrollState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = LocalAppMotion.current
    val currentOnClick by rememberUpdatedState(onClick)
    val textColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = if (motion.enabled) {
            tween(durationMillis = motion.expandCollapseMs, easing = motionStandardEasing)
        } else {
            snap()
        },
        label = "categoryTabTextColor",
    )
    Box(
        modifier = modifier
            .height(TAB_HEIGHT_DP.dp)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    val scrollAtDown = scrollState.value
                    do {
                        val event = awaitPointerEvent()
                    } while (event.changes.any { it.pressed })
                    val scrollDelta = abs(scrollState.value - scrollAtDown)
                    if (scrollDelta < 2) currentOnClick()
                }
            }
            .semantics {
                role = Role.Tab
                this.selected = selected
                onClick(label = title) {
                    currentOnClick()
                    true
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = title,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            color = textColor,
            fontWeight = if (selected) FontWeight.W700 else FontWeight.W500,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )
    }
}
