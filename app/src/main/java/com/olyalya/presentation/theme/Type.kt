package com.olyalya.presentation.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object WeatherTypography {
    val DisplayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 72.sp,
        lineHeight = 80.sp,
        letterSpacing = -1.5.sp
    )
    
    val DisplayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Regular,
        fontSize = 48.sp,
        lineHeight = 56.sp
    )
    
    val HeadlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Regular,
        fontSize = 32.sp,
        lineHeight = 40.sp
    )
    
    val HeadlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 24.sp,
        lineHeight = 32.sp
    )
    
    val TitleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 28.sp
    )
    
    val TitleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )
    
    val BodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Regular,
        fontSize = 16.sp,
        lineHeight = 24.sp
    )
    
    val BodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Regular,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
    
    val LabelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
    
    val BodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Regular,
        fontSize = 13.sp,
        lineHeight = 18.sp
    )
    
    val Caption = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Regular,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
}

val WeatherTypographySet = Typography(
    displayLarge = WeatherTypography.DisplayLarge,
    displayMedium = WeatherTypography.DisplayMedium,
    headlineLarge = WeatherTypography.HeadlineLarge,
    headlineMedium = WeatherTypography.HeadlineMedium,
    titleLarge = WeatherTypography.TitleLarge,
    titleMedium = WeatherTypography.TitleMedium,
    bodyLarge = WeatherTypography.BodyLarge,
    bodyMedium = WeatherTypography.BodyMedium,
    labelLarge = WeatherTypography.LabelLarge,
    bodySmall = WeatherTypography.BodySmall
)