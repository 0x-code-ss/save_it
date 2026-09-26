package com.geekhaven.saveit.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.geekhaven.saveit.R

val PhiFontMedium = FontFamily(Font(R.font.phi_medium))
val PhiFontBold   = FontFamily(Font(R.font.phi_bold))

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily   = PhiFontMedium,
        fontWeight   = FontWeight.Medium,
        fontSize     = 57.sp,
        lineHeight   = 64.sp,
        letterSpacing = (-0.25).sp
    ),
    displayMedium = TextStyle(
        fontFamily   = PhiFontMedium,
        fontWeight   = FontWeight.Medium,
        fontSize     = 45.sp,
        lineHeight   = 52.sp
    ),
    displaySmall = TextStyle(
        fontFamily   = PhiFontMedium,
        fontWeight   = FontWeight.Medium,
        fontSize     = 36.sp,
        lineHeight   = 44.sp
    ),
    headlineLarge = TextStyle(
        fontFamily   = PhiFontMedium,
        fontWeight   = FontWeight.Medium,
        fontSize     = 32.sp,
        lineHeight   = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily   = PhiFontMedium,
        fontWeight   = FontWeight.Medium,
        fontSize     = 28.sp,
        lineHeight   = 36.sp
    ),
    headlineSmall = TextStyle(
        fontFamily   = PhiFontMedium,
        fontWeight   = FontWeight.Medium,
        fontSize     = 24.sp,
        lineHeight   = 32.sp
    ),
    bodyLarge = TextStyle(
        fontFamily    = FontFamily.Default,
        fontWeight    = FontWeight.Normal,
        fontSize      = 16.sp,
        lineHeight    = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily    = FontFamily.Default,
        fontWeight    = FontWeight.Normal,
        fontSize      = 14.sp,
        lineHeight    = 20.sp,
        letterSpacing = 0.25.sp
    )
)
