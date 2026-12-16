package com.example.core.ui

import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.draw.rotate
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.hijri.DayMode
import com.example.core.hijri.SacredCalendar
import com.example.core.model.CalendarType
import com.example.core.model.DayTimes
import com.example.core.model.Level
import com.example.core.model.Prayer
import com.example.core.rules.DayPlanner
import com.example.core.rules.Kerahat
import com.example.core.rules.Kind
import com.example.core.rules.Reminder
import java.time.Duration
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val HM = DateTimeFormatter.ofPattern("HH:mm")

@StringRes
fun prayerName(p: Prayer?): Int = when (p) {
    Prayer.FAJR -> R.string.prayer_fajr
    Prayer.SUNRISE -> R.string.prayer_sunrise
    Prayer.DHUHR -> R.string.prayer_dhuhr
    Prayer.ASR -> R.string.prayer_asr
    Prayer.MAGHRIB -> R.string.prayer_maghrib
    Prayer.ISHA -> R.string.prayer_isha
    null -> R.string.period_forenoon
}

@StringRes
fun levelName(level: Level): Int = when (level) {
    Level.FARD -> R.string.level_fard
    Level.WAJIB -> R.string.level_wajib
    Level.SUNNAH_MUAKKADAH -> R.string.level_sunnah_muakkadah
    Level.SUNNAH -> R.string.level_sunnah
    Level.NAFL -> R.string.level_nafl
    Level.ADAB -> R.string.level_adab
}

@Composable
fun countdown(from: LocalDateTime, to: LocalDateTime): String {
    val mins = Duration.between(from, to).toMinutes().coerceAtLeast(0)
    return if (mins >= 60) stringResource(R.string.countdown_h_m, (mins / 60).toInt(), (mins % 60).toInt())
    else stringResource(R.string.countdown_m, mins.toInt())
}

fun skyPhase(now: LocalDateTime, t: DayTimes): SkyPhase = when {
    now.isBefore(t.at(Prayer.FAJR)) || !now.isBefore(t.at(Prayer.ISHA)) -> SkyPhase.NIGHT
    now.isBefore(t.at(Prayer.SUNRISE).plusMinutes(30)) -> SkyPhase.DAWN
    now.isBefore(t.at(Prayer.ASR)) -> SkyPhase.DAY
    now.isBefore(t.at(Prayer.MAGHRIB).minusMinutes(20)) -> SkyPhase.AFTERNOON
    else -> SkyPhase.DUSK
}

