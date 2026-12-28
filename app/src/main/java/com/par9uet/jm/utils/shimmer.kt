package com.par9uet.jm.utils

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import com.par9uet.jm.ui.theme.LocalAppMotion

fun Modifier.shimmer(): Modifier = composed {
    val baseColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val motion = LocalAppMotion.current
    if (!motion.enabled) {
        background(baseColor.copy(alpha = 0.85f))
    } else {
        val transition = rememberInfiniteTransition(label = "shimmer")
        val translateAnim = transition.animateFloat(
            initialValue = 0f,
            targetValue = 1000f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1300, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmerTranslate"
        )
        val shimmerColors = remember(baseColor) {
            listOf(
                baseColor.copy(alpha = 0.85f),
                baseColor.copy(alpha = 0.35f),
                baseColor.copy(alpha = 0.85f),
            )
        }
        // 在绘制阶段读取动画值：只触发重绘，不再每帧重组占位块并重建 Brush。
        drawBehind {
            val translate = translateAnim.value
            drawRect(
                brush = Brush.linearGradient(
                    colors = shimmerColors,
                    start = Offset.Zero,
                    end = Offset(x = translate, y = translate)
                )
            )
        }
    }
}
