package com.crochetacademy.crochet_academy.ui

import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val StudioBackground = Color(0xFFFFF9F1)
val StudioPrimary = Color(0xFFB87555)
val StudioSecondary = Color(0xFFEBD5CE)
val StudioText = Color(0xFF40332D)
val StudioLine = Color(0x1440332D)

private val StudioColors = lightColorScheme(
    primary = StudioPrimary,
    onPrimary = Color.White,
    secondary = StudioSecondary,
    onSecondary = StudioText,
    background = StudioBackground,
    onBackground = StudioText,
    surface = Color.White,
    onSurface = StudioText,
    surfaceVariant = StudioSecondary,
    onSurfaceVariant = StudioText,
)

private val StudioTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        color = StudioText,
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        color = StudioText,
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        color = StudioText,
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 20.sp,
        color = StudioText,
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        color = StudioText,
    ),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, color = StudioText),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = StudioText),
    bodySmall = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, color = StudioText.copy(alpha = 0.8f)),
    labelLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        letterSpacing = 0.2.sp,
        color = StudioPrimary,
    ),
)

@Composable
fun CrochetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = StudioColors,
        typography = StudioTypography,
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 48.dp) {
            content()
        }
    }
}
