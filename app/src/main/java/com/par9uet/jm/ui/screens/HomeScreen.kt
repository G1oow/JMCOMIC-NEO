package com.par9uet.jm.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.compose.collectAsLazyPagingItems
import coil.ImageLoader
import com.par9uet.jm.cache.comicCoverCacheKey
import com.par9uet.jm.data.models.Comic
import com.par9uet.jm.data.models.HomeComicSwiperItem
import com.par9uet.jm.network.ComicCoverUrlResolver
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.store.RemoteSettingManager
import com.par9uet.jm.store.UserManager
import com.par9uet.jm.ui.components.AppSearchField
import com.par9uet.jm.ui.components.CategoryTabs
import com.par9uet.jm.ui.components.Comic as ComicCard
import com.par9uet.jm.ui.components.ComicGridSkeleton
import com.par9uet.jm.ui.components.ComicSkeleton
import com.par9uet.jm.ui.components.EmptyState
import com.par9uet.jm.ui.components.ErrorState
import com.par9uet.jm.ui.components.FallbackAsyncImage
import com.par9uet.jm.ui.components.HomeCategorySortDialog
import com.par9uet.jm.ui.components.LoadMore
import com.par9uet.jm.ui.components.ScrollToTopButton
import com.par9uet.jm.ui.components.SectionHeader
import com.par9uet.jm.ui.components.TabSkeleton
import com.par9uet.jm.ui.components.adaptiveComicGridCells
import com.par9uet.jm.ui.screens.tabScreen.LocalTabBottomContentPadding
import com.par9uet.jm.ui.theme.AppRadius
import com.par9uet.jm.ui.theme.AppSpacing
import com.par9uet.jm.ui.theme.revealComicPage
import com.par9uet.jm.ui.viewModel.ComicDetailViewModel
import com.par9uet.jm.ui.viewModel.ComicViewModel
import com.par9uet.jm.ui.viewModel.UserViewModel
import com.par9uet.jm.utils.filterBlockedTags
import com.par9uet.jm.utils.orderHomeCategories
import com.par9uet.jm.utils.shimmer
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel
import kotlin.math.abs

