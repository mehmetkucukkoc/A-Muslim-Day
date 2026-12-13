package com.example.core.ui

import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material.icons.automirrored.outlined.VolumeOff
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.core.content.Adhkar
import com.example.core.content.Dhikr
import com.example.core.content.DuaGroup
import com.example.core.content.TimeOfDay
import com.example.data.local.FavoriteEntity
import com.example.ui.WorshipViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

/** The three parts of the Dhikr tab. */
object DhikrSection {
    const val TESBIHAT = 0
    const val DUAS = 1
    const val DHIKR = 2
}

private val PRAYER_NAMES = listOf(R.string.pt_s_fajr, R.string.pt_s_dhuhr, R.string.pt_s_asr, R.string.pt_s_maghrib, R.string.pt_s_isha)
private val PRAYER_KEYS = listOf("fajr", "dhuhr", "asr", "maghrib", "isha")

/** A rough guess of the prayer just prayed, used only when the tab is opened without a choice. */
private fun guessPrayer(): Int {
    val t = LocalTime.now()
    return when {
        t.isBefore(LocalTime.of(11, 0)) -> 0
        t.isBefore(LocalTime.of(15, 0)) -> 1
        t.isBefore(LocalTime.of(17, 45)) -> 2
        t.isBefore(LocalTime.of(19, 45)) -> 3
        else -> 4
    }
}

/** The Dhikr tab, with dua favourites kept in the same list as the other favourites. */
@Composable
fun DhikrTab(
    section: Int,
    onSectionChange: (Int) -> Unit,
    focus: String?,
    onFocusConsumed: () -> Unit,
    onOpenTracker: () -> Unit
) {
    val vm: WorshipViewModel = viewModel()
    val ui by vm.uiState.collectAsState()
    DhikrScreen(
        section = section,
        onSectionChange = onSectionChange,
        focus = focus,
        onFocusConsumed = onFocusConsumed,
        favoriteIds = ui.favoriteItemIds,
        onOpenTracker = onOpenTracker,
        onToggleFavorite = { d, title, meaning, sources, category ->
            vm.toggleFavorite(
                FavoriteEntity(itemId = "dua_" + d.id, itemType = category, title = title, arabicText = d.arabic, meaning = meaning, source = sources, category = category)
            ) {}
        }
    )
}

