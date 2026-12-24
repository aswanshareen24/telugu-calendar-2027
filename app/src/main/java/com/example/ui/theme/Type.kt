package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

val TeluguSansFamily = FontFamily(
    Font(R.font.noto_sans_telugu, FontWeight.Normal),
    Font(R.font.noto_sans_telugu, FontWeight.Medium),
    Font(R.font.noto_sans_telugu, FontWeight.SemiBold),
    Font(R.font.noto_sans_telugu, FontWeight.Bold)
)

val TeluguSerifFamily = FontFamily(
    Font(R.font.noto_serif_telugu, FontWeight.Normal),
    Font(R.font.noto_serif_telugu, FontWeight.Medium),
    Font(R.font.noto_serif_telugu, FontWeight.SemiBold),
    Font(R.font.noto_serif_telugu, FontWeight.Bold)
)

val EnglishSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

fun buildAppTypography(isTelugu: Boolean, isDark: Boolean = false): Typography {
    val bodyFamily = if (isTelugu) TeluguSansFamily else EnglishSansFamily
    val displayFamily = TeluguSerifFamily
    // Slightly soften bold heading weight in dark mode (500–600) so Telugu subscripts never bleed together
    val headingWeight = if (isDark) FontWeight.Medium else FontWeight.SemiBold
    val subHeadingWeight = if (isDark) FontWeight.Medium else FontWeight.SemiBold

    return Typography(
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (isTelugu) 26.sp else 28.sp,
            lineHeight = if (isTelugu) 40.sp else 43.sp
        ),
        headlineMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = headingWeight,
            fontSize = 21.sp,
            lineHeight = 33.sp
        ),
        headlineSmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = headingWeight,
            fontSize = 19.sp,
            lineHeight = 29.5.sp
        ),
        titleLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = headingWeight,
            fontSize = 19.sp,
            lineHeight = 29.5.sp
        ),
        titleMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = subHeadingWeight,
            fontSize = 16.sp,
            lineHeight = 25.sp
        ),
        titleSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.5.sp,
            lineHeight = 22.5.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 23.25.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 21.7.sp
        ),
        bodySmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 12.5.sp,
            lineHeight = 19.4.sp
        ),
        labelLarge = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 21.7.sp
        ),
        labelMedium = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            lineHeight = 19.4.sp
        ),
        labelSmall = TextStyle(
            fontFamily = bodyFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.5.sp,
            lineHeight = 17.8.sp
        )
    )
}
