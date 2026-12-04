package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.work.WorkManager

import java.io.File

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // The app carries no ads; nothing to initialise here.
        Log.i("AppStartup", "MyApplication: onCreate started")
        
        val oldHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            val stackTrace = Log.getStackTraceString(throwable)
            Log.e("AppCrash", "FATAL UNCAUGHT EXCEPTION in thread ${thread.name}", throwable)
            try {
                val file = File(getExternalFilesDir(null), "crash.log")
                file.appendText("\n--- CRASH ---\n" + stackTrace)
                
                val prefs = getSharedPreferences("CrashPrefs", Context.MODE_PRIVATE)
                prefs.edit().putString("LAST_CRASH", stackTrace).commit()
            } catch (e: Exception) {
                Log.e("AppCrash", "Failed to write crash log to file", e)
            }
            oldHandler?.uncaughtException(thread, throwable)
        }
        
        Log.i("AppStartup", "MyApplication: UncaughtExceptionHandler initialized")

        try {
            // The old background location worker is gone; cancel it on devices that still have it.
            WorkManager.getInstance(this).cancelUniqueWork("DynamicPrayerLocationUpdate")
        } catch (e: Exception) {
            Log.e("AppStartup", "MyApplication: Failed to cancel old worker", e)
        }
        com.example.core.notify.ReminderScheduler.createChannels(this)
        com.example.core.notify.ReminderScheduler.rescheduleAll(this)
        // Automatic backup (every 24 hours at midnight unless the user chose otherwise).
        runCatching { com.example.core.ui.AutoBackup.schedule(this) }

    }
}