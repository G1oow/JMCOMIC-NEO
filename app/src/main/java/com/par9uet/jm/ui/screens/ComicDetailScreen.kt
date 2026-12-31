package com.par9uet.jm.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Comment
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.par9uet.jm.data.models.Comic
import com.par9uet.jm.data.models.ComicChapter
import com.par9uet.jm.storage.ComicReadHistory
import com.par9uet.jm.store.DownloadManager
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.store.ReadHistoryManager
import com.par9uet.jm.store.ToastManager
import com.par9uet.jm.store.UserManager
import com.par9uet.jm.ui.components.BottomActionBar
import com.par9uet.jm.ui.components.CapsuleChip
import com.par9uet.jm.ui.components.ChapterMultiSelectDialog
import com.par9uet.jm.ui.components.ChapterTile
import com.par9uet.jm.ui.components.Comic as ComicCard
import com.par9uet.jm.ui.components.ComicCoverImage
import com.par9uet.jm.ui.components.ComicDetailCoverPreview
import com.par9uet.jm.ui.components.ComicIdChipPlaceholder
import com.par9uet.jm.ui.components.ContentPhase
import com.par9uet.jm.ui.components.ContentStateCrossfade
import com.par9uet.jm.ui.components.CopyableComicAuthor
import com.par9uet.jm.ui.components.ErrorState
import com.par9uet.jm.ui.components.IconActionButton
import com.par9uet.jm.ui.components.PrimaryCtaButton
import com.par9uet.jm.ui.components.SectionHeader
import com.par9uet.jm.ui.components.comicSearchResultRoute
import com.par9uet.jm.ui.components.comicTagSearchRoute
import com.par9uet.jm.ui.components.copyComicText
import com.par9uet.jm.ui.components.sharedComicCover
import com.par9uet.jm.ui.theme.AppRadius
import com.par9uet.jm.ui.theme.AppSpacing
import com.par9uet.jm.ui.theme.ExtendedTheme
import com.par9uet.jm.ui.theme.LocalAppMotion
import com.par9uet.jm.ui.theme.motionEasing
import com.par9uet.jm.ui.theme.tabular
import com.par9uet.jm.ui.viewModel.ComicDetailViewModel
import com.par9uet.jm.utils.comicTitleScale
import com.par9uet.jm.utils.filterBlockedComics
import com.par9uet.jm.utils.formatKCount
import com.par9uet.jm.utils.normalizeBlockedTag
import com.par9uet.jm.utils.shimmer
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinActivityViewModel

@Composable
private fun ComicStatItem(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        Text(
            text = value,
            modifier = Modifier.widthIn(min = STAT_VALUE_MIN_WIDTH),
            style = MaterialTheme.typography.titleMedium.tabular,
            fontWeight = FontWeight.W700,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = ExtendedTheme.colors.textTertiary,
        )
    }
}

// 统计值在 999→1K、999K→1M 这类进位时会变长，给值文本一个下限宽度避免右侧两项被挤着位移
private val STAT_VALUE_MIN_WIDTH = 48.dp

private val DETAIL_TABLET_BREAKPOINT = 600.dp
private val CHAPTER_GRID_SPACING = 8.dp
private val CHAPTER_TILE_MIN_WIDTH = 68.dp

