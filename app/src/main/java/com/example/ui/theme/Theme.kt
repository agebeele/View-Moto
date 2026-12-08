package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.model.VisualThemeMode

fun createCockpitColorScheme(
    themeMode: VisualThemeMode,
    isDarkMode: Boolean = themeMode != VisualThemeMode.SOLAR_DAY
): ColorScheme {
    val primaryAccent = if (isDarkMode) {
        when (themeMode) {
            VisualThemeMode.NEON_MAGENTA -> NeonMagenta
            VisualThemeMode.CYBER_CYAN -> CyberCyan
            VisualThemeMode.RACING_ORANGE -> RacingOrange
            VisualThemeMode.ACID_LIME -> AcidLime
            VisualThemeMode.SOLAR_DAY -> CyberCyan
        }
    } else {
        when (themeMode) {
            VisualThemeMode.NEON_MAGENTA -> Color(0xFFD8006C)
            VisualThemeMode.CYBER_CYAN -> Color(0xFF0088A8)
            VisualThemeMode.RACING_ORANGE -> Color(0xFFD95800)
            VisualThemeMode.ACID_LIME -> Color(0xFF3E9E00)
            VisualThemeMode.SOLAR_DAY -> Color(0xFFD8006C)
        }
    }

    val secondaryAccent = if (isDarkMode) {
        when (themeMode) {
            VisualThemeMode.NEON_MAGENTA -> CyberCyan
            VisualThemeMode.CYBER_CYAN -> NeonMagenta
            VisualThemeMode.RACING_ORANGE -> WarningAmber
            VisualThemeMode.ACID_LIME -> CyberCyan
            VisualThemeMode.SOLAR_DAY -> NeonMagenta
        }
    } else {
        when (themeMode) {
            VisualThemeMode.NEON_MAGENTA -> Color(0xFF007A99)
            VisualThemeMode.CYBER_CYAN -> Color(0xFFD8006C)
            VisualThemeMode.RACING_ORANGE -> Color(0xFFB56A00)
            VisualThemeMode.ACID_LIME -> Color(0xFF007A99)
            VisualThemeMode.SOLAR_DAY -> Color(0xFF007A99)
        }
    }

    return if (!isDarkMode) {
        lightColorScheme(
            primary = primaryAccent,
            onPrimary = Color.White,
            primaryContainer = primaryAccent.copy(alpha = 0.14f),
            onPrimaryContainer = SolarDayText,
            secondary = secondaryAccent,
            onSecondary = Color.White,
            background = SolarDayBackground,
            onBackground = SolarDayText,
            surface = SolarDaySurface,
            onSurface = SolarDayText,
            surfaceVariant = SolarDayCard,
            surfaceContainerHighest = SolarDaySubtleSurface,
            onSurfaceVariant = SolarDaySecondaryText,
            outline = SolarDayBorder,
            outlineVariant = SolarDayBorder,
            error = AlertRed,
            onError = Color.White
        )
    } else {
        darkColorScheme(
            primary = primaryAccent,
            onPrimary = Color.Black,
            primaryContainer = primaryAccent.copy(alpha = 0.25f),
            onPrimaryContainer = HighContrastWhite,
            secondary = secondaryAccent,
            onSecondary = Color.Black,
            background = CockpitBackground,
            onBackground = HighContrastWhite,
            surface = CockpitSurface,
            onSurface = HighContrastWhite,
            surfaceVariant = CockpitCardBg,
            surfaceContainerHighest = Color(0xFF13141C),
            onSurfaceVariant = HighContrastGray,
            outline = CockpitCardBorder,
            outlineVariant = CockpitCardBorder,
            error = AlertRed,
            onError = Color.White
        )
    }
}

@Composable
fun MotoDashTheme(
    themeMode: VisualThemeMode = VisualThemeMode.NEON_MAGENTA,
    isDarkMode: Boolean = themeMode != VisualThemeMode.SOLAR_DAY,
    content: @Composable () -> Unit
) {
    val colorScheme = createCockpitColorScheme(themeMode = themeMode, isDarkMode = isDarkMode)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDarkMode
                controller.isAppearanceLightNavigationBars = !isDarkMode
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
