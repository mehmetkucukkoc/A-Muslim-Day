package com.example.core.ui

import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.draw.drawBehind
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import kotlinx.coroutines.delay
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.service.QuranAudioPlayer
import com.example.service.QuranAudioService
import com.example.util.QuranQari
import com.example.util.QuranRepository
import com.example.util.QuranSurah
import com.example.util.QuranTopic
import com.example.util.QuranTopicsData
import com.example.util.QuranTranslations
import com.example.util.QuranVerse
import kotlinx.coroutines.launch

private const val BISMILLAH = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"

/** Asks the Qur'an audio service to play, pause or start a verse. */
internal fun audioCommand(context: Context, action: String, surah: Int? = null, verse: Int? = null) {
    try {
        val intent = Intent(context, QuranAudioService::class.java).setAction(action)
        if (surah != null) intent.putExtra(QuranAudioService.EXTRA_SURAH, surah)
        if (verse != null) intent.putExtra(QuranAudioService.EXTRA_VERSE, verse)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) context.startForegroundService(intent) else context.startService(intent)
    } catch (e: Exception) {
        Log.e("QuranReader", "Audio command $action failed", e)
    }
}

/** The translation edition for app languages that the built-in Qur'an data does not cover itself. */
internal fun nativeMeaningEdition(context: Context): String? {
    val l = com.example.core.i18n.AppLanguage.effective(context)
    return when (l) {
        com.example.core.i18n.AppLanguage.BENGALI, com.example.core.i18n.AppLanguage.PERSIAN,
        com.example.core.i18n.AppLanguage.MALAY, com.example.core.i18n.AppLanguage.FRENCH,
        com.example.core.i18n.AppLanguage.RUSSIAN -> l.quranEdition
        else -> null
    }
}

/** Keeps the screen awake while a reading screen is open, if the user asked for that. */
@Composable
internal fun KeepScreenOn(enabled: Boolean) {
    val activity = LocalContext.current as? android.app.Activity
    DisposableEffect(enabled, activity) {
        if (enabled) activity?.window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity?.window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }
}

