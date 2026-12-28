package com.par9uet.jm.ui.theme

import android.os.Build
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
            scheme = applyCustomColors(scheme, isDark) { slot ->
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

    CompositionLocalProvider(LocalExtendedColors provides extendedColorScheme) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = colorScheme.background,
                content = content
            )
        }
    }
}