@Composable
fun DhikrScreen(
    section: Int,
    onSectionChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    focus: String? = null,
    onFocusConsumed: () -> Unit = {},
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (Dhikr, String, String, String, String) -> Unit = { _, _, _, _, _ -> },
    onOpenTracker: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val store = remember { DhikrStore(context).also { it.prune() } }
    val counts = remember { mutableStateMapOf<String, Int>() }
    var todayTotal by remember { mutableIntStateOf(store.total(LocalDate.now())) }
    fun countOf(id: String): Int = counts[id] ?: store.count(id)
    fun setCount(id: String, v: Int) {
        counts[id] = v
        store.setCount(id, v)
        todayTotal = store.total(LocalDate.now())
    }
    var morning by rememberSaveable { mutableStateOf(LocalTime.now().isBefore(LocalTime.of(14, 0))) }
    var prayer by rememberSaveable { mutableIntStateOf(guessPrayer()) }
    var customs by remember { mutableStateOf(store.customs()) }
    // The user's own dhikr come first, right under the "add your own" row, so they are easy to find.
    val counters = customs.map { it.toDhikr() } + Adhkar.COUNTERS
    var selectedId by rememberSaveable {
        mutableStateOf(store.selected.takeIf { id -> counters.any { it.id == id } } ?: Adhkar.COUNTERS.first().id)
    }
    var editing by remember { mutableStateOf<CustomDhikr?>(null) }
    var adding by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()
    var highlight by remember { mutableStateOf<String?>(null) }

    // A tap on a Today item opens the matching part: the tesbihat of that prayer, the dua (scrolled
    // to and framed in gold for a moment), a counter, or the morning or evening remembrances.
    remember(focus) {
        when {
            focus == null -> Unit
            focus.startsWith("@p") -> focus.removePrefix("@p").toIntOrNull()?.let { prayer = it.coerceIn(0, 4) }
            focus == "@morning" -> morning = true
            focus == "@evening" -> morning = false
            Adhkar.COUNTERS.any { it.id == focus } -> { selectedId = focus; store.selected = focus }
        }
        0
    }
    LaunchedEffect(focus) {
        if (focus == null) return@LaunchedEffect
        var target = -1
        if (section == DhikrSection.DUAS) {
            var index = 1
            for (group in DuaGroup.entries) {
                val list = Adhkar.DUAS.filter { it.group == group }
                val at = list.indexOfFirst { it.id == focus }
                if (at >= 0) { target = index + 1 + at; break }
                index += 1 + list.size
            }
            if (target >= 0) highlight = focus
        } else if (section == DhikrSection.DHIKR && (focus == "@morning" || focus == "@evening")) {
            // header, counter, list title, "add your own", the counters, the tracker link, then the morning/evening part
            target = 5 + counters.size
        }
        if (target >= 0) {
            listState.scrollToItem(target)
            // Leave room for the status bar above the card once the list has settled.
            delay(300)
            listState.scrollToItem(target, scrollOffset = -140)
        }
        onFocusConsumed()
    }
    LaunchedEffect(highlight) {
        if (highlight != null) { delay(2600); highlight = null }
    }

    LazyColumn(modifier.fillMaxSize().background(Sky.Ground), state = listState) {
        item { DhikrHeader(todayTotal = todayTotal, section = section, onSectionChange = onSectionChange) }
        when (section) {
            DhikrSection.TESBIHAT -> {
                val steps = Adhkar.tesbihat(prayer)
                val keyOf: (Dhikr) -> String = { it.id + "@" + PRAYER_KEYS[prayer] }
                val done = steps.count { countOf(keyOf(it)) >= it.count }
                item(key = "tsb_head") {
                    TesbihatHeader(
                        prayer = prayer, done = done, total = steps.size,
                        onPrayer = { prayer = it },
                        onReset = { steps.forEach { setCount(keyOf(it), 0) } }
                    )
                }
                items(steps, key = { "tsb_" + it.id + "_" + prayer }) { d ->
                    val key = keyOf(d)
                    DhikrCard(d, count = countOf(key), onCount = {
                        // A counted item (33, 34...) does not stop at its number: it goes on in rounds (34 starts round 2 at 1).
                        val next = if (d.count > 1) countOf(key) + 1 else (countOf(key) + 1).coerceAtMost(d.count)
                        setCount(key, next)
                        BeadClick.play(context)
                        if (next % d.count == 0) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (next == d.count && steps.all { countOf(keyOf(it)) >= it.count }) Gratitude.show(context, Milestone.DHIKR)
                        } else {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    })
                }
            }
            DhikrSection.DUAS -> {
                DuaGroup.entries.forEach { group ->
                    item(key = "g_" + group.name) { GroupTitle(stringResource(group.title)) }
                    items(Adhkar.DUAS.filter { it.group == group }, key = { it.id }) { d ->
                        DuaCard(d, favorite = ("dua_" + d.id) in favoriteIds, highlight = highlight == d.id, onToggleFavorite = onToggleFavorite)
                    }
                }
            }
            else -> {
                val current = counters.firstOrNull { it.id == selectedId } ?: Adhkar.COUNTERS.first()
                item(key = "counter") {
                    CounterCard(current, count = countOf(current.id), onSet = { setCount(current.id, it) })
                }
                item(key = "list_title") { GroupTitle(stringResource(R.string.dhikr_choose)) }
                item(key = "add_custom") { AddCustomRow { adding = true } }
                items(counters, key = { "c_" + it.id }) { d ->
                    val custom = customs.firstOrNull { it.id == d.id }
                    CounterRow(
                        d, count = countOf(d.id), selected = d.id == current.id,
                        onEdit = custom?.let { c -> { editing = c } }
                    ) {
                        selectedId = d.id
                        store.selected = d.id
                        scope.launch { listState.animateScrollToItem(1) }
                    }
                }
                item(key = "tracker") { TrackerLink(onOpenTracker) }
                val list = Adhkar.MORNING_EVENING.filter { it.time == TimeOfDay.BOTH || (it.time == TimeOfDay.MORNING) == morning }
                val meKey: (Dhikr) -> String = { it.id + if (morning) "@m" else "@e" }
                val meDone = list.count { countOf(meKey(it)) >= it.count }
                item(key = "me_head") { MorningEveningHeader(morning, done = meDone, total = list.size) { morning = it } }
                items(list, key = { "me_" + it.id }) { d ->
                    // Morning and evening are counted separately.
                    val key = meKey(d)
                    DhikrCard(d, count = countOf(key), onCount = { setCount(key, (countOf(key) + 1).coerceAtMost(d.count)) })
                }
            }
        }
        item {
            Text(
                stringResource(R.string.content_sources_note), fontSize = 11.sp, color = Sky.Muted,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)
            )
        }
    }

    if (adding || editing != null) {
        CustomDhikrDialog(
            initial = editing,
            onDismiss = { adding = false; editing = null },
            onSave = { name, arabic, target ->
                val e = editing
                if (e == null) {
                    val c = store.addCustom(name, arabic, target)
                    selectedId = c.id
                    store.selected = c.id
                } else {
                    store.updateCustom(e.copy(name = name.trim(), arabic = arabic.trim(), target = target))
                }
                customs = store.customs()
                adding = false; editing = null
                scope.launch { listState.animateScrollToItem(1) }
            },
            onDelete = editing?.let { e ->
                {
                    store.deleteCustom(e.id)
                    customs = store.customs()
                    if (selectedId == e.id) { selectedId = Adhkar.COUNTERS.first().id; store.selected = selectedId }
                    editing = null
                }
            }
        )
    }
}

