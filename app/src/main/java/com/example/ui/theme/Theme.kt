package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode(val label: String) {
    LIGHT("Light"),
    DARK("Dark")
}

val AtelierShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

private val VintageLightScheme: ColorScheme = lightColorScheme(
    primary = VintageVermilion,
    onPrimary = Color.White,
    primaryContainer = VintageVermilionSoft,
    onPrimaryContainer = DeepInk,
    secondary = VintageVerdigris,
    onSecondary = Color.White,
    secondaryContainer = VintageVerdigrisSoft,
    onSecondaryContainer = DeepInk,
    tertiary = VintageVerdigris,
    onTertiary = Color.White,
    tertiaryContainer = VintageVerdigrisSoft,
    onTertiaryContainer = DeepInk,
    background = PureWhiteCanvas,
    onBackground = DeepInk,
    surface = PureWhiteCard,
    onSurface = DeepInk,
    surfaceVariant = SoftPaperContainer,
    onSurfaceVariant = MutedInk,
    outline = VintageBorderLight,
    outlineVariant = Color(0xFFEDE9E0),
    error = Color(0xFFC23B2B),
    onError = Color.White
)

private val VintageDarkScheme: ColorScheme = darkColorScheme(
    primary = VintageVermilionDark,
    onPrimary = DarkInkCanvas,
    primaryContainer = VintageVermilionDark.copy(alpha = 0.22f),
    onPrimaryContainer = DarkIvoryText,
    secondary = VintageVerdigrisDark,
    onSecondary = DarkInkCanvas,
    secondaryContainer = VintageVerdigrisDark.copy(alpha = 0.22f),
    onSecondaryContainer = DarkIvoryText,
    tertiary = VintageVerdigrisDark,
    onTertiary = DarkInkCanvas,
    tertiaryContainer = VintageVerdigrisDark.copy(alpha = 0.22f),
    onTertiaryContainer = DarkIvoryText,
    background = DarkInkCanvas,
    onBackground = DarkIvoryText,
    surface = DarkCardSurface,
    onSurface = DarkIvoryText,
    surfaceVariant = DarkElevatedContainer,
    onSurfaceVariant = DarkMutedText,
    outline = DarkBorder,
    outlineVariant = Color(0xFF2D2A26),
    error = Color(0xFFE96B5C),
    onError = DarkInkCanvas
)

@Composable
fun AtelierTheme(
    level: Int = 1,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) VintageDarkScheme else VintageLightScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AtelierTypography,
        shapes = AtelierShapes,
        content = content
    )
}

@Composable
fun CasarevaTheme(
    level: Int = 1,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) = AtelierTheme(level = level, darkTheme = darkTheme, content = content)
