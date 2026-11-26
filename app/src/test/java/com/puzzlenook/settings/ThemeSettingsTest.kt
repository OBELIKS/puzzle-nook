package com.puzzlenook.settings

import org.junit.Assert.assertEquals
import org.junit.Test

class ThemeSettingsTest {
    @Test
    fun oldValuesMapToPaletteAndBrightness() {
        for (onyx in listOf(false, true)) {
            assertEquals(ThemePalette.NOOK to Brightness.SYSTEM, migrateTheme("SYSTEM", onyx))
            assertEquals(ThemePalette.NOOK to Brightness.LIGHT, migrateTheme("LIGHT", onyx))
            assertEquals(ThemePalette.NOOK to Brightness.DARK, migrateTheme("DARK", onyx))
            assertEquals(ThemePalette.EINK to Brightness.SYSTEM, migrateTheme("EINK", onyx))
        }
    }

    @Test
    fun missingOrUnknownDependsOnDevice() {
        for (old in listOf(null, "", "garbage", "system", "MATERIAL")) {
            assertEquals(ThemePalette.NOOK to Brightness.SYSTEM, migrateTheme(old, false))
            assertEquals(ThemePalette.EINK to Brightness.SYSTEM, migrateTheme(old, true))
        }
    }
}
