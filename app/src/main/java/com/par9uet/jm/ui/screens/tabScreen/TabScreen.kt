package com.par9uet.jm.ui.screens.tabScreen

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.par9uet.jm.R
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.store.UserManager
import com.par9uet.jm.ui.components.LoginRequiredPlaceholder
import com.par9uet.jm.ui.screens.AiChatScreen
import com.par9uet.jm.ui.screens.HomeScreen
import com.par9uet.jm.ui.screens.LocalMainNavController
import com.par9uet.jm.ui.screens.UserCollectComicScreen
import com.par9uet.jm.ui.screens.UserScreen
import com.par9uet.jm.ui.screens.downloadScreen.DownloadScreen
import com.par9uet.jm.ui.theme.AppBottomBarCollapsedHeight
import com.par9uet.jm.ui.theme.AppBottomBarHeight
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionEasing
import org.koin.compose.getKoin

@Composable
fun TabScreen(
    tabName: String,
    userManager: UserManager = getKoin().get(),
    localSettingManager: LocalSettingManager = getKoin().get()
) {
    val tabNavController = rememberNavController()
    val homeBarsCollapse = remember { HomeBarsCollapseState() }
    val motion = LocalAppMotion.current
    val mainNavController = LocalMainNavController.current
    val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isLogin by userManager.isLoginState.collectAsStateWithLifecycle(false)
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val density = LocalDensity.current
    val imeVisible = WindowInsets.ime.getBottom(density) > 0
    val statusBarInset = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
    val navigationBarInset = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
    LaunchedEffect(localSetting.showAiEntry, currentRoute) {
        if (!localSetting.showAiEntry && currentRoute == "ai") {
            tabNavController.navigate("home") {
                popUpTo("ai") { inclusive = true }
            }
        }
    }
    val userTitle = stringResource(R.string.user_title)
    val loginRequiredMessage = stringResource(R.string.tab_login_required)
    val userHeader: @Composable () -> Unit = remember(statusBarInset, userTitle) {
        { TabHeader(inset = statusBarInset, title = userTitle) }
    }
    val pageBackground = MaterialTheme.colorScheme.background

    CompositionLocalProvider(
        LocalTabNavController provides tabNavController,
        LocalHomeBarsCollapseState provides homeBarsCollapse,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(pageBackground)
        ) {
            val useNavigationRail = maxWidth >= 700.dp
            val hideBottomBar = currentRoute == "ai" && imeVisible
            val showBottomBar = !useNavigationRail && !hideBottomBar
            // 底栏收缩只在首页启用，其他 Tab 与宽屏侧栏保持完整形态
            val bottomBarCollapsed = currentRoute == "home" &&
                !useNavigationRail &&
                homeBarsCollapse.collapsed
            val bottomBarHeight by animateDpAsState(
                targetValue = if (bottomBarCollapsed) {
                    AppBottomBarCollapsedHeight
                } else {
                    AppBottomBarHeight
                },
                animationSpec = tween(durationMillis = motion.enterMs, easing = motionEasing),
                label = "tabBottomBarHeight",
            )
            val bottomContentPadding = if (useNavigationRail) 0.dp else bottomBarHeight + navigationBarInset
            CompositionLocalProvider(LocalTabBottomContentPadding provides bottomContentPadding) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavigationRail) {
                            NavigationRailComponent()
                        }
                        NavHost(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .background(pageBackground),
                            navController = tabNavController,
                            enterTransition = { motion.tabEnter() },
                            exitTransition = { motion.tabExit() },
                            popEnterTransition = { motion.tabEnter() },
                            popExitTransition = { motion.tabExit() },
                            startDestination = tabName
                        ) {
                            composable("home") {
                                Box(modifier = Modifier.fillMaxSize().background(pageBackground)) {
                                    HomeScreen()
                                }
                            }
                            composable("user") {
                                CompositionLocalProvider(LocalTabHeader provides userHeader) {
                                    Box(modifier = Modifier.fillMaxSize().background(pageBackground)) {
                                        UserScreen()
                                    }
                                }
                            }
                            composable("ai") {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(pageBackground)
                                        .statusBarsPadding()
                                        .padding(
                                            bottom = if (showBottomBar) {
                                                AppBottomBarHeight + navigationBarInset
                                            } else {
                                                0.dp
                                            }
                                        )
                                ) {
                                    AiChatScreen()
                                }
                            }
                            composable("collect") {
                                Box(modifier = Modifier.fillMaxSize().background(pageBackground)) {
                                    if (isLogin) {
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
                            composable("download") {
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
                            collapsed = bottomBarCollapsed,
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }
    }
}

val LocalTabNavController = staticCompositionLocalOf<NavHostController> {
    error("none")
}

/** Tab 壳内页面底部需要避让固定底栏的高度（已含系统导航栏 inset）；宽屏侧栏或独立页面为 0。 */
val LocalTabBottomContentPadding = compositionLocalOf<Dp> { 0.dp }
