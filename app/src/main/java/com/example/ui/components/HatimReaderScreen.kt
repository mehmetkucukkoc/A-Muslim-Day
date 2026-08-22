package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import com.example.R
import com.example.ui.WorshipViewModel
import com.example.ui.theme.LocalAppStrings
import com.example.util.QuranCatalog
import com.example.util.QuranRepository
import com.example.util.QuranSurah
import com.example.util.QuranVerse
import com.example.util.QuranTranslations
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HatimReaderScreen(
    initialSurahNumber: Int = 1,
    viewModel: WorshipViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val uiState by viewModel.uiState.collectAsState()
    val surahs = remember { QuranCatalog.surahs }

    val initialSurah = surahs.firstOrNull { it.number == initialSurahNumber } ?: surahs.first()
    val initialPageNum = remember(initialSurahNumber, uiState.hatimProgress) {
        val sIdx = surahs.indexOf(initialSurah)
        val endPage = if (sIdx >= 0 && sIdx < surahs.size - 1) surahs[sIdx + 1].startPage - 1 else 604
        val readPages = (initialSurah.startPage..endPage).filter { p -> uiState.hatimProgress.any { it.id == "page_$p" && it.isRead } }
        if (readPages.isNotEmpty()) {
            readPages.maxOrNull() ?: initialSurah.startPage
        } else {
            initialSurah.startPage
        }
    }.coerceIn(1, 604)
    val pagerState = rememberPagerState(initialPage = initialPageNum - 1, pageCount = { 604 })

    val currentPageNum = pagerState.currentPage + 1
    val isPageRead = uiState.hatimProgress.any { it.id == "page_$currentPageNum" && it.isRead }

    val parchmentColor = Color(0xFFFDFBF7)
    val goldAccent = Color(0xFFD4AF37)
    val textInkColor = Color(0xFF2C221E)
    val HusrevFontFamily = FontFamily(Font(R.font.amiri))

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(parchmentColor)
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        GradientHeader(
            title = strings.hatimReaderPageTitle(currentPageNum),
            onNavigateBack = onClose,
            gradientColors = listOf(Color(0xFF8B5CF6), Color(0xFF6D28D9), Color(0xFF5B21B6)),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(parchmentColor)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 80.dp)
            ) { pageIndex ->
                val pageNum = pageIndex + 1

                var pageVerses by remember(pageNum) { mutableStateOf<List<Pair<QuranSurah, List<QuranVerse>>>>(emptyList()) }
                var isLoading by remember(pageNum) { mutableStateOf(true) }

                LaunchedEffect(pageNum) {
                    isLoading = true
                    val list = QuranRepository.getVersesForPage(context, pageNum, "tr")
                    pageVerses = list
                    isLoading = false
                }

                val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction

                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp)
                        .graphicsLayer {
                            val absOffset = kotlin.math.abs(pageOffset).coerceIn(0f, 1f)
                            val scale = 0.88f + (1f - 0.88f) * (1f - absOffset)
                            scaleX = scale
                            scaleY = scale
                            rotationY = pageOffset * -25f
                            cameraDistance = 16f * density
                            alpha = 0.4f + (1f - 0.4f) * (1f - absOffset)
                        },
                    shape = RoundedCornerShape(16.dp),
                    color = parchmentColor,
                    border = BorderStroke(1.5.dp, goldAccent.copy(alpha = 0.5f)),
                    shadowElevation = 6.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Ornate Header Banner
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = goldAccent.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val firstSurah = pageVerses.firstOrNull()?.first
                                Text(
                                    text = firstSurah?.let { "Cüz ${it.juzNumber}" } ?: "Cüz 1",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF8B6B23),
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = pageVerses.joinToString(" • ") { "${it.first.nameArabic} (${QuranTranslations.getLocalizedSurahInfo(it.first.number, strings.languageCode).name})" },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = textInkColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.hatimReaderPageNumber(pageNum),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF8B6B23),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        if (isLoading) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = goldAccent)
                            }
                        } else {
                            // Vertical scrolling list of verses on this page
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp)
                            ) {
                                pageVerses.forEach { (surah, verses) ->
                                    item {
                                        Text(
                                            text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ\nسُورَةُ ${surah.nameArabic}",
                                            fontSize = 24.sp,
                                            fontFamily = HusrevFontFamily,
                                            textAlign = TextAlign.Center,
                                            color = Color(0xFF8B6B23),
                                            lineHeight = 36.sp,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 12.dp)
                                        )
                                    }
                                    items(verses) { verse ->
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            val annotatedVerse = buildAnnotatedString {
                                                append(verse.arabicText)
                                                append(" ")
                                                pushStyle(SpanStyle(fontSize = 18.sp, color = Color(0xFF8B6B23), fontFamily = HusrevFontFamily))
                                                append("﴿${verse.verseNumber}﴾")
                                                pop()
                                            }
                                            Text(
                                                text = annotatedVerse,
                                                fontSize = 32.sp,
                                                fontFamily = HusrevFontFamily,
                                                textAlign = TextAlign.Right,
                                                color = textInkColor,
                                                lineHeight = 56.sp,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Floating "Okundu" Button positioned at bottom center
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = {
                        viewModel.markPageAndPreviousRead(currentPageNum)
                    },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isPageRead) Color(0xFF2E7D32) else Color(0xFF1B5E20),
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .widthIn(min = 240.dp)
                ) {
                    Icon(
                        imageVector = if (isPageRead) Icons.Default.CheckCircle else Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isPageRead) strings.hatimReaderAlreadyRead else strings.hatimReaderMarkRead,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
