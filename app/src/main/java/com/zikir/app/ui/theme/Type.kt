package com.zikir.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.zikir.app.R

val IndoPakFont = FontFamily(
    Font(resId = R.font.indopak, weight = FontWeight.Normal)
)

val SolaimanLipiFont = FontFamily(
    Font(resId = R.font.solaimanlipi, weight = FontWeight.Normal)
)

val PlusJakartaFont = FontFamily(
    Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.Normal),
    Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.Medium),
    Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.SemiBold),
    Font(resId = R.font.plus_jakarta_sans, weight = FontWeight.Bold)
)

fun zikirTypography(bodyFont: FontFamily): Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 38.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = bodyFont,
        fontWeight = if (bodyFont == SolaimanLipiFont) FontWeight.Medium else FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 34.sp
    ),
    titleLarge = TextStyle(
        fontFamily = bodyFont,
        fontWeight = if (bodyFont == SolaimanLipiFont) FontWeight.Medium else FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 30.sp
    ),
    titleMedium = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 26.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    labelLarge = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp
    )
)
