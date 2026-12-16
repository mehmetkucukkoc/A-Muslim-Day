package com.example.core.ui

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import android.app.Activity
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.height
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.ChevronRight
import com.example.R
import com.example.core.billing.Donations
import com.example.data.local.FavoriteEntity
import com.example.data.local.KazaEntity
import java.text.NumberFormat
import kotlin.math.roundToLong

// ---------------------------------------------------------------- Missed prayers (qada)

/** Make-up counts kept beside the qada record: how many were made up, and on which days. */
private class KazaLog(context: Context) {
    private val p = context.applicationContext.getSharedPreferences("core_kaza_log", Context.MODE_PRIVATE)
    fun total(kind: String): Int = p.getInt("all:" + kind, 0)
    fun day(kind: String, d: LocalDate): Int = p.getInt("d:" + kind + ":" + d, 0)
    fun add(kind: String, n: Int) {
        val d = LocalDate.now()
        p.edit()
            .putInt("all:" + kind, (total(kind) + n).coerceAtLeast(0))
            .putInt("d:" + kind + ":" + d, (day(kind, d) + n).coerceAtLeast(0))
            .apply()
    }
    var goal: Int
        get() = p.getInt("goal", 6)
        set(v) { p.edit().putInt("goal", v).apply() }
    fun clear() { p.edit().clear().apply() }
}

private val KzGold = Color(0xFFFFD27A)

/**
 * Missed prayers and fasts: what is left, how much has been made up, a daily goal with an estimated
 * finishing date, one-tap "a full day made up", and the last seven days at a glance.
 */
