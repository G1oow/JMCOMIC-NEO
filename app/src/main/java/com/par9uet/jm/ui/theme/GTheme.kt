package com.par9uet.jm.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_MONET
import com.par9uet.jm.store.LocalSettingManager
import org.koin.compose.getKoin

val LocalExtendedColors = staticCompositionLocalOf<ExtendedColorScheme> {
    error("No extended color scheme provided")
}

object ExtendedTheme {
    val colors: ExtendedColorScheme
        @Composable
        get() = LocalExtendedColors.current
}

@Composable
fun AppTheme(
    localSettingManager: LocalSettingManager = getKoin().get(),
    content: @Composable () -> Unit
) {
    val setting by localSettingManager.localSettingState.collectAsStateWithLifecycle()
    val theme = setting.theme
    val context = LocalContext.current
    val isDark = when (theme) {
        "auto" -> isSystemInDarkTheme()
        "dark" -> true
        else -> false
    }
    // 仅当用户选择「莫奈取色」预设且系统支持动态色时才使用动态色
    val supportDynamic = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val useDynamic = setting.colorPalettePreset == COLOR_PALETTE_PRESET_MONET && supportDynamic
    val preset = findColorPalettePreset(setting.colorPalettePreset)
    val baseScheme = when {
        useDynamic && isDark -> dynamicDarkColorScheme(context)
        useDynamic -> dynamicLightColorScheme(context)
        preset != null -> if (isDark) preset.dark else preset.light
        isDark -> darkScheme
        else -> lightScheme
    }
    val colorScheme = run {
        var scheme = baseScheme
        // AMOLED 只压中性色到纯黑，主色与文字仍由当前预设决定
        if (isDark && setting.amoledDarkEnabled) scheme = scheme.withAmoledBlack()
        if (!useDynamic) {
            scheme = applyCustomColorsForPreset(scheme, setting.colorPalettePreset, isDark) { slot ->
                when (slot) {
                    0 -> setting.customColorPrimary
                    1 -> setting.customColorSecondary
                    2 -> setting.customColorTertiary
                    else -> setting.customColorError
                }
            }
        }
        scheme
    }
    val extras = if (useDynamic) null else preset?.let { if (isDark) it.darkExtras else it.lightExtras }
    val extendedColorScheme = extendedColorSchemeFor(colorScheme, isDark, extras)

    // 切换深浅色时同步刷新系统栏样式（状态栏/导航栏图标颜色）
    val view = androidx.compose.ui.platform.LocalView.current
    if (!view.isInEditMode) {
        androidx.compose.runtime.DisposableEffect(isDark) {
            val window = (view.context as android.app.Activity).window
            val controller = androidx.core.view.WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !isDark
            controller.isAppearanceLightNavigationBars = !isDark
            onDispose {}
        }
    }

    val motion = LocalAppMotion.current
    val animatedColorScheme = animateColorScheme(colorScheme, motion)
    val animatedExtendedColors = animateExtendedColorScheme(extendedColorScheme, motion)
    CompositionLocalProvider(LocalExtendedColors provides animatedExtendedColors) {
        MaterialTheme(
            colorScheme = animatedColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = animatedColorScheme.background,
                content = content
            )
        }
    }
}

