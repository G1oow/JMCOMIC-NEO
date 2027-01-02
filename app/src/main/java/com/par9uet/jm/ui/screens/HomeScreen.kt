package com.par9uet.jm.ui.screens

import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.compose.collectAsLazyPagingItems
import coil.ImageLoader
import com.par9uet.jm.cache.comicCoverCacheKey
import com.par9uet.jm.data.models.BlockedComic
import com.par9uet.jm.data.models.Comic
import com.par9uet.jm.data.models.HomeComicSwiperItem
import com.par9uet.jm.network.ComicCoverUrlResolver
import com.par9uet.jm.store.DownloadManager
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.store.ToastManager
import com.par9uet.jm.store.RemoteSettingManager
import com.par9uet.jm.store.UserManager
import com.par9uet.jm.ui.components.AppSearchField
import com.par9uet.jm.ui.components.CategoryTabs
import com.par9uet.jm.ui.components.ComicActionSheet
import com.par9uet.jm.ui.components.Comic as ComicCard
import com.par9uet.jm.ui.components.ComicGridSkeleton
import com.par9uet.jm.ui.components.ComicDetailCoverPreview
import com.par9uet.jm.ui.components.ComicSkeleton
import com.par9uet.jm.ui.components.ContentPhase
import com.par9uet.jm.ui.components.ContentStateCrossfade
import com.par9uet.jm.ui.components.EmptyState
import com.par9uet.jm.ui.components.ErrorState
import com.par9uet.jm.ui.components.FallbackAsyncImage
import com.par9uet.jm.ui.components.HomeCategorySortDialog
import com.par9uet.jm.ui.components.LoadMore
import com.par9uet.jm.ui.components.ScrollToTopButton
import com.par9uet.jm.ui.components.ScrollToTopButtonShadowRoom
import com.par9uet.jm.ui.components.SectionHeader
import com.par9uet.jm.ui.components.TabSkeleton
import com.par9uet.jm.ui.components.adaptiveComicGridCells
import com.par9uet.jm.ui.screens.tabScreen.LocalHomeBarsCollapseState
import com.par9uet.jm.ui.screens.tabScreen.LocalTabBottomContentPadding
import com.par9uet.jm.ui.screens.tabScreen.TabCapsuleClearance
import com.par9uet.jm.ui.theme.AppRadius
import com.par9uet.jm.ui.theme.AppSizes
import com.par9uet.jm.ui.theme.AppSpacing
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionStandardEasing
import com.par9uet.jm.ui.viewModel.ComicDetailViewModel
import com.par9uet.jm.ui.viewModel.ComicViewModel
import com.par9uet.jm.ui.viewModel.UserViewModel
import com.par9uet.jm.utils.filterBlockedComics
import com.par9uet.jm.utils.filterBlockedTags
import com.par9uet.jm.utils.formatWanCount
import com.par9uet.jm.utils.orderHomeCategories
import com.par9uet.jm.utils.shimmer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel
import kotlin.math.abs
import kotlin.math.roundToInt

private const val TEXT_DISCOVER = "发现"
private const val TEXT_FEATURED = "本周精选"
private const val TEXT_SEARCH_HINT = "搜索作品、作者或标签"
private const val TEXT_EXTRACT = "提取码"
private const val TEXT_DOWNLOAD = "下载中心"
private const val TEXT_SIGN = "签到"
private const val HOME_LOAD_MORE_DISTANCE = 8
private const val HOME_WEEK_RAIL_LIMIT = 8
private const val HOME_FEATURED_AFTER = 6
private const val HOME_FEATURED_POOL_SIZE = 5
private const val HOME_FEATURED_ROTATE_MS = 4_000L

/** 扣掉轮换动画后至少留出的停留时间，避免系统动画放慢时几乎不停顿。 */
private const val HOME_FEATURED_ROTATE_MIN_GAP_MS = 1_200L

/** 相对落位页每偏离一页，卡片缩小的比例与淡出的透明度。 */
private const val HOME_FEATURED_PAGE_SCALE_STEP = 0.07f
private const val HOME_FEATURED_PAGE_FADE_STEP = 0.30f
private const val HOME_FEATURED_LOOP_PAGES = Int.MAX_VALUE
private const val HOME_FEATURED_DOT_SIZE_DP = 6
private const val HOME_FEATURED_DOT_ACTIVE_WIDTH_DP = 14
private const val HOME_FEATURED_INDICATOR_END_DP = 14

private val HOME_FEATURED_CARD_HEIGHT = 200.dp

/** 分页偏移（0 = 落位正中，±1 = 相邻一页）对应的缩放：离得越远缩得越小。 */
internal fun featuredPageScale(relative: Float): Float =
    1f - HOME_FEATURED_PAGE_SCALE_STEP * abs(relative).coerceIn(0f, 1f)

/** 分页偏移对应的透明度：滑出的卡轻微淡出，滑入的卡从半透明淡入。 */
internal fun featuredPageAlpha(relative: Float): Float =
    1f - HOME_FEATURED_PAGE_FADE_STEP * abs(relative).coerceIn(0f, 1f)

