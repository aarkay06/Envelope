package com.envelope.core.database

import com.envelope.core.domain.ThemeMode
import com.envelope.core.domain.ThemePreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class FakeThemePreferences : ThemePreferences {
    private val _themeMode = MutableStateFlow(ThemeMode.SYSTEM)
    override val themeMode: Flow<ThemeMode> = _themeMode
    
    override suspend fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
    }
}

class ThemePreferencesTest {
    @Test
    fun testThemeModeSwitching() = runBlocking {
        val prefs = FakeThemePreferences()
        
        // Verify default value is SYSTEM
        assertEquals(ThemeMode.SYSTEM, prefs.themeMode.first())
        
        // Switch to DARK mode and verify
        prefs.setThemeMode(ThemeMode.DARK)
        assertEquals(ThemeMode.DARK, prefs.themeMode.first())
        
        // Switch to LIGHT mode and verify
        prefs.setThemeMode(ThemeMode.LIGHT)
        assertEquals(ThemeMode.LIGHT, prefs.themeMode.first())
    }
}
