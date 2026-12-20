package com.example.ui.theme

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
import androidx.compose.ui.unit.dp

private val BpDarkColorScheme = darkColorScheme(
    primary = BpEmerald,
    onPrimary = BpEmeraldDark,
    primaryContainer = BpEmeraldContainer,
    onPrimaryContainer = BpEmeraldSoft,
    secondary = BpBlue,
    onSecondary = Color(0xFF061E38),
    secondaryContainer = BpBlueContainer,
    onSecondaryContainer = Color(0xFFD5E8FF),
    tertiary = BpGold,
    onTertiary = Color(0xFF2B1F00),
    tertiaryContainer = BpGoldContainer,
    onTertiaryContainer = BpNoticeText,
    error = BpRose,
    onError = Color(0xFF3E0A18),
    errorContainer = BpRoseContainer,
    onErrorContainer = BpRoseText,
    background = BpBg,
    onBackground = BpText,
    surface = BpPanel,
    onSurface = BpText,
    surfaceVariant = BpPanelElevated,
    onSurfaceVariant = BpMuted,
    surfaceContainerLowest = BpInputBg,
    surfaceContainerLow = BpHeaderBg,
    surfaceContainer = BpPanel,
    surfaceContainerHigh = BpPanelElevated,
    surfaceContainerHighest = BpPanelHighest,
    outline = BpLine,
    outlineVariant = BpLineSubtle
)

private val BpLightColorScheme = lightColorScheme(
    primary = BpLightEmerald,
    onPrimary = Color.White,
    primaryContainer = BpLightEmeraldContainer,
    onPrimaryContainer = BpEmeraldDark,
    secondary = Color(0xFF2563EB),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDBEAFE),
    onSecondaryContainer = Color(0xFF102A56),
    tertiary = Color(0xFFB47800),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0C7),
    onTertiaryContainer = Color(0xFF3D2800),
    error = Color(0xFFD1324B),
    onError = Color.White,
    errorContainer = Color(0xFFFFE2E7),
    onErrorContainer = Color(0xFF4B0C1A),
    background = BpLightBg,
    onBackground = BpLightText,
    surface = BpLightSurface,
    onSurface = BpLightText,
    surfaceVariant = BpLightSurfaceVariant,
    onSurfaceVariant = BpLightMuted,
    surfaceContainerLowest = BpLightSurface,
    surfaceContainerLow = Color(0xFFEDF2F8),
    surfaceContainer = BpLightSurface,
    surfaceContainerHigh = BpLightSurfaceVariant,
    surfaceContainerHighest = Color(0xFFDCE6F2),
    outline = BpLightOutline,
    outlineVariant = Color(0xFFDCE5F0)
)

@Immutable
data class BpExtendedColors(
    val noticeBg: Color,
    val noticeBorder: Color,
    val noticeText: Color,
    val headerBg: Color,
    val inputBg: Color,
    val emeraldGlow: Color,
    val labelText: Color
)

private val DarkExtendedColors = BpExtendedColors(
    noticeBg = BpNoticeBg,
    noticeBorder = BpNoticeBorder,
    noticeText = BpNoticeText,
    headerBg = BpHeaderBg,
    inputBg = BpInputBg,
    emeraldGlow = BpEmeraldSoft,
    labelText = BpLabel
)

private val LightExtendedColors = BpExtendedColors(
    noticeBg = Color(0xFFFFF6DD),
    noticeBorder = Color(0xFFE1B854),
    noticeText = Color(0xFF5A4005),
    headerBg = Color(0xFFFFFFFF),
    inputBg = Color(0xFFF0F4FA),
    emeraldGlow = BpLightEmerald,
    labelText = Color(0xFF33475E)
)

val LocalBpExtendedColors = staticCompositionLocalOf { DarkExtendedColors }

val BpShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun BPv5Theme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BpDarkColorScheme else BpLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalBpExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = BpTypography,
            shapes = BpShapes,
            content = content
        )
    }
}
