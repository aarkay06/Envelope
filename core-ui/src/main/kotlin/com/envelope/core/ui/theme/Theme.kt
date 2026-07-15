@file:Suppress("FunctionNaming")

package com.envelope.core.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.envelope.core.domain.ThemeMode
import com.envelope.core.domain.ThemePreferences
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThemeController @Inject constructor(
    private val themePreferences: ThemePreferences
) {
    val themeMode: Flow<ThemeMode> = themePreferences.themeMode

    suspend fun setThemeMode(mode: ThemeMode) {
        themePreferences.setThemeMode(mode)
    }
}

val LocalThemeMode = staticCompositionLocalOf { ThemeMode.SYSTEM }

object EnvelopeTheme {
    val colors: EnvelopeColors
        @Composable
        get() = LocalEnvelopeColors.current

    val typography: EnvelopeTypography
        @Composable
        get() = LocalEnvelopeTypography.current
}

@Composable
fun EnvelopeTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colors = if (darkTheme) DarkEnvelopeColors else LightEnvelopeColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                // edge-to-edge system bars handling
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !darkTheme
                    isAppearanceLightNavigationBars = !darkTheme
                }
            }
        }
    }

    // Material 3 fallback/mapping
    val materialColorScheme = if (darkTheme) {
        darkColorScheme(
            background = colors.background,
            surface = colors.surface,
            onBackground = colors.textPrimary,
            onSurface = colors.textPrimary,
            primary = colors.ledger,
            onPrimary = colors.background,
            error = colors.rust,
            onError = colors.background
        )
    } else {
        lightColorScheme(
            background = colors.background,
            surface = colors.surface,
            onBackground = colors.textPrimary,
            onSurface = colors.textPrimary,
            primary = colors.ledger,
            onPrimary = colors.background,
            error = colors.rust,
            onError = colors.background
        )
    }

    CompositionLocalProvider(
        LocalEnvelopeColors provides colors,
        LocalEnvelopeTypography provides DefaultEnvelopeTypography,
        LocalThemeMode provides themeMode
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            content = content
        )
    }
}
