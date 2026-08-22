package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "worship_progress",
    indices = [Index(value = ["date", "worshipId"], unique = true)]
)
data class WorshipProgressEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String, // Format: YYYY-MM-DD
    val worshipId: String,
    val isCompleted: Boolean = false,
    val completedAt: Long = 0L,
    val note: String = ""
)

@Entity(tableName = "custom_worships")
data class CustomWorshipEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String = "NAFILE",
    val period: String = "GUN_BOYU",
    val description: String = "",
    val virtue: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "dhikr_records")
data class DhikrEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dhikrKey: String,
    val title: String,
    val arabicText: String = "",
    val meaning: String = "",
    val count: Int = 0,
    val target: Int = 33,
    val totalEver: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "prayer_notification_settings")
data class PrayerNotificationEntity(
    @PrimaryKey val prayerKey: String, // "FAJR", "SUNRISE", "DHUHR", "ASR", "MAGHRIB", "ISHA", "TAHAJJUD", "FRIDAY_KAHF", "SAHUR"
    val displayName: String,
    val isEnabled: Boolean = true,
    val offsetMinutes: Int = 0, // 0 = at time, 15 = 15 min before, 30 = 30 min before
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true
)

@Entity(tableName = "kaza_records")
data class KazaEntity(
    @PrimaryKey val id: Int = 1,
    val fajrCount: Int = 0,
    val dhuhrCount: Int = 0,
    val asrCount: Int = 0,
    val maghribCount: Int = 0,
    val ishaCount: Int = 0,
    val witrCount: Int = 0,
    val fastingCount: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "favorites",
    indices = [Index(value = ["itemType", "itemId"], unique = true)]
)
data class FavoriteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemType: String, // AYAH, HADITH, DUA, TASBIHAT, CEVSEN, ESMAUL_HUSNA
    val itemId: String,
    val title: String,
    val arabicText: String = "",
    val meaning: String = "",
    val source: String = "",
    val category: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hatim_progress")
data class HatimProgressEntity(
    @PrimaryKey val id: String, // "surah_1".."surah_114" or "page_1".."page_604"
    val type: String, // "SURAH" or "PAGE"
    val number: Int, // 1..114 or 1..604
    val isRead: Boolean = true,
    val completedAt: Long = System.currentTimeMillis()
)



