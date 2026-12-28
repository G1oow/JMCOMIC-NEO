package com.par9uet.jm.ui.components.cards

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.par9uet.jm.data.models.Comic
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.ui.components.ComicCoverImage
import com.par9uet.jm.ui.components.ComicDetailCoverPreview
import com.par9uet.jm.ui.components.sharedComicCover
import com.par9uet.jm.ui.screens.LocalMainNavController
import com.par9uet.jm.ui.theme.AppRadius
import com.par9uet.jm.ui.theme.ExtendedTheme
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.viewModel.ComicDetailViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ComicPosterCard(
    comic: Comic,
    modifier: Modifier = Modifier,
    editing: Boolean = false,
    selected: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    onToggleSelected: (() -> Unit)? = null,
    comicDetailViewModel: ComicDetailViewModel,
    localSettingManager: LocalSettingManager,
) {
    val mainNavController = LocalMainNavController.current
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val motion = LocalAppMotion.current
    val colorScheme = MaterialTheme.colorScheme
    val pressScale by animateFloatAsState(
        targetValue = if (pressed && motion.enabled) 0.975f else 1f,
        animationSpec = tween(if (motion.enabled) 100 else 0),
        label = "comic-press",
    )
    val authorText = if (localSetting.showComicIdAsSubtitle) {
        "JM${comic.id}"
    } else {
        comic.authorList.joinToString(", ").ifBlank { "暂无作者" }
    }
    val description = if (authorText.isBlank()) comic.name else "${comic.name}，$authorText"

    Column(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
            .combinedClickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = {
                    if (editing && onToggleSelected != null) {
                        onToggleSelected()
                    } else {
                        ComicDetailCoverPreview.comic = comic
                        comicDetailViewModel.reset(comic.id)
                        mainNavController.navigate("comicDetail/${comic.id}")
                    }
                },
                onLongClick = { onLongClick?.invoke() },
            )
            .semantics(mergeDescendants = true) { contentDescription = description },
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(AppRadius.poster))
                .then(
                    if (editing && selected) {
                        Modifier.border(1.5.dp, colorScheme.primary, RoundedCornerShape(AppRadius.poster))
                    } else {
                        Modifier
                    }
                )
        ) {
            ComicCoverImage(
                comic,
                modifier = Modifier.fillMaxWidth(),
                imageModifier = Modifier.sharedComicCover(comic.id),
            )
            if (editing && selected) {
                Checkbox(
                    checked = true,
                    onCheckedChange = null,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(2.dp),
                )
            }
        }
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = comic.name,
            color = colorScheme.onSurface,
            overflow = TextOverflow.Ellipsis,
            maxLines = 1,
            softWrap = false,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = authorText,
            color = ExtendedTheme.colors.textTertiary,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
