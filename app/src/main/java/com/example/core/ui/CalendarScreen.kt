package com.example.core.ui

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.hijri.HijriCalendar
import com.example.core.hijri.HijriDate
import com.example.core.hijri.HolyNight
import com.example.core.hijri.SacredCalendar
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale


private data class CalEvent(val title: String, val whenText: String, val accent: Color)

@Composable
fun CalendarScreen(
    hijriAdjust: Int,
    plannedFasts: Set<String>,
    modifier: Modifier = Modifier,
    embedded: Boolean = false,
    /** Months and day numbers follow the Gregorian calendar, with the Hijri date small underneath. */
    gregorian: Boolean = false
) {
    val todayHijri = remember(hijriAdjust) { HijriCalendar.fromGregorian(LocalDate.now(), hijriAdjust) }
    var year by remember(gregorian) { mutableStateOf(if (gregorian) LocalDate.now().year else todayHijri.year) }
    var month by remember(gregorian) { mutableStateOf(if (gregorian) LocalDate.now().monthValue else todayHijri.month) }
    val days = remember(year, month, hijriAdjust, gregorian) {
        if (gregorian) {
            val first = LocalDate.of(year, month, 1)
            (0 until first.lengthOfMonth()).map { first.plusDays(it.toLong()) }.map { HijriCalendar.fromGregorian(it, hijriAdjust) to it }
        } else HijriCalendar.monthDays(year, month, hijriAdjust)
    }
    val today = LocalDate.now()
    val locale = appLocale()
    val SHORT = remember(locale) { DateTimeFormatter.ofPattern("d MMM", locale) }
    val SHORT_DAY = remember(locale) { DateTimeFormatter.ofPattern("EEE d MMM", locale) }
    val RANGE = remember(locale) { DateTimeFormatter.ofPattern("d MMM yyyy", locale) }
    val weekdays = remember(locale) {
        java.time.DayOfWeek.entries.map { it.getDisplayName(java.time.format.TextStyle.SHORT, locale) }
    }

    fun shift(delta: Int) {
        var m = month + delta
        var y = year
        if (m < 1) { m = 12; y -= 1 }
        if (m > 12) { m = 1; y += 1 }
        month = m; year = y
    }

    val holyName = mapOf(
        HolyNight.MAWLID to stringResource(R.string.ev_mawlid),
        HolyNight.RAGHAIB to stringResource(R.string.ev_raghaib),
        HolyNight.MIRAJ to stringResource(R.string.ev_miraj),
        HolyNight.BARAAH to stringResource(R.string.ev_baraah),
        HolyNight.QADR to stringResource(R.string.ev_qadr)
    )
    val evening = stringResource(R.string.evening_of, "%s")
    val evRamadan = stringResource(R.string.ev_ramadan_start)
    val evFitr = stringResource(R.string.ev_eid_fitr)
    val evArafah = stringResource(R.string.ev_arafah)
    val evAdha = stringResource(R.string.ev_eid_adha)
    val evAshura = stringResource(R.string.ev_ashura)
    val evWhite = stringResource(R.string.ev_white_days)

    // Events this month.
    val events = buildList {
        days.forEachIndexed { index, (h, g) ->
            val next = days.getOrNull(index + 1)?.first ?: HijriCalendar.fromGregorian(g.plusDays(1), hijriAdjust)
            SacredCalendar.holyNightBefore(next, g.plusDays(1).dayOfWeek)?.let { night ->
                add(CalEvent(holyName.getValue(night), evening.replace("%s", g.format(SHORT_DAY)), CalNight))
            }
            if (h.month == 9 && h.day == 1) add(CalEvent(evRamadan, g.format(SHORT_DAY), CalGold))
            if (h.month == 10 && h.day == 1) add(CalEvent(evFitr, g.format(SHORT_DAY), CalGold))
            if (h.month == 12 && h.day == 9) add(CalEvent(evArafah, g.format(SHORT_DAY), CalGold))
            if (h.month == 12 && h.day == 10) add(CalEvent(evAdha, g.format(SHORT_DAY), CalGold))
            if (h.month == 1 && h.day == 10) add(CalEvent(evAshura, g.format(SHORT_DAY), CalGold))
        }
        val white = days.filter { SacredCalendar.isWhiteDay(it.first) }
        if (white.isNotEmpty()) add(CalEvent(evWhite, "${white.first().second.format(SHORT)} – ${white.last().second.format(SHORT)}", CalMoon))
    }

    // On the Today screen the calendar is one card in the list, so it neither scrolls nor fills the screen.
    val outer = if (embedded) modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    else modifier.fillMaxSize().background(Sky.Ground).verticalScroll(rememberScrollState()).statusBarsPadding().padding(16.dp)
    Column(outer) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp)).background(CalBrush)
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp))
                .padding(horizontal = 14.dp, vertical = 18.dp)
        ) {
            // Header: month in large type, the Gregorian span under it, round glass arrows.
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.Bottom) {
                        val monthName = if (gregorian) java.time.Month.of(month).getDisplayName(java.time.format.TextStyle.FULL_STANDALONE, locale)
                            .replaceFirstChar { it.titlecase(locale) } else hijriMonth(month)
                        Text(monthName, color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif)
                        Spacer(Modifier.width(8.dp))
                        Text("$year", color = CalGold, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 4.dp))
                    }
                    if (days.isNotEmpty()) {
                        val span = if (gregorian) {
                            val a = days.first().first
                            val b = days.last().first
                            "${a.day} ${hijriMonth(a.month)} – ${b.day} ${hijriMonth(b.month)} ${b.year}"
                        } else "${days.first().second.format(RANGE)} – ${days.last().second.format(RANGE)}"
                        Text(span, color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
                    }
                }
                GlassArrow(Icons.AutoMirrored.Filled.KeyboardArrowLeft, stringResource(R.string.prev_month)) { shift(-1) }
                Spacer(Modifier.width(8.dp))
                GlassArrow(Icons.AutoMirrored.Filled.KeyboardArrowRight, stringResource(R.string.next_month)) { shift(1) }
            }
            Spacer(Modifier.height(18.dp))

            // Weekdays.
            Row(Modifier.fillMaxWidth()) {
                weekdays.forEach {
                    Text(
                        it.take(2).uppercase(locale), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp,
                        color = Color.White.copy(alpha = 0.45f), textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            // Days.
            val leading = if (days.isEmpty()) 0 else days.first().second.dayOfWeek.value - 1
            val cells: List<Pair<HijriDate, LocalDate>?> = List(leading) { null } + days
            cells.chunked(7).forEach { week ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                    for (i in 0 until 7) {
                        val cell = week.getOrNull(i)
                        Box(Modifier.weight(1f).height(50.dp), contentAlignment = Alignment.Center) {
                            if (cell != null) DayCell(cell.first, cell.second, cell.second == today, plannedFasts.contains(cell.second.toString()), hijriAdjust, gregorian)
                        }
                    }
                }
            }

            // Legend as small glass pills.
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Legend(CalMoon, stringResource(R.string.legend_white), LegendStyle.FILL)
                Legend(CalAmber, stringResource(R.string.legend_monthu), LegendStyle.DOT)
                Legend(CalNight, stringResource(R.string.legend_holy), LegendStyle.RING)
                Legend(CalRed, stringResource(R.string.legend_noFast), LegendStyle.DOT)
            }
        }

        // Highlights of the month, side by side.
        if (events.isNotEmpty()) {
            Text(
                stringResource(R.string.this_month).uppercase(),
                fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp, color = Sky.Muted,
                modifier = Modifier.padding(start = 6.dp, top = 14.dp, bottom = 8.dp)
            )
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                events.forEach { e ->
                    Column(
                        Modifier.width(168.dp).clip(RoundedCornerShape(20.dp)).background(CalBrush)
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(Modifier.size(width = 26.dp, height = 4.dp).background(e.accent, RoundedCornerShape(2.dp)))
                        Text(e.title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Text(e.whenText, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
        Spacer(Modifier.height(if (embedded) 4.dp else 24.dp))
    }
}

private val CalBrush = Brush.linearGradient(listOf(Color(0xFF101A3A), Color(0xFF1C2A5C), Color(0xFF2A2F6B)))
private val CalGold = Color(0xFFFFD27A)
private val CalMoon = Color(0xFFBFD3FF)
private val CalNight = Color(0xFFB79CFF)
private val CalAmber = Color(0xFFFFB55C)
private val CalRed = Color(0xFFFF7A7A)
private val CalTeal = Color(0xFF5FE0C2)

@Composable
private fun GlassArrow(icon: ImageVector, label: String, onClick: () -> Unit) {
    Box(
        Modifier.size(38.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun DayCell(h: HijriDate, g: LocalDate, isToday: Boolean, planned: Boolean, hijriAdjust: Int, gregorian: Boolean = false) {
    val white = SacredCalendar.isWhiteDay(h)
    val forbidden = SacredCalendar.isForbiddenFast(h)
    val next = HijriCalendar.fromGregorian(g.plusDays(1), hijriAdjust)
    val holy = SacredCalendar.holyNightBefore(next, g.plusDays(1).dayOfWeek) != null
    val monThu = (g.dayOfWeek == DayOfWeek.MONDAY || g.dayOfWeek == DayOfWeek.THURSDAY) && !white && !forbidden && h.month != 9
    Box(contentAlignment = Alignment.Center) {
        if (isToday) Box(Modifier.size(48.dp).background(CalGold.copy(alpha = 0.18f), CircleShape))
        Column(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(
                    when {
                        isToday -> CalGold
                        white -> CalMoon.copy(alpha = 0.22f)
                        else -> Color.Transparent
                    }
                )
                .then(
                    when {
                        holy -> Modifier.border(1.5.dp, CalNight, CircleShape)
                        planned -> Modifier.border(1.5.dp, CalTeal, CircleShape)
                        else -> Modifier
                    }
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val fg = if (isToday) Color(0xFF1B1530) else Color.White
            val big = if (gregorian) g.dayOfMonth else h.day
            val small = if (gregorian) h.day else g.dayOfMonth
            Text("$big", fontSize = 15.sp, fontWeight = if (isToday) FontWeight.Bold else FontWeight.Medium, color = fg, lineHeight = 16.sp)
            Text("$small", fontSize = 9.sp, color = fg.copy(alpha = if (isToday) 0.7f else 0.45f), lineHeight = 10.sp)
        }
        val dot = when {
            forbidden -> CalRed
            monThu -> CalAmber
            else -> null
        }
        if (dot != null) Box(Modifier.align(Alignment.BottomCenter).offset(y = 3.dp).size(4.dp).background(dot, CircleShape))
    }
}

private enum class LegendStyle { FILL, DOT, RING }

@Composable
private fun Legend(color: Color, label: String, style: LegendStyle) {
    Row(
        Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.06f)).padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val m = when (style) {
            LegendStyle.FILL -> Modifier.size(10.dp).background(color.copy(alpha = 0.5f), CircleShape)
            LegendStyle.DOT -> Modifier.size(6.dp).background(color, CircleShape)
            LegendStyle.RING -> Modifier.size(10.dp).border(1.5.dp, color, CircleShape)
        }
        Box(m)
        Spacer(Modifier.width(6.dp))
        Text(label, fontSize = 11.sp, color = Color.White.copy(alpha = 0.75f), maxLines = 1)
    }
}

/** The next notable day from [from]: holy nights (on their eve), Ramadan, the Eids, Arafah, Ashura. */
private data class Upcoming(val name: String, val date: LocalDate, val days: Long)

@Composable
private fun upcomingEvent(from: LocalDate, hijriAdjust: Int): Upcoming? {
    val names = mapOf(
        HolyNight.MAWLID to stringResource(R.string.ev_mawlid),
        HolyNight.RAGHAIB to stringResource(R.string.ev_raghaib),
        HolyNight.MIRAJ to stringResource(R.string.ev_miraj),
        HolyNight.BARAAH to stringResource(R.string.ev_baraah),
        HolyNight.QADR to stringResource(R.string.ev_qadr)
    )
    val ramadan = stringResource(R.string.ev_ramadan_start)
    val fitr = stringResource(R.string.ev_eid_fitr)
    val arafah = stringResource(R.string.ev_arafah)
    val adha = stringResource(R.string.ev_eid_adha)
    val ashura = stringResource(R.string.ev_ashura)
    return remember(from, hijriAdjust, names) {
        var h = HijriCalendar.fromGregorian(from, hijriAdjust)
        for (d in 0L..400L) {
            val g = from.plusDays(d)
            val next = HijriCalendar.fromGregorian(g.plusDays(1), hijriAdjust)
            val name = when {
                h.month == 9 && h.day == 1 -> ramadan
                h.month == 10 && h.day == 1 -> fitr
                h.month == 12 && h.day == 9 -> arafah
                h.month == 12 && h.day == 10 -> adha
                h.month == 1 && h.day == 10 -> ashura
                else -> SacredCalendar.holyNightBefore(next, g.plusDays(1).dayOfWeek)?.let { names.getValue(it) }
            }
            if (name != null) return@remember Upcoming(name, g, d)
            h = next
        }
        null
    }
}

/**
 * The calendar as it sits on Today: this week in one row and the next notable day. Tapping it opens
 * the whole month.
 */
@Composable
fun CalendarStrip(hijriAdjust: Int, plannedFasts: Set<String>, onExpand: () -> Unit, gregorian: Boolean = false) {
    val today = LocalDate.now()
    val locale = appLocale()
    val todayHijri = remember(hijriAdjust, today) { HijriCalendar.fromGregorian(today, hijriAdjust) }
    val monday = today.minusDays((today.dayOfWeek.value - 1).toLong())
    val week = remember(monday, hijriAdjust) { (0L..6L).map { monday.plusDays(it) }.map { HijriCalendar.fromGregorian(it, hijriAdjust) to it } }
    val upcoming = upcomingEvent(today, hijriAdjust)
    val dateFmt = remember(locale) { DateTimeFormatter.ofPattern("d MMM, EEEE", locale) }

    Column(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clip(RoundedCornerShape(28.dp)).background(CalBrush)
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(28.dp)).clickable(onClick = onExpand)
            .padding(horizontal = 12.dp, vertical = 16.dp)
    ) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                val hijriText = "${todayHijri.day} ${hijriMonth(todayHijri.month)} ${todayHijri.year}"
                val gregorianText = today.format(dateFmt)
                Text(
                    if (gregorian) gregorianText else hijriText, color = Color.White, fontSize = 19.sp,
                    fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(if (gregorian) hijriText else gregorianText, color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp)
            }
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.08f)).padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(stringResource(R.string.cal_show_month), color = CalGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = CalGold, modifier = Modifier.size(18.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth()) {
            week.forEach { (h, g) ->
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        g.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, locale).take(2).uppercase(locale),
                        fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.6.sp, color = Color.White.copy(alpha = 0.45f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.height(50.dp), contentAlignment = Alignment.Center) {
                        DayCell(h, g, g == today, plannedFasts.contains(g.toString()), hijriAdjust, gregorian)
                    }
                }
            }
        }
        if (upcoming != null) {
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White.copy(alpha = 0.07f)).padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(8.dp).background(CalNight, CircleShape))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.cal_upcoming).uppercase(locale), color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                    Text(upcoming.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                Text(
                    when (upcoming.days) {
                        0L -> stringResource(R.string.cal_today)
                        1L -> stringResource(R.string.cal_tomorrow)
                        else -> stringResource(R.string.cal_in_days, upcoming.days.toInt())
                    },
                    color = CalGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