private const val TEXT_DISCOVER = "发现"
private const val TEXT_FEATURED = "本周精选"
private const val TEXT_SEARCH_HINT = "搜索作品、作者或标签"
private const val TEXT_EXTRACT = "提取码"
private const val TEXT_DOWNLOAD = "下载中心"
private const val TEXT_SIGN = "签到"
private const val HOME_LOAD_MORE_DISTANCE = 8
private const val HOME_WEEK_RAIL_LIMIT = 8
private const val HOME_FEATURED_AFTER = 6

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeSkeleton() {
    val fakeTabSize = 5
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(start = AppSpacing.lg, end = AppSpacing.lg, top = 4.dp, bottom = AppSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(26.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .shimmer()
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .shimmer()
            )
            Spacer(Modifier.width(16.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .shimmer()
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(AppRadius.search))
                .shimmer()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            for (index in 0 until fakeTabSize) {
                key(index) { TabSkeleton(index) }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(20.dp))
                .shimmer()
        )
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            maxItemsInEachRow = 3,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Top)
        ) {
            for (i in 0 until 9) {
                key(i) { ComicSkeleton(modifier = Modifier.weight(1f)) }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    comicViewModel: ComicViewModel = koinActivityViewModel(),
    userViewModel: UserViewModel = koinActivityViewModel(),
    comicDetailViewModel: ComicDetailViewModel = koinActivityViewModel(),
    userManager: UserManager = getKoin().get(),
    localSettingManager: LocalSettingManager = getKoin().get(),
    remoteSettingManager: RemoteSettingManager = getKoin().get(),
) {
    val mainNavController = LocalMainNavController.current
    val homeComicState by comicViewModel.homeComicState.collectAsState()
    val weekDataState by comicViewModel.weekDataState.collectAsState()
    val isLogin by userManager.isLoginState.collectAsState(false)
    val blockedTagFilterState by comicViewModel.blockedTagFilterState.collectAsState()
    val localSetting by localSettingManager.localSettingState.collectAsState()
    val remoteSetting by remoteSettingManager.remoteSettingState.collectAsState()
    val context = LocalContext.current
    val imageLoader: ImageLoader = getKoin().get()
    val weekPagingItems = comicViewModel.weekComicPager.collectAsLazyPagingItems()
    val onSearch = { mainNavController.navigate("comicSearch") }
    val onDownload = { mainNavController.navigate("download") }
    val onRecommend = { mainNavController.navigate("comicRecommend") }
    val onExtract = { mainNavController.navigate("extractCode") }
    val onSign = {
        if (isLogin) {
            mainNavController.navigate("sign")
        } else {
            mainNavController.navigate("login")
        }
    }

    LaunchedEffect(localSetting.comicApiSource) {
        comicViewModel.getHomeComic(forceRefresh = false)
    }
    LaunchedEffect(Unit) {
        if (weekDataState.data == null && !weekDataState.isLoading) {
            comicViewModel.getWeekData()
        }
    }

    LaunchedEffect(isLogin, localSetting.comicApiSource) {
        if (isLogin) {
            userViewModel.preloadFavorites(
                context, imageLoader,
                homeReady = comicViewModel.homeComicState.map { it.list.isNotEmpty() || !it.isLoading },
            )
        }
    }

    if (homeComicState.list.isEmpty() && homeComicState.isLoading) {
        HomeSkeleton()
        return
    }

    val categories = remember(homeComicState.list, localSetting.homeCategoryOrder) {
        orderHomeCategories(homeComicState.list, localSetting.homeCategoryOrder)
    }
    var selectedCategoryId by rememberSaveable(
        localSetting.comicApiSource,
        localSetting.api,
    ) { mutableStateOf<String?>(null) }
    var showCategorySort by rememberSaveable(
        localSetting.comicApiSource,
        localSetting.api,
    ) { mutableStateOf(false) }
    val selectedTabIndex = categories.indexOfFirst { it.id == selectedCategoryId }
        .coerceAtLeast(0)
    val currentPageData = categories.getOrNull(selectedTabIndex)
    val gridState = rememberLazyGridState()
    val onTabClick: (index: Int) -> Unit = {
        val targetIndex = it.coerceIn(0, (categories.size - 1).coerceAtLeast(0))
        if (targetIndex != selectedTabIndex) {
            selectedCategoryId = categories.getOrNull(targetIndex)?.id
        }
    }

    if (showCategorySort) {
        HomeCategorySortDialog(
            categories = homeComicState.list,
            order = localSetting.homeCategoryOrder,
            onSave = { order ->
                selectedCategoryId = currentPageData?.id
                localSettingManager.updateHomeCategoryOrder(order)
                showCategorySort = false
            },
            onDismiss = { showCategorySort = false },
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val allExcludedTags = localSetting.blockedTagList
        val comicList = remember(currentPageData, allExcludedTags) {
            (currentPageData?.list ?: listOf()).filterBlockedTags(allExcludedTags)
        }
        val chipsScrollState = rememberScrollState()
        val visibleComics = remember(comicList, blockedTagFilterState, allExcludedTags) {
            if (allExcludedTags.isEmpty()) {
                comicList
            } else {
                comicList.filter { comic -> comic.id in blockedTagFilterState.allowedIds }
            }
        }
        val resolvingBlocked = allExcludedTags.isNotEmpty() && comicList.any { comic ->
            comic.id !in blockedTagFilterState.allowedIds && comic.id !in blockedTagFilterState.blockedIds
        }
        LaunchedEffect(comicList.map { it.id }, allExcludedTags) {
            comicViewModel.resolveBlockedTags(comicList)
        }
        val categoryId = currentPageData?.id
        val loadingMore = categoryId != null && homeComicState.loadingMoreCategoryId == categoryId
        val loadMoreErrorMsg = if (categoryId != null && homeComicState.loadMoreErrorCategoryId == categoryId) {
            homeComicState.loadMoreErrorMsg?.ifBlank { "加载更多失败" } ?: "加载更多失败"
        } else {
            null
        }
        val hasMorePages = currentPageData?.nextPage != null
        LaunchedEffect(categoryId, homeComicState.loadingMoreCategoryId) {
            val activeCategoryId = categoryId ?: return@LaunchedEffect
            snapshotFlow {
                val info = gridState.layoutInfo
                val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
                lastVisible to info.totalItemsCount
            }.distinctUntilChanged().collect { (lastVisible, totalCount) ->
                if (lastVisible >= 0 && totalCount > 0 && lastVisible >= totalCount - HOME_LOAD_MORE_DISTANCE) {
                    comicViewModel.loadMoreHomeComic(activeCategoryId)
                }
            }
        }
        val bottomClearance = LocalTabBottomContentPadding.current
        val featuredComic = visibleComics.firstOrNull()
        val remainingComics = if (featuredComic != null) visibleComics.drop(1) else visibleComics
        val firstPosters = remainingComics.take(HOME_FEATURED_AFTER)
        val restPosters = remainingComics.drop(HOME_FEATURED_AFTER)
        val weekComics: List<Comic> = if (weekDataState.isError) {
            emptyList()
        } else {
            weekPagingItems.itemSnapshotList.filterNotNull().take(HOME_WEEK_RAIL_LIMIT)
        }
        val pageBackground = MaterialTheme.colorScheme.background

        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = homeComicState.isLoading,
            onRefresh = {
                comicViewModel.getHomeComic()
                if (weekDataState.data == null) comicViewModel.getWeekData()
            }
        ) {
            LazyVerticalGrid(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .revealComicPage(
                        contentKey = selectedTabIndex to currentPageData?.id,
                        ready = visibleComics.isNotEmpty(),
                    )
                    .pointerInput(selectedTabIndex, categories.map { it.id }) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val chipsScrollAtDown = chipsScrollState.value
                            var totalX = 0f
                            var totalY = 0f
                            do {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                if (change == null) break
                                totalX += change.position.x - change.previousPosition.x
                                totalY += change.position.y - change.previousPosition.y
                            } while (event.changes.any { it.pressed })

                            val chipsScrolled = abs(chipsScrollState.value - chipsScrollAtDown) >= 2
                            if (!chipsScrolled &&
                                abs(totalX) > 72.dp.toPx() &&
                                abs(totalX) > abs(totalY) * 1.2f
                            ) {
                                if (totalX < 0) {
                                    onTabClick(selectedTabIndex + 1)
                                } else {
                                    onTabClick(selectedTabIndex - 1)
                                }
                            }
                        }
                    },
                state = gridState,
                columns = adaptiveComicGridCells(localSetting.homeGridColumns),
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Top),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(
                    start = AppSpacing.lg,
                    end = AppSpacing.lg,
                    top = 4.dp,
                    bottom = AppSpacing.lg + bottomClearance,
                )
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    HomeTopBar(
                        onSign = onSign,
                        onDownload = onDownload,
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    AppSearchField(
                        placeholder = TEXT_SEARCH_HINT,
                        onClick = onSearch,
                        trailing = {
                            Surface(
                                onClick = onExtract,
                                modifier = Modifier.height(46.dp),
                                shape = RoundedCornerShape(AppRadius.search),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 13.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = TEXT_EXTRACT,
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    )
                }
                stickyHeader {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(pageBackground)
                    ) {
                        Box(
                            modifier = Modifier
                                .requiredWidth(screenWidth)
                                .align(Alignment.Center)
                                .background(pageBackground)
                        ) {
                            CategoryTabs(
                                items = categories.map { it.id to it.title },
                                selectedIndex = selectedTabIndex,
                                onSelect = onTabClick,
                                scrollState = chipsScrollState,
                                onSort = if (categories.size > 1) {
                                    { showCategorySort = true }
                                } else {
                                    null
                                },
                            )
                        }
                    }
                }
                if (featuredComic != null) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        FeaturedHeroCard(
                            comic = featuredComic,
                            imageLoader = imageLoader,
                            imgHost = remoteSetting.imgHost,
                            coverCacheDurationHours = localSetting.coverCacheDurationHours,
                            onClick = {
                                comicDetailViewModel.reset(featuredComic.id)
                                mainNavController.navigate("comicDetail/${featuredComic.id}")
                            },
                        )
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SectionHeader(
                        title = "正在热更",
                        actionLabel = "每周推荐",
                        onAction = onRecommend,
                    )
                }
                items(items = firstPosters, key = { it.id }) {
                    ComicCard(it)
                }
                if (weekComics.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            SectionHeader(
                                title = "本周推荐",
                                actionLabel = "查看全部",
                                onAction = onRecommend,
                            )
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                lazyRowItems(weekComics, key = { it.id }) { comic ->
                                    ComicCard(
                                        comic = comic,
                                        modifier = Modifier.width(116.dp),
                                    )
                                }
                            }
                        }
                    }
                }
                items(items = restPosters, key = { it.id }) {
                    ComicCard(it)
                }
                if (comicList.isNotEmpty() && visibleComics.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        if (resolvingBlocked || loadingMore) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 48.dp, horizontal = 24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    strokeWidth = 2.dp,
                                )
                                Text(
                                    text = if (resolvingBlocked) "正在筛选屏蔽标签…" else "正在加载更多…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            EmptyState(
                                icon = Icons.Rounded.FilterAlt,
                                title = "当前分类的漫画已被全部过滤",
                                description = "可在 设置 中调整过滤条件",
                                actionLabel = "去设置看看",
                                onAction = { mainNavController.navigate("appLocalSetting") },
                            )
                        }
                    }
                }
                if (comicList.isEmpty() && !homeComicState.isLoading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        val isError = homeComicState.isError && homeComicState.list.isEmpty()
                        when {
                            isError -> ErrorState(
                                message = homeComicState.errorMsg?.ifBlank { "首页加载失败，请重试" }
                                    ?: "首页加载失败，请重试",
                                onRetry = { comicViewModel.getHomeComic(forceRefresh = true) },
                            )

                            allExcludedTags.isNotEmpty() -> EmptyState(
                                icon = Icons.Rounded.FilterAlt,
                                title = "当前分类暂无漫画",
                                description = "内容可能被屏蔽标签全部过滤，可到设置里调整过滤条件。",
                                actionLabel = "去设置看看",
                                onAction = { mainNavController.navigate("appLocalSetting") },
                            )

                            else -> EmptyState(
                                icon = Icons.Rounded.Search,
                                title = "暂无漫画",
                                description = "稍后再来看看吧",
                            )
                        }
                    }
                }
                if (comicList.isNotEmpty() && (loadingMore || loadMoreErrorMsg != null)) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LoadMore(
                            isLoading = loadingMore,
                            hasMore = hasMorePages,
                            errorMessage = loadMoreErrorMsg,
                            onRetry = {
                                categoryId?.let { comicViewModel.loadMoreHomeComic(it, force = true) }
                            },
                        )
                    }
                } else if (visibleComics.isNotEmpty() && !hasMorePages && !homeComicState.isLoading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LoadMore(isLoading = false, hasMore = false)
                    }
                }
            }
            ScrollToTopButton(
                gridState = gridState,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 16.dp + bottomClearance,
                    ),
            )
        }
    }
}

