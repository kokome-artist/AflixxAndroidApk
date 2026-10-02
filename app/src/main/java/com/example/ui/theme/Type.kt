package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val jostFontFamily = FontFamily(
    Font(R.font.jost_bold, FontWeight.W100),
    Font(R.font.jost_bold, FontWeight.W200),
    Font(R.font.jost_bold, FontWeight.W300),
    Font(R.font.jost_bold, FontWeight.W400),
    Font(R.font.jost_bold, FontWeight.W500),
    Font(R.font.jost_bold, FontWeight.W600),
    Font(R.font.jost_bold, FontWeight.W700),
    Font(R.font.jost_bold, FontWeight.W800),
    Font(R.font.jost_bold, FontWeight.W900),
    Font(R.font.jost_bold, FontWeight.Normal),
    Font(R.font.jost_bold, FontWeight.Medium),
    Font(R.font.jost_bold, FontWeight.SemiBold),
    Font(R.font.jost_bold, FontWeight.Bold),
    Font(R.font.jost_bold, FontWeight.ExtraBold),
    Font(R.font.jost_bold, FontWeight.Black)
)

val Typography = Typography(
    bodyLarge = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
    bodyMedium = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp),
    bodySmall = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
    titleLarge = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Black, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
    titleMedium = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Black, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp),
    titleSmall = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Black, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
    labelSmall = TextStyle(fontFamily = jostFontFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp)
)
