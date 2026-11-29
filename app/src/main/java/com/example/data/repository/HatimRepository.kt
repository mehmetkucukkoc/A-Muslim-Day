package com.example.data.repository

import com.example.data.local.HatimProgressEntity
import com.example.data.local.WorshipDao
import com.example.util.QuranCatalog
import com.example.util.QuranRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

data class HatimProgressSummary(
    val totalReadPages: Int = 0,
    val totalPages: Int = 604,
    val completedSurahsCount: Int = 0,
    val totalSurahs: Int = 114,
    val completedJuzCount: Int = 0,
    val totalJuz: Int = 30,
    val progressPercentage: Float = 0f,
    val lastReadTimestamp: Long = 0L,
    val isCompleted: Boolean = false
)

interface IHatimRepository {
    fun observeHatimProgress(): Flow<List<HatimProgressEntity>>
    suspend fun getHatimProgressSnapshot(): Result<List<HatimProgressEntity>>
    suspend fun getHatimSummary(): Result<HatimProgressSummary>
    suspend fun setPageRead(pageNumber: Int, isRead: Boolean): Result<Unit>
    suspend fun setSurahRead(surahNumber: Int, isRead: Boolean): Result<Unit>
    suspend fun setPagesRangeRead(startPage: Int, endPage: Int, isRead: Boolean): Result<Unit>
    suspend fun setJuzRead(juzNumber: Int, isRead: Boolean): Result<Unit>
    suspend fun markAllPagesUpTo(pageNumber: Int): Result<Unit>
    suspend fun markAllPagesFrom(pageNumber: Int): Result<Unit>
    suspend fun resetHatim(): Result<Unit>
    suspend fun isPageRead(pageNumber: Int): Boolean
    suspend fun isSurahRead(surahNumber: Int): Boolean
}

/**
 * Repository for Hatim tracking and progress management.
 * Performs all database queries asynchronously with Coroutine dispatchers and Result error wrappers.
 */
class HatimRepository(private val dao: WorshipDao) : IHatimRepository {

    // Fast in-memory cache for quick synchronous lookups
    private val localReadCache = ConcurrentHashMap<String, Boolean>()

    override fun observeHatimProgress(): Flow<List<HatimProgressEntity>> {
        return dao.getAllHatimProgress()
            .distinctUntilChanged()
            .flowOn(Dispatchers.IO)
    }

