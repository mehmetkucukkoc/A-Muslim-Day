package com.example.core.ui

import androidx.compose.foundation.layout.RowScope
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import com.example.core.i18n.AppLanguage
import com.example.service.QuranAudioService
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.produceState
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.material3.LocalTextStyle
import com.example.R
import com.example.ui.WorshipViewModel
import com.example.util.QuranRepository
import com.example.util.QuranTranslations
import kotlinx.coroutines.launch

private const val PAGES = 604
private const val MUSHAF_BISMILLAH = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"

/** What the khatm tracker knows about one surah. */
private data class KhatamSurah(
    val number: Int,
    val name: String,
    val arabic: String,
    val place: String,
    val verses: Int,
    val startPage: Int,
    val endPage: Int
)

private fun khatamSurahs(language: String): List<KhatamSurah> {
    val all = QuranRepository.getAllSurahsSync(language)
    return all.mapIndexed { i, s ->
        val loc = QuranTranslations.getLocalizedSurahInfo(s.number, language)
        val end = if (i < all.size - 1) all[i + 1].startPage - 1 else PAGES
        KhatamSurah(s.number, loc.name, s.nameArabic, loc.revelationPlace, s.verseCount, s.startPage, end.coerceAtLeast(s.startPage))
    }
}

/** Which translation the mushaf shows under each verse: the built-in Turkish one, or the app language's own. */
private fun khatamMeaningEdition(context: Context): String? {
    val l = AppLanguage.effective(context)
    return when (l) {
        AppLanguage.TURKISH -> null
        AppLanguage.ARABIC -> "ar.muyassar"
        else -> l.quranEdition ?: "en.sahih"
    }
}

