package io.github.harishraoyadagiri.openrecipes.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.harishraoyadagiri.openrecipes.R

/** Mirrors the OpenRecipes design system tokens (tokens.json), dark theme first. */
@Immutable
data class AppColors(
    val ground: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val ink: Color,
    val inkMuted: Color,
    val inkFaint: Color,
    val line: Color,
    val lineStrong: Color,
    val primary: Color,
    val onPrimary: Color,
    val herb: Color,
    val onHerb: Color,
    val herbSoft: Color,
    val ember: Color,
    val emberSoft: Color,
    val onMedia: Color,
    val scrim: Color,
    val glass: Color,
    val glassRim: Color,
    val isDark: Boolean,
) {
    val onGlass: Color get() = if (isDark) onMedia else ink
}

val DarkColors = AppColors(
    ground = Color(0xFF0A0A0A),
    surface = Color(0xFF141414),
    surfaceHigh = Color(0xFF1F1F1F),
    ink = Color(0xFFE1E0CC),
    inkMuted = Color(0xFF9A9A9A),
    inkFaint = Color(0xFF828282),
    line = Color(0x24E1E0CC),
    lineStrong = Color(0x6BE1E0CC),
    primary = Color(0xFFE1E0CC),
    onPrimary = Color(0xFF0A0A0A),
    herb = Color(0xFF85AB8B),
    onHerb = Color(0xFF0A0A0A),
    herbSoft = Color(0x2985AB8B),
    ember = Color(0xFFE0A370),
    emberSoft = Color(0x29E0A370),
    onMedia = Color(0xFFF7F5F0),
    scrim = Color(0xD1050505),
    glass = Color(0x1AFFFFFF),
    glassRim = Color(0x3DFFFFFF),
    isDark = true,
)

val LightColors = AppColors(
    ground = Color(0xFFF4F2EC),
    surface = Color(0xFFFCFBF7),
    surfaceHigh = Color(0xFFEBE8DF),
    ink = Color(0xFF111411),
    inkMuted = Color(0xFF5C5C57),
    inkFaint = Color(0xFF6A6A66),
    line = Color(0x1F111411),
    lineStrong = Color(0x80111411),
    primary = Color(0xFF111411),
    onPrimary = Color(0xFFF4F2EC),
    herb = Color(0xFF336443),
    onHerb = Color(0xFFF4F2EC),
    herbSoft = Color(0x1F336443),
    ember = Color(0xFF9A4A1C),
    emberSoft = Color(0x1A9A4A1C),
    onMedia = Color(0xFFF7F5F0),
    scrim = Color(0xB8050505),
    glass = Color(0xB8FFFFFF),
    glassRim = Color(0x99FFFFFF),
    isDark = false,
)

val InstrumentSerif = FontFamily(
    Font(R.font.instrument_serif_regular, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.instrument_serif_italic, FontWeight.Normal, FontStyle.Italic),
)

@OptIn(ExperimentalTextApi::class)
val Manrope = FontFamily(
    listOf(300, 400, 500, 600, 700).map { w ->
        Font(R.font.manrope, FontWeight(w), variationSettings = FontVariation.Settings(FontVariation.weight(w)))
    }
)

private val NoTrim = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.None)

object AppType {
    val display = TextStyle(fontFamily = InstrumentSerif, fontSize = 44.sp, lineHeight = 42.sp, letterSpacing = (-0.02).em, lineHeightStyle = NoTrim)
    val title = TextStyle(fontFamily = InstrumentSerif, fontSize = 32.sp, lineHeight = 32.sp, letterSpacing = (-0.02).em, lineHeightStyle = NoTrim)
    val headline = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium, fontSize = 22.sp, lineHeight = 25.sp, letterSpacing = (-0.02).em)
    val body = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = (-0.01).em)
    val bodySm = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = (-0.01).em)
    val button = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 18.sp, letterSpacing = (-0.01).em)
    val label = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.18.em)
    val stat = TextStyle(fontFamily = Manrope, fontWeight = FontWeight.Light, fontSize = 40.sp, lineHeight = 44.sp, letterSpacing = (-0.04).em, fontFeatureSettings = "tnum")
}

val Pill = RoundedCornerShape(percent = 50)
val CardShape = RoundedCornerShape(28.dp)
val TileShape = RoundedCornerShape(12.dp)

val EaseOutExpo = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
val EaseStandard = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
val EaseRoll = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)

private val LocalAppColors = staticCompositionLocalOf { DarkColors }

object AppTheme {
    val colors: AppColors
        @Composable get() = LocalAppColors.current
}

@Composable
fun OpenRecipesTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val c = if (dark) DarkColors else LightColors
    val scheme = if (dark) {
        darkColorScheme(
            primary = c.herb, onPrimary = c.onHerb, background = c.ground, onBackground = c.ink,
            surface = c.surface, onSurface = c.ink, surfaceVariant = c.surfaceHigh, onSurfaceVariant = c.inkMuted,
            surfaceContainerHigh = c.surface, outline = c.lineStrong,
        )
    } else {
        lightColorScheme(
            primary = c.herb, onPrimary = c.onHerb, background = c.ground, onBackground = c.ink,
            surface = c.surface, onSurface = c.ink, surfaceVariant = c.surfaceHigh, onSurfaceVariant = c.inkMuted,
            surfaceContainerHigh = c.surface, outline = c.lineStrong,
        )
    }
    CompositionLocalProvider(LocalAppColors provides c) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
