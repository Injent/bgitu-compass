package ru.bgitu.app.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.DeviceFontFamilyName
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import ru.bgitu.app.R
import androidx.compose.ui.text.googlefonts.Font as GoogleFontFile

private val GoogleFontsProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val GoogleSans = GoogleFont("Google Sans")
private val Roboto = DeviceFontFamilyName("sans-serif")

val GoogleSansFontFamily = FontFamily(
    GoogleFontFile(
        googleFont = GoogleSans,
        fontProvider = GoogleFontsProvider,
        weight = FontWeight.Normal
    ),
    Font(familyName = Roboto, weight = FontWeight.Normal),
    GoogleFontFile(
        googleFont = GoogleSans,
        fontProvider = GoogleFontsProvider,
        weight = FontWeight.Medium
    ),
    Font(familyName = Roboto, weight = FontWeight.Medium),
    GoogleFontFile(
        googleFont = GoogleSans,
        fontProvider = GoogleFontsProvider,
        weight = FontWeight.SemiBold
    ),
    Font(familyName = Roboto, weight = FontWeight.SemiBold),
    GoogleFontFile(
        googleFont = GoogleSans,
        fontProvider = GoogleFontsProvider,
        weight = FontWeight.Bold
    ),
    Font(familyName = Roboto, weight = FontWeight.Bold)
)

private val DefaultTypography = Typography(
    displayLargeEmphasized = TextStyle.Default
)

actual val Typography = DefaultTypography.copy(
    displayLarge = DefaultTypography.displayLarge.withGoogleSans(),
    displayMedium = DefaultTypography.displayMedium.withGoogleSans(),
    displaySmall = DefaultTypography.displaySmall.withGoogleSans(),
    headlineLarge = DefaultTypography.headlineLarge.withGoogleSans(),
    headlineMedium = DefaultTypography.headlineMedium.withGoogleSans(),
    headlineSmall = DefaultTypography.headlineSmall.withGoogleSans(),
    titleLarge = DefaultTypography.titleLarge.withGoogleSans(),
    titleMedium = DefaultTypography.titleMedium.withGoogleSans(),
    titleSmall = DefaultTypography.titleSmall.withGoogleSans(),
    bodyLarge = DefaultTypography.bodyLarge.withGoogleSans(),
    bodyMedium = DefaultTypography.bodyMedium.withGoogleSans(),
    bodySmall = DefaultTypography.bodySmall.withGoogleSans(),
    labelLarge = DefaultTypography.labelLarge.withGoogleSans(),
    labelMedium = DefaultTypography.labelMedium.withGoogleSans(),
    labelSmall = DefaultTypography.labelSmall.withGoogleSans(),
    displayLargeEmphasized = DefaultTypography.displayLargeEmphasized.withGoogleSans(),
    displayMediumEmphasized = DefaultTypography.displayMediumEmphasized.withGoogleSans(),
    displaySmallEmphasized = DefaultTypography.displaySmallEmphasized.withGoogleSans(),
    headlineLargeEmphasized = DefaultTypography.headlineLargeEmphasized.withGoogleSans(),
    headlineMediumEmphasized = DefaultTypography.headlineMediumEmphasized.withGoogleSans(),
    headlineSmallEmphasized = DefaultTypography.headlineSmallEmphasized.withGoogleSans(),
    titleLargeEmphasized = DefaultTypography.titleLargeEmphasized.withGoogleSans(),
    titleMediumEmphasized = DefaultTypography.titleMediumEmphasized.withGoogleSans(),
    titleSmallEmphasized = DefaultTypography.titleSmallEmphasized.withGoogleSans(),
    bodyLargeEmphasized = DefaultTypography.bodyLargeEmphasized
        .copy(lineHeight = 21.sp)
        .withGoogleSans(),
    bodyMediumEmphasized = DefaultTypography.bodyMediumEmphasized.withGoogleSans(),
    bodySmallEmphasized = DefaultTypography.bodySmallEmphasized.withGoogleSans(),
    labelLargeEmphasized = DefaultTypography.labelLargeEmphasized.withGoogleSans(),
    labelMediumEmphasized = DefaultTypography.labelMediumEmphasized.withGoogleSans(),
    labelSmallEmphasized = DefaultTypography.labelSmallEmphasized.withGoogleSans()
)

private fun TextStyle.withGoogleSans(): TextStyle = copy(fontFamily = GoogleSansFontFamily)
