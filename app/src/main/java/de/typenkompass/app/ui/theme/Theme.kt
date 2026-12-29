package de.typenkompass.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorErrorNight = androidx.compose.ui.graphics.Color(0xFFFFB4AB)
private val OnErrorNight = androidx.compose.ui.graphics.Color(0xFF690005)

private val LightColors = lightColorScheme(
    primary = Forest,
    onPrimary = SurfaceLight,
    primaryContainer = Sage,
    onPrimaryContainer = OnSage,
    secondary = Terracotta,
    onSecondary = SurfaceLight,
    secondaryContainer = TerracottaSoft,
    onSecondaryContainer = OnTerracottaSoft,
    tertiary = Gold,
    onTertiary = Ink,
    background = Paper,
    onBackground = Ink,
    surface = SurfaceLight,
    onSurface = Ink,
    surfaceVariant = PaperDeep,
    onSurfaceVariant = InkSoft,
    outline = OutlineLight,
    outlineVariant = OutlineLightSoft,
    error = ErrorRed,
    onError = SurfaceLight
)

private val DarkColors = darkColorScheme(
    primary = Mint,
    onPrimary = OnMint,
    primaryContainer = NightSage,
    onPrimaryContainer = NightOnSage,
    secondary = Coral,
    onSecondary = OnCoral,
    secondaryContainer = NightCoralContainer,
    onSecondaryContainer = NightOnCoralContainer,
    tertiary = NightGold,
    onTertiary = Ink,
    background = Night,
    onBackground = NightInk,
    surface = NightSurface,
    onSurface = NightInk,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightInkSoft,
    outline = NightOutline,
    outlineVariant = NightOutlineSoft,
    error = ColorErrorNight,
    onError = OnErrorNight
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun TypenKompassTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = rememberAppTypography(),
        shapes = AppShapes,
        content = content
    )
}
