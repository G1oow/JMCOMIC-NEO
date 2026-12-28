package com.par9uet.jm.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.par9uet.jm.data.models.COMIC_API_SOURCE_NETWORK
import com.par9uet.jm.data.models.ComicSearchOrderFilter
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.ui.components.Comic
import com.par9uet.jm.ui.components.ComicSkeleton
import com.par9uet.jm.ui.components.CommonScaffold
import com.par9uet.jm.ui.components.ContentPhase
import com.par9uet.jm.ui.components.ContentStateCrossfade
import com.par9uet.jm.ui.components.EmptyState
import com.par9uet.jm.ui.components.ErrorState
import com.par9uet.jm.ui.components.PullRefreshAndLoadMoreGrid
import com.par9uet.jm.ui.components.ScrollToTopButton
import com.par9uet.jm.ui.components.ScrollToTopButtonShadowRoom
import com.par9uet.jm.ui.components.SelectDialog
import com.par9uet.jm.ui.components.SelectOption
import com.par9uet.jm.ui.components.adaptiveComicGridCells
import com.par9uet.jm.ui.components.rememberComicListGridState
import com.par9uet.jm.ui.viewModel.ComicDetailViewModel
import com.par9uet.jm.ui.viewModel.ComicViewModel
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel
import java.time.LocalDate

@Composable
private fun ComicSearchResultSkeleton(
    modifier: Modifier = Modifier,
    columns: GridCells,
) {
    LazyVerticalGrid(
        modifier = modifier.fillMaxSize(),
        columns = columns,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    ) {
        items(12) {
            ComicSkeleton(modifier = Modifier.fillMaxWidth())
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComicSearchResultScreen(
    backToOrigin: Boolean = false,
    comicViewModel: ComicViewModel = koinActivityViewModel(),
    comicDetailViewModel: ComicDetailViewModel = koinActivityViewModel(),
    localSettingManager: LocalSettingManager = getKoin().get(),
) {
    val mainNavController = LocalMainNavController.current
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val comicSearchLazyPagingItems = comicViewModel.searchComicPager.collectAsLazyPagingItems()
    val comicSearchFilterState by comicViewModel.searchComicFilterState.collectAsStateWithLifecycle()
    val searchComicIdState by comicViewModel.searchComicIdState.collectAsStateWithLifecycle()
    val isEmbeddedSearch = localSetting.comicApiSource != COMIC_API_SOURCE_NETWORK
    LaunchedEffect(localSetting.comicApiSource) {
        comicViewModel.normalizeSearchFilterForApiSource(localSetting.comicApiSource)
    }

    fun editRoute(): String {
        val encodedSearchContent = Uri.encode(comicSearchFilterState.searchContent)
        return "comicSearch?searchContent=$encodedSearchContent&mainTag=${comicSearchFilterState.mainTag}"
    }

    fun navigateToSearchEditor() {
        val previousRoute = mainNavController.previousBackStackEntry?.destination?.route.orEmpty()
        val previousIsSearchEditor = previousRoute == "comicSearch" || previousRoute.startsWith("comicSearch?")
        if (previousIsSearchEditor && mainNavController.popBackStack()) return

        mainNavController.popBackStack()
        mainNavController.navigate(editRoute()) {
            launchSingleTop = true
        }
    }

    // 标签/作者入口进入的结果页，返回直接 pop 回来源页，不再落到搜索编辑页
    fun navigateBack() {
        if (backToOrigin) {
            mainNavController.popBackStack()
            return
        }
        navigateToSearchEditor()
    }

    BackHandler {
        navigateBack()
    }

    LaunchedEffect(searchComicIdState) {
        val comicId = searchComicIdState ?: return@LaunchedEffect
        comicDetailViewModel.reset(comicId)
        comicViewModel.consumeSearchComicId()
        mainNavController.navigate("comicDetail/$comicId") {
            launchSingleTop = true
        }
    }

    val refreshState = comicSearchLazyPagingItems.loadState.refresh
    val isLoading = refreshState is LoadState.Loading
    val refreshError = refreshState as? LoadState.Error
    val gridState = rememberComicListGridState(comicSearchFilterState)
    val gridColumns = adaptiveComicGridCells(localSetting.searchGridColumns)

    CommonScaffold(
        title = "搜索结果",
        onNavigateBack = { navigateBack() },
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            SearchResultSummaryCard(
                query = comicSearchFilterState.searchContent,
                order = comicSearchFilterState.order,
                loadedCount = comicSearchLazyPagingItems.itemCount,
                onEdit = { navigateToSearchEditor() },
            )
            OrderFilterRow(
                currentOrder = comicSearchFilterState.order,
                showOldest = isEmbeddedSearch,
                onOrderChange = { comicViewModel.changeSearchComicOrderFilter(it) },
            )
            if (isEmbeddedSearch) {
                SearchDateFilterRow(
                    year = comicSearchFilterState.year,
                    month = comicSearchFilterState.month,
                    onYearChange = { comicViewModel.changeSearchYearFilter(it) },
                    onMonthChange = { comicViewModel.changeSearchMonthFilter(it) },
                )
            }
            if (isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                )
            }
            val phase = when {
                comicSearchLazyPagingItems.itemCount > 0 -> ContentPhase.Content
                isLoading -> ContentPhase.Loading
                refreshError != null -> ContentPhase.Error
                else -> ContentPhase.Empty
            }
            ContentStateCrossfade(
                state = phase,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
            ) { current ->
                when (current) {
                    ContentPhase.Loading -> {
                        ComicSearchResultSkeleton(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(top = 12.dp),
                            columns = gridColumns,
                        )
                    }

                    ContentPhase.Error -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            ErrorState(
                                message = refreshError?.error?.message ?: "请检查网络后重试",
                                onRetry = { comicSearchLazyPagingItems.retry() },
                            )
                        }
                    }

                    ContentPhase.Empty -> {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            EmptyState(
                                icon = Icons.Rounded.Search,
                                title = "没有找到相关作品",
                                description = "可以修改关键词、排序或排除标签后重试",
                                actionLabel = "修改搜索",
                                onAction = { navigateToSearchEditor() },
                            )
                        }
                    }

                    ContentPhase.Content -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            PullRefreshAndLoadMoreGrid(
                                modifier = Modifier.fillMaxSize(),
                                gridState = gridState,
                                lazyPagingItems = comicSearchLazyPagingItems,
                                key = { it.id },
                                columns = gridColumns,
                                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Top),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                            ) {
                                Comic(it)
                            }
                            ScrollToTopButton(
                                gridState = gridState,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    // 组件内部已为阴影预留余量，这里扣掉，视觉边距不变
                                    .padding(
                                        start = 16.dp,
                                        end = 16.dp - ScrollToTopButtonShadowRoom,
                                        top = 16.dp,
                                        bottom = 16.dp - ScrollToTopButtonShadowRoom,
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchResultSummaryCard(
    query: String,
    order: ComicSearchOrderFilter,
    loadedCount: Int,
    onEdit: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, top = 14.dp, end = 8.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = query.ifBlank { "全部漫画" },
                        modifier = Modifier.clickable(onClick = onEdit),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "已加载 $loadedCount 部 · 当前排序：${order.label}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                TextButton(onClick = onEdit) {
                    Text("修改")
                }
            }
        }
    }
}

