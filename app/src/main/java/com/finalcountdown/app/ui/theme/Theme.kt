package com.finalcountdown.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object FinalColors {
    val ObsidianBg = Color(0xFF050507)
    val SurfaceCard = Color(0xFF0E1015)
    val SurfaceElevated = Color(0xFF151821)
    val BorderHairline = Color(0xFF222633)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextSecondary = Color(0xFF9196A4)
    val TextMuted = Color(0xFF5D6270)
    val CrimsonAccent = Color(0xFFC83A3A)
    val CrimsonDim = Color(0xFF7A2226)
    val CrimsonGlow = Color(0x33C83A3A)
    val AmberPessimistic = Color(0xFFB85D3B)
    val SlateOptimistic = Color(0xFF5A8F7B)
}

private val DarkColors = darkColorScheme(
    primary = FinalColors.CrimsonAccent,
    onPrimary = FinalColors.TextPrimary,
    background = FinalColors.ObsidianBg,
    onBackground = FinalColors.TextPrimary,
    surface = FinalColors.SurfaceCard,
    onSurface = FinalColors.TextPrimary,
    surfaceVariant = FinalColors.SurfaceElevated,
    onSurfaceVariant = FinalColors.TextSecondary,
    outline = FinalColors.BorderHairline
)

private val AnalyticalTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Light,
        fontSize = 44.sp,
        letterSpacing = (-1.0).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        letterSpacing = 0.2.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        letterSpacing = 0.4.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 1.4.sp
    )
)

@Composable
fun FinalCountdownTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = AnalyticalTypography,
        content = content
    )
}
