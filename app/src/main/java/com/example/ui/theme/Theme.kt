package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val DisplayFontFamily = FontFamily(
    Font(R.font.barlow_condensed, FontWeight.Normal),
    Font(R.font.barlow_condensed, FontWeight.SemiBold),
    Font(R.font.barlow_condensed, FontWeight.Bold),
    Font(R.font.barlow_condensed, FontWeight.ExtraBold)
)

val BodyFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val MonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Medium),
    Font(R.font.jetbrains_mono, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono, FontWeight.Bold)
)

object StadiumColors {
    val DeepNight = Color(0xFF0A131E)
    val PanelDark = Color(0xFF0B1422)
    val CardDark = Color(0xFF101C2E)
    val CardElevated = Color(0xFF132136)
    val CardActive = Color(0xFF162742)
    val FooterDark = Color(0xFF08101B)
    val AmberGold = Color(0xFFFBBF24)
    val AmberCta = Color(0xFFF59E0B)
    val Emerald = Color(0xFF34D399)
    val EmeraldStrong = Color(0xFF10B981)
    val SkyAccent = Color(0xFF38BDF8)
    val WicketRed = Color(0xFFDC2626)
    val RoseAlert = Color(0xFFFB7185)
    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFFCBD5E1)
    val TextMuted = Color(0xFF94A3B8)
    val TextDim = Color(0xFF64748B)
    val BorderSubtle = Color(0x24FFFFFF)
    val BorderStrong = Color(0x40FFFFFF)
}

private val StadiumDarkColorScheme = darkColorScheme(
    primary = StadiumColors.AmberGold,
    onPrimary = Color(0xFF090D16),
    secondary = StadiumColors.Emerald,
    onSecondary = Color(0xFF090D16),
    tertiary = Color(0xFF38BDF8),
    background = StadiumColors.DeepNight,
    onBackground = StadiumColors.TextPrimary,
    surface = StadiumColors.PanelDark,
    onSurface = StadiumColors.TextPrimary,
    surfaceVariant = StadiumColors.CardDark,
    onSurfaceVariant = StadiumColors.TextSecondary,
    error = StadiumColors.WicketRed,
    onError = Color.White,
    outline = StadiumColors.BorderSubtle
)

val CreaseTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.5.sp
    ),
    displayMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        letterSpacing = 0.4.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 26.sp
    ),
    titleMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = MonoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun CreaseAndCrowdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StadiumDarkColorScheme,
        typography = CreaseTypography,
        content = content
    )
}
