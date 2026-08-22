package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase


@Database(
    entities = [
        WorshipProgressEntity::class,
        CustomWorshipEntity::class,
        DhikrEntity::class,
        PrayerNotificationEntity::class,
        KazaEntity::class,
        FavoriteEntity::class,
        HatimProgressEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun worshipDao(): WorshipDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                try {
                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "muslumanin_bir_gunu_db"
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    
                    .build()
                    INSTANCE = instance
                    instance
                } catch (e: Exception) {
                    try {
                        INSTANCE?.close()
                    } catch (_: Exception) {}
                    INSTANCE = null
                    try {
                        context.deleteDatabase("muslumanin_bir_gunu_db")
                        context.deleteDatabase("muslumanin_bir_gunu_db-journal")
                        context.deleteDatabase("muslumanin_bir_gunu_db-wal")
                        context.getDatabasePath("muslumanin_bir_gunu_db").delete()
                        context.getDatabasePath("muslumanin_bir_gunu_db-journal").delete()
                        context.getDatabasePath("muslumanin_bir_gunu_db-wal").delete()
                    } catch (_: Exception) {}

                    val instance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "muslumanin_bir_gunu_db"
                    )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    
                    .build()
                    INSTANCE = instance
                    instance
                }
            }
        }
    }
}
