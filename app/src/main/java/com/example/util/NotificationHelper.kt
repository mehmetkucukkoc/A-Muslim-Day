package com.example.util

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

object NotificationHelper {

    const val CHANNEL_ID_PRAYER = "prayer_times_channel_v2"
    const val CHANNEL_ID_FASTING = "fasting_reminders_channel_v2"
    const val CHANNEL_ID_WORSHIP = "worship_reminders_channel_v2"
    const val CHANNEL_ID_SPECIAL = "special_days_channel_v2"

    private val defaultSoundUri: Uri by lazy {
        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
    }

    private val audioAttributes: AudioAttributes by lazy {
        try {
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        } catch (_: Exception) {
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        }
    }

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager: NotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            // 1. Namaz & Ezan Kanalı (Yüksek Öncelikli, Sesli ve Titreşimli)
            val prayerChannel = NotificationChannel(
                CHANNEL_ID_PRAYER,
                "Ezan ve Vakit Namazları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Ezan vakti girdiğinde ve öncesinde bildirimler ve sesli uyarılar"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 300, 150, 300)
                setSound(defaultSoundUri, audioAttributes)
            }

            // 2. Oruç & Sahur & İftar Kanalı
            val fastingChannel = NotificationChannel(
                CHANNEL_ID_FASTING,
                "Oruç, Sahur ve İftar Hatırlatıcıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Sahur uyandırmaları, iftar vakti ve sünnet oruç bildirimleri"
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 350, 150, 350)
                setSound(defaultSoundUri, audioAttributes)
            }

            // 3. Günlük İbadet & Dua & Zikir Kanalı
            val worshipChannel = NotificationChannel(
                CHANNEL_ID_WORSHIP,
                "Dua, Zikir ve Günlük Ezkâr",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Sabah-akşam tesbihatı, teheccüd ve günlük ibadet hatırlatmaları"
                enableVibration(true)
                setSound(defaultSoundUri, audioAttributes)
            }

            // 4. Cuma ve Mübarek Günler Kanalı
            val specialChannel = NotificationChannel(
                CHANNEL_ID_SPECIAL,
                "Cuma ve Mübarek Gün Hatırlatıcıları",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Cuma namazı, Kehf suresi, salavat ve özel ibadet çağrıları"
                enableVibration(true)
                setSound(defaultSoundUri, audioAttributes)
            }

            notificationManager.createNotificationChannel(prayerChannel)
            notificationManager.createNotificationChannel(fastingChannel)
            notificationManager.createNotificationChannel(worshipChannel)
            notificationManager.createNotificationChannel(specialChannel)
        }
    }

    /**
     * WhatsApp / iOS tarzı berrak, tatlı kristal bildirim tonu ("Ting-Ting" Chime)
     */
        fun playWhatsAppChimeSound(context: Context) {
        Thread {
            try {
                val sampleRate = 44100
                val durationSec = 0.32
                val numSamples = (sampleRate * durationSec).toInt()
                val samples = ShortArray(numSamples)
                val tSplit = (numSamples * 0.42).toInt()

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val freq = if (i < tSplit) 1318.51 else 1975.53
                    val noteTime = if (i < tSplit) t else (i - tSplit).toDouble() / sampleRate
                    val decay = Math.exp(-noteTime * 14.0)
                    val wave = 0.85 * Math.sin(2.0 * Math.PI * freq * t) + 0.15 * Math.sin(4.0 * Math.PI * freq * t)
                    val value = wave * decay
                    samples[i] = (value.coerceIn(-1.0, 1.0) * 26000).toInt().toShort()
                }

                val minBufSize = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val bufferSize = Math.max(samples.size * 2, minBufSize)

                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                Thread.sleep(400)
                try {
                    track.stop()
                    track.release()
                } catch (_: Exception) {}
            } catch (e: Throwable) {
                // Ignore audio errors silently to never crash
            }
        }.start()
    }

    fun getNotificationContent(
        prayerKey: String,
        displayName: String,
        offsetMinutes: Int,
        context: Context? = null,
        languageCode: String? = null
    ): Pair<String, String> {
        val lang = languageCode
            ?: context?.getSharedPreferences("app_settings_prefs", Context.MODE_PRIVATE)?.getString("app_language", "en")
            ?: "en"
        val upperKey = prayerKey.uppercase().trim()
        val strings = com.example.ui.theme.getStringsForLanguage(lang)
        val prayerDisplay = com.example.ui.theme.getNotificationDisplayName(upperKey, displayName, strings)

        val title = when (lang) {
            "en" -> {
                if (offsetMinutes == 0) {
                    when {
                        upperKey in listOf("FAJR", "IMSAK", "SABAH") -> "🕌 Fajr Prayer Time Started"
                        upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> "☀️ Sunrise (Ishraq Time)"
                        upperKey in listOf("DUHA", "KUSLUK") -> "🌤️ Duha (Forenoon) Prayer Time"
                        upperKey in listOf("DHUHR", "OGLE") -> "🕌 Dhuhr Adhan is Calling"
                        upperKey in listOf("ASR", "IKINDI") -> "🕌 Asr Prayer Time Started"
                        upperKey in listOf("MAGHRIB", "AKSAM") -> "🕌 Maghrib Adhan is Calling"
                        upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") || upperKey.contains("IFTAR") -> "🌙 Iftar Time (Breaking Fast)"
                        upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") || upperKey.contains("SAHUR") -> "🥘 Suhoor & Imsak Time"
                        upperKey in listOf("AWWABIN", "EVVABIN") -> "🌆 Awwabin Prayer Time"
                        upperKey in listOf("ISHA", "YATSI") -> "🕌 Isha & Witr Prayer Time"
                        upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "🌙 Tahajjud & Vigil Time"
                        upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "🌿 Recommended Sunnah Fasting"
                        upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "🕌 Blessed Friday & Surah Al-Kahf"
                        upperKey == "MORNING_DHIKR" -> "📿 Morning Adhkar & Daily Ayah"
                        upperKey == "EVENING_DHIKR" -> "📿 Evening Adhkar & Self-Reflection"
                        upperKey == "NIGHT_MULK" -> "📖 Recitation of Surah Al-Mulk Before Sleep"
                        else -> "🕌 $prayerDisplay Time"
                    }
                } else {
                    when {
                        upperKey in listOf("FAJR", "IMSAK", "SABAH") -> "⏳ $offsetMinutes min until Fajr"
                        upperKey in listOf("DHUHR", "OGLE") -> "⏳ $offsetMinutes min until Dhuhr"
                        upperKey in listOf("ASR", "IKINDI") -> "⏳ $offsetMinutes min until Asr"
                        upperKey in listOf("MAGHRIB", "AKSAM") -> "⏳ $offsetMinutes min until Maghrib"
                        upperKey in listOf("ISHA", "YATSI") -> "⏳ $offsetMinutes min until Isha"
                        upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR") || upperKey.contains("IFTAR") -> "⏳ $offsetMinutes min until Iftar"
                        upperKey in listOf("SAHUR", "FASTING_SAHUR") || upperKey.contains("SAHUR") -> "⏳ $offsetMinutes min until Suhoor / Fajr"
                        upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "⏳ $offsetMinutes min until Friday Prayer"
                        upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "⏳ $offsetMinutes min until Tahajjud"
                        upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "🌿 Tomorrow is Sunnah Fasting Day"
                        else -> "⏳ $offsetMinutes min until $prayerDisplay"
                    }
                }
            }
            "ar" -> {
                if (offsetMinutes == 0) {
                    when {
                        upperKey in listOf("FAJR", "IMSAK", "SABAH") -> "🕌 حان وقت صلاة الفجر"
                        upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> "☀️ أشرقت الشمس (وقت الإشراق)"
                        upperKey in listOf("DUHA", "KUSLUK") -> "🌤️ حان وقت صلاة الضحى"
                        upperKey in listOf("DHUHR", "OGLE") -> "🕌 حان وقت صلاة الظهر"
                        upperKey in listOf("ASR", "IKINDI") -> "🕌 حان وقت صلاة العصر"
                        upperKey in listOf("MAGHRIB", "AKSAM") -> "🕌 حان وقت صلاة المغرب"
                        upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") || upperKey.contains("IFTAR") -> "🌙 حان موعد الإفطار (تقبل الله صيامكم)"
                        upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") || upperKey.contains("SAHUR") -> "🥘 وقت السحور والإمساك"
                        upperKey in listOf("AWWABIN", "EVVABIN") -> "🌆 وقت صلاة الأوابين"
                        upperKey in listOf("ISHA", "YATSI") -> "🕌 حان وقت صلاة العشاء والوتر"
                        upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "🌙 وقت التهجد والأسحار"
                        upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "🌿 صيام سنة مستحب"
                        upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "🕌 جمعة مباركة وقراءة سورة الكهف"
                        upperKey == "MORNING_DHIKR" -> "📿 أذكار الصباح وآية اليوم"
                        upperKey == "EVENING_DHIKR" -> "📿 أذكار المساء والمحاسبة"
                        upperKey == "NIGHT_MULK" -> "📖 تلاوة سورة الملك قبل النوم"
                        else -> "🕌 حان وقت $prayerDisplay"
                    }
                } else {
                    when {
                        upperKey in listOf("FAJR", "IMSAK", "SABAH") -> "⏳ بقي $offsetMinutes دقيقة على صلاة الفجر"
                        upperKey in listOf("DHUHR", "OGLE") -> "⏳ بقي $offsetMinutes دقيقة على صلاة الظهر"
                        upperKey in listOf("ASR", "IKINDI") -> "⏳ بقي $offsetMinutes دقيقة على صلاة العصر"
                        upperKey in listOf("MAGHRIB", "AKSAM") -> "⏳ بقي $offsetMinutes دقيقة على صلاة المغرب"
                        upperKey in listOf("ISHA", "YATSI") -> "⏳ بقي $offsetMinutes دقيقة على صلاة العشاء"
                        upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR") || upperKey.contains("IFTAR") -> "⏳ بقي $offsetMinutes دقيقة على موعد الإفطار"
                        upperKey in listOf("SAHUR", "FASTING_SAHUR") || upperKey.contains("SAHUR") -> "⏳ بقي $offsetMinutes دقيقة على الإمساك"
                        upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "⏳ بقي $offsetMinutes دقيقة على صلاة الجمعة"
                        upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "⏳ بقي $offsetMinutes دقيقة على وقت التهجد"
                        upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "🌿 غداً يوم صيام مسنون"
                        else -> "⏳ بقي $offsetMinutes دقيقة على $prayerDisplay"
                    }
                }
            }
            "id" -> {
                if (offsetMinutes == 0) {
                    when {
                        upperKey in listOf("FAJR", "IMSAK", "SABAH") -> "🕌 Waktu Sholat Subuh Telah Masuk"
                        upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> "☀️ Matahari Terbit (Waktu Isyraq)"
                        upperKey in listOf("DUHA", "KUSLUK") -> "🌤️ Waktu Sholat Dhuha"
                        upperKey in listOf("DHUHR", "OGLE") -> "🕌 Adzan Dzuhur Berkumandang"
                        upperKey in listOf("ASR", "IKINDI") -> "🕌 Waktu Sholat Ashar Telah Masuk"
                        upperKey in listOf("MAGHRIB", "AKSAM") -> "🕌 Adzan Maghrib Berkumandang"
                        upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") || upperKey.contains("IFTAR") -> "🌙 Waktu Buka Puasa Telah Tiba"
                        upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") || upperKey.contains("SAHUR") -> "🥘 Waktu Sahur & Imsak"
                        upperKey in listOf("AWWABIN", "EVVABIN") -> "🌆 Waktu Sholat Awwabin"
                        upperKey in listOf("ISHA", "YATSI") -> "🕌 Waktu Sholat Isya & Witir"
                        upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "🌙 Waktu Sholat Tahajud"
                        upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "🌿 Anjuran Puasa Sunnah"
                        upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "🕌 Jumat Berkah & Surah Al-Kahfi"
                        upperKey == "MORNING_DHIKR" -> "📿 Dzikir Pagi & Ayat Hari Ini"
                        upperKey == "EVENING_DHIKR" -> "📿 Dzikir Petang & Muhasabah"
                        upperKey == "NIGHT_MULK" -> "📖 Membaca Surah Al-Mulk Sebelum Tidur"
                        else -> "🕌 Waktu $prayerDisplay Telah Masuk"
                    }
                } else {
                    when {
                        upperKey in listOf("FAJR", "IMSAK", "SABAH") -> "⏳ $offsetMinutes menit menuju Adzan Subuh"
                        upperKey in listOf("DHUHR", "OGLE") -> "⏳ $offsetMinutes menit menuju Adzan Dzuhur"
                        upperKey in listOf("ASR", "IKINDI") -> "⏳ $offsetMinutes menit menuju Adzan Ashar"
                        upperKey in listOf("MAGHRIB", "AKSAM") -> "⏳ $offsetMinutes menit menuju Adzan Maghrib"
                        upperKey in listOf("ISHA", "YATSI") -> "⏳ $offsetMinutes menit menuju Adzan Isya"
                        upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR") || upperKey.contains("IFTAR") -> "⏳ $offsetMinutes menit menuju Buka Puasa"
                        upperKey in listOf("SAHUR", "FASTING_SAHUR") || upperKey.contains("SAHUR") -> "⏳ $offsetMinutes menit menuju Imsak"
                        upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "⏳ $offsetMinutes menit menuju Sholat Jumat"
                        upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "⏳ $offsetMinutes menit menuju Waktu Tahajud"
                        upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "🌿 Besok adalah hari puasa sunnah"
                        else -> "⏳ $offsetMinutes menit menuju $prayerDisplay"
                    }
                }
            }
            "ur" -> {
                if (offsetMinutes == 0) {
                    when {
                        upperKey in listOf("FAJR", "IMSAK", "SABAH") -> "🕌 فجر کی نماز کا وقت ہو گیا"
                        upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> "☀️ طلوع آفتاب (وقت اشراق)"
                        upperKey in listOf("DUHA", "KUSLUK") -> "🌤️ چاشت (ضحیٰ) کی نماز کا وقت"
                        upperKey in listOf("DHUHR", "OGLE") -> "🕌 ظہر کی اذان کا وقت ہو گیا"
                        upperKey in listOf("ASR", "IKINDI") -> "🕌 عصر کی نماز کا وقت داخل ہو گیا"
                        upperKey in listOf("MAGHRIB", "AKSAM") -> "🕌 مغرب کی اذان کا وقت ہو گیا"
                        upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") || upperKey.contains("IFTAR") -> "🌙 افطار کا وقت ہو گیا (روزہ کشائی)"
                        upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") || upperKey.contains("SAHUR") -> "🥘 سحور اور امساک کا وقت"
                        upperKey in listOf("AWWABIN", "EVVABIN") -> "🌆 صلوٰۃ الاوابین کا وقت"
                        upperKey in listOf("ISHA", "YATSI") -> "🕌 عشاء اور وتر کی نماز کا وقت"
                        upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "🌙 تہجد اور سحر کا وقت"
                        upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "🌿 سنت روزے کی ترغیب"
                        upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "🕌 مبارک جمعہ اور سورۃ الکہف"
                        upperKey == "MORNING_DHIKR" -> "📿 صبح کے اذکار اور روزانہ کی آیت"
                        upperKey == "EVENING_DHIKR" -> "📿 شام کے اذکار اور محاسبہ"
                        upperKey == "NIGHT_MULK" -> "📖 سونے سے پہلے سورۃ الملک کی تلاوت"
                        else -> "🕌 $prayerDisplay کا وقت داخل ہو گیا"
                    }
                } else {
                    when {
                        upperKey in listOf("FAJR", "IMSAK", "SABAH") -> "⏳ فجر کی اذان میں $offsetMinutes منٹ باقی ہیں"
                        upperKey in listOf("DHUHR", "OGLE") -> "⏳ ظہر کی اذان میں $offsetMinutes منٹ باقی ہیں"
                        upperKey in listOf("ASR", "IKINDI") -> "⏳ عصر کی اذان میں $offsetMinutes منٹ باقی ہیں"
                        upperKey in listOf("MAGHRIB", "AKSAM") -> "⏳ مغرب کی اذان میں $offsetMinutes منٹ باقی ہیں"
                        upperKey in listOf("ISHA", "YATSI") -> "⏳ عشاء کی اذان میں $offsetMinutes منٹ باقی ہیں"
                        upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR") || upperKey.contains("IFTAR") -> "⏳ افطار میں $offsetMinutes منٹ باقی ہیں"
                        upperKey in listOf("SAHUR", "FASTING_SAHUR") || upperKey.contains("SAHUR") -> "⏳ امساک / سحری میں $offsetMinutes منٹ باقی ہیں"
                        upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "⏳ نماز جمعہ میں $offsetMinutes منٹ باقی ہیں"
                        upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "⏳ وقت تہجد میں $offsetMinutes منٹ باقی ہیں"
                        upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "🌿 کل سنت روزے کا دن ہے"
                        else -> "⏳ $prayerDisplay کے وقت میں $offsetMinutes منٹ باقی ہیں"
                    }
                }
            }
            else -> { // Turkish
                if (offsetMinutes == 0) {
                    when {
                        upperKey in listOf("FAJR", "IMSAK", "SABAH") -> "🕌 İmsak / Sabah Namazı Vakti Girdi"
                        upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> "☀️ Güneş Doğdu (İşrak Vakti)"
                        upperKey in listOf("DUHA", "KUSLUK") -> "🌤️ Kuşluk (Duhâ) Namazı Vakti"
                        upperKey in listOf("DHUHR", "OGLE") -> "🕌 Öğle Ezanı Okunuyor"
                        upperKey in listOf("ASR", "IKINDI") -> "🕌 İkindi Namazı Vakti Girdi"
                        upperKey in listOf("MAGHRIB", "AKSAM") -> "🕌 Akşam Ezanı Okunuyor"
                        upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") || upperKey.contains("IFTAR") -> "🌙 İftar Vakti Girdi (Oruç Açma)"
                        upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") || upperKey.contains("SAHUR") -> "🥘 Sahur & İmsak Vakti"
                        upperKey in listOf("AWWABIN", "EVVABIN") -> "🌆 Evvâbîn Namazı Vakti"
                        upperKey in listOf("ISHA", "YATSI") -> "🕌 Yatsı Namazı & Vitir Vakti Girdi"
                        upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "🌙 Teheccüd & Seher Vakti"
                        upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "🌿 Sünnet Oruç Tavsiyesi"
                        upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "🕌 Mübarek Cuma & Kehf Suresi Vakti"
                        upperKey == "MORNING_DHIKR" -> "📿 Sabah Ezkârı & Günün Âyeti"
                        upperKey == "EVENING_DHIKR" -> "📿 Akşam Ezkârı & Gün Sonu Muhasebesi"
                        upperKey == "NIGHT_MULK" -> "📖 Gece Mülk (Tebareke) Suresi Tilaveti"
                        else -> "🕌 $prayerDisplay Vakti Girdi"
                    }
                } else {
                    when {
                        upperKey in listOf("FAJR", "IMSAK", "SABAH") -> "⏳ Sabah Ezanına $offsetMinutes Dakika Kaldı"
                        upperKey in listOf("DHUHR", "OGLE") -> "⏳ Öğle Ezanına $offsetMinutes Dakika Kaldı"
                        upperKey in listOf("ASR", "IKINDI") -> "⏳ İkindi Ezanına $offsetMinutes Dakika Kaldı"
                        upperKey in listOf("MAGHRIB", "AKSAM") -> "⏳ Akşam Ezanına $offsetMinutes Dakika Kaldı"
                        upperKey in listOf("ISHA", "YATSI") -> "⏳ Yatsı Ezanına $offsetMinutes Dakika Kaldı"
                        upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR") || upperKey.contains("IFTAR") -> "⏳ İftara $offsetMinutes Dakika Kaldı"
                        upperKey in listOf("SAHUR", "FASTING_SAHUR") || upperKey.contains("SAHUR") -> "⏳ İmsak / Sahura $offsetMinutes Dakika Kaldı"
                        upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "⏳ Cuma Vaktine $offsetMinutes Dakika Kaldı"
                        upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "⏳ Seher Vaktine $offsetMinutes Dakika Kaldı"
                        upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "🌿 Yarın Sünnet Oruç Günü"
                        else -> "⏳ $prayerDisplay Vaktine $offsetMinutes Dakika Kaldı"
                    }
                }
            }
        }

        val message = when (lang) {
            "en" -> when {
                upperKey in listOf("FAJR", "IMSAK", "SABAH") -> if (offsetMinutes == 0)
                    "\"Prayer is better than sleep.\" Brighten your day by offering the Fajr prayer."
                else
                    "$offsetMinutes minutes left until Fajr. Time to rise and prepare for prayer."
                upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> "The sun has risen. You may pray 2 rakahs of Ishraq prayer after the prohibited time passes."
                upperKey in listOf("DUHA", "KUSLUK") -> "\"Two rakahs of Duha prayer suffices as charity for every joint.\" (Muslim)"
                upperKey in listOf("DHUHR", "OGLE") -> if (offsetMinutes == 0)
                    "Dhuhr prayer time has arrived. Come to prayer, come to success!"
                else
                    "$offsetMinutes minutes left until Dhuhr prayer."
                upperKey in listOf("ASR", "IKINDI") -> if (offsetMinutes == 0)
                    "\"Guard strictly your prayers, especially the middle prayer.\" (Al-Baqarah, 238)"
                else
                    "$offsetMinutes minutes left until Asr prayer."
                upperKey in listOf("MAGHRIB", "AKSAM") -> if (offsetMinutes == 0)
                    "Maghrib adhan called. Perform the Maghrib prayer on time."
                else
                    "$offsetMinutes minutes left until Maghrib prayer."
                upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") || upperKey.contains("IFTAR") -> if (offsetMinutes == 0)
                    "\"O Allah! For You I have fasted, in You I believe, and with Your provision I break my fast.\" May your fast and prayers be accepted."
                else
                    "$offsetMinutes minutes left until Iftar time. Prepare your supplications."
                upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") || upperKey.contains("SAHUR") -> if (offsetMinutes == 0)
                    "Imsak time has arrived. Time for fasting intention and Fajr prayer."
                else
                    "$offsetMinutes minutes left until Imsak. Finish your Suhoor and make intention."
                upperKey in listOf("AWWABIN", "EVVABIN") -> "Performing voluntary Awwabin prayer after Maghrib brings immense blessings."
                upperKey in listOf("ISHA", "YATSI") -> if (offsetMinutes == 0)
                    "Isha and Witr prayer time has entered. End your day in peace with prayer."
                else
                    "$offsetMinutes minutes left until Isha."
                upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "\"The best prayer after obligatory prayers is the night prayer.\" (Muslim)"
                upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "The Prophet (pbuh) recommended fasting on Mondays and Thursdays."
                upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "\"Whoever reads Surah Al-Kahf on Friday, light will shine for him between the two Fridays.\" Don't forget salawat."
                upperKey == "MORNING_DHIKR" -> "\"Verily in the remembrance of Allah do hearts find rest.\" Reflect on morning adhkar and daily ayah."
                upperKey == "EVENING_DHIKR" -> "Time to complete today's worship log, make evening duas and istighfar."
                upperKey == "NIGHT_MULK" -> "\"Surah Al-Mulk protects from the punishment of the grave.\" (Tirmidhi) Recite before sleep."
                else -> "Time for spiritual preparation for $prayerDisplay."
            }
            "ar" -> when {
                upperKey in listOf("FAJR", "IMSAK", "SABAH") -> if (offsetMinutes == 0)
                    "«الصلاة خير من النوم.» نور يومك بأداء صلاة الفجر وسنتها."
                else
                    "بقي $offsetMinutes دقيقة على أذان الفجر. حان وقت الاستيقاظ والاستعداد للصلاة."
                upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> "أشرقت الشمس. يمكنك صلاة ركعتي الإشراق لنيل البركة بعد زوال وقت الكراهة."
                upperKey in listOf("DUHA", "KUSLUK") -> "«يُجْزِئُ عَنْ ذَلِكَ كُلِّهِ رَكْعَتَانِ يَرْكَعُهُمَا مِنَ الضُّحَى.» (رواه مسلم)"
                upperKey in listOf("DHUHR", "OGLE") -> if (offsetMinutes == 0)
                    "دخل وقت صلاة الظهر. حي على الصلاة، حي على الفلاح!"
                else
                    "بقي $offsetMinutes دقيقة على صلاة الظهر. استعد للصلاة مع الجماعة."
                upperKey in listOf("ASR", "IKINDI") -> if (offsetMinutes == 0)
                    "«حَافِظُوا عَلَى الصَّلَوَاتِ وَالصَّلَاةِ الْوُسْطَىٰ» (البقرة، 238) أدِّ صلاة العصر في وقتها."
                else
                    "بقي $offsetMinutes دقيقة على دخول وقت العصر."
                upperKey in listOf("MAGHRIB", "AKSAM") -> if (offsetMinutes == 0)
                    "ارتفع أذان المغرب. بادر بأداء صلاة المغرب وسنتها."
                else
                    "بقي $offsetMinutes دقيقة على أذان المغرب."
                upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") || upperKey.contains("IFTAR") -> if (offsetMinutes == 0)
                    "«اللهم لك صمت وعلى رزقك أفطرت.» تقبل الله صيامكم وطاعاتكم."
                else
                    "بقي $offsetMinutes دقيقة على موعد الإفطار. جهز دعاءك وسفرتك."
                upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") || upperKey.contains("SAHUR") -> if (offsetMinutes == 0)
                    "دخل وقت الإمساك وصلاة الفجر. انوِ الصيام وتقبل الله منك."
                else
                    "بقي $offsetMinutes دقيقة على الإمساك. أتمم سحورك ببركة."
                upperKey in listOf("AWWABIN", "EVVABIN") -> "صلاة الأوابين بعد المغرب من سنن النوافل المباركة."
                upperKey in listOf("ISHA", "YATSI") -> if (offsetMinutes == 0)
                    "دخل وقت صلاة العشاء والوتر. اختم يومك بالطمأنينة والصلاة."
                else
                    "بقي $offsetMinutes دقيقة على أذان العشاء."
                upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "«أفضل الصلاة بعد الفريضة صلاة الليل.» (رواه مسلم) اغتنم بركة السحر."
                upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "سنَّ النبي ﷺ صيام الإثنين والخميس، تقبل الله صالح أعمالكم."
                upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "«من قرأ سورة الكهف في يوم الجمعة أضاء له من النور ما بين الجمعتين.» وأكثروا من الصلاة على النبي."
                upperKey == "MORNING_DHIKR" -> "«ألا بذكر الله تطمئن القلوب» اقرأ أذكار الصباح وتدبر آية اليوم."
                upperKey == "EVENING_DHIKR" -> "حان وقت أذكار المساء والاستغفار ومحاسبة النفس."
                upperKey == "NIGHT_MULK" -> "«سورة تبارك هي المانعة من عذاب القبر» اقرأها قبل النوم."
                else -> "حان وقت الاستعداد الروحي لـ $prayerDisplay."
            }
            "id" -> when {
                upperKey in listOf("FAJR", "IMSAK", "SABAH") -> if (offsetMinutes == 0)
                    "«Ash-shalatu khairum minan naum.» Awali harimu dengan penuh berkah melalui shalat Subuh."
                else
                    "$offsetMinutes menit lagi menuju Adzan Subuh. Waktunya bangun dan berwudhu."
                upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> "Matahari telah terbit. Anda dapat melaksanakan 2 rakaat shalat Isyraq."
                upperKey in listOf("DUHA", "KUSLUK") -> "«Dua rakaat Dhuha mencukupi sedekah untuk seluruh persendian.» (HR. Muslim)"
                upperKey in listOf("DHUHR", "OGLE") -> if (offsetMinutes == 0)
                    "Waktu shalat Dzuhur telah tiba. Mari raih keberkahan dan ketenangan!"
                else
                    "$offsetMinutes menit lagi menuju waktu Dzuhur."
                upperKey in listOf("ASR", "IKINDI") -> if (offsetMinutes == 0)
                    "«Peliharalah semua shalat dan shalat Wustha (Ashar).» (Al-Baqarah: 238)"
                else
                    "$offsetMinutes menit lagi menuju waktu Ashar."
                upperKey in listOf("MAGHRIB", "AKSAM") -> if (offsetMinutes == 0)
                    "Adzan Maghrib berkumandang. Segerakan shalat Maghrib berjamaah."
                else
                    "$offsetMinutes menit lagi menuju waktu Maghrib."
                upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") || upperKey.contains("IFTAR") -> if (offsetMinutes == 0)
                    "«Dzahabadz zhama'u wabtallatil 'uruuqu wa tsabatal ajru insya Allah.» Selamat berbuka puasa."
                else
                    "$offsetMinutes menit lagi menuju waktu buka puasa. Siapkan doa dan santapan."
                upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") || upperKey.contains("SAHUR") -> if (offsetMinutes == 0)
                    "Waktu Imsak telah masuk. Sempurnakan niat puasa dan bersiap shalat Subuh."
                else
                    "$offsetMinutes menit lagi menuju Imsak. Selesaikan santap sahur."
                upperKey in listOf("AWWABIN", "EVVABIN") -> "Shalat Awwabin setelah Maghrib mendatangkan keutamaan ibadah yang agung."
                upperKey in listOf("ISHA", "YATSI") -> if (offsetMinutes == 0)
                    "Waktu shalat Isya dan Witir telah masuk. Tutup harimu dengan kedamaian ibadah."
                else
                    "$offsetMinutes menit lagi menuju shalat Isya."
                upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "«Shalat yang paling utama setelah shalat fardhu adalah shalat malam.» (HR. Muslim)"
                upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "Rasulullah SAW menganjurkan puasa sunnah hari Senin dan Kamis."
                upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "«Barangsiapa membaca Surah Al-Kahfi pada hari Jumat, akan dipancarkan cahaya baginya.» Perbanyak shalawat."
                upperKey == "MORNING_DHIKR" -> "«Ingatlah, hanya dengan mengingat Allah hati menjadi tenteram.» Amalkan dzikir pagi."
                upperKey == "EVENING_DHIKR" -> "Waktunya dzikir petang, istighfar, dan muhasabah diri."
                upperKey == "NIGHT_MULK" -> "«Surah Al-Mulk adalah pelindung dari siksa kubur.» Bacalah sebelum tidur."
                else -> "Waktunya persiapan ibadah untuk $prayerDisplay."
            }
            "ur" -> when {
                upperKey in listOf("FAJR", "IMSAK", "SABAH") -> if (offsetMinutes == 0)
                    "«نماز نیند سے بہتر ہے۔» فجر کی فرض اور سنت ادا کر کے اپنے دن کو نورانی بنائیں۔"
                else
                    "فجر کی اذان میں $offsetMinutes منٹ باقی ہیں۔ وضو اور نماز کی تیاری کا وقت ہے۔"
                upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> "سورج طلوع ہو چکا ہے۔ مکروہ وقت ختم ہونے کے بعد 2 رکعت اشراق پڑھیں۔"
                upperKey in listOf("DUHA", "KUSLUK") -> "«چاشت کی دو رکعتیں تمام جوڑوں کا صدقہ بن جاتی ہیں۔» (مسلم)"
                upperKey in listOf("DHUHR", "OGLE") -> if (offsetMinutes == 0)
                    "ظہر کی نماز کا وقت داخل ہو گیا۔ آؤ نماز کی طرف، آؤ فلاح کی طرف!"
                else
                    "ظہر کی اذان میں $offsetMinutes منٹ باقی ہیں۔"
                upperKey in listOf("ASR", "IKINDI") -> if (offsetMinutes == 0)
                    "«تمام نمازوں اور بالخصوص درمیانی نماز (عصر) کی پابندی کرو۔» (البقرہ: 238)"
                else
                    "عصر کے وقت میں $offsetMinutes منٹ باقی ہیں۔"
                upperKey in listOf("MAGHRIB", "AKSAM") -> if (offsetMinutes == 0)
                    "مغرب کی اذان ہو گئی۔ مغرب کی فرض اور سنتیں بروقت ادا کریں۔"
                else
                    "مغرب کی اذان میں $offsetMinutes منٹ باقی ہیں۔"
                upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") || upperKey.contains("IFTAR") -> if (offsetMinutes == 0)
                    "«اے اللہ! میں نے تیرے لیے روزہ رکھا اور تیرے ہی رزق سے افطار کیا۔» روزہ اور دعائیں قبول ہوں۔"
                else
                    "افطار میں $offsetMinutes منٹ باقی ہیں۔ دعا اور افطار کی تیاری کریں۔"
                upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") || upperKey.contains("SAHUR") -> if (offsetMinutes == 0)
                    "وقت امساک ہو گیا ہے۔ روزے کی نیت اور نماز فجر کی تیاری کریں۔"
                else
                    "امساک میں $offsetMinutes منٹ باقی ہیں۔ سحری مکمل کر کے نیت کریں۔"
                upperKey in listOf("AWWABIN", "EVVABIN") -> "مغرب کے بعد صلوٰۃ الاوابین پڑھنا بہت بڑی فضیلت اور نیکی ہے۔"
                upperKey in listOf("ISHA", "YATSI") -> if (offsetMinutes == 0)
                    "عشاء اور وتر کا وقت ہو گیا۔ اپنے دن کا اختتام نماز اور سکون سے کریں۔"
                else
                    "عشاء کی اذان میں $offsetMinutes منٹ باقی ہیں۔"
                upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "«فرض کے بعد سب سے افضل نماز رات کی نماز ہے۔» (مسلم) سحر کی برکت پائیں۔"
                upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "نبی کریم ﷺ پیر اور جمعرات کو روزہ رکھنے کی ترغیب فرماتے تھے۔"
                upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "«جس نے جمعہ کو سورۃ الکہف پڑھی اس کے لیے دو جمعوں کے درمیان نور روشن ہوتا ہے۔» درود شریف کثرت سے پڑھیں۔"
                upperKey == "MORNING_DHIKR" -> "«سنو! اللہ کے ذکر ہی سے دلوں کو اطمینان نصیب ہوتا ہے۔» صبح کے اذکار کریں۔"
                upperKey == "EVENING_DHIKR" -> "شام کے اذکار، توبہ و استغفار اور اپنا محاسبہ کرنے کا وقت ہے۔"
                upperKey == "NIGHT_MULK" -> "«سورۃ الملک عذاب قبر سے نجات دلانے والی ہے۔» سونے سے قبل تلاوت کریں۔"
                else -> "$prayerDisplay کی روحانی تیاری کا وقت ہے۔"
            }
            else -> when { // Turkish
                upperKey in listOf("FAJR", "IMSAK", "SABAH") -> if (offsetMinutes == 0)
                    "«Namaz uykudan hayırlıdır.» Sabah namazı farzını ve sünnetini eda ederek gününüzü nurlandırınız."
                else
                    "Sabah ezanına $offsetMinutes dakika kaldı. Abdest ve ibadet hazırlığı için kalkma vakti."

                upperKey in listOf("SUNRISE", "GUNES", "ISRAK") -> "Güneş doğdu. Kerahat vakti bitince bereketli bir gün için 2 rekat İşrak namazını kılabilirsiniz."

                upperKey in listOf("DUHA", "KUSLUK") -> "«Her birinizin her bir eklemi için her gün bir sadaka gerekir... Kuşluk vaktinde kılınan iki rekât namaz bunların hepsine kâfi gelir.» (Müslim) 2 ila 8 rekat kılınabilir."

                upperKey in listOf("DHUHR", "OGLE") -> if (offsetMinutes == 0)
                    "Öğle namazı vakti girdi. Haydi kurtuluşa, haydi huzura!"
                else
                    "Öğle ezanına $offsetMinutes dakika kaldı. Cemaate ve namaza hazırlanınız."

                upperKey in listOf("ASR", "IKINDI") -> if (offsetMinutes == 0)
                    "«Namazları ve orta namazı (ikindiyi) koruyun.» (Bakara, 238) İkindi namazını vaktinde eda ediniz."
                else
                    "İkindi vaktine $offsetMinutes dakika kaldı."

                upperKey in listOf("MAGHRIB", "AKSAM") -> if (offsetMinutes == 0)
                    "Akşam ezanı okundu. Akşam namazı farzını ve sünnetini vaktinde eda ediniz."
                else
                    "Akşam ezanına $offsetMinutes dakika kaldı. Akşam namazı hazırlığı yapabilirsiniz."

                upperKey in listOf("IFTAR", "FASTING_IFTAR", "EVENING_IFTAR", "IFTAR_DUA") || upperKey.contains("IFTAR") -> if (offsetMinutes == 0)
                    "«Allah'ım! Senin rızan için oruç tuttum, Sana inandım, Sana güvendim ve Senin rızkınla orucumu açtım.» İftarınız ve dualarınız kabul olsun."
                else
                    "İftar vaktine (Akşam ezanına) $offsetMinutes dakika kaldı. İftar sofranızı ve dualarınızı hazırlayabilirsiniz."

                upperKey in listOf("SAHUR", "FASTING_SAHUR", "SAHUR_TIME") || upperKey.contains("SAHUR") -> if (offsetMinutes == 0)
                    "İmsak vakti girdi. Oruca niyet ve sabah namazı vakti."
                else
                    "İmsak vaktine $offsetMinutes dakika kaldı. Sahur yemeğinizi bereketle tamamlayıp niyet edebilirsiniz."

                upperKey in listOf("AWWABIN", "EVVABIN") -> "«Kim akşam namazından sonra kötü bir söz konuşmaksızın altı rekât namaz kılarsa, bu onun için on iki senelik nafile ibadete denk sayılır.» (Tirmizî)"

                upperKey in listOf("ISHA", "YATSI") -> if (offsetMinutes == 0)
                    "Yatsı namazı ve Vitir vacip vakti girdi. Günü huzurla ve namazla tamamla."
                else
                    "Yatsı ezanına $offsetMinutes dakika kaldı."

                upperKey in listOf("TAHAJJUD", "TEHECCUD", "SEHER") -> "«Gecenin son üçte birinde dua ve teheccüd ile Rabbine yönel.» Seher feyzini kaçırma."

                upperKey in listOf("FASTING_SUNNAH", "ORUC") -> "Peygamber Efendimiz (s.a.v) Pazartesi ve Perşembe günleri oruç tutulmasını tavsiye buyurmuştur. Dilerseniz yarın sünnet orucu tutabilirsiniz."

                upperKey in listOf("FRIDAY_KAHF", "CUMA") -> "«Kim Cuma günü Kehf suresini okursa, iki Cuma arası onun için nur gibi parlar.» Bol bol salavat getirmeyi unutmayınız."

                upperKey == "MORNING_DHIKR" -> "«Kalpler ancak Allah'ı zikretmekle mutmain olur.» Sabah ezkârını ve günün ayetini tefekkür et."

                upperKey == "EVENING_DHIKR" -> "Günün ibadet çetelesini tamamlayıp akşam dualarını ve istiğfarını yapma vakti."

                upperKey == "NIGHT_MULK" -> "«Mülk suresi, kabir azabından koruyan bir kalkandır.» (Tirmizî) Uyumadan önce tilavet ediniz."

                else -> "$prayerDisplay için manevi hazırlık vakti."
            }
        }

        return Pair(title, message)
    }


    fun buildNotification(
        context: Context,
        prayerKey: String,
        displayName: String,
        offsetMinutes: Int = 0,
        soundEnabled: Boolean = true,
        vibrationEnabled: Boolean = true
    ): android.app.Notification {
        createNotificationChannels(context)

        val (title, message) = getNotificationContent(prayerKey, displayName, offsetMinutes, context)
        val upperKey = prayerKey.uppercase().trim()

        val channelId = when {
            upperKey in listOf("FASTING_SUNNAH", "IFTAR", "SAHUR", "FASTING_IFTAR", "FASTING_SAHUR") || upperKey.contains("IFTAR") || upperKey.contains("SAHUR") -> CHANNEL_ID_FASTING
            upperKey in listOf("FRIDAY_KAHF", "CUMA") -> CHANNEL_ID_SPECIAL
            upperKey in listOf("MORNING_DHIKR", "EVENING_DHIKR", "NIGHT_MULK", "TAHAJJUD", "AWWABIN") -> CHANNEL_ID_WORSHIP
            else -> CHANNEL_ID_PRAYER
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("notification_prayer_key", prayerKey)
        }

        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context,
            prayerKey.hashCode(),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, channelId)
            // App'e uygun özel İslami Cami & Hilal ikonu
            .setSmallIcon(R.drawable.ic_notification_mosque)
            // Zümrüt Yeşili Tema Rengi
            .setColor(0xFF10B981.toInt())
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)

        if (soundEnabled) {
            builder.setSound(defaultSoundUri)
            builder.setDefaults(NotificationCompat.DEFAULT_SOUND)
        } else {
            builder.setSilent(true)
        }

        if (vibrationEnabled) {
            builder.setVibrate(longArrayOf(0, 350, 180, 350))
        } else {
            builder.setVibrate(null)
        }

        return builder.build()
    }

    fun showNotification(
        context: Context,
        prayerKey: String,
        displayName: String,
        offsetMinutes: Int = 0,
        soundEnabled: Boolean = true,
        vibrationEnabled: Boolean = true
    ) {
        val notification = buildNotification(context, prayerKey, displayName, offsetMinutes, soundEnabled, vibrationEnabled)
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notificationId = Math.abs(prayerKey.hashCode()) % 50000 + 1000
        notificationManager.notify(notificationId, notification)

        // Ses aktifse kullanıcıya o WhatsApp tarzı berrak bildirim sesini çal
        if (soundEnabled) {
            playWhatsAppChimeSound(context)
        }
    }

    fun showTestNotification(
        context: Context,
        prayerKey: String = "FAJR",
        prayerName: String = "Vakit Bildirimi",
        offsetMinutes: Int = 0,
        soundEnabled: Boolean = true,
        vibrationEnabled: Boolean = true
    ) {
        showNotification(
            context = context,
            prayerKey = prayerKey,
            displayName = prayerName,
            offsetMinutes = offsetMinutes,
            soundEnabled = soundEnabled,
            vibrationEnabled = vibrationEnabled
        )
    }
}