/**
 * 轮播指示器第 [index] 个圆点的激活程度（0f 未选中 ~ 1f 选中）。
 * 按连续分页位置（currentPage + currentPageOffsetFraction）在环形页轴上取最短距离插值，
 * 自动轮换与手动拖动共用同一进度，跨首尾循环衔接处也连续不跳变。
 */
internal fun featuredDotActiveFraction(index: Int, position: Float, pageCount: Int): Float {
    if (pageCount <= 1) return 1f
    val raw = (position - index) % pageCount
    val wrapped = if (raw < 0f) raw + pageCount else raw
    val distance = minOf(wrapped, pageCount - wrapped)
    return (1f - distance).coerceIn(0f, 1f)
}

/**
 * 将无限循环 Pager 的页码与偏移换算为连续环形位置（范围约 [-0.5, pageCount)）。
 * 必须先对 Int 页码取模再转 Float：虚拟循环起始页可达 Int.MAX_VALUE/2（约 10 亿），
 * 直接转 Float 精度间隔大于 1，小数偏移会被舍入丢失导致所有圆点取模同值、激活度恒为 0。
 */
internal fun featuredIndicatorPosition(currentPage: Int, offsetFraction: Float, pageCount: Int): Float {
    if (pageCount <= 0) return 0f
    val base = ((currentPage % pageCount) + pageCount) % pageCount
    return base.toFloat() + offsetFraction
}

/** 标题行区块（4dp 上间距 + 56dp 标题行 + 14dp 与搜索栏的间距）；只在列表最顶上出现。 */
private val HOME_TITLE_BLOCK_HEIGHT = 74.dp

/** 顶栏本体：搜索框 + 提取码这一栏的高度。 */
private val HOME_SEARCH_ROW_HEIGHT = 46.dp

/** 标题块背景向下多铺的一段：下缘被搜索栏盖住，不靠亚像素对接，展开静止时接缝也不透光。 */
private val HOME_TITLE_BLOCK_BACKGROUND_OVERSCAN = 2.dp

/** 搜索栏收起时额外多滑出的距离：搜索框底边框彻底越过裁剪线，不在分类行上缘留残线。 */
private val HOME_SEARCH_COLLAPSE_OVERSCAN = 3.dp

/**
 * 顶栏展开一阶段的缓冲行程：滚动偏移先走完这段（顶栏仍只显示分类栏），
 * 继续向下滑才进入二阶段把搜索栏与提取码滑入；展开行程因此压缩到剩余偏移里（约 1.25 倍速）。
 */
private val HOME_EXPAND_STAGE1_BUFFER = 24.dp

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