@Composable
private fun HomeTopBar(
    onSign: () -> Unit,
    onDownload: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            modifier = Modifier.weight(1f),
            text = TEXT_DISCOVER,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.W800,
            color = MaterialTheme.colorScheme.onSurface,
        )
        IconButton(onClick = onSign, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = Icons.Default.CalendarMonth,
                contentDescription = TEXT_SIGN,
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        IconButton(onClick = onDownload, modifier = Modifier.size(48.dp)) {
            Icon(
                imageVector = Icons.Default.Download,
                contentDescription = TEXT_DOWNLOAD,
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun FeaturedHeroCard(
    comic: Comic,
    imageLoader: ImageLoader,
    imgHost: String,
    coverCacheDurationHours: Int,
    onClick: () -> Unit,
) {
    val coverUrls = remember(comic.id, comic.coverUrl, imgHost) {
        ComicCoverUrlResolver.resolve(
            comicId = comic.id,
            apiImage = comic.coverUrl,
            configuredImageHost = imgHost,
        )
    }
    val authorText = comic.authorList.joinToString(", ").ifBlank { "未知作者" }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(200.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
    ) {
        FallbackAsyncImage(
            coverUrls = coverUrls,
            cacheKey = comicCoverCacheKey(comic.id, coverCacheDurationHours),
            cacheEnabled = coverCacheDurationHours > 0,
            imageLoader = imageLoader,
            contentDescription = "${comic.name}的封面",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.82f),
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 16.dp, end = 72.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = TEXT_FEATURED,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.W700,
                letterSpacing = 0.8.sp,
                color = Color.White.copy(alpha = 0.92f),
            )
            Text(
                text = comic.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.W800,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "$authorText · 阅读 ${formatCount(comic.readCount)}",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 14.dp, bottom = 14.dp)
                .size(44.dp),
            shape = CircleShape,
            color = Color.White,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "开始阅读",
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.scrim,
                )
            }
        }
    }
}

private fun formatCount(value: Int): String = when {
    value >= 10000 -> {
        val wan = value / 1000f / 10f
        "${wan}万"
    }
    else -> value.toString()
}