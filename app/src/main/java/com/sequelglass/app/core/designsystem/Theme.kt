package com.sequelglass.app.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Immutable
data class SequelColors(
    val isDark: Boolean,
    val background: Color,
    val backgroundAmbientTop: Color,
    val backgroundAmbientBottom: Color,
    val surfaceCard: Color,
    val surfaceCardElevated: Color,
    val surfaceGrouped: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassBorderHighlight: Color,
    val glassBorderEdge: Color,
    val glassShadow: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val divider: Color,
    val movies: Color,
    val moviesSoft: Color,
    val series: Color,
    val seriesSoft: Color,
    val games: Color,
    val gamesSoft: Color,
    val books: Color,
    val booksSoft: Color,
    val accent: Color
)

private val LightSequelColors = SequelColors(
    isDark = false,
    background = Color(0xFFF3F4F8),
    backgroundAmbientTop = Color(0xFFEAE8FF),
    backgroundAmbientBottom = Color(0xFFE6F4FA),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceCardElevated = Color(0xFFFFFFFF),
    surfaceGrouped = Color(0xFFF8F9FC),
    glassFillTop = Color(0xC8FFFFFF),
    glassFillBottom = Color(0x88F4F6FC),
    glassBorderHighlight = Color(0xF0FFFFFF),
    glassBorderEdge = Color(0x45B0B8D0),
    glassShadow = Color(0x1E0D1426),
    textPrimary = Color(0xFF0E1018),
    textSecondary = Color(0xFF565D72),
    textTertiary = Color(0xFF7D859B),
    divider = Color(0x1A0E1018),
    movies = Color(0xFFE83A4E),
    moviesSoft = Color(0x1CE83A4E),
    series = Color(0xFF9C36EE),
    seriesSoft = Color(0x1C9C36EE),
    games = Color(0xFF2563EB),
    gamesSoft = Color(0x1C2563EB),
    books = Color(0xFF16A34A),
    booksSoft = Color(0x1C16A34A),
    accent = Color(0xFF9C36EE)
)

private val DarkSequelColors = SequelColors(
    isDark = true,
    background = Color(0xFF090A0F),
    backgroundAmbientTop = Color(0xFF1A1230),
    backgroundAmbientBottom = Color(0xFF0C1A2A),
    surfaceCard = Color(0xFF151722),
    surfaceCardElevated = Color(0xFF1D2030),
    surfaceGrouped = Color(0xFF12141E),
    glassFillTop = Color(0x52FFFFFF),
    glassFillBottom = Color(0x1F181C2E),
    glassBorderHighlight = Color(0x78FFFFFF),
    glassBorderEdge = Color(0x28FFFFFF),
    glassShadow = Color(0x66000000),
    textPrimary = Color(0xFFF6F7FB),
    textSecondary = Color(0xFFA7AEC2),
    textTertiary = Color(0xFF747C94),
    divider = Color(0x1FFFFFFF),
    movies = Color(0xFFFF5A6B),
    moviesSoft = Color(0x2BFF5A6B),
    series = Color(0xFFC264FF),
    seriesSoft = Color(0x2BC264FF),
    games = Color(0xFF4F94FF),
    gamesSoft = Color(0x2B4F94FF),
    books = Color(0xFF34D36F),
    booksSoft = Color(0x2B34D36F),
    accent = Color(0xFFC264FF)
)

val LocalSequelColors = staticCompositionLocalOf { DarkSequelColors }

/**
 * Clean geometric sans-serif typography inspired by SF Pro / Inter.
 * Uses semantic roles with `sp` units so Android font scaling works cleanly.
 */
val SequelTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.8).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.5).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 19.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp
    )
)

object SequelTheme {
    val colors: SequelColors
        @Composable get() = LocalSequelColors.current
}

@Composable
fun SequelGlassTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val sequelColors = if (useDark) DarkSequelColors else LightSequelColors
    val m3Scheme = if (useDark) {
        darkColorScheme(
            primary = sequelColors.accent,
            secondary = sequelColors.games,
            tertiary = sequelColors.movies,
            background = sequelColors.background,
            surface = sequelColors.surfaceCard,
            surfaceVariant = sequelColors.surfaceCardElevated,
            onPrimary = Color.White,
            onBackground = sequelColors.textPrimary,
            onSurface = sequelColors.textPrimary,
            onSurfaceVariant = sequelColors.textSecondary
        )
    } else {
        lightColorScheme(
            primary = sequelColors.accent,
            secondary = sequelColors.games,
            tertiary = sequelColors.movies,
            background = sequelColors.background,
            surface = sequelColors.surfaceCard,
            surfaceVariant = sequelColors.surfaceCardElevated,
            onPrimary = Color.White,
            onBackground = sequelColors.textPrimary,
            onSurface = sequelColors.textPrimary,
            onSurfaceVariant = sequelColors.textSecondary
        )
    }

    CompositionLocalProvider(LocalSequelColors provides sequelColors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            typography = SequelTypography,
            content = content
        )
    }
}