@Composable
fun TodayScreen(
    state: TodayState,
    onRequestLocation: () -> Unit,
    onToggleDone: (Reminder) -> Unit,
    onPlanFast: (Reminder) -> Unit,
    onOpenQibla: () -> Unit,
    onOpenDhikr: (Reminder) -> Unit = {},
    onOpenSupport: () -> Unit = {},
    onOpenQuran: () -> Unit = {},
    onOpenQuranFor: (Reminder) -> Unit = { onOpenQuran() },
    quranLanguage: String = "tr",
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showNudge by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        DonationNudge.recordActiveDay(context)
        showNudge = DonationNudge.shouldShow(context)
    }
    val today = state.today
    val tomorrow = state.tomorrow
    val dark = state.mode == DayMode.RAMADAN || state.mode == DayMode.LAST_TEN_NIGHTS
    val bg = if (dark) Sky.Night else Sky.Ground
    var expanded by remember { mutableStateOf(true) }

    if (state.profile.place == null || today == null || tomorrow == null) {
        LocationPrompt(state.locating, onRequestLocation, modifier)
        return
    }

    val now = state.now
    val (period, periodEnd) = DayPlanner.currentPeriod(now, today, tomorrow)
    val (nextPrayer, nextAt) = DayPlanner.nextPrayer(now, today, tomorrow)
    val currentId = period?.name?.lowercase()
    val currentReminder = state.reminders.firstOrNull { it.ruleId == currentId && it.kind == Kind.PRAYER }
    val upcoming = state.reminders.filter { r ->
        r != currentReminder && (r.time.isAfter(now) || (r.endTime?.isAfter(now) == true && r.kind != Kind.PRAYER))
    }
    // The list grows through the day: an act appears once the prayer time it belongs to has begun
    // (Tahajjud, then Fajr up to Dhuhr, then Dhuhr up to Asr, and so on), and stays there so a missed
    // act can still be ticked later. Time-window warnings disappear once their moment has passed;
    // kerahat is shown in its own card instead of on the list.
    val tahajjudStart = state.reminders.firstOrNull { it.ruleId == "tahajjud" }?.time
    val wholeDay = state.reminders.filter {
        !it.ruleId.startsWith("kerahat_") &&
            (it.kind != Kind.WARNING || it.time.isAfter(now)) &&
            !periodGate(it.time, today, tahajjudStart).isAfter(now)
    }
    val kerahat = Kerahat.current(now, today)
    val todayTimes = today
    val nowSection = sectionOf(now, todayTimes)
    val groups = wholeDay.groupBy { sectionOf(it.time, todayTimes) }
    // Sections the user opened or closed by hand stay that way for the rest of the day, also after
    // switching to another tab and back.
    val openSections = remember(now.toLocalDate()) { SectionMemory.forDay(now.toLocalDate()) }

    LazyColumn(modifier = modifier.fillMaxSize().background(bg)) {
        item {
            SkyHeader(
                state = state,
                titleRes = if (state.fastingToday && period == Prayer.ISHA && now.isBefore(today.at(Prayer.FAJR))) R.string.r_suhoor else prayerName(period),
                subtitle = stringResource(R.string.next_in, stringResource(prayerName(nextPrayer)), countdown(now, nextAt)),
                onLocation = onRequestLocation,
                onQibla = onOpenQibla
            )
        }
        if (!today.fromNetwork) {
            item {
                Text(
                    stringResource(R.string.offline_times),
                    color = if (dark) Color(0xFFA9B6DA) else Sky.Muted,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(start = 24.dp, top = 10.dp)
                )
            }
        }
        if (kerahat != null) {
            item { KerahatCard(kerahat, now, dark) }
        }
        if (currentReminder != null) {
            item {
                NowCard(
                    reminder = currentReminder,
                    periodEnd = periodEnd,
                    done = currentReminder.id in state.done,
                    dark = dark,
                    onToggle = { onToggleDone(currentReminder) }
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth().tourTarget("list").padding(start = 24.dp, end = 12.dp, top = 20.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(R.string.coming_up).uppercase(),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.8.sp,
                    color = if (dark) Color(0xFFA9B6DA) else Sky.Muted,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        if (wholeDay.isEmpty()) {
            item {
                Text(
                    stringResource(R.string.nothing_left),
                    color = if (dark) Color(0xFFA9B6DA) else Sky.Muted,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
                )
            }
        }
        // The day in its natural parts. Past parts whose acts are all done fold away by themselves;
        // a past part with something still open stays open, so nothing quietly disappears.
        DaySection.entries.forEach { sec ->
            val list = groups[sec] ?: return@forEach
            val countable = list.filter { it.isTickable() }
            val doneN = countable.count { it.id in state.done }
            val isPast = sec.ordinal < nowSection.ordinal
            val pending = if (isPast) countable.size - doneN else 0
            val open = openSections[sec] ?: !(isPast && pending == 0)
            item(key = "sec_${sec.name}") {
                SectionHeader(
                    title = stringResource(sec.title), isNow = sec == nowSection, done = doneN, total = countable.size,
                    pending = pending, open = open, dark = dark, onClick = { openSections[sec] = !open }
                )
            }
            if (open) items(list, key = { it.id }) { r ->
            ReminderRow(
                reminder = r,
                done = r.id in state.done,
                planned = r.fastDate?.let { state.profile.plannedFasts.contains(it.toString()) } ?: false,
                past = r.time.isBefore(now) && r.id in state.done,
                dark = dark,
                onToggle = { onToggleDone(r) },
                onPlanFast = { onPlanFast(r) },
                onOpen = when (r.kind) {
                    Kind.DHIKR -> ({ onOpenDhikr(r) })
                    Kind.QURAN -> ({ onOpenQuranFor(r) })
                    else -> null
                }
            )
            }
        }
        item(key = "continue") { ContinueReadingCard(language = quranLanguage, dark = dark, onOpen = onOpenQuran) }
        item(key = "calendar") {
            // The whole month by default; it can be folded down to the week.
            var calendarOpen by rememberSaveable { mutableStateOf(true) }
            if (calendarOpen) {
                Column(Modifier.tourTarget("calendar")) {
                    CalendarScreen(
                        hijriAdjust = state.profile.hijriAdjust, plannedFasts = state.profile.plannedFasts, embedded = true,
                        gregorian = state.profile.calendar == CalendarType.GREGORIAN
                    )
                    TextButton(onClick = { calendarOpen = false }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                        Text(stringResource(R.string.cal_hide_month), color = if (dark) Color(0xFFC9D6FF) else Sky.InkSoft)
                    }
                }
            } else {
                Box(Modifier.tourTarget("calendar")) {
                    CalendarStrip(
                        hijriAdjust = state.profile.hijriAdjust, plannedFasts = state.profile.plannedFasts, onExpand = { calendarOpen = true },
                        gregorian = state.profile.calendar == CalendarType.GREGORIAN
                    )
                }
            }
        }
        if (DonationNudge.mayAsk(context)) item { SupportStrip(dark = dark, onSupport = onOpenSupport) }
        if (showNudge) {
            item {
                DonationNudgeCard(
                    dark = dark,
                    onSupport = { DonationNudge.later(context); showNudge = false; onOpenSupport() },
                    onLater = { DonationNudge.later(context); showNudge = false },
                    onNever = { DonationNudge.never(context); showNudge = false }
                )
            }
        }
        item { Spacer(Modifier.height(24.dp)) }
    }
}

private object SectionMemory {
    private var day: java.time.LocalDate? = null
    private val open = mutableStateMapOf<DaySection, Boolean>()
    fun forDay(d: java.time.LocalDate): MutableMap<DaySection, Boolean> {
        if (day != d) { open.clear(); day = d }
        return open
    }
}

private val DIAL_PRAYERS = listOf(
    "tahajjud" to R.string.dial_tahajjud, "fajr" to R.string.pt_s_fajr, "ishraq" to R.string.dial_ishraq,
    "duha" to R.string.dial_duha, "dhuhr" to R.string.pt_s_dhuhr, "asr" to R.string.pt_s_asr,
    "maghrib" to R.string.pt_s_maghrib, "awwabin" to R.string.dial_awwabin, "isha" to R.string.pt_s_isha,
    "witr" to R.string.dial_witr
)

/** The prayers of today's plan, in order, for the dial. */
@Composable
private fun dialMarks(state: TodayState): List<DialMark> =
    DIAL_PRAYERS.mapNotNull { (id, res) ->
        state.reminders.firstOrNull { it.ruleId == id }?.let { DialMark(stringResource(res), it.time) }
    }.sortedBy { it.time }

@Composable
private fun SkyHeader(
    state: TodayState,
    @StringRes titleRes: Int,
    subtitle: String,
    onLocation: () -> Unit,
    onQibla: () -> Unit
) {
    val today = state.today!!
    val tomorrow = state.tomorrow!!
    val now = state.now
    val colors = skyColors(skyPhase(now, today), state.mode)
    val hijri = state.hijri

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(340.dp)
            .tourTarget("dial")
            .background(Brush.verticalGradient(listOf(colors[0], colors[1], colors[2]), endY = 290f * 3f))
    ) {
        SkyDial(now = now, today = today, marks = dialMarks(state), modifier = Modifier.fillMaxSize())

        Row(
            modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 24.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                FitLineText(now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", appLocale())), fontSize = 13.sp, color = Color.White.copy(alpha = 0.8f), fontWeight = FontWeight.Medium)
            }
            Column(horizontalAlignment = Alignment.End) {
                Surface(
                    onClick = onLocation,
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = stringResource(R.string.change_location), tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        FitLineText(
                            state.profile.place?.name ?: "",
                            fontSize = 13.sp, color = Color.White,
                            modifier = Modifier.widthIn(max = 132.dp)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Surface(
                    onClick = onQibla,
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Explore, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.qibla), color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }

        // The current prayer time and what is left of it sit in the empty space inside the arc, so they
        // never cover the prayer names drawn along it.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 66.dp)
                .widthIn(max = 210.dp)
        ) {
            FitLineText(stringResource(titleRes), fontSize = 34.sp, color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp, minScale = 0.55f)
            FitLineText(subtitle, fontSize = 14.sp, color = Sky.SunText, fontWeight = FontWeight.SemiBold)
        }

        if (hijri != null) {
            Text(
                text = modeLabel(state),
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 14.dp)
            )
        }
    }
}

@Composable
fun modeLabel(state: TodayState): String {
    val h = state.hijri ?: return ""
    val dateText = "${h.day} ${hijriMonth(h.month)} ${h.year}"
    return when (state.mode) {
        DayMode.RAMADAN -> stringResource(R.string.mode_ramadan, h.day)
        DayMode.LAST_TEN_NIGHTS -> stringResource(R.string.mode_last_ten, h.day)
        DayMode.EID_AL_FITR -> stringResource(R.string.mode_eid_fitr)
        DayMode.DHUL_HIJJAH_TEN -> stringResource(R.string.mode_dhul_hijjah)
        DayMode.ARAFAH -> stringResource(R.string.mode_arafah)
        DayMode.EID_AL_ADHA -> stringResource(R.string.mode_eid_adha)
        DayMode.ASHURA -> stringResource(R.string.mode_ashura)
        DayMode.SACRED_MONTHS -> stringResource(R.string.mode_sacred, dateText)
        DayMode.NORMAL -> if (SacredCalendar.isWhiteDay(h)) stringResource(R.string.mode_white_day, h.day - 12, dateText)
        else stringResource(R.string.mode_normal, dateText)
    }
}

/**
 * The arc of the day (sunrise to sunset) or of the night (sunset to dawn), and on it one glowing,
 * breathing ring where we are now. Nothing else is drawn on the arc.
 */
/** One prayer on the dial: its short name and time. */
class DialMark(val label: String, val time: LocalDateTime)

/**
 * The worship day as an arc: it begins at tahajjud and ends at witr. Each prayer of the day is a
 * small dot (filled once its time has passed) with its name beside it when there is room, and the
 * glowing ring is the present moment moving along the day.
 */
@Composable
private fun SkyDial(now: LocalDateTime, today: DayTimes, marks: List<DialMark>, modifier: Modifier) {
    val sunrise = today.at(Prayer.SUNRISE)
    val sunset = today.at(Prayer.MAGHRIB)
    val isDay = !now.isBefore(sunrise) && now.isBefore(sunset)
    val start = marks.firstOrNull()?.time ?: today.at(Prayer.FAJR).minusHours(4)
    val end = marks.lastOrNull()?.time?.takeIf { it.isAfter(start) } ?: today.at(Prayer.ISHA).plusMinutes(10)
    val total = Duration.between(start, end).seconds.toFloat().coerceAtLeast(1f)
    // Prayers sit at equal steps along the arc so every name has room; the present moment moves
    // between the two prayers around it in proportion to the time between them.
    val times = marks.map { it.time }
    fun frac(t: LocalDateTime): Float {
        if (times.size < 2) return (Duration.between(start, t).seconds / total).coerceIn(0f, 1f)
        if (!t.isAfter(times.first())) return 0f
        if (!t.isBefore(times.last())) return 1f
        val i = times.indexOfLast { !it.isAfter(t) }.coerceIn(0, times.size - 2)
        val a = times[i]
        val b = times[i + 1]
        val span = Duration.between(a, b).seconds.toFloat().coerceAtLeast(1f)
        val part = (Duration.between(a, t).seconds / span).coerceIn(0f, 1f)
        return (i + part) / (times.size - 1)
    }
    fun markFrac(index: Int, t: LocalDateTime): Float =
        if (times.size < 2) frac(t) else index.toFloat() / (times.size - 1)
    val f = frac(now)
    val pulse by rememberInfiniteTransition(label = "dial").animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val glow = if (isDay) Sky.Sun else Sky.Moon
    val measurer = rememberTextMeasurer()
    val labelStyle = TextStyle(color = Color.White.copy(alpha = 0.8f), fontSize = 9.sp, fontWeight = FontWeight.Medium)

    Canvas(modifier) {
        if (size.width < 40f || size.height < 40f) return@Canvas
        val horizonY = size.height * (290f / 340f)
        val r = size.width * (138f / 390f)
        val cx = size.width / 2f
        fun angle(fr: Float): Double = PI * (1.0 - fr)
        fun point(fr: Float): Offset {
            val th = angle(fr)
            return Offset(cx + r * cos(th).toFloat(), horizonY - r * sin(th).toFloat())
        }
        val arcTopLeft = Offset(cx - r, horizonY - r)
        val arcSize = Size(2 * r, 2 * r)
        drawArc(
            color = Color.White.copy(alpha = 0.28f), startAngle = 180f, sweepAngle = 180f, useCenter = false,
            topLeft = arcTopLeft, size = arcSize,
            style = Stroke(width = 1.5.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        // The part of the day already lived, a little brighter.
        drawArc(
            color = glow.copy(alpha = 0.6f), startAngle = 180f, sweepAngle = 180f * f, useCenter = false,
            topLeft = arcTopLeft, size = arcSize,
            style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
        )
        // Kerahat times, when no prayer is performed: a soft red stretch of the arc.
        Kerahat.windows(today).forEach { w ->
            val a = frac(w.start)
            val b = frac(w.end)
            if (b > a) drawArc(
                color = Color(0xFFFF8A80).copy(alpha = 0.7f), startAngle = 180f + 180f * a, sweepAngle = 180f * (b - a),
                useCenter = false, topLeft = arcTopLeft, size = arcSize,
                style = Stroke(width = 3.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
            )
        }
        drawRect(Color(0xFF0E1A2B).copy(alpha = 0.55f), topLeft = Offset(0f, horizonY), size = Size(size.width, size.height - horizonY))

        // Prayer dots and names. Names go outside the arc; when two prayers are close, the next name
        // goes inside, and if that is crowded too, only the dot is drawn.
        val minGap = 0.075f
        var lastOut = -1f
        var lastIn = -1f
        marks.forEachIndexed { idx, m ->
            val fr = markFrac(idx, m.time)
            val p = point(fr)
            if (!m.time.isAfter(now)) {
                drawCircle(Color.White.copy(alpha = 0.92f), radius = 3.2.dp.toPx(), center = p)
            } else {
                drawCircle(Color(0xFF0E1A2B).copy(alpha = 0.45f), radius = 3.6.dp.toPx(), center = p)
                drawCircle(Color.White.copy(alpha = 0.85f), radius = 3.6.dp.toPx(), center = p, style = Stroke(width = 1.4.dp.toPx()))
            }
            val outside = lastOut < 0f || fr - lastOut >= minGap
            val inside = !outside && (lastIn < 0f || fr - lastIn >= minGap)
            if (outside || inside) {
                val layout = measurer.measure(m.label, labelStyle)
                val w = layout.size.width.toFloat()
                val h = layout.size.height.toFloat()
                val th = angle(fr)
                val ux = cos(th).toFloat()
                val uy = -sin(th).toFloat()
                val reach = 7.dp.toPx() + kotlin.math.abs(ux) * w / 2f + kotlin.math.abs(uy) * h / 2f
                val dir = if (outside) 1f else -1f
                val c = Offset(p.x + ux * reach * dir, p.y + uy * reach * dir)
                val x = (c.x - w / 2f).coerceAtMost(size.width - w - 2f).coerceAtLeast(2f)
                val y = (c.y - h / 2f).coerceAtMost(size.height - h - 2f).coerceAtLeast(2f)
                drawText(layout, topLeft = Offset(x, y))
                if (outside) lastOut = fr else lastIn = fr
            }
        }

        // The present moment: a soft halo that breathes, and a bright rim with a clear centre.
        val body = point(f)
        val ringR = 11.dp.toPx()
        for (k in 4 downTo 1) {
            drawCircle(glow.copy(alpha = (0.05f + 0.07f * pulse) * (5 - k) / 4f), radius = ringR + (5 * k).dp.toPx() * (0.75f + 0.35f * pulse), center = body)
        }
        drawCircle(glow.copy(alpha = 0.55f + 0.35f * pulse), radius = ringR + 2.dp.toPx(), center = body, style = Stroke(width = 5.dp.toPx()))
        drawCircle(Color.White.copy(alpha = 0.85f + 0.15f * pulse), radius = ringR, center = body, style = Stroke(width = 2.5.dp.toPx()))
    }
}


/**
 * When the prayer time a moment belongs to begins: Tahajjud (the last third of the night), Fajr,
 * Dhuhr, Asr, Maghrib or Isha. Moments before Tahajjud count from midnight.
 */
fun periodGate(t: LocalDateTime, day: DayTimes, tahajjud: LocalDateTime?): LocalDateTime {
    val starts = listOfNotNull(
        tahajjud,
        day.at(Prayer.FAJR), day.at(Prayer.DHUHR), day.at(Prayer.ASR), day.at(Prayer.MAGHRIB), day.at(Prayer.ISHA)
    ).sorted()
    return starts.lastOrNull { !it.isAfter(t) } ?: t.toLocalDate().atStartOfDay()
}

/** Shown while a kerahat time is on: no prayer is performed now, and when it ends. */
@Composable
private fun KerahatCard(w: Kerahat.Window, now: LocalDateTime, dark: Boolean) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (dark) Color(0xFF3A1E2A) else Color(0xFFFFEDEA),
        border = BorderStroke(1.dp, if (dark) Color(0xFF7A3B4F) else Color(0xFFF3B9AE)),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 16.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.kerahat_now),
                    fontSize = 16.sp, fontWeight = FontWeight.Bold,
                    color = if (dark) Color(0xFFFFD6DE) else Color(0xFF8A2B1C),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    stringResource(R.string.kerahat_ends_in, countdown(now, w.end)),
                    fontSize = 12.sp, color = if (dark) Color(0xFFE9B9C4) else Color(0xFF9C4A3B), maxLines = 1
                )
            }
            Text(
                stringResource(w.detail), fontSize = 13.sp,
                color = if (dark) Color(0xFFE9C9D0) else Color(0xFF6B3A31)
            )
        }
    }
}

