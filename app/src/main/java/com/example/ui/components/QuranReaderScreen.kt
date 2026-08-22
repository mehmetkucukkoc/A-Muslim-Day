package com.example.ui.components

import com.example.ui.theme.LocalAppStrings
import androidx.compose.material3.MaterialTheme

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.QuranCatalog
import com.example.util.QuranQari
import com.example.util.QuranRepository
import com.example.util.QuranSurah
import com.example.util.QuranTranslations
import com.example.util.QuranVerse
import kotlinx.coroutines.launch

import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.runtime.collectAsState
import com.example.service.QuranAudioService
import com.example.service.QuranAudioPlayer
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranReaderScreen(
    initialSurahNumber: Int = 1,
    currentLanguage: String = "tr",
    onClose: (() -> Unit)? = null,
    onShare: (String, String, String) -> Unit = { _, _, _ -> },
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (id: String, title: String, arabic: String, meaning: String, source: String, category: String) -> Unit = { _, _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val coroutineScope = rememberCoroutineScope()
    val HusrevFontFamily = FontFamily(Font(R.font.amiri))

    if (onClose != null) {
        androidx.activity.compose.BackHandler(onBack = onClose)
    }

    val surahs = remember { QuranCatalog.surahs }
    val initialPageIndex = remember(initialSurahNumber) {
        val idx = surahs.indexOfFirst { it.number == initialSurahNumber }
        if (idx >= 0) idx else 0
    }
    val pagerState = rememberPagerState(initialPage = initialPageIndex, pageCount = { surahs.size })

    LaunchedEffect(initialSurahNumber) {
        val idx = surahs.indexOfFirst { it.number == initialSurahNumber }
        if (idx >= 0 && idx != pagerState.currentPage) {
            pagerState.scrollToPage(idx)
        }
    }

    val currentSurah = surahs.getOrNull(pagerState.currentPage) ?: surahs.first()

    // Audio Player State
    val selectedQari by QuranAudioPlayer.qari.collectAsState()
    val playingSurahNumber by QuranAudioPlayer.currentSurah.collectAsState()
    val playingVerseNumber by QuranAudioPlayer.currentVerse.collectAsState()
    val isAudioPlaying by QuranAudioPlayer.isPlaying.collectAsState()
    val isAudioLoading by QuranAudioPlayer.isLoading.collectAsState()
    
    var showSurahListModal by remember { mutableStateOf(false) }
    var showQariModal by remember { mutableStateOf(false) }
    var surahSearchQuery by remember { mutableStateOf("") }
    var autoScrollEnabled by remember { mutableStateOf(true) }
    var localShareData by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    

    // Function to play specific verse
    fun playVerseAudio(surahNumber: Int, verseNum: Int) {
        if (playingSurahNumber == surahNumber && playingVerseNumber == verseNum) {
            val intent = Intent(context, com.example.service.QuranAudioService::class.java).apply {
                action = if (isAudioPlaying) QuranAudioService.ACTION_PAUSE else QuranAudioService.ACTION_PLAY
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } else {
            val intent = Intent(context, com.example.service.QuranAudioService::class.java).apply {
                action = QuranAudioService.ACTION_START_NEW
                putExtra(QuranAudioService.EXTRA_SURAH, surahNumber)
                putExtra(QuranAudioService.EXTRA_VERSE, verseNum)
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    fun toggleAudio() {
        if (isAudioPlaying) {
            val intent = Intent(context, com.example.service.QuranAudioService::class.java).apply {
                action = QuranAudioService.ACTION_PAUSE
            }
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        } else {
            if (playingSurahNumber == currentSurah.number) {
                val intent = Intent(context, com.example.service.QuranAudioService::class.java).apply {
                    action = QuranAudioService.ACTION_PLAY
                }
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } else {
                playVerseAudio(currentSurah.number, 1)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                modifier = Modifier.statusBarsPadding(),
                navigationIcon = {
                    if (onClose != null) {
                        IconButton(onClick = onClose) {
                            Icon(imageVector = Icons.Default.ArrowBack, contentDescription = strings.notifBack)
                        }
                    }
                },
                title = {
                    val currentLocalized = QuranTranslations.getLocalizedSurahInfo(currentSurah.number, currentLanguage)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clickable { showSurahListModal = true }
                            .padding(vertical = 4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimaryContainer))),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${currentSurah.number}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = currentLocalized.name,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = strings.quranSurahSelect,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "${currentSurah.nameArabic} • ${currentSurah.verseCount} ${strings.quranVerseSuffix}",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                },
                actions = {
                    // Okuyucu / Kâri Değiştir
                    IconButton(
                        onClick = { showQariModal = true },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = strings.quranSelectQari,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    // Tüm Sureler Listesi Butonu
                    IconButton(
                        onClick = { showSurahListModal = true },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FormatListNumbered,
                            contentDescription = strings.quranAllSurahs,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            // Spotify Tarzı Premium Sesli Tilavet Çubuğu (Geri tuşunun üstünde ferah konumlandırma)
            if (playingSurahNumber != null || isAudioPlaying) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 12.dp, end = 12.dp, bottom = 18.dp, top = 4.dp),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF1E1E1E), // Koyu arka plan (Spotify tarzı)
                    shadowElevation = 10.dp
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Sol: İkon ve Bilgi
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Kapak Resmi gibi (Sure Numarası)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color(0xFF333333),
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        val pSurah = playingSurahNumber?.let { sNum -> surahs.find { it.number == sNum } } ?: currentSurah
                                        Text(
                                            text = "${pSurah.number}",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color.White.copy(alpha = 0.9f)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.clickable { showQariModal = true }) {
                                    val pSurah = playingSurahNumber?.let { sNum -> surahs.find { it.number == sNum } } ?: currentSurah
                                    val pLocalized = QuranTranslations.getLocalizedSurahInfo(pSurah.number, currentLanguage)
                                    Text(
                                        text = "${pLocalized.name} • ${String.format(strings.quranVerseNumberFormat, playingVerseNumber ?: 1)}",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = selectedQari.displayName,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.65f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Sağ: Kontroller
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Önceki
                                IconButton(
                                    onClick = {
                                        val current = playingVerseNumber ?: 1
                                        if (current > 1) {
                                            playVerseAudio(playingSurahNumber ?: currentSurah.number, current - 1)
                                        }
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Default.SkipPrevious,
                                        contentDescription = strings.quranPreviousVerse,
                                        tint = if ((playingVerseNumber ?: 1) > 1) Color.White else Color.White.copy(alpha = 0.3f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                
                                // Oynat/Duraklat
                                if (isAudioLoading) {
                                    Box(modifier = Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
                                    }
                                } else {
                                    IconButton(
                                        onClick = { toggleAudio() },
                                        modifier = Modifier.size(42.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isAudioPlaying) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled,
                                            contentDescription = if (isAudioPlaying) strings.quranPauseVerse else strings.quranListenVerse,
                                            tint = Color.White,
                                            modifier = Modifier.size(42.dp)
                                        )
                                    }
                                }
                                
                                // Sonraki
                                IconButton(
                                    onClick = {
                                        val pSurah = playingSurahNumber?.let { sNum -> surahs.find { it.number == sNum } } ?: currentSurah
                                        val current = playingVerseNumber ?: 0
                                        if (current < pSurah.verseCount) {
                                            playVerseAudio(pSurah.number, current + 1)
                                        }
                                    },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        Icons.Default.SkipNext,
                                        contentDescription = strings.quranNextVerse,
                                        tint = if ((playingVerseNumber ?: 0) < (playingSurahNumber?.let { sNum -> surahs.find { it.number == sNum } } ?: currentSurah).verseCount) Color.White else Color.White.copy(alpha = 0.3f),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }

                        // İnce Progress Bar
                        val pSurah = playingSurahNumber?.let { sNum -> surahs.find { it.number == sNum } } ?: currentSurah
                        val progress = if (playingVerseNumber != null) {
                            playingVerseNumber!!.toFloat() / pSurah.verseCount.toFloat()
                        } else {
                            0f
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth().height(2.5.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = Color.White.copy(alpha = 0.12f)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            val currentPage = pagerState.currentPage
            val hasPrevious = currentPage > 0
            val hasNext = currentPage < surahs.size - 1
            val prevSurah = if (hasPrevious) surahs[currentPage - 1] else null
            val nextSurah = if (hasNext) surahs[currentPage + 1] else null
            val prevLocalized = prevSurah?.let { QuranTranslations.getLocalizedSurahInfo(it.number, currentLanguage) }
            val nextLocalized = nextSurah?.let { QuranTranslations.getLocalizedSurahInfo(it.number, currentLanguage) }

            // ==========================================
            // BÜYÜK OKLAR İLE SURELER ARASI GEÇİŞ ÇUBUĞU
            // ==========================================
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 4.dp),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // BÜYÜK SOL OK BUTONU (ÖNCEKİ SURE)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (hasPrevious) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(40.dp)
                            .clickable(enabled = hasPrevious) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(currentPage - 1)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = strings.quranPreviousSurah,
                                tint = if (hasPrevious) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = prevLocalized?.let { "${it.number}. ${it.name}" } ?: strings.quranFirstSurah,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasPrevious) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // ORTA: SURE SAYACI
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .height(40.dp)
                            .clickable { showSurahListModal = true }
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${currentSurah.number} / 114 ▾",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // BÜYÜK SAĞ OK BUTONU (SONRAKİ SURE)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (hasNext) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(40.dp)
                            .clickable(enabled = hasNext) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(currentPage + 1)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = nextLocalized?.let { "${it.number}. ${it.name}" } ?: strings.quranLastSurah,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasNext) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.End
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = strings.quranNextSurah,
                                tint = if (hasNext) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val surah = surahs[pageIndex]
                val surahLocalized = QuranTranslations.getLocalizedSurahInfo(surah.number, currentLanguage)
                val listState = rememberLazyListState()
                var currentVerses by remember(pageIndex) { mutableStateOf(surah.verses) }
                var isVersesLoading by remember(pageIndex) { mutableStateOf(false) }

                LaunchedEffect(pageIndex, currentLanguage) {
                    isVersesLoading = true
                    val allVerses = QuranRepository.getVersesForSurah(context, surah.number, surah, currentLanguage)
                    currentVerses = allVerses
                    isVersesLoading = false
                }

                // =========================================================================
                // OKUMAYA GÖRE AYETLERİN YUKARI DOĞRU OTOMATİK KAYMASI (AUTO-SCROLL ENGINE)
                // =========================================================================
                LaunchedEffect(playingVerseNumber, isAudioPlaying, autoScrollEnabled) {
                    if (autoScrollEnabled && pageIndex == pagerState.currentPage && playingVerseNumber != null) {
                        if (playingVerseNumber == 0) {
                            listState.animateScrollToItem(index = 0)
                        } else {
                            val verseIndex = currentVerses.indexOfFirst { it.verseNumber == playingVerseNumber }
                            if (verseIndex >= 0) {
                                // 0. indeks Başlık Banner'ı olduğu için ayet indeksi verseIndex + 1 dir.
                                // Yukarı doğru akıcı şekilde merkezleyerek kaydırır.
                                listState.animateScrollToItem(
                                    index = verseIndex + 1,
                                    scrollOffset = -30
                                )
                            }
                        }
                    }
                }

                val infiniteTransition = rememberInfiniteTransition(label = "pulse_glow")
                val glowAlpha by infiniteTransition.animateFloat(
                    initialValue = 0.08f,
                    targetValue = 0.22f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1200, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "glow_alpha"
                )

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 10.dp,
                        bottom = if (playingSurahNumber != null || isAudioPlaying) 140.dp else 40.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Sure Başlığı Banner (Ferah ve Taşmayan Tasarım)
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 0.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = surah.nameArabic,
                                    fontSize = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${surah.number}. ${String.format(strings.quranSurahNameFormat, surahLocalized.name)}",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "${surahLocalized.meaning} • ${surah.verseCount} ${strings.quranVerseSuffix} • ${surahLocalized.revelationPlace} • ${String.format(strings.quranJuzNumberFormat, surah.juzNumber)}",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (isVersesLoading) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(14.dp),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            strokeWidth = 2.dp
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = String.format(strings.quranLoadingVerses, surah.verseCount),
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }

                                if (surah.number != 1 && surah.number != 9) { // Fatiha ve Tevbe sureleri hariç besmele
                                    val isPlayingBismillah = playingSurahNumber == surah.number && playingVerseNumber == 0
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isPlayingBismillah) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { playVerseAudio(surah.number, 0) }
                                    ) {
                                        Box(
                                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                                    fontSize = 24.sp,
                                                    fontFamily = HusrevFontFamily,
                                                    color = if (isPlayingBismillah) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSecondaryContainer
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = strings.quranBismillahTranslation,
                                                    fontSize = 12.5.sp,
                                                    color = if (isPlayingBismillah) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                            
                                            IconButton(
                                                onClick = { playVerseAudio(surah.number, 0) },
                                                modifier = Modifier.align(Alignment.CenterEnd).size(34.dp)
                                            ) {
                                                Icon(
                                                    imageVector = if (isPlayingBismillah && isAudioPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                                    contentDescription = strings.quranListenBismillah,
                                                    tint = if (isPlayingBismillah) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSecondaryContainer,
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Ayetler Listesi (Sesli Okunuşta Arapça Yazının Arkasında Gölge ve Işık Efektiyle Takip)
                    itemsIndexed(currentVerses, key = { _, v -> "${surah.number}_${v.verseNumber}" }) { index, verse ->
                        val isPlayingThis = playingSurahNumber == surah.number && playingVerseNumber == verse.verseNumber

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isPlayingThis) MaterialTheme.colorScheme.primary.copy(alpha = 0.05f) else MaterialTheme.colorScheme.surface,
                            shadowElevation = 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    playVerseAudio(surah.number, verse.verseNumber)
                                }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                // Ayet Numarası ve Hızlı Aksiyonlar
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (isPlayingThis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "${verse.verseNumber}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPlayingThis) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
                                        )
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        val verseFavId = "ayah_${surah.number}_${verse.verseNumber}"
                                        val isFav = verseFavId in favoriteIds

                                        // Favorilere Ekle / Çıkar
                                        IconButton(
                                            onClick = {
                                                onToggleFavorite(
                                                    verseFavId,
                                                    "${String.format(strings.quranSurahNameFormat, surahLocalized.name)}, ${String.format(strings.quranVerseNumberFormat, verse.verseNumber)}",
                                                    verse.arabicText,
                                                    verse.turkishMeaning,
                                                    "${String.format(strings.quranSurahNameFormat, surahLocalized.name)} ${String.format(strings.quranVerseNumberFormat, verse.verseNumber)} (${String.format(strings.quranJuzNumberFormat, surah.juzNumber)})",
                                                    strings.gridQuran
                                                )
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                                contentDescription = if (isFav) strings.favoritesRemoveFromFav else strings.gridFavorites,
                                                tint = if (isFav) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }

                                        // Ses Çal Butonu
                                        IconButton(
                                            onClick = { playVerseAudio(surah.number, verse.verseNumber) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isPlayingThis && isAudioPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                                                contentDescription = if (isPlayingThis && isAudioPlaying) strings.quranPauseVerse else strings.quranListenVerse,
                                                tint = if (isPlayingThis) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }

                                        // Kopyala
                                        IconButton(
                                            onClick = {
                                                val clip = "${verse.arabicText}\n\n${verse.turkishReading}\n\n${strings.quranVerseMeaningLabel} ${verse.turkishMeaning}\n(${String.format(strings.quranSurahNameFormat, surahLocalized.name)}, ${String.format(strings.quranVerseNumberFormat, verse.verseNumber)})"
                                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                clipboard.setPrimaryClip(ClipData.newPlainText("Ayet", clip))
                                                Toast.makeText(context, strings.quranVerseCopied, Toast.LENGTH_SHORT).show()
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.ContentCopy,
                                                contentDescription = strings.favoritesCopySuccess,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }

                                        // Paylaş
                                        IconButton(
                                            onClick = {
                                                val surahName = String.format(strings.quranSurahNameFormat, surahLocalized.name)
                                                val verseInfo = String.format(strings.quranVerseNumberFormat, verse.verseNumber)
                                                val shareContent = "${verse.arabicText}\n\n${verse.turkishReading}\n\n${verse.turkishMeaning}"
                                                localShareData = Triple(shareContent, surahName, verseInfo)
                                                onShare(shareContent, surahName, verseInfo)
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Share,
                                                contentDescription = strings.mosqueShareBtn,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Arapça Metin (Okuma esnasında senkronize yumuşak gölgeli ve parlayan arka plan takibi)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(16.dp))
                                        .then(
                                            if (isPlayingThis) {
                                                Modifier.background(
                                                    brush = Brush.horizontalGradient(
                                                        listOf(
                                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                                                            MaterialTheme.colorScheme.primary.copy(alpha = glowAlpha),
                                                            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                                                        )
                                                    )
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .padding(if (isPlayingThis) 12.dp else 2.dp)
                                ) {
                                    Text(
                                        text = verse.arabicText,
                                        fontSize = 28.sp,
                                        fontFamily = HusrevFontFamily,
                                        color = if (isPlayingThis) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 48.sp,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Türkçe Okunuşu
                                Text(
                                    text = verse.turkishReading,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    lineHeight = 19.sp
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                // Meali (Ayetin altında meali yazılır)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isPlayingThis) Color.White else MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = strings.quranVerseMeaningLabel,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = verse.turkishMeaning,
                                            fontSize = 13.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            lineHeight = 20.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // SURE SONU BÜYÜK GEÇİŞ BUTONU
                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                        if (hasNext) {
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(currentPage + 1)
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = String.format(strings.quranNextSurahButton, nextLocalized?.name ?: ""),
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.ArrowForward,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = strings.quranHatimCompleted,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Kâri / Hafız Seçici Modal
    if (showQariModal) {
        AlertDialog(
            onDismissRequest = { showQariModal = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.quranSelectQariModalTitle,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuranQari.values().forEach { qari ->
                        val isSelected = selectedQari == qari
                        Surface(
                            onClick = {
                                QuranAudioPlayer.qari.value = qari
                                showQariModal = false
                                if (isAudioPlaying && playingVerseNumber != null) {
                                    playVerseAudio(currentSurah.number, playingVerseNumber!!)
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                            border = if (isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = qari.displayName,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = strings.quranQariQualityLabel,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQariModal = false }) {
                    Text(strings.mosqueClose, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }

    // 114 Sure Seçici Modal
    if (showSurahListModal) {
        val filteredSurahs = remember(surahSearchQuery, surahs, currentLanguage) {
            if (surahSearchQuery.isBlank()) surahs
            else surahs.filter {
                val loc = QuranTranslations.getLocalizedSurahInfo(it.number, currentLanguage)
                loc.name.contains(surahSearchQuery, ignoreCase = true) ||
                it.nameTurkish.contains(surahSearchQuery, ignoreCase = true) ||
                it.nameArabic.contains(surahSearchQuery, ignoreCase = true) ||
                it.number.toString().contains(surahSearchQuery)
            }
        }

        AlertDialog(
            onDismissRequest = { showSurahListModal = false },
            title = {
                Text(
                    text = strings.quranAllSurahsModalTitle,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = surahSearchQuery,
                        onValueChange = { surahSearchQuery = it },
                        placeholder = { Text(strings.quranSearchSurahPlaceholder, fontSize = 12.sp) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        itemsIndexed(filteredSurahs) { _, surahItem ->
                            val itemLoc = QuranTranslations.getLocalizedSurahInfo(surahItem.number, currentLanguage)
                            Surface(
                                onClick = {
                                    val targetIndex = surahs.indexOfFirst { it.number == surahItem.number }
                                    if (targetIndex >= 0) {
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(targetIndex)
                                        }
                                    }
                                    showSurahListModal = false
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (surahItem.number == currentSurah.number) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = "${surahItem.number}.",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.width(28.dp)
                                        )
                                        Text(
                                            text = itemLoc.name,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Text(
                                        text = "${surahItem.verseCount} ${strings.quranVerseSuffix}",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSurahListModal = false }) {
                    Text(strings.mosqueClose, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }



    if (localShareData != null) {
        ShareCardDialog(
            content = localShareData!!.first,
            title = localShareData!!.second,
            source = localShareData!!.third,
            onDismiss = { localShareData = null }
        )
    }
}
