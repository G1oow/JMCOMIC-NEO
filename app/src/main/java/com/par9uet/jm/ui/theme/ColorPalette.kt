package com.par9uet.jm.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_ANT
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_APPLE
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_CUSTOM
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_DEFAULT
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_FLUENT
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_FOREST
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_GITHUB
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_LAVENDER
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_MATERIAL
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_OCEAN
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_SUNSET
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

/**
 * 内置调色盘预设：一套预设 = 完整浅色 ColorScheme + 完整深色 ColorScheme + 扩展色。
 * 这是预设的唯一数据源，主题装配与设置页都从这里读取。
 */
@Immutable
data class ColorPalettePreset(
    val id: String,
    val name: String,
    val light: ColorScheme,
    val dark: ColorScheme,
    val lightExtras: PaletteExtras,
    val darkExtras: PaletteExtras,
)

// ---------- 颜色计算（纯函数，便于单测） ----------

internal fun Color.relativeLuminance(): Float {
    fun channel(value: Float): Float =
        if (value <= 0.03928f) value / 12.92f else ((value + 0.055f) / 1.055f).pow(2.4f)
    return 0.2126f * channel(red) + 0.7152f * channel(green) + 0.0722f * channel(blue)
}

/** WCAG 对比度，正文需 >= 4.5，大字/图标需 >= 3。 */
internal fun contrastRatio(first: Color, second: Color): Float {
    val l1 = first.relativeLuminance()
    val l2 = second.relativeLuminance()
    return (max(l1, l2) + 0.05f) / (min(l1, l2) + 0.05f)
}

/** 在给定底色上放文字/图标时选黑或白，保证足够对比度。 */
internal fun Color.onColor(): Color = if (relativeLuminance() > 0.45f) Color.Black else Color.White

internal fun Color.mix(other: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        red = red * (1f - f) + other.red * f,
        green = green * (1f - f) + other.green * f,
        blue = blue * (1f - f) + other.blue * f,
        alpha = alpha * (1f - f) + other.alpha * f,
    )
}

internal fun Color.alphaOver(background: Color, alpha: Float): Color =
    copy(alpha = alpha).compositeOver(background)

internal fun Color.compositeOver(background: Color): Color {
    val fgAlpha = alpha
    if (fgAlpha >= 1f) return this
    val a = fgAlpha + background.alpha * (1f - fgAlpha)
    if (a <= 0f) return Color.Transparent
    val r = (red * fgAlpha + background.red * background.alpha * (1f - fgAlpha)) / a
    val g = (green * fgAlpha + background.green * background.alpha * (1f - fgAlpha)) / a
    val b = (blue * fgAlpha + background.blue * background.alpha * (1f - fgAlpha)) / a
    return Color(r, g, b, a)
}

/** 旋转色相，用于只提供主色的设计系统里推导第三色，避免落回 Material 默认紫。 */
internal fun Color.rotateHue(degrees: Float): Color {
    val maxChannel = max(red, max(green, blue))
    val minChannel = min(red, min(green, blue))
    val delta = maxChannel - minChannel
    val lightness = (maxChannel + minChannel) / 2f
    val saturation = if (delta == 0f) 0f else delta / (1f - abs(2f * lightness - 1f))
    val hue = when {
        delta == 0f -> 0f
        maxChannel == red -> 60f * (((green - blue) / delta) % 6f)
        maxChannel == green -> 60f * (((blue - red) / delta) + 2f)
        else -> 60f * (((red - green) / delta) + 4f)
    }
    val shifted = ((hue + degrees) % 360f + 360f) % 360f
    val c = (1f - abs(2f * lightness - 1f)) * saturation
    val x = c * (1f - abs((shifted / 60f) % 2f - 1f))
    val m = lightness - c / 2f
    val (r, g, b) = when {
        shifted < 60f -> Triple(c, x, 0f)
        shifted < 120f -> Triple(x, c, 0f)
        shifted < 180f -> Triple(0f, c, x)
        shifted < 240f -> Triple(0f, x, c)
        shifted < 300f -> Triple(x, 0f, c)
        else -> Triple(c, 0f, x)
    }
    return Color(r + m, g + m, b + m, 1f)
}

