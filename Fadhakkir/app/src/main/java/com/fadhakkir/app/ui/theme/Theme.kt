package com.fadhakkir.app.ui.theme

import android.content.Context
import android.graphics.Typeface
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import com.fadhakkir.app.R

val LightColorScheme = lightColorScheme(
    primary = Color(0xFF1E5643),
    onPrimary = Color(0xFFF9F7F2),
    primaryContainer = Color(0xFFD5E8DF),
    onPrimaryContainer = Color(0xFF0A2B1F),
    secondary = Color(0xFF3E5C76),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD9E6F2),
    background = Color(0xFFF6F2E9),
    onBackground = Color(0xFF1C2421),
    surface = Color(0xFFFBF8F1),
    onSurface = Color(0xFF1C2421),
    surfaceVariant = Color(0xFFE9E2D4)
)

val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF8CCFB4),
    onPrimary = Color(0xFF0A2E21),
    primaryContainer = Color(0xFF164333),
    onPrimaryContainer = Color(0xFFC9EFE0),
    secondary = Color(0xFF9BB8D3),
    onSecondary = Color(0xFF112A3F),
    background = Color(0xFF101916),
    onBackground = Color(0xFFE8E4DA),
    surface = Color(0xFF16221E),
    onSurface = Color(0xFFE8E4DA),
    surfaceVariant = Color(0xFF22302B)
)

private val googleFontProvider = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

private val cairoGoogleFont = GoogleFont("Cairo")

val CairoFontFamily = FontFamily(
    Font(googleFont = cairoGoogleFont, fontProvider = googleFontProvider, weight = FontWeight.Normal),
    Font(googleFont = cairoGoogleFont, fontProvider = googleFontProvider, weight = FontWeight.Medium),
    Font(googleFont = cairoGoogleFont, fontProvider = googleFontProvider, weight = FontWeight.SemiBold),
    Font(googleFont = cairoGoogleFont, fontProvider = googleFontProvider, weight = FontWeight.Bold)
)

private val BaseTypography = Typography()

val FadhakkirTypography = Typography(
    displayLarge = BaseTypography.displayLarge.copy(fontFamily = CairoFontFamily),
    displayMedium = BaseTypography.displayMedium.copy(fontFamily = CairoFontFamily),
    displaySmall = BaseTypography.displaySmall.copy(fontFamily = CairoFontFamily),
    headlineLarge = BaseTypography.headlineLarge.copy(fontFamily = CairoFontFamily),
    headlineMedium = BaseTypography.headlineMedium.copy(fontFamily = CairoFontFamily),
    headlineSmall = BaseTypography.headlineSmall.copy(fontFamily = CairoFontFamily),
    titleLarge = BaseTypography.titleLarge.copy(fontFamily = CairoFontFamily),
    titleMedium = BaseTypography.titleMedium.copy(fontFamily = CairoFontFamily),
    titleSmall = BaseTypography.titleSmall.copy(fontFamily = CairoFontFamily),
    bodyLarge = BaseTypography.bodyLarge.copy(fontFamily = CairoFontFamily),
    bodyMedium = BaseTypography.bodyMedium.copy(fontFamily = CairoFontFamily),
    bodySmall = BaseTypography.bodySmall.copy(fontFamily = CairoFontFamily),
    labelLarge = BaseTypography.labelLarge.copy(fontFamily = CairoFontFamily),
    labelMedium = BaseTypography.labelMedium.copy(fontFamily = CairoFontFamily),
    labelSmall = BaseTypography.labelSmall.copy(fontFamily = CairoFontFamily)
)

/**
 * Loads KFGQPC Uthmanic Script (Hafs) from assets/fonts/uthmanic_hafs.ttf
 * for Quranic verses (with waqf marks & Uthmanic diacritics).
 */
@Composable
fun rememberQuranicFontFamily(): FontFamily {
    val context = LocalContext.current
    return remember(context) {
        loadUthmanicFontFamily(context)
    }
}

private fun loadUthmanicFontFamily(context: Context): FontFamily {
    return try {
        val typeface = Typeface.createFromAsset(context.assets, "fonts/uthmanic_hafs.ttf")
        FontFamily(typeface)
    } catch (_: Exception) {
        // Fallback only if uthmanic_hafs.ttf has not been bundled yet
        FontFamily.Serif
    }
}

@Composable
fun FadhakkirTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = FadhakkirTypography,
        content = content
    )
}
