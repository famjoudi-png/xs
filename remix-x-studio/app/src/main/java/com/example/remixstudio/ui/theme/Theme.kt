package com.example.remixstudio.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class ThemeMode(val labelEn: String, val labelFa: String) {
    SYSTEM("System Default", "پیش‌فرض سیستم"),
    LIGHT("Light Mode", "حالت روشن"),
    DARK("Dark Mode", "حالت تاریک")
}

private val DarkColorScheme = darkColorScheme(
    primary = TurquoisePrimary,
    onPrimary = MidnightBlack,
    primaryContainer = TurquoiseContainer,
    onPrimaryContainer = Color.White,
    secondary = CopperSecondary,
    onSecondary = MidnightBlack,
    secondaryContainer = CopperContainer,
    onSecondaryContainer = Color.White,
    background = MidnightBlack,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerRed,
    onErrorContainer = ErrorRed,
    outline = BorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF007A78),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC0EBEA),
    onPrimaryContainer = Color(0xFF00201F),
    secondary = Color(0xFF8B5000),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDCC2),
    onSecondaryContainer = Color(0xFF2E1500),
    background = Color(0xFFF8F9FA),
    onBackground = Color(0xFF191C1E),
    surface = Color.White,
    onSurface = Color(0xFF191C1E),
    surfaceVariant = Color(0xFFE0E3E5),
    onSurfaceVariant = Color(0xFF40484A),
    error = Color(0xFFBA1A1A),
    onError = Color.White,
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    outline = Color(0xFF70787D)
)

@Composable
fun RemixStudioTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colors = if (isDark) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colors,
        typography = StudioTypography,
        content = content
    )
}