/** "Add your own dhikr" under the list of counters. */
@Composable
private fun AddCustomRow(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, GoldDeep.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.Add, contentDescription = null, tint = Sky.AmberInk)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.dhikr_custom_add), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
                Text(stringResource(R.string.dhikr_custom_add_d), fontSize = 12.sp, color = Sky.Muted)
            }
        }
    }
}

/** Add or edit a user's own remembrance: its name, optional Arabic, and the target count. */
@Composable
private fun CustomDhikrDialog(
    initial: CustomDhikr?,
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit,
    onDelete: (() -> Unit)?
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var arabic by remember { mutableStateOf(initial?.arabic ?: "") }
    var target by remember { mutableStateOf((initial?.target ?: 100).toString()) }
    val count = target.toIntOrNull()
    val valid = name.isNotBlank() && count != null && count in 1..100_000
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Sky.Card,
        title = { Text(stringResource(if (initial == null) R.string.dhikr_custom_add else R.string.dhikr_custom_edit), color = Sky.Ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                androidx.compose.material3.OutlinedTextField(
                    value = name, onValueChange = { name = it.take(80) }, singleLine = true,
                    label = { Text(stringResource(R.string.dhikr_custom_name)) },
                    placeholder = { Text("Subhanallahi ve bihamdihi") }
                )
                androidx.compose.material3.OutlinedTextField(
                    value = arabic, onValueChange = { arabic = it.take(200) },
                    label = { Text(stringResource(R.string.dhikr_custom_arabic)) },
                    textStyle = ArabicStyle.copy(fontSize = 20.sp)
                )
                androidx.compose.material3.OutlinedTextField(
                    value = target, onValueChange = { v -> target = v.filter { it.isDigit() }.take(6) }, singleLine = true,
                    label = { Text(stringResource(R.string.dhikr_custom_count)) },
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { if (valid) onSave(name, arabic, count!!) }, enabled = valid) {
                Text(stringResource(R.string.dhikr_custom_save), color = if (valid) Sky.Ink else Sky.Muted)
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) TextButton(onClick = onDelete) { Text(stringResource(R.string.dhikr_custom_delete), color = Color(0xFFC0392B)) }
                TextButton(onClick = onDismiss) { Text(stringResource(R.string.kit_cancel), color = Sky.Muted) }
            }
        }
    )
}

// ---- Header ----

private val Gold = Color(0xFFFFD27A)
private val GoldDeep = Color(0xFFE8B04A)
private val Mint = Color(0xFF5FD3B8)

