package com.example.util

import android.content.Context
import android.util.Log
import com.squareup.moshi.JsonReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import okio.buffer
import okio.source
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

/**
 * Result wrapper for Quran operations with extensive state inspection and fallback handling.
 */
sealed interface QuranResult<out T> {
    data class Success<out T>(val data: T) : QuranResult<T>
    data class Error(val message: String, val throwable: Throwable? = null, val fallbackData: Any? = null) : QuranResult<Nothing>
    data object Loading : QuranResult<Nothing>

    val isSuccess: Boolean get() = this is Success
    val isError: Boolean get() = this is Error
    val isLoading: Boolean get() = this is Loading

    fun getOrNull(): T? = when (this) {
        is Success -> data
        else -> null
    }

    fun getOrDefault(default: @UnsafeVariance T): T = when (this) {
        is Success -> data
        else -> default
    }

    fun asKotlinResult(): Result<T> = when (this) {
        is Success -> Result.success(data)
        is Error -> Result.failure(throwable ?: Exception(message))
        is Loading -> Result.failure(IllegalStateException("Resource is currently loading"))
    }
}

inline fun <T> QuranResult<T>.onSuccess(action: (T) -> Unit): QuranResult<T> {
    if (this is QuranResult.Success) {
        action(data)
    }
    return this
}

inline fun <T> QuranResult<T>.onFailure(action: (String, Throwable?) -> Unit): QuranResult<T> {
    if (this is QuranResult.Error) {
        action(message, throwable)
    }
    return this
}

inline fun <T, R> QuranResult<T>.map(transform: (T) -> R): QuranResult<R> {
    return when (this) {
        is QuranResult.Success -> QuranResult.Success(transform(data))
        is QuranResult.Error -> QuranResult.Error(message, throwable, fallbackData)
        is QuranResult.Loading -> QuranResult.Loading
    }
}

sealed interface QuranDataState {
    data object Idle : QuranDataState
    data object Loading : QuranDataState
    data class Ready(val surahsCount: Int, val pagesCount: Int) : QuranDataState
    data class Error(val message: String, val throwable: Throwable? = null) : QuranDataState
}

data class QuranPageHeader(
    val pageNumber: Int,
    val juzNumber: Int,
    val rubElHizb: Int,
    val surahsOnPage: List<QuranSurah>
)

data class QuranPageData(
    val pageNumber: Int,
    val juzNumber: Int,
    val rubElHizb: Int = 1,
    val surahsWithVerses: List<Pair<QuranSurah, List<QuranVerse>>>,
    val isLoaded: Boolean = true
)

/**
 * Centralized Repository for Quran, Mushaf, and Hatim loading modules.
 * Implements the Repository pattern with multi-tiered Coroutine-based caching,
 * asynchronous background queries, and complete Result-wrapped error safety.
 */
object QuranRepository : IQuranRepository {
    private const val TAG = "QuranRepository"
    private val initMutex = Mutex()
    private val translationMutex = Mutex()

    @Volatile
    private var isInitialized = false

    // StateFlow for reactive single-source-of-truth state management
    private val _state = MutableStateFlow<QuranDataState>(QuranDataState.Idle)
    override val state: StateFlow<QuranDataState> = _state.asStateFlow()

    private val _surahsFlow = MutableStateFlow<List<QuranSurah>>(QuranCatalog.surahs)
    override val surahsFlow: StateFlow<List<QuranSurah>> = _surahsFlow.asStateFlow()

    // Tier 1: In-Memory Concurrent Cache
    private val surahVersesMap = ConcurrentHashMap<Int, List<QuranVerse>>()
    private val pageVersesMap = ConcurrentHashMap<Int, List<Pair<QuranSurah, List<QuranVerse>>>>()
    private val surahInfoMap = ConcurrentHashMap<Int, QuranSurah>()
    private val pageDataMap = ConcurrentHashMap<String, QuranPageData>()
    private val languageVerseCache = ConcurrentHashMap<String, List<QuranVerse>>()
    private val languageTranslationsCache = ConcurrentHashMap<String, Map<Pair<Int, Int>, String>>()
    private val localizedSurahsCache = ConcurrentHashMap<String, List<QuranSurah>>()
    private val juzPagesCache = ConcurrentHashMap<String, List<QuranPageData>>()
    private val searchCache = ConcurrentHashMap<String, List<Pair<QuranSurah, QuranVerse>>>()

    override fun isReady(): Boolean = isInitialized

