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
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.par9uet.jm.ui.components.LocalSharedCoverReturning
import com.par9uet.jm.ui.components.LocalSharedElementHost
import com.par9uet.jm.ui.components.LocalSharedTransitionScope
import com.par9uet.jm.ui.components.sharedCoverReturning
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
                NavHost(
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
            composable(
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
            composable("login") { ProvideSharedElementHost { LoginScreen() } }
            composable(route = "userCollectComic") { ProvideSharedElementHost { UserCollectComicScreen() } }
            composable(route = "userHistoryComic") { ProvideSharedElementHost { UserHistoryComicScreen() } }
            composable(route = "userHistoryComment") { ProvideSharedElementHost { UserHistoryCommentScreen() } }
            composable(route = "appLocalSetting") { ProvideSharedElementHost { LocalSettingScreen() } }
            composable(route = "dohSetting") { ProvideSharedElementHost { DohSettingScreen() } }
            composable(route = "routeLatency") { ProvideSharedElementHost { RouteLatencyScreen() } }
            composable(route = "appLockSetting") { ProvideSharedElementHost { AppLockSettingScreen() } }
            composable(route = "colorPalette") { ProvideSharedElementHost { ColorPaletteScreen() } }
            composable(route = "blockedTags") { ProvideSharedElementHost { BlockedTagsScreen() } }
            composable(route = "accountBlockedTags") { ProvideSharedElementHost { AccountBlockedTagsScreen() } }
            composable(route = "commentFilterSetting") { ProvideSharedElementHost { CommentFilterSettingScreen() } }
            composable(route = "about") { ProvideSharedElementHost { AboutScreen() } }
            composable(route = "checkUpdate") { ProvideSharedElementHost { CheckUpdateScreen() } }
            composable(route = "logViewer") { ProvideSharedElementHost { LogViewerScreen() } }
            composable(route = "cacheCleanup") { ProvideSharedElementHost { CacheCleanupScreen() } }
            composable(route = "backupRestore") { ProvideSharedElementHost { BackupRestoreScreen() } }
            composable(
                route = "comicDetail/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ProvideSharedElementHost { ComicDetailScreen(id = id) }
            }
            composable(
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
            composable(
                route = "comicRelate/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ProvideSharedElementHost { ComicRelateListScreen(/*comicId = id*/) }
            }
            composable(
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
            composable(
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
            composable(route = "extractCode") { ProvideSharedElementHost { ExtractCodeScreen() } }
            composable(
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
            composable(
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
            composable(route = "comicRecommend") { ProvideSharedElementHost { ComicWeekRecommendScreen() } }
            composable(
                route = "comment/{comicId}",
                arguments = listOf(
                    navArgument(name = "comicId") { type = NavType.IntType }
                ),
            ) { backStackEntry ->
                val comicId = backStackEntry.arguments?.getInt("comicId") ?: -1
                ProvideSharedElementHost { ComicCommentScreen(comicId = comicId) }
            }
            composable(route = "sign") { ProvideSharedElementHost { SignInScreen() } }
            composable(route = "download") { ProvideSharedElementHost { DownloadScreen() } }
            composable(
                route = "downloadComicDetail/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ProvideSharedElementHost { DownloadComicDetailScreen(id = id) }
            }
            composable(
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
 * 子 transition 的父级就是 NavHost 的 AnimatedContent transition，状态是这次过渡的起点与
 * 目标目的地；目标页在返回栈里排在起点页之前（或起点页已出栈）说明正在返回，共享封面
 * 改用与页面 pop 过渡一致的线性时长，跟随 SeekableTransitionState 的手势进度。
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
