package com.example

import android.app.Application
import android.content.Context
import android.util.Log
import com.google.android.gms.ads.MobileAds
import java.io.File

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        MobileAds.initialize(this)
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
    }
}