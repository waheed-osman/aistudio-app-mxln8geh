package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val StorybookDayColors = lightColorScheme(
    primary = VibrantEmerald,
    onPrimary = Color.White,
    primaryContainer = BrightMintMeadow,
    onPrimaryContainer = DeepEmeraldInk,
    secondary = SunshineGold,
    onSecondary = Color.White,
    secondaryContainer = SunnyYellowHighlight,
    onSecondaryContainer = SunnyAmberInk,
    tertiary = PlayfulCoral,
    onTertiary = Color.White,
    tertiaryContainer = SoftCoralGlow,
    onTertiaryContainer = BerryInk,
    background = SunnyCreamBg,
    onBackground = StorybookInk,
    surface = SoftCloudSurface,
    onSurface = StorybookInk,
    surfaceVariant = SkySoftTint,
    onSurfaceVariant = CheerfulMutedInk,
    outline = PlayfulOutline
)

private val StorybookNightColors = darkColorScheme(
    primary = BrightNightMint,
    onPrimary = DeepEmeraldInk,
    primaryContainer = NightCardElevated,
    onPrimaryContainer = BrightNightMint,
    secondary = MoonlightGold,
    onSecondary = Color(0xFF3A2800),
    secondaryContainer = Color(0xFF423210),
    onSecondaryContainer = MoonlightGold,
    tertiary = NightCoral,
    onTertiary = Color(0xFF4A1016),
    tertiaryContainer = Color(0xFF472028),
    onTertiaryContainer = NightCoral,
    background = StarryNightBg,
    onBackground = WarmMoonText,
    surface = NightSkySurface,
    onSurface = WarmMoonText,
    surfaceVariant = NightCardElevated,
    onSurfaceVariant = MutedMoonText,
    outline = NightOutline
)

private val StorybookShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

@Composable
fun FalfulStoryTheme(
    nightMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (nightMode) StorybookNightColors else StorybookDayColors

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = StorybookTypography,
            shapes = StorybookShapes,
            content = content
        )
    }
}
