package com.example.core.notify

import android.content.Context
import androidx.annotation.StringRes
import com.example.R
import com.example.core.rules.Reminder

/**
 * Kinds of notification the user can switch on and off one by one in Settings. Each kind covers a
 * set of planner rules. [defaultOn] keeps the behaviour the app had before the switches existed;
 * kinds that are off by default ([optIn]) turn on reminders that are otherwise only listed on the
 * Today screen.
 */
enum class NotifType(
    val key: String,
    @StringRes val title: Int,
    val rules: Set<String>,
    val defaultOn: Boolean,
    val optIn: Boolean = false
) {
    FARD("fard", R.string.nt_fard, setOf("fajr", "dhuhr", "asr", "maghrib", "isha"), true),
    JUMUAH("jumuah", R.string.nt_jumuah, setOf("jumuah_prep", "kahf", "friday_hour", "friday_night", "friday_salawat"), true),
    TAHAJJUD("tahajjud", R.string.nt_tahajjud, setOf("tahajjud"), true),
    ISHRAQ("ishraq", R.string.nt_ishraq, setOf("ishraq"), true),
    DUHA("duha", R.string.nt_duha, setOf("duha"), true),
    AWWABIN("awwabin", R.string.nt_awwabin, setOf("awwabin"), false, optIn = true),
    WITR("witr", R.string.nt_witr, setOf("witr", "taraweeh"), false, optIn = true),
    SUNNAH("sunnah", R.string.nt_sunnah, setOf("asr_sunnah", "isha_sunnah_before"), false, optIn = true),
    MORNING("morning", R.string.nt_morning, setOf("morning_adhkar", "daily_quran"), false, optIn = true),
    EVENING("evening", R.string.nt_evening, setOf("evening_adhkar"), false, optIn = true),
    BEDTIME("bedtime", R.string.nt_bedtime, setOf("bedtime", "mulk", "baqarah_end", "isra_zumar"), true),
    FASTING(
        "fasting", R.string.nt_fasting,
        setOf("suhoor", "iftar", "fast_mon", "fast_thu", "fast_white", "arafah_eve", "ashura_eve", "shawwal"), true
    ),
    SPECIAL(
        "special", R.string.nt_special,
        setOf("ramadan_eve", "last_ten", "fitr_zakat", "eid_prayer", "qurbani", "holy_night"), true
    ),
    KERAHAT("kerahat", R.string.nt_kerahat, setOf("kerahat_sunrise", "kerahat_zenith", "kerahat_sunset"), true);

    companion object {
        private const val PREFS = "core_notif_types"

        fun of(ruleId: String): NotifType? = values().firstOrNull { ruleId in it.rules }

        fun enabled(context: Context, type: NotifType): Boolean =
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(type.key, type.defaultOn)

        fun setEnabled(context: Context, type: NotifType, on: Boolean) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(type.key, on).apply()
        }

        /** Whether this reminder should ring the phone, given the user's switches. */
        fun shouldNotify(context: Context, r: Reminder): Boolean {
            val type = of(r.ruleId) ?: return r.notify
            if (!enabled(context, type)) return false
            return r.notify || type.optIn
        }
    }
}