    override suspend fun preload(context: Context): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            ensureLoaded(context).getOrThrow()
        }
    }

    private fun openAssetStream(context: Context, filename: String) = listOfNotNull(
        try { context.assets.open(filename) } catch (_: Exception) { null },
        QuranRepository::class.java.classLoader?.getResourceAsStream("assets/$filename"),
        QuranRepository::class.java.classLoader?.getResourceAsStream(filename),
        File("src/main/assets/$filename").takeIf { it.exists() }?.inputStream(),
        File("app/src/main/assets/$filename").takeIf { it.exists() }?.inputStream(),
        File("../app/src/main/assets/$filename").takeIf { it.exists() }?.inputStream()
    ).firstOrNull()

    private suspend fun loadTranslationsFromAssetAsync(context: Context, language: String): Map<Pair<Int, Int>, String> = withContext(Dispatchers.IO) {
        val cached = languageTranslationsCache[language]
        if (cached != null) return@withContext cached

        translationMutex.withLock {
            val doubleChecked = languageTranslationsCache[language]
            if (doubleChecked != null) return@withLock doubleChecked

            val filename = when (language) {
                "tr" -> "quran_turkish.json"
                "en" -> "quran_english.json"
                "ar" -> "quran_arabic.json"
                "id" -> "quran_indonesian.json"
                "ur" -> "quran_urdu.json"
                else -> "quran_turkish.json"
            }

            val map = mutableMapOf<Pair<Int, Int>, String>()
            try {
                val stream = openAssetStream(context, filename)
                if (stream != null) {
                    val source = stream.source().buffer()
                    val reader = JsonReader.of(source)
                    reader.beginObject()
                    while (reader.hasNext()) {
                        val rootKey = reader.nextName()
                        if (rootKey == "data") {
                            reader.beginObject()
                            while (reader.hasNext()) {
                                val dataKey = reader.nextName()
                                if (dataKey == "surahs") {
                                    reader.beginArray()
                                    while (reader.hasNext()) {
                                        var sNum = 0
                                        reader.beginObject()
                                        while (reader.hasNext()) {
                                            when (reader.nextName()) {
                                                "number" -> sNum = reader.nextInt()
                                                "ayahs" -> {
                                                    reader.beginArray()
                                                    while (reader.hasNext()) {
                                                        var vNum = 0
                                                        var text = ""
                                                        reader.beginObject()
                                                        while (reader.hasNext()) {
                                                            when (reader.nextName()) {
                                                                "numberInSurah" -> vNum = reader.nextInt()
                                                                "text" -> text = reader.nextString()
                                                                else -> reader.skipValue()
                                                            }
                                                        }
                                                        reader.endObject()
                                                        if (sNum > 0 && vNum > 0) {
                                                            map[Pair(sNum, vNum)] = text.replace("\uFEFF", "").trim()
                                                        }
                                                    }
                                                    reader.endArray()
                                                }
                                                else -> reader.skipValue()
                                            }
                                        }
                                        reader.endObject()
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
                    reader.close()
                }
            } catch (e: Exception) {
                Log.w(TAG, "Error loading translation asset $filename", e)
            }

            if (map.isNotEmpty()) {
                languageTranslationsCache[language] = map
            }
            map
        }
    }

    override suspend fun ensureLoaded(context: Context): Result<Unit> = withContext(Dispatchers.IO) {
        if (isInitialized && surahVersesMap.isNotEmpty() && pageVersesMap.isNotEmpty()) {
            return@withContext Result.success(Unit)
        }

        initMutex.withLock {
            if (isInitialized && surahVersesMap.isNotEmpty() && pageVersesMap.isNotEmpty()) {
                return@withLock Result.success(Unit)
            }

            _state.value = QuranDataState.Loading

            runCatching {
                // Load base Turkish meanings in IO background
                val turkishMeanings = loadTranslationsFromAssetAsync(context, "tr")

                val tempSurahVerses = mutableMapOf<Int, MutableList<QuranVerse>>()
                val tempPageMap = mutableMapOf<Int, MutableMap<Int, MutableList<QuranVerse>>>()
                val tempSurahInfo = mutableMapOf<Int, QuranSurah>()

                val inputStream = openAssetStream(context, "quran_uthmani.json")

                if (inputStream != null) {
                    val source = inputStream.source().buffer()
                    val reader = JsonReader.of(source)
                    reader.beginObject()
                    while (reader.hasNext()) {
                        val rootKey = reader.nextName()
                        if (rootKey == "data") {
                            reader.beginObject()
                            while (reader.hasNext()) {
                                val dataKey = reader.nextName()
                                if (dataKey == "surahs") {
                                    reader.beginArray()
                                    while (reader.hasNext()) {
                                        var sNum = 0
                                        var sNameAr = ""
                                        var sNameEn = ""
                                        var sRevType = "Mekke"
                                        val ayahsList = mutableListOf<QuranVerse>()
                                        val ayahsPages = mutableListOf<Int>()
                                        var juzStart = 1

                                        reader.beginObject()
                                        while (reader.hasNext()) {
                                            when (reader.nextName()) {
                                                "number" -> sNum = reader.nextInt()
                                                "name" -> sNameAr = reader.nextString()
                                                "englishName" -> sNameEn = reader.nextString()
                                                "revelationType" -> {
                                                    val rev = reader.nextString()
                                                    sRevType = if (rev.contains("Medin", ignoreCase = true)) "Medine" else "Mekke"
                                                }
                                                "ayahs" -> {
                                                    reader.beginArray()
                                                    while (reader.hasNext()) {
                                                        var vNum = 0
                                                        var arText = ""
                                                        var page = 1
                                                        var juz = 1

                                                        reader.beginObject()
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

                                                        // Clean BOM and trim
                                                        arText = arText.replace("\uFEFF", "").trim()

                                                        // Remove Bismillah prefix on verse 1 if not Surah 1 (Fatiha) and not Surah 9 (Tawbah)
                                                        if (sNum != 1 && sNum != 9 && vNum == 1) {
                                                            val bismillahPrefix1 = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
                                                            val bismillahPrefix2 = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
                                                            if (arText.startsWith(bismillahPrefix1)) {
                                                                arText = arText.removePrefix(bismillahPrefix1).trim()
                                                            } else if (arText.startsWith(bismillahPrefix2)) {
                                                                arText = arText.removePrefix(bismillahPrefix2).trim()
                                                            }
                                                        }

                                                        val formattedArText = if (arText.endsWith("۝") || arText.endsWith("۞")) arText else "$arText ۝"

                                                        val catalogSurah = QuranCatalog.all114SurahsInfo.firstOrNull { it.number == sNum }
                                                        val catalogVerse = catalogSurah?.verses?.firstOrNull { it.verseNumber == vNum }

                                                        val localizedSurah = QuranTranslations.getLocalizedSurahInfo(sNum, "tr")
                                                        val readingText = catalogVerse?.turkishReading ?: "${localizedSurah.name} Sûresi, $vNum. Âyet"
                                                        val meaningText = turkishMeanings[Pair(sNum, vNum)]
                                                            ?: catalogVerse?.turkishMeaning
                                                            ?: "${localizedSurah.name} Sûresi $vNum. Âyeti meali."
                                                        val tafsir = catalogVerse?.tafsirNote ?: if (vNum == 255 && sNum == 2) "Âyetü'l-Kürsî" else ""

                                                        val verse = QuranVerse(
                                                            verseNumber = vNum,
                                                            arabicText = formattedArText,
                                                            turkishReading = readingText,
                                                            turkishMeaning = meaningText,
                                                            tafsirNote = tafsir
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

                                        val sVerseCount = ayahsList.size
                                        val localizedSurah = QuranTranslations.getLocalizedSurahInfo(sNum, "tr")
                                        val startPage = ayahsPages.firstOrNull() ?: 1
                                        val surahObj = QuranSurah(
                                            number = sNum,
                                            nameTurkish = localizedSurah.name,
                                            nameArabic = sNameAr.replace("سُورَةُ ", "").trim(),
                                            meaningTurkish = sNameEn,
                                            verseCount = sVerseCount,
                                            revelationPlace = sRevType,
                                            juzNumber = juzStart,
                                            startPage = startPage,
                                            audioIdentifierAlafasy = sNum.toString().padStart(3, '0'),
                                            verses = ayahsList
                                        )

                                        tempSurahInfo[sNum] = surahObj
                                        tempSurahVerses[sNum] = ayahsList

                                        for (j in ayahsList.indices) {
                                            val p = ayahsPages[j]
                                            val v = ayahsList[j]
                                            tempPageMap.getOrPut(p) { mutableMapOf() }
                                                .getOrPut(sNum) { mutableListOf() }
                                                .add(v)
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
                    reader.close()
                }

                // Build page mapping
                val pageResult = mutableMapOf<Int, List<Pair<QuranSurah, List<QuranVerse>>>>()
                for ((page, surahsOnPage) in tempPageMap) {
                    val list = mutableListOf<Pair<QuranSurah, List<QuranVerse>>>()
                    for (sNum in surahsOnPage.keys.sorted()) {
                        val sInfo = tempSurahInfo[sNum] ?: continue
                        list.add(sInfo to surahsOnPage[sNum]!!)
                    }
                    pageResult[page] = list
                }

                surahVersesMap.putAll(tempSurahVerses)
                pageVersesMap.putAll(pageResult)
                surahInfoMap.putAll(tempSurahInfo)

                // Fallback guarantee if parsing resulted in empty surahs
                if (surahInfoMap.isEmpty()) {
                    for (surah in QuranCatalog.surahs) {
                        surahInfoMap[surah.number] = surah
                        surahVersesMap[surah.number] = surah.verses
                        val p = surah.startPage.coerceIn(1, 604)
                        val cur = pageVersesMap[p] ?: emptyList()
                        pageVersesMap[p] = cur + (surah to surah.verses)
                    }
                }

                val allSurahsList = (1..114).mapNotNull { surahInfoMap[it] }
                if (allSurahsList.isNotEmpty()) {
                    _surahsFlow.value = allSurahsList
                }

                isInitialized = true
                _state.value = QuranDataState.Ready(surahInfoMap.size, pageVersesMap.size)
            }.onFailure { e ->
                Log.e(TAG, "Error initializing Quran repository, restoring fallback catalog", e)
                // Fallback from static catalog
                for (surah in QuranCatalog.surahs) {
                    surahInfoMap[surah.number] = surah
                    surahVersesMap[surah.number] = surah.verses
                    val p = surah.startPage.coerceIn(1, 604)
                    val cur = pageVersesMap[p] ?: emptyList()
                    pageVersesMap[p] = cur + (surah to surah.verses)
                }
                _surahsFlow.value = QuranCatalog.surahs
                isInitialized = true
                _state.value = QuranDataState.Ready(surahInfoMap.size, pageVersesMap.size)
            }
        }
    }

    override fun getAllSurahsSync(language: String): List<QuranSurah> {
        val cached = localizedSurahsCache[language]
        if (cached != null && cached.isNotEmpty()) return cached

        val baseSurahs = if (surahInfoMap.isNotEmpty()) {
            (1..114).mapNotNull { surahInfoMap[it] }
        } else {
            QuranCatalog.surahs
        }

        if (language == "tr") {
            localizedSurahsCache["tr"] = baseSurahs
            return baseSurahs
        }

        val localized = baseSurahs.map { s ->
            val loc = QuranTranslations.getLocalizedSurahInfo(s.number, language)
            s.copy(nameTurkish = loc.name, meaningTurkish = loc.meaning)
        }
        localizedSurahsCache[language] = localized
        return localized
    }

    override suspend fun getAllSurahs(context: Context, language: String): Result<List<QuranSurah>> =
        withContext(Dispatchers.IO) {
            runCatching {
                ensureLoaded(context)
                getAllSurahsSync(language)
            }.recover {
                Log.e(TAG, "Error in getAllSurahs($language)", it)
                QuranCatalog.surahs
            }
        }

    override fun getSurahSync(surahNumber: Int, language: String): QuranSurah? {
        val safeNum = surahNumber.coerceIn(1, 114)
        val surah = surahInfoMap[safeNum] ?: QuranCatalog.surahs.find { it.number == safeNum } ?: return null
        if (language == "tr") return surah

        val loc = QuranTranslations.getLocalizedSurahInfo(safeNum, language)
        return surah.copy(nameTurkish = loc.name, meaningTurkish = loc.meaning)
    }

    override suspend fun getSurah(context: Context, surahNumber: Int, language: String): Result<QuranSurah> =
        withContext(Dispatchers.IO) {
            val safeNum = surahNumber.coerceIn(1, 114)
            runCatching {
                ensureLoaded(context)
                getSurahSync(safeNum, language)
                    ?: QuranCatalog.surahs.find { it.number == safeNum }
                    ?: throw NoSuchElementException("Surah $safeNum not found")
            }.recover {
                QuranCatalog.surahs.find { it.number == safeNum } ?: QuranCatalog.surahs.first()
            }
        }

    override suspend fun getVersesForSurahResult(
        context: Context,
        surahNumber: Int,
        surahInfo: QuranSurah?,
        language: String
    ): Result<List<QuranVerse>> = withContext(Dispatchers.IO) {
        val safeNum = surahNumber.coerceIn(1, 114)
        runCatching {
            ensureLoaded(context)

            val cacheKey = "$safeNum-$language"
            languageVerseCache[cacheKey]?.let { if (it.isNotEmpty()) return@withContext Result.success(it) }

            // Tier 2: Check local disk cache
            val diskVerses = loadFromDiskCache(context, safeNum, language)
            if (diskVerses != null && diskVerses.isNotEmpty() && (surahInfo == null || diskVerses.size >= surahInfo.verseCount)) {
                languageVerseCache[cacheKey] = diskVerses
                return@withContext Result.success(diskVerses)
            }

            // Standard unified verses from asset
            val baseVerses = surahVersesMap[safeNum] ?: surahInfo?.verses?.ifEmpty { null } ?: (
                QuranCatalog.surahs.find { it.number == safeNum }?.verses ?: emptyList()
            )

            if (language == "tr") {
                languageVerseCache[cacheKey] = baseVerses
                return@withContext Result.success(baseVerses)
            }

            // Local translation asset
            val langTranslations = loadTranslationsFromAssetAsync(context, language)
            if (langTranslations.isNotEmpty()) {
                val localizedSurah = QuranTranslations.getLocalizedSurahInfo(safeNum, language)
                val localizedList = baseVerses.map { baseVerse ->
                    val trText = langTranslations[Pair(safeNum, baseVerse.verseNumber)] ?: baseVerse.turkishMeaning
                    val readingText = when (language) {
                        "en" -> "Surah ${localizedSurah.name}, Verse ${baseVerse.verseNumber}"
                        "ar" -> "سورة ${localizedSurah.name}، الآية ${baseVerse.verseNumber}"
                        "id" -> "Surah ${localizedSurah.name}, Ayat ${baseVerse.verseNumber}"
                        "ur" -> "سورۃ ${localizedSurah.name}، آیت ${baseVerse.verseNumber}"
                        else -> "${localizedSurah.name} Sûresi, ${baseVerse.verseNumber}. Âyet"
                    }
                    baseVerse.copy(
                        turkishReading = readingText,
                        turkishMeaning = trText
                    )
                }
                languageVerseCache[cacheKey] = localizedList
                return@withContext Result.success(localizedList)
            }

            // Optional background remote fetch fallback
            try {
                val fetchedVerses = fetchSurahFromApi(safeNum, language, baseVerses)
                if (fetchedVerses.isNotEmpty()) {
                    languageVerseCache[cacheKey] = fetchedVerses
                    saveToDiskCache(context, safeNum, language, fetchedVerses)
                    return@withContext Result.success(fetchedVerses)
                }
            } catch (e: Exception) {
                Log.w(TAG, "API translation fetch failed for surah $safeNum in language $language", e)
            }

            languageVerseCache[cacheKey] = baseVerses
            baseVerses
        }.recover {
            Log.e(TAG, "Error in getVersesForSurahResult($safeNum, $language)", it)
            surahInfo?.verses?.ifEmpty { null }
                ?: QuranCatalog.surahs.find { it.number == safeNum }?.verses
                ?: emptyList()
        }
    }

    override suspend fun getVersesForSurah(
        context: Context,
        surahNumber: Int,
        surahInfo: QuranSurah?,
        language: String
    ): List<QuranVerse> {
        return getVersesForSurahResult(context, surahNumber, surahInfo, language).getOrDefault(
            surahInfo?.verses?.ifEmpty { null }
                ?: QuranCatalog.surahs.find { it.number == surahNumber.coerceIn(1, 114) }?.verses
                ?: emptyList()
        )
    }

    override fun getPageDataSync(pageNumber: Int, language: String): QuranPageData {
        val safePage = pageNumber.coerceIn(1, 604)
        val cacheKey = "$safePage-$language"
        val cached = pageDataMap[cacheKey]
        if (cached != null) return cached

        val juzNum = getJuzForPage(safePage)
        val list = pageVersesMap[safePage]
        if (!list.isNullOrEmpty()) {
            val pageData = if (language == "tr") {
                QuranPageData(
                    pageNumber = safePage,
                    juzNumber = juzNum,
                    surahsWithVerses = list,
                    isLoaded = true
                )
            } else {
                val langTranslations = languageTranslationsCache[language] ?: emptyMap()
                val localizedList = list.map { (surah, verses) ->
                    val localizedSurah = QuranTranslations.getLocalizedSurahInfo(surah.number, language)
                    val updatedSurah = surah.copy(nameTurkish = localizedSurah.name, meaningTurkish = localizedSurah.meaning)
                    val updatedVerses = verses.map { verse ->
                        val trText = langTranslations[Pair(surah.number, verse.verseNumber)] ?: verse.turkishMeaning
                        val readingText = when (language) {
                            "en" -> "Surah ${localizedSurah.name}, Verse ${verse.verseNumber}"
                            "ar" -> "سورة ${localizedSurah.name}، الآية ${verse.verseNumber}"
                            "id" -> "Surah ${localizedSurah.name}, Ayat ${verse.verseNumber}"
                            "ur" -> "سورۃ ${localizedSurah.name}، آیت ${verse.verseNumber}"
                            else -> "${localizedSurah.name} Sûresi, ${verse.verseNumber}. Âyet"
                        }
                        verse.copy(turkishReading = readingText, turkishMeaning = trText)
                    }
                    updatedSurah to updatedVerses
                }
                QuranPageData(
                    pageNumber = safePage,
                    juzNumber = juzNum,
                    surahsWithVerses = localizedList,
                    isLoaded = true
                )
            }
            pageDataMap[cacheKey] = pageData
            return pageData
        }

        // Structural Fallback
        val foundSurah = surahInfoMap.values.find { it.startPage == safePage }
            ?: QuranCatalog.surahs.find { it.startPage == safePage }
            ?: QuranCatalog.surahs.first()
        val verses = surahVersesMap[foundSurah.number] ?: foundSurah.verses

        val fallbackData = QuranPageData(
            pageNumber = safePage,
            juzNumber = juzNum,
            surahsWithVerses = listOf(foundSurah to verses),
            isLoaded = isInitialized
        )
        return fallbackData
    }

    override suspend fun getPageDataResult(
        context: Context,
        pageNumber: Int,
        language: String
    ): Result<QuranPageData> = withContext(Dispatchers.IO) {
        val safePage = pageNumber.coerceIn(1, 604)
        runCatching {
            ensureLoaded(context)
            if (language != "tr" && !languageTranslationsCache.containsKey(language)) {
                loadTranslationsFromAssetAsync(context, language)
            }
            getPageDataSync(safePage, language)
        }.recover {
            Log.e(TAG, "Error loading page $safePage data for language $language", it)
            getPageDataSync(safePage, language)
        }
    }

    override suspend fun getPageData(
        context: Context,
        pageNumber: Int,
        language: String
    ): QuranPageData {
        return getPageDataResult(context, pageNumber, language).getOrDefault(getPageDataSync(pageNumber, language))
    }

    override suspend fun getVersesForPage(
        context: Context,
        pageNumber: Int,
        language: String
    ): List<Pair<QuranSurah, List<QuranVerse>>> = withContext(Dispatchers.IO) {
        val pageData = getPageData(context, pageNumber, language)
        pageData.surahsWithVerses
    }

    override fun getJuzForPage(pageNumber: Int): Int {
        val safePage = pageNumber.coerceIn(1, 604)
        return when {
            safePage in 1..21 -> 1
            safePage in 22..41 -> 2
            safePage in 42..61 -> 3
            safePage in 62..81 -> 4
            safePage in 82..101 -> 5
            safePage in 102..121 -> 6
            safePage in 122..141 -> 7
            safePage in 142..161 -> 8
            safePage in 162..181 -> 9
            safePage in 182..201 -> 10
            safePage in 202..221 -> 11
            safePage in 222..241 -> 12
            safePage in 242..261 -> 13
            safePage in 262..281 -> 14
            safePage in 282..301 -> 15
            safePage in 302..321 -> 16
            safePage in 322..341 -> 17
            safePage in 342..361 -> 18
            safePage in 362..381 -> 19
            safePage in 382..401 -> 20
            safePage in 402..421 -> 21
            safePage in 422..441 -> 22
            safePage in 442..461 -> 23
            safePage in 462..481 -> 24
            safePage in 482..501 -> 25
            safePage in 502..521 -> 26
            safePage in 522..541 -> 27
            safePage in 542..561 -> 28
            safePage in 562..581 -> 29
            safePage in 582..604 -> 30
            else -> ((safePage - 1) / 20) + 1
        }.coerceIn(1, 30)
    }

    override fun getJuzPageRange(juzNumber: Int): Pair<Int, Int> {
        val safeJuz = juzNumber.coerceIn(1, 30)
        val startPage = when (safeJuz) {
            1 -> 1
            2 -> 22
            3 -> 42
            4 -> 62
            5 -> 82
            6 -> 102
            7 -> 122
            8 -> 142
            9 -> 162
            10 -> 182
            11 -> 202
            12 -> 222
            13 -> 242
            14 -> 262
            15 -> 282
            16 -> 302
            17 -> 322
            18 -> 342
            19 -> 362
            20 -> 382
            21 -> 402
            22 -> 422
            23 -> 442
            24 -> 462
            25 -> 482
            26 -> 502
            27 -> 522
            28 -> 542
            29 -> 562
            30 -> 582
            else -> (safeJuz - 1) * 20 + 1
        }
        val endPage = if (safeJuz == 30) 604 else when (safeJuz) {
            1 -> 21
            2 -> 41
            3 -> 61
            4 -> 81
            5 -> 101
            6 -> 121
            7 -> 141
            8 -> 161
            9 -> 181
            10 -> 201
            11 -> 221
            12 -> 241
            13 -> 261
            14 -> 281
            15 -> 301
            16 -> 321
            17 -> 341
            18 -> 361
            19 -> 381
            20 -> 401
            21 -> 421
            22 -> 441
            23 -> 461
            24 -> 481
            25 -> 501
            26 -> 521
            27 -> 541
            28 -> 561
            29 -> 581
            else -> safeJuz * 20
        }
        return Pair(startPage, endPage)
    }

    override suspend fun getJuzPages(
        context: Context,
        juzNumber: Int,
        language: String
    ): Result<List<QuranPageData>> = withContext(Dispatchers.IO) {
        val safeJuz = juzNumber.coerceIn(1, 30)
        val cacheKey = "$safeJuz-$language"
        juzPagesCache[cacheKey]?.let { return@withContext Result.success(it) }

        runCatching {
            val (startPage, endPage) = getJuzPageRange(safeJuz)
            val pages = (startPage..endPage).map { p ->
                getPageData(context, p, language)
            }
            juzPagesCache[cacheKey] = pages
            pages
        }
    }

    override suspend fun searchVerses(
        context: Context,
        query: String,
        language: String
    ): Result<List<Pair<QuranSurah, QuranVerse>>> = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim().lowercase()
        if (cleanQuery.length < 2) return@withContext Result.success(emptyList())

        val cacheKey = "$cleanQuery-$language"
        searchCache[cacheKey]?.let { return@withContext Result.success(it) }

        runCatching {
            ensureLoaded(context)
            val results = mutableListOf<Pair<QuranSurah, QuranVerse>>()
            val allSurahs = getAllSurahsSync(language)

            for (surah in allSurahs) {
                val verses = surahVersesMap[surah.number] ?: surah.verses
                for (verse in verses) {
                    val matchesArabic = verse.arabicText.contains(cleanQuery, ignoreCase = true)
                    val matchesReading = verse.turkishReading.contains(cleanQuery, ignoreCase = true)
                    val matchesMeaning = verse.turkishMeaning.contains(cleanQuery, ignoreCase = true)
                    val matchesTafsir = verse.tafsirNote.contains(cleanQuery, ignoreCase = true)

                    if (matchesArabic || matchesReading || matchesMeaning || matchesTafsir) {
                        results.add(surah to verse)
                        if (results.size >= 100) break
                    }
                }
                if (results.size >= 100) break
            }

            searchCache[cacheKey] = results
            results
        }
    }

    private val editionMeaningCache = ConcurrentHashMap<String, Map<Int, String>>()

    /**
     * The meaning of every verse of a surah in one translation edition of api.alquran.cloud
     * (for example "en.sahih" or "fr.hamidullah"), by verse number. Fetched once and kept on disk,
     * so it works offline afterwards. Null when it cannot be fetched yet (offline on first use).
     */
    suspend fun surahMeanings(context: Context, surahNumber: Int, edition: String): Map<Int, String>? = withContext(Dispatchers.IO) {
        val key = "$surahNumber-$edition"
        editionMeaningCache[key]?.let { return@withContext it }
        val file = File(context.cacheDir, "meaning_" + surahNumber + "_" + edition + "_v1.json")
        try {
            if (file.exists()) {
                val obj = JSONObject(file.readText())
                val map = mutableMapOf<Int, String>()
                obj.keys().forEach { k -> map[k.toInt()] = obj.getString(k) }
                if (map.isNotEmpty()) {
                    editionMeaningCache[key] = map
                    return@withContext map
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Meaning cache unreadable for $key", e)
        }
        try {
            val conn = (URL("https://api.alquran.cloud/v1/surah/$surahNumber/$edition").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (conn.responseCode != 200) return@withContext null
                val root = JSONObject(conn.inputStream.bufferedReader().use { it.readText() })
                val ayahs = root.getJSONObject("data").getJSONArray("ayahs")
                val map = mutableMapOf<Int, String>()
                val out = JSONObject()
                for (i in 0 until ayahs.length()) {
                    val a = ayahs.getJSONObject(i)
                    val n = a.optInt("numberInSurah", i + 1)
                    val text = a.optString("text").replace("﻿", "").trim()
                    map[n] = text
                    out.put(n.toString(), text)
                }
                if (map.isEmpty()) return@withContext null
                try { file.writeText(out.toString()) } catch (_: Exception) {}
                editionMeaningCache[key] = map
                map
            } finally {
                conn.disconnect()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Meaning fetch failed for $key", e)
            null
        }
    }

    override suspend fun prefetchAdjacentPages(
        context: Context,
        currentPage: Int,
        distance: Int,
        language: String
    ) = withContext(Dispatchers.IO) {
        try {
            ensureLoaded(context)
            for (offset in -distance..distance) {
                val targetPage = currentPage + offset
                if (targetPage in 1..604) {
                    getPageDataSync(targetPage, language)
                }
            }
        } catch (_: Exception) {}
    }

    private fun fetchSurahFromApi(
        surahNumber: Int,
        language: String,
        baseVerses: List<QuranVerse>
    ): List<QuranVerse> {
        return try {
            val translationEdition = when (language) {
                "en" -> "en.sahih"
                "ar" -> "ar.muyassar"
                "id" -> "id.indonesian"
                "ur" -> "ur.jalandhry"
                else -> "tr.diyanet"
            }
            val urlString = "https://api.alquran.cloud/v1/surah/$surahNumber/$translationEdition"
            val url = URL(urlString)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("Accept", "application/json")
            }

            if (conn.responseCode == 200) {
                val responseText = conn.inputStream.bufferedReader().use { it.readText() }
                val root = JSONObject(responseText)
                if (root.optInt("code") == 200) {
                    val dataObj = root.getJSONObject("data")
                    val translationAyahs = dataObj.getJSONArray("ayahs")
                    val localizedSurah = QuranTranslations.getLocalizedSurahInfo(surahNumber, language)

                    val resultList = mutableListOf<QuranVerse>()
                    for (i in 0 until minOf(translationAyahs.length(), baseVerses.size)) {
                        val trObj = translationAyahs.getJSONObject(i)
                        val baseVerse = baseVerses[i]
                        val translationText = trObj.getString("text")

                        val readingText = when (language) {
                            "en" -> "Surah ${localizedSurah.name}, Verse ${baseVerse.verseNumber}"
                            "ar" -> "سورة ${localizedSurah.name}، الآية ${baseVerse.verseNumber}"
                            "id" -> "Surah ${localizedSurah.name}, Ayat ${baseVerse.verseNumber}"
                            "ur" -> "سورۃ ${localizedSurah.name}، آیت ${baseVerse.verseNumber}"
                            else -> "${localizedSurah.name} Sûresi, ${baseVerse.verseNumber}. Âyet"
                        }

                        resultList.add(
                            baseVerse.copy(
                                turkishReading = readingText,
                                turkishMeaning = translationText
                            )
                        )
                    }
                    return resultList
                }
            }
            emptyList()
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching surah $surahNumber from API", e)
            emptyList()
        }
    }

    private fun saveToDiskCache(context: Context, surahNumber: Int, language: String, verses: List<QuranVerse>) {
        try {
            val file = File(context.cacheDir, "surah_${surahNumber}_${language}_v4.json")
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
        } catch (e: Exception) {
            Log.w(TAG, "Failed to save surah $surahNumber cache: ${e.message}")
        }
    }

    private fun loadFromDiskCache(context: Context, surahNumber: Int, language: String): List<QuranVerse>? {
        try {
            val file = File(context.cacheDir, "surah_${surahNumber}_${language}_v4.json")
            if (file.exists()) {
                val content = file.readText()
                val array = org.json.JSONArray(content)
                val list = mutableListOf<QuranVerse>()
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val vNum = obj.getInt("num")
                    val arText = obj.getString("ar")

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
        } catch (e: Exception) {
            Log.w(TAG, "Failed to load surah $surahNumber from cache: ${e.message}")
        }
        return null
    }
}
