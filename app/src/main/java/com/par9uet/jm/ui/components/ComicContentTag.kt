package com.par9uet.jm.ui.components

import android.net.Uri
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.par9uet.jm.ui.screens.LocalMainNavController
import com.par9uet.jm.ui.theme.ExtendedTheme

// 搜索结果页的路由统一在这里拼，mainTag / backToOrigin 两个参数始终显式带上
fun comicSearchResultRoute(
    label: String,
    mainTag: Int = 0,
    backToOrigin: Boolean = false,
): String =
    "comicSearchResult/${Uri.encode(label.trim())}?mainTag=$mainTag&backToOrigin=$backToOrigin"

// 标签入口：搜索结果页返回时直接回来源页，不再落回搜索编辑页
fun comicTagSearchRoute(label: String): String =
    comicSearchResultRoute(label, mainTag = 3, backToOrigin = true)

@Composable
fun ComicContentTag(label: String) {
    val mainNavController = LocalMainNavController.current
    AssistChip(
        border = null,
        colors = AssistChipDefaults.assistChipColors(
            containerColor = ExtendedTheme.colors.contentTag.colorContainer
        ),
        onClick = {
            mainNavController.navigate(comicTagSearchRoute(label))
        },
        label = {
            Text(
                text = label,
            )
        })
}
