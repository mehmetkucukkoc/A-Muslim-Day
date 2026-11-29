package com.example.data.repository

import com.example.data.local.FavoriteEntity
import com.example.data.local.HatimProgressEntity
import com.example.data.local.KazaEntity
import com.example.data.local.WorshipDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Favourites, the kaza counter and khatm progress, all stored in the app's Room database. */
class WorshipRepository(private val dao: WorshipDao) {

    // --- Kaza ---
    fun getKazaRecord(): Flow<KazaEntity> = dao.getKazaRecord().map { it ?: KazaEntity(id = 1) }

    suspend fun updateKaza(kaza: KazaEntity) {
        dao.saveKazaRecord(kaza)
    }

    // --- Favourites ---
    fun getAllFavorites(): Flow<List<FavoriteEntity>> = dao.getAllFavorites()

    suspend fun addFavorite(favorite: FavoriteEntity) {
        dao.insertFavorite(favorite)
    }

    suspend fun removeFavoriteByItemId(itemId: String) {
        dao.deleteFavoriteByItemId(itemId)
    }

    suspend fun removeFavoriteById(id: Long) {
        dao.deleteFavoriteById(id)
    }

    // --- Khatm progress ---
    private val hatim = HatimRepository(dao)

    fun getAllHatimProgress(): Flow<List<HatimProgressEntity>> = hatim.observeHatimProgress()

    suspend fun setHatimItemRead(id: String, type: String, number: Int, isRead: Boolean): Result<Unit> =
        if (type == "PAGE") hatim.setPageRead(number, isRead) else hatim.setSurahRead(number, isRead)

    suspend fun setHatimItemsRead(items: List<HatimProgressEntity>): Result<Unit> =
        withContext(Dispatchers.IO) { runCatching { dao.insertOrUpdateHatimList(items) } }

    suspend fun deleteHatimItems(ids: List<String>): Result<Unit> =
        withContext(Dispatchers.IO) { runCatching { dao.deleteHatimByIds(ids) } }

    suspend fun clearAllHatim(): Result<Unit> = hatim.resetHatim()
}