/**
 * 详情页顶栏：Content / Error / Loading 三相共用同一份结构，高度与返回键行为严格一致，
 * 骨架期封面 bounds 才能与正式内容对齐（共享元素封面过渡落点依赖这一点）。
 * 标题为空时不画标题文本；操作区由调用方传入，数据未到时留空。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ComicDetailTopBar(
    onBack: () -> Unit,
    title: String = "",
    actions: @Composable RowScope.() -> Unit = {},
    scrollBehavior: TopAppBarScrollBehavior? = null,
) {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            scrolledContainerColor = MaterialTheme.colorScheme.surface,
        ),
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回上一页"
                )
            }
        },
        title = {
            if (title.isNotEmpty()) {
                Text(
                    text = title,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.W700
                )
            }
        },
        actions = actions,
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun ComicDetailSkeleton(
    comicId: Int,
    previewComic: Comic? = null,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        if (maxWidth >= DETAIL_TABLET_BREAKPOINT) {
            // 平板正式内容是「封面 + 右侧卡片」双栏，骨架沿用同一结构，加载完成时不整页重排
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.36f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .widthIn(max = 300.dp)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ComicSkeletonCover(
                            previewComic = previewComic,
                            cornerRadius = 14.dp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ComicIdChipPlaceholder(comicId = comicId, modifier = Modifier.fillMaxWidth())
                    }
                }
                Box(
                    modifier = Modifier
                        .weight(0.64f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 760.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(148.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .shimmer()
                        )
                        ComicSkeletonCtaBlock()
                        repeat(3) { ComicSkeletonPanelBlock() }
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.width(104.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ComicSkeletonCover(
                            previewComic = previewComic,
                            cornerRadius = 12.dp,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        ComicIdChipPlaceholder(comicId = comicId, modifier = Modifier.fillMaxWidth())
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .height(26.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .shimmer()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.45f)
                                .height(16.dp)
                                .clip(MaterialTheme.shapes.extraSmall)
                                .shimmer()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                            repeat(3) {
                                Box(
                                    modifier = Modifier
                                        .width(48.dp)
                                        .height(32.dp)
                                        .clip(MaterialTheme.shapes.extraSmall)
                                        .shimmer()
                                )
                            }
                        }
                    }
                }
                ComicSkeletonCtaBlock()
                repeat(3) { ComicSkeletonPanelBlock() }
            }
        }
    }
}

@Composable
private fun ComicSkeletonCover(
    previewComic: Comic?,
    cornerRadius: Dp,
    modifier: Modifier = Modifier,
) {
    if (previewComic != null) {
        ComicCoverImage(
            comic = previewComic,
            modifier = modifier,
            imageModifier = Modifier.sharedComicCover(previewComic.id),
            copyOnLongPress = true,
            cornerRadius = cornerRadius,
        )
    } else {
        Box(
            modifier = modifier
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(cornerRadius))
                .shimmer()
        )
    }
}

@Composable
private fun ComicSkeletonCtaBlock() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(AppRadius.button))
            .shimmer()
    )
}

@Composable
private fun ComicSkeletonPanelBlock() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .clip(RoundedCornerShape(16.dp))
            .shimmer()
    )
}

@Composable
private fun ComicDetailErrorPage(
    errorMessage: String?,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        ErrorState(
            message = errorMessage ?: "加载失败，请稍后重试",
            onRetry = onRetry,
            secondaryActionLabel = "返回",
            onSecondaryAction = onBack,
        )
    }
}

@Composable
private fun ComicHeaderInfo(
    comic: Comic,
    onTagSearch: (String) -> Unit,
) {
    val titleStyle = MaterialTheme.typography.headlineSmall
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = comic.name,
            modifier = Modifier.copyComicText(comic.name),
            style = titleStyle.copy(
                fontSize = titleStyle.fontSize * comicTitleScale(comic.name.length),
            ),
            lineHeight = 1.25.em,
            fontWeight = FontWeight.W800,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
        if (comic.authorList.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                comic.authorList.distinct().forEach { author ->
                    key(author) {
                        CopyableComicAuthor(author, onClick = { onTagSearch(author) })
                    }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            ComicStatItem(
                label = "阅读",
                value = formatKCount(comic.readCount),
            )
            ComicStatItem(
                label = "喜欢",
                value = formatKCount(comic.likeCount),
            )
            ComicStatItem(
                label = "评论",
                value = formatKCount(comic.commentCount),
            )
        }
    }
}

@Composable
private fun ComicTagGroup(
    title: String,
    tags: List<String>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    content: @Composable (String) -> Unit,
) {
    val distinctTags = tags.distinct().filter { it.isNotBlank() }
    if (distinctTags.isEmpty()) return
    val maxCollapsed = 6
    val shown = if (expanded) distinctTags else distinctTags.take(maxCollapsed)
    val moreCount = distinctTags.size - shown.size
    val motion = LocalAppMotion.current
    Column(
        modifier = Modifier.animateContentSize(
            animationSpec = tween(durationMillis = motion.expandCollapseMs, easing = motionEasing),
        ),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = ExtendedTheme.colors.textTertiary,
            fontWeight = FontWeight.W600,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            shown.forEach { tag ->
                key(tag) { content(tag) }
            }
            if (moreCount > 0 || expanded) {
                CapsuleChip(
                    label = if (expanded) "收起" else "+$moreCount",
                    onClick = onToggleExpand,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = ExtendedTheme.colors.textTertiary,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                )
            }
        }
    }
}

@Composable
private fun ComicDetailTag(
    label: String,
    onLongClick: () -> Unit,
    onClick: () -> Unit,
) {
    CapsuleChip(
        label = label,
        onClick = onClick,
        onLongClick = onLongClick,
        onLongClickLabel = "屏蔽标签",
    )
}

@Composable
private fun ComicTagCollectionCard(
    comic: Comic,
    onTagRanking: (String) -> Unit,
    onSearch: (String) -> Unit,
    onTagLongClick: (String) -> Unit,
) {
    if (comic.tagList.isEmpty() && comic.roleList.isEmpty() && comic.workList.isEmpty()) return
    var expandedGroup by remember(comic.id) { mutableStateOf<String?>(null) }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "内容信息",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.W700,
                color = MaterialTheme.colorScheme.onSurface,
            )
            ComicTagGroup(
                title = "标签",
                tags = comic.tagList,
                expanded = expandedGroup == "标签",
                onToggleExpand = { expandedGroup = if (expandedGroup == "标签") null else "标签" },
            ) { tag ->
                ComicDetailTag(tag, onLongClick = { onTagLongClick(tag) }) { onTagRanking(tag) }
            }
            ComicTagGroup(
                title = "角色",
                tags = comic.roleList,
                expanded = expandedGroup == "角色",
                onToggleExpand = { expandedGroup = if (expandedGroup == "角色") null else "角色" },
            ) { tag ->
                ComicDetailTag(tag, onLongClick = { onTagLongClick(tag) }) { onSearch(tag) }
            }
            ComicTagGroup(
                title = "作品",
                tags = comic.workList,
                expanded = expandedGroup == "作品",
                onToggleExpand = { expandedGroup = if (expandedGroup == "作品") null else "作品" },
            ) { tag ->
                ComicDetailTag(tag, onLongClick = { onTagLongClick(tag) }) { onSearch(tag) }
            }
        }
    }
}

@Composable
private fun ComicDescriptionCard(comic: Comic) {
    if (comic.description.isBlank()) return
    var expanded by remember(comic.id) { mutableStateOf(false) }
    val canExpand = comic.description.length > 70
    val motion = LocalAppMotion.current
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "简介",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.W700,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                modifier = Modifier.animateContentSize(
                    animationSpec = tween(durationMillis = motion.expandCollapseMs, easing = motionEasing),
                ),
                text = comic.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = if (expanded) Int.MAX_VALUE else 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (canExpand) {
                Text(
                    modifier = Modifier
                        .clickable { expanded = !expanded }
                        .padding(vertical = 4.dp),
                    text = if (expanded) "收起" else "展开",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ComicChapterDirectoryCard(
    comic: Comic,
    readHistoryManager: ReadHistoryManager,
    readHistory: Map<Int, ComicReadHistory>,
    comicReadingMemoryEnabled: Boolean,
    chapterReadingMemoryEnabled: Boolean,
    onOpenChapters: () -> Unit,
    chaptersExpanded: Boolean,
    onToggleChaptersExpanded: () -> Unit,
    onRead: (Int) -> Unit,
) {
    val lastReadChapterId = if (comicReadingMemoryEnabled) {
        readHistoryManager.lastReadChapterId(comic, readHistory)
    } else {
        null
    }
    val readChapterIds = if (chapterReadingMemoryEnabled) {
        readHistoryManager.readChapterIds(
            readHistoryManager.historyKey(comic, comic.id),
            readHistory,
        )
    } else {
        emptySet()
    }
    val isSingleChapter = comic.comicChapterList.isEmpty()
    val lastReadIndex = comic.comicChapterList.indexOfFirst { it.id == lastReadChapterId }
    val previewChapters: List<ComicChapter> = remember(comic.comicChapterList, lastReadChapterId, lastReadIndex) {
        if (isSingleChapter) {
            emptyList()
        } else if (lastReadIndex >= 6) {
            (comic.comicChapterList.take(5) + comic.comicChapterList[lastReadIndex]).distinctBy { it.id }
        } else {
            comic.comicChapterList.take(6)
        }
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isSingleChapter) "话数" else "话数 · ${comic.comicChapterList.size}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.W700,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isSingleChapter) "单篇漫画，点击开始阅读" else "${comic.comicChapterList.size} 个章节",
                        style = MaterialTheme.typography.bodySmall,
                        color = ExtendedTheme.colors.textTertiary,
                    )
                }
                TextButton(
                    onClick = if (isSingleChapter) {
                        { onRead(comic.id) }
                    } else {
                        onOpenChapters
                    },
                ) {
                    Text(
                        text = if (isSingleChapter) "开始阅读" else "全部话数",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
            if (isSingleChapter) {
                Text(
                    text = "暂无章节目录",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val motion = LocalAppMotion.current
                val displayChapters: List<Pair<ComicChapter, Int>> = if (chaptersExpanded) {
                    comic.comicChapterList.mapIndexed { index, chapter -> chapter to index }
                } else {
                    previewChapters.map { chapter ->
                        chapter to comic.comicChapterList.indexOfFirst { it.id == chapter.id }
                    }
                }
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        // 高度动画期间裁剪，避免展开中的内容盖住下方卡片
                        .clipToBounds()
                        .animateContentSize(
                            animationSpec = tween(durationMillis = motion.expandCollapseMs, easing = motionEasing),
                        ),
                ) {
                    val columns = ((maxWidth + CHAPTER_GRID_SPACING) / (CHAPTER_TILE_MIN_WIDTH + CHAPTER_GRID_SPACING))
                        .toInt()
                        .coerceAtLeast(1)
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = columns,
                        horizontalArrangement = Arrangement.spacedBy(CHAPTER_GRID_SPACING),
                        verticalArrangement = Arrangement.spacedBy(CHAPTER_GRID_SPACING),
                    ) {
                        displayChapters.forEach { (chapter, index) ->
                            val isLastRead = comicReadingMemoryEnabled && chapter.id == lastReadChapterId
                            val isRead = chapter.id in readChapterIds
                            ChapterTile(
                                modifier = Modifier.weight(1f),
                                text = chapter.name.ifBlank { "第 ${index + 1} 话" },
                                read = isRead,
                                current = isLastRead,
                                onClick = { onRead(chapter.id) },
                            )
                        }
                        ChapterTile(
                            modifier = Modifier.weight(1f),
                            text = if (chaptersExpanded) "收起" else "全部 ${comic.comicChapterList.size} 话",
                            onClick = onToggleChaptersExpanded,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ComicRelatedSection(
    comic: Comic,
    onMore: () -> Unit,
    localSettingManager: LocalSettingManager = getKoin().get(),
) {
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val visibleRelates = remember(comic.relateComicList, localSetting.blockedComicList) {
        comic.relateComicList
            .filterBlockedComics(localSetting.blockedComicList.map { it.id })
            .take(8)
    }
    if (visibleRelates.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        SectionHeader(
            title = "相关推荐",
            actionLabel = "更多",
            onAction = onMore,
        )
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            lazyRowItems(visibleRelates, key = { it.id }) { relate ->
                ComicCard(
                    comic = relate,
                    modifier = Modifier.width(100.dp),
                )
            }
        }
    }
}

@Composable
private fun ComicHeroCard(
    comic: Comic,
    onTagSearch: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top,
    ) {
        ComicCoverImage(
            comic = comic,
            modifier = Modifier.width(104.dp),
            imageModifier = Modifier.sharedComicCover(comic.id),
            showIdChip = true,
            copyOnLongPress = true,
            cornerRadius = 12.dp,
        )
        Column(modifier = Modifier.weight(1f)) {
            ComicHeaderInfo(comic, onTagSearch)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComicDetailScreen(
    id: Int,
    comicDetailViewModel: ComicDetailViewModel = koinActivityViewModel(),
    readHistoryManager: ReadHistoryManager = getKoin().get(),
    localSettingManager: LocalSettingManager = getKoin().get(),
    downloadManager: DownloadManager = getKoin().get(),
    userManager: UserManager = getKoin().get()
) {
    val mainNavController = LocalMainNavController.current
    val scrollState = rememberScrollState()
    val comicDetailState by comicDetailViewModel.comicDetailState.collectAsStateWithLifecycle()
    val readHistory by readHistoryManager.readHistoryState.collectAsStateWithLifecycle()
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val isLogin by userManager.isLoginState.collectAsStateWithLifecycle()
    var showDownloadChapterDialog by remember { mutableStateOf(false) }
    var selectedChapterIds by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var chaptersExpanded by rememberSaveable(id) { mutableStateOf(false) }
    val toastManager: ToastManager = getKoin().get()
    val previewComic = remember(id) { ComicDetailCoverPreview.comic?.takeIf { it.id == id } }
    // 详情数据到手后清掉预览，避免残留到下一部漫画
    LaunchedEffect(comicDetailState.data?.id) {
        if (comicDetailState.data?.id == id) {
            ComicDetailCoverPreview.comic = null
        }
    }

    fun toggleBlockedTag(tag: String) {
        val normalized = normalizeBlockedTag(tag)
        if (normalized.isBlank()) return
        if (localSetting.blockedTagList.any { it.equals(normalized, ignoreCase = true) }) {
            localSettingManager.removeBlockedTag(normalized)
            toastManager.showAsync("已取消屏蔽「$normalized」")
        } else {
            localSettingManager.addBlockedTag(normalized)
            toastManager.showAsync("已屏蔽「$normalized」")
        }
    }

    fun requireLogin(action: () -> Unit) {
        if (isLogin) action() else mainNavController.navigate("login")
    }

    fun searchTag(tag: String) {
        mainNavController.navigate(comicSearchResultRoute(tag))
    }

    fun searchContentTag(tag: String) {
        mainNavController.navigate(comicTagSearchRoute(tag))
    }

    fun openChapters(comic: Comic) {
        val currentChapterId = if (localSetting.comicReadingMemoryEnabled) {
            readHistoryManager.lastReadChapterId(comic, readHistory) ?: -1
        } else {
            -1
        }
        mainNavController.navigate("comicChapter/${comic.id}?currentChapterId=$currentChapterId")
    }

    fun requestDownload(comic: Comic) {
        if (comic.comicChapterList.isEmpty()) {
            downloadManager.downloadComic(comic)
        } else {
            selectedChapterIds = comic.comicChapterList.map { it.id }.toSet()
            showDownloadChapterDialog = true
        }
    }

    LaunchedEffect(id) {
        if (comicDetailState.data?.id != id) {
            comicDetailViewModel.getComicDetail(id)
        }
    }

    val phase = when {
        comicDetailState.isError && comicDetailState.data == null -> ContentPhase.Error
        comicDetailState.isLoading && comicDetailState.data == null -> ContentPhase.Loading
        else -> ContentPhase.Content
    }
    ContentStateCrossfade(
        state = phase,
        modifier = Modifier.fillMaxSize(),
    ) { current ->
        when (current) {
            ContentPhase.Error -> {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        ComicDetailTopBar(onBack = { mainNavController.popBackStack() })
                    }
                ) { innerPadding ->
                    ComicDetailErrorPage(
                        errorMessage = comicDetailState.errorMsg,
                        onRetry = { comicDetailViewModel.getComicDetail(id) },
                        onBack = { mainNavController.popBackStack() },
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }

            ContentPhase.Loading -> {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MaterialTheme.colorScheme.background,
                    topBar = {
                        ComicDetailTopBar(onBack = { mainNavController.popBackStack() })
                    }
                ) { innerPadding ->
                    ComicDetailSkeleton(
                        comicId = id,
                        previewComic = previewComic,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }

            ContentPhase.Empty, ContentPhase.Content -> {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            val comicTitle = comicDetailState.data?.name ?: ""
            val topComic = comicDetailState.data
            ComicDetailTopBar(
                title = comicTitle,
                onBack = { mainNavController.popBackStack() },
                actions = {
                    if (topComic != null) {
                        IconButton(onClick = { requestDownload(topComic) }) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "缓存",
                            )
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            val comic = comicDetailState.data ?: return@Scaffold
            ComicDetailBottomBar(
                comic = comic,
                readHistoryManager = readHistoryManager,
                readHistory = readHistory,
                comicReadingMemoryEnabled = localSetting.comicReadingMemoryEnabled,
                onLike = {
                    requireLogin {
                        if (comic.isLike) {
                            comicDetailViewModel.unlikeComic(comic.id)
                        } else {
                            comicDetailViewModel.likeComic(comic.id)
                        }
                    }
                },
                onCollect = {
                    requireLogin {
                        if (comic.isCollect) {
                            comicDetailViewModel.unCollect(comic.id)
                        } else if (comicDetailViewModel.shouldShowFolderPicker()) {
                            comicDetailViewModel.refreshFolderList()
                            comicDetailViewModel.showFolderPicker()
                        } else {
                            comicDetailViewModel.collect(comic.id)
                        }
                    }
                },
                onComments = { mainNavController.navigate("comment/${comic.id}") },
                onDownload = { requestDownload(comic) },
                onRead = { targetId -> mainNavController.navigate("comicRead/$targetId") },
            )
        }
    ) { innerPadding ->
        val comic = comicDetailState.data ?: return@Scaffold

        if (showDownloadChapterDialog) {
            ChapterMultiSelectDialog(
                title = "选择缓存章节",
                chapters = comic.comicChapterList,
                selectedChapterIds = selectedChapterIds,
                onSelectedChange = { selectedChapterIds = it },
                onDismiss = { showDownloadChapterDialog = false },
                confirmText = "开始缓存",
                onConfirm = {
                    val selectedChapters = comic.comicChapterList.filter { it.id in selectedChapterIds }
                    downloadManager.downloadChapters(comic, selectedChapters)
                    showDownloadChapterDialog = false
                }
            )
        }

        val lastReadChapterId = if (localSetting.comicReadingMemoryEnabled) {
            readHistoryManager.lastReadChapterId(comic, readHistory)
        } else {
            null
        }
        val lastReadIndex = comic.comicChapterList.indexOfFirst { it.id == lastReadChapterId }
        val readTargetId = lastReadChapterId
            ?: comic.comicChapterList.firstOrNull()?.id
            ?: comic.id
        val primaryLabel = when {
            lastReadChapterId != null && lastReadIndex >= 0 -> "继续阅读 · 第 ${lastReadIndex + 1} 话"
            lastReadChapterId != null -> "继续阅读"
            comic.comicChapterList.isEmpty() -> "开始阅读"
            else -> "开始阅读 · 第 1 话"
        }

        PullToRefreshBox(
            isRefreshing = comicDetailState.isLoading,
            state = rememberPullToRefreshState(),
            onRefresh = { comicDetailViewModel.getComicDetail(id) },
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
            ) {
                val isTabletLayout = maxWidth >= DETAIL_TABLET_BREAKPOINT
                if (isTabletLayout) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.36f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            ComicCoverImage(
                                copyOnLongPress = true,
                                comic = comic,
                                modifier = Modifier
                                    .widthIn(max = 300.dp)
                                    .fillMaxWidth(),
                                imageModifier = Modifier.sharedComicCover(comic.id),
                                showIdChip = true,
                                cornerRadius = 14.dp,
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(0.64f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 760.dp)
                                    .verticalScroll(scrollState),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        1.dp,
                                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f),
                                    ),
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        ComicHeaderInfo(comic, ::searchTag)
                                    }
                                }
                                PrimaryCtaButton(
                                    label = primaryLabel,
                                    onClick = { mainNavController.navigate("comicRead/$readTargetId") },
                                    modifier = Modifier.fillMaxWidth(),
                                    icon = Icons.Default.PlayArrow,
                                )
                                ComicTagCollectionCard(
                                    comic = comic,
                                    onTagRanking = ::searchContentTag,
                                    onSearch = ::searchTag,
                                    onTagLongClick = { toggleBlockedTag(it) },
                                )
                                ComicDescriptionCard(comic)
                                ComicChapterDirectoryCard(
                                    comic = comic,
                                    readHistoryManager = readHistoryManager,
                                    readHistory = readHistory,
                                    comicReadingMemoryEnabled = localSetting.comicReadingMemoryEnabled,
                                    chapterReadingMemoryEnabled = localSetting.chapterReadingMemoryEnabled,
                                    chaptersExpanded = chaptersExpanded,
                                    onToggleChaptersExpanded = { chaptersExpanded = !chaptersExpanded },
                                    onOpenChapters = { openChapters(comic) },
                                    onRead = { targetId -> mainNavController.navigate("comicRead/$targetId") },
                                )
                                ComicRelatedSection(
                                    comic = comic,
                                    onMore = { mainNavController.navigate("comicRelate/${comic.id}") },
                                )
                            }
                        }
                    }
                } else {
                    // 用 LazyColumn 分段组合，屏外区块（标签/简介/目录/相关推荐）不再一次性组合
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        item { ComicHeroCard(comic, ::searchTag) }
                        item {
                            PrimaryCtaButton(
                                label = primaryLabel,
                                onClick = { mainNavController.navigate("comicRead/$readTargetId") },
                                modifier = Modifier.fillMaxWidth(),
                                icon = Icons.Default.PlayArrow,
                            )
                        }
                        item {
                            ComicTagCollectionCard(
                                comic = comic,
                                onTagRanking = ::searchContentTag,
                                onSearch = ::searchTag,
                                onTagLongClick = { toggleBlockedTag(it) },
                            )
                        }
                        item { ComicDescriptionCard(comic) }
                        item {
                            ComicChapterDirectoryCard(
                                comic = comic,
                                readHistoryManager = readHistoryManager,
                                readHistory = readHistory,
                                comicReadingMemoryEnabled = localSetting.comicReadingMemoryEnabled,
                                chapterReadingMemoryEnabled = localSetting.chapterReadingMemoryEnabled,
                                chaptersExpanded = chaptersExpanded,
                                onToggleChaptersExpanded = { chaptersExpanded = !chaptersExpanded },
                                onOpenChapters = { openChapters(comic) },
                                onRead = { targetId -> mainNavController.navigate("comicRead/$targetId") },
                            )
                        }
                        item {
                            ComicRelatedSection(
                                comic = comic,
                                onMore = { mainNavController.navigate("comicRelate/${comic.id}") },
                            )
                        }
                    }
                }
            }
        }

        val showFolderPicker by comicDetailViewModel.showFolderPicker.collectAsStateWithLifecycle()
        val folderList by comicDetailViewModel.folderList.collectAsStateWithLifecycle()
        if (showFolderPicker) {
            FolderPickerSheet(
                comicId = comic.id,
                folderList = folderList,
                onSelect = { folderId -> comicDetailViewModel.collectWithFolder(comic.id, folderId) },
                onDismiss = { comicDetailViewModel.hideFolderPicker() }
            )
        }
    }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FolderPickerSheet(
    comicId: Int,
    folderList: Map<String, String>,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState()
    // 文件夹表每次重组都会进入 LazyColumn 的内容 lambda；这里按 folderList 引用只重排一次，
    // 并固化成 List，避免每次滚动都对 LinkedHashMap 的 entries 做 elementAt 线性遍历
    val sortedFolders = remember(folderList) {
        linkedMapOf<String, String>().apply {
            folderList["0"]?.let { put("0", it) }
            folderList.filterKeys { it != "0" }.forEach { (id, name) -> put(id, name) }
            if (containsKey("0").not() && folderList.isNotEmpty()) {
                put("0", "全部")
            }
        }.entries.toList()
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = {
            Surface(
                modifier = Modifier.padding(vertical = 10.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                shape = MaterialTheme.shapes.extraLarge,
            ) { Box(Modifier.width(32.dp).height(4.dp)) }
        },
    ) {
        Column(modifier = Modifier.padding(horizontal = 20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Icon(Icons.Rounded.Bookmarks, contentDescription = null, modifier = Modifier.padding(10.dp))
                }
                Column {
                    Text("选择收藏夹", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.W700)
                    Text(
                        "收藏后仍可在收藏页移动位置",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.6f),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            items(sortedFolders, key = { it.key }) { entry ->
                val selected = entry.key == "0"
                Surface(
                    onClick = { onSelect(entry.key) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(38.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        ) {
                            Icon(
                                if (entry.key == "0") Icons.Rounded.Bookmarks else Icons.Rounded.Folder,
                                contentDescription = null,
                                modifier = Modifier.padding(9.dp),
                            )
                        }
                        Text(
                            entry.value,
                            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        if (selected) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = "默认收藏夹",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComicDetailBottomBar(
    comic: Comic,
    readHistoryManager: ReadHistoryManager,
    readHistory: Map<Int, ComicReadHistory>,
    comicReadingMemoryEnabled: Boolean,
    onLike: () -> Unit,
    onCollect: () -> Unit,
    onComments: () -> Unit,
    onDownload: () -> Unit,
    onRead: (Int) -> Unit,
) {
    val lastReadChapterId = if (comicReadingMemoryEnabled) {
        readHistoryManager.lastReadChapterId(comic, readHistory)
    } else {
        null
    }
    val targetId = lastReadChapterId
        ?: comic.comicChapterList.firstOrNull()?.id
        ?: comic.id
    BottomActionBar {
        IconActionButton(
            icon = if (comic.isLike) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            label = if (comic.isLike) "已喜欢" else "喜欢",
            selected = comic.isLike,
            onClick = onLike,
        )
        IconActionButton(
            icon = if (comic.isCollect) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            label = if (comic.isCollect) "已收藏" else "收藏",
            selected = comic.isCollect,
            onClick = onCollect,
        )
        IconActionButton(
            icon = Icons.Default.Download,
            label = "缓存",
            onClick = onDownload,
        )
        IconActionButton(
            icon = Icons.AutoMirrored.Filled.Comment,
            label = "评论",
            onClick = onComments,
        )
        Spacer(Modifier.width(8.dp))
        PrimaryCtaButton(
            label = if (lastReadChapterId != null) "继续阅读" else "开始阅读",
            onClick = { onRead(targetId) },
            modifier = Modifier.weight(1f),
        )
    }
}