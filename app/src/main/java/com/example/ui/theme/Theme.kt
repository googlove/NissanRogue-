package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.graphics.Color
import com.example.data.preferences.ThemeMode

val LocalLiquidGlassEnabled = compositionLocalOf { true }
val LocalIsDarkTheme = compositionLocalOf { true }

private val RogueDarkColorScheme = darkColorScheme(
    primary = CyanGlow,
    onPrimary = Color(0xFF042033),
    primaryContainer = CyanContainerDark,
    onPrimaryContainer = Color(0xFFBAE6FD),
    secondary = NissanCrimsonLight,
    onSecondary = Color(0xFF3E060C),
    secondaryContainer = CrimsonContainerDark,
    onSecondaryContainer = Color(0xFFFFD6DA),
    tertiary = StatusHealthy,
    onTertiary = Color(0xFF022C22),
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = DarkOutline,
    outlineVariant = Color(0xFF1E293B),
    error = StatusCritical,
    onError = Color.White
)

private val RogueLightColorScheme = lightColorScheme(
    primary = CyanDeep,
    onPrimary = Color.White,
    primaryContainer = CyanContainerLight,
    onPrimaryContainer = Color(0xFF063251),
    secondary = NissanCrimson,
    onSecondary = Color.White,
    secondaryContainer = CrimsonContainerLight,
    onSecondaryContainer = Color(0xFF5F0B14),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = LightSurfaceHigh,
    outline = LightOutline,
    outlineVariant = Color(0xFFDCE5F2),
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun RogueDiagTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    liquidGlassEnabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) RogueDarkColorScheme else RogueLightColorScheme

    CompositionLocalProvider(
        LocalLiquidGlassEnabled provides liquidGlassEnabled,
        LocalIsDarkTheme provides isDark
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RogueDiagTypography,
            content = content
        )
    }
}
