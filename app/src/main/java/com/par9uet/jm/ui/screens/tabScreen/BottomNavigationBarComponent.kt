package com.par9uet.jm.ui.screens.tabScreen

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.par9uet.jm.R
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.ui.theme.AppBottomBarCollapsedHeight
import com.par9uet.jm.ui.theme.AppBottomBarHeight
import com.par9uet.jm.ui.theme.AppSizes
import com.par9uet.jm.ui.theme.ExtendedTheme
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionEasing
import org.koin.compose.getKoin

@Immutable
private class AppNavItem(
    val route: String,
    val label: String,
    val iconRes: Int? = null,
    val icon: ImageVector? = null,
)

@Composable
private fun buildNavItems(showAiEntry: Boolean): List<AppNavItem> = buildList {
    add(AppNavItem("home", stringResource(R.string.nav_home), iconRes = R.drawable.home_icon))
    if (showAiEntry) add(AppNavItem("ai", stringResource(R.string.nav_ai), icon = Icons.Rounded.Psychology))
    add(AppNavItem("collect", stringResource(R.string.nav_collect), icon = Icons.Filled.Bookmark))
    add(AppNavItem("download", stringResource(R.string.nav_download), icon = Icons.Rounded.Download))
    add(AppNavItem("user", stringResource(R.string.nav_user), iconRes = R.drawable.person_icon))
}

@Composable
fun BottomNavigationBarComponent(
    inset: Dp,
    modifier: Modifier = Modifier,
    collapsed: Boolean = false,
    localSettingManager: LocalSettingManager = getKoin().get(),
) {
    val motion = LocalAppMotion.current
    val barHeight by animateDpAsState(
        targetValue = if (collapsed) AppBottomBarCollapsedHeight else AppBottomBarHeight,
        animationSpec = tween(durationMillis = motion.enterMs, easing = motionEasing),
        label = "bottomBarHeight",
    )
    val tabNavController = LocalTabNavController.current
    val backStackEntryState by tabNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntryState?.destination?.route
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    if (currentRoute == "login") return

    val onNavigate: (String) -> Unit = remember(tabNavController, currentRoute) {
        { name ->
            if (name != currentRoute) {
                tabNavController.navigate(name) {
                    popUpTo(tabNavController.graph.findStartDestination().id) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }
    }
    val items = buildNavItems(localSetting.showAiEntry)
    val colors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = ExtendedTheme.colors.textTertiary,
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(barHeight),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onNavigate(item.route) },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .semantics { contentDescription = item.label },
                        icon = {
                            NavIcon(item = item, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        label = if (collapsed) {
                            null
                        } else {
                            {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                )
                            }
                        },
                        alwaysShowLabel = !collapsed,
                        colors = colors,
                    )
                }
            }
        }
    }
}

@Composable
private fun NavIcon(item: AppNavItem, tint: androidx.compose.ui.graphics.Color) {
    val vector = item.icon
    val res = item.iconRes
    when {
        vector != null -> Icon(
            imageVector = vector,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(AppSizes.IconBar),
        )
        res != null -> Icon(
            painter = painterResource(res),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(AppSizes.IconBar),
        )
    }
}

@Composable
fun NavigationRailComponent(
    localSettingManager: LocalSettingManager = getKoin().get()
) {
    val tabNavController = LocalTabNavController.current
    val backStackEntryState by tabNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntryState?.destination?.route
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()

    fun navigate(name: String) {
        if (name == currentRoute) return
        tabNavController.navigate(name) {
            popUpTo(tabNavController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navMainLabel = stringResource(R.string.nav_main)
    val items = buildNavItems(localSetting.showAiEntry)
    val itemColors = NavigationRailItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = ExtendedTheme.colors.textTertiary,
    )

    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.semantics { contentDescription = navMainLabel },
    ) {
        items.forEach { item ->
            val selected = currentRoute == item.route
            NavigationRailItem(
                colors = itemColors,
                selected = selected,
                onClick = { navigate(item.route) },
                icon = {
                    NavIcon(item = item, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                },
                label = {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        maxLines = 1,
                    )
                },
                alwaysShowLabel = true,
                modifier = Modifier.semantics { contentDescription = item.label },
            )
        }
    }
}
