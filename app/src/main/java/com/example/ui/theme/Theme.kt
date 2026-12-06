package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val RoyalSpinColorScheme = darkColorScheme(
    primary = GoldBright,
    onPrimary = StageNavy,
    primaryContainer = GoldAmber,
    onPrimaryContainer = GoldCream,
    secondary = StageSkyGlow,
    onSecondary = StageNavy,
    secondaryContainer = StageSurfaceHigh,
    onSecondaryContainer = TextPrimary,
    tertiary = EmeraldBright,
    onTertiary = StageNavy,
    tertiaryContainer = EmeraldDeep,
    onTertiaryContainer = TextPrimary,
    background = StageNavy,
    onBackground = TextPrimary,
    surface = StageSurface,
    onSurface = TextPrimary,
    surfaceVariant = StageSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = StageBorder,
    outlineVariant = StageBorderSoft,
    error = DangerRed,
    onError = TextPrimary,
    errorContainer = DangerSurface,
    onErrorContainer = TextPrimary
)

val RoyalSpinShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun RoyalSpinTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RoyalSpinColorScheme,
        typography = Typography,
        shapes = RoyalSpinShapes,
        content = content
    )
}
