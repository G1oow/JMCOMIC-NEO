package com.par9uet.jm.ui.components

import android.net.Uri
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.par9uet.jm.ui.screens.LocalMainNavController
import com.par9uet.jm.ui.theme.ExtendedTheme

// 搜索结果页的路由统一在这里拼，mainTag 始终显式带上；返回统一 pop 回返回栈上一页
fun comicSearchResultRoute(
    label: String,
    mainTag: Int = 0,
): String =
    "comicSearchResult/${Uri.encode(label.trim())}?mainTag=$mainTag"

// 搜索编辑页的路由：从非搜索入口（排行榜「普通搜索」）进结果页前先压入编辑页，
// 返回结果页时 pop 到的就是编辑页，预测性返回预览与实际落点一致
fun comicSearchEditorRoute(
    searchContent: String = "",
    mainTag: Int = 0,
): String =
    "comicSearch?searchContent=${Uri.encode(searchContent)}&mainTag=$mainTag"

// 标签入口：搜索结果页返回时直接回来源页
fun comicTagSearchRoute(label: String): String =
    comicSearchResultRoute(label, mainTag = 3)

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
