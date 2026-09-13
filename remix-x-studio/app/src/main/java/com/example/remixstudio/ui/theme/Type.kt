package com.example.remixstudio.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp

/**
 * Central Material Design 3 Typography configuration for X Studio OS.
 * Custom-configured for Persian (RTL) & English text rendering with
 * precise baseline alignment, zero extra font padding, and optimized line heights.
 */
private val DefaultPlatformStyle = PlatformTextStyle(
    includeFontPadding = false
)

private val DefaultLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.Both
)

val StudioTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Black,
        fontSize = 52.sp,
        lineHeight = 60.sp,
        letterSpacing = (-0.25).sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle,
        lineBreak = LineBreak.Heading
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 42.sp,
        lineHeight = 48.sp,
        letterSpacing = 0.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle,
        lineBreak = LineBreak.Heading
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle,
        lineBreak = LineBreak.Heading
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle,
        lineBreak = LineBreak.Heading
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.15.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.1.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.25.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.25.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.5.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 9.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.5.sp,
        textDirection = TextDirection.ContentOrRtl,
        platformStyle = DefaultPlatformStyle,
        lineHeightStyle = DefaultLineHeightStyle
    )
)
