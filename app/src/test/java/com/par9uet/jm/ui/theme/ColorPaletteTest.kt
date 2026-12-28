package com.par9uet.jm.ui.theme

import androidx.compose.ui.graphics.Color
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_CUSTOM
import com.par9uet.jm.data.models.COLOR_PALETTE_PRESET_DEFAULT
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ColorPaletteTest {

    @Test
    fun registryListsEveryBuiltInPresetOnce() {
        val ids = colorPalettePresets.map { it.id }
        assertEquals(ids.size, ids.toSet().size)
        assertEquals(
            listOf("default", "ocean", "sunset", "forest", "lavender", "apple", "material", "github", "fluent", "ant"),
            ids,
        )
    }

    @Test
    fun unknownOrMissingPresetIdResolvesToNull() {
        assertNull(findColorPalettePreset("not-a-preset"))
        assertNull(findColorPalettePreset(null))
        assertNotNull(findColorPalettePreset(COLOR_PALETTE_PRESET_DEFAULT))
    }

    @Test
    fun defaultPaletteMeetsAaContrastForTextRoles() {
        val preset = colorPalettePresets.first { it.id == COLOR_PALETTE_PRESET_DEFAULT }
        listOf(preset.light, preset.dark).forEach { scheme ->
            assertTrue(contrastRatio(scheme.onSurface, scheme.background) >= 4.5f)
            assertTrue(contrastRatio(scheme.onSurfaceVariant, scheme.background) >= 4.5f)
            assertTrue(contrastRatio(scheme.onPrimary, scheme.primary) >= 4.5f)
        }
        assertTrue(contrastRatio(preset.lightExtras.textTertiary, preset.light.background) >= 4.5f)
        assertTrue(contrastRatio(preset.darkExtras.textTertiary, preset.dark.background) >= 4.5f)
    }

    @Test
    fun designSystemPresetsKeepTheirNeutralTokens() {
        fun preset(id: String) = colorPalettePresets.first { it.id == id }
        assertEquals(Color(0xFFFFFFFF), preset("apple").light.background)
        assertEquals(Color(0xFFF2F2F7), preset("apple").light.surfaceContainer)
        assertEquals(Color(0xFF000000), preset("apple").dark.background)
        assertEquals(Color(0xFF1C1C1E), preset("apple").dark.surfaceContainer)
        assertEquals(Color(0xFFFEF7FF), preset("material").light.background)
        assertEquals(Color(0xFF141218), preset("material").dark.background)
        assertEquals(Color(0xFFF6F8FA), preset("github").light.surfaceContainer)
        assertEquals(Color(0xFF0D1117), preset("github").dark.background)
        assertEquals(Color(0xFF161B22), preset("github").dark.surfaceContainer)
        assertEquals(Color(0xFFF5F5F5), preset("fluent").light.surfaceContainer)
        assertEquals(Color(0xFF1F1F1F), preset("fluent").dark.background)
        assertEquals(Color(0xFF141414), preset("ant").dark.background)
        assertEquals(Color(0xFF1F1F1F), preset("ant").dark.surfaceContainer)
    }

    @Test
    fun amoledOverrideForcesPureBlackNeutralsAndKeepsPrimary() {
        val dark = colorPalettePresets.first { it.id == "github" }.dark
        val amoled = dark.withAmoledBlack()
        assertEquals(Color(0xFF000000), amoled.background)
        assertEquals(Color(0xFF000000), amoled.surface)
        assertEquals(Color(0xFF000000), amoled.surfaceContainerLowest)
        assertEquals(Color(0xFF0A0A0A), amoled.surfaceContainerLow)
        assertEquals(Color(0xFF101010), amoled.surfaceContainer)
        assertEquals(Color(0xFF161616), amoled.surfaceContainerHigh)
        assertEquals(Color(0xFF1C1C1C), amoled.surfaceContainerHighest)
        assertEquals(Color(0xFF262626), amoled.outlineVariant)
        assertEquals(dark.primary, amoled.primary)
        assertEquals(dark.onSurface, amoled.onSurface)
        assertEquals(dark.error, amoled.error)
    }

    @Test
    fun customColorsOverrideOnlyProvidedSlots() {
        val base = colorPalettePresets.first { it.id == COLOR_PALETTE_PRESET_DEFAULT }.light
        val overridden = applyCustomColors(base, isDark = false) { slot ->
            if (slot == 0) "#FF4F5F7F" else null
        }
        assertEquals(Color(0xFF4F5F7F), overridden.primary)
        assertEquals(base.secondary, overridden.secondary)
        assertEquals(base.background, overridden.background)
        assertEquals(base, applyCustomColors(base, isDark = false) { null })
    }

    @Test
    fun customColorsOnlyApplyToCustomPreset() {
        val base = colorPalettePresets.first { it.id == "apple" }.light
        val override = { slot: Int -> if (slot == 0) "#FF4F5F7F" else null }
        // 残留的自定义色不能在其它预设上生效
        assertEquals(base, applyCustomColorsForPreset(base, "apple", false, override))
        assertEquals(base, applyCustomColorsForPreset(base, null, false, override))
        val custom = applyCustomColorsForPreset(base, COLOR_PALETTE_PRESET_CUSTOM, false, override)
        assertEquals(Color(0xFF4F5F7F), custom.primary)
        assertEquals(base.secondary, custom.secondary)
    }

    @Test
    fun amoledCombinesWithEveryPreset() {
        colorPalettePresets.forEach { preset ->
            val amoled = preset.dark.withAmoledBlack()
            assertEquals(preset.id, Color(0xFF000000), amoled.background)
            assertEquals(preset.id, Color(0xFF000000), amoled.surface)
            assertEquals(preset.id, preset.dark.primary, amoled.primary)
            assertEquals(preset.id, preset.dark.onSurface, amoled.onSurface)
        }
    }

    @Test
    fun contrastRatioMatchesKnownValues() {
        assertEquals(21f, contrastRatio(Color.Black, Color.White), 0.05f)
        assertEquals(1f, contrastRatio(Color.White, Color.White), 0.001f)
    }
}