@Composable
fun KazaToolScreen(record: KazaEntity, onUpdate: (KazaEntity) -> Unit, onBack: () -> Unit, onOpenFastTracker: () -> Unit = {}) {
    val context = LocalContext.current
    val log = remember { KazaLog(context) }
    var version by remember { mutableIntStateOf(0) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var estimate by remember { mutableStateOf(false) }
    var ramadans by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Int?>(null) }
    val nf = remember { NumberFormat.getIntegerInstance() }
    val rows = listOf(
        Triple(R.string.prayer_fajr, record.fajrCount, { v: Int -> record.copy(fajrCount = v) }),
        Triple(R.string.prayer_dhuhr, record.dhuhrCount, { v: Int -> record.copy(dhuhrCount = v) }),
        Triple(R.string.prayer_asr, record.asrCount, { v: Int -> record.copy(asrCount = v) }),
        Triple(R.string.prayer_maghrib, record.maghribCount, { v: Int -> record.copy(maghribCount = v) }),
        Triple(R.string.prayer_isha, record.ishaCount, { v: Int -> record.copy(ishaCount = v) }),
        Triple(R.string.kaza_witr, record.witrCount, { v: Int -> record.copy(witrCount = v) })
    )
    val total = rows.sumOf { it.second }
    val madeUpPrayers = remember(version) { log.total("p") }
    val madeUpFasts = remember(version) { log.total("f") }
    val goal = remember(version) { log.goal }
    val today = LocalDate.now()
    val todayPrayers = remember(version) { log.day("p", today) }
    val week = remember(version) { (6 downTo 0).map { today.minusDays(it.toLong()) }.map { it to log.day("p", it) } }
    val fastWeek = remember(version) { (6 downTo 0).map { today.minusDays(it.toLong()) }.map { it to log.day("f", it) } }
    val dateFormat = remember { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM) }

    fun prayed(i: Int) {
        val value = rows[i].second
        if (value <= 0) return
        log.add("p", 1)
        Gratitude.onKazaMadeUp(context, remaining = total - 1)
        onUpdate(rows[i].third(value - 1).copy(lastUpdated = System.currentTimeMillis()))
        version++
    }
    fun added(i: Int) {
        Gratitude.onKazaAdded(context)
        onUpdate(rows[i].third(rows[i].second + 1).copy(lastUpdated = System.currentTimeMillis()))
        version++
    }
    fun fullDay() {
        val made = rows.count { it.second > 0 }
        if (made == 0) return
        onUpdate(
            record.copy(
                fajrCount = (record.fajrCount - 1).coerceAtLeast(0), dhuhrCount = (record.dhuhrCount - 1).coerceAtLeast(0),
                asrCount = (record.asrCount - 1).coerceAtLeast(0), maghribCount = (record.maghribCount - 1).coerceAtLeast(0),
                ishaCount = (record.ishaCount - 1).coerceAtLeast(0), witrCount = (record.witrCount - 1).coerceAtLeast(0),
                lastUpdated = System.currentTimeMillis()
            )
        )
        log.add("p", made)
        Gratitude.onKazaMadeUp(context, remaining = total - made)
        version++
    }
    fun fastedToday() {
        if (record.fastingCount <= 0) return
        log.add("f", 1)
        onUpdate(record.copy(fastingCount = record.fastingCount - 1, lastUpdated = System.currentTimeMillis()))
        version++
    }

    val finishNote = when {
        total == 0 && madeUpPrayers > 0 -> stringResource(R.string.kz_done_all)
        total == 0 -> null
        else -> {
            val days = (total + goal - 1) / goal.coerceAtLeast(1)
            stringResource(R.string.kz_finish_fmt, goal, days, today.plusDays(days.toLong()).format(dateFormat))
        }
    }

    ToolScaffold(
        title = stringResource(R.string.tool_kaza),
        onBack = onBack,
        header = {
            KzSegment(listOf(stringResource(R.string.kz_tab_prayers), stringResource(R.string.kz_tab_fasts)), tab) { tab = it }
            Spacer(Modifier.height(16.dp))
            if (tab == 0) KzHero(total, madeUpPrayers, stringResource(R.string.kz_remaining), finishNote, nf)
            else KzHero(
                record.fastingCount, madeUpFasts, stringResource(R.string.kz_fasts_left),
                if (record.fastingCount == 0 && madeUpFasts > 0) stringResource(R.string.kz_done_all) else null, nf
            )
        }
    ) {
        if (tab == 0) {
            item {
                KzAction(stringResource(R.string.kz_full_day), stringResource(R.string.kz_full_day_d), Icons.Outlined.DoneAll, enabled = total > 0) { fullDay() }
            }
            item {
                KitCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.kz_goal), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, modifier = Modifier.weight(1f))
                        Text(
                            stringResource(R.string.kz_today_fmt, todayPrayers) + " / " + goal, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                            color = if (todayPrayers >= goal) Sky.Teal else Sky.InkSoft
                        )
                    }
                    KzBar((todayPrayers.toFloat() / goal.coerceAtLeast(1)).coerceIn(0f, 1f), if (todayPrayers >= goal) Sky.Teal else Color(0xFFE8B04A))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(5, 6, 12, 18, 30).forEach { g ->
                            val on = g == goal
                            Surface(
                                onClick = { log.goal = g; version++ },
                                shape = RoundedCornerShape(50),
                                color = if (on) Sky.Ink else Sky.Ground,
                                border = if (on) null else BorderStroke(1.dp, Sky.Line),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    "$g", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (on) Sky.OnInk else Sky.Ink,
                                    textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
            item { SectionLabel(stringResource(R.string.kaza_prayers)) }
            item { NoteText(stringResource(R.string.kz_tap_edit)) }
            items(rows.size) { i ->
                val (label, value, _) = rows[i]
                KzRow(stringResource(label), value, nf, stringResource(R.string.kz_prayed), onDone = { prayed(i) }, onAdd = { added(i) }, onEdit = { editing = i })
            }
            item { KzWeek(week, today) }
            item {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton(stringResource(R.string.kaza_estimate), onClick = { estimate = true })
                    TextButton(onClick = { confirmReset = true }, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(R.string.kaza_reset), color = Sky.Critical)
                    }
                }
            }
        } else {
            item {
                KzAction(stringResource(R.string.kz_fast_today), null, Icons.Outlined.NightsStay, enabled = record.fastingCount > 0) { fastedToday() }
            }
            item {
                KzRow(
                    stringResource(R.string.kz_fasts_left), record.fastingCount, nf, stringResource(R.string.kz_fasted),
                    onDone = { fastedToday() },
                    onAdd = { onUpdate(record.copy(fastingCount = record.fastingCount + 1, lastUpdated = System.currentTimeMillis())); version++ },
                    onEdit = { editing = -1 }
                )
            }
            item {
                KitCard(onClick = { ramadans = true }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(42.dp).background(Sky.AmberBg, CircleShape), contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = Sky.AmberInk)
                        }
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Text(stringResource(R.string.kz_fast_ramadan), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
                            Text(stringResource(R.string.kz_fast_ramadan_d), fontSize = 12.sp, lineHeight = 17.sp, color = Sky.Muted)
                        }
                        Icon(Icons.Outlined.Add, contentDescription = null, tint = Sky.InkSoft)
                    }
                }
            }
            item { KzWeek(fastWeek, today) }
        }
    }

    editing?.let { idx ->
        val current = if (idx < 0) record.fastingCount else rows[idx].second
        var text by remember(idx) { mutableStateOf(current.toString()) }
        AlertDialog(
            onDismissRequest = { editing = null },
            title = { Text(stringResource(R.string.kz_edit_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(if (idx < 0) stringResource(R.string.kz_fasts_left) else stringResource(rows[idx].first), fontSize = 14.sp, color = Sky.Muted)
                    NumberInput(stringResource(R.string.kz_count), text, { text = it.filter(Char::isDigit).take(6) })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val n = text.toIntOrNull() ?: 0
                    if (idx < 0) onUpdate(record.copy(fastingCount = n, lastUpdated = System.currentTimeMillis()))
                    else onUpdate(rows[idx].third(n).copy(lastUpdated = System.currentTimeMillis()))
                    editing = null
                    version++
                }) { Text(stringResource(R.string.kz_save)) }
            },
            dismissButton = { TextButton(onClick = { editing = null }) { Text(stringResource(R.string.kit_cancel)) } }
        )
    }

    if (ramadans) {
        var count by remember { mutableStateOf("1") }
        AlertDialog(
            onDismissRequest = { ramadans = false },
            title = { Text(stringResource(R.string.kz_fast_ramadan)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.kz_fast_ramadan_d), fontSize = 14.sp)
                    NumberInput(stringResource(R.string.kz_count), count, { count = it.filter(Char::isDigit).take(2) })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val n = count.toIntOrNull() ?: 0
                    if (n > 0) onUpdate(record.copy(fastingCount = record.fastingCount + n * 30, lastUpdated = System.currentTimeMillis()))
                    ramadans = false
                    version++
                }) { Text(stringResource(R.string.kaza_apply)) }
            },
            dismissButton = { TextButton(onClick = { ramadans = false }) { Text(stringResource(R.string.kit_cancel)) } }
        )
    }

    if (estimate) {
        var years by remember { mutableStateOf("") }
        var months by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { estimate = false },
            title = { Text(stringResource(R.string.kaza_estimate_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.kaza_estimate_body), fontSize = 14.sp)
                    NumberInput(stringResource(R.string.kaza_years), years, { years = it.filter(Char::isDigit) })
                    NumberInput(stringResource(R.string.kaza_months), months, { months = it.filter(Char::isDigit) })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val days = ((years.toIntOrNull() ?: 0) * 354.37 + (months.toIntOrNull() ?: 0) * 29.53).roundToLong().toInt()
                    onUpdate(
                        record.copy(
                            fajrCount = record.fajrCount + days, dhuhrCount = record.dhuhrCount + days,
                            asrCount = record.asrCount + days, maghribCount = record.maghribCount + days,
                            ishaCount = record.ishaCount + days, witrCount = record.witrCount + days,
                            lastUpdated = System.currentTimeMillis()
                        )
                    )
                    estimate = false
                    version++
                }) { Text(stringResource(R.string.kaza_apply)) }
            },
            dismissButton = { TextButton(onClick = { estimate = false }) { Text(stringResource(R.string.kit_cancel)) } }
        )
    }
    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            text = { Text(stringResource(R.string.kaza_reset_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    onUpdate(KazaEntity(lastUpdated = System.currentTimeMillis()))
                    log.clear()
                    confirmReset = false
                    version++
                }) {
                    Text(stringResource(R.string.kaza_reset), color = Sky.Critical)
                }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text(stringResource(R.string.kit_cancel)) } }
        )
    }
}

