package com.example.data.repository

import com.example.data.local.CustomWorshipEntity
import com.example.data.local.DhikrEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.KazaEntity
import com.example.data.local.PrayerNotificationEntity
import com.example.data.local.WorshipDao
import com.example.data.local.WorshipProgressEntity
import com.example.data.model.TimePeriod
import com.example.data.model.WorshipCategory
import com.example.data.model.WorshipDefinition
import com.example.util.CityLocation
import com.example.util.HijriCalendarHelper
import com.example.util.HijriDateInfo
import com.example.util.IslamicDataCatalog
import com.example.util.PrayerTimesCalculator
import com.example.util.PrayerTimesData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class WorshipRepository(private val dao: WorshipDao) {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun getTodayDateString(): String = dateFormat.format(Date())

    fun getProgressForDate(date: String): Flow<List<WorshipProgressEntity>> {
        return dao.getProgressForDate(date)
    }

    fun getAllProgress(): Flow<List<WorshipProgressEntity>> = dao.getAllProgress()

    fun getProgressBetweenDates(startDate: String, endDate: String): Flow<List<WorshipProgressEntity>> =
        dao.getProgressBetweenDates(startDate, endDate)

    suspend fun toggleWorshipCompletion(date: String, worshipId: String, currentStatus: Boolean) {
        val newStatus = !currentStatus
        val timestamp = if (newStatus) System.currentTimeMillis() else 0L
        dao.insertOrUpdateProgress(
            WorshipProgressEntity(
                date = date,
                worshipId = worshipId,
                isCompleted = newStatus,
                completedAt = timestamp
            )
        )
    }

    fun getAllCustomWorships(): Flow<List<CustomWorshipEntity>> = dao.getAllCustomWorships()

    suspend fun addCustomWorship(title: String, category: String, period: String, description: String, virtue: String) {
        dao.insertCustomWorship(
            CustomWorshipEntity(
                title = title,
                category = category,
                period = period,
                description = description,
                virtue = virtue
            )
        )
    }

    suspend fun deleteCustomWorship(id: Long) {
        dao.deleteCustomWorship(id)
    }

    // --- Dhikr ---
    fun getAllDhikrs(): Flow<List<DhikrEntity>> = dao.getAllDhikrs()

    suspend fun initializeDefaultDhikrsIfNeeded() {
        val existing = dao.getAllDhikrs().firstOrNull() ?: emptyList()
        val existingKeys = existing.map { it.dhikrKey }.toSet()

        IslamicDataCatalog.defaultDhikrs.forEach { def ->
            if (def.key !in existingKeys) {
                dao.insertOrUpdateDhikr(
                    DhikrEntity(
                        dhikrKey = def.key,
                        title = def.title,
                        arabicText = def.arabic,
                        meaning = def.meaning,
                        count = 0,
                        target = def.target,
                        totalEver = 0
                    )
                )
            }
        }
    }

    suspend fun incrementDhikr(key: String) {
        val existing = dao.getDhikrByKey(key)
        if (existing == null) {
            val def = IslamicDataCatalog.defaultDhikrs.find { it.key == key }
            dao.insertOrUpdateDhikr(
                DhikrEntity(
                    dhikrKey = key,
                    title = def?.title ?: key,
                    arabicText = def?.arabic ?: "",
                    meaning = def?.meaning ?: "",
                    count = 1,
                    target = def?.target ?: 33,
                    totalEver = 1,
                    lastUpdated = System.currentTimeMillis()
                )
            )
        } else {
            dao.incrementDhikr(key, System.currentTimeMillis())
        }
    }

    suspend fun decrementDhikr(key: String) {
        dao.decrementDhikr(key, System.currentTimeMillis())
    }

    suspend fun resetDhikr(key: String) {
        dao.resetDhikr(key, System.currentTimeMillis())
    }

    suspend fun addCustomDhikr(title: String, arabicText: String, meaning: String, target: Int) {
        val key = "custom_${System.currentTimeMillis()}"
        val entity = DhikrEntity(
            dhikrKey = key,
            title = title,
            arabicText = arabicText,
            meaning = meaning,
            count = 0,
            target = target,
            totalEver = 0,
            lastUpdated = System.currentTimeMillis()
        )
        dao.insertOrUpdateDhikr(entity)
    }

    suspend fun updateDhikr(dhikr: DhikrEntity) {
        dao.insertOrUpdateDhikr(dhikr)
    }

    suspend fun deleteDhikr(key: String) {
        dao.deleteDhikrByKey(key)
    }

    // --- Notification Settings ---
    fun getNotificationSettings(): Flow<List<PrayerNotificationEntity>> = dao.getAllNotificationSettings()

    suspend fun initializeDefaultNotificationsIfNeeded() {
        val existing = dao.getAllNotificationSettings().firstOrNull() ?: emptyList()
        val existingKeys = existing.map { it.prayerKey }.toSet()
        
        val allDefaults = listOf(
            // Namaz Vakitleri
            PrayerNotificationEntity("FAJR", "İmsak / Sabah Namazı", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("SUNRISE", "Güneş / İşrak Namazı", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("DUHA", "Kuşluk (Duhâ) Namazı", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("DHUHR", "Öğle Namazı", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("ASR", "İkindi Namazı", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("MAGHRIB", "Akşam Namazı", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("AWWABIN", "Evvâbîn Namazı (Akşam Sonrası)", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("ISHA", "Yatsı Namazı & Vitir", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("TAHAJJUD", "Teheccüd & Seher Kıyamı", isEnabled = true, offsetMinutes = 45),
            
            // Oruç, Sahur & İftar
            PrayerNotificationEntity("IFTAR", "İftar Vakti & Oruç Açma", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("SAHUR", "Sahur & İmsak Hazırlığı", isEnabled = true, offsetMinutes = 45),
            PrayerNotificationEntity("FASTING_SUNNAH", "Sünnet Oruç Tavsiyesi (Pzt & Perş)", isEnabled = true, offsetMinutes = 0),
            
            // Cuma, Dua & Zikir
            PrayerNotificationEntity("FRIDAY_KAHF", "Cuma & Kehf Suresi & Salavat", isEnabled = true, offsetMinutes = 60),
            PrayerNotificationEntity("MORNING_DHIKR", "Sabah Ezkârı & Günün Âyeti", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("EVENING_DHIKR", "Akşam Ezkârı & Gün Sonu Muhasebesi", isEnabled = true, offsetMinutes = 0),
            PrayerNotificationEntity("NIGHT_MULK", "Gece Mülk Suresi & Masun Dualar", isEnabled = true, offsetMinutes = 0)
        )
        
        val validKeys = allDefaults.map { it.prayerKey }.toSet()
        
        // Delete any keys that are no longer valid (the duplicates/deprecated ones)
        existingKeys.forEach { key ->
            if (key !in validKeys) {
                dao.deleteNotificationSettingByKey(key)
            }
        }
        
        // Add new keys if missing
        allDefaults.forEach { item ->
            if (item.prayerKey !in existingKeys) {
                dao.saveNotificationSetting(item)
            }
        }
    }

    suspend fun updateNotificationSetting(setting: PrayerNotificationEntity) {
        dao.saveNotificationSetting(setting)
    }

    // --- Kaza Tracking ---
    fun getKazaRecord(): Flow<KazaEntity> = dao.getKazaRecord().map { it ?: KazaEntity(id = 1) }

    suspend fun saveKazaRecord(kaza: KazaEntity) {
        dao.saveKazaRecord(kaza)
    }

    suspend fun updateKaza(kaza: KazaEntity) {
        dao.saveKazaRecord(kaza)
    }

    suspend fun initializeDefaultKazaIfNeeded() {
        val existing = dao.getKazaRecord().firstOrNull()
        if (existing == null) {
            dao.saveKazaRecord(KazaEntity(id = 1))
        }
    }

    fun getPrayerTimes(city: CityLocation, calendar: Calendar = Calendar.getInstance()): PrayerTimesData {
        return PrayerTimesCalculator.calculateTimes(city, calendar)
    }

    fun getHijriInfo(calendar: Calendar = Calendar.getInstance()): HijriDateInfo {
        return HijriCalendarHelper.getHijriDate(calendar)
    }

    // --- Favorites ---
    fun getAllFavorites(): Flow<List<FavoriteEntity>> = dao.getAllFavorites()

    fun getFavoritesByType(type: String): Flow<List<FavoriteEntity>> = dao.getFavoritesByType(type)

    fun getAllFavoriteItemIds(): Flow<List<String>> = dao.getAllFavoriteItemIds()

    suspend fun addFavorite(favorite: FavoriteEntity) {
        dao.insertFavorite(favorite)
    }

    suspend fun removeFavoriteByItemId(itemId: String) {
        dao.deleteFavoriteByItemId(itemId)
    }

    suspend fun removeFavoriteById(id: Long) {
        dao.deleteFavoriteById(id)
    }

    // --- Hatim Progress ---
    fun getAllHatimProgress(): Flow<List<com.example.data.local.HatimProgressEntity>> = dao.getAllHatimProgress()

    suspend fun setHatimItemRead(id: String, type: String, number: Int, isRead: Boolean) {
        if (isRead) {
            dao.insertOrUpdateHatim(
                com.example.data.local.HatimProgressEntity(
                    id = id,
                    type = type,
                    number = number,
                    isRead = true,
                    completedAt = System.currentTimeMillis()
                )
            )
        } else {
            dao.deleteHatim(id)
        }
    }

    suspend fun clearAllHatim() {
        dao.clearAllHatim()
    }
}
