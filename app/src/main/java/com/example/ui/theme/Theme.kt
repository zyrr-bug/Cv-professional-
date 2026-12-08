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
    primary = NavySlate,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = NavySlate,
    secondary = Terracotta,
    onSecondary = Color.White,
    secondaryContainer = TerracottaContainer,
    onSecondaryContainer = Color(0xFF6B2812),
    tertiary = DeepTeal,
    onTertiary = Color.White,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = Color(0xFF094540),
    background = PaperIvory,
    onBackground = InkPrimary,
    surface = CrispWhite,
    onSurface = InkPrimary,
    surfaceVariant = WarmSand,
    onSurfaceVariant = InkMuted,
    surfaceContainerLow = CrispWhite,
    surfaceContainer = WarmSand,
    surfaceContainerHigh = WarmStone,
    outline = OutlineWarm,
    outlineVariant = Color(0xFFE9E3D8)
)

private val DarkColorScheme = darkColorScheme(
    primary = SkyMist,
    onPrimary = Color(0xFF0A192F),
    primaryContainer = SkyContainer,
    onPrimaryContainer = Color(0xFFE0EEFF),
    secondary = CoralGlow,
    onSecondary = Color(0xFF2B1209),
    secondaryContainer = CoralContainer,
    onSecondaryContainer = Color(0xFFFFDFD3),
    tertiary = MintGlow,
    onTertiary = Color(0xFF042F2E),
    background = CharcoalCanvas,
    onBackground = DarkTextPrimary,
    surface = CharcoalSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = CharcoalElevated,
    onSurfaceVariant = DarkTextMuted,
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalElevated,
    surfaceContainerHigh = Color(0xFF2C3646),
    outline = OutlineDark,
    outlineVariant = Color(0xFF263040)
)

val FolioShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun FolioCvTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = FolioTypography,
        shapes = FolioShapes,
        content = content
    )
}
