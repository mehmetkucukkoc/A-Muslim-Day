package com.example.core.ui

import androidx.compose.ui.text.font.FontFamily
import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.data.ProfileStore
import com.example.core.data.TrackerStore
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

private val PRAYER_SHORT = listOf(R.string.pt_s_fajr, R.string.pt_s_dhuhr, R.string.pt_s_asr, R.string.pt_s_maghrib, R.string.pt_s_isha)

@Composable
private fun trackerLocale(): Locale = LocalConfiguration.current.locales[0] ?: Locale.getDefault()

// ---------------------------------------------------------------- Prayer tracker

@Composable
fun PrayerTrackerToolScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val profiles = remember { ProfileStore(context) }
    val tracker = remember { TrackerStore(context) }
    var version by remember { mutableIntStateOf(0) }
    val today = LocalDate.now()
    val locale = trackerLocale()
    val dayFormat = remember(locale) { DateTimeFormatter.ofPattern("EEE d", locale) }

    // Read everything once per change so the numbers and the grids agree.
    val snapshot = remember(version) {
        Triple(tracker.currentStreak(today), tracker.bestStreak(), tracker.completion(today, 30))
    }
    val (streak, best, percent) = snapshot

    fun toggle(date: LocalDate, prayer: Int) {
        profiles.setDone("${TrackerStore.PRAYER_IDS[prayer]}@$date", !tracker.isPrayed(date, prayer))
        version++
    }

    ToolScaffold(title = stringResource(R.string.tool_prayer_tracker), onBack = onBack, subtitle = stringResource(R.string.pt_intro)) {
        item {
            KitCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Stat(stringResource(R.string.pt_streak), streak.toString(), stringResource(R.string.pt_days), Modifier.weight(1f))
                    Stat(stringResource(R.string.pt_best), best.toString(), stringResource(R.string.pt_days), Modifier.weight(1f))
                    Stat(stringResource(R.string.pt_month), percent?.let { "$it%" } ?: "–", null, Modifier.weight(1f))
                }
            }
        }
        if (tracker.isExcused(today)) {
            item { NoteText(stringResource(R.string.pt_excused_note)) }
        }

        item { SectionLabel(stringResource(R.string.pt_week)) }
        item {
            KitCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(64.dp))
                    PRAYER_SHORT.forEach {
                        Text(
                            stringResource(it), fontSize = 11.sp, color = Sky.Muted, textAlign = TextAlign.Center,
                            maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                        )
                    }
                }
                for (back in 0L..6L) {
                    val date = today.minusDays(back)
                    val excused = remember(version, date) { tracker.isExcused(date) }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            date.format(dayFormat), fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            fontWeight = if (back == 0L) FontWeight.Bold else FontWeight.Normal, color = Sky.Ink,
                            modifier = Modifier.width(64.dp)
                        )
                        if (excused) {
                            Text(
                                stringResource(R.string.pt_excused_day), fontSize = 13.sp, color = Sky.AmberInk,
                                textAlign = TextAlign.Center, modifier = Modifier.weight(5f)
                            )
                        } else {
                            for (p in 0 until TrackerStore.PRAYER_COUNT) {
                                val on = remember(version, date, p) { tracker.isPrayed(date, p) }
                                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    PrayerDot(on = on, label = stringResource(PRAYER_SHORT[p])) { toggle(date, p) }
                                }
                            }
                        }
                    }
                }
            }
        }
        item { NoteText(stringResource(R.string.pt_tap_hint)) }

        item { SectionLabel(stringResource(R.string.pt_history)) }
        item {
            KitCard {
                // 5 weeks ending today, newest in the bottom-right corner.
                val start = today.minusDays(34)
                for (week in 0 until 5) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        for (d in 0 until 7) {
                            val date = start.plusDays((week * 7 + d).toLong())
                            val count = remember(version, date) { tracker.count(date) }
                            val excused = remember(version, date) { tracker.isExcused(date) }
                            Box(
                                Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(heatColor(count, excused), RoundedCornerShape(10.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    date.dayOfMonth.toString(), fontSize = 10.sp,
                                    color = when {
                                        Sky.dark -> if (count >= 1 || excused) Color.White else Sky.InkSoft
                                        count >= 4 && !excused -> Color.White
                                        count in 1..3 && !excused -> Color(0xFF24443F)
                                        else -> Sky.Muted
                                    }
                                )
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(stringResource(R.string.pt_legend_none), fontSize = 11.sp, color = Sky.Muted)
                    (0..5).forEach { Box(Modifier.size(12.dp).background(heatColor(it, false), CircleShape)) }
                    Text(stringResource(R.string.pt_legend_all), fontSize = 11.sp, color = Sky.Muted)
                    Spacer(Modifier.width(8.dp))
                    Box(Modifier.size(12.dp).background(heatColor(0, true), CircleShape))
                    Text(stringResource(R.string.pt_excused_day), fontSize = 11.sp, color = Sky.Muted, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String, unit: String?, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 32.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = Sky.Ink, maxLines = 1)
        if (unit != null) Text(unit, fontSize = 12.sp, color = Sky.Muted, maxLines = 1)
        Text(
            label, fontSize = 12.sp, color = Sky.InkSoft, textAlign = TextAlign.Center,
            maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 15.sp
        )
    }
}

@Composable
private fun PrayerDot(on: Boolean, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (on) Sky.Teal else Sky.Card,
        border = if (on) null else BorderStroke(1.5.dp, Color(0xFFAEB7C2)),
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (on) Icon(Icons.Outlined.Check, contentDescription = label, tint = Color.White, modifier = Modifier.size(18.dp))
        }
    }
}

private fun heatColor(count: Int, excused: Boolean): Color = if (Sky.dark) when {
    // In the dark theme the scale runs from a visible slate to a bright mint, so empty and full days
    // are both easy to tell apart from the card.
    excused -> Color(0xFF5A4520)
    count <= 0 -> Color(0xFF263247)
    count == 1 -> Color(0xFF1F4D47)
    count == 2 -> Color(0xFF226A5F)
    count == 3 -> Color(0xFF2A8A7A)
    count == 4 -> Color(0xFF36AA95)
    else -> Color(0xFF55CDB3)
} else when {
    excused -> Sky.AmberBg
    count <= 0 -> Sky.Line
    count == 1 -> Color(0xFFCFE5E1)
    count == 2 -> Color(0xFFA3CEC6)
    count == 3 -> Color(0xFF6FB0A4)
    count == 4 -> Color(0xFF3C8C7F)
    else -> Sky.Teal
}

// ---------------------------------------------------------------- Fasting tracker

private val REASON_LABELS = mapOf(
    TrackerStore.Reason.ILLNESS to R.string.ft_r_illness,
    TrackerStore.Reason.TRAVEL to R.string.ft_r_travel,
    TrackerStore.Reason.MENSTRUATION to R.string.ft_r_menstruation,
    TrackerStore.Reason.PREGNANCY to R.string.ft_r_pregnancy,
    TrackerStore.Reason.OTHER to R.string.ft_r_other
)

@Composable
fun FastTrackerToolScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val tracker = remember { TrackerStore(context) }
    var version by remember { mutableIntStateOf(0) }
    val all = remember(version) { tracker.missedFasts() }
    val owed = all.filter { it.madeUp == null }
    val done = all.filter { it.madeUp != null }
    val locale = trackerLocale()
    val dateFormat = remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale) }
    var adding by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<TrackerStore.MissedFast?>(null) }

    ToolScaffold(title = stringResource(R.string.tool_fast_tracker), onBack = onBack, subtitle = stringResource(R.string.ft_intro)) {
        item {
            KitCard {
                Row(Modifier.fillMaxWidth()) {
                    Stat(stringResource(R.string.ft_owed), owed.size.toString(), null, Modifier.weight(1f))
                    Stat(stringResource(R.string.ft_done), done.size.toString(), null, Modifier.weight(1f))
                }
            }
        }
        item {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                PrimaryButton(stringResource(R.string.ft_add), onClick = { adding = true })
            }
        }
        if (all.isEmpty()) {
            item { EmptyState(stringResource(R.string.ft_empty)) }
        }
        if (owed.isNotEmpty()) {
            item { SectionLabel(stringResource(R.string.ft_section_owed)) }
            items(owed, key = { it.id }) { f ->
                FastRow(
                    title = f.date.format(dateFormat),
                    detail = stringResource(REASON_LABELS.getValue(f.reason)),
                    actionText = stringResource(R.string.ft_mark),
                    onAction = { tracker.setMadeUp(f.id, LocalDate.now()); version++ },
                    onDelete = { deleting = f }
                )
            }
        }
        if (done.isNotEmpty()) {
            item { SectionLabel(stringResource(R.string.ft_section_done)) }
            items(done, key = { it.id }) { f ->
                FastRow(
                    title = f.date.format(dateFormat),
                    detail = stringResource(REASON_LABELS.getValue(f.reason)) + " · " +
                        stringResource(R.string.ft_made_up_on, f.madeUp!!.format(dateFormat)),
                    actionText = stringResource(R.string.ft_undo),
                    onAction = { tracker.setMadeUp(f.id, null); version++ },
                    onDelete = { deleting = f }
                )
            }
        }
        item { NoteText(stringResource(R.string.ft_note)) }
    }

    if (adding) {
        var date by remember { mutableStateOf(LocalDate.now()) }
        var reason by remember { mutableIntStateOf(0) }
        val reasons = TrackerStore.Reason.entries
        AlertDialog(
            onDismissRequest = { adding = false },
            title = { Text(stringResource(R.string.ft_add_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(stringResource(R.string.ft_date), fontSize = 13.sp, color = Sky.Muted)
                    Surface(
                        onClick = {
                            DatePickerDialog(context, { _, y, m, d -> date = LocalDate.of(y, m + 1, d) }, date.year, date.monthValue - 1, date.dayOfMonth)
                                .apply { datePicker.maxDate = System.currentTimeMillis() }
                                .show()
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Sky.Line),
                        color = Sky.Card,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(date.format(dateFormat), fontSize = 16.sp, color = Sky.Ink, modifier = Modifier.padding(14.dp))
                    }
                    Text(stringResource(R.string.ft_reason), fontSize = 13.sp, color = Sky.Muted)
                    reasons.forEachIndexed { i, r ->
                        val on = i == reason
                        Surface(
                            onClick = { reason = i },
                            shape = RoundedCornerShape(50),
                            color = if (on) Sky.Ink else Sky.Card,
                            border = if (on) null else BorderStroke(1.dp, Sky.Line),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                stringResource(REASON_LABELS.getValue(r)), fontSize = 14.sp,
                                color = if (on) Sky.OnInk else Sky.Ink,
                                maxLines = 2, overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    tracker.addMissedFast(date, reasons[reason])
                    version++
                    adding = false
                }) { Text(stringResource(R.string.ft_save)) }
            },
            dismissButton = { TextButton(onClick = { adding = false }) { Text(stringResource(R.string.kit_cancel)) } }
        )
    }

    deleting?.let { f ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            text = { Text(stringResource(R.string.ft_delete_confirm)) },
            confirmButton = {
                TextButton(onClick = { tracker.removeMissedFast(f.id); version++; deleting = null }) {
                    Text(stringResource(R.string.ft_delete), color = Sky.Critical)
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text(stringResource(R.string.kit_cancel)) } }
        )
    }
}

@Composable
private fun FastRow(title: String, detail: String, actionText: String, onAction: () -> Unit, onDelete: () -> Unit) {
    KitCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(detail, fontSize = 13.sp, color = Sky.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Outlined.Delete, contentDescription = stringResource(R.string.ft_delete), tint = Sky.Muted)
            }
        }
        TextButton(onClick = onAction) {
            Text(actionText, color = Sky.Teal, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
