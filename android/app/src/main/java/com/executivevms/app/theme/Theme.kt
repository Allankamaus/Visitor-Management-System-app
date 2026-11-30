package com.executivevms.app.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object VmsColors {
    val Primary = Color(0xFF000000)
    val PrimaryContainer = Color(0xFF1A1C1F)
    val OnPrimary = Color(0xFFFFFFFF)
    val OnPrimaryContainer = Color(0xFF838487)

    val Secondary = Color(0xFF515F74)
    val SecondaryContainer = Color(0xFFD5E3FC)
    val OnSecondaryContainer = Color(0xFF57657A)
    val OnSecondaryFixed = Color(0xFF0D1C2E)

    val TertiaryFixed = Color(0xFFDBE1FF)
    val OnTertiaryContainer = Color(0xFF497CFF)
    val OnTertiaryFixedVariant = Color(0xFF003EA8)

    val Surface = Color(0xFFF8F9FF)
    val SurfaceContainerLowest = Color(0xFFFFFFFF)
    val SurfaceContainerLow = Color(0xFFEFF4FF)
    val SurfaceContainer = Color(0xFFE5EEFF)
    val SurfaceContainerHigh = Color(0xFFDCE9FF)
    val SurfaceContainerHighest = Color(0xFFD3E4FE)

    val OnSurface = Color(0xFF0B1C30)
    val OnSurfaceVariant = Color(0xFF45474A)
    val Outline = Color(0xFF76777B)
    val OutlineVariant = Color(0xFFC6C6CA)

    val Error = Color(0xFFBA1A1A)
    val ErrorContainer = Color(0xFFFFDAD6)
    val OnErrorContainer = Color(0xFF93000A)

    val EmeraldBadgeBg = Color(0xFFECFDF5)
    val EmeraldBadgeText = Color(0xFF047857)
}

private val VmsLightColorScheme = lightColorScheme(
    primary = VmsColors.Primary,
    onPrimary = VmsColors.OnPrimary,
    primaryContainer = VmsColors.PrimaryContainer,
    onPrimaryContainer = VmsColors.OnPrimaryContainer,
    secondary = VmsColors.Secondary,
    onSecondary = Color.White,
    secondaryContainer = VmsColors.SecondaryContainer,
    onSecondaryContainer = VmsColors.OnSecondaryContainer,
    tertiary = VmsColors.Primary,
    background = VmsColors.Surface,
    onBackground = VmsColors.OnSurface,
    surface = VmsColors.Surface,
    onSurface = VmsColors.OnSurface,
    surfaceVariant = VmsColors.SurfaceContainer,
    onSurfaceVariant = VmsColors.OnSurfaceVariant,
    error = VmsColors.Error,
    errorContainer = VmsColors.ErrorContainer,
    onErrorContainer = VmsColors.OnErrorContainer,
    outline = VmsColors.Outline,
    outlineVariant = VmsColors.OutlineVariant
)

val VmsTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.015).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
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
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.02.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.03.sp
    )
)

@Composable
fun ExecutiveVmsTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VmsLightColorScheme,
        typography = VmsTypography,
        content = content
    )
}
