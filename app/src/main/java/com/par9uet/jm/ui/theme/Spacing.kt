package com.par9uet.jm.ui.theme

import androidx.compose.ui.unit.dp

object AppSpacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 20.dp
    val xxl = 24.dp
    val section = 32.dp
}

object AppSizes {
    val MinTouchTarget = 48.dp
    val IconDefault = 24.dp
    val IconBar = 22.dp
    val IconSmall = 20.dp
    val IconButton = 18.dp
    val IconChevron = 16.dp
    val TopBarHeight = 56.dp
    val SearchFieldHeight = 46.dp
    val PrimaryButtonHeight = 48.dp
    val SecondaryButtonHeight = 44.dp
    val SmallButtonHeight = 38.dp
    val ChipHeight = 34.dp
    val BottomBarHeight = 64.dp
    val ListRowHeight = 56.dp
    val ChapterTileHeight = 42.dp
    val PosterThumbWidth = 68.dp
    val PosterThumbHeight = 92.dp
}

object AppRadius {
    val poster = 10.dp
    val bigPoster = 14.dp
    val search = 12.dp
    val button = 14.dp
    val sheet = 28.dp
}

/** Tab 固定底栏高度（不含系统导航栏 inset）。 */
val AppBottomBarHeight = AppSizes.BottomBarHeight

/** 首页滚动时收起的底栏高度：只留图标，仍满足 48dp 触控热区。 */
val AppBottomBarCollapsedHeight = AppSizes.MinTouchTarget
