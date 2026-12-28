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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.par9uet.jm.ui.theme.LocalAppMotion
import kotlin.math.roundToInt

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
    brightnessPercent: Int = 100,
    brightnessOverridden: Boolean = false,
    onBrightnessChange: (Int) -> Unit = {},
    onRestoreBrightness: () -> Unit = {},
) {
    var showBrightness by rememberSaveable { mutableStateOf(false) }
    val motion = LocalAppMotion.current
    val lastIndex = (pageCount - 1).coerceAtLeast(0)
    val safeIndex = currentIndex.coerceIn(0, lastIndex)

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
                AnimatedContent(
                    targetState = safeIndex,
                    transitionSpec = { motion.pageLabelTransform(forward = targetState >= initialState) },
                    label = "readerPageLabel",
                ) { index ->
                    val page = if (pageCount <= 0) 0 else index + 1
                    Text(
                        text = "$page / $pageCount",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AnimatedContent(
                        targetState = safeIndex,
                        transitionSpec = { motion.pageLabelTransform(forward = targetState >= initialState) },
                        label = "readerProgressLabel",
                    ) { index ->
                        val page = if (pageCount <= 0) 0 else index + 1
                        val percent = if (pageCount <= 0) 0 else ((page * 100f) / pageCount).roundToInt()
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // 亮度调节与展开态共用一行：展开时原位换成滑块，展开不再撑高卡片
                AnimatedContent(
                    targetState = showBrightness,
                    modifier = Modifier.weight(1f),
                    transitionSpec = { motion.contentCrossfade() },
                    label = "readerBrightnessRow",
                ) { expanded ->
                    if (!expanded) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { showBrightness = true },
                                modifier = Modifier.height(36.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Brightness6,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    "亮度 $brightnessPercent%",
                                    modifier = Modifier.padding(start = 6.dp),
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            Text(
                                if (brightnessOverridden) "本次阅读亮度" else "跟随阅读设置",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TextButton(
                                onClick = { showBrightness = false },
                                modifier = Modifier.height(36.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            ) {
                                Text(
                                    "亮度 $brightnessPercent%",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            }
                            Slider(
                                modifier = Modifier.weight(1f).height(32.dp),
                                value = brightnessPercent.toFloat(),
                                onValueChange = { onBrightnessChange(it.roundToInt()) },
                                valueRange = 1f..100f,
                            )
                            TextButton(
                                enabled = brightnessOverridden,
                                onClick = onRestoreBrightness,
                                modifier = Modifier.height(36.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                            ) {
                                Text("恢复设置", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
                if (showResetZoom) {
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
                pageCount = pageCount,
                onPageSelected = onPageSelected
            )
        }
    }
}

@Composable
private fun PageProgressBar(
    currentIndex: Int,
    pageCount: Int,
    onPageSelected: (index: Int) -> Unit
) {
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val disabledColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f)
    var size by remember { mutableStateOf(IntSize.Zero) }

    fun selectFromX(x: Float) {
        if (pageCount <= 1 || size.width <= 0) return

        val fraction = (x / size.width).coerceIn(0f, 1f)
        val target = (fraction * (pageCount - 1)).roundToInt().coerceIn(0, pageCount - 1)
        onPageSelected(target)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp)
            .onSizeChanged { size = it }
            .pointerInput(pageCount, size) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    selectFromX(down.position.x)
                    do {
                        val event = awaitPointerEvent()
                        event.changes.forEach { change ->
                            if (change.pressed) {
                                selectFromX(change.position.x)
                                change.consume()
                            }
                        }
                    } while (event.changes.any { it.pressed })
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
                currentIndex.toFloat() / (pageCount - 1).toFloat()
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
