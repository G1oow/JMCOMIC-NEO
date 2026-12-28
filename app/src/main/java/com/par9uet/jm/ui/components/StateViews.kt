package com.par9uet.jm.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.par9uet.jm.R
import com.par9uet.jm.ui.theme.AppRadius
import com.par9uet.jm.ui.theme.AppSizes
import com.par9uet.jm.ui.theme.AppSpacing
import com.par9uet.jm.ui.theme.ExtendedTheme
import com.par9uet.jm.ui.theme.LocalAppMotion

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.xxl, vertical = 40.dp)
            // 空态由骨架整体替换而来，播报等级低于错误态
            .semantics { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
    ) {
        // 裸图标：去掉原来的大色块底，放大到 64dp 补偿视觉重量，颜色跟随主色
        // padding 必须在外层，否则图标本身会被压成 60dp
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier
                .padding(bottom = AppSpacing.xs)
                .size(64.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        if (!description.isNullOrBlank()) {
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        if (actionLabel != null && onAction != null) {
            FilledTonalButton(
                onClick = onAction,
                modifier = Modifier.heightIn(min = AppSizes.SecondaryButtonHeight),
            ) {
                Text(actionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    retryLabel: String = stringResource(R.string.common_reload),
    secondaryActionLabel: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.xxl, vertical = 40.dp)
            .semantics { liveRegion = LiveRegionMode.Assertive },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(MaterialTheme.colorScheme.errorContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = stringResource(R.string.common_load_failed),
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.error,
            )
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Button(
            onClick = onRetry,
            modifier = Modifier.heightIn(min = AppSizes.PrimaryButtonHeight),
            shape = RoundedCornerShape(AppRadius.button),
        ) {
            Text(retryLabel, style = MaterialTheme.typography.labelLarge)
        }
        if (secondaryActionLabel != null && onSecondaryAction != null) {
            androidx.compose.material3.TextButton(onClick = onSecondaryAction) {
                Text(secondaryActionLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
fun ComicGridSkeleton(
    modifier: Modifier = Modifier,
    columns: Int = 3,
    count: Int = 12,
    contentPadding: PaddingValues = PaddingValues(horizontal = AppSpacing.lg, vertical = AppSpacing.md),
) {
    LazyVerticalGrid(
        modifier = modifier,
        columns = GridCells.Fixed(columns.coerceAtLeast(1)),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = contentPadding,
        userScrollEnabled = false,
    ) {
        items(count) {
            ComicSkeleton(modifier = Modifier.fillMaxWidth())
        }
    }
}

/** 内容区展示阶段：骨架 / 错误 / 空 / 内容。 */
enum class ContentPhase { Loading, Error, Empty, Content }

/**
 * 内容区状态交叉淡入：骨架 → 内容、内容 ↔ 空 / 错误统一走 AppMotionPolicy.contentCrossfade，
 * 系统关闭动画时直接瞬切；只做淡入淡出，不加位移以免布局跳动。
 */
@Composable
fun ContentStateCrossfade(
    state: ContentPhase,
    modifier: Modifier = Modifier,
    contentAlignment: Alignment = Alignment.TopStart,
    content: @Composable (ContentPhase) -> Unit,
) {
    val motion = LocalAppMotion.current
    AnimatedContent(
        targetState = state,
        modifier = modifier,
        transitionSpec = { motion.contentCrossfade() },
        contentAlignment = contentAlignment,
        label = "contentStateCrossfade",
    ) { phase ->
        content(phase)
    }
}
