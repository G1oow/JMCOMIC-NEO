package com.par9uet.jm.ui.screens.downloadScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.par9uet.jm.ui.viewModel.DownloadComicGroup
import kotlin.math.roundToInt

/** 缓存/下载列表长按底部菜单：与首页长按菜单同风格，保留重下、暂停/继续、多选与删除。 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DownloadGroupActionSheet(
    group: DownloadComicGroup,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onRedownload: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val status = group.status
    val statusText = when (status) {
        "complete" -> "已缓存 ${group.chapterCount} 章"
        "paused" -> "已暂停"
        "error" -> "缓存失败"
        "pending" -> "等待缓存"
        else -> "正在缓存 ${(group.progress * 100).roundToInt()}%"
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
        containerColor = colorScheme.surface,
        dragHandle = {
            Surface(
                modifier = Modifier.padding(vertical = 10.dp),
                color = colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                shape = MaterialTheme.shapes.extraLarge,
            ) { Box(Modifier.width(32.dp).height(4.dp)) }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                GroupCoverImage(
                    coverPath = group.coverPath,
                    title = group.name,
                    modifier = Modifier
                        .width(56.dp)
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(colorScheme.surfaceContainerLow),
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = group.name.ifBlank { "未命名漫画" },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (status == "downloading" || status == "pending") {
                DownloadActionRow(
                    icon = Icons.Rounded.Pause,
                    tint = colorScheme.primary,
                    title = "暂停缓存",
                    subtitle = "暂停该漫画的缓存任务",
                    onClick = onPause,
                )
            }
            if (status == "paused") {
                DownloadActionRow(
                    icon = Icons.Rounded.PlayArrow,
                    tint = colorScheme.primary,
                    title = "继续缓存",
                    subtitle = "恢复下载该漫画",
                    onClick = onResume,
                )
            }
            DownloadActionRow(
                icon = Icons.Rounded.Refresh,
                tint = colorScheme.primary,
                title = "重新下载",
                subtitle = "清除当前缓存并重新下载全部章节",
                onClick = onRedownload,
            )
            DownloadActionRow(
                icon = Icons.Rounded.Checklist,
                tint = colorScheme.onSurfaceVariant,
                title = "多选管理",
                subtitle = "进入编辑模式，可多选缓存项批量操作",
                onClick = onEdit,
            )
            DownloadActionRow(
                icon = Icons.Rounded.Delete,
                tint = colorScheme.error,
                title = "删除缓存",
                subtitle = "删除本地缓存的图片与章节文件",
                titleColor = colorScheme.error,
                onClick = onDelete,
            )
        }
    }
}

@Composable
private fun DownloadActionRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    val colorScheme = MaterialTheme.colorScheme
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = colorScheme.surfaceContainer,
        contentColor = colorScheme.onSurface,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
