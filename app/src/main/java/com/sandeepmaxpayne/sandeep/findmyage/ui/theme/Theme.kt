package com.sandeepmaxpayne.sandeep.findmyage.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val CosmicGold = Color(0xFFFBBF24)
val CosmicTeal = Color(0xFF2DD4BF)
val CosmicLavender = Color(0xFFA78BFA)
val CosmicIndigo = Color(0xFF6366F1)
val DeepSpace = Color(0xFF0E1020)
val SurfaceNight = Color(0xFF171A32)
val SurfaceNightElevated = Color(0xFF212545)

private val DarkColors = darkColorScheme(
    primary = CosmicGold,
    onPrimary = Color(0xFF1A1405),
    primaryContainer = Color(0xFF3A2E12),
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = CosmicTeal,
    onSecondary = Color(0xFF05201D),
    secondaryContainer = Color(0xFF123632),
    onSecondaryContainer = Color(0xFF99F6E4),
    tertiary = CosmicLavender,
    onTertiary = Color(0xFF1E1338),
    background = DeepSpace,
    onBackground = Color(0xFFF1F5F9),
    surface = SurfaceNight,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = SurfaceNightElevated,
    onSurfaceVariant = Color(0xFFB6BDD4),
    outline = Color(0xFF33395E)
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF4338CA),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = Color(0xFF0F766E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCCFBF1),
    onSecondaryContainer = Color(0xFF115E59),
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    background = Color(0xFFF6F7FB),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFEEF0F7),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFD1D5E6)
)

private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 38.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun FindMyAgeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
