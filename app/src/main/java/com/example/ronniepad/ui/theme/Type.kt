package com.example.ronniepad.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.ronniepad.R

val QuicksandFontFamily = FontFamily(
    Font(R.font.quicksand, FontWeight.Normal),
    Font(R.font.quicksand, FontWeight.Medium),
    Font(R.font.quicksand, FontWeight.SemiBold),
    Font(R.font.quicksand, FontWeight.Bold)
)

val NunitoFontFamily = FontFamily(
    Font(R.font.nunito, FontWeight.Normal),
    Font(R.font.nunito, FontWeight.Medium),
    Font(R.font.nunito, FontWeight.SemiBold),
    Font(R.font.nunito, FontWeight.Bold)
)

val RonniepadTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    ),
    titleLarge = TextStyle(
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = QuicksandFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = NunitoFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

fun fontFamilyForId(fontFamilyId: String): FontFamily = when (fontFamilyId) {
    "serif" -> FontFamily.Serif
    "sans_serif" -> FontFamily.SansSerif
    "monospace" -> FontFamily.Monospace
    else -> QuicksandFontFamily
}

fun typographyForAppearance(
    fontFamilyId: String,
    largeText: Boolean,
    boldText: Boolean,
    relaxedReading: Boolean
): Typography {
    val headingFamily: FontFamily
    val bodyFamily: FontFamily
    when (fontFamilyId) {
        "serif" -> {
            headingFamily = FontFamily.Serif
            bodyFamily = FontFamily.Serif
        }
        "sans_serif" -> {
            headingFamily = FontFamily.SansSerif
            bodyFamily = FontFamily.SansSerif
        }
        "monospace" -> {
            headingFamily = FontFamily.Monospace
            bodyFamily = FontFamily.Monospace
        }
        else -> {
            headingFamily = QuicksandFontFamily
            bodyFamily = NunitoFontFamily
        }
    }

    val scale = if (largeText) 1.14f else 1f
    val lineBoost = if (relaxedReading) 1.15f else 1f
    val extraSpacing = if (relaxedReading) 0.4.sp else 0.sp

    fun TextStyle.applyAppFont(isHeading: Boolean): TextStyle {
        val baseWeight = fontWeight ?: FontWeight.Normal
        val finalWeight = if (boldText) {
            when (baseWeight) {
                FontWeight.Normal, FontWeight.Medium -> FontWeight.SemiBold
                FontWeight.SemiBold -> FontWeight.Bold
                else -> FontWeight.ExtraBold
            }
        } else {
            baseWeight
        }
        return copy(
            fontFamily = if (isHeading) headingFamily else bodyFamily,
            fontWeight = finalWeight,
            fontSize = fontSize * scale,
            lineHeight = lineHeight * scale * lineBoost,
            letterSpacing = if (letterSpacing.value.isNaN()) extraSpacing else (letterSpacing.value + extraSpacing.value).sp
        )
    }

    return RonniepadTypography.copy(
        displaySmall = RonniepadTypography.displaySmall.applyAppFont(true),
        headlineMedium = RonniepadTypography.headlineMedium.applyAppFont(true),
        headlineSmall = RonniepadTypography.headlineSmall.applyAppFont(true),
        titleLarge = RonniepadTypography.titleLarge.applyAppFont(true),
        titleMedium = RonniepadTypography.titleMedium.applyAppFont(true),
        titleSmall = RonniepadTypography.titleSmall.applyAppFont(false),
        bodyLarge = RonniepadTypography.bodyLarge.applyAppFont(false),
        bodyMedium = RonniepadTypography.bodyMedium.applyAppFont(false),
        bodySmall = RonniepadTypography.bodySmall.applyAppFont(false),
        labelLarge = RonniepadTypography.labelLarge.applyAppFont(true),
        labelMedium = RonniepadTypography.labelMedium.applyAppFont(false),
        labelSmall = RonniepadTypography.labelSmall.applyAppFont(false)
    )
}