/**
 * The khatm tracker: progress through the 604 mushaf pages, by page, by juz and by surah, a button
 * to continue from the next unread page, and quick ways to open or listen to any page, surah or juz.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KhatamTrackerScreen(
    viewModel: WorshipViewModel,
    onNavigateBack: () -> Unit,
    onOpenPageReader: (Int) -> Unit = {},
    onOpenSurahReader: (Int) -> Unit = {},
    language: String = "tr",
    modifier: Modifier = Modifier
) {
    val ui by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val repoState by QuranRepository.state.collectAsState()
    LaunchedEffect(Unit) { QuranRepository.ensureLoaded(context) }
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var pageFilter by rememberSaveable { mutableIntStateOf(0) }
    var surahFilter by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var confirmReset by remember { mutableStateOf(false) }
    // -1: closed; otherwise the Go-to sheet's first tab. 3 opens it for listening.
    var goTo by remember { mutableIntStateOf(-1) }

    val surahs = remember(language, repoState) { khatamSurahs(language) }
    val readPages = remember(ui.hatimProgress) { ui.hatimProgress.filter { it.type == "PAGE" && it.isRead }.map { it.number }.toSet() }
    val readSurahs = remember(ui.hatimProgress) { ui.hatimProgress.filter { it.type == "SURAH" && it.isRead }.map { it.number }.toSet() }
    fun surahDone(s: KhatamSurah) = s.number in readSurahs || (s.startPage..s.endPage).all { it in readPages }
    val juzDone = (1..30).count { j -> QuranRepository.getJuzPageRange(j).let { (a, b) -> (a..b).all { it in readPages } } }
    // A completed khatam gets its quiet congratulation (only when it is completed now, not on opening).
    var lastJuzDone by remember { mutableIntStateOf(-1) }
    LaunchedEffect(juzDone) {
        if (lastJuzDone in 1..29 && juzDone == 30) Gratitude.show(context, Milestone.KHATAM)
        lastJuzDone = juzDone
    }
    val surahsDone = surahs.count { surahDone(it) }
    val nextPage = (1..PAGES).firstOrNull { it !in readPages && it > (readPages.maxOrNull() ?: 0) } ?: (1..PAGES).firstOrNull { it !in readPages } ?: 1
    val progress = readPages.size.coerceAtMost(PAGES) / PAGES.toFloat()
    fun listen(n: Int) {
        audioCommand(context, QuranAudioService.ACTION_START_NEW, n, 1)
        onOpenSurahReader(n)
    }

    ToolScaffold(
        title = stringResource(R.string.tool_khatam),
        onBack = onNavigateBack,
        header = {
            KhatamHero(progress, readPages.size, juzDone, surahsDone, surahs.size.coerceAtLeast(114), nextPage) { onOpenPageReader(nextPage) }
        }
    ) {
        item {
            GoToRow(onPick = { goTo = it })
        }
        item {
            Box(Modifier.padding(top = 10.dp)) {
                ChoiceChips(
                    listOf(stringResource(R.string.kh_tab_pages), stringResource(R.string.kh_tab_juz), stringResource(R.string.kh_tab_surahs)),
                    tab
                ) { tab = it }
            }
        }
        when (tab) {
            0 -> {
                item {
                    ChoiceChips(
                        listOf(
                            stringResource(R.string.kh_filter_all_fmt, PAGES),
                            stringResource(R.string.kh_filter_read_fmt, readPages.size),
                            stringResource(R.string.kh_filter_left_fmt, PAGES - readPages.size)
                        ),
                        pageFilter
                    ) { pageFilter = it }
                }
                item { NoteText(stringResource(R.string.kh_pages_hint)) }
                val groups = (1..30).mapNotNull { j ->
                    val (a, b) = QuranRepository.getJuzPageRange(j)
                    val shown = (a..b).filter { p -> when (pageFilter) { 1 -> p in readPages; 2 -> p !in readPages; else -> true } }
                    if (shown.isEmpty()) null else Triple(j, a to b, shown)
                }
                items(groups, key = { "pj_" + pageFilter + "_" + it.first }) { g ->
                    val juz = g.first
                    val range = g.second
                    val total = range.second - range.first + 1
                    val read = (range.first..range.second).count { it in readPages }
                    KitCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.q_juz_fmt, juz), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, modifier = Modifier.weight(1f))
                            Text("$read/$total", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (read == total) Sky.Teal else Sky.Muted)
                        }
                        ThinBar(read / total.toFloat(), if (read == total) Sky.Teal else MGoldDeep)
                        g.third.chunked(6).forEach { row ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                row.forEach { p ->
                                    PageCell(
                                        page = p, read = p in readPages, next = p == nextPage,
                                        modifier = Modifier.weight(1f),
                                        onOpen = { onOpenPageReader(p) },
                                        onToggle = { viewModel.togglePageRead(p) }
                                    )
                                }
                                repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }
            1 -> {
                val rows = (1..30).toList().chunked(2)
                items(rows.size, key = { "jr_$it" }) { r ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rows[r].forEach { juz ->
                            val (start, end) = QuranRepository.getJuzPageRange(juz)
                            val total = end - start + 1
                            val read = (start..end).count { it in readPages }
                            JuzTile(
                                juz = juz, read = read, total = total, start = start, end = end,
                                modifier = Modifier.weight(1f),
                                onOpen = { onOpenPageReader(start) },
                                onToggle = { viewModel.setJuzRead(juz, read != total) }
                            )
                        }
                    }
                }
            }
            else -> {
                item { SearchField(query) { query = it } }
                item {
                    ChoiceChips(
                        listOf(stringResource(R.string.kh_filter_all_fmt, surahs.size), stringResource(R.string.kh_filter_read_fmt, surahsDone), stringResource(R.string.kh_filter_left_fmt, surahs.size - surahsDone)),
                        surahFilter
                    ) { surahFilter = it }
                }
                val list = surahs.filter { s ->
                    val q = query.trim()
                    (q.isEmpty() || s.name.contains(q, true) || s.arabic.contains(q) || s.number.toString() == q) &&
                        when (surahFilter) { 1 -> surahDone(s); 2 -> !surahDone(s); else -> true }
                }
                if (list.isEmpty()) item { EmptyState(stringResource(R.string.kit_empty)) }
                items(list, key = { "s_" + it.number }) { s ->
                    val done = surahDone(s)
                    Surface(
                        onClick = { onOpenPageReader(s.startPage) },
                        shape = RoundedCornerShape(22.dp),
                        color = Sky.Card,
                        border = BorderStroke(1.dp, if (done) Sky.Teal.copy(alpha = 0.45f) else Sky.Line.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                    ) {
                        Row(Modifier.padding(start = 10.dp, end = 4.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            SurahBadge(s.number, done)
                            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                                Text(s.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    s.place + " · " + stringResource(R.string.q_verses_fmt, s.verses) + " · " + stringResource(R.string.q_page_fmt, s.startPage),
                                    fontSize = 11.sp, color = Sky.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(s.arabic, fontFamily = QuranFont, fontSize = 18.sp, color = Sky.InkSoft, maxLines = 1, modifier = Modifier.padding(horizontal = 4.dp))
                            IconButton(onClick = { listen(s.number) }, modifier = Modifier.size(40.dp)) {
                                Icon(Icons.Filled.Headphones, contentDescription = stringResource(R.string.kh_listen), tint = Sky.AmberInk, modifier = Modifier.size(20.dp))
                            }
                            IconButton(onClick = { viewModel.toggleSurahRead(s.number) }, modifier = Modifier.size(40.dp)) {
                                Icon(
                                    if (done) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                                    contentDescription = stringResource(if (done) R.string.kh_unmark else R.string.kh_mark_done),
                                    tint = if (done) Sky.Teal else Sky.Muted, modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
        item {
            TextButton(onClick = { confirmReset = true }, modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                Text(stringResource(R.string.kh_reset), color = Sky.Critical)
            }
        }
    }

    if (goTo >= 0) {
        GoToSheet(
            initialTab = if (goTo == 3) 1 else goTo,
            listenMode = goTo == 3,
            surahs = surahs,
            currentPage = nextPage,
            onDismiss = { goTo = -1 },
            onPage = { goTo = -1; onOpenPageReader(it) },
            onListen = { goTo = -1; listen(it) }
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            containerColor = Sky.Card,
            title = { Text(stringResource(R.string.kh_reset), color = Sky.Ink) },
            text = { Text(stringResource(R.string.kh_reset_confirm), color = Sky.InkSoft) },
            confirmButton = {
                TextButton(onClick = { viewModel.resetHatim(); confirmReset = false }) {
                    Text(stringResource(R.string.kh_reset_yes), color = Sky.Critical)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmReset = false }) { Text(stringResource(R.string.kit_cancel), color = Sky.Ink) }
            }
        )
    }
}

/** The hero of the khatm tracker: a ring for the whole khatm, the three counts and Continue. */
@Composable
private fun KhatamHero(progress: Float, pages: Int, juz: Int, surahsDone: Int, surahTotal: Int, nextPage: Int, onContinue: () -> Unit) {
    Column(Modifier.padding(end = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(progress, Modifier.size(104.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("" + (progress * 100).toInt() + "%", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    Text("$pages/$PAGES", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }
            }
            Spacer(Modifier.width(18.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroStat(stringResource(R.string.kh_tab_pages), pages, PAGES)
                HeroStat(stringResource(R.string.kh_tab_juz), juz, 30)
                HeroStat(stringResource(R.string.kh_tab_surahs), surahsDone, surahTotal)
            }
        }
        Spacer(Modifier.height(16.dp))
        GoldButton(stringResource(R.string.kh_continue_fmt, nextPage), Icons.AutoMirrored.Filled.MenuBook, onContinue)
    }
}

@Composable
private fun HeroStat(label: String, value: Int, total: Int) {
    Column {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(label, color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Text("$value", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Text("/$total", color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp)
        }
        Spacer(Modifier.height(4.dp))
        Box(Modifier.fillMaxWidth().height(4.dp).background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(50))) {
            Box(Modifier.fillMaxWidth((value.toFloat() / total).coerceIn(0f, 1f)).height(4.dp).background(MGold, RoundedCornerShape(50)))
        }
    }
}

@Composable
private fun ProgressRing(
    progress: Float,
    modifier: Modifier,
    stroke: Dp = 8.dp,
    track: Color = Color.White.copy(alpha = 0.14f),
    color: Color = MGold,
    content: @Composable () -> Unit
) {
    Box(
        modifier.drawBehind {
            val s = stroke.toPx()
            val d = size.minDimension - s
            val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
            drawArc(track, -90f, 360f, false, topLeft = tl, size = Size(d, d), style = Stroke(width = s))
            val p = progress.coerceIn(0f, 1f)
            if (p > 0f) drawArc(color, -90f, 360f * p, false, topLeft = tl, size = Size(d, d), style = Stroke(width = s, cap = StrokeCap.Round))
        },
        contentAlignment = Alignment.Center
    ) { content() }
}

@Composable
private fun GoldButton(text: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(18.dp), color = Color.Transparent, modifier = Modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(Color(0xFFFFE3A3), MGold, MGoldDeep)))
                .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Sky.DeepInk, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(text, color = Sky.DeepInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Box(Modifier.size(36.dp).background(Sky.DeepInk, CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MGold, modifier = Modifier.size(18.dp))
            }
        }
    }
}

