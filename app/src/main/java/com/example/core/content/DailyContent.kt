package com.example.core.content

import android.content.Context
import android.util.Log
import com.example.core.hijri.HijriDate
import com.example.core.i18n.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.time.DayOfWeek
import java.time.LocalDate

/** A verse reference, for example 2:255. */
data class VerseRef(val surah: Int, val ayah: Int) {
    val key: String get() = "$surah:$ayah"
    override fun toString(): String = key

    companion object {
        fun parse(s: String): VerseRef = s.split(':').let { VerseRef(it[0].toInt(), it[1].toInt()) }
    }
}

/** A hadith reference in Sahih al-Bukhari (standard Fath al-Bari numbering, as on sunnah.com). */
data class HadithRef(val number: Int) {
    val collection: String get() = "bukhari"
}

data class Verse(
    val ref: VerseRef,
    val surahName: String,
    val arabic: String,
    /** Null until a translation is available for the app language (Arabic needs none). */
    val translation: String?,
    /** Who translated it, e.g. "Saheeh International" or "Diyanet İşleri". */
    val translator: String?
)

data class Hadith(
    val ref: HadithRef,
    val arabic: String?,
    val translation: String?,
    /** True when [translation] is English because the app language has no edition. */
    val englishFallback: Boolean
)

/**
 * The verse and the hadith of the day.
 *
 * Every item is a real reference picked by hand and shown with that reference. The Arabic verse text
 * and its Turkish translation ship with the app; other translations come from api.alquran.cloud and
 * hadith texts from the hadith-api dataset on jsDelivr (fawazahmed0/hadith-api), and are cached so a
 * day already seen still shows offline.
 */
object DailyContent {

    // ---- Curated lists ----

    val GENERAL_VERSES = listOf(
        "2:152", "2:153", "2:186", "2:255", "2:286", "3:8", "3:139", "3:190", "3:200", "7:56",
        "11:114", "13:28", "14:7", "16:97", "17:23", "20:114", "21:87", "25:63", "29:45", "29:69",
        "31:17", "33:41", "33:56", "39:53", "40:60", "49:10", "49:13", "51:56", "57:4", "59:18",
        "65:3", "94:6", "103:3", "2:45"
    ).map(VerseRef::parse)
    val RAMADAN_VERSES = listOf("2:183", "2:185", "97:1", "97:3", "2:186").map(VerseRef::parse)
    val FRIDAY_VERSES = listOf("62:9", "62:10", "18:10", "33:56").map(VerseRef::parse)
    val DHUL_HIJJAH_VERSES = listOf("22:27", "2:197", "22:37", "2:203").map(VerseRef::parse)
    val SACRED_MONTH_VERSES = listOf("9:36", "3:133", "39:53", "2:186").map(VerseRef::parse)

    /** Each number was checked against the dataset: the text matches the theme it was picked for. */
    val GENERAL_HADITH = listOf(
        1, 8, 10, 13, 5027, 6018, 6116, 6114, 6464, 6412, 6416, 2989, 6405, 7563, 645, 6011,
        6021, 6094, 7405, 3559, 2442, 6064, 6307, 5986, 2320, 1417, 6026
    ).map(::HadithRef)
    val RAMADAN_HADITH = listOf(1901, 1904, 1923, 2017).map(::HadithRef)

    fun verseRefFor(date: LocalDate, hijri: HijriDate): VerseRef {
        val day = date.toEpochDay()
        val list = when {
            hijri.month == 9 -> RAMADAN_VERSES
            hijri.month == 12 && hijri.day <= 13 -> DHUL_HIJJAH_VERSES
            date.dayOfWeek == DayOfWeek.FRIDAY -> FRIDAY_VERSES
            (hijri.month == 1 || hijri.month == 7) && day % 3 == 0L -> SACRED_MONTH_VERSES
            else -> GENERAL_VERSES
        }
        return list[Math.floorMod(day, list.size.toLong()).toInt()]
    }

    fun hadithRefFor(date: LocalDate, hijri: HijriDate): HadithRef {
        val day = date.toEpochDay()
        val list = if (hijri.month == 9 && day % 2 == 0L) RAMADAN_HADITH else GENERAL_HADITH
        return list[Math.floorMod(day, list.size.toLong()).toInt()]
    }

    // ---- Texts ----

