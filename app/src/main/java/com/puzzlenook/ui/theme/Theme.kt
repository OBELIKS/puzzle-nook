package com.puzzlenook.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.puzzlenook.settings.InkColor
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.platform.LocalContext
import com.puzzlenook.settings.Brightness
import com.puzzlenook.settings.ThemePalette

// Brand palette (shared with the launcher icon): indigo, amber, coral on warm cream.
val NookIndigo = Color(0xFF34407A)
val NookAmber = Color(0xFFFFC857)
val NookCoral = Color(0xFFFF7F50)

private val LightColors = lightColorScheme(
    primary = Color(0xFF3A4691),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDE1FF),
    onPrimaryContainer = Color(0xFF0F1A4D),
    secondary = Color(0xFF7A5900),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDF9E),
    onSecondaryContainer = Color(0xFF261A00),
    tertiary = Color(0xFF9C4323),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDBCF),
    onTertiaryContainer = Color(0xFF390C00),
    background = Color(0xFFFBF8F2),
    onBackground = Color(0xFF1C1B1F),
    surface = Color(0xFFFBF8F2),
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E2D9),
    onSurfaceVariant = Color(0xFF4A4740),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F2EA),
    surfaceContainer = Color(0xFFF0ECE3),
    surfaceContainerHigh = Color(0xFFEAE6DD),
    surfaceContainerHighest = Color(0xFFE4E0D7),
    outline = Color(0xFF7B776E),
    outlineVariant = Color(0xFFCBC6BC),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFB9C3FF),
    onPrimary = Color(0xFF1F2A61),
    primaryContainer = NookIndigo,
    onPrimaryContainer = Color(0xFFDDE1FF),
    secondary = NookAmber,
    onSecondary = Color(0xFF402D00),
    secondaryContainer = Color(0xFF5C4300),
    onSecondaryContainer = Color(0xFFFFDF9E),
    tertiary = Color(0xFFFFB59A),
    onTertiary = Color(0xFF5B1B02),
    tertiaryContainer = Color(0xFF7D2D0F),
    onTertiaryContainer = Color(0xFFFFDBCF),
    background = Color(0xFF14151B),
    onBackground = Color(0xFFE5E1E9),
    surface = Color(0xFF14151B),
    onSurface = Color(0xFFE5E1E9),
    surfaceVariant = Color(0xFF46464F),
    onSurfaceVariant = Color(0xFFC7C5D0),
    surfaceContainerLowest = Color(0xFF0F1015),
    surfaceContainerLow = Color(0xFF1C1D24),
    surfaceContainer = Color(0xFF202128),
    surfaceContainerHigh = Color(0xFF2A2B33),
    surfaceContainerHighest = Color(0xFF35363E),
    outline = Color(0xFF90909A),
    outlineVariant = Color(0xFF46464F),
)

/**
 * E-ink: pure black on white, a few flat greys (e-ink panels show ~16 grey levels),
 * no colour and no translucency, so everything stays crisp without ghosting.
 */
private val EinkColors = lightColorScheme(
    primary = Color.Black,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE6E6E6),
    onPrimaryContainer = Color.Black,
    secondary = Color.Black,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6E6E6),
    onSecondaryContainer = Color.Black,
    tertiary = Color.Black,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE6E6E6),
    onTertiaryContainer = Color.Black,
    error = Color.Black,
    onError = Color.White,
    errorContainer = Color(0xFFE6E6E6),
    onErrorContainer = Color.Black,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFE6E6E6),
    onSurfaceVariant = Color.Black,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color(0xFFF0F0F0),
    surfaceContainerHigh = Color(0xFFE6E6E6),
    surfaceContainerHighest = Color(0xFFDDDDDD),
    outline = Color.Black,
    outlineVariant = Color(0xFF888888),
    scrim = Color.Black,
)

/** User-chosen digit colours; null means "use the theme's colour". */
data class DigitColors(val answer: Color?, val note: Color?)

/** Picks the light or dark variant to match the active theme (e-ink counts as light). */
@Composable
fun resolveInkColor(color: InkColor): Color? {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    return (if (dark) color.dark else color.light)?.let { Color(it) }
}

/** True when the e-ink theme is active; screens use it to drop animation and colour cues. */
val LocalEink = staticCompositionLocalOf { false }

