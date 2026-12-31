package com.par9uet.jm.ui.screens

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.par9uet.jm.ui.components.LocalSharedCoverReturning
import com.par9uet.jm.ui.components.LocalSharedElementHost
import com.par9uet.jm.ui.components.LocalSharedTransitionScope
import com.par9uet.jm.ui.components.sharedCoverReturning
import com.par9uet.jm.ui.navigation.AppNavHost
import com.par9uet.jm.ui.screens.downloadScreen.DownloadScreen
import com.par9uet.jm.ui.screens.downloadScreen.DownloadComicDetailScreen
import com.par9uet.jm.ui.screens.readScreen.ComicReadScreen
import com.par9uet.jm.ui.screens.tabScreen.TabScreen
import com.par9uet.jm.ui.viewModel.ComicViewModel
import com.par9uet.jm.utils.EXTRA_NAVIGATE_ROUTE
import com.par9uet.jm.ui.theme.LocalAppMotion
import org.koin.compose.viewmodel.koinActivityViewModel

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun AppScreen(
    comicViewModel: ComicViewModel = koinActivityViewModel(),
    externalNavController: NavHostController? = null,
) {
    val mainNavController = externalNavController ?: rememberNavController()
    val context = LocalContext.current
    val motion = LocalAppMotion.current
    // 处理从通知点击进入时的目标路由（例如更新下载完成通知）
    LaunchedEffect(Unit) {
        val activity = context.findActivity()
        activity?.intent?.getStringExtra(EXTRA_NAVIGATE_ROUTE)?.let { route ->
            activity.intent.removeExtra(EXTRA_NAVIGATE_ROUTE)
            runCatching { mainNavController.navigate(route) }
        }
    }
    CompositionLocalProvider(
        LocalMainNavController provides mainNavController,
    ) {
        SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
            CompositionLocalProvider(
                LocalSharedTransitionScope provides this,
            ) {
                AppNavHost(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background),
                    navController = mainNavController,
                    enterTransition = { motion.pushEnter() },
                    exitTransition = { motion.pushExit() },
                    popEnterTransition = { motion.popEnter() },
                    popExitTransition = { motion.popExit() },
                    startDestination = "tab/home",
                ) {
            appComposable(
                route = "tab/{tabName}?",
                arguments = listOf(
                    navArgument(name = "tabName") {
                        type = NavType.StringType; defaultValue = null; nullable = true
                    }
                ),
            ) { backStackEntry ->
                val tabName = backStackEntry.arguments?.getString("tabName") ?: "home"
                ProvideSharedElementHost { TabScreen(tabName = tabName) }
            }
            appComposable("login") { ProvideSharedElementHost { LoginScreen() } }
            appComposable(route = "userCollectComic") { ProvideSharedElementHost { UserCollectComicScreen() } }
            appComposable(route = "userHistoryComic") { ProvideSharedElementHost { UserHistoryComicScreen() } }
            appComposable(route = "userHistoryComment") { ProvideSharedElementHost { UserHistoryCommentScreen() } }
            appComposable(route = "appLocalSetting") { ProvideSharedElementHost { LocalSettingScreen() } }
            appComposable(route = "dohSetting") { ProvideSharedElementHost { DohSettingScreen() } }
            appComposable(route = "routeLatency") { ProvideSharedElementHost { RouteLatencyScreen() } }
            appComposable(route = "appLockSetting") { ProvideSharedElementHost { AppLockSettingScreen() } }
            appComposable(route = "colorPalette") { ProvideSharedElementHost { ColorPaletteScreen() } }
            appComposable(route = "blockedTags") { ProvideSharedElementHost { BlockedTagsScreen() } }
            appComposable(route = "blockedComics") { ProvideSharedElementHost { BlockedComicsScreen() } }
            appComposable(route = "accountBlockedTags") { ProvideSharedElementHost { AccountBlockedTagsScreen() } }
            appComposable(route = "commentFilterSetting") { ProvideSharedElementHost { CommentFilterSettingScreen() } }
            appComposable(route = "about") { ProvideSharedElementHost { AboutScreen() } }
            appComposable(route = "checkUpdate") { ProvideSharedElementHost { CheckUpdateScreen() } }
            appComposable(route = "logViewer") { ProvideSharedElementHost { LogViewerScreen() } }
            appComposable(route = "cacheCleanup") { ProvideSharedElementHost { CacheCleanupScreen() } }
            appComposable(route = "backupRestore") { ProvideSharedElementHost { BackupRestoreScreen() } }
            appComposable(
                route = "comicDetail/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ProvideSharedElementHost { ComicDetailScreen(id = id) }
            }
            appComposable(
                route = "comicChapter/{id}?currentChapterId={currentChapterId}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 },
                    navArgument(name = "currentChapterId") { type = NavType.IntType; defaultValue = -1 }
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                val currentChapterId = backStackEntry.arguments?.getInt("currentChapterId") ?: -1
                ProvideSharedElementHost { ComicChapterScreen(currentChapterId = currentChapterId, comicId = id) }
            }
            appComposable(
                route = "comicRelate/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ProvideSharedElementHost { ComicRelateListScreen(/*comicId = id*/) }
            }
            appComposable(
                route = "comicRead/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
                enterTransition = { motion.readerEnter() },
                exitTransition = { motion.readerExit() },
                popEnterTransition = { motion.readerPopEnter() },
                popExitTransition = { motion.readerPopExit() },
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ProvideSharedElementHost { ComicReadScreen(comicId = id) }
            }
            appComposable(
                route = "comicSearch?searchContent={searchContent}&mainTag={mainTag}",
                arguments = listOf(
                    navArgument(name = "searchContent") {
                        type = NavType.StringType
                        defaultValue = ""
                    },
                    navArgument(name = "mainTag") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                ),
            ) { backStackEntry ->
                val searchContent = backStackEntry.arguments?.getString("searchContent") ?: ""
                val mainTag = backStackEntry.arguments?.getInt("mainTag") ?: 0
                ProvideSharedElementHost {
                    ComicSearchScreen(
                        initialSearchContent = searchContent,
                        initialMainTag = mainTag,
                    )
                }
            }
            appComposable(route = "extractCode") { ProvideSharedElementHost { ExtractCodeScreen() } }
            appComposable(
                route = "comicSearchResult/{searchContent}?mainTag={mainTag}",
                arguments = listOf(
                    navArgument(name = "searchContent") { type = NavType.StringType },
                    navArgument(name = "mainTag") {
                        type = NavType.IntType
                        defaultValue = 0
                    },
                ),
            ) { backStackEntry ->
                val searchContent = backStackEntry.arguments?.getString("searchContent") ?: ""
                val mainTag = backStackEntry.arguments?.getInt("mainTag") ?: 0
                LaunchedEffect(searchContent, mainTag) {
                    comicViewModel.changeSearchComicContent(searchContent, mainTag)
                }
                ProvideSharedElementHost { ComicSearchResultScreen() }
            }
            appComposable(
                route = "comicRanking/{targetType}/{targetValue}?period={period}",
                arguments = listOf(
                    navArgument(name = "targetType") { type = NavType.StringType },
                    navArgument(name = "targetValue") { type = NavType.StringType },
                    navArgument(name = "period") {
                        type = NavType.StringType
                        defaultValue = "week"
                    },
                ),
            ) { backStackEntry ->
                ProvideSharedElementHost {
                    ComicRankingScreen(
                        targetType = backStackEntry.arguments?.getString("targetType").orEmpty(),
                        targetValue = backStackEntry.arguments?.getString("targetValue").orEmpty(),
                        periodValue = backStackEntry.arguments?.getString("period") ?: "week",
                    )
                }
            }
            appComposable(route = "comicRecommend") { ProvideSharedElementHost { ComicWeekRecommendScreen() } }
            appComposable(
                route = "comment/{comicId}",
                arguments = listOf(
                    navArgument(name = "comicId") { type = NavType.IntType }
                ),
            ) { backStackEntry ->
                val comicId = backStackEntry.arguments?.getInt("comicId") ?: -1
                ProvideSharedElementHost { ComicCommentScreen(comicId = comicId) }
            }
            appComposable(route = "sign") { ProvideSharedElementHost { SignInScreen() } }
            appComposable(route = "download") { ProvideSharedElementHost { DownloadScreen() } }
            appComposable(
                route = "downloadComicDetail/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ProvideSharedElementHost { DownloadComicDetailScreen(id = id) }
            }
            appComposable(
                route = "localComicRead/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
                enterTransition = { motion.readerEnter() },
                exitTransition = { motion.readerExit() },
                popEnterTransition = { motion.readerPopEnter() },
                popExitTransition = { motion.readerPopExit() },
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ProvideSharedElementHost { ComicReadScreen(comicId = id, localOnly = true) }
            }
        }
            }
        }
    }
}