@Composable
fun HomeScreen(
    comicViewModel: ComicViewModel = koinActivityViewModel(),
    userViewModel: UserViewModel = koinActivityViewModel(),
    comicDetailViewModel: ComicDetailViewModel = koinActivityViewModel(),
    userManager: UserManager = getKoin().get(),
    localSettingManager: LocalSettingManager = getKoin().get(),
    remoteSettingManager: RemoteSettingManager = getKoin().get(),
) {
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val homeComicState by comicViewModel.homeComicState.collectAsStateWithLifecycle()
    LaunchedEffect(localSetting.comicApiSource) {
        comicViewModel.getHomeComic(forceRefresh = false)
    }
    // 首次加载尚未拿到分类时显示骨架，拿到后与内容交叉淡入
    val phase = if (homeComicState.list.isEmpty() && homeComicState.isLoading) {
        ContentPhase.Loading
    } else {
        ContentPhase.Content
    }
    ContentStateCrossfade(
        state = phase,
        modifier = Modifier.fillMaxSize(),
    ) { current ->
        if (current == ContentPhase.Loading) {
            HomeSkeleton()
        } else {
            HomeContent(
                comicViewModel = comicViewModel,
                userViewModel = userViewModel,
                comicDetailViewModel = comicDetailViewModel,
                userManager = userManager,
                localSettingManager = localSettingManager,
                remoteSettingManager = remoteSettingManager,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeContent(
    comicViewModel: ComicViewModel = koinActivityViewModel(),
    userViewModel: UserViewModel = koinActivityViewModel(),
    comicDetailViewModel: ComicDetailViewModel = koinActivityViewModel(),
    userManager: UserManager = getKoin().get(),
    localSettingManager: LocalSettingManager = getKoin().get(),
    remoteSettingManager: RemoteSettingManager = getKoin().get(),
    downloadManager: DownloadManager = getKoin().get(),
) {
    val mainNavController = LocalMainNavController.current
    val homeComicState by comicViewModel.homeComicState.collectAsStateWithLifecycle()
    val weekDataState by comicViewModel.weekDataState.collectAsStateWithLifecycle()
    val isLogin by userManager.isLoginState.collectAsStateWithLifecycle()
    val blockedTagFilterState by comicViewModel.blockedTagFilterState.collectAsStateWithLifecycle()
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val remoteSetting by remoteSettingManager.remoteSettingState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val toastManager: ToastManager = getKoin().get()
    var actionComic by remember { mutableStateOf<Comic?>(null) }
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
    val initialTabIndex = remember { categories.indexOfFirst { it.id == selectedCategoryId }.coerceAtLeast(0) }
    val categoryPagerState = rememberPagerState(
        initialPage = initialTabIndex,
        pageCount = { categories.size },
    )
    val selectedTabIndex = categoryPagerState.currentPage
        .coerceIn(0, (categories.size - 1).coerceAtLeast(0))
    val currentPageData = categories.getOrNull(selectedTabIndex)
    val motion = LocalAppMotion.current
    val scope = rememberCoroutineScope()
    val homeBarsCollapse = LocalHomeBarsCollapseState.current
    val barsScrollModifier = remember(homeBarsCollapse) {
        if (homeBarsCollapse == null) Modifier else Modifier.nestedScroll(homeBarsCollapse.nestedScrollConnection)
    }
    // 各分类独立记忆列表滚动位置；横滑时顶栏偏移在两页间按进度插值，不随 currentPage 翻转跳变
    val categoryGridStates = remember { mutableStateMapOf<String, LazyGridState>() }
    val fallbackGridState = rememberLazyGridState()
    val currentGridState by remember(categories) {
        derivedStateOf {
            val id = categories.getOrNull(categoryPagerState.currentPage)?.id
            id?.let { categoryGridStates[it] } ?: fallbackGridState
        }
    }

    // 落页变化时同步选中分类 id（供 rememberSaveable 恢复与排序后对齐）
    LaunchedEffect(categoryPagerState, categories) {
        snapshotFlow { categoryPagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                val id = categories.getOrNull(page)?.id
                if (id != null && id != selectedCategoryId) {
                    selectedCategoryId = id
                }
            }
    }
    LaunchedEffect(categoryPagerState, categories, selectedCategoryId) {
        if (categories.isEmpty() || categoryPagerState.isScrollInProgress) return@LaunchedEffect
        val targetIndex = categories.indexOfFirst { it.id == selectedCategoryId }
        if (targetIndex >= 0 && targetIndex != categoryPagerState.currentPage) {
            categoryPagerState.scrollToPage(targetIndex)
        }
    }
    LaunchedEffect(currentGridState, homeBarsCollapse) {
        val collapseState = homeBarsCollapse ?: return@LaunchedEffect
        // 当前分类的恢复列表尚未注册进 map 时不动底栏，避免 fallback 的顶部状态覆盖恢复出的收起进度
        if (categories.isNotEmpty() && currentGridState === fallbackGridState) return@LaunchedEffect
        // 滚回当前分类列表顶部时把底栏展开；切 Tab 回来时的展开复位由 TabScreen 负责
        snapshotFlow {
            currentGridState.firstVisibleItemIndex == 0 && currentGridState.firstVisibleItemScrollOffset == 0
        }.distinctUntilChanged().collect { atTop ->
            if (atTop) collapseState.show()
        }
    }
    val onTabClick: (index: Int) -> Unit = { index ->
        val targetIndex = index.coerceIn(0, (categories.size - 1).coerceAtLeast(0))
        if (categories.isNotEmpty() && targetIndex != categoryPagerState.currentPage) {
            scope.launch {
                if (motion.enabled) {
                    categoryPagerState.animateScrollToPage(
                        page = targetIndex,
                        animationSpec = tween(
                            durationMillis = motion.pageTurnMs,
                            easing = motionStandardEasing,
                        ),
                    )
                } else {
                    categoryPagerState.scrollToPage(targetIndex)
                }
            }
        }
    }

    if (showCategorySort) {
        HomeCategorySortDialog(
            categories = homeComicState.list,
            order = localSetting.homeCategoryOrder,
            onSave = { order ->
                selectedCategoryId = currentPageData?.id ?: selectedCategoryId
                localSettingManager.updateHomeCategoryOrder(order)
                showCategorySort = false
            },
            onDismiss = { showCategorySort = false },
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val screenWidth = maxWidth
        val chipsScrollState = rememberScrollState()
        val bottomClearance = LocalTabBottomContentPadding.current
        val weekComics: List<Comic> = if (weekDataState.isError) {
            emptyList()
        } else {
            weekPagingItems.itemSnapshotList.filterNotNull().take(HOME_WEEK_RAIL_LIMIT)
        }
        val pageBackground = MaterialTheme.colorScheme.background
        val categoryPositionProvider: (() -> Float)? = remember(motion.enabled, categoryPagerState, categories.size) {
            if (!motion.enabled) {
                null
            } else {
                {
                    val maxPos = (categories.size - 1).coerceAtLeast(0).toFloat()
                    (categoryPagerState.currentPage + categoryPagerState.currentPageOffsetFraction).coerceIn(0f, maxPos)
                }
            }
        }

        PullToRefreshBox(
            modifier = Modifier.fillMaxSize(),
            isRefreshing = homeComicState.isLoading,
            onRefresh = {
                comicViewModel.getHomeComic()
                if (weekDataState.data == null) comicViewModel.getWeekData()
            }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = categoryPagerState,
                    modifier = Modifier.fillMaxSize(),
                    key = { index -> categories.getOrNull(index)?.id ?: index },
                ) { pageIndex ->
                    val pageCategory = categories.getOrNull(pageIndex) ?: return@HorizontalPager
                    val pageCategoryId = pageCategory.id
                    // rememberSaveable 随外层 NavBackStackEntry 与 Pager item key 持久化，覆盖详情/阅读器往返与横滑离屏销毁
                    val pageGridState = rememberSaveable(pageCategoryId, saver = LazyGridState.Saver) {
                        LazyGridState()
                    }
                    SideEffect { if (categoryGridStates[pageCategoryId] !== pageGridState) categoryGridStates[pageCategoryId] = pageGridState }
                    HomeCategoryPage(
                        category = pageCategory,
                        pageIndex = pageIndex,
                        categoryPagerState = categoryPagerState,
                        gridState = pageGridState,
                        weekComics = weekComics,
                        bottomClearance = bottomClearance,
                        barsScrollModifier = barsScrollModifier,
                        imgHost = remoteSetting.imgHost,
                        onComicLongClick = { comic -> actionComic = comic },
                    )
                }
                HomeBarsOverlay(
                    pagerState = categoryPagerState,
                    gridStateAt = { index ->
                        categories.getOrNull(index)?.id?.let { id -> categoryGridStates[id] }
                    },
                    screenWidth = screenWidth,
                    categories = categories.map { it.id to it.title },
                    selectedIndex = selectedTabIndex,
                    onSelect = onTabClick,
                    scrollState = chipsScrollState,
                    background = pageBackground,
                    onSort = if (categories.size > 1) {
                        { showCategorySort = true }
                    } else {
                        null
                    },
                    onSign = onSign,
                    onDownload = onDownload,
                    onSearch = onSearch,
                    onExtract = onExtract,
                    positionProvider = categoryPositionProvider,
                )
            }
        }
        val density = LocalDensity.current
        val tabBarVisible = bottomClearance > 0.dp
        // 底边避让按「胶囊展开」算静态值，收起的落差用收起进度在绘制期补，按钮跟着胶囊一起上下移动
        val scrollToTopBaseClearance = if (tabBarVisible) {
            with(density) { WindowInsets.navigationBars.getBottom(density).toDp() } + TabCapsuleClearance
        } else {
            0.dp
        }
        val tabBarLiftPx = with(density) { TabCapsuleClearance.toPx() }
        ScrollToTopButton(
            gridState = currentGridState,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                // 用摆放期偏移而不是 graphicsLayer：不建独立图层，FAB 的阴影不会在滑动时被重栅格化成方块
                .offset {
                    val lift = if (tabBarVisible) {
                        (tabBarLiftPx * (homeBarsCollapse?.progress ?: 0f)).roundToInt()
                    } else {
                        0
                    }
                    IntOffset(0, lift)
                }
                .padding(
                    start = 16.dp,
                    // 组件内部已为阴影预留了一圈余量，这里扣掉，按钮离屏幕边缘的视觉距离保持不变
                    end = 16.dp - ScrollToTopButtonShadowRoom,
                    top = 16.dp,
                    bottom = 16.dp - ScrollToTopButtonShadowRoom + scrollToTopBaseClearance,
                ),
            scrollingBackward = { homeBarsCollapse?.scrollingBackward ?: true },
        )

        val sheetComic = actionComic
        if (sheetComic != null) {
            val quickCollectState by comicDetailViewModel.quickCollectState.collectAsStateWithLifecycle()
            val isCollected = quickCollectState.collectedOverrides[sheetComic.id] ?: sheetComic.isCollect
            ComicActionSheet(
                comic = sheetComic,
                isCollected = isCollected,
                collectLoading = sheetComic.id in quickCollectState.loadingIds,
                onCollect = {
                    if (!isLogin) {
                        actionComic = null
                        mainNavController.navigate("login")
                    } else {
                        comicDetailViewModel.toggleQuickCollect(sheetComic.id, isCollected)
                    }
                },
                onDownload = {
                    downloadManager.downloadComic(sheetComic)
                    actionComic = null
                },
                onBlock = {
                    localSettingManager.addBlockedComic(
                        BlockedComic(
                            id = sheetComic.id,
                            name = sheetComic.name,
                            coverUrl = sheetComic.coverUrl,
                        )
                    )
                    actionComic = null
                    toastManager.showAsync("已屏蔽该漫画，可在「屏蔽标签 - 屏蔽漫画」中取消屏蔽")
                },
                onDismiss = { actionComic = null },
            )
        }
    }
}

@Composable
private fun HomeCategoryPage(
    category: HomeComicSwiperItem,
    pageIndex: Int,
    categoryPagerState: PagerState,
    gridState: LazyGridState,
    weekComics: List<Comic>,
    bottomClearance: Dp,
    barsScrollModifier: Modifier,
    imgHost: String,
    onComicLongClick: (Comic) -> Unit,
    comicViewModel: ComicViewModel = koinActivityViewModel(),
    comicDetailViewModel: ComicDetailViewModel = koinActivityViewModel(),
    localSettingManager: LocalSettingManager = getKoin().get(),
) {
    val mainNavController = LocalMainNavController.current
    val imageLoader: ImageLoader = getKoin().get()
    val homeComicState by comicViewModel.homeComicState.collectAsStateWithLifecycle()
    val blockedTagFilterState by comicViewModel.blockedTagFilterState.collectAsStateWithLifecycle()
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val allExcludedTags = localSetting.blockedTagList
    val blockedComicIds = localSetting.blockedComicList.map { it.id }
    val categoryId = category.id
    val comicList = remember(category, allExcludedTags, blockedComicIds) {
        category.list.filterBlockedTags(allExcludedTags).filterBlockedComics(blockedComicIds)
    }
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
    val loadingMore = homeComicState.loadingMoreCategoryId == categoryId
    val loadMoreErrorMsg = if (homeComicState.loadMoreErrorCategoryId == categoryId) {
        homeComicState.loadMoreErrorMsg?.ifBlank { "加载更多失败" } ?: "加载更多失败"
    } else {
        null
    }
    val hasMorePages = category.nextPage != null
    // 只给当前可见页触发追加分页，避免预组合的相邻页被连带加载
    val isCurrentPage = categoryPagerState.currentPage == pageIndex
    LaunchedEffect(categoryId, isCurrentPage, homeComicState.loadingMoreCategoryId) {
        if (!isCurrentPage) return@LaunchedEffect
        snapshotFlow {
            val info = gridState.layoutInfo
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: -1
            lastVisible to info.totalItemsCount
        }.distinctUntilChanged().collect { (lastVisible, totalCount) ->
            if (lastVisible >= 0 && totalCount > 0 && lastVisible >= totalCount - HOME_LOAD_MORE_DISTANCE) {
                comicViewModel.loadMoreHomeComic(categoryId)
            }
        }
    }
    val featuredPool = visibleComics.take(HOME_FEATURED_POOL_SIZE)
    val remainingComics = visibleComics.drop(featuredPool.size)
    val firstPosters = remainingComics.take(HOME_FEATURED_AFTER)
    val restPosters = remainingComics.drop(HOME_FEATURED_AFTER)

    // 顶栏不再占列表的布局：列表始终铺满并把顶栏高度加到顶部 contentPadding，
    // 收起时只把顶栏移出视口，视口尺寸不变，滚动不会多出一段「加速度」
    LazyVerticalGrid(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .then(barsScrollModifier),
        state = gridState,
        columns = adaptiveComicGridCells(localSetting.homeGridColumns),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Top),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(
            start = AppSpacing.lg,
            end = AppSpacing.lg,
            top = HOME_TITLE_BLOCK_HEIGHT + HOME_SEARCH_ROW_HEIGHT +
                AppSizes.MinTouchTarget + 10.dp,
            bottom = AppSpacing.lg + bottomClearance,
        )
    ) {
        if (featuredPool.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                key(categoryId, featuredPool.size) {
                    FeaturedHeroCarousel(
                        comics = featuredPool,
                        imageLoader = imageLoader,
                        imgHost = imgHost,
                        coverCacheDurationHours = localSetting.coverCacheDurationHours,
                        onComicClick = { comic ->
                            ComicDetailCoverPreview.comic = comic
                            comicDetailViewModel.reset(comic.id)
                            mainNavController.navigate("comicDetail/${comic.id}")
                        },
                        onComicLongClick = onComicLongClick,
                    )
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            SectionHeader(
                title = "正在热更",
                actionLabel = "每周推荐",
                onAction = { mainNavController.navigate("comicRecommend") },
            )
        }
        items(items = firstPosters, key = { it.id }) {
            ComicCard(it, onLongClick = { onComicLongClick(it) })
        }
        if (weekComics.isNotEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SectionHeader(
                        title = "本周推荐",
                        actionLabel = "查看全部",
                        onAction = { mainNavController.navigate("comicRecommend") },
                    )
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        lazyRowItems(weekComics, key = { it.id }) { comic ->
                            ComicCard(
                                comic = comic,
                                modifier = Modifier.width(116.dp),
                                onLongClick = { onComicLongClick(comic) },
                            )
                        }
                    }
                }
            }
        }
        items(items = restPosters, key = { it.id }) {
            ComicCard(it, onLongClick = { onComicLongClick(it) })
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

                    allExcludedTags.isNotEmpty() || blockedComicIds.isNotEmpty() -> EmptyState(
                        icon = Icons.Rounded.FilterAlt,
                        title = "当前分类暂无漫画",
                        description = "内容可能被屏蔽标签或屏蔽漫画全部过滤，可到设置里调整过滤条件。",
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
                        comicViewModel.loadMoreHomeComic(categoryId, force = true)
                    },
                )
            }
        } else if (visibleComics.isNotEmpty() && !hasMorePages && !homeComicState.isLoading) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                LoadMore(isLoading = false, hasMore = false)
            }
        }
    }
}

