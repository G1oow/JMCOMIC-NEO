package com.par9uet.jm.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.par9uet.jm.data.models.ComicRankCategory
import com.par9uet.jm.data.models.ComicRankPeriod
import com.par9uet.jm.ui.components.CommonScaffold
import com.par9uet.jm.ui.components.ContentPhase
import com.par9uet.jm.ui.components.ContentStateCrossfade
import com.par9uet.jm.ui.components.ErrorState
import com.par9uet.jm.ui.components.PullRefreshAndLoadMoreGrid
import com.par9uet.jm.ui.components.cards.RankRow
import com.par9uet.jm.ui.components.comicSearchEditorRoute
import com.par9uet.jm.ui.components.comicSearchResultRoute
import com.par9uet.jm.ui.components.rememberComicListGridState
import com.par9uet.jm.ui.theme.AppSpacing
import com.par9uet.jm.ui.viewModel.ComicViewModel
import com.par9uet.jm.utils.shimmer
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel

@Composable
private fun RankingSkeleton(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        repeat(6) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(22.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .shimmer()
                )
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(61.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .shimmer()
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.75f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmer()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.45f)
                            .height(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .shimmer()
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComicRankingScreen(
    targetType: String,
    targetValue: String,
    periodValue: String,
    comicViewModel: ComicViewModel = koinActivityViewModel(),
    localSettingManager: com.par9uet.jm.store.LocalSettingManager = getKoin().get(),
) {
    val mainNavController = LocalMainNavController.current
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val category = if (targetType == CATEGORY_TARGET) {
        ComicRankCategory.fromApiValue(targetValue)
    } else {
        null
    }
    val tagName = if (category == null) targetValue else ""
    val title = category?.label ?: targetValue
    val period = ComicRankPeriod.fromRouteValue(periodValue)
    val pagingItems = comicViewModel.comicRankingPager.collectAsLazyPagingItems()
    val gridState = rememberComicListGridState(Triple(targetType, targetValue, period))

    LaunchedEffect(targetType, targetValue, period) {
        comicViewModel.setComicRankingFilter(
            tagName = tagName,
            category = category,
            period = period,
        )
    }

    fun selectPeriod(nextPeriod: ComicRankPeriod) {
        if (nextPeriod == period) return
        comicViewModel.setComicRankingFilter(
            tagName = tagName,
            category = category,
            period = nextPeriod,
        )
        val currentDestinationId = mainNavController.currentDestination?.id
        mainNavController.navigate(
            "comicRanking/$targetType/${android.net.Uri.encode(targetValue)}?period=${nextPeriod.routeValue}"
        ) {
            if (currentDestinationId != null) {
                popUpTo(currentDestinationId) { inclusive = true }
            }
            launchSingleTop = true
        }
    }

    val isLoading = pagingItems.loadState.refresh is LoadState.Loading
    val refreshError = pagingItems.loadState.refresh as? LoadState.Error

    CommonScaffold(
        title = "$title 排行",
        onNavigateBack = { mainNavController.popBackStack() },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = if (category != null) "JM 分类 · $title" else "JM 标签 · $title",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "只显示当前${if (category != null) "分类" else "标签"}范围内的阅读热度排行",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    TextButton(
                        onClick = {
                            // 先压入搜索编辑页再进结果页：返回时直接 pop 回编辑页，
                            // 与预测性返回预览的落点一致，不再靠 BackHandler 拦截后跳转
                            mainNavController.navigate(comicSearchEditorRoute(title))
                            mainNavController.navigate(comicSearchResultRoute(title))
                        }
                    ) {
                        Text("普通搜索", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ComicRankPeriod.entries.forEach { option ->
                    FilterChip(
                        selected = period == option,
                        onClick = { selectPeriod(option) },
                        label = { Text(option.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                    )
                }
            }

            if (isLoading && pagingItems.itemCount > 0) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp)
                )
            }

            val phase = when {
                isLoading && pagingItems.itemCount == 0 -> ContentPhase.Loading
                refreshError != null && pagingItems.itemCount == 0 -> ContentPhase.Error
                else -> ContentPhase.Content
            }
            ContentStateCrossfade(
                state = phase,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { current ->
                when (current) {
                    ContentPhase.Loading -> {
                        RankingSkeleton(modifier = Modifier.fillMaxSize())
                    }

                    ContentPhase.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            ErrorState(
                                message = refreshError?.error?.message ?: "排行加载失败",
                                onRetry = { pagingItems.retry() },
                            )
                        }
                    }

                    // 空结果由网格内的 EmptyState 负责，这里与内容同一分支
                    ContentPhase.Empty, ContentPhase.Content -> {
                        PullRefreshAndLoadMoreGrid(
                            modifier = Modifier.fillMaxSize(),
                            gridState = gridState,
                            lazyPagingItems = pagingItems,
                            key = { it.id },
                            columns = GridCells.Fixed(1),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(0.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            emptyText = "当前条件下暂无排行数据",
                            indexedItemContent = { index, comic ->
                                RankRow(rank = index + 1, comic = comic)
                            },
                            itemContent = {},
                        )
                    }
                }
            }
        }
    }
}

private const val CATEGORY_TARGET = "category"
