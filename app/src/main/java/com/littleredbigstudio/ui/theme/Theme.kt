package com.littleredbigstudio.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val StudioColorScheme = darkColorScheme(
    primary = CrimsonPrimary,
    onPrimary = CrimsonPrimaryForeground,
    primaryContainer = CrimsonPrimaryDeep,
    onPrimaryContainer = CrimsonPrimaryForeground,
    secondary = CrimsonSecondary,
    onSecondary = CrimsonSecondaryForeground,
    secondaryContainer = CrimsonMuted,
    onSecondaryContainer = CrimsonSecondaryForeground,
    tertiary = CrimsonGold,
    onTertiary = CrimsonBackground,
    background = CrimsonBackground,
    onBackground = CrimsonForeground,
    surface = CrimsonSurface,
    onSurface = CrimsonForeground,
    surfaceVariant = CrimsonCardSolid,
    onSurfaceVariant = CrimsonMutedForeground,
    surfaceContainerLowest = CrimsonBackground,
    surfaceContainerLow = CrimsonPopover,
    surfaceContainer = CrimsonSurface,
    surfaceContainerHigh = CrimsonCardSolid,
    surfaceContainerHighest = CrimsonSecondary,
    outline = CrimsonBorder,
    outlineVariant = CrimsonBorderSubtle,
    error = CrimsonDestructive,
    onError = CrimsonPrimaryForeground,
)

private val StudioShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp),
)

@Composable
fun LittleRedsBigStudioTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudioColorScheme,
        typography = StudioTypography,
        shapes = StudioShapes,
        content = content,
    )
}