/** 列表从顶部累计滚出的像素：首项还在时取它的滚动偏移，首项已滚走就按顶栏全部滚出处理。 */
private fun headerScrollOffsetPx(gridState: LazyGridState, travelPx: Float): Float =
    if (gridState.firstVisibleItemIndex == 0) {
        gridState.firstVisibleItemScrollOffset.toFloat()
    } else {
        travelPx
    }

/**
 * 顶栏随列表滚出的位移模型。
 *
 * 各栏位作为一个整体跟列表 1:1 滚出，滚动中互不追赶：「发现」块还在视口里时，搜索栏不会抢在它前面往上跑；
 * 等「发现」块正好被滚出视口，搜索栏才接着滚出，行程走完后分类行正好钉在顶部。
 */
internal class HomeHeaderScrollGeometry(
    private val titleBlockPx: Float,
    private val searchRowPx: Float,
    private val collapseOverscanPx: Float,
    private val stage1BufferPx: Float = 0f,
) {
    /** 顶栏整体滚出的行程：标题块 + 搜索栏。 */
    val travelPx: Float = titleBlockPx + searchRowPx

    /**
     * 展开二阶段：偏移先走完 [stage1BufferPx] 的一阶段缓冲（顶栏仍只显示分类栏），
     * 越过缓冲后把剩余偏移按比例映射回完整展开行程，搜索栏+提取码作为第二阶段滑入。
     */
    private fun effectiveOffsetPx(offsetPx: Float): Float {
        if (stage1BufferPx <= 0f) return offsetPx.coerceIn(0f, travelPx)
        val revealTravelPx = travelPx - stage1BufferPx
        return when {
            offsetPx >= revealTravelPx -> travelPx
            offsetPx <= 0f -> 0f
            else -> travelPx * offsetPx / revealTravelPx
        }
    }

    /** 「发现」标题块的位移：滑满一个标题区块就钉住。 */
    fun titleTranslationPx(offsetPx: Float): Float = effectiveOffsetPx(offsetPx).coerceIn(0f, titleBlockPx)

    /** 搜索栏 + 分类行的位移：行程走完时分类行正好落到视口顶部。 */
    fun barTranslationPx(offsetPx: Float): Float = effectiveOffsetPx(offsetPx).coerceIn(0f, travelPx)

    /** 搜索框在行程走完后多滑出的一段：底边框彻底越过裁剪线，收起静止时不在分类行上缘留残线。 */
    fun searchOverscanPx(offsetPx: Float): Float =
        if (effectiveOffsetPx(offsetPx) >= travelPx) collapseOverscanPx else 0f
}