internal fun String?.toColorOrNull(): Color? {
    val text = this?.trim().orEmpty()
    if (text.isEmpty()) return null
    return runCatching {
        val hex = text.removePrefix("#")
        val value = if (hex.length == 6) "FF$hex".toLong(16) else hex.toLong(16)
        Color(value.toInt())
    }.getOrNull()
}

// ---------- 由核心 token 组装完整 ColorScheme ----------

private fun schemeFromTokens(
    isDark: Boolean,
    background: Color,
    surface: Color,
    onSurface: Color,
    onSurfaceVariant: Color,
    border: Color,
    primary: Color,
    secondary: Color,
    tertiary: Color,
    error: Color,
): ColorScheme {
    val containerBase = if (isDark) surface else background
    val containerAlpha = if (isDark) 0.30f else 0.14f
    val surfaceContainerLowest = if (isDark) background.mix(Color.Black, 0.35f) else surface
    val surfaceContainerLow = background.mix(surface, if (isDark) 0.35f else 0.5f)
    val surfaceContainer = surface
    val surfaceContainerHigh = surface.mix(onSurface, if (isDark) 0.05f else 0.035f)
    val surfaceContainerHighest = surface.mix(onSurface, if (isDark) 0.09f else 0.07f)
    val outlineVariant = border.mix(background, if (isDark) 0.45f else 0.5f)
    val surfaceDim = if (isDark) background else background.mix(onSurface, 0.08f)
    val surfaceBright = if (isDark) surface.mix(onSurface, 0.14f) else background
    val builder = if (isDark) darkColorScheme() else lightColorScheme()
    return builder.copy(
        primary = primary,
        onPrimary = primary.onColor(),
        primaryContainer = primary.alphaOver(containerBase, containerAlpha),
        onPrimaryContainer = if (isDark) primary else onSurface,
        inversePrimary = primary,
        secondary = secondary,
        onSecondary = secondary.onColor(),
        secondaryContainer = secondary.alphaOver(containerBase, containerAlpha),
        onSecondaryContainer = if (isDark) secondary else onSurface,
        tertiary = tertiary,
        onTertiary = tertiary.onColor(),
        tertiaryContainer = tertiary.alphaOver(containerBase, containerAlpha),
        onTertiaryContainer = if (isDark) tertiary else onSurface,
        background = background,
        onBackground = onSurface,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceContainerHigh,
        onSurfaceVariant = onSurfaceVariant,
        surfaceTint = primary,
        inverseSurface = onSurface,
        inverseOnSurface = background,
        error = error,
        onError = error.onColor(),
        errorContainer = error.alphaOver(containerBase, containerAlpha),
        onErrorContainer = if (isDark) error else onSurface,
        outline = border,
        outlineVariant = outlineVariant,
        scrim = Color.Black,
        surfaceBright = surfaceBright,
        surfaceDim = surfaceDim,
        surfaceContainer = surfaceContainer,
        surfaceContainerHigh = surfaceContainerHigh,
        surfaceContainerHighest = surfaceContainerHighest,
        surfaceContainerLow = surfaceContainerLow,
        surfaceContainerLowest = surfaceContainerLowest,
    )
}

private fun defaultExtras(isDark: Boolean): PaletteExtras = if (isDark) {
    PaletteExtras(
        success = successDark,
        successContainer = successContainerDark,
        onSuccessContainer = onSuccessContainerDark,
        textTertiary = textTertiaryDark,
        textDisabled = textDisabledDark,
    )
} else {
    PaletteExtras(
        success = successLight,
        successContainer = successContainerLight,
        onSuccessContainer = onSuccessContainerLight,
        textTertiary = textTertiaryLight,
        textDisabled = textDisabledLight,
    )
}

// 旧版四色预设：沿用默认中性色，只替换 primary/secondary/tertiary/error
private fun legacyPreset(
    id: String,
    name: String,
    lightColors: List<Color>,
    darkColors: List<Color>,
): ColorPalettePreset = ColorPalettePreset(
    id = id,
    name = name,
    light = schemeFromTokens(
        isDark = false,
        background = backgroundLight,
        surface = surfaceLight,
        onSurface = onSurfaceLight,
        onSurfaceVariant = onSurfaceVariantLight,
        border = outlineLight,
        primary = lightColors[0],
        secondary = lightColors[1],
        tertiary = lightColors[2],
        error = lightColors[3],
    ),
    dark = schemeFromTokens(
        isDark = true,
        background = backgroundDark,
        surface = surfaceDark,
        onSurface = onSurfaceDark,
        onSurfaceVariant = onSurfaceVariantDark,
        border = outlineDark,
        primary = darkColors[0],
        secondary = darkColors[1],
        tertiary = darkColors[2],
        error = darkColors[3],
    ),
    lightExtras = defaultExtras(false),
    darkExtras = defaultExtras(true),
)

