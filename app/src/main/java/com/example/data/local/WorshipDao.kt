package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorshipDao {

    // --- Daily Progress ---
    @Query("SELECT * FROM worship_progress WHERE date = :date")
    fun getProgressForDate(date: String): Flow<List<WorshipProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProgress(progress: WorshipProgressEntity)

    @Query("UPDATE worship_progress SET isCompleted = :isCompleted, completedAt = :completedAt WHERE date = :date AND worshipId = :worshipId")
    suspend fun updateCompletion(date: String, worshipId: String, isCompleted: Boolean, completedAt: Long)

    @Query("SELECT COUNT(*) FROM worship_progress WHERE date = :date AND isCompleted = 1")
    fun getCompletedCountForDate(date: String): Flow<Int>

    @Query("SELECT DISTINCT date FROM worship_progress WHERE isCompleted = 1 ORDER BY date DESC LIMIT 30")
    fun getActiveDays(): Flow<List<String>>

    @Query("SELECT * FROM worship_progress ORDER BY date DESC")
    fun getAllProgress(): Flow<List<WorshipProgressEntity>>

    @Query("SELECT * FROM worship_progress WHERE date BETWEEN :startDate AND :endDate")
    fun getProgressBetweenDates(startDate: String, endDate: String): Flow<List<WorshipProgressEntity>>

    // --- Custom Worships ---
    @Query("SELECT * FROM custom_worships ORDER BY id DESC")
    fun getAllCustomWorships(): Flow<List<CustomWorshipEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomWorship(item: CustomWorshipEntity): Long

    @Query("DELETE FROM custom_worships WHERE id = :id")
    suspend fun deleteCustomWorship(id: Long)

    // --- Dhikr ---
    @Query("SELECT * FROM dhikr_records")
    fun getAllDhikrs(): Flow<List<DhikrEntity>>

    @Query("SELECT * FROM dhikr_records WHERE dhikrKey = :key LIMIT 1")
    suspend fun getDhikrByKey(key: String): DhikrEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateDhikr(dhikr: DhikrEntity)

    @Query("UPDATE dhikr_records SET count = count + 1, totalEver = totalEver + 1, lastUpdated = :timestamp WHERE dhikrKey = :key")
    suspend fun incrementDhikr(key: String, timestamp: Long)

    @Query("UPDATE dhikr_records SET count = CASE WHEN count > 0 THEN count - 1 ELSE 0 END, lastUpdated = :timestamp WHERE dhikrKey = :key")
    suspend fun decrementDhikr(key: String, timestamp: Long)

    @Query("UPDATE dhikr_records SET count = 0, lastUpdated = :timestamp WHERE dhikrKey = :key")
    suspend fun resetDhikr(key: String, timestamp: Long)

    @Query("DELETE FROM dhikr_records WHERE dhikrKey = :key")
    suspend fun deleteDhikrByKey(key: String)

    // --- Notification Settings ---
    @Query("SELECT * FROM prayer_notification_settings")
    fun getAllNotificationSettings(): Flow<List<PrayerNotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveNotificationSetting(setting: PrayerNotificationEntity)

    @Query("DELETE FROM prayer_notification_settings WHERE prayerKey = :key")
    suspend fun deleteNotificationSettingByKey(key: String)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDefaultNotificationSettings(settings: List<PrayerNotificationEntity>)

    // --- Kaza Records ---
    @Query("SELECT * FROM kaza_records WHERE id = 1 LIMIT 1")
    fun getKazaRecord(): Flow<KazaEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveKazaRecord(kaza: KazaEntity)

    // --- Favorites ---
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun getAllFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM favorites WHERE itemType = :type ORDER BY createdAt DESC")
    fun getFavoritesByType(type: String): Flow<List<FavoriteEntity>>

    @Query("SELECT itemId FROM favorites")
    fun getAllFavoriteItemIds(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE itemId = :itemId")
    suspend fun deleteFavoriteByItemId(itemId: String)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavoriteById(id: Long)

    // --- Hatim Progress ---
    @Query("SELECT * FROM hatim_progress")
    fun getAllHatimProgress(): Flow<List<HatimProgressEntity>>

    @Query("SELECT * FROM hatim_progress")
    suspend fun getHatimProgressSnapshot(): List<HatimProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateHatim(item: HatimProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateHatimList(items: List<HatimProgressEntity>)

    @Query("DELETE FROM hatim_progress WHERE id = :id")
    suspend fun deleteHatim(id: String)

    @Query("DELETE FROM hatim_progress WHERE id IN (:ids)")
    suspend fun deleteHatimByIds(ids: List<String>)

    @Query("DELETE FROM hatim_progress")
    suspend fun clearAllHatim()
}