/**
 * 首页覆盖层：标题行、顶栏（搜索 + 提取码）、分类行。
 *
 * 只在绘制期做位移（gridState 在 graphicsLayer 里读），列表视口尺寸与布局始终不变，
 * 滚动位移不会被栏位变化放大，滚动与手指保持 1:1：
 * - 「发现」标题块、顶栏、分类行作为一个整体跟列表 1:1 滚出，滚动中互不追赶；
 * - 等「发现」块刚被滚出视口，搜索栏才接着滚出，滚完后分类行钉在状态栏下方。
 */
@Composable
private fun HomeBarsOverlay(
    pagerState: PagerState,
    gridStateAt: (Int) -> LazyGridState?,
    screenWidth: Dp,
    categories: List<Pair<String, String>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    scrollState: ScrollState,
    background: Color,
    onSort: (() -> Unit)?,
    onSign: () -> Unit,
    onDownload: () -> Unit,
    onSearch: () -> Unit,
    onExtract: () -> Unit,
    positionProvider: (() -> Float)?,
) {
    val density = LocalDensity.current
    val geometry = remember(density) {
        with(density) {
            HomeHeaderScrollGeometry(
                titleBlockPx = HOME_TITLE_BLOCK_HEIGHT.toPx(),
                searchRowPx = HOME_SEARCH_ROW_HEIGHT.toPx(),
                collapseOverscanPx = HOME_SEARCH_COLLAPSE_OVERSCAN.toPx(),
                stage1BufferPx = HOME_EXPAND_STAGE1_BUFFER.toPx(),
            )
        }
        }

    // 横滑在两页之间时按分页进度对两页的顶栏滚出偏移加权，避免 currentPage 翻转时顶栏跳变
    fun currentScrollOffsetPx(): Float {
        val count = categories.size
        if (count == 0) return 0f
        val pos = (pagerState.currentPage + pagerState.currentPageOffsetFraction)
            .coerceIn(0f, (count - 1).toFloat())
        val firstIndex = pos.toInt().coerceIn(0, count - 1)
        val secondIndex = (firstIndex + 1).coerceAtMost(count - 1)
        val fraction = (pos - firstIndex).coerceIn(0f, 1f)
        val first = gridStateAt(firstIndex)?.let { headerScrollOffsetPx(it, geometry.travelPx) } ?: 0f
        val second = gridStateAt(secondIndex)?.let { headerScrollOffsetPx(it, geometry.travelPx) } ?: first
        return (first + (second - first) * fraction).coerceIn(0f, geometry.travelPx)
    }
    // 覆盖层裁剪在状态栏下方：栏位滑出时直接被裁掉，不会在状态栏那一条里露出来
    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .clipToBounds()
    ) {
        Column(
            // 固定占满标题区块高度，背景再向下多铺一段压进搜索栏下面：
            // 滑走时顶部不会露出内容，两块背景也不在接缝处透光
            modifier = Modifier
                .fillMaxWidth()
                .height(HOME_TITLE_BLOCK_HEIGHT + HOME_TITLE_BLOCK_BACKGROUND_OVERSCAN)
                .graphicsLayer {
                    translationY = -geometry.titleTranslationPx(
                        currentScrollOffsetPx()
                    ).roundToInt().toFloat()
                }
                .background(background),
        ) {
            HomeTopBar(
                onSign = onSign,
                onDownload = onDownload,
                modifier = Modifier
                    .padding(horizontal = AppSpacing.lg)
                    .padding(top = 4.dp),
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = HOME_TITLE_BLOCK_HEIGHT)
                .graphicsLayer {
                    // 位移取整像素：小数像素会让背景与搜索框边框出现抗锯齿接缝，透出下层列表
                    val scroll = geometry.barTranslationPx(currentScrollOffsetPx())
                    translationY = -scroll.roundToInt().toFloat()
                }
                .background(background),
        ) {
            AppSearchField(
                placeholder = TEXT_SEARCH_HINT,
                onClick = onSearch,
                modifier = Modifier
                    .graphicsLayer {
                        // 行程走完后多滑出一段：搜索框底边框彻底越过裁剪线，不在分类行上缘留残线
                        val overscan = geometry.searchOverscanPx(
                            currentScrollOffsetPx()
                        )
                        translationY = -overscan.roundToInt().toFloat()
                    }
                    .padding(horizontal = AppSpacing.lg)
                    .height(HOME_SEARCH_ROW_HEIGHT),
                trailing = {
                    Surface(
                        onClick = onExtract,
                        modifier = Modifier.height(HOME_SEARCH_ROW_HEIGHT),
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
            HomeCategoryHeaderRow(
                categories = categories,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
                scrollState = scrollState,
                screenWidth = screenWidth,
                background = background,
                onSort = onSort,
                positionProvider = positionProvider,
            )
        }
    }
}

@Composable
private fun HomeCategoryHeaderRow(
    categories: List<Pair<String, String>>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    scrollState: ScrollState,
    screenWidth: Dp,
    background: Color,
    onSort: (() -> Unit)?,
    positionProvider: (() -> Float)?,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(background)
    ) {
        Row(
            modifier = Modifier
                .requiredWidth(screenWidth)
                .height(AppSizes.MinTouchTarget)
                .align(Alignment.Center)
                .background(background),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryTabs(
                modifier = Modifier.weight(1f),
                items = categories,
                selectedIndex = selectedIndex,
                onSelect = onSelect,
                scrollState = scrollState,
                onSort = onSort,
                positionProvider = positionProvider,
            )
        }
    }
}

@Composable
private fun HomeTopBar(
    onSign: () -> Unit,
    onDownload: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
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
private fun FeaturedHeroCarousel(
    comics: List<Comic>,
    imageLoader: ImageLoader,
    imgHost: String,
    coverCacheDurationHours: Int,
    onComicClick: (Comic) -> Unit,
    onComicLongClick: (Comic) -> Unit,
) {
    if (comics.isEmpty()) return
    val motion = LocalAppMotion.current
    // 多于 1 本时用虚拟页循环，首尾衔接不用倒着滑回第一张
    val looped = comics.size > 1
    val startPage = if (looped) {
        (HOME_FEATURED_LOOP_PAGES / 2).let { it - it % comics.size }
    } else {
        0
    }
    val pagerState = rememberPagerState(
        initialPage = startPage,
        pageCount = { if (looped) HOME_FEATURED_LOOP_PAGES else 1 },
    )
    val poolKey = remember(comics) { comics.map { it.id } }
    var isPointerDown by remember { mutableStateOf(false) }
    var rotationTick by remember { mutableStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current

    val autoRotate = motion.enabled && looped
    // 动画播完才算空闲并重新计时，所以停留时间要扣掉动画时长，整体仍是约 4 秒换一张
    val rotateGapMs = (HOME_FEATURED_ROTATE_MS - motion.autoCarouselTurnMs)
        .coerceAtLeast(HOME_FEATURED_ROTATE_MIN_GAP_MS)
    // 切 Tab、进详情或退到后台时这段计时随 RESUMED 一并取消，回来重新计满间隔，不跳页
    LaunchedEffect(poolKey, autoRotate, lifecycleOwner, rotateGapMs) {
        if (!autoRotate) return@LaunchedEffect
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            snapshotFlow { pagerState.isScrollInProgress || isPointerDown }
                .distinctUntilChanged()
                .collectLatest { busy ->
                    if (busy) return@collectLatest
                    delay(rotateGapMs)
                    rotationTick++
                }
        }
    }
    // 动画独立于空闲检测，避免滚动状态变化把进行中的轮换动画取消掉
    LaunchedEffect(rotationTick, autoRotate) {
        if (rotationTick == 0 || !autoRotate) return@LaunchedEffect
        pagerState.animateScrollToPage(
            page = pagerState.currentPage + 1,
            animationSpec = tween(
                durationMillis = motion.autoCarouselTurnMs,
                easing = motionStandardEasing,
            ),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(HOME_FEATURED_CARD_HEIGHT)
            .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        val pressed = event.changes.any { it.pressed }
                        if (pressed != isPointerDown) isPointerDown = pressed
                    }
                }
            },
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 1,
        ) { page ->
            val index = page % comics.size
            val comic = comics.getOrNull(index) ?: return@HorizontalPager
            FeaturedHeroCard(
                comic = comic,
                pageIndex = index,
                pageCount = comics.size,
                imageLoader = imageLoader,
                imgHost = imgHost,
                coverCacheDurationHours = coverCacheDurationHours,
                onClick = { onComicClick(comic) },
                onLongClick = { onComicLongClick(comic) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(HOME_FEATURED_CARD_HEIGHT)
                    .graphicsLayer {
                        // 离落位页越远越缩、越淡；在绘制期读滚动偏移，拖动不触发重组
                        val relative = (page - pagerState.currentPage) - pagerState.currentPageOffsetFraction
                        val scale = featuredPageScale(relative)
                        scaleX = scale
                        scaleY = scale
                        alpha = featuredPageAlpha(relative)
                    },
            )
        }
        if (looped) {
            FeaturedRotationIndicator(
                pagerState = pagerState,
                pageCount = comics.size,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = HOME_FEATURED_INDICATOR_END_DP.dp, bottom = 14.dp),
            )
        }
    }
}

