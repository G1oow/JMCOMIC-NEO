package com.par9uet.jm.ui.screens.tabScreen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val LocalTabHeader = staticCompositionLocalOf<(@Composable () -> Unit)?> { null }

@Composable
fun TabHeader(
    inset: Dp,
    title: String? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(
            top = inset + 4.dp,
            bottom = if (title == null) 0.dp else 4.dp,
        )
    ) {
        if (title != null) {
            Text(
                modifier = Modifier.semantics { heading() },
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.W800,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
