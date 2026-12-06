package io.github.dwmrhnz.alight.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import io.github.dwmrhnz.alight.R

val AlataFontFamily = FontFamily(
    Font(R.font.alata_regular, FontWeight.Normal),
)

val InstrumentSansFontFamily = FontFamily(
    Font(R.font.instrument_sans_regular, FontWeight.Normal),
    Font(R.font.instrument_sans_medium, FontWeight.Medium),
    Font(R.font.instrument_sans_semibold, FontWeight.SemiBold),
)

val SplineSansMonoFontFamily = FontFamily(
    Font(R.font.spline_sans_mono_bold, FontWeight.Bold),
)

val MonoCodeTextStyle = TextStyle(
    fontFamily = SplineSansMonoFontFamily,
    fontSize = 13.sp,
    fontWeight = FontWeight.Bold,
    lineHeight = 16.sp,
    letterSpacing = 0.5.sp,
)

private fun alata(size: Int, line: Int, spacing: Double) = TextStyle(
    fontFamily = AlataFontFamily,
    fontWeight = FontWeight.Normal,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp,
)

private fun instrument(size: Int, weight: FontWeight, line: Int, spacing: Double) = TextStyle(
    fontFamily = InstrumentSansFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp,
)

private val Default = Typography()

val AlightTypography = Typography(
    displayLarge = Default.displayLarge.copy(fontFamily = AlataFontFamily),
    displayMedium = Default.displayMedium.copy(fontFamily = AlataFontFamily),
    displaySmall = Default.displaySmall.copy(fontFamily = AlataFontFamily),
    headlineLarge = alata(24, 32, -0.25),
    headlineMedium = alata(20, 28, 0.0),
    headlineSmall = Default.headlineSmall.copy(fontFamily = AlataFontFamily),
    titleLarge = instrument(18, FontWeight.SemiBold, 24, 0.0),
    titleMedium = instrument(16, FontWeight.SemiBold, 22, 0.1),
    titleSmall = instrument(14, FontWeight.SemiBold, 20, 0.1),
    bodyLarge = instrument(16, FontWeight.Normal, 24, 0.15),
    bodyMedium = instrument(14, FontWeight.Normal, 20, 0.15),
    bodySmall = instrument(12, FontWeight.Normal, 16, 0.2),
    labelLarge = instrument(14, FontWeight.Medium, 20, 0.1),
    labelMedium = instrument(12, FontWeight.Medium, 16, 0.25),
    labelSmall = instrument(11, FontWeight.Medium, 14, 0.3),
)