@Composable
private fun NowCard(reminder: Reminder, periodEnd: LocalDateTime, done: Boolean, dark: Boolean, onToggle: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (dark) Color(0xFF1A2650) else Sky.Card,
        border = if (dark) BorderStroke(1.dp, Color(0xFF2D3A78)) else null,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(top = 16.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(reminder.title),
                    fontSize = 18.sp, fontWeight = FontWeight.Bold,
                    color = if (dark) Color.White else Sky.Ink,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.ends_at, periodEnd.format(HM)), fontSize = 12.sp, color = if (dark) Color(0xFFA9B6DA) else Sky.Muted, maxLines = 1)
            }
            reminder.detail?.let {
                Text(stringResource(it), fontSize = 13.sp, color = if (dark) Color(0xFFA9B6DA) else Sky.InkSoft)
            }
            Button(
                onClick = onToggle,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (done) Sky.Teal else if (dark) Sky.Moon else Sky.Ink,
                    contentColor = if (dark && !done) Color(0xFF2A1B00) else if (done) Color.White else Sky.OnInk
                )
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                // The button already shows a tick icon, so the label drops the "✓" the text carries.
                Text(
                    stringResource(if (done) R.string.prayed else R.string.mark_prayed).replace("✓", "").trim(),
                    fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ReminderRow(
    reminder: Reminder,
    done: Boolean,
    planned: Boolean,
    past: Boolean,
    dark: Boolean,
    onToggle: () -> Unit,
    onPlanFast: () -> Unit,
    onOpen: (() -> Unit)? = null
) {
    val ink = if (dark) Color(0xFFEAF0FF) else Sky.Ink
    val muted = if (dark) Color(0xFFA9B6DA) else Sky.Muted
    Column(Modifier.padding(horizontal = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp).padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                reminder.time.format(HM),
                fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                color = if (past) muted else ink,
                modifier = Modifier.width(56.dp)
            )
            Text(
                stringResource(reminder.title),
                fontSize = 14.sp,
                color = if (done) muted else ink,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
                textDecoration = if (onOpen != null) TextDecoration.Underline else null,
                modifier = Modifier.weight(1f).then(if (onOpen != null) Modifier.clickable(onClick = onOpen) else Modifier)
            )
            Spacer(Modifier.width(8.dp))
            if (reminder.fastDate != null) {
                OutlinedButton(
                    onClick = onPlanFast,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, if (dark) Sky.Moon else Sky.Amber),
                    modifier = Modifier.height(36.dp)
                ) {
                    Text(stringResource(if (planned) R.string.planned else R.string.plan_fast), fontSize = 12.sp, color = if (dark) Sky.Moon else Sky.AmberInk, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            } else {
                LevelChip(reminder.level, dark)
                if (reminder.kind == Kind.PRAYER || reminder.kind == Kind.QURAN || reminder.kind == Kind.DHIKR || reminder.kind == Kind.NIGHT) {
                    Spacer(Modifier.width(6.dp))
                    val toggleLabel = stringResource(reminder.title) + ", " + stringResource(if (done) R.string.prayed else R.string.a11y_mark_done)
                    Surface(
                        onClick = onToggle,
                        shape = RoundedCornerShape(16.dp),
                        color = if (done) Sky.Teal else Color.Transparent,
                        border = if (done) null else BorderStroke(1.5.dp, muted),
                        // Read aloud by screen readers: what the circle is for and whether it is ticked.
                        modifier = Modifier.size(32.dp).semantics { contentDescription = toggleLabel }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            if (done) Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.prayed), tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        HorizontalDivider(color = if (dark) Color(0xFF1E2A52) else Sky.Line)
    }
}

@Composable
fun LevelChip(level: Level, dark: Boolean) {
    val style = levelStyle(level, dark)
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .background(style.bg, shape)
            .then(if (style.outlined) Modifier.border(1.5.dp, style.fg, shape) else Modifier)
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(stringResource(levelName(level)), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = style.fg, maxLines = 1, softWrap = false)
    }
}

@Composable
private fun LocationPrompt(locating: Boolean, onRequestLocation: () -> Unit, modifier: Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0F2747), Color(0xFF35577F), Color(0xFFE9A85F))))
            .statusBarsPadding()
            .padding(28.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.location_needed_title), color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.location_needed_body), color = Color.White.copy(alpha = 0.85f), fontSize = 16.sp)
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onRequestLocation,
            enabled = !locating,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Sky.DeepInk),
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(stringResource(if (locating) R.string.locating else R.string.use_my_location), fontWeight = FontWeight.SemiBold)
        }
    }
}


