package com.kaleem.castlestream.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val ObsidianBg = Color(0xFF0A0B0F)
val ElevatedSurface = Color(0xFF13151D)
val CardSurface = Color(0xFF1A1D28)
val HairlineBorder = Color(0xFF272B3A)
val CinemaGold = Color(0xFFF5A623)
val CinemaGoldMuted = Color(0x33F5A623)
val LiveCrimson = Color(0xFFEF4444)
val LiveEmerald = Color(0xFF22C55E)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextTertiary = Color(0xFF64748B)

private val CastleDarkColors = darkColorScheme(
    primary = CinemaGold,
    onPrimary = ObsidianBg,
    primaryContainer = CinemaGoldMuted,
    onPrimaryContainer = CinemaGold,
    secondary = LiveEmerald,
    onSecondary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ElevatedSurface,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    outline = HairlineBorder,
    error = LiveCrimson,
    onError = TextPrimary
)

val TabularNumberStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontFeatureSettings = "tnum",
    fontWeight = FontWeight.SemiBold
)

private val CastleTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.5).sp,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = TextSecondary
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp,
        color = TextSecondary
    )
)

@Composable
fun CastleStreamTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CastleDarkColors,
        typography = CastleTypography,
        content = content
    )
}
