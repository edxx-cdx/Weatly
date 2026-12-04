package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WeatlyDarkColorScheme = darkColorScheme(
    primary = WeatlyTextPrimary,
    onPrimary = WeatlyBackgroundDeep,
    primaryContainer = WeatlySurfaceElevated,
    onPrimaryContainer = WeatlyTextPrimary,
    secondary = WeatlyTextSecondary,
    onSecondary = WeatlyBackgroundDeep,
    secondaryContainer = WeatlySurface,
    onSecondaryContainer = WeatlyTextPrimary,
    tertiary = AqiCoral,
    onTertiary = WeatlyTextPrimary,
    background = WeatlyBackground,
    onBackground = WeatlyTextPrimary,
    surface = WeatlySurface,
    onSurface = WeatlyTextPrimary,
    surfaceVariant = WeatlySurfaceElevated,
    onSurfaceVariant = WeatlyTextSecondary,
    outline = WeatlyHairline,
    outlineVariant = WeatlyTrackMuted,
    error = AqiRed,
    onError = WeatlyTextPrimary
)

val WeatlyShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun WeatlyTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = WeatlyDarkColorScheme,
        typography = Typography,
        shapes = WeatlyShapes,
        content = content
    )
}
