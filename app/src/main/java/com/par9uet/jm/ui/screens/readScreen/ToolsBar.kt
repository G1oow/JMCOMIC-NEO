package com.par9uet.jm.ui.screens.readScreen

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.par9uet.jm.ui.theme.LocalAppMotion
import kotlin.math.roundToInt

internal fun pageLabelText(index: Int, pageCount: Int): String {
    val page = if (pageCount <= 0) 0 else index + 1
    return "$page / $pageCount"
}

internal fun progressPercentText(index: Int, pageCount: Int): String {
    if (pageCount <= 0) return "0%"
    val page = index + 1
    return "${((page * 100f) / pageCount).roundToInt()}%"
}

/** 进度条触点换算目标页；触点无效（未测量、单页）时返回 null，调用方不提交跳转。 */
internal fun progressXToPageIndex(x: Float, barWidth: Int, pageCount: Int): Int? {
    if (pageCount <= 1 || barWidth <= 0) return null
    val fraction = (x / barWidth).coerceIn(0f, 1f)
    return (fraction * (pageCount - 1)).roundToInt().coerceIn(0, pageCount - 1)
}

@Composable
fun ToolsBar(
    modifier: Modifier = Modifier,
    currentIndex: Int,
    pageCount: Int,
    previousChapterEnabled: Boolean,
    nextChapterEnabled: Boolean,
    showResetZoom: Boolean = false,
    onPreviousChapter: () -> Unit,
    onNextChapter: () -> Unit,
    onPageSelected: (index: Int) -> Unit,
    onResetZoom: () -> Unit = {},
) {
    val lastIndex = (pageCount - 1).coerceAtLeast(0)
    val safeIndex = currentIndex.coerceIn(0, lastIndex)
    // 拖动进度条期间只记预览页：每个指针事件都提交跳转会不停打断阅读组件自己的
    // 跳页动画，页码指示器也会跟着反复重播方向动画。
    var previewIndex by remember { mutableStateOf<Int?>(null) }
    val displayIndex = previewIndex ?: safeIndex

    Card(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .widthIn(max = 560.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                FilledTonalIconButton(
                    enabled = previousChapterEnabled,
                    onClick = onPreviousChapter
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                        contentDescription = "上一章"
                    )
                }
                PageLabel(
                    index = displayIndex,
                    animated = previewIndex == null,
                    label = "readerPageLabel",
                    textOf = { index -> pageLabelText(index, pageCount) },
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Medium,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PageLabel(
                        index = displayIndex,
                        animated = previewIndex == null,
                        label = "readerProgressLabel",
                        textOf = { index -> progressPercentText(index, pageCount) },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FilledTonalIconButton(
                        enabled = nextChapterEnabled,
                        onClick = onNextChapter
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                            contentDescription = "下一章"
                        )
                    }
                }
            }
            if (showResetZoom) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(
                        onClick = onResetZoom,
                        modifier = Modifier.height(36.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) {
                        Text("还原页面", style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
            PageProgressBar(
                currentIndex = safeIndex,
                previewIndex = previewIndex,
                pageCount = pageCount,
                onPreviewIndexChange = { previewIndex = it },
                onPageSelected = { index ->
                    // 先提交落点再撤掉预览，两者同帧生效，指示器与阅读组件同时到达目标页。
                    onPageSelected(index)
                    previewIndex = null
                },
            )
        }
    }
}

@Composable
private fun PageLabel(
    index: Int,
    animated: Boolean,
    label: String,
    textOf: (Int) -> String,
    style: TextStyle,
    color: Color,
    fontWeight: FontWeight? = null,
) {
    if (!animated) {
        // 拖动中直接换文案：方向动画会随手指来回翻转，旧文案也会与新文案叠影。
        Text(text = textOf(index), style = style, color = color, fontWeight = fontWeight)
        return
    }
    val motion = LocalAppMotion.current
    AnimatedContent(
        targetState = index,
        transitionSpec = { motion.pageLabelTransform(forward = targetState >= initialState) },
        label = label,
    ) { target ->
        Text(text = textOf(target), style = style, color = color, fontWeight = fontWeight)
    }
}

@Composable
private fun PageProgressBar(
    currentIndex: Int,
    previewIndex: Int?,
    pageCount: Int,
    onPreviewIndexChange: (Int) -> Unit,
    onPageSelected: (index: Int) -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val disabledColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f)
    var barSize by remember { mutableStateOf(IntSize.Zero) }
    val latestOnPreviewIndexChange by rememberUpdatedState(onPreviewIndexChange)
    val latestOnPageSelected by rememberUpdatedState(onPageSelected)
    // 拖动中轨道也要跟手，所以显示进度取预览索引。
    val activeIndex = previewIndex ?: currentIndex

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .onSizeChanged { barSize = it }
            .pointerInput(pageCount, barSize) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var pendingIndex =
                        progressXToPageIndex(down.position.x, barSize.width, pageCount)
                    pendingIndex?.let { latestOnPreviewIndexChange(it) }
                    do {
                        val event = awaitPointerEvent()
                        event.changes.forEach { change ->
                            if (change.pressed) {
                                progressXToPageIndex(
                                    change.position.x,
                                    barSize.width,
                                    pageCount,
                                )?.let { index ->
                                    pendingIndex = index
                                    latestOnPreviewIndexChange(index)
                                }
                                change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })
                    // 松手才提交一次跳转，落点与拖动中的预览索引一致。
                    pendingIndex?.let { latestOnPageSelected(it) }
                }
            }
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val trackHeight = 8.dp.toPx()
            val thumbRadius = 10.dp.toPx()
            val centerY = size.height / 2f
            val radius = trackHeight / 2f
            val activeFraction = if (pageCount <= 1) {
                0f
            } else {
                activeIndex.toFloat() / (pageCount - 1).toFloat()
            }.coerceIn(0f, 1f)
            val activeWidth = this.size.width * activeFraction
            val activeColor = if (pageCount > 1) primary else disabledColor

            drawRoundRect(
                color = trackColor,
                topLeft = Offset(0f, centerY - trackHeight / 2f),
                size = Size(this.size.width, trackHeight),
                cornerRadius = CornerRadius(radius, radius)
            )
            drawRoundRect(
                color = activeColor,
                topLeft = Offset(0f, centerY - trackHeight / 2f),
                size = Size(activeWidth, trackHeight),
                cornerRadius = CornerRadius(radius, radius)
            )
            drawCircle(
                color = activeColor,
                radius = thumbRadius,
                center = Offset(activeWidth, centerY)
            )
            drawCircle(
                color = onPrimary.copy(alpha = 0.88f),
                radius = 4.dp.toPx(),
                center = Offset(activeWidth, centerY)
            )
        }
    }
}