private val PaperLight = lightColorScheme(
    primary = Color(0xFF7A4E2D), onPrimary = Color.White,
    primaryContainer = Color(0xFFF0D9C2), onPrimaryContainer = Color(0xFF3A2210),
    secondary = Color(0xFF6B6B3A), onSecondary = Color.White,
    secondaryContainer = Color(0xFFE5E3B8), onSecondaryContainer = Color(0xFF2B2B0A),
    tertiary = Color(0xFF8C2F39), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF6D6D6), onTertiaryContainer = Color(0xFF3F0E14),
    error = Color(0xFFB3261E), onError = Color.White,
    errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFF5EEDC), onBackground = Color(0xFF2E2620),
    surface = Color(0xFFF5EEDC), onSurface = Color(0xFF2E2620),
    surfaceVariant = Color(0xFFE6DCC6), onSurfaceVariant = Color(0xFF5A4E42),
    surfaceContainerLowest = Color(0xFFFFFBF0), surfaceContainerLow = Color(0xFFF0E8D4),
    surfaceContainer = Color(0xFFEBE2CD), surfaceContainerHigh = Color(0xFFE5DCC6),
    surfaceContainerHighest = Color(0xFFE0D6BF),
    outline = Color(0xFF8A7B68), outlineVariant = Color(0xFFCFC3AD),
)

private val PaperDark = darkColorScheme(
    primary = Color(0xFFE0B48A), onPrimary = Color(0xFF3F2410),
    primaryContainer = Color(0xFF5E3D22), onPrimaryContainer = Color(0xFFF6DFC8),
    secondary = Color(0xFFC9C78F), onSecondary = Color(0xFF2E2E0A),
    secondaryContainer = Color(0xFF4A4A22), onSecondaryContainer = Color(0xFFE5E3B8),
    tertiary = Color(0xFFF2A7AE), onTertiary = Color(0xFF4A121A),
    tertiaryContainer = Color(0xFF6E2530), onTertiaryContainer = Color(0xFFFFD9DC),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF1D1915), onBackground = Color(0xFFE9DFCC),
    surface = Color(0xFF1D1915), onSurface = Color(0xFFE9DFCC),
    surfaceVariant = Color(0xFF4A4136), onSurfaceVariant = Color(0xFFCDBFA8),
    surfaceContainerLowest = Color(0xFF15120F), surfaceContainerLow = Color(0xFF25201B),
    surfaceContainer = Color(0xFF2A251F), surfaceContainerHigh = Color(0xFF342E27),
    surfaceContainerHighest = Color(0xFF3F382F),
    outline = Color(0xFF968A78), outlineVariant = Color(0xFF4A4136),
)

private val SlateLight = lightColorScheme(
    primary = Color(0xFF2F5D8A), onPrimary = Color.White,
    primaryContainer = Color(0xFFD2E4FF), onPrimaryContainer = Color(0xFF0A2848),
    secondary = Color(0xFF4E6A7E), onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1E5F4), onSecondaryContainer = Color(0xFF0F2533),
    tertiary = Color(0xFFB5482B), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDBD0), onTertiaryContainer = Color(0xFF3A0E00),
    error = Color(0xFFB3261E), onError = Color.White,
    errorContainer = Color(0xFFF9DEDC), onErrorContainer = Color(0xFF410E0B),
    background = Color(0xFFF4F6F9), onBackground = Color(0xFF17202B),
    surface = Color(0xFFF4F6F9), onSurface = Color(0xFF17202B),
    surfaceVariant = Color(0xFFDEE4EC), onSurfaceVariant = Color(0xFF434C57),
    surfaceContainerLowest = Color(0xFFFFFFFF), surfaceContainerLow = Color(0xFFEEF1F5),
    surfaceContainer = Color(0xFFE8ECF1), surfaceContainerHigh = Color(0xFFE2E7ED),
    surfaceContainerHighest = Color(0xFFDCE2E9),
    outline = Color(0xFF737D89), outlineVariant = Color(0xFFC2CAD4),
)

private val SlateDark = darkColorScheme(
    primary = Color(0xFF9FC9FF), onPrimary = Color(0xFF00305A),
    primaryContainer = Color(0xFF1F4A72), onPrimaryContainer = Color(0xFFD2E4FF),
    secondary = Color(0xFFB5CADB), onSecondary = Color(0xFF1F3341),
    secondaryContainer = Color(0xFF364A5A), onSecondaryContainer = Color(0xFFD1E5F4),
    tertiary = Color(0xFFFFB59E), onTertiary = Color(0xFF5A1A05),
    tertiaryContainer = Color(0xFF8A3216), onTertiaryContainer = Color(0xFFFFDBD0),
    error = Color(0xFFFFB4AB), onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A), onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF111820), onBackground = Color(0xFFDCE3EC),
    surface = Color(0xFF111820), onSurface = Color(0xFFDCE3EC),
    surfaceVariant = Color(0xFF3C4652), onSurfaceVariant = Color(0xFFBCC6D2),
    surfaceContainerLowest = Color(0xFF0C1218), surfaceContainerLow = Color(0xFF17202A),
    surfaceContainer = Color(0xFF1B242E), surfaceContainerHigh = Color(0xFF252F3A),
    surfaceContainerHighest = Color(0xFF303A46),
    outline = Color(0xFF87919C), outlineVariant = Color(0xFF3C4652),
)