/** The parts of the day the Today list is grouped into. */
enum class DaySection(@StringRes val title: Int) {
    NIGHT(R.string.sec_night), MORNING(R.string.sec_morning), FORENOON(R.string.sec_forenoon),
    NOON(R.string.sec_noon), AFTERNOON(R.string.sec_afternoon), EVENING(R.string.sec_evening), ISHA(R.string.sec_isha)
}

fun sectionOf(t: LocalDateTime, d: DayTimes): DaySection = when {
    t.isBefore(d.at(Prayer.FAJR)) -> DaySection.NIGHT
    t.isBefore(d.at(Prayer.SUNRISE).plusMinutes(30)) -> DaySection.MORNING
    t.isBefore(d.at(Prayer.DHUHR)) -> DaySection.FORENOON
    t.isBefore(d.at(Prayer.ASR)) -> DaySection.NOON
    t.isBefore(d.at(Prayer.MAGHRIB)) -> DaySection.AFTERNOON
    t.isBefore(d.at(Prayer.ISHA)) -> DaySection.EVENING
    else -> DaySection.ISHA
}

private fun Reminder.isTickable() = fastDate == null &&
    (kind == Kind.PRAYER || kind == Kind.QURAN || kind == Kind.DHIKR || kind == Kind.NIGHT)

