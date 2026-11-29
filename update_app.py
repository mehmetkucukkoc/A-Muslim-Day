with open("app/src/main/java/com/example/MyApplication.kt", "r") as f:
    c = f.read()

import_stmt = "import androidx.work.PeriodicWorkRequestBuilder\nimport androidx.work.WorkManager\nimport androidx.work.ExistingPeriodicWorkPolicy\nimport java.util.concurrent.TimeUnit\nimport com.example.util.LocationUpdateWorker\n"
if "import androidx.work" not in c:
    c = c.replace("import android.util.Log", "import android.util.Log\n" + import_stmt)

schedule_stmt = """
        try {
            val locationWorkRequest = PeriodicWorkRequestBuilder<LocationUpdateWorker>(
                12, TimeUnit.HOURS, // Run every 12 hours
                1, TimeUnit.HOURS
            ).build()
            
            WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "DynamicPrayerLocationUpdate",
                ExistingPeriodicWorkPolicy.UPDATE, // Update existing, or KEEP
                locationWorkRequest
            )
            Log.i("AppStartup", "MyApplication: Scheduled LocationUpdateWorker")
        } catch (e: Exception) {
            Log.e("AppStartup", "MyApplication: Failed to schedule WorkManager", e)
        }
"""
c = c.replace("Log.i(\"AppStartup\", \"MyApplication: UncaughtExceptionHandler initialized\")", "Log.i(\"AppStartup\", \"MyApplication: UncaughtExceptionHandler initialized\")\n" + schedule_stmt)

with open("app/src/main/java/com/example/MyApplication.kt", "w") as f:
    f.write(c)
