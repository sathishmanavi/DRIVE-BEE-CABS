package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DriveBeeLightColorScheme = lightColorScheme(
    primary = NavyMidnight,
    onPrimary = PureWhite,
    primaryContainer = NavyRoyal,
    onPrimaryContainer = SilverPlatinum,
    secondary = NavyDeepSlate,
    onSecondary = PureWhite,
    secondaryContainer = SoftIceSurface,
    onSecondaryContainer = NavyMidnight,
    tertiary = EmeraldConfirm,
    onTertiary = PureWhite,
    tertiaryContainer = EmeraldSoftBg,
    onTertiaryContainer = NavyMidnight,
    background = PearlWhite,
    onBackground = NavyMidnight,
    surface = PureWhite,
    onSurface = NavyMidnight,
    surfaceVariant = SoftIceSurface,
    onSurfaceVariant = NavyDeepSlate,
    outline = SilverMetallic,
    outlineVariant = SilverHairline,
    error = ErrorCrimson,
    onError = PureWhite
)

val DriveBeeShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DriveBeeCabsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DriveBeeLightColorScheme,
        typography = DriveBeeTypography,
        shapes = DriveBeeShapes,
        content = content
    )
}
