package com.fadhakkir.app.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection

object FadhakkirPalette {
    val EmeraldDeep = Color(0xFF10372A)
    val EmeraldMid = Color(0xFF1C523F)
    val EmeraldSoft = Color(0xFF2B6E56)
    val SlateBlue = Color(0xFF435D70)
    val GoldAccent = Color(0xFFC8A252)
    val GoldLight = Color(0xFFE7D09B)
    val SandBg = Color(0xFFF7F3EA)
    val SandCard = Color(0xFFFFFDFA)
    val SandBorder = Color(0xFFE6DEC9)

    val DarkBg = Color(0xFF0B1410)
    val DarkSurface = Color(0xFF14211C)
    val DarkCard = Color(0xFF1A2A24)
    val DarkBorder = Color(0xFF283D34)
}

private val FadhakkirLightColors = lightColorScheme(
    primary = FadhakkirPalette.EmeraldMid,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBECE4),
    onPrimaryContainer = Color(0xFF0E2B20),
    secondary = FadhakkirPalette.SlateBlue,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDFE8F0),
    onSecondaryContainer = Color(0xFF1A2D3B),
    tertiary = FadhakkirPalette.GoldAccent,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF6ECD4),
    onTertiaryContainer = Color(0xFF4A3611),
    background = FadhakkirPalette.SandBg,
    onBackground = Color(0xFF17221D),
    surface = FadhakkirPalette.SandCard,
    onSurface = Color(0xFF17221D),
    surfaceVariant = Color(0xFFECE5D6),
    onSurfaceVariant = Color(0xFF4B5650),
    outline = FadhakkirPalette.SandBorder,
    outlineVariant = Color(0xFFEBE4D4)
)

private val FadhakkirDarkColors = darkColorScheme(
    primary = Color(0xFF7BC0A4),
    onPrimary = Color(0xFF092319),
    primaryContainer = Color(0xFF183C2F),
    onPrimaryContainer = Color(0xFFD6EFE4),
    secondary = Color(0xFF9AB4C9),
    onSecondary = Color(0xFF142533),
    secondaryContainer = Color(0xFF243847),
    onSecondaryContainer = Color(0xFFDCE9F4),
    tertiary = FadhakkirPalette.GoldLight,
    onTertiary = Color(0xFF332509),
    tertiaryContainer = Color(0xFF3F3219),
    onTertiaryContainer = Color(0xFFF8E8C1),
    background = FadhakkirPalette.DarkBg,
    onBackground = Color(0xFFF0ECE3),
    surface = FadhakkirPalette.DarkSurface,
    onSurface = Color(0xFFF0ECE3),
    surfaceVariant = FadhakkirPalette.DarkCard,
    onSurfaceVariant = Color(0xFFB3C0B9),
    outline = FadhakkirPalette.DarkBorder,
    outlineVariant = Color(0xFF22342C)
)

val LocalUthmanicFont = staticCompositionLocalOf<FontFamily> { FontFamily.Serif }

private fun hasAssetFont(context: Context, assetPath: String): Boolean {
    return try {
        context.assets.open(assetPath).use { it.available() > 1024 }
    } catch (_: Exception) {
        false
    }
}

private fun loadCairoFontFamily(context: Context): FontFamily {
    val hasRegular = hasAssetFont(context, "fonts/cairo_regular.ttf")
    val hasBold = hasAssetFont(context, "fonts/cairo_bold.ttf")
    return when {
        hasRegular && hasBold -> FontFamily(
            Font("fonts/cairo_regular.ttf", context.assets, FontWeight.Normal),
            Font("fonts/cairo_bold.ttf", context.assets, FontWeight.Bold)
        )
        hasRegular -> FontFamily(
            Font("fonts/cairo_regular.ttf", context.assets, FontWeight.Normal)
        )
        else -> FontFamily.SansSerif
    }
}

private fun loadUthmanicFontFamily(context: Context): FontFamily {
    return if (hasAssetFont(context, "fonts/uthmanic_hafs.ttf")) {
        FontFamily(Font("fonts/uthmanic_hafs.ttf", context.assets, FontWeight.Normal))
    } else {
        FontFamily.Serif
    }
}

@Composable
fun FadhakkirTheme(
    darkModeOverride: Int = 0,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val useDark = when (darkModeOverride) {
        1 -> false
        2 -> true
        else -> isSystemInDarkTheme()
    }

    val cairoFont = remember { loadCairoFontFamily(context) }
    val uthmanicFont = remember { loadUthmanicFontFamily(context) }

    val base = Typography()
    val arabicTypography = Typography(
        displayLarge = base.displayLarge.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        displayMedium = base.displayMedium.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        headlineLarge = base.headlineLarge.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        headlineSmall = base.headlineSmall.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        titleLarge = base.titleLarge.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        titleMedium = base.titleMedium.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        titleSmall = base.titleSmall.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        bodyLarge = base.bodyLarge.copy(fontFamily = cairoFont),
        bodyMedium = base.bodyMedium.copy(fontFamily = cairoFont),
        bodySmall = base.bodySmall.copy(fontFamily = cairoFont),
        labelLarge = base.labelLarge.copy(fontFamily = cairoFont, fontWeight = FontWeight.Bold),
        labelMedium = base.labelMedium.copy(fontFamily = cairoFont, fontWeight = FontWeight.Medium),
        labelSmall = base.labelSmall.copy(fontFamily = cairoFont)
    )

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalUthmanicFont provides uthmanicFont
    ) {
        MaterialTheme(
            colorScheme = if (useDark) FadhakkirDarkColors else FadhakkirLightColors,
            typography = arabicTypography,
            content = content
        )
    }
}
