package com.par9uet.jm.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.par9uet.jm.ui.components.ChapterTile
import com.par9uet.jm.ui.components.CommonScaffold
import com.par9uet.jm.ui.components.ContentPhase
import com.par9uet.jm.ui.components.ContentStateCrossfade
import com.par9uet.jm.ui.components.EmptyState
import com.par9uet.jm.ui.components.ErrorState
import com.par9uet.jm.ui.viewModel.ComicDetailViewModel
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.store.ReadHistoryManager
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel

@Composable
fun ComicChapterScreen(
    currentChapterId: Int = -1,
    comicId: Int = -1,
    comicDetailViewModel: ComicDetailViewModel = koinActivityViewModel(),
    readHistoryManager: ReadHistoryManager = getKoin().get(),
    localSettingManager: LocalSettingManager = getKoin().get(),
) {
    val comicDetailState by comicDetailViewModel.comicDetailState.collectAsStateWithLifecycle()
    val comic = comicDetailState.data
    val comicChapterList = comic?.comicChapterList ?: listOf()
    val readHistory by readHistoryManager.readHistoryState.collectAsStateWithLifecycle()
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val readChapterIds = remember(comic, readHistory, localSetting.chapterReadingMemoryEnabled) {
        if (localSetting.chapterReadingMemoryEnabled) {
            comic?.let {
                readHistoryManager.readChapterIds(
                    readHistoryManager.historyKey(it, it.id),
                    readHistory
                )
            } ?: emptySet()
        } else {
            emptySet()
        }
    }
    val mainNavController = LocalMainNavController.current

    val gridState = rememberLazyGridState()
    val currentIndex = remember(comicChapterList, currentChapterId) {
        if (currentChapterId > 0) {
            comicChapterList.indexOfFirst { it.id == currentChapterId }
        } else -1
    }
    LaunchedEffect(currentIndex, comicChapterList.size) {
        if (currentIndex >= 0) {
            val spanCount = 4
            val targetRow = currentIndex / spanCount
            val scrollTarget = ((targetRow - 2).coerceAtLeast(0)) * spanCount
            gridState.scrollToItem(scrollTarget)
        }
    }

    CommonScaffold(title = "选择章节") {
        val phase = when {
            comicChapterList.isEmpty() && comicDetailState.isLoading -> ContentPhase.Loading
            comicChapterList.isEmpty() && comicDetailState.isError -> ContentPhase.Error
            comicChapterList.isEmpty() -> ContentPhase.Empty
            else -> ContentPhase.Content
        }
        ContentStateCrossfade(
            state = phase,
            modifier = Modifier.fillMaxSize(),
        ) { current ->
            when (current) {
                ContentPhase.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    }
                }

                ContentPhase.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        ErrorState(
                            message = comicDetailState.errorMsg?.ifBlank { "章节加载失败，请重试" }
                                ?: "章节加载失败，请重试",
                            onRetry = {
                                val targetId = if (comicId > 0) comicId else comic?.id ?: -1
                                if (targetId > 0) comicDetailViewModel.getComicDetail(targetId)
                            },
                        )
                    }
                }

                ContentPhase.Empty -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyState(
                            icon = Icons.Rounded.MenuBook,
                            title = "暂无可选章节",
                            description = "返回漫画详情后再试一次",
                        )
                    }
                }

                ContentPhase.Content -> {
                    LazyVerticalGrid(
                        state = gridState,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        columns = GridCells.Fixed(4)
                    ) {
                        itemsIndexed(comicChapterList, key = { _, item -> item.id }) { index, item ->
                            val read = item.id in readChapterIds
                            val isCurrent = localSetting.chapterReadingMemoryEnabled &&
                                currentChapterId > 0 && item.id == currentChapterId
                            ChapterTile(
                                text = "第${index + 1}话",
                                read = read,
                                current = isCurrent,
                                onClick = {
                                    mainNavController.navigate("comicRead/${item.id}")
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}