    /** What can be shown right now, without the network. */
    fun cachedVerse(context: Context, ref: VerseRef, language: AppLanguage): Verse {
        val arabic = QuranSnippets.arabic[ref.key] ?: ""
        val name = QuranSnippets.surahNames[ref.surah] ?: ref.surah.toString()
        return when {
            language == AppLanguage.ARABIC -> Verse(ref, name, arabic, null, null)
            language == AppLanguage.TURKISH -> Verse(ref, name, arabic, QuranSnippets.turkish[ref.key], "Diyanet İşleri")
            else -> {
                val edition = language.quranEdition ?: AppLanguage.ENGLISH.quranEdition!!
                val cache = prefs(context)
                Verse(ref, name, arabic, cache.getString("q:$edition:${ref.key}", null), cache.getString("qn:$edition", null))
            }
        }
    }

    suspend fun verse(context: Context, ref: VerseRef, language: AppLanguage): Verse {
        val cached = cachedVerse(context, ref, language)
        if (cached.translation != null || language == AppLanguage.ARABIC) return cached
        fetchVerse(context, ref, language.quranEdition ?: AppLanguage.ENGLISH.quranEdition!!)
        return cachedVerse(context, ref, language)
    }

    fun cachedHadith(context: Context, ref: HadithRef, language: AppLanguage): Hadith {
        val cache = prefs(context)
        val lang = language.hadithLang
        val arabic = cache.getString(hKey("ara", ref), null)
        val text = when (language) {
            AppLanguage.ARABIC -> null
            else -> lang?.let { cache.getString(hKey(it, ref), null) } ?: cache.getString(hKey("eng", ref), null)
        }
        val fallback = language != AppLanguage.ARABIC && language != AppLanguage.ENGLISH &&
            (lang == null || cache.getString(hKey(lang, ref), null) == null)
        return Hadith(ref, arabic, text, fallback && text != null)
    }

    suspend fun hadith(context: Context, ref: HadithRef, language: AppLanguage): Hadith {
        val wanted = buildList {
            add("ara")
            if (language != AppLanguage.ARABIC) {
                language.hadithLang?.let { add(it) }
                add("eng")
            }
        }.distinct()
        val cache = prefs(context)
        for (lang in wanted) {
            if (cache.getString(hKey(lang, ref), null) == null) fetchHadith(context, ref, lang)
            // English is only needed when the app language has no edition or its fetch failed.
            if (lang != "ara" && cache.getString(hKey(lang, ref), null) != null) break
        }
        return cachedHadith(context, ref, language)
    }

    /** Loads the next days in the background so the cards also work offline. */
    suspend fun prefetch(context: Context, from: LocalDate, hijriOf: (LocalDate) -> HijriDate, language: AppLanguage, days: Int = 7) {
        for (i in 0 until days) {
            val d = from.plusDays(i.toLong())
            val h = hijriOf(d)
            runCatching { verse(context, verseRefFor(d, h), language) }
            runCatching { hadith(context, hadithRefFor(d, h), language) }
        }
    }

    // ---- Network ----

    private suspend fun fetchVerse(context: Context, ref: VerseRef, edition: String) = withContext(Dispatchers.IO) {
        runCatching {
            val json = JSONObject(get("https://api.alquran.cloud/v1/ayah/${ref.key}/$edition"))
            val data = json.getJSONObject("data")
            val text = data.getString("text").trim()
            val translator = data.optJSONObject("edition")?.optString("englishName")
            prefs(context).edit()
                .putString("q:$edition:${ref.key}", text)
                .apply { if (!translator.isNullOrBlank()) putString("qn:$edition", translator) }
                .apply()
        }.onFailure { Log.w("DailyContent", "Verse ${ref.key} ($edition): ${it.message}") }
    }

    private suspend fun fetchHadith(context: Context, ref: HadithRef, lang: String) = withContext(Dispatchers.IO) {
        runCatching {
            val url = "https://cdn.jsdelivr.net/gh/fawazahmed0/hadith-api@1/editions/$lang-${ref.collection}/${ref.number}.json"
            val json = JSONObject(get(url))
            val text = json.getJSONArray("hadiths").getJSONObject(0).getString("text").trim()
            if (text.isNotBlank()) prefs(context).edit().putString(hKey(lang, ref), text).apply()
        }.onFailure { Log.w("DailyContent", "Hadith ${ref.number} ($lang): ${it.message}") }
    }

    private fun get(url: String): String {
        val conn = URL(url).openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        conn.setRequestProperty("Accept", "application/json")
        return try {
            if (conn.responseCode !in 200..299) error("HTTP ${conn.responseCode}")
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }

    private fun hKey(lang: String, ref: HadithRef) = "h:$lang:${ref.collection}:${ref.number}"

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences("core_content", Context.MODE_PRIVATE)
}
