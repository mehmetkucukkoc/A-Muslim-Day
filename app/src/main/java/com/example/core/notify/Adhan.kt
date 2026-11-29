package com.example.core.notify

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.PowerManager
import android.provider.OpenableColumns
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.core.i18n.AppLanguage
import java.io.File

/** What the user chose for the call to prayer. Stored on the phone only. */
object AdhanSettings {
    private const val PREFS = "core_adhan"
    private const val FILE_NAME = "adhan_audio"

    /** The five prayers whose start can play the adhan (rule ids of the planner). */
    val PRAYERS = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")

    fun enabled(context: Context): Boolean = prefs(context).getBoolean("enabled", false)
    fun setEnabled(context: Context, value: Boolean) = prefs(context).edit().putBoolean("enabled", value).apply()

    fun includeFajr(context: Context): Boolean = prefs(context).getBoolean("fajr", true)
    fun setIncludeFajr(context: Context, value: Boolean) = prefs(context).edit().putBoolean("fajr", value).apply()

    /** Display name of the audio file the user picked, or null for the phone's alarm sound. */
    fun soundName(context: Context): String? = prefs(context).getString("sound_name", null)?.takeIf { audioFile(context).exists() }

    fun audioFile(context: Context): File = File(context.applicationContext.filesDir, FILE_NAME)

    /** Copies the picked file into the app's own storage so it keeps working after a restart. */
    fun importAudio(context: Context, uri: Uri): Boolean = runCatching {
        val resolver = context.contentResolver
        val name = resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        } ?: "adhan"
        resolver.openInputStream(uri)?.use { input ->
            audioFile(context).outputStream().use { input.copyTo(it) }
        } ?: return false
        prefs(context).edit().putString("sound_name", name).remove("preset").apply()
        true
    }.getOrElse {
        Log.w("AdhanSettings", "Import failed", it)
        false
    }

    fun clearAudio(context: Context) {
        audioFile(context).delete()
        prefs(context).edit().remove("sound_name").remove("preset").apply()
    }

    /**
     * Ready-made recordings with open licences, hosted on Wikimedia Commons. They are downloaded
     * only when the user picks one, so the app itself stays small. [credit] is shown in the app
     * because CC BY-SA requires attribution.
     */
    enum class Preset(val label: String, val url: String, val credit: String) {
        CLASSIC(
            "Adhan · Classic",
            "https://upload.wikimedia.org/wikipedia/commons/b/b0/Beautiful_adhan.ogg",
            "“Beautiful adhan” — Adam-synagda, CC0, Wikimedia Commons"
        ),
        AAQIB(
            "Adhan · Aaqib Azeez",
            "https://upload.wikimedia.org/wikipedia/commons/7/7d/The_Adhan_-_Muslim_Call_to_Prayer_-_Aaqib_Azeez.mp3",
            "“The Adhan” — Aaqib Azeez, uploaded by Atcovi, CC BY-SA 4.0, Wikimedia Commons"
        ),
        LONG(
            "Adhan · Long",
            "https://upload.wikimedia.org/wikipedia/commons/8/86/Azan.ogg",
            "“Azan” — Andrewler, CC BY-SA 4.0, Wikimedia Commons"
        )
    }

    fun preset(context: Context): Preset? =
        prefs(context).getString("preset", null)?.let { id -> Preset.values().firstOrNull { it.name == id } }
            ?.takeIf { audioFile(context).exists() }

    /** Downloads a ready-made recording into the app's storage. Network work: call off the main thread. */
    fun downloadPreset(context: Context, preset: Preset): Boolean {
        var conn: java.net.HttpURLConnection? = null
        val tmp = File(context.applicationContext.filesDir, "$FILE_NAME.part")
        return try {
            conn = java.net.URL(preset.url).openConnection() as java.net.HttpURLConnection
            conn.connectTimeout = 10_000
            conn.readTimeout = 20_000
            // Wikimedia asks every client to identify itself.
            conn.setRequestProperty("User-Agent", "AMuslimsDay/1.0 (Android; https://play.google.com)")
            if (conn.responseCode != 200) return false
            conn.inputStream.use { input -> tmp.outputStream().use { input.copyTo(it) } }
            if (tmp.length() < 10_000) { tmp.delete(); return false }
            val target = audioFile(context)
            target.delete()
            if (!tmp.renameTo(target)) return false
            prefs(context).edit().putString("sound_name", preset.label).putString("preset", preset.name).apply()
            true
        } catch (e: Exception) {
            Log.w("AdhanSettings", "Preset download failed", e)
            tmp.delete()
            false
        } finally {
            conn?.disconnect()
        }
    }

    /** Whether a reminder with this rule id should start the adhan instead of a plain notification. */
    fun appliesTo(context: Context, ruleId: String): Boolean =
        enabled(context) && ruleId in PRAYERS && (ruleId != "fajr" || includeFajr(context))

    private fun prefs(context: Context) = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}

