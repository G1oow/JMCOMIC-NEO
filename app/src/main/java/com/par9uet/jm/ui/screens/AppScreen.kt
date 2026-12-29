package com.par9uet.jm.ui.screens

import androidx.compose.animation.AnimatedContentScope
import androidx.compose.animation.EnterExitState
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
import com.par9uet.jm.ui.components.LocalSharedCoverSuspended
import com.par9uet.jm.ui.components.LocalSharedElementHost
import com.par9uet.jm.ui.components.LocalSharedTransitionScope
import com.par9uet.jm.ui.components.sharedCoverSuspended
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
                ProvideSharedElementHost(backStackEntry) { TabScreen(tabName = tabName) }
            }
            composable("login") { LoginScreen() }
            composable(route = "userCollectComic") { entry ->
                ProvideSharedElementHost(entry) { UserCollectComicScreen() }
            }
            composable(route = "userHistoryComic") { entry ->
                ProvideSharedElementHost(entry) { UserHistoryComicScreen() }
            }
            composable(route = "userHistoryComment") { UserHistoryCommentScreen() }
            composable(route = "appLocalSetting") { LocalSettingScreen() }
            composable(route = "dohSetting") { DohSettingScreen() }
            composable(route = "routeLatency") { RouteLatencyScreen() }
            composable(route = "appLockSetting") { AppLockSettingScreen() }
            composable(route = "colorPalette") { ColorPaletteScreen() }
            composable(route = "blockedTags") { BlockedTagsScreen() }
            composable(route = "accountBlockedTags") { AccountBlockedTagsScreen() }
            composable(route = "commentFilterSetting") { CommentFilterSettingScreen() }
            composable(route = "about") { AboutScreen() }
            composable(route = "checkUpdate") { CheckUpdateScreen() }
            composable(route = "logViewer") { LogViewerScreen() }
            composable(route = "cacheCleanup") { CacheCleanupScreen() }
            composable(route = "backupRestore") { BackupRestoreScreen() }
            composable(
                route = "comicDetail/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ProvideSharedElementHost(backStackEntry) { ComicDetailScreen(id = id) }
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
                ComicChapterScreen(currentChapterId = currentChapterId, comicId = id)
            }
            composable(
                route = "comicRelate/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ProvideSharedElementHost(backStackEntry) { ComicRelateListScreen(/*comicId = id*/) }
            }
            composable(
                route = "comicRead/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
                enterTransition = { motion.readerEnter() },
                exitTransition = { motion.readerExit() },
                popEnterTransition = { motion.readerEnter() },
                popExitTransition = { motion.readerExit() },
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ComicReadScreen(comicId = id)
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
                ComicSearchScreen(
                    initialSearchContent = searchContent,
                    initialMainTag = mainTag,
                )
            }
            composable(route = "extractCode") { ExtractCodeScreen() }
            composable(
                route = "comicSearchResult/{searchContent}?mainTag={mainTag}&backToOrigin={backToOrigin}",
                arguments = listOf(
                    navArgument(name = "searchContent") { type = NavType.StringType },
                    navArgument(name = "mainTag") {
                        type = NavType.IntType
                        defaultValue = 0
                    },
                    navArgument(name = "backToOrigin") {
                        type = NavType.BoolType
                        defaultValue = false
                    },
                ),
            ) { backStackEntry ->
                val searchContent = backStackEntry.arguments?.getString("searchContent") ?: ""
                val mainTag = backStackEntry.arguments?.getInt("mainTag") ?: 0
                val backToOrigin = backStackEntry.arguments?.getBoolean("backToOrigin") ?: false
                LaunchedEffect(searchContent, mainTag) {
                    comicViewModel.changeSearchComicContent(searchContent, mainTag)
                }
                ProvideSharedElementHost(backStackEntry) { ComicSearchResultScreen(backToOrigin = backToOrigin) }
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
                ProvideSharedElementHost(backStackEntry) {
                    ComicRankingScreen(
                        targetType = backStackEntry.arguments?.getString("targetType").orEmpty(),
                        targetValue = backStackEntry.arguments?.getString("targetValue").orEmpty(),
                        periodValue = backStackEntry.arguments?.getString("period") ?: "week",
                    )
                }
            }
            composable(route = "comicRecommend") { entry ->
                ProvideSharedElementHost(entry) { ComicWeekRecommendScreen() }
            }
            composable(
                route = "comment/{comicId}",
                arguments = listOf(
                    navArgument(name = "comicId") { type = NavType.IntType }
                ),
            ) { backStackEntry ->
                val comicId = backStackEntry.arguments?.getInt("comicId") ?: -1
                ComicCommentScreen(comicId = comicId)
            }
            composable(route = "sign") { SignInScreen() }
            composable(route = "download") { DownloadScreen() }
            composable(
                route = "downloadComicDetail/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                DownloadComicDetailScreen(id = id)
            }
            composable(
                route = "localComicRead/{id}",
                arguments = listOf(
                    navArgument(name = "id") { type = NavType.IntType; defaultValue = -1 }
                ),
                enterTransition = { motion.readerEnter() },
                exitTransition = { motion.readerExit() },
                popEnterTransition = { motion.readerEnter() },
                popExitTransition = { motion.readerExit() },
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getInt("id") ?: -1
                ComicReadScreen(comicId = id, localOnly = true)
            }
        }
            }
        }
    }
}

/**
 * 给目的地提供共享元素宿主与「共享封面是否暂停」标记。
 *
 * 预测性返回预览时，上一页已经以 PreEnter 状态进场、但返回栈还没有出栈（栈顶仍是上一层），
 * 这时共享封面要留在原页，等返回确认出栈后再飞。
 */
@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
private fun AnimatedContentScope.ProvideSharedElementHost(
    entry: NavBackStackEntry,
    content: @Composable () -> Unit,
) {
    val navController = LocalMainNavController.current
    val backStack by navController.currentBackStack.collectAsState()
    val suspended = sharedCoverSuspended(
        isTopEntry = backStack.lastOrNull()?.id == entry.id,
        entering = transition.currentState == EnterExitState.PreEnter,
    )
    CompositionLocalProvider(
        LocalSharedElementHost provides this,
        LocalSharedCoverSuspended provides suspended,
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