    override suspend fun getHatimProgressSnapshot(): Result<List<HatimProgressEntity>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val list = dao.getHatimProgressSnapshot()
                localReadCache.clear()
                list.forEach { item ->
                    if (item.isRead) {
                        localReadCache[item.id] = true
                    }
                }
                list
            }
        }

    override suspend fun getHatimSummary(): Result<HatimProgressSummary> =
        withContext(Dispatchers.IO) {
            runCatching {
                val items = dao.getHatimProgressSnapshot()
                val readPages = items.filter { it.type == "PAGE" && it.isRead }
                val readSurahs = items.filter { it.type == "SURAH" && it.isRead }
                val readPageNumbers = readPages.map { it.number }.toSet()

                var completedJuz = 0
                for (juz in 1..30) {
                    val (startP, endP) = QuranRepository.getJuzPageRange(juz)
                    val allJuzPagesRead = (startP..endP).all { it in readPageNumbers }
                    if (allJuzPagesRead) completedJuz++
                }

                val totalReadPagesCount = readPages.size.coerceIn(0, 604)
                val percent = (totalReadPagesCount.toFloat() / 604f * 100f).coerceIn(0f, 100f)
                val lastTimestamp = items.maxOfOrNull { it.completedAt } ?: 0L

                HatimProgressSummary(
                    totalReadPages = totalReadPagesCount,
                    totalPages = 604,
                    completedSurahsCount = readSurahs.size.coerceIn(0, 114),
                    totalSurahs = 114,
                    completedJuzCount = completedJuz,
                    totalJuz = 30,
                    progressPercentage = percent,
                    lastReadTimestamp = lastTimestamp,
                    isCompleted = totalReadPagesCount >= 604
                )
            }
        }

    override suspend fun setPageRead(pageNumber: Int, isRead: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safePage = pageNumber.coerceIn(1, 604)
                val id = "page_$safePage"
                if (isRead) {
                    dao.insertOrUpdateHatim(
                        HatimProgressEntity(
                            id = id,
                            type = "PAGE",
                            number = safePage,
                            isRead = true,
                            completedAt = System.currentTimeMillis()
                        )
                    )
                    localReadCache[id] = true
                } else {
                    dao.deleteHatim(id)
                    localReadCache.remove(id)
                }
                Unit
            }
        }

    override suspend fun setSurahRead(surahNumber: Int, isRead: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeSurah = surahNumber.coerceIn(1, 114)
                val id = "surah_$safeSurah"
                if (isRead) {
                    dao.insertOrUpdateHatim(
                        HatimProgressEntity(
                            id = id,
                            type = "SURAH",
                            number = safeSurah,
                            isRead = true,
                            completedAt = System.currentTimeMillis()
                        )
                    )
                    localReadCache[id] = true
                } else {
                    dao.deleteHatim(id)
                    localReadCache.remove(id)
                }
                Unit
            }
        }

    override suspend fun setPagesRangeRead(startPage: Int, endPage: Int, isRead: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val from = startPage.coerceIn(1, 604)
                val to = endPage.coerceIn(1, 604)
                val minP = minOf(from, to)
                val maxP = maxOf(from, to)

                val now = System.currentTimeMillis()
                val pageIds = (minP..maxP).map { "page_$it" }

                if (isRead) {
                    val entities = (minP..maxP).map { p ->
                        HatimProgressEntity(
                            id = "page_$p",
                            type = "PAGE",
                            number = p,
                            isRead = true,
                            completedAt = now
                        )
                    }
                    dao.insertOrUpdateHatimList(entities)
                    entities.forEach { localReadCache[it.id] = true }
                } else {
                    dao.deleteHatimByIds(pageIds)
                    pageIds.forEach { localReadCache.remove(it) }
                }
            }
        }

    override suspend fun setJuzRead(juzNumber: Int, isRead: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeJuz = juzNumber.coerceIn(1, 30)
                val (startP, endP) = QuranRepository.getJuzPageRange(safeJuz)
                setPagesRangeRead(startP, endP, isRead).getOrThrow()
            }
        }

    override suspend fun markAllPagesUpTo(pageNumber: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val maxP = pageNumber.coerceIn(1, 604)
                val now = System.currentTimeMillis()

                val pageEntities = (1..maxP).map { p ->
                    HatimProgressEntity(
                        id = "page_$p",
                        type = "PAGE",
                        number = p,
                        isRead = true,
                        completedAt = now
                    )
                }

                val surahEntities = QuranCatalog.surahs
                    .filter { it.startPage <= maxP }
                    .map { surah ->
                        HatimProgressEntity(
                            id = "surah_${surah.number}",
                            type = "SURAH",
                            number = surah.number,
                            isRead = true,
                            completedAt = now
                        )
                    }

                val allEntities = pageEntities + surahEntities
                dao.insertOrUpdateHatimList(allEntities)
                allEntities.forEach { localReadCache[it.id] = true }
            }
        }

    override suspend fun markAllPagesFrom(pageNumber: Int): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val startP = pageNumber.coerceIn(1, 604)
                val now = System.currentTimeMillis()

                val pageEntities = (startP..604).map { p ->
                    HatimProgressEntity(
                        id = "page_$p",
                        type = "PAGE",
                        number = p,
                        isRead = true,
                        completedAt = now
                    )
                }

                val surahEntities = QuranCatalog.surahs
                    .filter { it.startPage >= startP }
                    .map { surah ->
                        HatimProgressEntity(
                            id = "surah_${surah.number}",
                            type = "SURAH",
                            number = surah.number,
                            isRead = true,
                            completedAt = now
                        )
                    }

                val allEntities = pageEntities + surahEntities
                dao.insertOrUpdateHatimList(allEntities)
                allEntities.forEach { localReadCache[it.id] = true }
            }
        }

    override suspend fun resetHatim(): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                dao.clearAllHatim()
                localReadCache.clear()
            }
        }

    override suspend fun isPageRead(pageNumber: Int): Boolean {
        val id = "page_$pageNumber"
        localReadCache[id]?.let { return it }
        return getHatimProgressSnapshot().getOrNull()?.any { it.id == id && it.isRead } ?: false
    }

    override suspend fun isSurahRead(surahNumber: Int): Boolean {
        val id = "surah_$surahNumber"
        localReadCache[id]?.let { return it }
        return getHatimProgressSnapshot().getOrNull()?.any { it.id == id && it.isRead } ?: false
    }
}
