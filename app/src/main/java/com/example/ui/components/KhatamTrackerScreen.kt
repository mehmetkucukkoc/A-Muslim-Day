package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.WorshipViewModel
import com.example.ui.theme.LocalAppStrings
import com.example.util.QuranTranslations
import com.example.util.QuranCatalog

data class SurahHatItem(
    val number: Int,
    val nameTurkish: String,
    val nameArabic: String,
    val meaning: String,
    val verseCount: Int,
    val revelationPlace: String,
    val juzNumber: Int,
    val startPage: Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KhatamTrackerScreen(
    viewModel: WorshipViewModel,
    onNavigateBack: () -> Unit,
    onOpenSurahReader: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) } // 0: Sureler, 1: Cüzler, 2: Sayfalar
    var searchQuery by remember { mutableStateOf("") }
    var filterStatus by remember { mutableStateOf("ALL") } // "ALL", "READ", "UNREAD"
    var showResetDialog by remember { mutableStateOf(false) }

    val language = strings.languageCode
    val allSurahs = remember(language) {
        QuranCatalog.surahs.map { surah ->
            val loc = QuranTranslations.getLocalizedSurahInfo(surah.number, language)
            val revPlace = if (surah.revelationPlace.contains("Mekke", ignoreCase = true)) {
                if (language == "ar") "مكية" else if (language == "en") "Meccan" else if (language == "id") "Makkiyah" else if (language == "ur") "مکی" else "Mekke"
            } else {
                if (language == "ar") "مدنية" else if (language == "en") "Medinan" else if (language == "id") "Madaniyah" else if (language == "ur") "مدنی" else "Medine"
            }
            SurahHatItem(
                number = surah.number,
                nameTurkish = loc.name,
                nameArabic = surah.nameArabic,
                meaning = loc.meaning,
                verseCount = surah.verseCount,
                revelationPlace = revPlace,
                juzNumber = surah.juzNumber,
                startPage = surah.startPage
            )
        }
    }

    val completedSurahsSet = uiState.hatimProgress
        .filter { it.type == "SURAH" && it.isRead }
        .map { it.number }
        .toSet()

    val completedPagesSet = uiState.hatimProgress
        .filter { it.type == "PAGE" && it.isRead }
        .map { it.number }
        .toSet()

    val totalPagesRead = completedPagesSet.size.coerceAtMost(604)
    val progressPercentage = (totalPagesRead.toFloat() / 604f).coerceIn(0f, 1.0f)
    val completedSurahsCount = completedSurahsSet.size

    val filteredSurahs = allSurahs.filter { surah ->
        val matchesSearch = searchQuery.isBlank() ||
                surah.nameTurkish.contains(searchQuery, ignoreCase = true) ||
                surah.number.toString() == searchQuery.trim() ||
                surah.nameArabic.contains(searchQuery)
        val isRead = completedSurahsSet.contains(surah.number)
        val matchesFilter = when (filterStatus) {
            "READ" -> isRead
            "UNREAD" -> !isRead
            else -> true
        }
        matchesSearch && matchesFilter
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = strings.hatimTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = strings.back)
                    }
                },
                actions = {
                    
                    IconButton(onClick = { showResetDialog = true }) {
                        Icon(Icons.Default.Refresh, contentDescription = strings.hatimReset, tint = MaterialTheme.colorScheme.primary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Compact Hero Progress Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.10f),
                                    MaterialTheme.colorScheme.tertiary.copy(alpha = 0.05f)
                                )
                            )
                        )
                        .padding(12.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = strings.hatimProgressStats,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = strings.hatimTotalPagesStats(totalPagesRead, 604, (progressPercentage * 100).toInt()),
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = strings.hatimTotalSurahsStats(completedSurahsCount, 114),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        LinearProgressIndicator(
                            progress = { progressPercentage },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    }
                }
            }

            // Tabs / Segmented Buttons
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                edgePadding = 0.dp,
                indicator = {},
                divider = {}
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text(strings.hatimSurahsTab, fontWeight = FontWeight.Bold) },
                    selectedContentColor = MaterialTheme.colorScheme.onPrimary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selectedTab == 0) MaterialTheme.colorScheme.primary else Color.Transparent)
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text(strings.hatimJuzTab, fontWeight = FontWeight.Bold) },
                    selectedContentColor = MaterialTheme.colorScheme.onPrimary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selectedTab == 1) MaterialTheme.colorScheme.primary else Color.Transparent)
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab == 2 },
                    text = { Text(strings.hatimPagesTab, fontWeight = FontWeight.Bold) },
                    selectedContentColor = MaterialTheme.colorScheme.onPrimary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selectedTab == 0) Color.Transparent else if (selectedTab == 2) MaterialTheme.colorScheme.primary else Color.Transparent)
                )
            }

            // Content based on selected tab
            when (selectedTab) {
                0 -> {
                    // Surahs Tab
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxSize()) {
                        // Kaldığın Yerden Devam Et Card
                        val globalMaxReadPage = remember(uiState.hatimProgress) {
                            val readPages = (1..604).filter { p -> uiState.hatimProgress.any { it.id == "page_$p" && it.isRead } }
                            readPages.maxOrNull() ?: 1
                        }

                        Card(
                            onClick = {
                                val targetSurah = allSurahs.lastOrNull { it.startPage <= globalMaxReadPage } ?: allSurahs.first()
                                onOpenSurahReader(targetSurah.number)
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.hatimContinue,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(1.dp))
                                    Text(
                                        text = strings.hatimLastReadPage(globalMaxReadPage),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text(strings.search) },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )
                            FilterChip(
                                selected = filterStatus != "ALL",
                                onClick = {
                                    filterStatus = when (filterStatus) {
                                        "ALL" -> "READ"
                                        "READ" -> "UNREAD"
                                        else -> "ALL"
                                    }
                                },
                                label = {
                                    Text(
                                        when (filterStatus) {
                                            "READ" -> strings.hatimItemReadText
                                            "UNREAD" -> strings.hatimUnread
                                            else -> strings.allCategory
                                        }
                                    )
                                }
                            )
                        }

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                        ) {
                            items(filteredSurahs) { surah ->
                                val isRead = completedSurahsSet.contains(surah.number)
                                val sIdx = allSurahs.indexOfFirst { it.number == surah.number }
                                val endPage = if (sIdx >= 0 && sIdx < allSurahs.size - 1) allSurahs[sIdx + 1].startPage - 1 else 604
                                val totalPages = (endPage - surah.startPage + 1).coerceAtLeast(1)
                                val readPagesCount = (surah.startPage..endPage).count { p -> uiState.hatimProgress.any { it.id == "page_$p" && it.isRead } }
                                val surahProgress = (readPagesCount.toFloat() / totalPages.toFloat()).coerceIn(0f, 1f)

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    shadowElevation = 2.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenSurahReader(surah.number) }
                                            .padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(if (isRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = surah.number.toString(),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isRead) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = surah.nameTurkish,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "(${surah.meaning})",
                                                    fontSize = 12.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = strings.hatimSurahSubtitle(surah.revelationPlace, surah.verseCount, surah.juzNumber, surah.startPage),
                                                fontSize = 12.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            LinearProgressIndicator(
                                                progress = { surahProgress },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(5.dp)
                                                    .clip(RoundedCornerShape(2.5.dp)),
                                                color = MaterialTheme.colorScheme.primary,
                                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = strings.hatimReadPagesOkundu(readPagesCount, totalPages),
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }

                                        Text(
                                            text = surah.nameArabic,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Checkbox(
                                            checked = isRead,
                                            onCheckedChange = { viewModel.toggleSurahRead(surah.number) },
                                            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    // Juz Tab (30 Juz)
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(30) { index ->
                            val juzNum = index + 1
                            val startP = (juzNum - 1) * 20 + 1
                            val endP = if (juzNum == 30) 604 else juzNum * 20
                            val pagesInJuz = (startP..endP).toList()
                            val readInJuz = pagesInJuz.count { completedPagesSet.contains(it) }
                            val juzProgress = readInJuz.toFloat() / pagesInJuz.size

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        val allRead = readInJuz == pagesInJuz.size
                                        viewModel.setJuzRead(juzNum, !allRead)
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = strings.hatimJuzTitle.format(juzNum),
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Icon(
                                            imageVector = if (juzProgress == 1f) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                            contentDescription = null,
                                            tint = if (juzProgress == 1f) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = strings.hatimPageRange(startP, endP),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    LinearProgressIndicator(
                                        progress = { juzProgress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(3.dp)),
                                        color = MaterialTheme.colorScheme.primary,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    Text(
                                        text = strings.hatimReadPagesOf(readInJuz, pagesInJuz.size),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                2 -> {
                    // Pages Tab (604 pages quick tracker)
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.hatimQuranPagesTitle,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 65.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(604) { index ->
                                val pageNum = index + 1
                                val isRead = completedPagesSet.contains(pageNum)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isRead) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                    shadowElevation = 1.dp,
                                    modifier = Modifier
                                        .aspectRatio(1f)
                                        .clickable { viewModel.togglePageRead(pageNum) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = pageNum.toString(),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isRead) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Reset Confirmation Dialog
        if (showResetDialog) {
            AlertDialog(
                onDismissRequest = { showResetDialog = false },
                title = { Text(strings.hatimReset) },
                text = { Text(strings.hatimResetConfirm) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.resetHatim()
                            showResetDialog = false
                        }
                    ) {
                        Text(strings.ok, color = MaterialTheme.colorScheme.primary)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showResetDialog = false }) {
                        Text(strings.cancel)
                    }
                }
            )
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
