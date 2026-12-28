package com.par9uet.jm.ui.screens.tabScreen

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
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.par9uet.jm.R
import com.par9uet.jm.ui.theme.AppBottomBarHeight
import com.par9uet.jm.ui.theme.AppSizes
import com.par9uet.jm.ui.theme.ExtendedTheme
import kotlin.math.roundToInt

@Immutable
private class AppNavItem(
    val route: String,
    val label: String,
    val iconRes: Int? = null,
    val icon: ImageVector? = null,
)

@Composable
private fun buildNavItems(): List<AppNavItem> = buildList {
    add(AppNavItem("home", stringResource(R.string.nav_home), iconRes = R.drawable.home_icon))
    add(AppNavItem("collect", stringResource(R.string.nav_collect), icon = Icons.Filled.Bookmark))
    add(AppNavItem("download", stringResource(R.string.nav_download), icon = Icons.Rounded.Download))
    add(AppNavItem("user", stringResource(R.string.nav_user), iconRes = R.drawable.person_icon))
}

/**
 * 悬浮底栏。[progress] 为收起进度（0f 完全展开，1f 完全收起），在布局阶段读取。
 *
 * 收起时槽位从「整栏 + 导航栏」缩到只剩系统导航栏，栏体同步滑出屏幕底部，完全收进去后不可见；
 * 只动内容区底边、顶部边界不动，所以拖动过程中列表内容不会整体位移。
 */
@Composable
fun BottomNavigationBarComponent(
    inset: Dp,
    progress: () -> Float,
    modifier: Modifier = Modifier,
) {
    val tabNavController = LocalTabNavController.current
    val backStackEntryState by tabNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntryState?.destination?.route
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
    val items = buildNavItems()
    val colors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.primary,
        selectedTextColor = MaterialTheme.colorScheme.onSurface,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = ExtendedTheme.colors.textTertiary,
    )
    val density = LocalDensity.current
    val insetPx = with(density) { inset.roundToPx() }

    SubcomposeLayout(modifier = modifier.fillMaxWidth()) { constraints ->
        val placeables = subcompose(BOTTOM_BAR_CONTENT) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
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
                            .height(AppBottomBarHeight),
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
                                label = {
                                    Text(
                                        text = item.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                    )
                                },
                                alwaysShowLabel = true,
                                colors = colors,
                            )
                        }
                    }
                }
            }
        }.map { it.measure(Constraints(maxWidth = constraints.maxWidth)) }

        val contentHeight = placeables.maxOfOrNull { it.height } ?: 0
        val barHeight = (contentHeight - insetPx).coerceAtLeast(0)
        val p = progress().coerceIn(0f, 1f)
        val slotHeight = (insetPx + barHeight * (1f - p)).roundToInt()
        // 栏体随槽位一起往下滑出屏幕：p=1 时槽位只剩导航栏高度，栏体整块落在屏幕之外
        val barTop = slotHeight - (contentHeight * (1f - p)).roundToInt()
        layout(constraints.maxWidth, slotHeight) {
            placeables.forEach { it.placeRelative(0, barTop) }
        }
    }
}

private const val BOTTOM_BAR_CONTENT = "bottomBarContent"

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
fun NavigationRailComponent() {
    val tabNavController = LocalTabNavController.current
    val backStackEntryState by tabNavController.currentBackStackEntryAsState()
    val currentRoute = backStackEntryState?.destination?.route

    fun navigate(name: String) {
        if (name == currentRoute) return
        tabNavController.navigate(name) {
            popUpTo(tabNavController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val navMainLabel = stringResource(R.string.nav_main)
    val items = buildNavItems()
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
