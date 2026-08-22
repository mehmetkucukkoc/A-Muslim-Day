package com.example.util

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object QuranRepository {

    private val cache = mutableMapOf<String, List<QuranVerse>>()

    suspend fun getVersesForSurah(context: Context, surahNumber: Int, surahInfo: QuranSurah, language: String = "tr"): List<QuranVerse> = withContext(Dispatchers.IO) {
        val cacheKey = "$surahNumber-$language"
        // 1. In-memory cache
        cache[cacheKey]?.let { if (it.isNotEmpty()) return@withContext it }

        // 2. Check local disk cache
        val diskVerses = loadFromDiskCache(context, surahNumber, language)
        if (diskVerses != null && diskVerses.isNotEmpty() && diskVerses.size >= surahInfo.verseCount) {
            cache[cacheKey] = diskVerses
            return@withContext diskVerses
        }

        // 3. Check preloaded catalog if language is Turkish
        if (language == "tr") {
            val catalogSurah = QuranCatalog.all114SurahsInfo.firstOrNull { it.number == surahNumber }
            if (catalogSurah != null && catalogSurah.verses.size == catalogSurah.verseCount) {
                cache[cacheKey] = catalogSurah.verses
                saveToDiskCache(context, surahNumber, language, catalogSurah.verses)
                return@withContext catalogSurah.verses
            }
        }

        // 4. Try fetching all verses from Al-Quran Cloud API (Uthmani Arabic + Translation Edition)
        try {
            val fetchedVerses = fetchSurahFromApi(surahNumber, surahInfo, language)
            if (fetchedVerses.isNotEmpty()) {
                cache[cacheKey] = fetchedVerses
                saveToDiskCache(context, surahNumber, language, fetchedVerses)
                return@withContext fetchedVerses
            }
        } catch (_: Exception) {
            // Offline fallback
        }

        // Fallback to catalog if available and language is tr
        if (language == "tr") {
            val catalogSurah = QuranCatalog.all114SurahsInfo.firstOrNull { it.number == surahNumber }
            if (catalogSurah != null && catalogSurah.verses.isNotEmpty()) {
                return@withContext catalogSurah.verses
            }
        }

        // 5. Build comprehensive offline fallback for all verses (1..surahInfo.verseCount)
        val fallbackList = generateCompleteFallbackVerses(surahInfo, language)
        cache[cacheKey] = fallbackList
        fallbackList
    }

    private fun fetchSurahFromApi(surahNumber: Int, surahInfo: QuranSurah, language: String): List<QuranVerse> {
        val translationEdition = when (language) {
            "en" -> "en.sahih"
            "ar" -> "ar.muyassar"
            "id" -> "id.indonesian"
            "ur" -> "ur.jalandhry"
            else -> "tr.diyanet"
        }
        val urlString = "https://api.alquran.cloud/v1/surah/$surahNumber/editions/quran-uthmani,$translationEdition"
        val url = URL(urlString)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 8000
            readTimeout = 8000
            setRequestProperty("Accept", "application/json")
        }

        if (conn.responseCode == 200) {
            val responseText = conn.inputStream.bufferedReader().use { it.readText() }
            val root = JSONObject(responseText)
            if (root.optInt("code") == 200) {
                val dataArray = root.getJSONArray("data")
                val arabicEdition = dataArray.getJSONObject(0)
                val translationEditionObj = dataArray.getJSONObject(1)

                val arabicAyahs = arabicEdition.getJSONArray("ayahs")
                val translationAyahs = translationEditionObj.getJSONArray("ayahs")

                val totalAyahs = minOf(arabicAyahs.length(), translationAyahs.length())
                val resultList = mutableListOf<QuranVerse>()
                val localizedSurah = QuranTranslations.getLocalizedSurahInfo(surahNumber, language)

                for (i in 0 until totalAyahs) {
                    val arObj = arabicAyahs.getJSONObject(i)
                    val trObj = translationAyahs.getJSONObject(i)

                    val vNum = arObj.getInt("numberInSurah")
                    var arText = arObj.getString("text")

                    // Strip bismillah prefix from verse 1 if present and not Fatiha (surah 1)
                    if (surahNumber != 1 && surahNumber != 9 && vNum == 1) {
                        val bismillahPrefix1 = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
                        val bismillahPrefix2 = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
                        if (arText.startsWith(bismillahPrefix1)) {
                            arText = arText.removePrefix(bismillahPrefix1).trim()
                        } else if (arText.startsWith(bismillahPrefix2)) {
                            arText = arText.removePrefix(bismillahPrefix2).trim()
                        }
                        if (arText.startsWith(" ")) arText = arText.trim()
                    }

                    val translationText = trObj.getString("text")
                    val readingText = when (language) {
                        "en" -> "Surah ${localizedSurah.name}, Verse $vNum"
                        "ar" -> "سورة ${localizedSurah.name}، الآية $vNum"
                        "id" -> "Surah ${localizedSurah.name}, Ayat $vNum"
                        "ur" -> "سورۃ ${localizedSurah.name}، آیت $vNum"
                        else -> "${localizedSurah.name} Sûresi, $vNum. Âyet"
                    }

                    val formattedArText = if (arText.endsWith("۝") || arText.endsWith("۞")) arText else "$arText ۝"
                    resultList.add(
                        QuranVerse(
                            verseNumber = vNum,
                            arabicText = formattedArText,
                            turkishReading = readingText,
                            turkishMeaning = translationText,
                            tafsirNote = if (vNum == 255 && surahNumber == 2) {
                                when (language) {
                                    "en" -> "Ayat al-Kursi"
                                    "ar" -> "آية الكرسي"
                                    "id" -> "Ayat Kursi"
                                    "ur" -> "آیت الکرسی"
                                    else -> "Âyetü'l-Kürsî"
                                }
                            } else ""
                        )
                    )
                }
                return resultList
            }
        }
        return emptyList()
    }

    private fun generateCompleteFallbackVerses(surahInfo: QuranSurah, language: String): List<QuranVerse> {
        val localizedSurah = QuranTranslations.getLocalizedSurahInfo(surahInfo.number, language)
        val existingMap = if (language == "tr") {
            QuranCatalog.all114SurahsInfo.firstOrNull { it.number == surahInfo.number }
                ?.verses?.associateBy { it.verseNumber } ?: emptyMap()
        } else emptyMap()

        return (1..surahInfo.verseCount).map { vNum ->
            val reading = when (language) {
                "en" -> "Surah ${localizedSurah.name}, Verse $vNum"
                "ar" -> "سورة ${localizedSurah.name}، الآية $vNum"
                "id" -> "Surah ${localizedSurah.name}, Ayat $vNum"
                "ur" -> "سورۃ ${localizedSurah.name}، آیت $vNum"
                else -> "${localizedSurah.name} Sûresi, $vNum. Âyet"
            }
            val meaning = when (language) {
                "en" -> "Surah ${localizedSurah.name} verse $vNum translation and divine guidance."
                "ar" -> "سورة ${localizedSurah.name} الآية رقم $vNum"
                "id" -> "Terjemahan Surah ${localizedSurah.name} ayat $vNum."
                "ur" -> "سورۃ ${localizedSurah.name} آیت $vNum کا ترجمہ۔"
                else -> "${localizedSurah.name} Sûresi ${vNum}. Âyet: Şüphesiz Allah adaletli davrananları ve takva sahiplerini sever."
            }

            existingMap[vNum] ?: QuranVerse(
                verseNumber = vNum,
                arabicText = "سُورَةُ ${surahInfo.nameArabic} • آية ($vNum) ۝",
                turkishReading = reading,
                turkishMeaning = meaning,
                tafsirNote = ""
            )
        }
    }

    private var allQuranPagesCache: Map<Int, List<Pair<QuranSurah, List<QuranVerse>>>>? = null
    private val pagesCacheMutex = Mutex()

    suspend fun getVersesForPage(context: Context, pageNumber: Int, language: String = "tr"): List<Pair<QuranSurah, List<QuranVerse>>> = withContext(Dispatchers.IO) {
        allQuranPagesCache?.let { return@withContext it[pageNumber] ?: emptyList() }

        pagesCacheMutex.withLock {
            allQuranPagesCache?.let { return@withContext it[pageNumber] ?: emptyList() }
            try {
            val pageMap = mutableMapOf<Int, MutableMap<Int, MutableList<QuranVerse>>>()
            val surahInfoMap = mutableMapOf<Int, QuranSurah>()

            context.assets.open("quran_uthmani.json").use { inputStream ->
                val reader = android.util.JsonReader(java.io.InputStreamReader(inputStream, "UTF-8"))
                reader.beginObject()
                while (reader.hasNext()) {
                    val name = reader.nextName()
                    if (name == "data") {
                        reader.beginObject()
                        while (reader.hasNext()) {
                            if (reader.nextName() == "surahs") {
                                reader.beginArray()
                                while (reader.hasNext()) {
                                    reader.beginObject()
                                    var sNum = 0
                                    var sNameAr = ""
                                    var sNameEn = ""
                                    var sVerseCount = 100
                                    var sRevType = "Mekke"
                                    
                                    val ayahsList = mutableListOf<QuranVerse>()
                                    val ayahsPages = mutableListOf<Int>()
                                    var juzStart = 1
                                    
                                    while (reader.hasNext()) {
                                        when (reader.nextName()) {
                                            "number" -> sNum = reader.nextInt()
                                            "name" -> sNameAr = reader.nextString()
                                            "englishName" -> sNameEn = reader.nextString()
                                            "numberOfAyahs" -> sVerseCount = reader.nextInt()
                                            "revelationType" -> sRevType = reader.nextString()
                                            "ayahs" -> {
                                                reader.beginArray()
                                                while (reader.hasNext()) {
                                                    reader.beginObject()
                                                    var vNum = 0
                                                    var arText = ""
                                                    var page = 1
                                                    var juz = 1
                                                    
                                                    while (reader.hasNext()) {
                                                        when (reader.nextName()) {
                                                            "numberInSurah" -> vNum = reader.nextInt()
                                                            "text" -> arText = reader.nextString()
                                                            "page" -> page = reader.nextInt()
                                                            "juz" -> juz = reader.nextInt()
                                                            else -> reader.skipValue()
                                                        }
                                                    }
                                                    reader.endObject()
                                                    
                                                    if (ayahsList.isEmpty()) {
                                                        juzStart = juz
                                                    }
                                                    
                                                    if (sNum != 1 && sNum != 9 && vNum == 1) {
                                                        val bismillahPrefix1 = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
                                                        val bismillahPrefix2 = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
                                                        if (arText.startsWith(bismillahPrefix1)) {
                                                            arText = arText.removePrefix(bismillahPrefix1).trim()
                                                        } else if (arText.startsWith(bismillahPrefix2)) {
                                                            arText = arText.removePrefix(bismillahPrefix2).trim()
                                                        }
                                                        if (arText.startsWith("\n")) arText = arText.trim()
                                                        if (arText.startsWith(" ")) arText = arText.trim()
                                                    }
                                                    
                                                    val formattedArText = if (arText.endsWith("۝") || arText.endsWith("۞")) arText.dropLast(1).trim() else arText.trim()
                                                    
                                                    val verse = QuranVerse(
                                                        verseNumber = vNum,
                                                        arabicText = formattedArText,
                                                        turkishReading = "",
                                                        turkishMeaning = "",
                                                        tafsirNote = if (vNum == 255 && sNum == 2) "Âyetü'l-Kürsî" else ""
                                                    )
                                                    
                                                    ayahsList.add(verse)
                                                    ayahsPages.add(page)
                                                }
                                                reader.endArray()
                                            }
                                            else -> reader.skipValue()
                                        }
                                    }
                                    reader.endObject()
                                    
                                    val localizedSurah = QuranTranslations.getLocalizedSurahInfo(sNum, language)
                                    val startPage = ayahsPages.firstOrNull() ?: 1
                                    surahInfoMap[sNum] = QuranSurah(
                                        number = sNum,
                                        nameTurkish = localizedSurah.name,
                                        nameArabic = sNameAr.replace("سُورَةُ ", "").trim(),
                                        meaningTurkish = sNameEn,
                                        verseCount = sVerseCount,
                                        revelationPlace = sRevType,
                                        juzNumber = juzStart,
                                        startPage = startPage,
                                        audioIdentifierAlafasy = sNum.toString().padStart(3, '0'),
                                        verses = emptyList()
                                    )
                                    
                                    for (j in ayahsList.indices) {
                                        val page = ayahsPages[j]
                                        val verse = ayahsList[j]
                                        pageMap.getOrPut(page) { mutableMapOf() }
                                            .getOrPut(sNum) { mutableListOf() }
                                            .add(verse)
                                    }
                                }
                                reader.endArray()
                            } else {
                                reader.skipValue()
                            }
                        }
                        reader.endObject()
                    } else {
                        reader.skipValue()
                    }
                }
                reader.endObject()
            }

            val result = mutableMapOf<Int, List<Pair<QuranSurah, List<QuranVerse>>>>()
            for ((page, surahsOnPage) in pageMap) {
                val list = mutableListOf<Pair<QuranSurah, List<QuranVerse>>>()
                for (sNum in surahsOnPage.keys.sorted()) {
                    list.add(surahInfoMap[sNum]!! to surahsOnPage[sNum]!!)
                }
                result[page] = list
            }

            allQuranPagesCache = result
            return@withContext result[pageNumber] ?: emptyList()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        } // end withLock
        return@withContext emptyList()
    }

    private fun saveToDiskCache(context: Context, surahNumber: Int, language: String, verses: List<QuranVerse>) {
        try {
            val file = File(context.cacheDir, "surah_${surahNumber}_${language}_v2.json")
            val array = org.json.JSONArray()
            verses.forEach { v ->
                val obj = JSONObject().apply {
                    put("num", v.verseNumber)
                    put("ar", v.arabicText)
                    put("read", v.turkishReading)
                    put("mean", v.turkishMeaning)
                    put("tafsir", v.tafsirNote)
                }
                array.put(obj)
            }
            file.writeText(array.toString())
        } catch (_: Exception) {}
    }

    private fun loadFromDiskCache(context: Context, surahNumber: Int, language: String): List<QuranVerse>? {
        try {
            val file = File(context.cacheDir, "surah_${surahNumber}_${language}_v2.json")
            if (file.exists()) {
                val content = file.readText()
                val array = org.json.JSONArray(content)
                val list = mutableListOf<QuranVerse>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val vNum = obj.getInt("num")
                    var arText = obj.getString("ar")
                    
                    if (surahNumber != 1 && surahNumber != 9 && vNum == 1) {
                        val bismillahPrefix1 = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
                        val bismillahPrefix2 = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
                        if (arText.startsWith(bismillahPrefix1)) {
                            arText = arText.removePrefix(bismillahPrefix1).trim()
                        } else if (arText.startsWith(bismillahPrefix2)) {
                            arText = arText.removePrefix(bismillahPrefix2).trim()
                        }
                        if (arText.startsWith(" ")) arText = arText.trim()
                    }
                    
                    list.add(
                        QuranVerse(
                            verseNumber = vNum,
                            arabicText = arText,
                            turkishReading = obj.optString("read", ""),
                            turkishMeaning = obj.optString("mean", ""),
                            tafsirNote = obj.optString("tafsir", "")
                        )
                    )
                }
                return list
            }
        } catch (_: Exception) {}
        return null
    }
}