// ---------- 大厂设计系统预设 ----------

/** 设计系统给出的核心 token，其余角色按 M3 色阶由这些 token 推导。 */
private class DesignTokens(
    val background: Long,
    val surface: Long,
    val onSurface: Long,
    val onSurfaceVariant: Long,
    val border: Long,
    val primary: Long,
    val success: Long,
    val danger: Long,
)

private fun designSystemPreset(
    id: String,
    name: String,
    light: DesignTokens,
    dark: DesignTokens,
): ColorPalettePreset {
    val lightScheme = designScheme(light, isDark = false)
    val darkScheme = designScheme(dark, isDark = true)
    return ColorPalettePreset(
        id = id,
        name = name,
        light = lightScheme,
        dark = darkScheme,
        lightExtras = designExtras(light, lightScheme, isDark = false),
        darkExtras = designExtras(dark, darkScheme, isDark = true),
    )
}

private fun designScheme(tokens: DesignTokens, isDark: Boolean): ColorScheme {
    val primary = Color(tokens.primary)
    // 辅助色取主色与中性次文字色的混合，保证各预设的中性差异能体现在 secondary 上
    val secondary = primary.mix(Color(tokens.onSurfaceVariant), 0.72f)
    val tertiary = primary.rotateHue(60f)
    return schemeFromTokens(
        isDark = isDark,
        background = Color(tokens.background),
        surface = Color(tokens.surface),
        onSurface = Color(tokens.onSurface),
        onSurfaceVariant = Color(tokens.onSurfaceVariant),
        border = Color(tokens.border),
        primary = primary,
        secondary = secondary,
        tertiary = tertiary,
        error = Color(tokens.danger),
    )
}

private fun designExtras(tokens: DesignTokens, scheme: ColorScheme, isDark: Boolean): PaletteExtras {
    val success = Color(tokens.success)
    val secondaryText = Color(tokens.onSurfaceVariant)
    return PaletteExtras(
        success = success,
        successContainer = success.alphaOver(scheme.surface, if (isDark) 0.26f else 0.14f),
        onSuccessContainer = if (isDark) success else success.mix(Color.Black, 0.55f),
        textTertiary = secondaryText,
        textDisabled = secondaryText.alphaOver(scheme.surface, 0.45f),
    )
}

