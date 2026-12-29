package de.typenkompass.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp

private const val HEADING_GROWTH = 0.55f
private const val MAX_HEADING_SCALE = 1.55f

val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 52.sp,
        lineHeight = 56.sp,
        letterSpacing = (-1.2).sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 44.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.8).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 39.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 23.sp,
        lineHeight = 29.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 21.sp,
        lineHeight = 27.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        hyphens = Hyphens.Auto
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        hyphens = Hyphens.Auto
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        hyphens = Hyphens.Auto
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.7.sp
    )
)

/**
 * Display and heading sizes grow slower than body text under very large system fonts.
 * Body copy still follows the system scale completely, but large serif headings stay
 * within the screen width and keep their hierarchy instead of splitting mid-word.
 */
fun cappedHeadingFontScale(fontScale: Float): Float {
    if (fontScale <= 1f) return fontScale
    return minOf(fontScale, 1f + (fontScale - 1f) * HEADING_GROWTH, MAX_HEADING_SCALE)
}

@Composable
fun cappedHeadingSp(baseSp: Float): TextUnit {
    val fontScale = LocalDensity.current.fontScale.coerceAtLeast(0.01f)
    return (baseSp * cappedHeadingFontScale(fontScale) / fontScale).sp
}

private fun TextUnit.scaledBy(factor: Float): TextUnit =
    if (isSpecified) this * factor else this

private fun TextStyle.headingCapped(fontScale: Float): TextStyle {
    if (fontScale <= 1f) return this
    val factor = cappedHeadingFontScale(fontScale) / fontScale
    return copy(
        fontSize = fontSize.scaledBy(factor),
        lineHeight = lineHeight.scaledBy(factor),
        letterSpacing = letterSpacing.scaledBy(factor)
    )
}

private fun scaledTypography(fontScale: Float): Typography {
    val base = AppTypography
    return Typography(
        displayLarge = base.displayLarge.headingCapped(fontScale),
        displayMedium = base.displayMedium.headingCapped(fontScale),
        headlineLarge = base.headlineLarge.headingCapped(fontScale),
        headlineMedium = base.headlineMedium.headingCapped(fontScale),
        headlineSmall = base.headlineSmall.headingCapped(fontScale),
        titleLarge = base.titleLarge.headingCapped(fontScale),
        titleMedium = base.titleMedium,
        titleSmall = base.titleSmall,
        bodyLarge = base.bodyLarge,
        bodyMedium = base.bodyMedium,
        bodySmall = base.bodySmall,
        labelLarge = base.labelLarge,
        labelMedium = base.labelMedium,
        labelSmall = base.labelSmall
    )
}

@Composable
fun rememberAppTypography(): Typography {
    val fontScale = LocalDensity.current.fontScale
    return remember(fontScale) { scaledTypography(fontScale) }
}