/** Four quick doors: a page, a surah, a juz, or listening. */
@Composable
private fun GoToRow(onPick: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)) {
        Text(
            stringResource(R.string.kh_goto_title).uppercase(), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp, color = Sky.Muted, modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GoTile(Icons.Filled.AutoStories, stringResource(R.string.kh_goto_page), Modifier.weight(1f)) { onPick(0) }
            GoTile(Icons.AutoMirrored.Filled.MenuBook, stringResource(R.string.kh_goto_surah), Modifier.weight(1f)) { onPick(1) }
            GoTile(Icons.Filled.GridView, stringResource(R.string.kh_goto_juz), Modifier.weight(1f)) { onPick(2) }
            GoTile(Icons.Filled.Headphones, stringResource(R.string.kh_listen), Modifier.weight(1f)) { onPick(3) }
        }
    }
}

@Composable
private fun GoTile(icon: ImageVector, label: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(20.dp), color = Sky.Card, border = BorderStroke(1.dp, Sky.Line.copy(alpha = 0.7f)), modifier = modifier) {
        Column(Modifier.padding(vertical = 14.dp, horizontal = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(40.dp).background(Sky.AmberBg, CircleShape), contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = Sky.AmberInk, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.height(8.dp))
            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun ThinBar(progress: Float, color: Color) {
    Box(Modifier.fillMaxWidth().height(5.dp).background(Sky.Line, RoundedCornerShape(50))) {
        Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(5.dp).background(color, RoundedCornerShape(50)))
    }
}

@Composable
private fun JuzTile(juz: Int, read: Int, total: Int, start: Int, end: Int, modifier: Modifier, onOpen: () -> Unit, onToggle: () -> Unit) {
    val done = read == total
    Surface(
        onClick = onOpen, shape = RoundedCornerShape(22.dp), color = Sky.Card,
        border = BorderStroke(1.dp, if (done) Sky.Teal.copy(alpha = 0.5f) else Sky.Line.copy(alpha = 0.7f)), modifier = modifier
    ) {
        Row(Modifier.padding(start = 12.dp, end = 6.dp, top = 12.dp, bottom = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(read / total.toFloat(), Modifier.size(46.dp), stroke = 4.dp, track = Sky.Line, color = if (done) Sky.Teal else MGoldDeep) {
                if (done) Icon(Icons.Filled.Check, contentDescription = null, tint = Sky.Teal, modifier = Modifier.size(18.dp))
                else Text("$juz", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Sky.Ink)
            }
            Column(Modifier.weight(1f).padding(start = 10.dp)) {
                Text(stringResource(R.string.q_juz_fmt, juz), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$start–$end", fontSize = 11.sp, color = Sky.Muted)
                Text("$read/$total", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = if (done) Sky.Teal else Sky.InkSoft)
            }
            IconButton(onClick = onToggle, modifier = Modifier.size(36.dp)) {
                Icon(
                    if (done) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                    contentDescription = stringResource(if (done) R.string.kh_unmark else R.string.kh_mark_done),
                    tint = if (done) Sky.Teal else Sky.Muted, modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun SurahBadge(n: Int, done: Boolean) {
    Box(Modifier.size(38.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(27.dp).graphicsLayer { rotationZ = 45f }
                .background(if (done) Sky.Teal else Sky.AmberBg, RoundedCornerShape(8.dp))
                .border(1.dp, if (done) Sky.Teal else MGoldDeep.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
        )
        if (done) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
        else Text("$n", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Sky.AmberInk)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PageCell(page: Int, read: Boolean, next: Boolean, modifier: Modifier, onOpen: () -> Unit, onToggle: () -> Unit) {
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier
            .aspectRatio(1f)
            .clip(shape)
            .background(
                when {
                    read -> Brush.linearGradient(listOf(Sky.Teal, Sky.Teal.copy(alpha = 0.8f)))
                    next -> Brush.linearGradient(listOf(Sky.AmberBg, Sky.AmberBg))
                    else -> Brush.linearGradient(listOf(Sky.Ground, Sky.Ground))
                }
            )
            .border(if (next && !read) 1.5.dp else 0.dp, if (next && !read) MGoldDeep else Color.Transparent, shape)
            .combinedClickable(onClick = onOpen, onLongClick = onToggle),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "$page", fontSize = 13.sp,
            fontWeight = if (read || next) FontWeight.Bold else FontWeight.Medium,
            color = when { read -> Color.White; next -> Sky.AmberInk; else -> Sky.InkSoft }
        )
    }
}

/**
 * Opens any part of the Qur'an: a page by number, a surah from the list (to read or to listen), or a
 * juz. In listening mode it is just the surah list, and choosing a surah starts its recitation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoToSheet(
    initialTab: Int,
    listenMode: Boolean,
    surahs: List<KhatamSurah>,
    currentPage: Int,
    onDismiss: () -> Unit,
    onPage: (Int) -> Unit,
    onListen: (Int) -> Unit
) {
    var tab by remember { mutableIntStateOf(initialTab.coerceIn(0, 2)) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Sky.Ground, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth()) {
            Text(
                stringResource(if (listenMode) R.string.kh_listen else R.string.kh_goto_title), fontSize = 24.sp,
                fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = Sky.Ink, modifier = Modifier.padding(horizontal = 24.dp)
            )
            Text(stringResource(R.string.kh_goto_hint), fontSize = 13.sp, color = Sky.Muted, modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 2.dp, bottom = 10.dp))
            if (!listenMode) {
                ChoiceChips(
                    listOf(stringResource(R.string.kh_goto_page), stringResource(R.string.kh_goto_surah), stringResource(R.string.kh_goto_juz)),
                    tab
                ) { tab = it }
            }
            when {
                listenMode -> SurahGoTo(surahs, listenMode = true, onPage = onPage, onListen = onListen)
                tab == 0 -> PageGoTo(currentPage, onPage)
                tab == 1 -> SurahGoTo(surahs, listenMode = false, onPage = onPage, onListen = onListen)
                else -> JuzGoTo(currentPage, onPage)
            }
        }
    }
}

@Composable
private fun PageGoTo(current: Int, onPage: (Int) -> Unit) {
    var text by remember { mutableStateOf(current.toString()) }
    var slider by remember { mutableFloatStateOf(current.toFloat()) }
    val typed = text.toIntOrNull()?.takeIf { it in 1..PAGES }
    Column(Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 28.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
            value = text,
            onValueChange = { v ->
                text = v.filter { it.isDigit() }.take(3)
                text.toIntOrNull()?.takeIf { it in 1..PAGES }?.let { slider = it.toFloat() }
            },
            label = { Text(stringResource(R.string.kh_page_number_hint)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { typed?.let(onPage) }),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Sky.Ink, unfocusedTextColor = Sky.Ink,
                focusedBorderColor = MGoldDeep, unfocusedBorderColor = Sky.Line,
                focusedLabelColor = Sky.AmberInk, unfocusedLabelColor = Sky.Muted, cursorColor = MGoldDeep
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Text(stringResource(R.string.q_juz_fmt, QuranRepository.getJuzForPage(slider.toInt())), fontSize = 12.sp, color = Sky.Muted)
        Slider(
            value = slider, onValueChange = { slider = it; text = it.toInt().toString() }, valueRange = 1f..PAGES.toFloat(),
            colors = SliderDefaults.colors(thumbColor = MGoldDeep, activeTrackColor = MGoldDeep, inactiveTrackColor = Sky.Line)
        )
        PrimaryButton(stringResource(R.string.kh_open_page), onClick = { typed?.let(onPage) }, enabled = typed != null)
    }
}

@Composable
private fun SurahGoTo(surahs: List<KhatamSurah>, listenMode: Boolean, onPage: (Int) -> Unit, onListen: (Int) -> Unit) {
    var q by remember { mutableStateOf("") }
    val list = remember(q, surahs) {
        val t = q.trim()
        if (t.isEmpty()) surahs else surahs.filter { it.name.contains(t, true) || it.arabic.contains(t) || it.number.toString() == t }
    }
    Column {
        SearchField(q) { q = it }
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 480.dp), contentPadding = PaddingValues(bottom = 28.dp)) {
            items(list, key = { "g_" + it.number }) { s ->
                Row(
                    Modifier.fillMaxWidth().clickable { if (listenMode) onListen(s.number) else onPage(s.startPage) }
                        .padding(start = 18.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SurahBadge(s.number, false)
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text(s.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            stringResource(R.string.q_verses_fmt, s.verses) + " · " + stringResource(R.string.q_page_fmt, s.startPage),
                            fontSize = 12.sp, color = Sky.Muted, maxLines = 1
                        )
                    }
                    Text(s.arabic, fontFamily = QuranFont, fontSize = 18.sp, color = Sky.InkSoft, maxLines = 1, modifier = Modifier.padding(horizontal = 6.dp))
                    Surface(onClick = { onListen(s.number) }, shape = CircleShape, color = Sky.AmberBg, modifier = Modifier.size(38.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                if (listenMode) Icons.Filled.PlayArrow else Icons.Filled.Headphones,
                                contentDescription = stringResource(R.string.kh_listen), tint = Sky.AmberInk, modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun JuzGoTo(current: Int, onPage: (Int) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(5),
        modifier = Modifier.fillMaxWidth().heightIn(max = 420.dp),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 10.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items((1..30).toList()) { juz ->
            val start = QuranRepository.getJuzPageRange(juz).first
            val on = QuranRepository.getJuzForPage(current) == juz
            Surface(
                onClick = { onPage(start) }, shape = RoundedCornerShape(16.dp),
                color = if (on) MGoldDeep else Sky.Card,
                border = BorderStroke(1.dp, if (on) MGoldDeep else Sky.Line),
                modifier = Modifier.aspectRatio(1f)
            ) {
                Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    Text("$juz", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = if (on) Color.White else Sky.Ink)
                    Text(stringResource(R.string.q_page_fmt, start), fontSize = 9.sp, color = if (on) Color.White.copy(alpha = 0.8f) else Sky.Muted, maxLines = 1)
                }
            }
        }
    }
}

/** Page colours for the mushaf reader: warm paper, the app's own light/dark look, or night. */
private enum class MushafLook { PAPER, APP, NIGHT }

private data class MushafColors(val ground: Color, val page: Color, val ink: Color, val accent: Color, val plate: Color, val line: Color)

@Composable
private fun mushafColors(look: MushafLook): MushafColors = when (look) {
    MushafLook.PAPER -> MushafColors(Color(0xFFF4EEE2), Color(0xFFFDFAF3), Color(0xFF231C18), Color(0xFF8C6D23), Color(0xFFF3EAD5), Color(0xFFE2D3AE))
    MushafLook.APP -> MushafColors(Sky.Ground, Sky.Card, Sky.Ink, Sky.Amber, Sky.AmberBg, Sky.Line)
    MushafLook.NIGHT -> MushafColors(Color(0xFF0B1226), Color(0xFF141E3D), Color(0xFFEDE9E3), Color(0xFFF7C873), Color(0xFF1F2A4F), Color(0xFF2B3A6E))
}

/**
 * The mushaf page reader used by the khatm tracker: the 604 pages one by one, marking each page as
 * read, with an optional meaning under every verse.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HatimReaderScreen(
    initialPageNumber: Int = 1,
    viewModel: WorshipViewModel,
    keepScreenOn: Boolean = false,
    language: String = "tr",
    onOpenSurahReader: ((Int) -> Unit)? = null,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val ui by viewModel.uiState.collectAsState()
    val repoState by QuranRepository.state.collectAsState()
    KeepScreenOn(keepScreenOn)
    BackHandler(onBack = onClose)
    LaunchedEffect(Unit) { QuranRepository.ensureLoaded(context) }

    val pager = rememberPagerState(initialPage = initialPageNumber.coerceIn(1, PAGES) - 1, pageCount = { PAGES })
    val page = pager.currentPage + 1
    LaunchedEffect(page, language) { QuranRepository.prefetchAdjacentPages(context = context, currentPage = page, distance = 3, language = language) }
    LaunchedEffect(page) { ReadingStore.savePage(context, page) }

    val readPages = remember(ui.hatimProgress) { ui.hatimProgress.filter { it.type == "PAGE" && it.isRead }.map { it.number }.toSet() }
    val pageRead = page in readPages
    var look by rememberSaveable { mutableStateOf(MushafLook.PAPER) }
    var withMeaning by rememberSaveable { mutableStateOf(false) }
    var arabicSize by rememberSaveable { mutableFloatStateOf(26f) }
    var meaningSize by rememberSaveable { mutableFloatStateOf(15f) }
    var showJump by remember { mutableStateOf(false) }
    var showLook by remember { mutableStateOf(false) }
    var confirmBulk by remember { mutableStateOf(false) }
    val c = mushafColors(look)
    val meaningEdition = remember(language) { khatamMeaningEdition(context) }
    val curData = remember(page, language, repoState) { QuranRepository.getPageDataSync(page, language) }
    fun listenFrom(surahNumber: Int, verse: Int) {
        audioCommand(context, QuranAudioService.ACTION_START_NEW, surahNumber, verse)
        onOpenSurahReader?.invoke(surahNumber)
    }

    Column(modifier.fillMaxSize().background(c.ground)) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)).background(HeaderBrush)
                .drawBehind {
                    val r = size.width * 0.55f
                    drawCircle(Brush.radialGradient(listOf(MGold.copy(alpha = 0.20f), Color.Transparent), center = Offset(size.width, 0f), radius = r), radius = r, center = Offset(size.width, 0f))
                }
                .statusBarsPadding().padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GlassIcon(Icons.AutoMirrored.Filled.ArrowBack, stringResource(R.string.tool_back), onClose)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp).clip(RoundedCornerShape(12.dp)).clickable { showJump = true }) {
                    Text(
                        stringResource(R.string.kh_page_of_fmt, page, PAGES), color = Color.White, fontSize = 21.sp,
                        fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif
                    )
                    Text(
                        "${stringResource(R.string.q_juz_fmt, QuranRepository.getJuzForPage(page))} · ${stringResource(R.string.kh_percent_read_fmt, readPages.size * 100 / PAGES)}",
                        color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp
                    )
                }
                GlassIcon(Icons.Filled.Search, stringResource(R.string.kh_go_to)) { showJump = true }
                Spacer(Modifier.width(8.dp))
                GlassIcon(Icons.Filled.Tune, stringResource(R.string.kh_display)) { showLook = true }
            }
            // How far the khatm has come, at a glance.
            Box(Modifier.fillMaxWidth().padding(top = 12.dp).height(4.dp).background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(50))) {
                Box(Modifier.fillMaxWidth(readPages.size / PAGES.toFloat()).height(4.dp).background(MGold, RoundedCornerShape(50)))
            }
        }

        HorizontalPager(state = pager, modifier = Modifier.weight(1f).fillMaxWidth()) { index ->
            val pageNum = index + 1
            val data = remember(pageNum, language, repoState) { QuranRepository.getPageDataSync(pageNum, language) }
            // The meaning in the app's own language; Turkish comes with the app, the others are fetched once.
            val meanings by produceState<Map<Pair<Int, Int>, String>?>(null, pageNum, meaningEdition, withMeaning, data.surahsWithVerses.size) {
                val edition = meaningEdition
                if (edition == null || !withMeaning || data.surahsWithVerses.isEmpty()) {
                    value = null
                } else {
                    val m = mutableMapOf<Pair<Int, Int>, String>()
                    data.surahsWithVerses.forEach { (s, _) ->
                        QuranRepository.surahMeanings(context, s.number, edition)?.forEach { (n, text) -> m[s.number to n] = text }
                    }
                    value = m
                }
            }
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = c.page,
                border = BorderStroke(1.dp, c.line),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                // A second, thin inner frame in the accent colour, like the border of a printed mushaf.
                Column(
                    Modifier.fillMaxSize().padding(6.dp).border(1.dp, c.accent.copy(alpha = 0.35f), RoundedCornerShape(19.dp)).padding(10.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().background(c.plate, RoundedCornerShape(50)).padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(stringResource(R.string.q_juz_fmt, data.juzNumber), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.accent)
                        Text(
                            data.surahsWithVerses.joinToString(" · ") { (s, _) -> QuranTranslations.getLocalizedSurahInfo(s.number, language).name },
                            fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center, modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                        )
                        Text("$pageNum", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.accent)
                    }
                    if (data.surahsWithVerses.isEmpty()) {
                        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = c.accent) }
                    } else {
                        LazyColumn(
                            Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = PaddingValues(vertical = 8.dp, horizontal = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (withMeaning && meaningEdition != null && meanings.isNullOrEmpty()) {
                                item(key = "meaning_note_$pageNum") {
                                    Text(
                                        stringResource(if (meanings == null) R.string.kh_meaning_loading else R.string.kh_meaning_offline),
                                        fontSize = 12.sp, color = c.ink.copy(alpha = 0.6f), textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                                    )
                                }
                            }
                            data.surahsWithVerses.forEach { (surah, verses) ->
                                if (verses.any { it.verseNumber == 1 }) {
                                    item(key = "head_${surah.number}_$pageNum") {
                                        SurahBand(
                                            number = surah.number, nameArabic = surah.nameArabic, colors = c,
                                            onOpen = onOpenSurahReader?.let { open -> { open(surah.number) } }
                                        )
                                    }
                                }
                                if (!withMeaning) {
                                    // Like a printed mushaf: the verses run on as one justified text, each closed by its numbered ornament.
                                    item(key = "flow_${surah.number}_$pageNum") {
                                        val flow = buildAnnotatedString {
                                            verses.forEachIndexed { i, v ->
                                                append(ayahBody(v.arabicText))
                                                append("\u00A0")
                                                withStyle(SpanStyle(color = c.accent)) { append(ayahMark(v.verseNumber)) }
                                                if (i < verses.lastIndex) append(" ")
                                            }
                                        }
                                        Text(
                                            flow, fontFamily = QuranFont, fontSize = arabicSize.sp, lineHeight = (arabicSize * 1.95f).sp, color = c.ink,
                                            style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl, textAlign = TextAlign.Justify),
                                            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp)
                                        )
                                    }
                                } else items(verses, key = { v -> "v_${surah.number}_${v.verseNumber}" }) { v ->
                                    val ayah = buildAnnotatedString {
                                        append(ayahBody(v.arabicText))
                                        append("\u00A0")
                                        withStyle(SpanStyle(color = c.accent)) { append(ayahMark(v.verseNumber)) }
                                    }
                                    Column(
                                        Modifier.fillMaxWidth().background(c.plate.copy(alpha = 0.45f), RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text(
                                            ayah, fontFamily = QuranFont, fontSize = arabicSize.sp, lineHeight = (arabicSize * 1.85f).sp,
                                            color = c.ink, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()
                                        )
                                        val meaning = if (meaningEdition == null) v.turkishMeaning else meanings?.get(surah.number to v.verseNumber).orEmpty()
                                        if (meaning.isNotBlank()) {
                                            Text(
                                                "${v.verseNumber}. $meaning", fontSize = meaningSize.sp, lineHeight = (meaningSize * 1.45f).sp,
                                                color = c.ink.copy(alpha = 0.85f), modifier = Modifier.padding(top = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = Sky.Card, shadowElevation = 10.dp, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            border = BorderStroke(1.dp, Sky.Line.copy(alpha = 0.6f)), modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.navigationBarsPadding().padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StepButton(Icons.Filled.ChevronLeft, stringResource(R.string.q_prev), enabled = page > 1) {
                        scope.launch { pager.animateScrollToPage(pager.currentPage - 1) }
                    }
                    Button(
                        onClick = { viewModel.togglePageRead(page) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (pageRead) Sky.Teal else MGoldDeep,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.weight(1f).heightIn(min = 50.dp)
                    ) {
                        Icon(if (pageRead) Icons.Filled.CheckCircle else Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            stringResource(if (pageRead) R.string.kh_page_read_fmt else R.string.kh_mark_page_fmt, page),
                            fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                    StepButton(Icons.Filled.ChevronRight, stringResource(R.string.q_next), enabled = page < PAGES) {
                        scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                    }
                }
                Row(Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MiniPill(Icons.Filled.DoneAll, stringResource(R.string.kh_mark_up_to_fmt, page), selected = false) { confirmBulk = true }
                    MiniPill(
                        if (withMeaning) Icons.AutoMirrored.Filled.MenuBook else Icons.Filled.Translate,
                        stringResource(if (withMeaning) R.string.kh_plain_mushaf else R.string.kh_show_meaning), selected = withMeaning
                    ) { withMeaning = !withMeaning }
                    if (onOpenSurahReader != null) {
                        MiniPill(Icons.Filled.Headphones, stringResource(R.string.kh_listen), selected = false) {
                            val first = curData.surahsWithVerses.firstOrNull()
                            if (first != null) listenFrom(first.first.number, first.second.firstOrNull()?.verseNumber ?: 1)
                        }
                    }
                }
            }
        }
    }

    if (showJump) {
        val sheetSurahs = remember(language, repoState) { khatamSurahs(language) }
        GoToSheet(
            initialTab = 0,
            listenMode = false,
            surahs = sheetSurahs,
            currentPage = page,
            onDismiss = { showJump = false },
            onPage = { target -> showJump = false; scope.launch { pager.scrollToPage(target.coerceIn(1, PAGES) - 1) } },
            onListen = { n -> showJump = false; listenFrom(n, 1) }
        )
    }
    if (showLook) {
        ModalBottomSheet(onDismissRequest = { showLook = false }, containerColor = Sky.Ground) {
            Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.kh_display), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = Sky.Ink)
                Text(stringResource(R.string.kh_page_colour), fontSize = 13.sp, color = Sky.Muted)
                ChoiceChips(
                    listOf(stringResource(R.string.kh_look_paper), stringResource(R.string.kh_look_app), stringResource(R.string.kh_look_night)),
                    look.ordinal
                ) { look = MushafLook.values()[it] }
                Text(stringResource(R.string.kh_arabic_size_fmt, arabicSize.toInt()), fontSize = 13.sp, color = Sky.Muted)
                Slider(
                    value = arabicSize, onValueChange = { arabicSize = it }, valueRange = 18f..40f,
                    colors = SliderDefaults.colors(thumbColor = MGoldDeep, activeTrackColor = MGoldDeep, inactiveTrackColor = Sky.Line)
                )
                Text(stringResource(R.string.kh_meaning_size_fmt, meaningSize.toInt()), fontSize = 13.sp, color = Sky.Muted)
                Slider(
                    value = meaningSize, onValueChange = { meaningSize = it }, valueRange = 12f..22f,
                    colors = SliderDefaults.colors(thumbColor = MGoldDeep, activeTrackColor = MGoldDeep, inactiveTrackColor = Sky.Line)
                )
            }
        }
    }
    if (confirmBulk) {
        AlertDialog(
            onDismissRequest = { confirmBulk = false },
            containerColor = Sky.Card,
            title = { Text(stringResource(R.string.kh_mark_up_to_fmt, page), color = Sky.Ink) },
            text = { Text(stringResource(R.string.kh_mark_up_to_confirm_fmt, page), color = Sky.InkSoft) },
            confirmButton = {
                TextButton(onClick = { viewModel.markPageAndPreviousRead(page); confirmBulk = false }) {
                    Text(stringResource(R.string.kh_mark_yes), color = Sky.Ink)
                }
            },
            dismissButton = { TextButton(onClick = { confirmBulk = false }) { Text(stringResource(R.string.kit_cancel), color = Sky.Muted) } }
        )
    }
}

/** The head of a surah on a mushaf page: the app's night band with the name and the basmala in gold. */
@Composable
private fun SurahBand(number: Int, nameArabic: String, colors: MushafColors, onOpen: (() -> Unit)?) {
    Box(
        Modifier.fillMaxWidth().padding(vertical = 4.dp).clip(RoundedCornerShape(20.dp)).background(HeaderBrush)
            .border(1.dp, MGold.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
            .drawBehind {
                val r = size.height * 1.4f
                drawCircle(Brush.radialGradient(listOf(MGold.copy(alpha = 0.18f), Color.Transparent), center = Offset(size.width, 0f), radius = r), radius = r, center = Offset(size.width, 0f))
            }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(width = 28.dp, height = 1.dp).background(MGold.copy(alpha = 0.5f)))
                Text("\u06DE", fontFamily = QuranFont, fontSize = 16.sp, color = MGold, modifier = Modifier.padding(horizontal = 8.dp))
                Box(Modifier.size(width = 28.dp, height = 1.dp).background(MGold.copy(alpha = 0.5f)))
            }
            Text("سُورَةُ $nameArabic", fontFamily = QuranFont, fontSize = 26.sp, color = MGold, textAlign = TextAlign.Center)
            if (number != 1 && number != 9) {
                Text(MUSHAF_BISMILLAH, fontFamily = QuranFont, fontSize = 21.sp, color = Color.White.copy(alpha = 0.92f), textAlign = TextAlign.Center, modifier = Modifier.padding(top = 2.dp))
            }
        }
        if (onOpen != null) {
            IconButton(onClick = onOpen, modifier = Modifier.align(Alignment.TopEnd).size(32.dp)) {
                Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = stringResource(R.string.kh_with_meaning), tint = MGold, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun StepButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, enabled: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick, enabled = enabled, shape = CircleShape,
        color = Sky.Ground, border = BorderStroke(1.dp, Sky.Line), modifier = Modifier.size(50.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = description, tint = if (enabled) Sky.Ink else Sky.Line)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun JumpSheet(current: Int, onDismiss: () -> Unit, onGo: (Int) -> Unit) {
    var target by remember { mutableFloatStateOf(current.toFloat()) }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Sky.Ground, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.kh_go_to), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = Sky.Ink)
            Text(stringResource(R.string.kh_page_of_fmt, target.toInt(), PAGES), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
            Slider(
                value = target, onValueChange = { target = it }, valueRange = 1f..PAGES.toFloat(),
                colors = SliderDefaults.colors(thumbColor = MGoldDeep, activeTrackColor = MGoldDeep, inactiveTrackColor = Sky.Line)
            )
            PrimaryButton(stringResource(R.string.kh_open_page), onClick = { onGo(target.toInt()) })
            Text(stringResource(R.string.kh_tab_juz), fontSize = 13.sp, color = Sky.Muted, modifier = Modifier.padding(top = 12.dp))
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 6.dp, bottom = 28.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items((1..30).toList()) { juz ->
                val start = QuranRepository.getJuzPageRange(juz).first
                val on = QuranRepository.getJuzForPage(current) == juz
                Surface(
                    onClick = { onGo(start) }, shape = RoundedCornerShape(16.dp),
                    color = if (on) MGoldDeep else Sky.Card,
                    border = BorderStroke(1.dp, if (on) MGoldDeep else Sky.Line),
                    modifier = Modifier.aspectRatio(1.2f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("$juz", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color.White else Sky.Ink)
                    }
                }
            }
        }
    }
}

private val MGold = Color(0xFFFFD27A)
private val MGoldDeep = Color(0xFFE8B04A)

@Composable
private fun GlassIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = CircleShape, color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(20.dp)) }
    }
}

@Composable
private fun RowScope.MiniPill(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = RoundedCornerShape(50),
        color = if (selected) MGoldDeep.copy(alpha = 0.14f) else Sky.Ground,
        border = BorderStroke(1.dp, if (selected) MGoldDeep else Sky.Line),
        modifier = Modifier.weight(1f).heightIn(min = 38.dp)
    ) {
        Row(Modifier.padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (selected) Sky.AmberInk else Sky.InkSoft, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(text, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Sky.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
