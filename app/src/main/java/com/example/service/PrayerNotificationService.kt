package com.example.service

import android.app.Service
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.util.Log
import com.example.util.NotificationHelper
import com.example.util.PrayerAlarmScheduler

class PrayerNotificationService : Service() {

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent == null) {
            stopSelf()
            return START_NOT_STICKY
        }

        val prayerKey = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY) ?: return START_NOT_STICKY
        val displayName = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_DISPLAY_NAME) ?: "İbadet Vakti"
        val offsetMinutes = intent.getIntExtra(PrayerAlarmScheduler.EXTRA_OFFSET_MINUTES, 0)
        val soundEnabled = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_SOUND_ENABLED, true)
        val vibrationEnabled = intent.getBooleanExtra(PrayerAlarmScheduler.EXTRA_VIBRATION_ENABLED, true)

        Log.d("PrayerNotificationSvc", "Starting foreground service for $prayerKey")

        NotificationHelper.createNotificationChannels(this)

        val notification = NotificationHelper.buildNotification(
            context = this,
            prayerKey = prayerKey,
            displayName = displayName,
            offsetMinutes = offsetMinutes,
            soundEnabled = soundEnabled,
            vibrationEnabled = vibrationEnabled
        )

        val notificationId = Math.abs(prayerKey.hashCode()) % 50000 + 1000

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            } else {
                startForeground(notificationId, notification)
            }
        } catch (e: Exception) {
            Log.e("PrayerNotificationSvc", "Error starting foreground", e)
            val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
            nm.notify(notificationId, notification)
        }

        if (soundEnabled) {
            NotificationHelper.playWhatsAppChimeSound(this)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            stopForeground(STOP_FOREGROUND_DETACH)
        } else {
            @Suppress("DEPRECATION")
            stopForeground(false)
        }
        stopSelf()

        return START_NOT_STICKY
    }
}
