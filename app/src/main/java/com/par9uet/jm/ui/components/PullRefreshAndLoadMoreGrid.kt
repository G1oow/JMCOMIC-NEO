package com.par9uet.jm.ui.components

import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionEasing
import com.par9uet.jm.ui.theme.motionExitEasing
import com.par9uet.jm.ui.theme.revealComicPage

/** Persist scroll across navigation; reset only when the query / filter key changes. */
@Composable
fun rememberComicListGridState(queryKey: Any = Unit): LazyGridState =
    rememberSaveable(queryKey, saver = LazyGridState.Saver) { LazyGridState() }

/**
 * 无缝滚动列表：滑到接近末尾时由 Paging 自动拉下一批，页脚展示追加中的加载 / 失败重试 / 到底提示。
 */
@Composable
fun <T : Any> PullRefreshAndLoadMoreGrid(
    modifier: Modifier = Modifier,
    gridState: LazyGridState = rememberLazyGridState(),
    lazyPagingItems: LazyPagingItems<T>,
    key: ((item: T) -> Any),
    columns: GridCells,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(10.dp, Alignment.Top),
    horizontalArrangement: Arrangement.HorizontalOrVertical = Arrangement.spacedBy(10.dp),
    contentPadding: PaddingValues = PaddingValues(10.dp),
    header: (@Composable () -> Unit)? = null,
    itemVisible: (item: T) -> Boolean = { true },
    enablePullRefresh: Boolean = true,
    emptyText: String = "当前条件没有漫画",
    emptyDescription: String? = null,
    emptyActionLabel: String? = null,
    onEmptyAction: (() -> Unit)? = null,
    onRefresh: (() -> Unit)? = null,
    indexedItemContent: (@Composable (index: Int, item: T) -> Unit)? = null,
    itemContent: @Composable ((item: T) -> Unit),
) {
    val isRefreshing = lazyPagingItems.loadState.refresh is LoadState.Loading
    val motion = LocalAppMotion.current
    val itemsContent: @Composable () -> Unit = {
        LazyVerticalGrid(
            modifier = Modifier.fillMaxSize(),
            state = gridState,
            columns = columns,
            verticalArrangement = verticalArrangement,
            horizontalArrangement = horizontalArrangement,
            contentPadding = contentPadding
        ) {
            header?.let { headerContent ->
                item(span = { GridItemSpan(maxLineSpan) }) { headerContent() }
            }
            if (lazyPagingItems.itemCount == 0 && !isRefreshing) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    val error = lazyPagingItems.loadState.refresh as? LoadState.Error
                    if (error != null) {
                        ErrorState(
                            message = error.error.message ?: "加载失败，请重试",
                            onRetry = { lazyPagingItems.retry() },
                        )
                    } else {
                        EmptyState(
                            icon = Icons.Rounded.Search,
                            title = emptyText,
                            description = emptyDescription,
                            actionLabel = emptyActionLabel,
                            onAction = onEmptyAction,
                        )
                    }
                }
            }
            items(
                lazyPagingItems.itemCount,
                key = lazyPagingItems.itemKey { key(it) },
            ) { index ->
                val item = lazyPagingItems[index]
                if (item != null && itemVisible(item)) {
                    // 新项淡入、离场淡出；不动 placement，避免分页追加时加一层重排动画抢资源
                    val itemModifier = if (motion.enabled) {
                        Modifier.animateItem(
                            fadeInSpec = tween(durationMillis = motion.enterMs, easing = motionEasing),
                            fadeOutSpec = tween(durationMillis = motion.exitMs, easing = motionExitEasing),
                            placementSpec = null,
                        )
                    } else {
                        Modifier
                    }
                    Box(modifier = itemModifier) {
                        if (indexedItemContent != null) {
                            indexedItemContent(index, item)
                        } else {
                            itemContent(item)
                        }
                    }
                }
            }
            when (val appendState = lazyPagingItems.loadState.append) {
                is LoadState.Loading -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LoadMore(isLoading = true, hasMore = true)
                    }
                }

                is LoadState.Error -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LoadMore(
                            isLoading = false,
                            hasMore = true,
                            errorMessage = appendState.error.message ?: "加载失败",
                            onRetry = { lazyPagingItems.retry() },
                        )
                    }
                }

                is LoadState.NotLoading -> {
                    if (appendState.endOfPaginationReached && lazyPagingItems.itemCount > 0) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            LoadMore(isLoading = false, hasMore = false)
                        }
                    }
                }
            }
        }
    }
    val gridContent: @Composable () -> Unit = {
        val firstKey = if (lazyPagingItems.itemCount > 0) lazyPagingItems.peek(0)?.let(key) else null
        val reveal = Modifier.revealComicPage(
            contentKey = firstKey,
            ready = firstKey != null && !isRefreshing,
        )
        Box(modifier = Modifier.fillMaxSize().then(reveal)) { itemsContent() }
    }
    if (enablePullRefresh) {
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                if (onRefresh != null) onRefresh() else lazyPagingItems.refresh()
            },
            modifier = modifier
        ) {
            gridContent()
        }
    } else {
        Box(modifier = modifier) {
            gridContent()
        }
    }
}
