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

private val DamarLightColorScheme = lightColorScheme(
    primary = DamarNavy,
    onPrimary = Color.White,
    primaryContainer = DamarAmberContainer,
    onPrimaryContainer = DamarOnAmberContainer,
    secondary = DamarAmber,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E7FF),
    onSecondaryContainer = DamarNavy,
    tertiary = DamarTeal,
    onTertiary = Color.White,
    tertiaryContainer = DamarTealContainer,
    onTertiaryContainer = DamarOnTealContainer,
    background = DamarOffWhite,
    onBackground = DamarTextPrimaryLight,
    surface = DamarSurfaceLight,
    onSurface = DamarTextPrimaryLight,
    surfaceVariant = DamarSurfaceVariantLight,
    onSurfaceVariant = DamarTextSecondaryLight,
    outline = DamarOutlineLight,
    outlineVariant = Color(0xFFECEAE3),
    error = DamarError,
    onError = Color.White,
    errorContainer = DamarErrorSoft,
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DamarDarkColorScheme = darkColorScheme(
    primary = DamarDarkPrimary,
    onPrimary = DamarDarkOnPrimary,
    primaryContainer = DamarDarkPrimaryContainer,
    onPrimaryContainer = DamarDarkOnPrimaryContainer,
    secondary = DamarDarkSecondary,
    onSecondary = DamarNavy,
    secondaryContainer = DamarDarkSecondaryContainer,
    onSecondaryContainer = DamarDarkOnSecondaryContainer,
    tertiary = Color(0xFF2DD4BF),
    onTertiary = Color(0xFF042F2E),
    tertiaryContainer = Color(0xFF115E59),
    onTertiaryContainer = Color(0xFFCCFBF1),
    background = DamarDarkBg,
    onBackground = DamarDarkTextPrimary,
    surface = DamarDarkSurface,
    onSurface = DamarDarkTextPrimary,
    surfaceVariant = DamarDarkSurfaceVariant,
    onSurfaceVariant = DamarDarkTextSecondary,
    outline = DamarDarkOutline,
    outlineVariant = Color(0xFF20304A),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

val DamarShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MyDamarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DamarDarkColorScheme else DamarLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DamarTypography,
        shapes = DamarShapes,
        content = content
    )
}
