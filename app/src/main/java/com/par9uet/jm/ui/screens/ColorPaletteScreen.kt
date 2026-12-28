package com.par9uet.jm.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_CUSTOM
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_DEFAULT
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_MONET
import com.par9uet.jm.store.LocalSettingManager
import com.par9uet.jm.ui.components.CommonScaffold
import com.par9uet.jm.ui.theme.colorPalettePresets
import com.par9uet.jm.ui.theme.findColorPalettePreset
import com.par9uet.jm.ui.theme.lightScheme
import com.par9uet.jm.ui.theme.toColorOrNull
import org.koin.compose.getKoin

private enum class ColorSlot(val label: String) {
    Primary("主色"),
    Secondary("辅助色"),
    Tertiary("第三色"),
    Error("错误色");

    companion object {
        fun fromIndex(index: Int): ColorSlot = entries.getOrElse(index) { Primary }
    }
}

@Composable
fun ColorPaletteScreen(
    localSettingManager: LocalSettingManager = getKoin().get(),
) {
    val localSetting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var editingSlot by remember { mutableStateOf<ColorSlot?>(null) }

    val currentPreset = findColorPalettePreset(localSetting.colorPalettePreset)
    // 当前生效的四色：莫奈取色时从动态色获取，其余从预设/自定义获取
    val effectiveColors = remember(localSetting) {
        if (localSetting.colorPalettePreset == COLOR_PALETTE_PRESET_MONET &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
        ) {
            val ds = dynamicLightColorScheme(context)
            listOf(ds.primary, ds.secondary, ds.tertiary, ds.error)
        } else {
            val scheme = currentPreset?.light ?: lightScheme
            listOf(
                localSetting.customColorPrimary?.toColorOrNull() ?: scheme.primary,
                localSetting.customColorSecondary?.toColorOrNull() ?: scheme.secondary,
                localSetting.customColorTertiary?.toColorOrNull() ?: scheme.tertiary,
                localSetting.customColorError?.toColorOrNull() ?: scheme.error,
            )
        }
    }
    val hasCustomOverride = localSetting.customColorPrimary != null ||
            localSetting.customColorSecondary != null ||
            localSetting.customColorTertiary != null ||
            localSetting.customColorError != null

    CommonScaffold(title = "调色板") {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Section(title = "当前配色") {
                    ColorPreviewRow(colors = effectiveColors)
                }
            }
            item {
                Section(title = "预设方案") {
                    PresetGrid(
                        selectedPreset = localSetting.colorPalettePreset,
                        hasCustomOverride = hasCustomOverride,
                        onSelect = { presetId ->
                            // 只切预设：自定义四色留在设置里，切回「自定义」时继续生效
                            localSettingManager.updateColorPalettePreset(presetId)
                        }
                    )
                }
            }
            item {
                Section(title = "自定义颜色") {
                    ColorSlotRow(
                        label = ColorSlot.Primary.label,
                        color = effectiveColors[0],
                        onPick = { editingSlot = ColorSlot.Primary }
                    )
                    ColorSlotRow(
                        label = ColorSlot.Secondary.label,
                        color = effectiveColors[1],
                        onPick = { editingSlot = ColorSlot.Secondary }
                    )
                    ColorSlotRow(
                        label = ColorSlot.Tertiary.label,
                        color = effectiveColors[2],
                        onPick = { editingSlot = ColorSlot.Tertiary }
                    )
                    ColorSlotRow(
                        label = ColorSlot.Error.label,
                        color = effectiveColors[3],
                        onPick = { editingSlot = ColorSlot.Error }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = {
                            localSettingManager.updateCustomColor(null, null, null, null)
                            localSettingManager.updateColorPalettePreset(COLOR_PALETTE_PRESET_DEFAULT)
                        }) {
                            Icon(Icons.Rounded.RestartAlt, contentDescription = null)
                            Spacer(Modifier.width(4.dp))
                            Text("重置为默认")
                        }
                    }
                }
            }
        }
    }

    editingSlot?.let { slot ->
        ColorPickerDialog(
            slot = slot,
            initialColor = when (slot) {
                ColorSlot.Primary -> effectiveColors[0]
                ColorSlot.Secondary -> effectiveColors[1]
                ColorSlot.Tertiary -> effectiveColors[2]
                ColorSlot.Error -> effectiveColors[3]
            },
            onDismiss = { editingSlot = null },
            onConfirm = { newColor ->
                val hex = newColor.toArgbHex()
                val primary = if (slot == ColorSlot.Primary) hex else localSetting.customColorPrimary
                val secondary = if (slot == ColorSlot.Secondary) hex else localSetting.customColorSecondary
                val tertiary = if (slot == ColorSlot.Tertiary) hex else localSetting.customColorTertiary
                val error = if (slot == ColorSlot.Error) hex else localSetting.customColorError
                // 一旦自定义颜色，预设自动切到 custom
                if (localSetting.colorPalettePreset != COLOR_PALETTE_PRESET_CUSTOM) {
                    localSettingManager.updateColorPalettePreset(COLOR_PALETTE_PRESET_CUSTOM)
                }
                localSettingManager.updateCustomColor(primary, secondary, tertiary, error)
                editingSlot = null
            }
        )
    }
}

