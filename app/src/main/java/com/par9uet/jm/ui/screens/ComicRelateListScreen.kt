package com.par9uet.jm.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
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
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.ui.components.Comic
import com.par9uet.jm.ui.components.CommonScaffold
import com.par9uet.jm.ui.components.ContentPhase
import com.par9uet.jm.ui.components.ContentStateCrossfade
import com.par9uet.jm.ui.components.EmptyState
import com.par9uet.jm.ui.components.ErrorState
import com.par9uet.jm.ui.components.adaptiveComicGridCells
import com.par9uet.jm.ui.viewModel.ComicDetailViewModel
import com.par9uet.jm.ui.viewModel.ComicViewModel
import com.par9uet.jm.utils.filterBlockedComics
import com.par9uet.jm.utils.filterBlockedTags
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel

@Composable
fun ComicRelateListScreen(
    comicDetailViewModel: ComicDetailViewModel = koinActivityViewModel(),
    comicViewModel: ComicViewModel = koinActivityViewModel(),
    localSettingManager: LocalSettingManager = getKoin().get(),
) {
    val comicDetailState by comicDetailViewModel.comicDetailState.collectAsStateWithLifecycle()
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val blockedTagFilterState by comicViewModel.blockedTagFilterState.collectAsStateWithLifecycle()
    val blockedTags = localSetting.blockedTagList
    val blockedComicIds = localSetting.blockedComicList.map { it.id }
    val candidates = remember(comicDetailState.data, blockedTags, blockedComicIds) {
        comicDetailState.data?.relateComicList
            ?.filterBlockedTags(blockedTags)
            ?.filterBlockedComics(blockedComicIds)
            ?: emptyList()
    }
    val visibleComics = remember(candidates, blockedTagFilterState, blockedTags) {
        if (blockedTags.isEmpty()) {
            candidates
        } else {
            candidates.filter { comic -> comic.id in blockedTagFilterState.allowedIds }
        }
    }
    val resolving = blockedTags.isNotEmpty() && candidates.any { comic ->
        comic.id !in blockedTagFilterState.allowedIds && comic.id !in blockedTagFilterState.blockedIds
    }
    LaunchedEffect(candidates.map { it.id }, blockedTags) {
        comicViewModel.resolveBlockedTags(candidates)
    }

    CommonScaffold(title = "相关本子") {
        val phase = when {
            candidates.isEmpty() && comicDetailState.isLoading -> ContentPhase.Loading
            candidates.isEmpty() && comicDetailState.isError -> ContentPhase.Error
            visibleComics.isEmpty() && resolving -> ContentPhase.Loading
            visibleComics.isEmpty() -> ContentPhase.Empty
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
                            message = comicDetailState.errorMsg?.ifBlank { "相关推荐加载失败，请重试" }
                                ?: "相关推荐加载失败，请重试",
                            onRetry = {
                                val targetId = comicDetailState.data?.id ?: -1
                                if (targetId > 0) comicDetailViewModel.getComicDetail(targetId)
                            },
                        )
                    }
                }

                ContentPhase.Empty -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyState(
                            icon = Icons.Rounded.AutoAwesome,
                            title = "暂无相关漫画",
                            description = "这部作品暂时没有可推荐的相关内容",
                        )
                    }
                }

                ContentPhase.Content -> {
                    LazyVerticalGrid(
                        columns = adaptiveComicGridCells(),
                        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.Top),
                        horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.Start),
                        contentPadding = PaddingValues(16.dp),
                    ) {
                        items(
                            visibleComics,
                            key = { it.id },
                        ) {
                            Comic(comic = it)
                        }
                    }
                }
            }
        }
    }
}