@Composable
private fun DhikrHeader(todayTotal: Int, section: Int, onSectionChange: (Int) -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)).background(HeaderBrush)
    ) {
        Box(
            Modifier.align(Alignment.TopEnd).offset(x = 60.dp, y = (-50).dp).size(200.dp)
                .background(Brush.radialGradient(listOf(Gold.copy(alpha = 0.20f), Color.Transparent)), CircleShape)
        )
        Column(Modifier.statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 20.dp)) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    stringResource(R.string.dhikr_title), color = Color.White, fontSize = 30.sp,
                    fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, modifier = Modifier.weight(1f).padding(start = 4.dp)
                )
                if (todayTotal > 0) {
                    Text(
                        stringResource(R.string.dhikr_today_total, todayTotal), color = Gold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Segmented(
                options = listOf(R.string.dhikr_tab_tesbihat, R.string.dhikr_tab_duas, R.string.dhikr_tab_dhikr),
                selected = section,
                onSelect = onSectionChange
            )
        }
    }
}

// ---- Tesbihat ----

@Composable
private fun TesbihatHeader(prayer: Int, done: Int, total: Int, onPrayer: (Int) -> Unit, onReset: () -> Unit) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            PRAYER_NAMES.forEachIndexed { i, name ->
                val on = i == prayer
                Surface(
                    onClick = { onPrayer(i) },
                    shape = RoundedCornerShape(50),
                    color = if (on) Sky.Ink else Sky.Card,
                    border = if (on) null else BorderStroke(1.dp, Sky.Line),
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        FitLineText(
                            stringResource(name), fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                            color = if (on) Sky.OnInk else Sky.Ink, textAlign = TextAlign.Center, minScale = 0.7f,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }
        Surface(shape = RoundedCornerShape(20.dp), color = Sky.Card, border = BorderStroke(1.dp, Sky.Line.copy(alpha = 0.7f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.tsb_intro), fontSize = 13.sp, lineHeight = 19.sp, color = Sky.InkSoft)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ProgressLine(done, total, Modifier.weight(1f))
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.dhikr_progress, done, total), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Sky.InkSoft)
                    Spacer(Modifier.width(8.dp))
                    SoundToggle()
                    Spacer(Modifier.width(8.dp))
                    RoundAction(Icons.Outlined.Refresh, stringResource(R.string.dhikr_reset), Sky.InkSoft, onReset)
                }
            }
        }
    }
}

@Composable
private fun ProgressLine(done: Int, total: Int, modifier: Modifier) {
    val f by animateFloatAsState(if (total == 0) 0f else done.toFloat() / total, label = "progress")
    Box(modifier.height(8.dp).background(Sky.Line, RoundedCornerShape(50))) {
        Box(
            Modifier.fillMaxWidth(f).height(8.dp)
                .background(if (done == total && total > 0) Sky.Teal else GoldDeep, RoundedCornerShape(50))
        )
    }
}

// ---- Du'as ----

/** A du'a with its title, to share as a card or keep in the favourites. */
@Composable
private fun DuaCard(d: Dhikr, favorite: Boolean, highlight: Boolean, onToggleFavorite: (Dhikr, String, String, String, String) -> Unit) {
    val sources = sourcesText(d)
    val meaning = stringResource(d.meaning)
    val category = stringResource(R.string.dhikr_tab_duas)
    val title = d.title?.let { stringResource(it) } ?: category
    val body = listOf(d.transliteration, meaning).filter { it.isNotBlank() }.joinToString("\n\n")
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Sky.Card,
        border = if (highlight) BorderStroke(2.dp, GoldDeep) else BorderStroke(1.dp, Sky.Line.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = Sky.AmberInk)
            Text(d.arabic, style = ArabicStyle, fontSize = 23.sp, lineHeight = 42.sp, color = Sky.Ink, modifier = Modifier.fillMaxWidth())
            Text(d.transliteration, fontSize = 13.sp, lineHeight = 19.sp, fontStyle = FontStyle.Italic, color = Sky.InkSoft)
            Text(meaning, fontSize = 14.sp, lineHeight = 21.sp, color = Sky.Ink)
            d.note?.let { Text(stringResource(it), fontSize = 13.sp, lineHeight = 19.sp, color = Sky.InkSoft) }
            HorizontalDivider(color = Sky.Line.copy(alpha = 0.6f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(sources, fontSize = 12.sp, color = Sky.Muted, modifier = Modifier.weight(1f))
                RoundAction(
                    if (favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    stringResource(if (favorite) R.string.kit_favorite_remove else R.string.kit_favorite_add),
                    if (favorite) Color(0xFFE0566B) else Sky.InkSoft
                ) { onToggleFavorite(d, title, body, sources, category) }
                Spacer(Modifier.width(8.dp))
                RoundAction(Icons.Outlined.Share, stringResource(R.string.share), Sky.InkSoft) {
                    ShareCards.show(title, d.arabic, meaning, sources, transliteration = d.transliteration)
                }
            }
        }
    }
}

