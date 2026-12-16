package com.example.core.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import android.app.Activity
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringArrayResource
import java.util.Locale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.R
import com.example.core.hijri.DayMode
import com.example.core.model.Level

/**
 * "Sky Dial" palette: ink on cool white; the sky header carries the colour of the hour.
 * Every colour that sits on the page follows the light / dark choice; the sky headers, the night
 * card and the gold accents are the same in both.
 */
object Sky {
    /** Set by [CoreTheme]; reading it from a colour makes Compose redraw when the theme flips. */
    var dark by mutableStateOf(false)

    private fun pick(light: Long, night: Long) = Color(if (dark) night else light)

    val Ink: Color get() = pick(0xFF0E1A2B, 0xFFE8EDF5)
    val InkSoft: Color get() = pick(0xFF3A4657, 0xFFC2CBD8)
    val Muted: Color get() = pick(0xFF5A6779, 0xFF94A0B2)
    val Line: Color get() = pick(0xFFE3E7EC, 0xFF2A3446)
    val Ground: Color get() = pick(0xFFF2F4F6, 0xFF0D131C)
    val Card: Color get() = pick(0xFFFFFFFF, 0xFF18202C)
    /** Text and icons placed on an [Ink] background. */
    val OnInk: Color get() = pick(0xFFFFFFFF, 0xFF0E1A2B)
    val Amber: Color get() = pick(0xFFB7791F, 0xFFE0A43A)
    val AmberBg: Color get() = pick(0xFFFDEFD6, 0xFF3A2C12)
    val AmberInk: Color get() = pick(0xFF7A4E10, 0xFFF2C77A)
    val Teal: Color get() = pick(0xFF1B6B5F, 0xFF2E9A88)
    val TealBg: Color get() = pick(0xFFE6F1EF, 0xFF15302C)
    val Violet: Color get() = pick(0xFF5B4BC4, 0xFF9C8CFF)
    val Critical: Color get() = pick(0xFFB42318, 0xFFF2766B)

    // Same in both themes.
    val Sun = Color(0xFFFFD27A)
    val SunText = Color(0xFFFFE2B8)
    val Night = Color(0xFF0B1226)
    val NightCard = Color(0xFF141E3D)
    val Moon = Color(0xFFF7C873)
    /** Dark ink for text on fixed light surfaces (white buttons on the sky, gold chips). */
    val DeepInk = Color(0xFF0E1A2B)
}

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** The user's light / dark choice, kept on the phone and observable by Compose. */
object ThemeSettings {
    private const val PREFS = "core_theme"
    private var loaded = false
    var mode by mutableStateOf(ThemeMode.SYSTEM)
        private set

    fun load(context: Context): ThemeMode {
        if (!loaded) {
            loaded = true
            val stored = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("mode", null)
            mode = ThemeMode.values().firstOrNull { it.name == stored } ?: ThemeMode.SYSTEM
        }
        return mode
    }

    fun save(context: Context, value: ThemeMode) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("mode", value.name).apply()
        loaded = true
        mode = value
    }

    /** Text size across the app, on top of the phone's own setting. */
    var textSize by mutableStateOf(TextSize.NORMAL)
        private set
    private var sizeLoaded = false

    fun loadTextSize(context: Context): TextSize {
        if (!sizeLoaded) {
            sizeLoaded = true
            val stored = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("text_size", null)
            textSize = TextSize.values().firstOrNull { it.name == stored } ?: TextSize.NORMAL
        }
        return textSize
    }

    fun saveTextSize(context: Context, value: TextSize) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("text_size", value.name).apply()
        sizeLoaded = true
        textSize = value
    }
}

enum class TextSize(val scale: Float) { SMALL(0.9f), NORMAL(1f), LARGE(1.15f), XLARGE(1.3f) }

val ArabicFont = FontFamily(Font(R.font.amiri))

/** Qur'an text: Scheherazade New (SIL, Open Font License), clear naskh with large, well-placed harakat. */
val QuranFont = FontFamily(Font(R.font.scheherazade_new))

private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

/** A verse number as the end-of-ayah ornament of a printed mushaf: U+06DD followed by Arabic-Indic digits. */
fun ayahMark(n: Int): String = "\u06DD" + n.toString().map { ARABIC_DIGITS[it - '0'] }.joinToString("")

