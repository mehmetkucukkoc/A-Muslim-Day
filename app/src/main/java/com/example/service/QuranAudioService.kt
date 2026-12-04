package com.example.service

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaMetadata
import android.media.MediaPlayer
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import android.os.IBinder
import com.example.MainActivity
import com.example.R
import com.example.util.QuranQari
import com.example.util.QuranCatalog
import com.example.core.i18n.AppLanguage

class QuranAudioService : Service() {

    companion object {
        const val ACTION_PLAY = "action_play"
        const val ACTION_PAUSE = "action_pause"
        const val ACTION_NEXT = "action_next"
        const val ACTION_PREV = "action_prev"
        const val ACTION_STOP = "action_stop"
        const val ACTION_START_NEW = "action_start_new"
        
        const val EXTRA_SURAH = "extra_surah"
        const val EXTRA_VERSE = "extra_verse"
    }

    private var mediaPlayer: MediaPlayer? = null
    private lateinit var mediaSession: MediaSession
    private val CHANNEL_ID = "quran_audio_channel"

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        mediaSession = MediaSession(this, "QuranAudioService").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() { handlePlay() }
                override fun onPause() { handlePause() }
                override fun onSkipToNext() { handleNext() }
                override fun onSkipToPrevious() { handlePrev() }
                override fun onStop() { handleStop() }
                override fun onCustomAction(action: String, extras: android.os.Bundle?) { if (action == ACTION_STOP) handleStop() }
            })
            isActive = true
        }

        QuranAudioPlayer.playAction = { surah, verse ->
            val intent = Intent(this, QuranAudioService::class.java).apply {
                action = ACTION_START_NEW
                putExtra(EXTRA_SURAH, surah)
                putExtra(EXTRA_VERSE, verse)
            }
            startService(intent)
        }
        QuranAudioPlayer.pauseAction = { handlePause() }
        QuranAudioPlayer.resumeAction = { handlePlay() }
        QuranAudioPlayer.stopAction = { handleStop() }
        QuranAudioPlayer.nextAction = { handleNext() }
        QuranAudioPlayer.prevAction = { handlePrev() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_NEW -> {
                val surah = intent.getIntExtra(EXTRA_SURAH, 1)
                val verse = intent.getIntExtra(EXTRA_VERSE, 1)
                startNewAudio(surah, verse)
            }
            ACTION_PLAY -> handlePlay()
            ACTION_PAUSE -> handlePause()
            ACTION_NEXT -> handleNext()
            ACTION_PREV -> handlePrev()
            ACTION_STOP -> handleStop()
        }
        return START_NOT_STICKY
    }

    private fun startNewAudio(surahNumber: Int, verseNum: Int) {
        val qari = QuranAudioPlayer.qari.value
        val audioUrl = qari.getAudioUrl(surahNumber, verseNum)
        
        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
            
            QuranAudioPlayer.isLoading.value = true
            QuranAudioPlayer.currentSurah.value = surahNumber
            QuranAudioPlayer.currentVerse.value = verseNum

            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(audioUrl)
                setOnPreparedListener { mp ->
                    QuranAudioPlayer.isLoading.value = false
                    QuranAudioPlayer.isPlaying.value = true
                    mp.start()
                    updateNotification()
                }
                setOnCompletionListener {
                    handleNext()
                }
                setOnErrorListener { _, _, _ ->
                    QuranAudioPlayer.isLoading.value = false
                    QuranAudioPlayer.isPlaying.value = false
                    true
                }
                prepareAsync()
            }
            updateNotification()
        } catch (e: Exception) {
            e.printStackTrace()
            QuranAudioPlayer.isLoading.value = false
            QuranAudioPlayer.isPlaying.value = false
        }
    }

    private fun handlePlay() {
        mediaPlayer?.let {
            if (!it.isPlaying) {
                it.start()
                QuranAudioPlayer.isPlaying.value = true
                updateNotification()
            }
        }
    }

    private fun handlePause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                QuranAudioPlayer.isPlaying.value = false
                updateNotification()
            }
        }
    }

    private fun handleNext() {
        val currentSurah = QuranAudioPlayer.currentSurah.value ?: return
        val currentVerse = QuranAudioPlayer.currentVerse.value ?: return
        
        val surahs = QuranCatalog.surahs
        val surahInfo = surahs.firstOrNull { it.number == currentSurah } ?: return
        
        val nextVerse = currentVerse + 1
        if (nextVerse <= surahInfo.verseCount) {
            startNewAudio(currentSurah, nextVerse)
        } else {
            val currentSurahIndex = surahs.indexOfFirst { it.number == currentSurah }
            if (currentSurahIndex != -1 && currentSurahIndex < surahs.size - 1) {
                val nextSurah = surahs[currentSurahIndex + 1]
                startNewAudio(nextSurah.number, 1)
            } else {
                handleStop()
            }
        }
    }

    private fun handlePrev() {
        val currentSurah = QuranAudioPlayer.currentSurah.value ?: return
        val currentVerse = QuranAudioPlayer.currentVerse.value ?: return
        
        val prevVerse = currentVerse - 1
        if (prevVerse >= 1) {
            startNewAudio(currentSurah, prevVerse)
        } else {
            val surahs = QuranCatalog.surahs
            val currentSurahIndex = surahs.indexOfFirst { it.number == currentSurah }
            if (currentSurahIndex > 0) {
                val prevSurah = surahs[currentSurahIndex - 1]
                startNewAudio(prevSurah.number, prevSurah.verseCount)
            }
        }
    }

    private fun handleStop() {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        QuranAudioPlayer.isPlaying.value = false
        QuranAudioPlayer.isLoading.value = false
        // Closing ends the session: the player bar in the app goes away too.
        QuranAudioPlayer.currentSurah.value = null
        QuranAudioPlayer.currentVerse.value = null
        stopForeground(true)
        stopSelf()
    }

        @android.annotation.SuppressLint("NewApi")
    private fun updateNotification() {
        val surahNumber = QuranAudioPlayer.currentSurah.value ?: 1
        val verseNumber = QuranAudioPlayer.currentVerse.value ?: 1
        val isPlaying = QuranAudioPlayer.isPlaying.value
        val surahInfo = QuranCatalog.surahs.firstOrNull { it.number == surahNumber }
        
        val ctx = AppLanguage.wrap(this)
        val rtl = ctx.resources.configuration.locales[0].language in setOf("ar", "ur", "fa")
        val title = surahInfo?.let { if (rtl) it.nameArabic else it.nameTurkish } ?: ctx.getString(R.string.tab_quran)
        val subtitle = ctx.getString(R.string.q_verse_fmt, verseNumber)

        mediaSession.setMetadata(
            MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, subtitle)
                .build()
        )

        val state = if (isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        mediaSession.setPlaybackState(
            PlaybackState.Builder()
                .setState(state, 0, 1f)
                .setActions(PlaybackState.ACTION_PLAY or PlaybackState.ACTION_PAUSE or PlaybackState.ACTION_SKIP_TO_NEXT or PlaybackState.ACTION_SKIP_TO_PREVIOUS or PlaybackState.ACTION_STOP)
                // Newer Android media controls only show the session's own buttons: a "Close" one ends playback.
                .addCustomAction(PlaybackState.CustomAction.Builder(ACTION_STOP, ctx.getString(R.string.q_close), android.R.drawable.ic_menu_close_clear_cancel).build())
                .build()
        )

        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val playPauseAction = if (isPlaying) {
            Notification.Action.Builder(
                android.R.drawable.ic_media_pause, ctx.getString(R.string.q_pause),
                PendingIntent.getService(this, 1, Intent(this, QuranAudioService::class.java).apply { action = ACTION_PAUSE }, PendingIntent.FLAG_IMMUTABLE)
            ).build()
        } else {
            Notification.Action.Builder(
                android.R.drawable.ic_media_play, ctx.getString(R.string.q_play),
                PendingIntent.getService(this, 2, Intent(this, QuranAudioService::class.java).apply { action = ACTION_PLAY }, PendingIntent.FLAG_IMMUTABLE)
            ).build()
        }

        val prevAction = Notification.Action.Builder(
            android.R.drawable.ic_media_previous, ctx.getString(R.string.q_prev),
            PendingIntent.getService(this, 3, Intent(this, QuranAudioService::class.java).apply { action = ACTION_PREV }, PendingIntent.FLAG_IMMUTABLE)
        ).build()

        val nextAction = Notification.Action.Builder(
            android.R.drawable.ic_media_next, ctx.getString(R.string.q_next),
            PendingIntent.getService(this, 4, Intent(this, QuranAudioService::class.java).apply { action = ACTION_NEXT }, PendingIntent.FLAG_IMMUTABLE)
        ).build()

        val stopAction = Notification.Action.Builder(
            android.R.drawable.ic_menu_close_clear_cancel, ctx.getString(R.string.q_stop),
            PendingIntent.getService(this, 5, Intent(this, QuranAudioService::class.java).apply { action = ACTION_STOP }, PendingIntent.FLAG_IMMUTABLE)
        ).build()

        val notification = Notification.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(subtitle)
            .setContentIntent(pendingIntent)
            .setDeleteIntent(PendingIntent.getService(this, 5, Intent(this, QuranAudioService::class.java).apply { action = ACTION_STOP }, PendingIntent.FLAG_IMMUTABLE))
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .addAction(prevAction)
            .addAction(playPauseAction)
            .addAction(nextAction)
            .addAction(stopAction)
            .setStyle(
                Notification.MediaStyle()
                    .setMediaSession(mediaSession.sessionToken)
                    .setShowActionsInCompactView(1, 2, 3)
            )
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
        } else {
            startForeground(1, notification)
        }
        // While paused the notification can be swiped away, which closes the player (delete intent).
        if (!isPlaying) stopForeground(Service.STOP_FOREGROUND_DETACH)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val name = AppLanguage.wrap(this).getString(R.string.q_recitation_channel)
            val channel = NotificationChannel(
                CHANNEL_ID,
                name,
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = name
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        handleStop()
        mediaSession.release()
    }
}
