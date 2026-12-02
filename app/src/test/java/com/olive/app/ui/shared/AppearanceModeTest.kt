package com.olive.app.ui.shared

import org.junit.Assert.*
import org.junit.Test

class AppearanceModeTest {
    @Test fun systemDefaultAndExplicitOverridesResolveIndependently() {
        assertEquals(AppearanceMode.SYSTEM, AppearanceMode.fromStored(null))
        assertEquals(AppearanceMode.SYSTEM, AppearanceMode.fromStored("unknown"))
        assertFalse(AppearanceMode.SYSTEM.isDark(false))
        assertTrue(AppearanceMode.SYSTEM.isDark(true))
        assertTrue(AppearanceMode.DARK.isDark(false))
        assertFalse(AppearanceMode.LIGHT.isDark(true))
    }
}