@Composable
private fun FeaturedRotationIndicator(
    pagerState: PagerState,
    pageCount: Int,
    modifier: Modifier = Modifier,
) {
    val motionEnabled = LocalAppMotion.current.enabled
    // 每个圆点占固定宽度槽位，槽内胶囊宽度随进度伸缩：不推动兄弟圆点重排，指示器右缘固定
    val slotWidth = HOME_FEATURED_DOT_ACTIVE_WIDTH_DP.dp
    val dotHeight = HOME_FEATURED_DOT_SIZE_DP.dp
    Canvas(
        modifier = modifier
            .size(width = slotWidth * pageCount, height = dotHeight)
            .clearAndSetSemantics {},
    ) {
        val slotPx = slotWidth.toPx()
        val dotHeightPx = dotHeight.toPx()
        val minWidthPx = HOME_FEATURED_DOT_SIZE_DP.dp.toPx()
        val maxWidthPx = HOME_FEATURED_DOT_ACTIVE_WIDTH_DP.dp.toPx()
        val cornerRadius = CornerRadius(dotHeightPx / 2f, dotHeightPx / 2f)
        val position = featuredIndicatorPosition(
            currentPage = pagerState.currentPage,
            offsetFraction = if (motionEnabled) pagerState.currentPageOffsetFraction else 0f,
            pageCount = pageCount,
        )
        repeat(pageCount) { index ->
            val fraction = featuredDotActiveFraction(index, position, pageCount)
            val dotWidth = minWidthPx + (maxWidthPx - minWidthPx) * fraction
            val centerX = slotPx * index + slotPx / 2f
            drawRoundRect(
                color = Color.White.copy(alpha = 0.45f + 0.55f * fraction),
                topLeft = Offset(centerX - dotWidth / 2f, 0f),
                size = Size(dotWidth, dotHeightPx),
                cornerRadius = cornerRadius,
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FeaturedHeroCard(
    comic: Comic,
    pageIndex: Int,
    pageCount: Int,
    imageLoader: ImageLoader,
    imgHost: String,
    coverCacheDurationHours: Int,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val coverUrls = remember(comic.id, comic.coverUrl, imgHost) {
        ComicCoverUrlResolver.resolve(
            comicId = comic.id,
            apiImage = comic.coverUrl,
            configuredImageHost = imgHost,
        )
    }
    val authorText = comic.authorList.joinToString(", ").ifBlank { "未知作者" }
    // 首页列表接口不返回阅读数，缺计数时只显示作者，避免渲染「阅读 0」
    val metaText = if (comic.readCount > 0) {
        "$authorText · 阅读 ${formatWanCount(comic.readCount)}"
    } else {
        authorText
    }
    val positionText = if (pageCount > 1) "第 ${pageIndex + 1}/$pageCount 张" else null
    val descriptionText = if (positionText != null) {
        "本周精选：${comic.name}，$positionText"
    } else {
        "本周精选：${comic.name}"
    }
    // 指示器固定在右下角，作者行让出槽位总宽 + 右边距；标题在上方不受影响
    val authorEndPadding = if (pageCount > 1) {
        (pageCount * HOME_FEATURED_DOT_ACTIVE_WIDTH_DP + 8).dp
    } else {
        0.dp
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick, onLongClickLabel = "漫画操作")
            .semantics(mergeDescendants = true) {
                contentDescription = descriptionText
            },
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
                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp),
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
                text = metaText,
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.82f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = authorEndPadding),
            )
        }
    }
}