/**
 * The verse text without any ornament the data already carries at its end. The pause (waqf) marks
 * (U+06D6..U+06DC) stand alone between two spaces in the Tanzil text, so they read as big as a word with
 * a wide gap on both sides. Here each one is joined to the end of the word before it, so the font sets it
 * small above that word, as in printed mushafs.
 */
fun ayahBody(text: String): String = text.trimEnd(' ', '\u06DD', '\u06DE', '\u00A0').replace(WAQF_GAP, "$1")

private val WAQF_GAP = Regex("[ \u00A0]+([\u06D6-\u06DC])")

/** Sky colours (top, middle, horizon) for a moment of the day, shifted by the mode. */
fun skyColors(phase: SkyPhase, mode: DayMode): List<Color> {
    val ramadanNight = mode == DayMode.RAMADAN || mode == DayMode.LAST_TEN_NIGHTS
    return when (phase) {
        SkyPhase.NIGHT -> if (ramadanNight) listOf(Color(0xFF050A1C), Color(0xFF111C42), Color(0xFF24306A))
        else listOf(Color(0xFF070D20), Color(0xFF14204A), Color(0xFF2B3A6E))
        SkyPhase.DAWN -> listOf(Color(0xFF1B2A55), Color(0xFF6A5B8E), Color(0xFFF0A27A))
        SkyPhase.DAY -> listOf(Color(0xFF1F5FA8), Color(0xFF4F8FD0), Color(0xFFBFDDF4))
        SkyPhase.AFTERNOON -> listOf(Color(0xFF0F2747), Color(0xFF35577F), Color(0xFFE9A85F))
        SkyPhase.DUSK -> listOf(Color(0xFF1A1B45), Color(0xFF7A3E6A), Color(0xFFF08A4B))
    }
}

enum class SkyPhase { NIGHT, DAWN, DAY, AFTERNOON, DUSK }

data class LevelStyle(val bg: Color, val fg: Color, val outlined: Boolean)

fun levelStyle(level: Level, dark: Boolean): LevelStyle = when (level) {
    Level.FARD -> if (dark) LevelStyle(Color.White, Sky.Night, false) else LevelStyle(Sky.Ink, Sky.OnInk, false)
    Level.WAJIB -> LevelStyle(Color.Transparent, if (dark) Color.White else Sky.Ink, true)
    Level.SUNNAH_MUAKKADAH, Level.SUNNAH -> if (dark) LevelStyle(Color(0xFF3B2E12), Sky.Moon, false) else LevelStyle(Sky.AmberBg, Sky.AmberInk, false)
    Level.NAFL, Level.ADAB -> if (dark) LevelStyle(Color(0xFF1E3A36), Color(0xFF9FD8CC), false) else LevelStyle(Sky.TealBg, Sky.Teal, false)
}

@Composable
fun CoreTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    remember { ThemeSettings.load(context); ThemeSettings.loadTextSize(context) }
    val mode = ThemeSettings.mode
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    if (Sky.dark != dark) Sky.dark = dark
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            (view.context as? Activity)?.window?.let { window ->
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !dark
                controller.isAppearanceLightNavigationBars = !dark
            }
        }
    }
    val scheme = if (dark) darkColorScheme(
        primary = Sky.Ink,
        onPrimary = Sky.OnInk,
        secondary = Sky.Amber,
        background = Sky.Ground,
        surface = Sky.Card,
        surfaceVariant = Color(0xFF222B38),
        onBackground = Sky.Ink,
        onSurface = Sky.Ink,
        onSurfaceVariant = Sky.Muted,
        outline = Sky.Line,
        outlineVariant = Sky.Line
    ) else lightColorScheme(
        primary = Sky.Ink,
        onPrimary = Color.White,
        secondary = Sky.Amber,
        background = Sky.Ground,
        surface = Sky.Card,
        onBackground = Sky.Ink,
        onSurface = Sky.Ink
    )
    val density = LocalDensity.current
    val scaled = androidx.compose.ui.unit.Density(density.density, density.fontScale * ThemeSettings.textSize.scale)
    CompositionLocalProvider(LocalDensity provides scaled) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}

/** The locale the app is shown in (follows the in-app language choice). */
@Composable
fun appLocale(): Locale = LocalConfiguration.current.locales[0]

@Composable
fun hijriMonth(month: Int): String = stringArrayResource(R.array.hijri_months)[(month - 1).coerceIn(0, 11)]