/** 主题 / 配色预设切换时把各色槽渐变过去，避免整屏瞬切；时长与曲线走 AppMotionPolicy。 */
@Composable
private fun animateColorScheme(target: ColorScheme, motion: AppMotionPolicy): ColorScheme {
    if (!motion.enabled) return target
    val spec = tween<Color>(durationMillis = motion.expandCollapseMs, easing = motionStandardEasing)
    @Composable
    fun animate(color: Color, label: String): Color =
        animateColorAsState(targetValue = color, animationSpec = spec, label = label).value
    return target.copy(
        primary = animate(target.primary, "primary"),
        onPrimary = animate(target.onPrimary, "onPrimary"),
        primaryContainer = animate(target.primaryContainer, "primaryContainer"),
        onPrimaryContainer = animate(target.onPrimaryContainer, "onPrimaryContainer"),
        inversePrimary = animate(target.inversePrimary, "inversePrimary"),
        secondary = animate(target.secondary, "secondary"),
        onSecondary = animate(target.onSecondary, "onSecondary"),
        secondaryContainer = animate(target.secondaryContainer, "secondaryContainer"),
        onSecondaryContainer = animate(target.onSecondaryContainer, "onSecondaryContainer"),
        tertiary = animate(target.tertiary, "tertiary"),
        onTertiary = animate(target.onTertiary, "onTertiary"),
        tertiaryContainer = animate(target.tertiaryContainer, "tertiaryContainer"),
        onTertiaryContainer = animate(target.onTertiaryContainer, "onTertiaryContainer"),
        background = animate(target.background, "background"),
        onBackground = animate(target.onBackground, "onBackground"),
        surface = animate(target.surface, "surface"),
        onSurface = animate(target.onSurface, "onSurface"),
        surfaceVariant = animate(target.surfaceVariant, "surfaceVariant"),
        onSurfaceVariant = animate(target.onSurfaceVariant, "onSurfaceVariant"),
        surfaceTint = animate(target.surfaceTint, "surfaceTint"),
        inverseSurface = animate(target.inverseSurface, "inverseSurface"),
        inverseOnSurface = animate(target.inverseOnSurface, "inverseOnSurface"),
        error = animate(target.error, "error"),
        onError = animate(target.onError, "onError"),
        errorContainer = animate(target.errorContainer, "errorContainer"),
        onErrorContainer = animate(target.onErrorContainer, "errorContainer"),
        outline = animate(target.outline, "outline"),
        outlineVariant = animate(target.outlineVariant, "outlineVariant"),
        scrim = animate(target.scrim, "scrim"),
        surfaceBright = animate(target.surfaceBright, "surfaceBright"),
        surfaceDim = animate(target.surfaceDim, "surfaceDim"),
        surfaceContainer = animate(target.surfaceContainer, "surfaceContainer"),
        surfaceContainerHigh = animate(target.surfaceContainerHigh, "surfaceContainerHigh"),
        surfaceContainerHighest = animate(target.surfaceContainerHighest, "surfaceContainerHighest"),
        surfaceContainerLow = animate(target.surfaceContainerLow, "surfaceContainerLow"),
        surfaceContainerLowest = animate(target.surfaceContainerLowest, "surfaceContainerLowest"),
    )
}

/** 扩展色（标签色、成功色等）同样随主题切换渐变。 */
@Composable
private fun animateExtendedColorScheme(target: ExtendedColorScheme, motion: AppMotionPolicy): ExtendedColorScheme {
    if (!motion.enabled) return target
    val spec = tween<Color>(durationMillis = motion.expandCollapseMs, easing = motionStandardEasing)
    @Composable
    fun animate(color: Color, label: String): Color =
        animateColorAsState(targetValue = color, animationSpec = spec, label = label).value
    @Composable
    fun animateFamily(family: ColorFamily, label: String): ColorFamily = ColorFamily(
        color = animate(family.color, "$label.color"),
        onColor = animate(family.onColor, "$label.onColor"),
        colorContainer = animate(family.colorContainer, "$label.colorContainer"),
        onColorContainer = animate(family.onColorContainer, "$label.onColorContainer"),
    )
    return ExtendedColorScheme(
        contentTag = animateFamily(target.contentTag, "contentTag"),
        roleTag = animateFamily(target.roleTag, "roleTag"),
        workTag = animateFamily(target.workTag, "workTag"),
        success = animate(target.success, "success"),
        successContainer = animate(target.successContainer, "successContainer"),
        onSuccessContainer = animate(target.onSuccessContainer, "onSuccessContainer"),
        textTertiary = animate(target.textTertiary, "textTertiary"),
        textDisabled = animate(target.textDisabled, "textDisabled"),
    )
}
