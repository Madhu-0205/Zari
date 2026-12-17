package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.AppLanguage

val BodoniModaFamily = FontFamily(
    Font(R.font.bodoni_moda, FontWeight.Normal),
    Font(R.font.bodoni_moda, FontWeight.Medium),
    Font(R.font.bodoni_moda, FontWeight.SemiBold),
    Font(R.font.bodoni_moda, FontWeight.Bold)
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold)
)

val NotoDevanagariFamily = FontFamily(
    Font(R.font.noto_sans_devanagari, FontWeight.Normal),
    Font(R.font.noto_sans_devanagari, FontWeight.Medium),
    Font(R.font.noto_sans_devanagari, FontWeight.SemiBold),
    Font(R.font.noto_sans_devanagari, FontWeight.Bold)
)

val NotoTeluguFamily = FontFamily(
    Font(R.font.noto_sans_telugu, FontWeight.Normal),
    Font(R.font.noto_sans_telugu, FontWeight.Medium),
    Font(R.font.noto_sans_telugu, FontWeight.SemiBold),
    Font(R.font.noto_sans_telugu, FontWeight.Bold)
)

fun styleSaathiTypography(
    language: AppLanguage = AppLanguage.ENGLISH,
    compactScale: Boolean = false
): Typography {
    val displayFamily = when (language) {
        AppLanguage.ENGLISH -> BodoniModaFamily
        AppLanguage.HINDI -> NotoDevanagariFamily
        AppLanguage.TELUGU -> NotoTeluguFamily
    }
    val uiFamily = when (language) {
        AppLanguage.ENGLISH -> PlusJakartaSansFamily
        AppLanguage.HINDI -> NotoDevanagariFamily
        AppLanguage.TELUGU -> NotoTeluguFamily
    }

    val campaignSize = if (compactScale) 40.sp else 44.sp
    val heroSize = if (compactScale) 32.sp else 36.sp
    val pageSize = if (compactScale) 26.sp else 28.sp

    return Typography(
        // Campaign headlines: 40–48sp
        displayLarge = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = campaignSize,
            lineHeight = if (compactScale) 44.sp else 48.sp,
            letterSpacing = (-0.75).sp
        ),
        // Hero headlines: 32–40sp
        displayMedium = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = heroSize,
            lineHeight = if (compactScale) 36.sp else 40.sp,
            letterSpacing = (-0.5).sp
        ),
        // Page titles: 26–30sp
        displaySmall = TextStyle(
            fontFamily = displayFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = pageSize,
            lineHeight = if (compactScale) 31.sp else 34.sp,
            letterSpacing = (-0.25).sp
        ),
        // Functional section / page headings: 22–24sp Plus Jakarta Sans
        headlineLarge = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = if (compactScale) 22.sp else 24.sp,
            lineHeight = if (compactScale) 28.sp else 30.sp,
            letterSpacing = (-0.25).sp
        ),
        // Functional feature / stat headings: 20sp Plus Jakarta Sans
        headlineMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 26.sp,
            letterSpacing = (-0.15).sp
        ),
        // Clean UI Section Subheading: 18sp Plus Jakarta Sans
        headlineSmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp,
            letterSpacing = (-0.1).sp
        ),
        // Card titles (prominent): 15–18sp
        titleLarge = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp,
            lineHeight = 24.sp
        ),
        // Card titles: 15–18sp
        titleMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.05.sp
        ),
        titleSmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.1.sp
        ),
        // Body: 14–16sp
        bodyLarge = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.1.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.15.sp
        ),
        // Secondary information: 12–14sp
        bodySmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            letterSpacing = 0.15.sp
        ),
        // Buttons: 14–16sp, semibold
        labelLarge = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.2.sp
        ),
        // Navigation & compact controls: 11–13sp
        labelMedium = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.3.sp
        ),
        labelSmall = TextStyle(
            fontFamily = uiFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.5.sp
        )
    )
}

val TabularNumericStyle = TextStyle(
    fontFamily = PlusJakartaSansFamily,
    fontWeight = FontWeight.SemiBold,
    fontFeatureSettings = "tnum"
)

// Product prices: 20–26sp, semibold, tabular numerals
val ProductPriceTextStyle = TextStyle(
    fontFamily = PlusJakartaSansFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 22.sp,
    lineHeight = 26.sp,
    fontFeatureSettings = "tnum"
)

val EditorialEyebrowStyle = TextStyle(
    fontFamily = PlusJakartaSansFamily,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 1.4.sp
)