private val appleLight = DesignTokens(
    background = 0xFFFFFFFF,
    surface = 0xFFF2F2F7,
    onSurface = 0xFF000000,
    onSurfaceVariant = 0xFF8A8A8E,
    border = 0xFFC6C6C8,
    primary = 0xFF007AFF,
    success = 0xFF34C759,
    danger = 0xFFFF3B30,
)
private val appleDark = DesignTokens(
    background = 0xFF000000,
    surface = 0xFF1C1C1E,
    onSurface = 0xFFFFFFFF,
    onSurfaceVariant = 0xFF98989F,
    border = 0xFF38383A,
    primary = 0xFF0A84FF,
    success = 0xFF30D158,
    danger = 0xFFFF453A,
)
private val materialLight = DesignTokens(
    background = 0xFFFEF7FF,
    surface = 0xFFE7E0EC,
    onSurface = 0xFF1D1B20,
    onSurfaceVariant = 0xFF49454F,
    border = 0xFF79747E,
    primary = 0xFF6750A4,
    success = 0xFF1B7F4B,
    danger = 0xFFB3261E,
)
private val materialDark = DesignTokens(
    background = 0xFF141218,
    surface = 0xFF49454F,
    onSurface = 0xFFE6E0E9,
    onSurfaceVariant = 0xFFCAC4D0,
    border = 0xFF938F99,
    primary = 0xFFD0BCFF,
    success = 0xFF7ED6A6,
    danger = 0xFFF2B8B5,
)
private val githubLight = DesignTokens(
    background = 0xFFFFFFFF,
    surface = 0xFFF6F8FA,
    onSurface = 0xFF1F2328,
    onSurfaceVariant = 0xFF59636E,
    border = 0xFFD1D9E0,
    primary = 0xFF0969DA,
    success = 0xFF1A7F37,
    danger = 0xFFD1242F,
)
private val githubDark = DesignTokens(
    background = 0xFF0D1117,
    surface = 0xFF161B22,
    onSurface = 0xFFE6EDF3,
    onSurfaceVariant = 0xFF848D97,
    border = 0xFF30363D,
    primary = 0xFF2F81F7,
    success = 0xFF3FB950,
    danger = 0xFFF85149,
)
private val fluentLight = DesignTokens(
    background = 0xFFFFFFFF,
    surface = 0xFFF5F5F5,
    onSurface = 0xFF242424,
    onSurfaceVariant = 0xFF616161,
    border = 0xFFD1D1D1,
    primary = 0xFF0F6CBD,
    success = 0xFF107C10,
    danger = 0xFFD13438,
)
private val fluentDark = DesignTokens(
    background = 0xFF1F1F1F,
    surface = 0xFF292929,
    onSurface = 0xFFFFFFFF,
    onSurfaceVariant = 0xFFD6D6D6,
    border = 0xFF484848,
    primary = 0xFF479EF5,
    success = 0xFF54B054,
    danger = 0xFFF1707B,
)
private val antLight = DesignTokens(
    background = 0xFFFFFFFF,
    surface = 0xFFF5F5F5,
    onSurface = 0xFF1F1F1F,
    onSurfaceVariant = 0xFF595959,
    border = 0xFFD9D9D9,
    primary = 0xFF1677FF,
    success = 0xFF52C41A,
    danger = 0xFFFF4D4F,
)
private val antDark = DesignTokens(
    background = 0xFF141414,
    surface = 0xFF1F1F1F,
    onSurface = 0xFFD9D9D9,
    onSurfaceVariant = 0xFFA6A6A6,
    border = 0xFF424242,
    primary = 0xFF1668DC,
    success = 0xFF49AA19,
    danger = 0xFFDC4446,
)

private val defaultPreset = ColorPalettePreset(
    id = COLOR_PALETTE_PRESET_DEFAULT,
    name = "默认蓝",
    light = lightScheme,
    dark = darkScheme,
    lightExtras = defaultExtras(false),
    darkExtras = defaultExtras(true),
)

val colorPalettePresets: List<ColorPalettePreset> = listOf(
    defaultPreset,
    legacyPreset(
        COLOR_PALETTE_PRESET_OCEAN,
        "海洋青",
        lightColors = listOf(Color(0xFF00696D), Color(0xFF4A6364), Color(0xFF48607E), Color(0xFFBA1A1A)),
        darkColors = listOf(Color(0xFF37C9CD), Color(0xFFB1CBCB), Color(0xFFB0C8E8), Color(0xFFFFB4AB)),
    ),
    legacyPreset(
        COLOR_PALETTE_PRESET_SUNSET,
        "日落橙",
        lightColors = listOf(Color(0xFF8C5000), Color(0xFF735C2D), Color(0xFF9C4146), Color(0xFFBA1A1A)),
        darkColors = listOf(Color(0xFFFFB866), Color(0xFFE0C68F), Color(0xFFFFB3B5), Color(0xFFFFB4AB)),
    ),
    legacyPreset(
        COLOR_PALETTE_PRESET_FOREST,
        "森林绿",
        lightColors = listOf(Color(0xFF2E6B3E), Color(0xFF4F6352), Color(0xFF38656A), Color(0xFFBA1A1A)),
        darkColors = listOf(Color(0xFF7CDFA0), Color(0xFFB6CCBC), Color(0xFFA0D0D3), Color(0xFFFFB4AB)),
    ),
    legacyPreset(
        COLOR_PALETTE_PRESET_LAVENDER,
        "薰衣紫",
        lightColors = listOf(Color(0xFF6750A4), Color(0xFF625B71), Color(0xFF7D5260), Color(0xFFBA1A1A)),
        darkColors = listOf(Color(0xFFD0BCFF), Color(0xFFCCC2DC), Color(0xFFEFB8C8), Color(0xFFFFB4AB)),
    ),
    designSystemPreset(COLOR_PALETTE_PRESET_APPLE, "Apple iOS", appleLight, appleDark),
    designSystemPreset(COLOR_PALETTE_PRESET_MATERIAL, "Google Material 3", materialLight, materialDark),
    designSystemPreset(COLOR_PALETTE_PRESET_GITHUB, "GitHub Primer", githubLight, githubDark),
    designSystemPreset(COLOR_PALETTE_PRESET_FLUENT, "Microsoft Fluent", fluentLight, fluentDark),
    designSystemPreset(COLOR_PALETTE_PRESET_ANT, "Ant Design", antLight, antDark),
)

