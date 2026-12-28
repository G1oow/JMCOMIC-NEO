package com.par9uet.jm.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.par9uet.jm.store.HistorySearchManager
import com.par9uet.jm.ui.components.AppSearchInputField
import com.par9uet.jm.ui.components.ComicSearchHistoryTag
import com.par9uet.jm.ui.components.CommonScaffold
import com.par9uet.jm.ui.components.ContentPhase
import com.par9uet.jm.ui.components.ContentStateCrossfade
import com.par9uet.jm.ui.components.EmptyState
import com.par9uet.jm.ui.components.SectionHeader
import com.par9uet.jm.ui.components.comicSearchResultRoute
import com.par9uet.jm.ui.viewModel.ComicViewModel
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ComicSearchScreen(
    initialSearchContent: String = "",
    initialMainTag: Int = 0,
    comicViewModel: ComicViewModel = koinActivityViewModel(),
    historySearchManager: HistorySearchManager = getKoin().get(),
) {
    val mainNavController = LocalMainNavController.current
    val focusRequester = remember { FocusRequester() }
    val searchComicFilterState by comicViewModel.searchComicFilterState.collectAsStateWithLifecycle()
    val effectiveSearchContent = searchComicFilterState.searchContent.ifBlank { initialSearchContent }
    val editableInitialContent = remember(effectiveSearchContent) { effectiveSearchContent.trim() }
    val textFieldState = rememberTextFieldState(initialText = editableInitialContent)
    val historySearchState by historySearchManager.historySearchState.collectAsStateWithLifecycle()

    fun search(text: String) {
        val query = text.trim()
        if (query.isBlank()) return
        historySearchManager.addItem(query)
        mainNavController.navigate(
            comicSearchResultRoute(query, mainTag = initialMainTag)
        )
    }

    LaunchedEffect(editableInitialContent) {
        if (textFieldState.text.toString() != editableInitialContent) {
            textFieldState.edit { replace(0, length, editableInitialContent) }
        }
        focusRequester.requestFocus()
    }

    CommonScaffold(title = "搜索") {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .fillMaxWidth()
                .imePadding(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                AppSearchInputField(
                    textFieldState = textFieldState,
                    focusRequester = focusRequester,
                    onSearch = { search(textFieldState.text.toString()) },
                )
            }
            item {
                SectionHeader(
                    title = "搜索历史",
                    actionLabel = if (historySearchState.isNotEmpty()) "清空" else null,
                    onAction = if (historySearchState.isNotEmpty()) {
                        { historySearchManager.clear() }
                    } else {
                        null
                    },
                )
            }
            item {
                ContentStateCrossfade(
                    state = if (historySearchState.isEmpty()) ContentPhase.Empty else ContentPhase.Content,
                    modifier = Modifier.fillMaxWidth(),
                ) { phase ->
                    if (phase == ContentPhase.Empty) {
                        EmptyState(
                            icon = Icons.Rounded.History,
                            title = "暂无搜索历史",
                            description = "搜索过的关键词会显示在这里",
                        )
                    } else {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            historySearchState.forEach { tag ->
                                ComicSearchHistoryTag(
                                    label = tag,
                                    onClick = { search(tag) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}