package com.example.core.ui

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Dhikr counts, kept on the phone. The count of each remembrance starts from zero every day; the
 * total of each day is kept (about a year) so the tracker can show streaks and history.
 */
/** A remembrance the user added themselves, counted like the built-in ones. */
data class CustomDhikr(val id: String, val name: String, val arabic: String, val target: Int) {
    fun toDhikr(): com.example.core.content.Dhikr = com.example.core.content.Dhikr(
        id = id,
        arabic = arabic.ifBlank { name },
        transliteration = if (arabic.isBlank()) "" else name,
        meaning = 0,
        count = target,
        sources = emptyList()
    )
}

class DhikrStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("core_dhikr", Context.MODE_PRIVATE)
    private val today = LocalDate.now()

    fun count(id: String): Int = prefs.getInt("c:$today:$id", 0)

    fun setCount(id: String, value: Int) {
        val delta = value - count(id)
        val e = prefs.edit().putInt("c:$today:$id", value)
        if (delta != 0) {
            e.putInt("t:$today", (total(today) + delta).coerceAtLeast(0))
            e.putLong("t:all", (allTime() + delta).coerceAtLeast(0L))
        }
        e.apply()
    }

    fun total(date: LocalDate): Int = prefs.getInt("t:$date", 0)
    fun allTime(): Long = prefs.getLong("t:all", 0L)
    fun monthTotal(date: LocalDate): Int = (1..date.dayOfMonth).sumOf { total(date.withDayOfMonth(it)) }

    /** Days in a row with at least one count, up to today (or yesterday, if today has none yet). */
    fun streak(date: LocalDate): Int {
        var d = if (total(date) > 0) date else date.minusDays(1)
        var n = 0
        while (total(d) > 0) { n++; d = d.minusDays(1) }
        return n
    }

    fun bestStreak(): Int {
        val days = prefs.all.keys
            .mapNotNull { k -> if (k.startsWith("t:") && k != "t:all") runCatching { LocalDate.parse(k.substring(2)) }.getOrNull() else null }
            .filter { total(it) > 0 }
            .sorted()
        var best = 0
        var run = 0
        var prev: LocalDate? = null
        for (d in days) {
            run = if (prev != null && prev.plusDays(1) == d) run + 1 else 1
            if (run > best) best = run
            prev = d
        }
        return best
    }

    var selected: String
        get() = prefs.getString("selected", "") ?: ""
        set(value) = prefs.edit().putString("selected", value).apply()

    /** Remembrances the user added: a name, optional Arabic, and how many times to say it. */
    fun customs(): List<CustomDhikr> = runCatching {
        val arr = org.json.JSONArray(prefs.getString("custom_dhikr", "[]"))
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            CustomDhikr(o.getString("id"), o.getString("name"), o.optString("arabic", ""), o.optInt("target", 33).coerceIn(1, 100_000))
        }
    }.getOrDefault(emptyList())

    private fun saveCustoms(list: List<CustomDhikr>) {
        val arr = org.json.JSONArray()
        list.forEach { c ->
            arr.put(org.json.JSONObject().put("id", c.id).put("name", c.name).put("arabic", c.arabic).put("target", c.target))
        }
        prefs.edit().putString("custom_dhikr", arr.toString()).apply()
    }

    fun addCustom(name: String, arabic: String, target: Int): CustomDhikr {
        val c = CustomDhikr("custom_" + System.currentTimeMillis(), name.trim(), arabic.trim(), target.coerceIn(1, 100_000))
        saveCustoms(customs() + c)
        return c
    }

    fun updateCustom(c: CustomDhikr) = saveCustoms(customs().map { if (it.id == c.id) c else it })

    fun deleteCustom(id: String) = saveCustoms(customs().filterNot { it.id == id })

    fun prune() {
        val keepFrom = today.minusDays(400)
        val e = prefs.edit()
        prefs.all.keys.forEach { k ->
            when {
                k.startsWith("c:") && !k.startsWith("c:$today:") -> e.remove(k)
                k.startsWith("t:") && k != "t:all" ->
                    runCatching { LocalDate.parse(k.substring(2)) }.getOrNull()?.let { if (it.isBefore(keepFrom)) e.remove(k) }
            }
        }
        e.apply()
    }
}

private val TrackGold = Color(0xFFE8B04A)

private fun dhikrLevel(total: Int): Int = when {
    total <= 0 -> 0
    total < 33 -> 1
    total < 100 -> 2
    total < 300 -> 3
    total < 1000 -> 4
    else -> 5
}

