package com.par9uet.jm.ui.screens.tabScreen

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.par9uet.jm.R
import com.par9uet.jm.store.UserManager
import com.par9uet.jm.ui.components.LoginRequiredPlaceholder
import com.par9uet.jm.ui.navigation.AppNavHost
import com.par9uet.jm.ui.navigation.NavDirectionTracker
import com.par9uet.jm.ui.screens.HomeScreen
import com.par9uet.jm.ui.screens.LocalMainNavController
import com.par9uet.jm.ui.screens.UserCollectComicScreen
import com.par9uet.jm.ui.screens.UserScreen
import com.par9uet.jm.ui.screens.downloadScreen.DownloadScreen
import com.par9uet.jm.ui.theme.LocalAppMotion
import org.koin.compose.getKoin

@Composable
fun TabScreen(
    tabName: String,
    userManager: UserManager = getKoin().get(),
) {
    val tabNavController = rememberNavController()
    val motion = LocalAppMotion.current
    val mainNavController = LocalMainNavController.current
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val directionTracker = remember(tabNavController) { NavDirectionTracker() }
    val selectTab: (String) -> Unit = remember(tabNavController, directionTracker) {
        { route ->
            val from = tabNavController.currentBackStackEntry
            if (route != from?.destination?.route) {
                tabNavController.navigate(route) {
                    popUpTo(tabNavController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
                // Reusing an entry through popUpTo is still a Tab selection, not a Back action.
                directionTracker.recordTabSelection(from?.id, tabNavController.currentBackStackEntry?.id)
            }
        }
    }
    val isLogin by userManager.isLoginState.collectAsStateWithLifecycle()
    val density = LocalDensity.current
    val statusBarInset = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val navigationBarInset = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
    val homeBarsCollapse = rememberHomeBarsCollapseState(navigationBarInset)
    val userTitle = stringResource(R.string.user_title)
    val loginRequiredMessage = stringResource(R.string.tab_login_required)
    val userHeader: @Composable () -> Unit = remember(statusBarInset, userTitle) {
        { TabHeader(inset = statusBarInset, title = userTitle) }
    }
    val pageBackground = MaterialTheme.colorScheme.background

    // 切 Tab 时把收起进度复位，回到首页或收藏时底栏先完整显示，之后随滚动再收起；
    // TabScreen 自身重建（如从详情/阅读器返回）时跳过首次执行，保留已恢复的进度
    var lastRoute by remember { mutableStateOf(currentRoute) }
    LaunchedEffect(currentRoute) {
        val previous = lastRoute
        lastRoute = currentRoute
        if (previous != null && currentRoute != null && currentRoute != previous) {
            homeBarsCollapse.show()
        }
    }

    CompositionLocalProvider(
        LocalHomeBarsCollapseState provides homeBarsCollapse,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBackground)
        ) {
            val useNavigationRail = maxWidth >= 700.dp
            val showBottomBar = !useNavigationRail
            // 底栏收起在首页与收藏页启用，其他 Tab 与宽屏侧栏保持完整形态
            val barsCollapseActive = (currentRoute == "home" || currentRoute == "collect") && !useNavigationRail
            // 收起进度在布局阶段读取，这里只在「是否已收到底」翻转时重组
            val barsCollapsed = barsCollapseActive && homeBarsCollapse.collapsed
            // 内容底部避让：胶囊收起后只留系统导航栏 inset，其余时候按胶囊遮挡高度避让，
            // 拖动过程中不反复改内边距
            val bottomContentPadding = when {
                useNavigationRail -> 0.dp
                barsCollapsed -> navigationBarInset
                else -> TabCapsuleClearance + navigationBarInset
            }
            CompositionLocalProvider(LocalTabBottomContentPadding provides bottomContentPadding) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavigationRail) {
                            NavigationRailComponent(currentRoute = currentRoute, onNavigate = selectTab)
                        }
                        AppNavHost(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(pageBackground),
                            navController = tabNavController,
                            enterTransition = { motion.tabEnter() },
                            exitTransition = { motion.tabExit() },
                            popEnterTransition = { motion.tabPopEnter() },
                            popExitTransition = { motion.tabPopExit() },
                            directionTracker = directionTracker,
                            startDestination = tabName
                        ) {
                            appComposable("home") {
                                Box(modifier = Modifier.fillMaxSize().background(pageBackground)) {
                                    HomeScreen()
                                }
                            }
                            appComposable("user") {
                                CompositionLocalProvider(LocalTabHeader provides userHeader) {
                                    Box(modifier = Modifier.fillMaxSize().background(pageBackground)) {
                                        UserScreen()
                                    }
                                }
                            }
                            appComposable("collect") {
                                Box(modifier = Modifier.fillMaxSize().background(pageBackground)) {
                                    AnimatedContent(
                                        targetState = isLogin,
                                        transitionSpec = { motion.contentCrossfade() },
                                        label = "collectTabLoginState",
                                    ) { loggedIn ->
                                        if (loggedIn) {
                                        UserCollectComicScreen(useScaffold = false)
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .statusBarsPadding()
                                                .padding(bottom = bottomContentPadding)
                                        ) {
                                            LoginRequiredPlaceholder(
                                                message = loginRequiredMessage,
                                                onLogin = { mainNavController.navigate("login") },
                                            )
                                        }
                                    }
                                    }
                                }
                            }
                            appComposable("download") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(pageBackground)
                                        .statusBarsPadding()
                                ) {
                                    DownloadScreen(useScaffold = false)
                                }
                            }
                        }
                    }
                    if (showBottomBar) {
                        BottomNavigationBarComponent(
                            inset = navigationBarInset,
                            currentRoute = currentRoute,
                            onNavigate = selectTab,
                            progress = { if (barsCollapseActive) homeBarsCollapse.progress else 0f },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
    }
}

/**
 * Tab 壳内页面底部需要避让的高度：系统导航栏 inset 加上悬浮胶囊遮住的最小高度
 * （[TabCapsuleClearance]）；胶囊收起后只剩系统导航栏 inset，宽屏侧栏或独立页面为 0。
 */
val LocalTabBottomContentPadding = compositionLocalOf<Dp> { 0.dp }
