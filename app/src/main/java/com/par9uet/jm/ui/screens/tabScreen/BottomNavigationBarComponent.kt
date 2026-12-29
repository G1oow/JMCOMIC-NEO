package com.par9uet.jm.ui.screens.tabScreen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.par9uet.jm.R
import com.par9uet.jm.ui.theme.AppSizes
import com.par9uet.jm.ui.theme.ExtendedTheme
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionStandardEasing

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
 * 悬浮胶囊底栏：图标挤成一组塞进 stadium 胶囊里，选中项用淡强调色 pill 铺满槽位。
 *
 * 胶囊不占布局：内容铺到屏幕底部，胶囊盖在上面。收起时只用 [graphicsLayer] 把胶囊平移出屏幕，
 * 不改页面高度、也不牵动内容测量；[progress] 为收起进度（0f 完全展开，1f 完全收起），
 * 在绘制阶段读取，进度变化只重绘不重组。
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

    // 稳定回调：每次重组给底栏塞新 lambda 会让每个入口白白重组一次。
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
    val travelPx = with(LocalDensity.current) { capsuleTravel(inset).toPx() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = TabCapsuleSideMargin,
                end = TabCapsuleSideMargin,
                bottom = inset + TabCapsuleBottomMargin,
            ),
        contentAlignment = Alignment.Center,
    ) {
        val outlineVariant = MaterialTheme.colorScheme.outlineVariant
        // 描边色只算一次：每次重组 copy() 都会生成新 Color，让 Surface 白白重建。
        val borderColor = remember(outlineVariant) { outlineVariant.copy(alpha = 0.45f) }
        Surface(
            modifier = Modifier
                .widthIn(max = TabCapsuleMaxWidth)
                .graphicsLayer { translationY = progress().coerceIn(0f, 1f) * travelPx },
            shape = TabCapsuleStadium,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 3.dp,
            shadowElevation = 6.dp,
            border = BorderStroke(1.dp, borderColor),
        ) {
            CapsuleNavRow(items = items, currentRoute = currentRoute, onNavigate = onNavigate)
        }
    }
}

@Composable
private fun CapsuleNavRow(
    items: List<AppNavItem>,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
) {
    val selectedIndex = items.indexOfFirst { it.route == currentRoute }.coerceAtLeast(0)
    val colorScheme = MaterialTheme.colorScheme
    val motion = LocalAppMotion.current
    // 颜色只算一次：copy() 每次重组都会生成新的 Color，让修饰符白白重建。
    val pillColor = remember(colorScheme.primary) { colorScheme.primary.copy(alpha = 0.13f) }
    // 选中 pill 在槽位之间弹簧滑动，系统关闭动画时立即切换。
    val pillOffset by animateDpAsState(
        targetValue = TabCapsuleSlotWidth * selectedIndex,
        animationSpec = if (motion.enabled) {
            spring(dampingRatio = 0.86f, stiffness = 900f)
        } else {
            snap()
        },
        label = "capsuleSelectedPill",
    )
    Box(modifier = Modifier.padding(horizontal = TabCapsuleInnerInset)) {
        // pill 只占槽高、上下让出内边距；触控槽则铺满胶囊全高，热区不小于 48dp 又不放大胶囊。
        Box(
            modifier = Modifier
                .offset(x = pillOffset, y = TabCapsuleInnerInset)
                .size(width = TabCapsuleSlotWidth, height = TabCapsuleItemHeight)
                .clip(TabCapsuleStadium)
                .background(pillColor)
        )
        Row(modifier = Modifier.selectableGroup()) {
            items.forEachIndexed { index, item ->
                val isSelected = index == selectedIndex
                // 图标颜色跟着 pill 一起过渡，避免切换时颜色瞬跳。
                val tint by animateColorAsState(
                    targetValue = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant,
                    animationSpec = if (motion.enabled) {
                        tween(durationMillis = motion.exitMs, easing = motionStandardEasing)
                    } else {
                        snap()
                    },
                    label = "capsuleIconTint",
                )
                Box(
                    modifier = Modifier
                        .size(width = TabCapsuleSlotWidth, height = TabCapsuleHeight)
                        .semantics { contentDescription = item.label }
                        // 不要点击水波纹：选中 pill 的滑动本身就是反馈，多一层涟漪反而重。
                        // 必须配合 Role.Tab：Compose 只在 role 为 Tab 时把 selected 映射成无障碍节点的
                        // isSelected，否则会退化成 checkable/checked，读屏不播报「已选中」。
                        .selectable(
                            selected = isSelected,
                            interactionSource = null,
                            indication = null,
                            role = Role.Tab,
                            onClick = { onNavigate(item.route) },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    NavIcon(item = item, tint = tint)
                }
            }
        }
    }
}

@Composable
private fun NavIcon(item: AppNavItem, tint: Color) {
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

/** 胶囊内单个入口的槽高：选中 pill 也是这个高度，图标在其中居中。 */
private val TabCapsuleItemHeight = 40.dp

/** 胶囊左右内边距；上下同量内边距由 48dp 触控槽让出。 */
private val TabCapsuleInnerInset = 4.dp

/** 单个入口槽宽：由槽高派生，改高时选中 pill 的胖瘦比例不漂移。 */
private val TabCapsuleSlotWidth = TabCapsuleItemHeight * 1.6f

/** 胶囊高度（48dp），同时是单个入口的触控槽高：槽位本身已满足 48dp 最小热区。 */
internal val TabCapsuleHeight = TabCapsuleItemHeight + TabCapsuleInnerInset * 2

/** 胶囊距屏幕左右与底缘的外边距。 */
private val TabCapsuleSideMargin = 12.dp

internal val TabCapsuleBottomMargin = 8.dp

/** 宽屏下胶囊不铺满，居中悬浮。 */
private val TabCapsuleMaxWidth = 420.dp

/** 全高一半的圆角（stadium）。 */
private val TabCapsuleStadium = RoundedCornerShape(percent = 50)

/**
 * 底栏悬浮时盖住内容的最低高度（胶囊高 + 底部外边距，不含系统导航栏 inset）。
 * 内容区按它避让，列表最后一行、空态与回到顶部按钮都不会被胶囊挡住。
 */
val TabCapsuleClearance = TabCapsuleHeight + TabCapsuleBottomMargin

/** 收起行程：胶囊整体移出屏幕底部所需的下移距离。 */
internal fun capsuleTravel(inset: Dp): Dp = TabCapsuleHeight + inset + TabCapsuleBottomMargin * 2
