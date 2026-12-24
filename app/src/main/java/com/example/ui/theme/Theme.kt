package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

@Immutable
data class AlmanacExtendedColors(
    val shubhaContainer: Color,
    val shubhaContent: Color,
    val shubhaAccent: Color,
    val ashubhaContainer: Color,
    val ashubhaContent: Color,
    val ashubhaAccent: Color,
    val highlightStrip: Color,
    val majorBadgeBg: Color,
    val majorBadgeBorder: Color,
    val festivalTint: Color,
    val ekadashiTint: Color,
    val ekadashiText: Color,
    val amavasyaTint: Color,
    val amavasyaText: Color,
    val nightPillBg: Color,
    val nightPillText: Color,
    val disclaimerBg: Color,
    val pournamiDot: Color,
    val amavasyaDot: Color,
    val ekadashiDot: Color,
    val muhurthamDot: Color,
    val sundayText: Color,
    val cardBorder: Color,
    val iconStroke: Color,
    val zodiacGlyph: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val goldOnContainer: Color,
    val isDark: Boolean
)

private val LightExtendedColors = AlmanacExtendedColors(
    shubhaContainer = AuspiciousTint,
    shubhaContent = AuspiciousOnTint,
    shubhaAccent = AuspiciousGreen,
    ashubhaContainer = InauspiciousTint,
    ashubhaContent = InauspiciousOnTint,
    ashubhaAccent = InauspiciousRed,
    highlightStrip = PaperHighlight,
    majorBadgeBg = PaperHighlight,
    majorBadgeBorder = Color.Transparent,
    festivalTint = PaperHighlight,
    ekadashiTint = AuspiciousTint,
    ekadashiText = AuspiciousGreen,
    amavasyaTint = InauspiciousTint,
    amavasyaText = InauspiciousRed,
    nightPillBg = NightPillLightBg,
    nightPillText = NightPillLightFg,
    disclaimerBg = PaperHighlight,
    pournamiDot = PournamiDotLight,
    amavasyaDot = AmavasyaDotLight,
    ekadashiDot = EkadashiDotLight,
    muhurthamDot = MuhurthamDotLight,
    sundayText = InauspiciousRed,
    cardBorder = PaperBorder,
    iconStroke = InkIcon,
    zodiacGlyph = ZodiacGlyphTint,
    goldAccent = GoldAccent,
    goldContainer = GoldTint,
    goldOnContainer = GoldOnTint,
    isDark = false
)

private val DarkExtendedColors = AlmanacExtendedColors(
    shubhaContainer = DarkEkadashiBg,
    shubhaContent = DarkEkadashiText,
    shubhaAccent = DarkAuspiciousGreen,
    ashubhaContainer = DarkAmavasyaBg,
    ashubhaContent = DarkAmavasyaText,
    ashubhaAccent = DarkInauspiciousRed,
    highlightStrip = DarkElevated,
    majorBadgeBg = DarkMajorBadgeBg,
    majorBadgeBorder = DarkMajorBadgeBorder,
    festivalTint = DarkMajorBadgeBg,
    ekadashiTint = DarkEkadashiBg,
    ekadashiText = DarkEkadashiText,
    amavasyaTint = DarkAmavasyaBg,
    amavasyaText = DarkAmavasyaText,
    nightPillBg = DarkNightPillBg,
    nightPillText = DarkNightPillText,
    disclaimerBg = DarkDisclaimerBg,
    pournamiDot = PournamiDotDark,
    amavasyaDot = AmavasyaDotDark,
    ekadashiDot = EkadashiDotDark,
    muhurthamDot = MuhurthamDotDark,
    sundayText = DarkInauspiciousRed,
    cardBorder = DarkBorder,
    iconStroke = DarkInkIcon,
    zodiacGlyph = DarkZodiacGlyph,
    goldAccent = DarkZodiacGlyph,
    goldContainer = DarkMajorBadgeBg,
    goldOnContainer = DarkInkPrimary,
    isDark = true
)

val LocalAlmanacColors = staticCompositionLocalOf { LightExtendedColors }

private val LightColorScheme = lightColorScheme(
    primary = AuspiciousGreen,
    onPrimary = Color.White,
    primaryContainer = AuspiciousTint,
    onPrimaryContainer = AuspiciousGreen,
    secondary = GoldAccent,
    onSecondary = Color.White,
    secondaryContainer = PaperHighlight,
    onSecondaryContainer = InkPrimary,
    tertiary = InauspiciousRed,
    onTertiary = Color.White,
    tertiaryContainer = InauspiciousTint,
    onTertiaryContainer = InauspiciousRed,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = PaperCard,
    onSurface = InkPrimary,
    surfaceVariant = PaperHighlight,
    onSurfaceVariant = InkSecondary,
    outline = PaperBorder,
    outlineVariant = PaperBorder
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkAuspiciousGreen,
    onPrimary = DarkOnAuspiciousGreen, // #111A14 dark text on #63B07B active pill
    primaryContainer = DarkEkadashiBg,
    onPrimaryContainer = DarkEkadashiText,
    secondary = DarkZodiacGlyph,
    onSecondary = DarkOnAuspiciousGreen,
    secondaryContainer = DarkElevated,
    onSecondaryContainer = DarkInkPrimary,
    tertiary = DarkInauspiciousRed,
    onTertiary = DarkBackground,
    tertiaryContainer = DarkAmavasyaBg,
    onTertiaryContainer = DarkAmavasyaText,
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder
)

private val AlmanacShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(18.dp)
)

@Composable
fun TeluguCalendarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isTelugu: Boolean = true,
    textScaleMultiplier: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = (currentDensity.fontScale * textScaleMultiplier).coerceIn(0.85f, 1.55f)
    )

    CompositionLocalProvider(
        LocalAlmanacColors provides extendedColors,
        LocalDensity provides scaledDensity
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(isTelugu, isDark = darkTheme),
            shapes = AlmanacShapes,
            content = content
        )
    }
}