/**
 * Plays the adhan when a prayer time begins. It runs as a short media-playback foreground service
 * because the recitation lasts a few minutes and must keep playing with the screen off; the
 * notification shows the prayer and a Stop button.
 */
class AdhanService : Service() {

    private var player: MediaPlayer? = null
    private val handler = Handler(Looper.getMainLooper())
    private val stopper = Runnable { stopSelf() }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(AppLanguage.wrap(newBase))

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        val title = intent?.getIntExtra(EXTRA_TITLE, 0)?.takeIf { it != 0 } ?: R.string.adhan_test_title
        val detail = intent?.getIntExtra(EXTRA_DETAIL, 0) ?: 0
        val notification = buildNotification(title, detail)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } catch (e: Exception) {
            Log.w("AdhanService", "Cannot start in foreground", e)
            stopSelf()
            return START_NOT_STICKY
        }
        play()
        handler.removeCallbacks(stopper)
        handler.postDelayed(stopper, MAX_MILLIS)
        return START_NOT_STICKY
    }

    private fun play() {
        player?.release()
        val file = AdhanSettings.audioFile(this)
        val custom = file.exists() && AdhanSettings.soundName(this) != null
        val source: Uri = if (custom) Uri.fromFile(file) else
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        player = runCatching {
            MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setWakeMode(this@AdhanService, PowerManager.PARTIAL_WAKE_LOCK)
                setDataSource(this@AdhanService, source)
                // The phone's alarm tone is short, so it repeats for a little while; a real adhan plays once.
                isLooping = !custom
                setOnCompletionListener { stopSelf() }
                setOnErrorListener { _, _, _ -> stopSelf(); true }
                prepare()
                start()
            }
        }.onFailure { Log.w("AdhanService", "Playback failed", it) }.getOrNull()
        if (player == null) stopSelf()
        else if (!custom) {
            handler.postDelayed({ stopSelf() }, ALARM_TONE_MILLIS)
        }
    }

    private fun buildNotification(title: Int, detail: Int): Notification {
        createChannel(this)
        val open = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stop = PendingIntent.getService(
            this, 1, Intent(this, AdhanService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        return NotificationCompat.Builder(this, CHANNEL)
            .setSmallIcon(R.drawable.ic_notification_mosque)
            .setContentTitle(getString(title))
            .apply { if (detail != 0) setContentText(getString(detail)) else setContentText(getString(R.string.adhan_playing)) }
            .setContentIntent(open)
            .setDeleteIntent(stop)
            .addAction(0, getString(R.string.adhan_stop), stop)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        runCatching { player?.stop() }
        player?.release()
        player = null
        super.onDestroy()
    }

    companion object {
        const val CHANNEL = "core_adhan"
        private const val ACTION_STOP = "com.example.core.ADHAN_STOP"
        private const val EXTRA_TITLE = "title"
        private const val EXTRA_DETAIL = "detail"
        private const val NOTIFICATION_ID = 7_000_001
        private const val MAX_MILLIS = 6 * 60 * 1000L
        private const val ALARM_TONE_MILLIS = 40 * 1000L

        fun createChannel(context: Context) {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
            val nm = context.getSystemService(NotificationManager::class.java) ?: return
            // Silent channel: the service plays the sound itself.
            val channel = NotificationChannel(CHANNEL, context.getString(R.string.channel_adhan), NotificationManager.IMPORTANCE_HIGH)
            channel.setSound(null, null)
            nm.createNotificationChannel(channel)
        }

        /** Returns false if Android refused to start it, so the caller can fall back to a notification. */
        fun start(context: Context, title: Int, detail: Int): Boolean = runCatching {
            val intent = Intent(context, AdhanService::class.java)
                .putExtra(EXTRA_TITLE, title)
                .putExtra(EXTRA_DETAIL, detail)
            ContextCompat.startForegroundService(context, intent)
            true
        }.getOrElse {
            Log.w("AdhanService", "Start refused", it)
            false
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, AdhanService::class.java))
        }
    }
}
