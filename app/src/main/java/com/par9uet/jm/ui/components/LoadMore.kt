package com.par9uet.jm.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.par9uet.jm.R
import com.par9uet.jm.ui.theme.AppSizes
import com.par9uet.jm.ui.theme.ExtendedTheme

@Composable
fun LoadMore(
    isLoading: Boolean,
    hasMore: Boolean,
    errorMessage: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    val tertiaryColor = ExtendedTheme.colors.textTertiary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        when {
            isLoading -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.common_loading), style = MaterialTheme.typography.labelMedium, color = tertiaryColor)
                }
            }

            errorMessage != null && onRetry != null -> {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error,
                )
                TextButton(
                    onClick = onRetry,
                    modifier = Modifier.heightIn(min = AppSizes.MinTouchTarget),
                ) {
                    Text(stringResource(R.string.common_retry), style = MaterialTheme.typography.labelLarge)
                }
            }

            hasMore -> Text(stringResource(R.string.common_load_more), style = MaterialTheme.typography.labelMedium, color = tertiaryColor)
            else -> Text(stringResource(R.string.common_no_more), style = MaterialTheme.typography.labelMedium, color = tertiaryColor)
        }
    }
}