private val HighContrastLight = lightColorScheme(
    primary = Color(0xFF0033CC), onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E0FF), onPrimaryContainer = Color(0xFF001A66),
    secondary = Color(0xFF7A4D00), onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFE0B0), onSecondaryContainer = Color(0xFF2B1A00),
    tertiary = Color(0xFF6A1B9A), onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF0D6FF), onTertiaryContainer = Color(0xFF2A0045),
    error = Color(0xFFC00000), onError = Color.White,
    errorContainer = Color(0xFFFFDAD6), onErrorContainer = Color(0xFF410002),
    background = Color.White, onBackground = Color.Black,
    surface = Color.White, onSurface = Color.Black,
    surfaceVariant = Color(0xFFE0E0E0), onSurfaceVariant = Color.Black,
    surfaceContainerLowest = Color.White, surfaceContainerLow = Color(0xFFF5F5F5),
    surfaceContainer = Color(0xFFEEEEEE), surfaceContainerHigh = Color(0xFFE8E8E8),
    surfaceContainerHighest = Color(0xFFE0E0E0),
    outline = Color.Black, outlineVariant = Color(0xFF5C5C5C),
)

private val HighContrastDark = darkColorScheme(
    primary = Color(0xFFFFD600), onPrimary = Color.Black,
    primaryContainer = Color(0xFF4D4000), onPrimaryContainer = Color.White,
    secondary = Color(0xFF80D8FF), onSecondary = Color.Black,
    secondaryContainer = Color(0xFF003D52), onSecondaryContainer = Color.White,
    tertiary = Color(0xFFFF8AE2), onTertiary = Color.Black,
    tertiaryContainer = Color(0xFF5C0049), onTertiaryContainer = Color.White,
    error = Color(0xFFFF6E6E), onError = Color.Black,
    errorContainer = Color(0xFF93000A), onErrorContainer = Color.White,
    background = Color.Black, onBackground = Color.White,
    surface = Color.Black, onSurface = Color.White,
    surfaceVariant = Color(0xFF2A2A2A), onSurfaceVariant = Color.White,
    surfaceContainerLowest = Color.Black, surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF121212), surfaceContainerHigh = Color(0xFF1C1C1C),
    surfaceContainerHighest = Color(0xFF262626),
    outline = Color.White, outlineVariant = Color(0xFFA0A0A0),
)

/** The fixed (non-dynamic) scheme of a palette; MATERIAL falls back to NOOK here. */
fun staticScheme(palette: ThemePalette, dark: Boolean): ColorScheme = when (palette) {
    ThemePalette.NOOK, ThemePalette.MATERIAL -> if (dark) DarkColors else LightColors
    ThemePalette.PAPER -> if (dark) PaperDark else PaperLight
    ThemePalette.SLATE -> if (dark) SlateDark else SlateLight
    ThemePalette.HIGH_CONTRAST -> if (dark) HighContrastDark else HighContrastLight
    ThemePalette.EINK -> EinkColors
}

/** Whether the app is dark for this choice; E-ink is always light. */
fun isDarkTheme(palette: ThemePalette, brightness: Brightness, systemDark: Boolean): Boolean = when {
    palette == ThemePalette.EINK -> false
    brightness == Brightness.DARK -> true
    brightness == Brightness.SYSTEM -> systemDark
    else -> false
}

/** Material scheme for [palette]: dynamic colours on Android 12+, the fixed scheme otherwise. */
@Composable
fun schemeFor(palette: ThemePalette, dark: Boolean): ColorScheme {
    if (palette == ThemePalette.MATERIAL && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        return if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    return staticScheme(palette, dark)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PuzzleNookTheme(
    palette: ThemePalette = ThemePalette.NOOK,
    brightness: Brightness = Brightness.SYSTEM,
    content: @Composable () -> Unit,
) {
    val eink = palette == ThemePalette.EINK
    val dark = isDarkTheme(palette, brightness, isSystemInDarkTheme())
    val scheme = schemeFor(palette, dark)
    val board = if (eink) EinkBoardColors else boardColorsFor(scheme, dark)
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(
            LocalEink provides eink,
            LocalBoardColors provides board,
            // Ripples animate for ~300 ms, which smears on e-ink.
            LocalRippleConfiguration provides if (eink) null else LocalRippleConfiguration.current,
        ) {
            // A base surface for every screen: without one, text and icons outside a Scaffold
            // (the home screen's title and top icons) default to black, invisible in dark mode.
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background,
                contentColor = MaterialTheme.colorScheme.onBackground,
                content = content,
            )
        }
    }
}