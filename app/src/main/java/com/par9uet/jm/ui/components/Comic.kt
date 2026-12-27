package com.par9uet.jm.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.par9uet.jm.data.models.Comic as ComicModel
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.ui.components.cards.ComicPosterCard
import com.par9uet.jm.ui.viewModel.ComicDetailViewModel
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel

@Composable
fun Comic(
    comic: ComicModel,
    modifier: Modifier = Modifier,
    editing: Boolean = false,
    selected: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onToggleSelected: (() -> Unit)? = null,
    comicDetailViewModel: ComicDetailViewModel = koinActivityViewModel(),
    localSettingManager: LocalSettingManager = getKoin().get(),
) {
    ComicPosterCard(
        comic = comic,
        modifier = modifier,
        editing = editing,
        selected = selected,
        onLongClick = onLongClick,
        onToggleSelected = onToggleSelected,
        comicDetailViewModel = comicDetailViewModel,
        localSettingManager = localSettingManager,
    )
}
