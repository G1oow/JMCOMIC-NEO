package com.par9uet.jm.ui.components.cards

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.par9uet.jm.data.models.Comic
import com.par9uet.jm.ui.components.ComicCoverImage
import com.par9uet.jm.ui.components.ComicDetailCoverPreview
import com.par9uet.jm.ui.components.sharedComicCover
import com.par9uet.jm.ui.screens.LocalMainNavController
import com.par9uet.jm.ui.theme.ExtendedTheme
import com.par9uet.jm.ui.theme.tabular
import com.par9uet.jm.ui.viewModel.ComicDetailViewModel
import com.par9uet.jm.utils.formatWanCount
import org.koin.compose.viewmodel.koinActivityViewModel

@Composable
fun RankRow(
    rank: Int,
    comic: Comic,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val mainNavController = LocalMainNavController.current
    val comicDetailViewModel: ComicDetailViewModel = koinActivityViewModel()
    val interaction = remember { MutableInteractionSource() }
    val authorText = comic.authorList.joinToString(", ").ifBlank { "暂无作者" }
    val handleClick = onClick ?: {
        ComicDetailCoverPreview.comic = comic
        comicDetailViewModel.reset(comic.id)
        mainNavController.navigate("comicDetail/${comic.id}")
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = handleClick,
            )
            .semantics(mergeDescendants = true) { contentDescription = "第 $rank 名，${comic.name}" }
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = rank.toString(),
            modifier = Modifier.width(32.dp),
            style = MaterialTheme.typography.headlineSmall.tabular,
            fontWeight = FontWeight.W800,
            color = if (rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        ComicCoverImage(
            comic = comic,
            modifier = Modifier.width(46.dp),
            imageModifier = Modifier.sharedComicCover(comic.id),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                text = comic.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = authorText,
                style = MaterialTheme.typography.labelMedium,
                color = ExtendedTheme.colors.textTertiary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            // 榜单列表接口不返回阅读数，缺计数时不渲染该项，避免显示「阅读 0」
            if (comic.readCount > 0) {
                Text(
                    text = "阅读 ${formatWanCount(comic.readCount)}",
                    style = MaterialTheme.typography.labelSmall.tabular,
                    color = ExtendedTheme.colors.textTertiary,
                    maxLines = 1,
                )
            }
        }
    }
}