// ---- Dhikr: counter, list, tracker link ----

@Composable
private fun CounterCard(current: Dhikr, count: Int, onSet: (Int) -> Unit) {
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val finished = count > 0 && count % current.count.coerceAtLeast(1) == 0
    val pulse = remember { Animatable(1f) }
    LaunchedEffect(count) {
        if (count > 0) {
            pulse.snapTo(0.96f)
            pulse.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = 500f))
        }
    }
    // Only the ring in the middle counts (with its press effect, haptic and bead click); the rest of the card does not.
    // It does not stop at the number: past 33 it starts again at 1 as round 2, then round 3 at 67, and so on.
    fun countOnce() {
        val next = count + 1
        onSet(next)
        BeadClick.play(context)
        if (next % current.count.coerceAtLeast(1) == 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (next == current.count) Gratitude.show(context, Milestone.DHIKR)
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }
    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color.Transparent,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(Modifier.background(HeaderBrush)) {
                Box(
                    Modifier.align(Alignment.Center).size(320.dp)
                        .background(Brush.radialGradient(listOf((if (finished) Mint else Gold).copy(alpha = 0.10f), Color.Transparent)), CircleShape)
                )
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        stringResource(R.string.dhikr_times, current.count), color = Gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                    Text(
                        current.arabic, style = ArabicStyle.copy(textAlign = TextAlign.Center), fontSize = 30.sp, lineHeight = 52.sp,
                        color = Color.White, modifier = Modifier.fillMaxWidth()
                    )
                    if (current.transliteration.isNotBlank()) {
                        Text(current.transliteration, fontSize = 14.sp, fontStyle = FontStyle.Italic, color = Color.White.copy(alpha = 0.75f), textAlign = TextAlign.Center)
                    }
                    if (current.meaning != 0) {
                        Text(stringResource(current.meaning), fontSize = 13.sp, lineHeight = 18.sp, color = Color.White.copy(alpha = 0.55f), textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.height(4.dp))
                    Box(
                        Modifier
                            .graphicsLayer { scaleX = pulse.value; scaleY = pulse.value }
                            .clip(CircleShape)
                            .clickable { countOnce() }
                    ) {
                        Ring(count = count, target = current.count)
                    }
                    Text(
                        stringResource(if (finished) R.string.dhikr_done else R.string.dhikr_tap),
                        fontSize = 12.sp, color = if (finished) Mint else Color.White.copy(alpha = 0.55f), fontWeight = FontWeight.Medium
                    )
                }
                SoundToggle(onDark = true, modifier = Modifier.align(Alignment.TopEnd).padding(10.dp))
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            PillButton(Icons.AutoMirrored.Filled.Undo, stringResource(R.string.dhikr_undo), Modifier.weight(1f)) {
                if (count > 0) onSet(count - 1)
            }
            PillButton(Icons.Outlined.Refresh, stringResource(R.string.dhikr_reset), Modifier.weight(1f)) { onSet(0) }
        }
        if (current.sources.isNotEmpty()) Text(sourcesText(current), fontSize = 12.sp, color = Sky.Muted, modifier = Modifier.padding(horizontal = 6.dp))
        current.note?.let { Text(stringResource(it), fontSize = 13.sp, lineHeight = 19.sp, color = Sky.InkSoft, modifier = Modifier.padding(horizontal = 6.dp)) }
    }
}