@Composable
private fun Section(title: String, content: @Composable ColumnScope.() -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            modifier = Modifier.padding(horizontal = 4.dp),
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
private fun ColorPreviewRow(colors: List<Color>) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        colors.forEach { color ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(1.6f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun PresetGrid(
    selectedPreset: String,
    hasCustomOverride: Boolean,
    onSelect: (String) -> Unit
) {
    val context = LocalContext.current
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        // 莫奈取色（仅 Android 12+）
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val dynamicLight = remember { dynamicLightColorScheme(context) }
            val dynamicDark = remember { dynamicDarkColorScheme(context) }
            PresetItem(
                name = "莫奈取色",
                lightScheme = dynamicLight,
                darkScheme = dynamicDark,
                selected = selectedPreset == COLOR_PALETTE_PRESET_MONET,
                onClick = { onSelect(COLOR_PALETTE_PRESET_MONET) }
            )
        }
        colorPalettePresets.forEach { preset ->
            PresetItem(
                name = preset.name,
                lightScheme = preset.light,
                darkScheme = preset.dark,
                selected = preset.id == selectedPreset,
                onClick = { onSelect(preset.id) }
            )
        }
        if (hasCustomOverride) {
            val customSelected = selectedPreset == COLOR_PALETTE_PRESET_CUSTOM
            val customBorder = if (customSelected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.outlineVariant
            Card(
                onClick = { onSelect(COLOR_PALETTE_PRESET_CUSTOM) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (customSelected) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerLow
                ),
                border = androidx.compose.foundation.BorderStroke(
                    if (customSelected) 2.dp else 1.dp,
                    customBorder
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "自定义",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = if (customSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (customSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (customSelected) "正在使用自定义四色" else "已保存的自定义四色，点击切回",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (customSelected) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (customSelected) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetItem(
    name: String,
    lightScheme: ColorScheme,
    darkScheme: ColorScheme,
    selected: Boolean,
    onClick: () -> Unit
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
    val borderWidth = if (selected) 2.dp else 1.dp
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = androidx.compose.foundation.BorderStroke(borderWidth, borderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SchemeSwatch(lightScheme)
            SchemeSwatch(darkScheme)
            Text(
                modifier = Modifier.weight(1f),
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                else MaterialTheme.colorScheme.onSurface
            )
            if (selected) {
                Icon(
                    Icons.Rounded.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

/** 预设小样：背景 + 主色圆点 + 文字色横条，浅/深各一份。 */
@Composable
private fun SchemeSwatch(scheme: ColorScheme) {
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 32.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(scheme.background)
            .border(1.dp, scheme.outlineVariant, RoundedCornerShape(8.dp))
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 6.dp)
                .size(10.dp)
                .clip(CircleShape)
                .background(scheme.primary)
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 6.dp, bottom = 7.dp)
                .size(width = 20.dp, height = 3.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(scheme.onSurface)
        )
    }
}

@Composable
private fun ColorSlotRow(
    label: String,
    color: Color,
    onPick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPick)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
        )
        Text(
            modifier = Modifier.weight(1f),
            text = label,
            style = MaterialTheme.typography.bodyLarge
        )
        FilledTonalIconButton(onClick = onPick) {
            Icon(Icons.Rounded.Colorize, contentDescription = "编辑颜色")
        }
    }
}

@Composable
private fun ColorPickerDialog(
    slot: ColorSlot,
    initialColor: Color,
    onDismiss: () -> Unit,
    onConfirm: (Color) -> Unit
) {
    var red by remember { mutableStateOf((initialColor.red * 255).toInt()) }
    var green by remember { mutableStateOf((initialColor.green * 255).toInt()) }
    var blue by remember { mutableStateOf((initialColor.blue * 255).toInt()) }
    val currentColor = Color(red, green, blue)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择${slot.label}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(currentColor)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                )
                ColorSliderRow(label = "红", value = red, color = Color(0xFFE53935)) { red = it }
                ColorSliderRow(label = "绿", value = green, color = Color(0xFF43A047)) { green = it }
                ColorSliderRow(label = "蓝", value = blue, color = Color(0xFF1E88E5)) { blue = it }
                Text(
                    text = "HEX: ${currentColor.toArgbHex()}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(currentColor) }) { Text("确定") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("取消") }
        }
    )
}

@Composable
private fun ColorSliderRow(
    label: String,
    value: Int,
    color: Color,
    onChange: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.width(28.dp)
        )
        Slider(
            modifier = Modifier.weight(1f),
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt().coerceIn(0, 255)) },
            valueRange = 0f..255f,
            steps = 0
        )
        Text(
            text = "$value",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(32.dp)
        )
    }
}

private fun Color.toArgbHex(): String {
    val argb = (0xFF shl 24) or
            ((red * 255).toInt() shl 16) or
            ((green * 255).toInt() shl 8) or
            (blue * 255).toInt()
    return "#${argb.toUInt().toString(16).uppercase().padStart(8, '0')}"
}
