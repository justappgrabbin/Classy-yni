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

private val LightColors = lightColorScheme(
    primary = DeepJade,
    onPrimary = PureIvory,
    primaryContainer = SoftSage,
    onPrimaryContainer = ForestCanopy,
    secondary = TerracottaClay,
    onSecondary = PureIvory,
    secondaryContainer = WarmSand,
    onSecondaryContainer = Color(0xFF4F2414),
    tertiary = CelestialIndigo,
    onTertiary = PureIvory,
    tertiaryContainer = SoftIndigoTint,
    onTertiaryContainer = Color(0xFF1D2744),
    background = AlabasterParchment,
    onBackground = CharcoalBark,
    surface = PureIvory,
    onSurface = CharcoalBark,
    surfaceVariant = WarmLinen,
    onSurfaceVariant = MutedMoss,
    surfaceContainerLowest = PureIvory,
    surfaceContainerLow = AlabasterParchment,
    surfaceContainer = WarmLinen,
    surfaceContainerHigh = Color(0xFFEAE3D5),
    outline = HairlineStone,
    outlineVariant = Color(0xFFE8E2D6)
)

private val DarkColors = darkColorScheme(
    primary = LuminousSage,
    onPrimary = Color(0xFF0C241D),
    primaryContainer = Color(0xFF214237),
    onPrimaryContainer = SoftSage,
    secondary = SoftTerracottaDark,
    onSecondary = Color(0xFF3A180B),
    secondaryContainer = Color(0xFF52291A),
    onSecondaryContainer = WarmSand,
    tertiary = SoftIndigoDark,
    onTertiary = Color(0xFF151E38),
    tertiaryContainer = Color(0xFF2A3556),
    onTertiaryContainer = SoftIndigoTint,
    background = ObsidianMoss,
    onBackground = IvoryMist,
    surface = DeepMossSurface,
    onSurface = IvoryMist,
    surfaceVariant = ElevatedMossSurface,
    onSurfaceVariant = MutedSageText,
    surfaceContainerLowest = ObsidianMoss,
    surfaceContainerLow = DeepMossSurface,
    surfaceContainer = ElevatedMossSurface,
    surfaceContainerHigh = Color(0xFF2B3933),
    outline = DarkHairline,
    outlineVariant = Color(0xFF27342E)
)

val YouniverseShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun YouniverseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = YouniverseTypography,
        shapes = YouniverseShapes,
        content = content
    )
}