@Composable
private fun SearchResultMessageCard(
    title: String,
    message: String,
    action: () -> Unit,
    actionLabel: String = "重试",
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Button(onClick = action) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun OrderFilterRow(
    currentOrder: ComicSearchOrderFilter,
    showOldest: Boolean,
    onOrderChange: (ComicSearchOrderFilter) -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "排序",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ComicSearchOrderFilter.entries
                .filter { showOldest || it != ComicSearchOrderFilter.OLDEST }
                .forEach { item ->
                    FilterChip(
                        selected = item == currentOrder,
                        onClick = { onOrderChange(item) },
                        label = { Text(item.label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    )
                }
        }
    }
}

@Composable
private fun SearchDateFilterRow(
    year: Int?,
    month: Int?,
    onYearChange: (Int?) -> Unit,
    onMonthChange: (Int?) -> Unit,
) {
    var showYearDialog by remember { mutableStateOf(false) }
    var showMonthDialog by remember { mutableStateOf(false) }
    val currentYear = remember { LocalDate.now().year }
    val yearOptions = remember(currentYear) {
        listOf(SelectOption("全部", "")) +
            (currentYear downTo 1990).map { SelectOption("$it 年", it.toString()) }
    }
    val monthOptions = remember {
        listOf(SelectOption("全部", "")) + (1..12).map { SelectOption("$it 月", it.toString()) }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "时间",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            FilterChip(
                selected = year != null,
                onClick = { showYearDialog = true },
                label = {
                    Text(
                        year?.let { "$it 年" } ?: "全部年份",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
            FilterChip(
                selected = month != null,
                onClick = { showMonthDialog = true },
                label = {
                    Text(
                        month?.let { "$it 月" } ?: "全部月份",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
    }
    if (showYearDialog) {
        SelectDialog(
            title = "选择年份",
            value = year?.toString().orEmpty(),
            selectOptionList = yearOptions,
            onSelect = { value ->
                onYearChange(value.toIntOrNull())
                showYearDialog = false
            },
            onDismissRequest = { showYearDialog = false },
        )
    }
    if (showMonthDialog) {
        SelectDialog(
            title = "选择月份",
            value = month?.toString().orEmpty(),
            selectOptionList = monthOptions,
            onSelect = { value ->
                onMonthChange(value.toIntOrNull())
                showMonthDialog = false
            },
            onDismissRequest = { showMonthDialog = false },
        )
    }
}