/** One counted remembrance in the list: the text and how many times it is said. */
@Composable
private fun CounterRow(d: Dhikr, count: Int, selected: Boolean, onEdit: (() -> Unit)? = null, onClick: () -> Unit) {
    val done = count >= d.count
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) GoldDeep.copy(alpha = 0.14f) else Sky.Card,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) GoldDeep else Sky.Line.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp)
    ) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(d.arabic, style = ArabicStyle, fontSize = 19.sp, color = Sky.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.fillMaxWidth())
                if (d.transliteration.isNotBlank()) {
                    Text(d.transliteration, fontSize = 12.sp, fontStyle = FontStyle.Italic, color = Sky.InkSoft, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            if (onEdit != null) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Outlined.Edit, contentDescription = stringResource(R.string.dhikr_custom_edit), tint = Sky.Muted)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    stringResource(R.string.dhikr_times, d.count), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Sky.AmberInk,
                    modifier = Modifier.background(GoldDeep.copy(alpha = 0.14f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (done) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Sky.Teal, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                    }
                    Text("$count/" + d.count, fontSize = 12.sp, color = if (done) Sky.Teal else Sky.Muted)
                }
            }
        }
    }
}

@Composable
private fun TrackerLink(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = Sky.Card,
        border = BorderStroke(1.dp, Sky.Line.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 4.dp)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(Modifier.size(40.dp).background(Sky.Teal.copy(alpha = 0.14f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(Icons.Outlined.BarChart, contentDescription = null, tint = Sky.Teal, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.tool_dhikr_tracker), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Sky.Ink)
                Text(stringResource(R.string.tool_dhikr_tracker_d), fontSize = 12.sp, color = Sky.Muted)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Sky.Muted)
        }
    }
}

@Composable
private fun Ring(count: Int, target: Int) {
    val t = target.coerceAtLeast(1)
    val round = if (count <= 0) 1 else (count - 1) / t + 1
    val inRound = if (count <= 0) 0 else (count - 1) % t + 1
    val progress by animateFloatAsState((inRound.toFloat() / t).coerceIn(0f, 1f), label = "ring")
    val done = progress >= 1f
    Box(Modifier.size(210.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 12.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawCircle(Color.White.copy(alpha = 0.05f), radius = size.minDimension / 2 - stroke)
            drawArc(Color.White.copy(alpha = 0.12f), 0f, 360f, false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke))
            drawArc(
                brush = if (done) Brush.sweepGradient(listOf(Mint, Mint)) else Brush.sweepGradient(listOf(GoldDeep, Gold, GoldDeep)),
                startAngle = -90f, sweepAngle = 360f * progress, useCenter = false,
                topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$inRound", fontSize = 60.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = Color.White)
            Text("/ $target", fontSize = 14.sp, color = Color.White.copy(alpha = 0.55f))
            if (round > 1) {
                Text(stringResource(R.string.dhikr_round, round), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Gold)
            }
        }
    }
}

@Composable
private fun PillButton(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(50), color = Sky.Card, border = BorderStroke(1.dp, Sky.Line), modifier = modifier.height(48.dp)) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Sky.InkSoft, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = Sky.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

// ---- Morning & evening ----

@Composable
private fun MorningEveningHeader(morning: Boolean, done: Int, total: Int, onChange: (Boolean) -> Unit) {
    Column(Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GroupTitle(stringResource(R.string.dhikr_tab_morning_evening), padding = false)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TimeToggle(Icons.Outlined.WbSunny, stringResource(R.string.dhikr_morning), morning, Modifier.weight(1f)) { onChange(true) }
            TimeToggle(Icons.Outlined.NightsStay, stringResource(R.string.dhikr_evening), !morning, Modifier.weight(1f)) { onChange(false) }
        }
        Surface(shape = RoundedCornerShape(20.dp), color = Sky.Card, border = BorderStroke(1.dp, Sky.Line.copy(alpha = 0.7f))) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    stringResource(if (morning) R.string.dhikr_morning_d else R.string.dhikr_evening_d),
                    fontSize = 13.sp, lineHeight = 19.sp, color = Sky.InkSoft
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val f by animateFloatAsState(if (total == 0) 0f else done.toFloat() / total, label = "me")
                    Box(Modifier.weight(1f).height(8.dp).background(Sky.Line, RoundedCornerShape(50))) {
                        Box(
                            Modifier.fillMaxWidth(f).height(8.dp)
                                .background(if (done == total && total > 0) Sky.Teal else GoldDeep, RoundedCornerShape(50))
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.dhikr_progress, done, total), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Sky.InkSoft)
                }
            }
        }
    }
}

