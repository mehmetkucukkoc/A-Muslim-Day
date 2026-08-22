package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.ui.theme.*
import com.example.util.CevsenCatalog
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CevsenReaderScreen(
    onClose: (() -> Unit)? = null,
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (id: String, title: String, arabic: String, meaning: String, source: String, category: String) -> Unit = { _, _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val strings = com.example.ui.theme.LocalAppStrings.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    if (onClose != null) {
        androidx.activity.compose.BackHandler(onBack = onClose)
    }

    val babs = remember(strings.languageCode) { CevsenCatalog.getBabs(strings) }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { babs.size })
    val currentBab = babs.getOrNull(pagerState.currentPage) ?: babs.first()

    var showBabListModal by remember { mutableStateOf(false) }
    var babSearchQuery by remember { mutableStateOf("") }
    var fontSizeMultiplier by remember { mutableFloatStateOf(1.0f) }
    var shareDialogData by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = strings.cevsenTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = String.format(strings.cevsenBabSubtitle, currentBab.babNumber),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                },
                navigationIcon = {
                    if (onClose != null) {
                        IconButton(onClick = onClose) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = strings.back,
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                },
                actions = {
                    // Bâb Seçici Butonu
                    IconButton(onClick = { showBabListModal = true }) {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = strings.cevsenBabList,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }

                    // Yazı Boyutu Ayarı
                    IconButton(onClick = {
                        fontSizeMultiplier = when (fontSizeMultiplier) {
                            1.0f -> 1.15f
                            1.15f -> 1.3f
                            1.3f -> 0.9f
                            else -> 1.0f
                        }
                    }) {
                        Icon(
                            imageVector = Icons.Default.FormatSize,
                            contentDescription = strings.cevsenFontSize,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.surface)
        ) {
            // ÜST BÂB GEÇİŞ VE NAVİGASYON ÇUBUĞU
            val currentPage = pagerState.currentPage
            val hasPrev = currentPage > 0
            val hasNext = currentPage < babs.size - 1
            val prevBab = if (hasPrev) babs[currentPage - 1] else null
            val nextBab = if (hasNext) babs[currentPage + 1] else null

            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Önceki Bâb Butonu
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (hasPrev) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f) else Color.Transparent,
                        modifier = Modifier
                            .weight(1.1f)
                            .height(38.dp)
                            .clickable(enabled = hasPrev) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(currentPage - 1)
                                }
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowBack,
                                contentDescription = strings.cevsenPrevBab,
                                tint = if (hasPrev) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = prevBab?.title?.substringBefore(" •") ?: strings.firstBab,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasPrev) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Ortadaki Bâb İndikatörü
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        modifier = Modifier
                            .padding(horizontal = 6.dp)
                            .clickable { showBabListModal = true }
                    ) {
                        Text(
                            text = String.format(strings.cevsenBabCounter, currentPage + 1),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    // Sonraki Bâb Butonu
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (hasNext) MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f) else Color.Transparent,
                        modifier = Modifier
                            .weight(1.1f)
                            .height(38.dp)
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
                                text = nextBab?.title?.substringBefore(" •") ?: strings.lastBab,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (hasNext) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.ArrowForward,
                                contentDescription = strings.cevsenNextBab,
                                tint = if (hasNext) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // BÂB İÇERİKLERİ PAGER (YATAY KAYDIRMA)
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIndex ->
                val bab = babs[pageIndex]
                val listState = rememberLazyListState()

                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 48.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // BÂB BAŞLIĞI VE HIZLI EYLEMLER
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = String.format(strings.cevsenBabHeaderTitle, bab.babNumber),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        letterSpacing = 1.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = bab.title,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontSize = (18 * fontSizeMultiplier).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // HIZLI EYLEM BUTONLARI (FAVORİ / KOPYALA / PAYLAŞ)
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val cevsenFavId = "cevsen_bab_${bab.babNumber}"
                                    val isFav = cevsenFavId in favoriteIds

                                    // Favori
                                    OutlinedButton(
                                        onClick = {
                                            onToggleFavorite(
                                                cevsenFavId,
                                                String.format(strings.cevsenShareTitle, bab.babNumber),
                                                bab.arabicBody,
                                                "${bab.turkishMeaning}\n\n${bab.refrainTurkishMeaning}",
                                                String.format(strings.cevsenCardSource, bab.title),
                                                strings.cevsenFavoriteCategory
                                            )
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, if (isFav) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.5f)),
                                        colors = if (isFav) ButtonDefaults.outlinedButtonColors(containerColor = Color(0xFFFEF3C7)) else ButtonDefaults.outlinedButtonColors(),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = if (isFav) strings.favoriteRemoved else strings.favoriteAdded,
                                            tint = if (isFav) Color(0xFFD97706) else MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isFav) strings.favorite else strings.favorite,
                                            fontSize = 11.5.sp,
                                            fontWeight = if (isFav) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isFav) Color(0xFF92400E) else MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    }

                                    // Kopyala
                                    OutlinedButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            val clip = ClipData.newPlainText(
                                                String.format(strings.cevsenShareTitle, bab.babNumber),
                                                "${bab.title}\n\n${bab.arabicBody}\n\n${bab.refrainArabic}\n\n${strings.cevsenReadingSectionTitle}:\n${bab.turkishReading}\n\n${bab.refrainTurkishReading}\n\n${strings.cevsenMeaningSectionTitle}:\n${bab.turkishMeaning}\n\n${bab.refrainTurkishMeaning}"
                                            )
                                            clipboard.setPrimaryClip(clip)
                                            Toast.makeText(context, String.format(strings.cevsenCopySuccess, bab.babNumber), Toast.LENGTH_SHORT).show()
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.5f)),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = strings.copy,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.copy, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }

                                    // Paylaş
                                    OutlinedButton(
                                        onClick = {
                                            val shareContent = "${bab.arabicBody}\n\n${bab.refrainArabic}\n\n${bab.turkishMeaning}\n\n${bab.refrainTurkishMeaning}"
                                            shareDialogData = Triple(
                                                shareContent,
                                                String.format(strings.cevsenShareTitle, bab.babNumber),
                                                String.format(strings.cevsenCardSource, bab.title)
                                            )
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.5f)),
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Share,
                                            contentDescription = strings.share,
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(strings.share, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    }
                                }
                            }
                        }
                    }

                    // ARAPÇA ORİJİNAL ESMÂ METNİ (ARDIŞIK VE AKICI PARAGRAF DÜZENİ)
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.2f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.cevsenArabicSectionTitle,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = strings.cevsenOriginalTextBadge,
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))

                                // Ayet ayraçlarıyla bezenmiş akıcı ve ardışık Arapça metin
                                val onSecondaryContainerColor = MaterialTheme.colorScheme.onSecondaryContainer
                                val annotatedArabic = remember(bab.arabicBody, onSecondaryContainerColor) {
                                    buildAnnotatedString {
                                        val parts = bab.arabicBody.split("۝")
                                        parts.forEachIndexed { index, part ->
                                            append(part)
                                            if (index < parts.size - 1) {
                                                withStyle(
                                                    SpanStyle(
                                                        color = onSecondaryContainerColor,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                ) {
                                                    append(" ۝ ")
                                                }
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = annotatedArabic,
                                    fontSize = (22 * fontSizeMultiplier).sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Right,
                                    lineHeight = (38 * fontSizeMultiplier).sp,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(modifier = Modifier.height(16.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.15f))
                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = strings.cevsenRefrainLabel,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.35f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = bab.refrainArabic,
                                        fontSize = (19 * fontSizeMultiplier).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        textAlign = TextAlign.Right,
                                        lineHeight = (34 * fontSizeMultiplier).sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // OKUNUŞ / TELAFFUZ (LATİN HARFLERİYLE ARDIŞIK PARAGRAF)
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.15f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.cevsenReadingSectionTitle,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Icon(
                                        imageVector = Icons.Default.Translate,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Ardışık, satır dolunca alta geçen okunuş
                                Text(
                                    text = bab.turkishReading,
                                    fontSize = (15 * fontSizeMultiplier).sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = (25 * fontSizeMultiplier).sp,
                                    fontWeight = FontWeight.Medium
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.15f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = strings.pronunciationLabel,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.2f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = bab.refrainTurkishReading,
                                        fontSize = (14 * fontSizeMultiplier).sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        textAlign = TextAlign.Start,
                                        lineHeight = (22 * fontSizeMultiplier).sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // MEÂLİ VE AÇIKLAMASI (ARDIŞIK AKICI METİN)
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            shadowElevation = 2.dp,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.cevsenMeaningSectionTitle,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = strings.cevsenMeaningBadge,
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))

                                // Ardışık Meali
                                Text(
                                    text = bab.turkishMeaning,
                                    fontSize = (14.5 * fontSizeMultiplier).sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = (24 * fontSizeMultiplier).sp,
                                    fontWeight = FontWeight.Normal
                                )

                                Spacer(modifier = Modifier.height(14.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.15f))
                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    text = strings.cevsenRefrainMeaningLabel,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = bab.refrainTurkishMeaning,
                                        fontSize = (14 * fontSizeMultiplier).sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        textAlign = TextAlign.Start,
                                        lineHeight = (22 * fontSizeMultiplier).sp,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp)
                                    )
                                }
                            }
                        }
                    }

                    // BÂB ALT DUALARI VE SON BİLGİ
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = strings.cevsenDescriptionQuote,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 17.sp,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.cevsenDuaAcceptance,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // BÂB LİSTESİ MODAL DİYALOĞU (1..100 HIZLI ERİŞİM)
    if (showBabListModal) {
        Dialog(onDismissRequest = { showBabListModal = false }) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.85f)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.cevsenModalTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        IconButton(onClick = { showBabListModal = false }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = strings.close,
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = babSearchQuery,
                        onValueChange = { babSearchQuery = it },
                        placeholder = { Text(strings.cevsenModalSearchPlaceholder) },
                        leadingIcon = {
                            Icon(imageVector = Icons.Default.Search, contentDescription = strings.search)
                        },
                        trailingIcon = {
                            if (babSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { babSearchQuery = "" }) {
                                    Icon(imageVector = Icons.Default.Clear, contentDescription = strings.clear)
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val filteredBabs = remember(babSearchQuery, babs) {
                        if (babSearchQuery.isBlank()) babs
                        else {
                            babs.filter {
                                it.babNumber.toString() == babSearchQuery.trim() ||
                                        it.title.contains(babSearchQuery, ignoreCase = true) ||
                                        it.turkishReading.contains(babSearchQuery, ignoreCase = true) ||
                                        it.turkishMeaning.contains(babSearchQuery, ignoreCase = true)
                            }
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 65.dp),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredBabs, key = { it.babNumber }) { b ->
                            val isSelected = b.babNumber == currentBab.babNumber
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                                border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.onSecondaryContainer) else null,
                                modifier = Modifier
                                    .height(55.dp)
                                    .clickable {
                                        showBabListModal = false
                                        coroutineScope.launch {
                                            pagerState.animateScrollToPage(b.babNumber - 1)
                                        }
                                    }
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "${b.babNumber}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = strings.cevsenBabShortLabel,
                                        fontSize = 10.sp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (shareDialogData != null) {
        ShareCardDialog(
            content = shareDialogData!!.first,
            title = shareDialogData!!.second,
            source = shareDialogData!!.third,
            onDismiss = { shareDialogData = null }
        )
    }
}
