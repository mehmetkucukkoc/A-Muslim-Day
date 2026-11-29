package com.example.core.i18n

import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import androidx.annotation.StringRes
import com.example.R
import java.util.Locale

/**
 * The languages the app is translated into. English is the base; the others cover the countries
 * with the largest Muslim populations (Indonesia, Pakistan, India, Bangladesh, Nigeria, Egypt,
 * Iran, Türkiye, Algeria, Malaysia, Central Asia and the francophone Maghreb and West Africa).
 *
 * [quranEdition] is the translation loaded from api.alquran.cloud for the verse of the day and
 * Qur'anic du'as; [hadithLang] is the language prefix of the hadith-api editions (fawazahmed0).
 */
enum class AppLanguage(
    val code: String,
    @StringRes val label: Int,
    val nativeName: String,
    val quranEdition: String?,
    val hadithLang: String?
) {
    SYSTEM("", R.string.lang_system, "", null, null),
    ENGLISH("en", R.string.lang_en, "English", "en.sahih", "eng"),
    ARABIC("ar", R.string.lang_ar, "العربية", null, null),
    TURKISH("tr", R.string.lang_tr, "Türkçe", "tr.diyanet", "tur"),
    URDU("ur", R.string.lang_ur, "اردو", "ur.jalandhry", "urd"),
    INDONESIAN("in", R.string.lang_id, "Bahasa Indonesia", "id.indonesian", "ind"),
    BENGALI("bn", R.string.lang_bn, "বাংলা", "bn.bengali", "ben"),
    PERSIAN("fa", R.string.lang_fa, "فارسی", "fa.makarem", null),
    MALAY("ms", R.string.lang_ms, "Bahasa Melayu", "ms.basmeih", null),
    FRENCH("fr", R.string.lang_fr, "Français", "fr.hamidullah", "fra"),
    RUSSIAN("ru", R.string.lang_ru, "Русский", "ru.kuliev", "rus");

    companion object {
        private const val PREFS = "core_language"
        private const val KEY = "code"

        fun stored(context: Context): AppLanguage {
            val code = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "") ?: ""
            return entries.firstOrNull { it.code == code } ?: SYSTEM
        }

        fun save(context: Context, language: AppLanguage) {
            context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, language.code).apply()
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runCatching {
                    context.getSystemService(LocaleManager::class.java)?.applicationLocales =
                        if (language == SYSTEM) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(language.code)
                }
            }
        }

        /** The language actually in use: the stored choice, else the closest match to the phone's language. */
        fun effective(context: Context): AppLanguage {
            val chosen = stored(context)
            if (chosen != SYSTEM) return chosen
            return fromLocale(context.resources.configuration.locales[0])
        }

        fun fromLocale(locale: Locale): AppLanguage {
            val lang = when (locale.language) {
                "id" -> "in" // Java still reports Indonesian as "in" on older devices
                else -> locale.language
            }
            return entries.firstOrNull { it != SYSTEM && it.code == lang } ?: ENGLISH
        }

        fun locale(context: Context): Locale {
            val chosen = stored(context)
            return if (chosen == SYSTEM) context.resources.configuration.locales[0] else Locale.forLanguageTag(chosen.code)
        }

        /** Wraps a base context so resources follow the in-app choice on every Android version. */
        fun wrap(base: Context): Context {
            val chosen = stored(base)
            if (chosen == SYSTEM) return base
            val locale = Locale.forLanguageTag(chosen.code)
            Locale.setDefault(locale)
            val config = Configuration(base.resources.configuration)
            config.setLocale(locale)
            config.setLayoutDirection(locale)
            return base.createConfigurationContext(config)
        }
    }
}
