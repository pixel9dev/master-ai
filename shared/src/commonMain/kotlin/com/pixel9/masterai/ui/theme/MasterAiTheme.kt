package com.pixel9.masterai.ui.theme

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

@Immutable
data class MasterAiExtendedColors(
    val emerald: Color,
    val amber: Color,
    val cyan: Color,
    val indigo: Color,
    val rose: Color,
    val cobaltStart: Color,
    val cobaltEnd: Color,
    val codeBackground: Color,
    val codeBorder: Color
)

val LocalMasterAiColors = staticCompositionLocalOf {
    MasterAiExtendedColors(
        emerald = Color(0xFF10B981),
        amber = Color(0xFFF59E0B),
        cyan = Color(0xFF06B6D4),
        indigo = Color(0xFF2563EB),
        rose = Color(0xFFEF4444),
        cobaltStart = Color(0xFF1D4ED8),
        cobaltEnd = Color(0xFF2563EB),
        codeBackground = Color(0xFF0D1117),
        codeBorder = Color(0xFF1E293B)
    )
}

private val MidnightDarkColorScheme = darkColorScheme(
    primary = Color(0xFF3B82F6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF10B981),
    onSecondary = Color(0xFF022C22),
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = Color(0xFFF59E0B),
    onTertiary = Color(0xFF451A03),
    tertiaryContainer = Color(0xFF78350F),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = Color(0xFF070B1E),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0B1120),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF162038),
    onSurfaceVariant = Color(0xFF94A3B8),
    surfaceContainerLowest = Color(0xFF050816),
    surfaceContainerLow = Color(0xFF0E162B),
    surfaceContainer = Color(0xFF111827),
    surfaceContainerHigh = Color(0xFF1A2540),
    outline = Color(0xFF2A3958),
    outlineVariant = Color(0xFF1E293B),
    error = Color(0xFFFB7185),
    onError = Color(0xFF4C0519)
)

private val StudioLightColorScheme = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = Color(0xFFF59E0B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = Color(0xFFF4F7FC),
    onBackground = Color(0xFF111827),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFE8EEF8),
    onSurfaceVariant = Color(0xFF4B5563),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEEF2F8),
    outline = Color(0xFFD1D9E6),
    outlineVariant = Color(0xFFE2E8F0),
    error = Color(0xFFD93025),
    onError = Color.White
)

private val MasterAiTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.ExtraBold,
        fontSize = 25.sp,
        lineHeight = 31.sp,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 15.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun MasterAiTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val extended = if (darkTheme) {
        MasterAiExtendedColors(
            emerald = Color(0xFF34D399),
            amber = Color(0xFFFBBF24),
            cyan = Color(0xFF38BDF8),
            indigo = Color(0xFF7C3AED),
            rose = Color(0xFFFB7185),
            cobaltStart = Color(0xFF1D4ED8),
            cobaltEnd = Color(0xFF2563EB),
            codeBackground = Color(0xFF0D1117),
            codeBorder = Color(0xFF1E293B)
        )
    } else {
        MasterAiExtendedColors(
            emerald = Color(0xFF0D9488),
            amber = Color(0xFFE37400),
            cyan = Color(0xFF0284C7),
            indigo = Color(0xFF2563EB),
            rose = Color(0xFFD93025),
            cobaltStart = Color(0xFF1D4ED8),
            cobaltEnd = Color(0xFF2563EB),
            codeBackground = Color(0xFF0D1117),
            codeBorder = Color(0xFF334155)
        )
    }

    CompositionLocalProvider(LocalMasterAiColors provides extended) {
        MaterialTheme(
            colorScheme = if (darkTheme) MidnightDarkColorScheme else StudioLightColorScheme,
            typography = MasterAiTypography,
            content = content
        )
    }
}
