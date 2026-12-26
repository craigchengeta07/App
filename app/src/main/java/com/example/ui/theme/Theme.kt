package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class CampusExtendedColors(
    val cardBorder: Color,
    val surfaceElevated: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val tickerBackground: Color,
    val tickerContent: Color,
    val isDark: Boolean
)

val LocalCampusColors = staticCompositionLocalOf {
    CampusExtendedColors(
        cardBorder = LightHairline,
        surfaceElevated = LightSurfaceElevated,
        success = StatusOpenLight,
        successContainer = StatusOpenContainerLight,
        warning = StatusAmberLight,
        warningContainer = StatusAmberContainerLight,
        tickerBackground = LightInk,
        tickerContent = LightSurface,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = AccentLight,
    onPrimary = Color.White,
    primaryContainer = AccentLightContainer,
    onPrimaryContainer = AccentLightOnContainer,
    secondary = LightInk,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightInk,
    tertiary = StatusOpenLight,
    onTertiary = Color.White,
    tertiaryContainer = StatusOpenContainerLight,
    onTertiaryContainer = StatusOpenLight,
    background = LightBackground,
    onBackground = LightInk,
    surface = LightSurface,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightInkMuted,
    outline = LightOutline,
    outlineVariant = LightHairline,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = ErrorLight
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentDark,
    onPrimary = Color(0xFF1F0702),
    primaryContainer = AccentDarkContainer,
    onPrimaryContainer = AccentDarkOnContainer,
    secondary = DarkInk,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkInk,
    tertiary = StatusOpenDark,
    onTertiary = Color(0xFF04221F),
    tertiaryContainer = StatusOpenContainerDark,
    onTertiaryContainer = StatusOpenDark,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    outlineVariant = DarkHairline,
    error = ErrorDark,
    onError = Color(0xFF280707),
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorDark
)

private val CampusShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

object CampusThemeExtras {
    val colors: CampusExtendedColors
        @Composable
        get() = LocalCampusColors.current
}

@Composable
fun CampusOrderingTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        CampusExtendedColors(
            cardBorder = DarkHairline,
            surfaceElevated = DarkSurfaceElevated,
            success = StatusOpenDark,
            successContainer = StatusOpenContainerDark,
            warning = StatusAmberDark,
            warningContainer = StatusAmberContainerDark,
            tickerBackground = Color(0xFF1E2633),
            tickerContent = DarkInk,
            isDark = true
        )
    } else {
        CampusExtendedColors(
            cardBorder = LightHairline,
            surfaceElevated = LightSurfaceElevated,
            success = StatusOpenLight,
            successContainer = StatusOpenContainerLight,
            warning = StatusAmberLight,
            warningContainer = StatusAmberContainerLight,
            tickerBackground = LightInk,
            tickerContent = Color.White,
            isDark = false
        )
    }

    CompositionLocalProvider(LocalCampusColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CampusTypography,
            shapes = CampusShapes,
            content = content
        )
    }
}