/**
 * The verse-by-verse Qur'an reader: one surah per page (swipe for the next), Arabic with reading and
 * meaning, recitation by verse with a choice of reciter, the surah list and the thematic index.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(
    initialSurahNumber: Int = 1,
    currentLanguage: String = "tr",
    keepScreenOn: Boolean = false,
    onClose: (() -> Unit)? = null,
    onOpenMushafPage: ((Int) -> Unit)? = null,
    onShare: (String, String, String) -> Unit = { _, _, _ -> },
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (id: String, title: String, arabic: String, meaning: String, source: String, category: String) -> Unit = { _, _, _, _, _, _ -> },
    onSurahChange: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    KeepScreenOn(keepScreenOn)
    if (onClose != null) BackHandler(onBack = onClose)

    val repoState by QuranRepository.state.collectAsState()
    val surahsFlow by QuranRepository.surahsFlow.collectAsState()
    LaunchedEffect(Unit) { QuranRepository.ensureLoaded(context) }
    val surahs = remember(surahsFlow, currentLanguage, repoState) { QuranRepository.getAllSurahsSync(currentLanguage) }
    if (surahs.isEmpty()) {
        Box(Modifier.fillMaxSize().background(Sky.Ground), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Sky.Ink)
        }
        return
    }

    val startIndex = remember(initialSurahNumber, surahs.size) { surahs.indexOfFirst { it.number == initialSurahNumber }.coerceAtLeast(0) }
    val pager = rememberPagerState(initialPage = startIndex, pageCount = { surahs.size })
    val current = surahs.getOrNull(pager.currentPage) ?: surahs.first()
    val currentInfo = QuranTranslations.getLocalizedSurahInfo(current.number, currentLanguage)
    LaunchedEffect(current.number) { onSurahChange(current.number) }

    val qari by QuranAudioPlayer.qari.collectAsState()
    val playingSurah by QuranAudioPlayer.currentSurah.collectAsState()
    val playingVerse by QuranAudioPlayer.currentVerse.collectAsState()
    val playing by QuranAudioPlayer.isPlaying.collectAsState()
    val loadingAudio by QuranAudioPlayer.isLoading.collectAsState()

    // When the recitation runs on into the next surah, turn the page with it, but only if the reader
    // was following along (on the surah that was playing), so browsing elsewhere is never interrupted.
    var lastPlayingSurah by remember { mutableStateOf(playingSurah) }
    LaunchedEffect(playingSurah) {
        val before = lastPlayingSurah
        val now = playingSurah
        lastPlayingSurah = now
        if (now != null && before != null && now != before && surahs.getOrNull(pager.currentPage)?.number == before) {
            val target = surahs.indexOfFirst { it.number == now }
            if (target >= 0) pager.animateScrollToPage(target)
        }
    }

    var showSurahs by remember { mutableStateOf(false) }
    var showQari by remember { mutableStateOf(false) }
    var showTopics by remember { mutableStateOf(false) }
    var topic by remember { mutableStateOf<QuranTopic?>(null) }

    fun playVerse(surah: Int, verse: Int) {
        if (playingSurah == surah && playingVerse == verse) {
            audioCommand(context, if (playing) QuranAudioService.ACTION_PAUSE else QuranAudioService.ACTION_PLAY)
        } else {
            audioCommand(context, QuranAudioService.ACTION_START_NEW, surah, verse)
        }
    }

    fun togglePlayer() {
        when {
            playing -> audioCommand(context, QuranAudioService.ACTION_PAUSE)
            playingSurah == current.number -> audioCommand(context, QuranAudioService.ACTION_PLAY)
            else -> playVerse(current.number, 1)
        }
    }

    topic?.let { t ->
        TopicVersesScreen(t, surahs, currentLanguage, onBack = { topic = null })
        return
    }

    Column(modifier.fillMaxSize().background(Sky.Ground)) {
        // Header: which surah, where it was revealed, and the tools.
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)).background(HeaderBrush)
                .drawBehind {
                    val r = size.width * 0.55f
                    drawCircle(Brush.radialGradient(listOf(QGold.copy(alpha = 0.20f), Color.Transparent), center = Offset(size.width, 0f), radius = r), radius = r, center = Offset(size.width, 0f))
                }
                .statusBarsPadding()
                .padding(start = 4.dp, end = 8.dp, top = 6.dp, bottom = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onClose != null) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.tool_back), tint = Color.White)
                    }
                } else {
                    Spacer(Modifier.width(12.dp))
                }
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable { showSurahs = true }.padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FitLineText(
                            "${current.number}. ${currentInfo.name}", fontSize = 24.sp, color = Color.White, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Icon(Icons.Filled.KeyboardArrowDown, contentDescription = stringResource(R.string.q_all_surahs), tint = Color(0xFFC9D2EE))
                    }
                    Text(
                        "${currentInfo.meaning} · ${stringResource(R.string.q_verses_fmt, current.verseCount)} · ${currentInfo.revelationPlace}",
                        color = Color(0xFFC9D2EE), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                if (onOpenMushafPage != null) {
                    HeaderIcon(Icons.AutoMirrored.Filled.MenuBook, stringResource(R.string.q_open_mushaf)) { onOpenMushafPage(current.startPage) }
                }
                HeaderIcon(Icons.Filled.RecordVoiceOver, stringResource(R.string.q_reciter)) { showQari = true }
                HeaderIcon(Icons.Filled.Bookmarks, stringResource(R.string.q_topics)) { showTopics = true }
            }
            // Previous / next surah.
            Row(
                Modifier.fillMaxWidth().padding(start = 12.dp, end = 4.dp, top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val prev = surahs.getOrNull(pager.currentPage - 1)
                val next = surahs.getOrNull(pager.currentPage + 1)
                StepPill(
                    text = prev?.let { QuranTranslations.getLocalizedSurahInfo(it.number, currentLanguage).name },
                    leading = true, modifier = Modifier.weight(1f)
                ) { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } }
                StepPill(
                    text = next?.let { QuranTranslations.getLocalizedSurahInfo(it.number, currentLanguage).name },
                    leading = false, modifier = Modifier.weight(1f)
                ) { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } }
            }
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { index ->
                val surah = surahs[index]
                SurahPage(
                    surah = surah,
                    language = currentLanguage,
                    isCurrentPage = index == pager.currentPage,
                    playingSurah = playingSurah,
                    playingVerse = playingVerse,
                    playing = playing,
                    playerVisible = playingSurah != null || playing,
                    favoriteIds = favoriteIds,
                    onPlay = { v -> playVerse(surah.number, v) },
                    onToggleFavorite = onToggleFavorite,
                    onShare = onShare,
                    nextName = surahs.getOrNull(index + 1)?.let { QuranTranslations.getLocalizedSurahInfo(it.number, currentLanguage).name },
                    onNext = { scope.launch { pager.animateScrollToPage(index + 1) } }
                )
            }

            if (playingSurah != null || playing) {
                val pSurah = surahs.firstOrNull { it.number == playingSurah } ?: current
                PlayerBar(
                    surahName = QuranTranslations.getLocalizedSurahInfo(pSurah.number, currentLanguage).name,
                    verse = playingVerse ?: 1,
                    verseCount = pSurah.verseCount,
                    reciter = qari.displayName,
                    playing = playing,
                    loading = loadingAudio,
                    onPrev = { val v = playingVerse ?: 1; if (v > 1) playVerse(pSurah.number, v - 1) },
                    onToggle = { togglePlayer() },
                    onNext = { val v = playingVerse ?: 0; if (v < pSurah.verseCount) playVerse(pSurah.number, v + 1) },
                    onReciter = { showQari = true },
                    onClosePlayer = {
                        // Talk to the running service directly: starting it just to stop it is not allowed.
                        val stop = QuranAudioPlayer.stopAction
                        if (stop != null) stop() else {
                            QuranAudioPlayer.isPlaying.value = false
                            QuranAudioPlayer.currentSurah.value = null
                            QuranAudioPlayer.currentVerse.value = null
                        }
                    },
                    // In the Qur'an tab the bar sits right on top of the bottom menu.
                    docked = onClose == null,
                    modifier = Modifier.align(Alignment.BottomCenter)
                )
            }
        }
    }

    if (showSurahs) {
        SurahListSheet(surahs, current.number, currentLanguage, onDismiss = { showSurahs = false }) { number ->
            showSurahs = false
            val target = surahs.indexOfFirst { it.number == number }
            if (target >= 0) scope.launch { pager.scrollToPage(target) }
        }
    }
    if (showQari) {
        ReciterSheet(qari, onDismiss = { showQari = false }) { chosen ->
            QuranAudioPlayer.qari.value = chosen
            showQari = false
            val v = playingVerse
            if (playing && v != null) audioCommand(context, QuranAudioService.ACTION_START_NEW, playingSurah ?: current.number, v)
        }
    }
    if (showTopics) {
        TopicsSheet(currentLanguage, onDismiss = { showTopics = false }) { topic = it; showTopics = false }
    }
}

@Composable
private fun HeaderIcon(icon: ImageVector, description: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick, shape = CircleShape, color = Color.White.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)), modifier = Modifier.padding(start = 6.dp).size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) { Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(20.dp)) }
    }
}

private val QGold = Color(0xFFFFD27A)
private val QGoldDeep = Color(0xFFE8B04A)

@Composable
private fun StepPill(text: String?, leading: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        enabled = text != null,
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = if (text != null) 0.10f else 0.04f),
        border = if (text != null) BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)) else null,
        modifier = modifier.heightIn(min = 40.dp)
    ) {
        Row(
            Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (leading) Arrangement.Start else Arrangement.End
        ) {
            if (leading) Icon(Icons.Filled.ChevronLeft, contentDescription = stringResource(R.string.q_prev), tint = Color.White.copy(alpha = if (text != null) 1f else 0.3f), modifier = Modifier.size(20.dp))
            Text(
                text ?: "", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false)
            )
            if (!leading) Icon(Icons.Filled.ChevronRight, contentDescription = stringResource(R.string.q_next), tint = Color.White.copy(alpha = if (text != null) 1f else 0.3f), modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SurahPage(
    surah: QuranSurah,
    language: String,
    isCurrentPage: Boolean,
    playingSurah: Int?,
    playingVerse: Int?,
    playing: Boolean,
    playerVisible: Boolean,
    favoriteIds: Set<String>,
    onPlay: (Int) -> Unit,
    onToggleFavorite: (String, String, String, String, String, String) -> Unit,
    onShare: (String, String, String) -> Unit,
    nextName: String?,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    val info = QuranTranslations.getLocalizedSurahInfo(surah.number, language)
    val listState = rememberLazyListState()
    // The bundled verses carry the Turkish meaning. In other languages, show no meaning until the
    // reader's own one has loaded, so a Turkish line never flashes up in, say, the English app.
    var verses by remember(surah.number, language) {
        mutableStateOf(if (language == "tr") surah.verses else surah.verses.map { it.copy(turkishMeaning = "") })
    }
    var loading by remember(surah.number) { mutableStateOf(false) }
    var failed by remember(surah.number) { mutableStateOf(false) }
    var retry by remember(surah.number) { mutableIntStateOf(0) }

    LaunchedEffect(surah.number, language, retry) {
        loading = true
        failed = false
        QuranRepository.getVersesForSurahResult(context, surah.number, surah, language)
            .onSuccess { if (it.isNotEmpty()) verses = it else if (verses.isEmpty()) failed = true }
            .onFailure { if (verses.isEmpty()) failed = true }
        // Languages without their own built-in meaning (French, Russian, Bengali, Persian, Malay)
        // get their own translation instead of the English one.
        nativeMeaningEdition(context)?.let { edition ->
            QuranRepository.surahMeanings(context, surah.number, edition)?.let { m ->
                verses = verses.map { v -> m[v.verseNumber]?.let { text -> v.copy(turkishMeaning = text) } ?: v }
            }
        }
        loading = false
    }

    // Follow the recitation: keep the verse being read in view.
    LaunchedEffect(playingVerse, playingSurah, isCurrentPage) {
        if (isCurrentPage && playingSurah == surah.number && playingVerse != null) {
            val i = verses.indexOfFirst { it.verseNumber == playingVerse }
            listState.animateScrollToItem(if (playingVerse == 0 || i < 0) 0 else i + 1, scrollOffset = -24)
        }
    }

    // A Today item can ask for a verse, for example the last two verses of al-Baqarah.
    LaunchedEffect(surah.number, verses.size, isCurrentPage) {
        if (isCurrentPage && verses.isNotEmpty()) {
            val v = ReadingStore.consumePendingVerse(surah.number)
            val i = verses.indexOfFirst { it.verseNumber == v }
            if (v > 1 && i >= 0) {
                listState.scrollToItem(i + 1)
                // Verse heights settle once the text is measured; land on the verse again after that.
                delay(400)
                listState.scrollToItem(i + 1)
            }
        }
    }

    val verseLabel: (Int) -> String = { n -> context.getString(R.string.q_verse_fmt, n) }
    val quranCategory = stringResource(R.string.tab_quran)
    val copiedText = stringResource(R.string.q_copied)

    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = if (playerVisible) 120.dp else 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "intro") {
            Surface(shape = RoundedCornerShape(28.dp), color = Color.Transparent, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.background(HeaderBrush).padding(horizontal = 18.dp, vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(surah.nameArabic, fontFamily = QuranFont, fontSize = 40.sp, color = QGold)
                    Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(width = 28.dp, height = 1.dp).background(QGold.copy(alpha = 0.5f)))
                        Box(Modifier.padding(horizontal = 8.dp).size(5.dp).background(QGold, CircleShape))
                        Box(Modifier.size(width = 28.dp, height = 1.dp).background(QGold.copy(alpha = 0.5f)))
                    }
                    Text(
                        "${info.meaning} · ${stringResource(R.string.q_verses_fmt, surah.verseCount)} · ${info.revelationPlace}",
                        fontSize = 13.sp, color = Color.White.copy(alpha = 0.85f), textAlign = TextAlign.Center
                    )
                    Text(
                        "${stringResource(R.string.q_juz_fmt, surah.juzNumber)} · ${stringResource(R.string.q_page_fmt, surah.startPage)}",
                        fontSize = 12.sp, color = Color.White.copy(alpha = 0.55f), modifier = Modifier.padding(top = 2.dp)
                    )
                    if (loading) {
                        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(Modifier.size(14.dp), strokeWidth = 2.dp, color = QGold)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.q_loading), fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
                        }
                    }
                    if (surah.number != 1 && surah.number != 9) {
                        val on = playingSurah == surah.number && playingVerse == 0
                        Surface(
                            onClick = { onPlay(0) },
                            shape = RoundedCornerShape(20.dp),
                            color = if (on) QGold.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.07f),
                            border = BorderStroke(1.dp, if (on) QGold.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.10f)),
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                        ) {
                            Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(BISMILLAH, fontFamily = QuranFont, fontSize = 26.sp, color = Color.White, textAlign = TextAlign.Center)
                                Text(stringResource(R.string.q_bismillah_meaning), fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f), textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }

        if (failed || (verses.isEmpty() && !loading)) {
            item(key = "error") {
                KitCardBare {
                    Text(stringResource(R.string.q_load_error), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
                    Text(stringResource(R.string.q_load_error_d), fontSize = 13.sp, color = Sky.Muted)
                    PrimaryButton(stringResource(R.string.kit_retry), onClick = { retry++ })
                }
            }
        }

        itemsIndexed(verses, key = { _, v -> "${surah.number}_${v.verseNumber}" }) { _, verse ->
            val on = playingSurah == surah.number && playingVerse == verse.verseNumber
            val favId = "ayah_${surah.number}_${verse.verseNumber}"
            val title = "${info.name}, ${verseLabel(verse.verseNumber)}"
            VerseCard(
                verse = verse,
                showReading = language == "tr",
                active = on,
                playing = on && playing,
                favorite = favId in favoriteIds,
                onPlay = { onPlay(verse.verseNumber) },
                onFavorite = {
                    onToggleFavorite(favId, title, verse.arabicText, verse.turkishMeaning, "$title (${context.getString(R.string.q_juz_fmt, surah.juzNumber)})", quranCategory)
                },
                onCopy = {
                    val clip = "${verse.arabicText}\n\n${verse.turkishReading}\n\n${verse.turkishMeaning}\n($title)"
                    (context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText(title, clip))
                    Toast.makeText(context, copiedText, Toast.LENGTH_SHORT).show()
                },
                onShare = { onShare("${verse.arabicText}\n\n${verse.turkishReading}\n\n${verse.turkishMeaning}", info.name, verseLabel(verse.verseNumber)) }
            )
        }

        item(key = "end") {
            Spacer(Modifier.height(4.dp))
            if (nextName != null) {
                PrimaryButton(stringResource(R.string.q_next_surah_fmt, nextName), onClick = onNext)
            } else {
                Surface(shape = RoundedCornerShape(16.dp), color = Sky.TealBg, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        stringResource(R.string.q_end_of_quran), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Sky.Teal,
                        textAlign = TextAlign.Center, modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KitCardBare(content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(16.dp), color = Sky.Card, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) { content() }
    }
}

@Composable
private fun VerseCard(
    verse: QuranVerse,
    showReading: Boolean,
    active: Boolean,
    playing: Boolean,
    favorite: Boolean,
    onPlay: () -> Unit,
    onFavorite: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (active) Sky.AmberBg.copy(alpha = 0.35f) else Sky.Card,
        border = BorderStroke(if (active) 1.5.dp else 1.dp, if (active) QGoldDeep else Sky.Line.copy(alpha = 0.7f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Verse number in a small gold ring, as in printed mushafs.
                Box(
                    Modifier.size(34.dp)
                        .background(if (active) QGoldDeep else Color.Transparent, CircleShape)
                        .border(1.5.dp, QGoldDeep, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${verse.verseNumber}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else Sky.AmberInk)
                }
                Spacer(Modifier.weight(1f))
                Surface(onClick = onPlay, shape = CircleShape, color = if (active) QGoldDeep else Sky.Ink, modifier = Modifier.size(38.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = stringResource(if (playing) R.string.q_pause else R.string.q_play),
                            tint = if (active) Color.White else Sky.OnInk, modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Text(
                ayahBody(verse.arabicText) + " " + ayahMark(verse.verseNumber),
                fontFamily = QuranFont, fontSize = 28.sp, lineHeight = 54.sp, color = Sky.Ink, textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp).clip(RoundedCornerShape(12.dp)).clickable(onClick = onPlay)
            )
            if (showReading && verse.turkishReading.isNotBlank()) {
                Text(
                    verse.turkishReading, fontSize = 13.sp, lineHeight = 19.sp, fontStyle = FontStyle.Italic, color = Sky.Teal,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
            if (verse.turkishMeaning.isNotBlank()) {
                Text(
                    verse.turkishMeaning, fontSize = 15.sp, lineHeight = 23.sp, color = Sky.Ink,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            HorizontalDivider(color = Sky.Line.copy(alpha = 0.6f), modifier = Modifier.padding(top = 12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onFavorite) {
                    Icon(
                        if (favorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = stringResource(if (favorite) R.string.kit_favorite_remove else R.string.kit_favorite_add),
                        tint = if (favorite) QGoldDeep else Sky.Muted, modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onCopy) {
                    Icon(Icons.Outlined.ContentCopy, contentDescription = stringResource(R.string.q_copy), tint = Sky.Muted, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = onShare) {
                    Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.q_share), tint = Sky.Muted, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun PlayerBar(
    surahName: String,
    verse: Int,
    verseCount: Int,
    reciter: String,
    playing: Boolean,
    loading: Boolean,
    onPrev: () -> Unit,
    onToggle: () -> Unit,
    onNext: () -> Unit,
    onReciter: () -> Unit,
    modifier: Modifier,
    docked: Boolean = false,
    onClosePlayer: () -> Unit = {}
) {
    Surface(
        shape = if (docked) RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp) else RoundedCornerShape(28.dp),
        color = Color.Transparent,
        shadowElevation = 10.dp,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
        modifier = if (docked) modifier.fillMaxWidth() else modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Column(Modifier.background(HeaderBrush)) {
            Row(Modifier.padding(start = 16.dp, end = 8.dp, top = 10.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).clickable(onClick = onReciter)) {
                    Text(
                        "$surahName · ${stringResource(R.string.q_verse_fmt, verse)}", color = Color.White, fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                    Text(reciter, color = Color(0xFFA9B6DA), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IconButton(onClick = onPrev, enabled = verse > 1) {
                    Icon(Icons.Filled.SkipPrevious, contentDescription = stringResource(R.string.q_prev), tint = Color.White.copy(alpha = if (verse > 1) 1f else 0.3f))
                }
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    if (loading) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.5.dp, color = QGold)
                    } else {
                        Surface(onClick = onToggle, shape = CircleShape, color = QGold, modifier = Modifier.size(44.dp)) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    if (playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = stringResource(if (playing) R.string.q_pause else R.string.q_play),
                                    tint = Sky.DeepInk
                                )
                            }
                        }
                    }
                }
                IconButton(onClick = onNext, enabled = verse < verseCount) {
                    Icon(Icons.Filled.SkipNext, contentDescription = stringResource(R.string.q_next), tint = Color.White.copy(alpha = if (verse < verseCount) 1f else 0.3f))
                }
                IconButton(onClick = onClosePlayer) {
                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.q_close), tint = Color.White.copy(alpha = 0.85f))
                }
            }
            LinearProgressIndicator(
                progress = { if (verseCount > 0) verse.toFloat() / verseCount else 0f },
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 12.dp).height(4.dp).clip(RoundedCornerShape(50)),
                color = QGold,
                trackColor = Color.White.copy(alpha = 0.12f)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SurahListSheet(surahs: List<QuranSurah>, current: Int, language: String, onDismiss: () -> Unit, onPick: (Int) -> Unit) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(query, surahs, language) {
        if (query.isBlank()) surahs else surahs.filter {
            val loc = QuranTranslations.getLocalizedSurahInfo(it.number, language)
            loc.name.contains(query, true) || it.nameTurkish.contains(query, true) ||
                it.nameArabic.contains(query) || it.number.toString() == query.trim()
        }
    }
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Sky.Ground, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Text(
            stringResource(R.string.q_all_surahs), fontSize = 22.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = Sky.Ink,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        SearchField(query) { query = it }
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 560.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
            items(filtered, key = { it.number }) { s ->
                val loc = QuranTranslations.getLocalizedSurahInfo(s.number, language)
                val on = s.number == current
                Row(
                    Modifier.fillMaxWidth().clickable { onPick(s.number) }
                        .background(if (on) Sky.AmberBg else Color.Transparent)
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(36.dp).background(if (on) QGoldDeep else Color.Transparent, CircleShape).border(1.5.dp, QGoldDeep, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${s.number}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (on) Color.White else Sky.AmberInk)
                    }
                    Column(Modifier.weight(1f).padding(start = 12.dp)) {
                        Text(loc.name, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            "${loc.revelationPlace} · ${stringResource(R.string.q_verses_fmt, s.verseCount)}",
                            fontSize = 12.sp, color = Sky.Muted, maxLines = 1
                        )
                    }
                    Text(s.nameArabic, fontFamily = QuranFont, fontSize = 20.sp, color = Sky.InkSoft)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReciterSheet(current: QuranQari, onDismiss: () -> Unit, onPick: (QuranQari) -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Sky.Ground) {
        Text(
            stringResource(R.string.q_reciter), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Sky.Ink,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
        )
        Column(Modifier.padding(bottom = 24.dp)) {
            QuranQari.values().forEach { q ->
                val on = q == current
                Row(
                    Modifier.fillMaxWidth().clickable { onPick(q) }.padding(horizontal = 24.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        q.displayName, fontSize = 15.sp, color = Sky.Ink, modifier = Modifier.weight(1f),
                        fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal
                    )
                    if (on) Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = Sky.Teal)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TopicsSheet(language: String, onDismiss: () -> Unit, onPick: (QuranTopic) -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Sky.Ground) {
        Text(
            stringResource(R.string.q_topics), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Sky.Ink,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp)
        )
        LazyColumn(Modifier.fillMaxWidth().heightIn(max = 560.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
            items(QuranTopicsData.topics, key = { it.id }) { t ->
                Row(
                    Modifier.fillMaxWidth().clickable { onPick(t) }.padding(horizontal = 24.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(topicTitle(t, language), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
                        Text(stringResource(R.string.q_verses_fmt, t.verses.size), fontSize = 12.sp, color = Sky.Muted)
                    }
                    Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = Sky.Muted)
                }
            }
        }
    }
}

private fun topicTitle(t: QuranTopic, language: String) = if (language == "tr") t.titleTr else t.titleEn

@Composable
private fun TopicVersesScreen(topic: QuranTopic, surahs: List<QuranSurah>, language: String, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    ToolScaffold(title = topicTitle(topic, language), onBack = onBack, subtitle = stringResource(R.string.q_verses_fmt, topic.verses.size)) {
        items(topic.verses, key = { "${it.surahNumber}_${it.verseNumber}" }) { ref ->
            val surah = surahs.firstOrNull { it.number == ref.surahNumber }
            val verse = surah?.verses?.firstOrNull { it.verseNumber == ref.verseNumber }
            if (surah != null && verse != null) {
                val name = QuranTranslations.getLocalizedSurahInfo(surah.number, language).name
                KitCard {
                    Text("$name · ${context.getString(R.string.q_verse_fmt, verse.verseNumber)}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Sky.Amber)
                    Text(
                        ayahBody(verse.arabicText) + " " + ayahMark(verse.verseNumber), fontFamily = QuranFont, fontSize = 24.sp, lineHeight = 44.sp, color = Sky.Ink,
                        textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth()
                    )
                    Text(verse.turkishMeaning, fontSize = 14.sp, lineHeight = 21.sp, color = Sky.Ink)
                }
            }
        }
    }
}
