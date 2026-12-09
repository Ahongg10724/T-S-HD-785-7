package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val IndustrialDarkColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = Color(0xFF1A1100),
    primaryContainer = AmberContainerDark,
    onPrimaryContainer = AmberOnContainerDark,
    secondary = TelemetryCyan,
    onSecondary = Color(0xFF001F2E),
    secondaryContainer = TelemetryCyanContainerDark,
    onSecondaryContainer = TelemetryCyanOnContainerDark,
    tertiary = SeverityInfo,
    onTertiary = Color(0xFF002116),
    background = SteelDarkBg,
    onBackground = SteelDarkTextPrimary,
    surface = SteelDarkSurface,
    onSurface = SteelDarkTextPrimary,
    surfaceVariant = SteelDarkSurfaceElevated,
    onSurfaceVariant = SteelDarkTextSecondary,
    surfaceContainerLow = SteelDarkSurface,
    surfaceContainer = SteelDarkSurfaceElevated,
    surfaceContainerHigh = SteelDarkSurfaceHigh,
    outline = SteelDarkOutline,
    outlineVariant = Color(0xFF262C35),
    error = SeverityCritical,
    onError = Color.White,
    errorContainer = SeverityCriticalBgDark,
    onErrorContainer = Color(0xFFFECACA)
)

private val IndustrialLightColorScheme = lightColorScheme(
    primary = AmberLightPrimary,
    onPrimary = Color.White,
    primaryContainer = AmberLightContainer,
    onPrimaryContainer = AmberLightOnContainer,
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF0C4A6E),
    tertiary = Color(0xFF059669),
    onTertiary = Color.White,
    background = LightBg,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    outline = LightOutline,
    outlineVariant = Color(0xFFDDE3EC),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = SeverityCriticalBgLight,
    onErrorContainer = Color(0xFF7F1D1D)
)

val IndustrialShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun HD785DiagTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) IndustrialDarkColorScheme else IndustrialLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = IndustrialShapes,
        content = content
    )
}
