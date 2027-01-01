package com.vglstudio.tuthanh.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// "Bốn thanh" palette (ADR-0008). BrandTokensTest checks every value against the token file of the design.
// Colors without a Material 3 role (success, focus, the tones) are in AppColors.kt.
//
// scrim carries the opacity of the design, for screens that draw it as it is. Material 3 components and
// NetworkDialog replace that opacity with their own 32%, so they only take its hue.
private val BrandPrimary = Color(0xFF2338DB)
private val BrandPrimaryDark = Color(0xFFB4BEFF)

internal val LightColors = lightColorScheme(
    primary = BrandPrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDFE4FF),
    onPrimaryContainer = Color(0xFF14208A),
    inversePrimary = BrandPrimaryDark,
    secondary = Color(0xFF505672),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE6E9F3),
    onSecondaryContainer = Color(0xFF12152B),
    tertiary = Color(0xFF006A88),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFCDF0FB),
    onTertiaryContainer = Color(0xFF003A4B),
    error = Color(0xFFB52A0B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFE6DE),
    onErrorContainer = Color(0xFF7F1B04),
    background = Color(0xFFF3F5FA),
    onBackground = Color(0xFF12152B),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF12152B),
    surfaceVariant = Color(0xFFE6E9F3),
    onSurfaceVariant = Color(0xFF505672),
    outline = Color(0xFF747A96),
    outlineVariant = Color(0xFFD0D5E4),
    surfaceTint = BrandPrimary,
    inverseSurface = Color(0xFF272B42),
    inverseOnSurface = Color(0xFFF3F5FA),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8F9FD),
    surfaceContainer = Color(0xFFEEF1F8),
    surfaceContainerHigh = Color(0xFFE6E9F3),
    surfaceContainerHighest = Color(0xFFDDE1EE),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFD9DDEA),
    scrim = Color(0x9912152B),
)

internal val DarkColors = darkColorScheme(
    primary = BrandPrimaryDark,
    onPrimary = Color(0xFF101A78),
    primaryContainer = Color(0xFF2B357F),
    onPrimaryContainer = Color(0xFFE0E4FF),
    inversePrimary = BrandPrimary,
    secondary = Color(0xFFB1B7D0),
    onSecondary = Color(0xFF1C2036),
    secondaryContainer = Color(0xFF363C57),
    onSecondaryContainer = Color(0xFFECEEFA),
    tertiary = Color(0xFF6AD3F5),
    onTertiary = Color(0xFF003545),
    tertiaryContainer = Color(0xFF074C61),
    onTertiaryContainer = Color(0xFFC9F0FC),
    error = Color(0xFFFFA590),
    onError = Color(0xFF5A1200),
    errorContainer = Color(0xFF562312),
    onErrorContainer = Color(0xFFFFDCD2),
    background = Color(0xFF0E1120),
    onBackground = Color(0xFFECEEFA),
    surface = Color(0xFF181C2F),
    onSurface = Color(0xFFECEEFA),
    surfaceVariant = Color(0xFF262B42),
    onSurfaceVariant = Color(0xFFB1B7D0),
    outline = Color(0xFF8188A6),
    outlineVariant = Color(0xFF363C57),
    surfaceTint = BrandPrimaryDark,
    inverseSurface = Color(0xFFECEEFA),
    inverseOnSurface = Color(0xFF272B42),
    surfaceContainerLowest = Color(0xFF0A0D19),
    surfaceContainerLow = Color(0xFF141829),
    surfaceContainer = Color(0xFF1C2035),
    surfaceContainerHigh = Color(0xFF262B42),
    surfaceContainerHighest = Color(0xFF30364F),
    surfaceBright = Color(0xFF2E3450),
    surfaceDim = Color(0xFF0E1120),
    scrim = Color(0xB305070F),
)