private fun dhikrHeat(level: Int): Color = if (Sky.dark) when (level) {
    0 -> Color(0xFF263247)
    1 -> Color(0xFF1F4D47)
    2 -> Color(0xFF226A5F)
    3 -> Color(0xFF2A8A7A)
    4 -> Color(0xFF36AA95)
    else -> Color(0xFF55CDB3)
} else when (level) {
    0 -> Sky.Line
    1 -> Color(0xFFCFE5E1)
    2 -> Color(0xFFA3CEC6)
    3 -> Color(0xFF6FB0A4)
    4 -> Color(0xFF3C8C7F)
    else -> Sky.Teal
}

/** Dhikr tracker in Tools: today, streaks, totals, the last week and five weeks of history. */
@Composable
fun DhikrTrackerToolScreen(onBack: () -> Unit, onOpenDhikr: () -> Unit) {
    val context = LocalContext.current
    val store = remember { DhikrStore(context) }
    val today = LocalDate.now()
    val locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()
    val dayFormat = remember(locale) { DateTimeFormatter.ofPattern("EEE", locale) }
    val nf = remember(locale) { NumberFormat.getIntegerInstance(locale) }
    val todayTotal = remember { store.total(today) }
    val streak = remember { store.streak(today) }
    val best = remember { store.bestStreak() }
    val month = remember { store.monthTotal(today) }
    val all = remember { store.allTime() }
    val days = remember { (6 downTo 0).map { today.minusDays(it.toLong()) } }
    val week = remember { days.map { store.total(it) } }
    val maxWeek = (week.maxOrNull() ?: 0).coerceAtLeast(1)

    ToolScaffold(title = stringResource(R.string.tool_dhikr_tracker), onBack = onBack, subtitle = stringResource(R.string.dt_intro)) {
        item {
            KitCard {
                Row(Modifier.fillMaxWidth()) {
                    TrackStat(stringResource(R.string.dt_today), nf.format(todayTotal), null, Modifier.weight(1f))
                    TrackStat(stringResource(R.string.pt_streak), streak.toString(), stringResource(R.string.pt_days), Modifier.weight(1f))
                    TrackStat(stringResource(R.string.pt_best), best.toString(), stringResource(R.string.pt_days), Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth()) {
                    TrackStat(stringResource(R.string.dt_month), nf.format(month), null, Modifier.weight(1f))
                    TrackStat(stringResource(R.string.dt_total), nf.format(all), null, Modifier.weight(1f))
                }
            }
        }
        item {
            PrimaryButton(
                text = stringResource(R.string.dt_go), onClick = onOpenDhikr,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }
        item { SectionLabel(stringResource(R.string.pt_week)) }
        item {
            KitCard {
                Row(
                    Modifier.fillMaxWidth().height(150.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    days.forEachIndexed { i, d ->
                        val v = week[i]
                        Column(
                            Modifier.weight(1f).fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(if (v > 0) nf.format(v) else "", fontSize = 10.sp, color = Sky.Muted, maxLines = 1, overflow = TextOverflow.Clip)
                            Spacer(Modifier.height(4.dp))
                            Box(
                                Modifier.fillMaxWidth().height((100f * v / maxWeek).dp.coerceAtLeast(4.dp)).background(
                                    when {
                                        v <= 0 -> Sky.Line
                                        d == today -> TrackGold
                                        else -> Sky.Teal
                                    },
                                    RoundedCornerShape(8.dp)
                                )
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                d.format(dayFormat), fontSize = 11.sp, color = Sky.InkSoft, maxLines = 1, overflow = TextOverflow.Clip,
                                fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
        item { SectionLabel(stringResource(R.string.pt_history)) }
        item {
            KitCard {
                // Five weeks ending today, newest in the bottom-right corner.
                val start = today.minusDays(34)
                for (w in 0 until 5) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (dd in 0 until 7) {
                            val date = start.plusDays((w * 7 + dd).toLong())
                            val level = dhikrLevel(store.total(date))
                            Box(
                                Modifier.weight(1f).aspectRatio(1f).background(dhikrHeat(level), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    date.dayOfMonth.toString(), fontSize = 10.sp,
                                    color = when {
                                        Sky.dark -> if (level >= 1) Color.White else Sky.InkSoft
                                        level >= 4 -> Color.White
                                        level >= 1 -> Color(0xFF24443F)
                                        else -> Sky.Muted
                                    }
                                )
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.dt_less), fontSize = 11.sp, color = Sky.Muted)
                    (0..5).forEach { Box(Modifier.size(12.dp).background(dhikrHeat(it), CircleShape)) }
                    Text(stringResource(R.string.dt_more), fontSize = 11.sp, color = Sky.Muted)
                }
            }
        }
    }
}

@Composable
private fun TrackStat(label: String, value: String, unit: String?, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = Sky.Ink, maxLines = 1)
        if (unit != null) Text(unit, fontSize = 12.sp, color = Sky.Muted, maxLines = 1)
        Text(
            label, fontSize = 12.sp, color = Sky.InkSoft, textAlign = TextAlign.Center,
            maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 15.sp
        )
    }
}
