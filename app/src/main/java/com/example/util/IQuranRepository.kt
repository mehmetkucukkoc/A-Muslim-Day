package com.example.util

import android.content.Context
import kotlinx.coroutines.flow.StateFlow

/**
 * Interface defining the contract for Quran & Mushaf data loading operations.
 * Implements the Repository pattern with centralized coroutine-based caching,
 * asynchronous queries, and Result-wrapped error handling.
 */
interface IQuranRepository {
    /**
     * Observable state of the Quran repository loading pipeline.
     */
    val state: StateFlow<QuranDataState>

    /**
     * Flow of all 114 Surahs.
     */
    val surahsFlow: StateFlow<List<QuranSurah>>

    /**
     * Checks whether in-memory cache is fully initialized and populated.
     */
    fun isReady(): Boolean

    /**
     * Preloads Quran data in the background asynchronously.
     */
    suspend fun preload(context: Context): Result<Unit>

    /**
     * Ensures all surahs, verses, and mushaf pages are parsed and loaded into cache.
     */
    suspend fun ensureLoaded(context: Context): Result<Unit>

    /**
     * Synchronous access to cached Surahs (thread-safe, with fallback).
     */
    fun getAllSurahsSync(language: String = "tr"): List<QuranSurah>

    /**
     * Asynchronously loads all 114 Surahs with localized names and descriptions.
     * Returns a [Result] containing the list of Surahs or fallback data with error info.
     */
    suspend fun getAllSurahs(context: Context, language: String = "tr"): Result<List<QuranSurah>>

    /**
     * Synchronous access to a cached Surah.
     */
    fun getSurahSync(surahNumber: Int, language: String = "tr"): QuranSurah?

    /**
     * Asynchronously loads metadata for a specific Surah (1..114).
     */
    suspend fun getSurah(context: Context, surahNumber: Int, language: String = "tr"): Result<QuranSurah>

    /**
     * Asynchronously loads verses for a given Surah in the requested language.
     * Guaranteed to never throw; errors are captured in the [Result].
     */
    suspend fun getVersesForSurahResult(
        context: Context,
        surahNumber: Int,
        surahInfo: QuranSurah? = null,
        language: String = "tr"
    ): Result<List<QuranVerse>>

    /**
     * Compatibility helper returning verses directly (with fallback on error).
     */
    suspend fun getVersesForSurah(
        context: Context,
        surahNumber: Int,
        surahInfo: QuranSurah? = null,
        language: String = "tr"
    ): List<QuranVerse>

    /**
     * Synchronous access to cached page data for a Mushaf page (1..604).
     */
    fun getPageDataSync(pageNumber: Int, language: String = "tr"): QuranPageData

    /**
     * Asynchronously loads complete page data for a Mushaf page (1..604).
     */
    suspend fun getPageDataResult(
        context: Context,
        pageNumber: Int,
        language: String = "tr"
    ): Result<QuranPageData>

    /**
     * Compatibility helper returning [QuranPageData] directly (with fallback on error).
     */
    suspend fun getPageData(
        context: Context,
        pageNumber: Int,
        language: String = "tr"
    ): QuranPageData

    /**
     * Asynchronously loads verses grouped by Surah for a specific Mushaf page (1..604).
     */
    suspend fun getVersesForPage(
        context: Context,
        pageNumber: Int,
        language: String = "tr"
    ): List<Pair<QuranSurah, List<QuranVerse>>>

    /**
     * Returns the Juz number (1..30) containing the given Mushaf page.
     */
    fun getJuzForPage(pageNumber: Int): Int

    /**
     * Returns the start and end Mushaf page numbers for a given Juz (1..30).
     */
    fun getJuzPageRange(juzNumber: Int): Pair<Int, Int>

    /**
     * Asynchronously loads all pages belonging to a specific Juz.
     */
    suspend fun getJuzPages(
        context: Context,
        juzNumber: Int,
        language: String = "tr"
    ): Result<List<QuranPageData>>

    /**
     * Asynchronously searches Quran verses across Arabic, phonetic reading, and translation text.
     */
    suspend fun searchVerses(
        context: Context,
        query: String,
        language: String = "tr"
    ): Result<List<Pair<QuranSurah, QuranVerse>>>

    /**
     * Prefetches adjacent Mushaf pages into the in-memory cache to ensure instant page flips.
     */
    suspend fun prefetchAdjacentPages(
        context: Context,
        currentPage: Int,
        distance: Int = 2,
        language: String = "tr"
    )
}