@Composable
private fun KzSegment(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(50)).padding(4.dp)) {
        labels.forEachIndexed { i, l ->
            val on = i == selected
            Surface(onClick = { onSelect(i) }, shape = RoundedCornerShape(50), color = if (on) KzGold else Color.Transparent, modifier = Modifier.weight(1f)) {
                Text(
                    l, color = if (on) Color(0xFF0E1A2B) else Color.White.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center, maxLines = 1, modifier = Modifier.fillMaxWidth().padding(vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
private fun KzHero(remaining: Int, madeUp: Int, label: String, note: String?, nf: NumberFormat) {
    val all = remaining + madeUp
    val progress = if (all == 0) 0f else madeUp.toFloat() / all
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(116.dp).drawBehind {
                val s = 9.dp.toPx()
                val d = size.minDimension - s
                val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
                drawArc(Color.White.copy(alpha = 0.14f), -90f, 360f, false, topLeft = tl, size = Size(d, d), style = Stroke(width = s))
                if (progress > 0f) drawArc(KzGold, -90f, 360f * progress, false, topLeft = tl, size = Size(d, d), style = Stroke(width = s, cap = StrokeCap.Round))
            },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(nf.format(remaining), color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, maxLines = 1)
                Text("" + (progress * 100).toInt() + "%", color = KzGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
            Text(stringResource(R.string.kz_made_up_fmt, madeUp), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (note != null) Text(note, color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
private fun KzAction(title: String, detail: String?, icon: ImageVector, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick, enabled = enabled, shape = RoundedCornerShape(24.dp), color = Color.Transparent,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            Modifier.fillMaxWidth()
                .background(Brush.horizontalGradient(if (enabled) listOf(Color(0xFF1B6B5F), Color(0xFF2E9A88)) else listOf(Sky.Line, Sky.Line)))
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(44.dp).background(Color.White.copy(alpha = 0.18f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                if (detail != null) Text(detail, color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun KzRow(label: String, value: Int, nf: NumberFormat, doneText: String, onDone: () -> Unit, onAdd: () -> Unit, onEdit: () -> Unit) {
    KitCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.InkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    nf.format(value), fontSize = 26.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif,
                    color = if (value == 0) Sky.Teal else Sky.Ink, maxLines = 1,
                    modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onEdit).padding(end = 8.dp)
                )
            }
            RoundIcon(Icons.Outlined.Add, stringResource(R.string.a11y_add_one), onAdd)
            Spacer(Modifier.width(10.dp))
            Surface(onClick = onDone, enabled = value > 0, shape = RoundedCornerShape(50), color = if (value > 0) Sky.Teal else Sky.Line) {
                Row(Modifier.padding(horizontal = 16.dp, vertical = 11.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(doneText, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun KzBar(progress: Float, color: Color) {
    Box(Modifier.fillMaxWidth().height(6.dp).background(Sky.Line, RoundedCornerShape(50))) {
        Box(Modifier.fillMaxWidth(progress).height(6.dp).background(color, RoundedCornerShape(50)))
    }
}

@Composable
private fun KzWeek(counts: List<Pair<LocalDate, Int>>, today: LocalDate) {
    val locale = java.util.Locale.getDefault()
    KitCard {
        Text(stringResource(R.string.kz_week), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Sky.Muted)
        val max = (counts.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
        Row(Modifier.fillMaxWidth().height(116.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
            counts.forEach { (d, c) ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(if (c > 0) "$c" else "", fontSize = 11.sp, color = Sky.InkSoft, maxLines = 1)
                    Box(
                        Modifier.fillMaxWidth().height((6f + 66f * c / max).dp)
                            .background(if (d == today) Color(0xFFE8B04A) else Sky.Teal.copy(alpha = if (c > 0) 0.85f else 0.2f), RoundedCornerShape(8.dp))
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(d.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, locale).take(2), fontSize = 10.sp, color = Sky.Muted, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun RoundIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String?, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = Color(0xFFE8B04A).copy(alpha = 0.14f), border = BorderStroke(1.dp, Color(0xFFE8B04A).copy(alpha = 0.35f)), modifier = Modifier.size(42.dp)) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = description, tint = Color(0xFFC98A1E)) }
    }
}

// ---------------------------------------------------------------- Zakat

private class ZakatInputs(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("core_zakat", Context.MODE_PRIVATE)
    fun get(key: String) = prefs.getString(key, "") ?: ""
    fun set(key: String, v: String) = prefs.edit().putString(key, v).apply()
}

@Composable
fun ZakatToolScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember { ZakatInputs(context) }
    val keys = listOf("cash", "gold", "silver", "trade", "debts", "goldPrice", "silverPrice")
    val values = remember { mutableStateOf(keys.associateWith { store.get(it) }) }
    fun v(k: String) = values.value[k].orEmpty()
    fun set(k: String, x: String) { values.value = values.value + (k to x); store.set(k, x) }
    fun num(k: String) = v(k).toDoubleOrNull() ?: 0.0
    var basis by rememberSaveable { mutableStateOf(store.get("basis").toIntOrNull() ?: 0) }

    val goldPrice = num("goldPrice")
    val silverPrice = num("silverPrice")
    val wealth = num("cash") + num("trade") + num("gold") * goldPrice + num("silver") * silverPrice - num("debts")
    val nisab = when (basis) {
        0 -> 85.0 * goldPrice
        1 -> 80.18 * goldPrice
        else -> 595.0 * silverPrice
    }
    val fmt = remember { NumberFormat.getNumberInstance().apply { maximumFractionDigits = 2 } }

    ToolScaffold(title = stringResource(R.string.tool_zakat), onBack = onBack, subtitle = stringResource(R.string.zakat_intro)) {
        item { SectionLabel(stringResource(R.string.zakat_assets)) }
        item {
            KitCard {
                NumberInput(stringResource(R.string.zakat_cash), v("cash"), { set("cash", it) })
                NumberInput(stringResource(R.string.zakat_trade), v("trade"), { set("trade", it) })
                NumberInput(stringResource(R.string.zakat_gold_g), v("gold"), { set("gold", it) })
                NumberInput(stringResource(R.string.zakat_silver_g), v("silver"), { set("silver", it) })
                NumberInput(stringResource(R.string.zakat_debts), v("debts"), { set("debts", it) })
            }
        }
        item { SectionLabel(stringResource(R.string.zakat_prices)) }
        item {
            KitCard {
                Text(stringResource(R.string.zakat_prices_note), fontSize = 13.sp, color = Sky.Muted)
                NumberInput(stringResource(R.string.zakat_gold_price), v("goldPrice"), { set("goldPrice", it) })
                NumberInput(stringResource(R.string.zakat_silver_price), v("silverPrice"), { set("silverPrice", it) })
            }
        }
        item { SectionLabel(stringResource(R.string.zakat_nisab_basis)) }
        item {
            ChoiceChips(
                listOf(stringResource(R.string.zakat_nisab_gold), stringResource(R.string.zakat_nisab_gold_diyanet), stringResource(R.string.zakat_nisab_silver)),
                basis
            ) { basis = it; store.set("basis", it.toString()) }
        }
        item {
            KitCard {
                ResultLine(stringResource(R.string.zakat_net), fmt.format(wealth.coerceAtLeast(0.0)))
                ResultLine(stringResource(R.string.zakat_nisab_value), if (nisab > 0) fmt.format(nisab) else "—")
                when {
                    nisab <= 0 -> Text(stringResource(R.string.zakat_need_price), fontSize = 14.sp, color = Sky.AmberInk)
                    wealth < nisab -> Text(stringResource(R.string.zakat_below), fontSize = 14.sp, color = Sky.InkSoft)
                    else -> {
                        Text(stringResource(R.string.zakat_due), fontSize = 13.sp, color = Sky.Muted)
                        Text(fmt.format(wealth * 0.025), fontSize = 34.sp, fontWeight = FontWeight.Bold, color = Sky.Teal, maxLines = 1)
                    }
                }
            }
        }
        item { NoteText(stringResource(R.string.zakat_disclaimer)) }
    }
}

@Composable
private fun ResultLine(label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 14.sp, color = Sky.InkSoft, modifier = Modifier.weight(1f))
        Spacer(Modifier.width(8.dp))
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, maxLines = 1)
    }
}

// ---------------------------------------------------------------- Favourites

@Composable
fun FavoritesToolScreen(favorites: List<FavoriteEntity>, onRemove: (Long) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    ToolScaffold(title = stringResource(R.string.tool_favorites), onBack = onBack) {
        if (favorites.isEmpty()) item { EmptyState(stringResource(R.string.favorites_empty)) }
        items(favorites, key = { it.id }) { f ->
            KitCard {
                Text(f.title, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Sky.Amber, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (f.arabicText.isNotBlank()) {
                    Text(f.arabicText, style = ArabicStyle, fontSize = 21.sp, lineHeight = 38.sp, color = Sky.Ink, modifier = Modifier.fillMaxWidth())
                }
                if (f.meaning.isNotBlank()) Text(f.meaning, fontSize = 14.sp, lineHeight = 20.sp, color = Sky.InkSoft)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(f.source, fontSize = 12.sp, color = Sky.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    IconButton(onClick = { ShareCards.show(f.title, f.arabicText, f.meaning, f.source) }) {
                        Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.share), tint = Sky.Muted)
                    }
                    IconButton(onClick = { onRemove(f.id) }) {
                        Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.kit_favorite_remove), tint = Sky.Muted)
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- Support / donations

private data class DonationTierRow(val tier: Donations.Tier, val title: Int, val detail: Int, val emoji: String)

/** The warm green "Support 🎁" button on the support screen (the dark ink button looked cold there). */
@Composable
private fun DonateButton(text: String, onClick: () -> Unit, enabled: Boolean) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF1E9E5A), contentColor = Color.White,
            disabledContainerColor = Color(0xFF1E9E5A).copy(alpha = 0.35f), disabledContentColor = Color.White.copy(alpha = 0.8f)
        ),
        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false))
        Spacer(Modifier.width(8.dp))
        Text("🎁", fontSize = 18.sp)
    }
}

@Composable
fun SupportToolScreen(onBack: () -> Unit, onPromise: () -> Unit = {}) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val donations = remember { Donations(context, scope) }
    DisposableEffect(Unit) { onDispose { donations.close() } }
    val status by donations.status.collectAsState()
    LaunchedEffect(status) { if (status == Donations.Status.THANKS) DonationNudge.markDonated(context) }
    val prices by donations.prices.collectAsState()
    // tier, title, detail, emoji (tea, coffee, a meal)
    val tiers = listOf(
        DonationTierRow(Donations.Tier.SMALL, R.string.donate_small, R.string.donate_small_d, "🍵"),
        DonationTierRow(Donations.Tier.MEDIUM, R.string.donate_medium, R.string.donate_medium_d, "☕"),
        DonationTierRow(Donations.Tier.LARGE, R.string.donate_large, R.string.donate_large_d, "🍽️")
    )

    ToolScaffold(
        title = stringResource(R.string.tool_support), onBack = onBack, subtitle = stringResource(R.string.support_intro),
        titleIcon = Icons.Outlined.VolunteerActivism
    ) {
        val message = when (status) {
            Donations.Status.NOT_FROM_PLAY -> R.string.donate_not_from_play
            Donations.Status.UNAVAILABLE -> R.string.donate_unavailable
            Donations.Status.THANKS -> R.string.donate_thanks
            Donations.Status.CANCELLED -> R.string.donate_cancelled
            Donations.Status.FAILED -> R.string.donate_failed
            else -> null
        }
        if (message != null) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (status == Donations.Status.THANKS) Sky.TealBg else Sky.AmberBg,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        stringResource(message), fontSize = 14.sp, lineHeight = 20.sp,
                        color = if (status == Donations.Status.THANKS) Sky.Teal else Sky.AmberInk,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
        items(tiers) { (tier, title, detail, emoji) ->
            KitCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(emoji, fontSize = 26.sp, modifier = Modifier.padding(end = 12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(title), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
                        Text(stringResource(detail), fontSize = 13.sp, lineHeight = 19.sp, color = Sky.InkSoft)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(prices[tier] ?: "—", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Sky.Ink, modifier = Modifier.weight(1f))
                    Box(Modifier.width(160.dp)) {
                        DonateButton(
                            stringResource(R.string.donate_button),
                            onClick = { (context as? Activity)?.let { donations.buy(it, tier) } },
                            enabled = status == Donations.Status.READY || status == Donations.Status.THANKS ||
                                status == Donations.Status.CANCELLED || status == Donations.Status.FAILED
                        )
                    }
                }
            }
        }
        item { NoteText(stringResource(R.string.support_unlocks_nothing)) }
        item { NoteText(stringResource(R.string.donate_secure)) }
        item { OtherWaysToHelp(onPromise) }
    }
}
