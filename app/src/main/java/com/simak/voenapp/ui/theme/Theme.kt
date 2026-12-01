package com.simak.voenapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF3D8B6E)
private val ForestLight = Color(0xFF73C49F)
private val Ink = Color(0xFF07110C)
private val Panel = Color(0xFF141A16)
private val Elevated = Color(0xFF1C261F)
private val Border = Color(0xFF2A3A30)
private val TextPrimary = Color(0xFFEEF2E8)
private val TextSecondary = Color(0xFFA9B7AA)
private val Amber = Color(0xFFD8A85C)

val VoenColors = darkColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF214D3B),
    onPrimaryContainer = ForestLight,
    inversePrimary = ForestLight,
    secondary = Amber,
    onSecondary = Ink,
    secondaryContainer = Color(0xFF263F31),
    onSecondaryContainer = ForestLight,
    tertiary = Amber,
    onTertiary = Ink,
    tertiaryContainer = Color(0xFF47371F),
    onTertiaryContainer = Color(0xFFF2D6A5),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Ink,
    onBackground = TextPrimary,
    surface = Panel,
    onSurface = TextPrimary,
    surfaceVariant = Elevated,
    onSurfaceVariant = TextSecondary,
    outline = Border,
    outlineVariant = Color(0xFF34483A)
)

private val VoenTypography = Typography(
    headlineLarge = androidx.compose.ui.text.TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
    headlineMedium = androidx.compose.ui.text.TextStyle(fontSize = 23.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleLarge = androidx.compose.ui.text.TextStyle(fontSize = 19.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = androidx.compose.ui.text.TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.7.sp)
)

@Composable
fun VoenAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VoenColors, typography = VoenTypography, content = content)
}
