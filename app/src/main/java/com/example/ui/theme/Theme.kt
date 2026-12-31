package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CampusFitColorScheme = lightColorScheme(
    primary = DeepGreen,
    onPrimary = CampusSurface,
    primaryContainer = LimeAccent,
    onPrimaryContainer = DeepGreen,
    secondary = WaterAccent,
    onSecondary = CampusSurface,
    secondaryContainer = LimeSoft,
    onSecondaryContainer = DeepGreen,
    tertiary = LimeAccentPressed,
    onTertiary = DeepGreen,
    tertiaryContainer = WaterSoft,
    onTertiaryContainer = DeepGreen,
    background = CampusBackground,
    onBackground = DeepGreen,
    surface = CampusSurface,
    onSurface = DeepGreen,
    surfaceVariant = CampusSurfaceMuted,
    onSurfaceVariant = DeepGreenSecondary,
    outline = CampusBorder,
    outlineVariant = CampusBorder,
    error = ErrorRed,
    onError = CampusSurface,
    errorContainer = ErrorSoft,
    onErrorContainer = ErrorRed,
)

private val CampusFitShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CampusFitTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CampusFitColorScheme,
        typography = Typography,
        shapes = CampusFitShapes,
        content = content,
    )
}