fun findColorPalettePreset(id: String?): ColorPalettePreset? =
    colorPalettePresets.firstOrNull { it.id == id }

// ---------- 运行时覆盖：自定义四色 / AMOLED 纯黑 ----------

/** 只在预设选中「自定义」时叠加用户四色；其它预设原样返回，避免残留的自定义色干扰预设。 */
fun applyCustomColorsForPreset(
    base: ColorScheme,
    presetId: String?,
    isDark: Boolean,
    customOverride: (Int) -> String?,
): ColorScheme = if (presetId == COLOR_PALETTE_PRESET_CUSTOM) {
    applyCustomColors(base, isDark, customOverride)
} else {
    base
}

/** 用用户自定义四色覆盖 base 的主色系角色，未设置的颜色沿用 base。 */
fun applyCustomColors(
    base: ColorScheme,
    isDark: Boolean,
    customOverride: (Int) -> String?,
): ColorScheme {
    val primary = customOverride(0)?.toColorOrNull()
    val secondary = customOverride(1)?.toColorOrNull()
    val tertiary = customOverride(2)?.toColorOrNull()
    val error = customOverride(3)?.toColorOrNull()
    if (primary == null && secondary == null && tertiary == null && error == null) return base
    val containerBase = if (isDark) base.surface else base.background
    val containerAlpha = if (isDark) 0.30f else 0.14f
    val nextPrimary = primary ?: base.primary
    val nextSecondary = secondary ?: base.secondary
    val nextTertiary = tertiary ?: base.tertiary
    val nextError = error ?: base.error
    return base.copy(
        primary = nextPrimary,
        onPrimary = nextPrimary.onColor(),
        primaryContainer = nextPrimary.alphaOver(containerBase, containerAlpha),
        onPrimaryContainer = if (isDark) nextPrimary else base.onSurface,
        inversePrimary = nextPrimary,
        secondary = nextSecondary,
        onSecondary = nextSecondary.onColor(),
        secondaryContainer = nextSecondary.alphaOver(containerBase, containerAlpha),
        onSecondaryContainer = if (isDark) nextSecondary else base.onSurface,
        tertiary = nextTertiary,
        onTertiary = nextTertiary.onColor(),
        tertiaryContainer = nextTertiary.alphaOver(containerBase, containerAlpha),
        onTertiaryContainer = if (isDark) nextTertiary else base.onSurface,
        error = nextError,
        onError = nextError.onColor(),
        errorContainer = nextError.alphaOver(containerBase, containerAlpha),
        onErrorContainer = if (isDark) nextError else base.onSurface,
    )
}

private val AmoledSurfaceContainerLow = Color(0xFF0A0A0A)
private val AmoledSurfaceContainer = Color(0xFF101010)
private val AmoledSurfaceContainerHigh = Color(0xFF161616)
private val AmoledSurfaceContainerHighest = Color(0xFF1C1C1C)
private val AmoledSurfaceVariant = Color(0xFF141414)
private val AmoledOutlineVariant = Color(0xFF262626)

/** AMOLED 深色：中性色压到纯黑，主色/文字沿用当前预设的深色值。 */
fun ColorScheme.withAmoledBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = AmoledSurfaceContainerLow,
    surfaceContainer = AmoledSurfaceContainer,
    surfaceContainerHigh = AmoledSurfaceContainerHigh,
    surfaceContainerHighest = AmoledSurfaceContainerHighest,
    surfaceVariant = AmoledSurfaceVariant,
    outlineVariant = AmoledOutlineVariant,
    surfaceBright = AmoledSurfaceContainerHighest,
)
