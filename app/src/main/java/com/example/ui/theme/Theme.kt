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

private val LightColorScheme = lightColorScheme(
    primary = MomoMagenta,
    onPrimary = Color.White,
    primaryContainer = MomoBlush,
    onPrimaryContainer = MomoDeepPlum,
    secondary = Cyan3D,
    onSecondary = Color.White,
    secondaryContainer = CyanSoft,
    onSecondaryContainer = Color(0xFF004E5C),
    tertiary = AmberFlash,
    onTertiary = Color.White,
    tertiaryContainer = AmberSoft,
    onTertiaryContainer = Color(0xFF7A3E00),
    background = PearlBackground,
    onBackground = InkPrimary,
    surface = PearlSurface,
    onSurface = InkPrimary,
    surfaceVariant = PearlSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    outline = PearlOutline,
    outlineVariant = Color(0xFFF0E4EC),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorSoft,
    onErrorContainer = Color(0xFF7A271A)
)

private val DarkColorScheme = darkColorScheme(
    primary = MomoRoseGlow,
    onPrimary = Color(0xFF3E0023),
    primaryContainer = MomoDeepPlum,
    onPrimaryContainer = MomoBlush,
    secondary = Color(0xFF4DD0E1),
    onSecondary = Color(0xFF003640),
    secondaryContainer = Color(0xFF004D5A),
    onSecondaryContainer = CyanSoft,
    tertiary = Color(0xFFFFB74D),
    onTertiary = Color(0xFF4D2600),
    tertiaryContainer = Color(0xFF6B3800),
    onTertiaryContainer = AmberSoft,
    background = ObsidianBackground,
    onBackground = LightInkPrimary,
    surface = ObsidianSurface,
    onSurface = LightInkPrimary,
    surfaceVariant = ObsidianSurfaceVariant,
    onSurfaceVariant = LightInkSecondary,
    outline = ObsidianOutline,
    outlineVariant = Color(0xFF3A2433),
    error = Color(0xFFF97066),
    onError = Color(0xFF55160C),
    errorContainer = Color(0xFF7A271A),
    onErrorContainer = ErrorSoft
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun Luma3DTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