@Composable
private fun TimeToggle(icon: ImageVector, label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) Sky.Ink else Sky.Card,
        border = if (selected) null else BorderStroke(1.dp, Sky.Line),
        modifier = modifier.height(46.dp)
    ) {
        Row(horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (selected) Gold else Sky.Muted, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Sky.OnInk else Sky.Ink)
        }
    }
}

// ---- Shared pieces ----

@Composable
private fun DhikrCard(d: Dhikr, count: Int?, onCount: (() -> Unit)?, highlight: Boolean = false) {
    val sources = sourcesText(d)
    val meaning = stringResource(d.meaning)
    val done = count != null && count >= d.count
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Sky.Card,
        border = if (highlight) BorderStroke(2.dp, GoldDeep) else BorderStroke(1.dp, if (done) Sky.Teal.copy(alpha = 0.55f) else Sky.Line.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                d.arabic, style = ArabicStyle, fontSize = 23.sp, lineHeight = 42.sp,
                color = if (done) Sky.InkSoft else Sky.Ink, modifier = Modifier.fillMaxWidth()
            )
            Text(d.transliteration, fontSize = 13.sp, lineHeight = 19.sp, fontStyle = FontStyle.Italic, color = Sky.InkSoft)
            Text(meaning, fontSize = 14.sp, lineHeight = 21.sp, color = Sky.Ink)
            d.note?.let { Text(stringResource(it), fontSize = 13.sp, lineHeight = 19.sp, color = Sky.InkSoft) }
            HorizontalDivider(color = Sky.Line.copy(alpha = 0.6f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(sources, fontSize = 12.sp, color = Sky.Muted, modifier = Modifier.weight(1f))
                if (count != null) {
                    // Only the counter counts (with its press effect and haptic), not the whole card.
                    CountBadge(count = count, target = d.count, onCount = if (onCount != null && (d.count > 1 || !done)) onCount else null)
                } else {
                    val duaTitle = stringResource(R.string.dhikr_tab_duas)
                    Surface(
                        onClick = { ShareCards.show(duaTitle, d.arabic, meaning, sources, transliteration = d.transliteration) },
                        shape = CircleShape, color = Sky.Ground, modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.share), tint = Sky.InkSoft, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

/**
 * A small ring that fills as it is tapped; a check when done. It is the only part of a card that counts.
 * A once-only item shows just the green check when done, with no "Read ✓" text beside it.
 */
@Composable
private fun CountBadge(count: Int, target: Int, onCount: (() -> Unit)? = null) {
    val t = target.coerceAtLeast(1)
    val round = if (count <= 0) 1 else (count - 1) / t + 1
    val inRound = if (count <= 0) 0 else (count - 1) % t + 1
    // Done shows the green check at the end of each round; in the middle of a later round the ring fills again.
    val done = if (target > 1) inRound == t else count >= target
    val f by animateFloatAsState((inRound.toFloat() / t).coerceIn(0f, 1f), label = "badge")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .then(if (onCount != null) Modifier.clickable(onClick = onCount) else Modifier)
            .padding(start = 10.dp, top = 4.dp, bottom = 4.dp, end = 4.dp)
    ) {
        if (target > 1 || !done) {
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    if (target > 1) "$inRound / $target" else stringResource(R.string.dhikr_mark_read),
                    fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (done) Sky.Teal else Sky.AmberInk
                )
                if (target > 1 && round > 1) {
                    Text(stringResource(R.string.dhikr_round, round), fontSize = 11.sp, color = Sky.Muted)
                }
            }
            Spacer(Modifier.width(8.dp))
        }
        Box(Modifier.size(34.dp), contentAlignment = Alignment.Center) {
            if (done) {
                Box(Modifier.size(34.dp).background(Sky.Teal, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            } else {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 3.dp.toPx()
                    val inset = stroke / 2
                    val arcSize = Size(size.width - stroke, size.height - stroke)
                    drawArc(Sky.Line, 0f, 360f, false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke))
                    drawArc(GoldDeep, -90f, 360f * f, false, topLeft = Offset(inset, inset), size = arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
                }
                Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = Sky.AmberInk, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun sourcesText(d: Dhikr): String = d.sources.map { sourceLabel(it) }.joinToString(" · ")

@Composable
private fun GroupTitle(text: String, padding: Boolean = true) {
    Row(
        modifier = if (padding) Modifier.padding(start = 22.dp, top = 22.dp, bottom = 6.dp) else Modifier.padding(start = 6.dp, top = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(width = 14.dp, height = 3.dp).background(GoldDeep, RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(8.dp))
        Text(text.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp, color = Sky.Muted)
    }
}

@Composable
private fun Segmented(options: List<Int>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(50)).padding(4.dp)
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selected
            Box(
                Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (on) Color.White else Color.Transparent)
                    .clickable { onSelect(i) },
                contentAlignment = Alignment.Center
            ) {
                FitLineText(
                    stringResource(label), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = if (on) Sky.DeepInk else Color.White.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center, minScale = 0.68f, modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun RoundAction(icon: ImageVector, description: String, tint: Color, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = CircleShape, color = Sky.Ground, modifier = Modifier.size(38.dp)) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(18.dp))
        }
    }
}

/** The speaker button that turns the bead click on or off; the choice is kept. */
@Composable
private fun SoundToggle(onDark: Boolean = false, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var on by remember { mutableStateOf(BeadClick.isOn(context)) }
    val icon = if (on) Icons.AutoMirrored.Outlined.VolumeUp else Icons.AutoMirrored.Outlined.VolumeOff
    val label = stringResource(if (on) R.string.dhikr_sound_off else R.string.dhikr_sound_on)
    val toggle = { on = !on; BeadClick.setOn(context, on) }
    if (onDark) {
        Surface(onClick = toggle, shape = CircleShape, color = Color.White.copy(alpha = 0.12f), modifier = modifier.size(38.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = label, tint = Color.White.copy(alpha = if (on) 0.9f else 0.6f), modifier = Modifier.size(18.dp))
            }
        }
    } else {
        Box(modifier) { RoundAction(icon, label, Sky.InkSoft, toggle) }
    }
}

/**
 * A soft "tick" like one tesbih bead knocking on the next, played on each count.
 * The sound is made here in code (two short decaying tones), so no audio file or outside licence is needed.
 * It plays only when the phone's ringer is on normal (silent or vibrate keeps it quiet) and the speaker button is on.
 */
private object BeadClick {
    private const val RATE = 44100
    private const val PREFS = "core_dhikr"
    private const val KEY_ON = "bead_sound_on"
    private var track: AudioTrack? = null

    fun isOn(context: Context): Boolean =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ON, true)

    fun setOn(context: Context, on: Boolean) {
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean(KEY_ON, on).apply()
    }

    private fun samples(): ShortArray {
        val n = (RATE * 0.09).toInt()
        val out = FloatArray(n)
        val partials = floatArrayOf(2150f, 3380f, 4870f, 6900f)
        val gains = floatArrayOf(1f, 0.55f, 0.32f, 0.16f)
        val decays = floatArrayOf(0.011f, 0.0075f, 0.0055f, 0.0035f)
        val rnd = java.util.Random(7)
        fun hit(start: Int, amp: Float) {
            for (i in start until n) {
                val t = (i - start) / RATE.toFloat()
                var v = 0f
                for (k in partials.indices) {
                    v += gains[k] * kotlin.math.exp(-t / decays[k]) * kotlin.math.sin(2.0 * Math.PI * partials[k] * t).toFloat()
                }
                if (t < 0.0015f) v += (rnd.nextFloat() * 2f - 1f) * (1f - t / 0.0015f) * 0.7f
                out[i] += amp * v
            }
        }
        hit(0, 1f)
        hit((RATE * 0.012).toInt(), 0.4f)
        val peak = out.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1e-6f)
        return ShortArray(n) { i ->
            val fadeOut = if (i > n - 200) (n - i) / 200f else 1f
            (out[i] / peak * 0.5f * fadeOut * Short.MAX_VALUE).toInt().toShort()
        }
    }

    private fun build(): AudioTrack {
        val data = samples()
        val t = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(data.size * 2)
            .build()
        t.write(data, 0, data.size)
        t.setVolume(0.6f)
        track = t
        return t
    }

    fun play(context: Context) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        if (audio.ringerMode != AudioManager.RINGER_MODE_NORMAL || !isOn(context)) return
        runCatching {
            val t = track ?: build()
            if (t.playState == AudioTrack.PLAYSTATE_PLAYING) t.stop()
            t.reloadStaticData()
            t.play()
        }
    }
}