/**
 * 给目的地提供共享元素宿主与「共享封面是否处于返回过渡」标记。
 *
 * 子 transition 的父级就是导航宿主的 AnimatedContent transition，状态是这次过渡的起点与
 * 目标目的地；目标页在返回栈里排在起点页之前（或起点页已出栈）说明正在返回，此时共享
 * 封面不登记跨页飞行，只有点击漫画进入详情的前进过渡才播放。
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun AnimatedContentScope.ProvideSharedElementHost(content: @Composable () -> Unit) {
    val navController = LocalMainNavController.current
    val backStack by navController.currentBackStack.collectAsState()
    val navTransition = transition.parentTransition
    val returning = sharedCoverReturning(
        order = backStack.map { it.id },
        from = (navTransition?.currentState as? NavBackStackEntry)?.id,
        to = (navTransition?.targetState as? NavBackStackEntry)?.id,
    )
    CompositionLocalProvider(
        LocalSharedElementHost provides this,
        LocalSharedCoverReturning provides returning,
        content = content,
    )
}

val LocalMainNavController = staticCompositionLocalOf<NavHostController> {
    error("none")
}

private tailrec fun android.content.Context.findActivity(): android.app.Activity? {
    return when (this) {
        is android.app.Activity -> this
        is android.content.ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