@Composable
private fun SectionHeader(title: String, isNow: Boolean, done: Int, total: Int, pending: Int, open: Boolean, dark: Boolean, onClick: () -> Unit) {
    val ink = if (dark) Color(0xFFEAF0FF) else Sky.Ink
    val muted = if (dark) Color(0xFFA9B6DA) else Sky.Muted
    val gold = Color(0xFFE8B04A)
    val allDone = total > 0 && done == total
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(width = 14.dp, height = 3.dp).background(if (isNow) gold else muted.copy(alpha = 0.5f), RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(10.dp))
        Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = ink)
        if (isNow) {
            Spacer(Modifier.width(8.dp))
            Text(
                stringResource(R.string.sec_now), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (dark) Color(0xFF1C2A5C) else Color.White,
                modifier = Modifier.background(gold, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
        Spacer(Modifier.weight(1f))
        when {
            pending > 0 -> Text(
                stringResource(R.string.sec_pending, pending), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                color = if (dark) Sky.Moon else Sky.AmberInk,
                modifier = Modifier.background(if (dark) Color(0xFF3B2E12) else Sky.AmberBg, RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 3.dp)
            )
            total > 0 -> Row(verticalAlignment = Alignment.CenterVertically) {
                if (allDone) Icon(Icons.Filled.Check, contentDescription = null, tint = Sky.Teal, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("$done/$total", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (allDone) Sky.Teal else muted)
            }
        }
        Spacer(Modifier.width(6.dp))
        Icon(
            Icons.Filled.KeyboardArrowDown, contentDescription = stringResource(if (open) R.string.a11y_collapse else R.string.a11y_expand), tint = muted,
            modifier = Modifier.size(22.dp).rotate(if (open) 180f else 0f)
        )
    }
}
