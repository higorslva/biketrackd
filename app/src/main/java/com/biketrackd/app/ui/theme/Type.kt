package com.biketrackd.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.biketrackd.app.R

val ManropeFamily = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_family, FontWeight.ExtraLight),
    Font(R.font.manrope_family, FontWeight.Light),
    Font(R.font.manrope_family, FontWeight.Medium),
    Font(R.font.manrope_family, FontWeight.SemiBold),
    Font(R.font.manrope_family, FontWeight.Bold),
    Font(R.font.manrope_family, FontWeight.ExtraBold),
)

fun scaledTypography(fontScale: Float): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (96 * fontScale).sp,
        lineHeight = (96 * fontScale).sp,
        letterSpacing = (-2).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (48 * fontScale).sp,
        lineHeight = (52 * fontScale).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = (36 * fontScale).sp,
        lineHeight = (44 * fontScale).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (32 * fontScale).sp,
        lineHeight = (40 * fontScale).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = (20 * fontScale).sp,
        lineHeight = (28 * fontScale).sp,
    ),
    headlineSmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = (24 * fontScale).sp,
        lineHeight = (32 * fontScale).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = (22 * fontScale).sp,
        lineHeight = (28 * fontScale).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = (16 * fontScale).sp,
        lineHeight = (24 * fontScale).sp,
    ),
    titleSmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = (14 * fontScale).sp,
        lineHeight = (20 * fontScale).sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (16 * fontScale).sp,
        lineHeight = (24 * fontScale).sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (14 * fontScale).sp,
        lineHeight = (20 * fontScale).sp,
    ),
    bodySmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (12 * fontScale).sp,
        lineHeight = (16 * fontScale).sp,
    ),
    labelLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = (14 * fontScale).sp,
        lineHeight = (20 * fontScale).sp,
    ),
    labelMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = (12 * fontScale).sp,
        lineHeight = (16 * fontScale).sp,
    ),
    labelSmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = (11 * fontScale).sp,
        lineHeight = (16 * fontScale).sp,
    ),
)
