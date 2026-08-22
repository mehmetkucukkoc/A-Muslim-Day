package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppStrings
import com.example.util.DetailedDuaItem
import com.example.util.DuaCatalog
import com.example.util.DuaTimeType

@Composable
fun DuasAndResourcesScreen(
    initialSearchQuery: String = "",
    initialCategory: String = "Tümü",
    initialDuaId: String? = null,
    onOpenZikirmatik: ((dhikrTitle: String) -> Unit)? = null,
    onShare: (String, String, String) -> Unit,
    favoriteIds: Set<String> = emptySet(),
    customDuas: List<DetailedDuaItem> = emptyList(),
    onToggleFavorite: (id: String, title: String, arabic: String, meaning: String, source: String, category: String) -> Unit = { _, _, _, _, _, _ -> },
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val categories = remember(strings) {
        listOf(
            strings.duaCatAll,
            strings.duaCatOneDay,
            strings.duaCatTevbe,
            strings.duaCatSabah,
            strings.duaCatAksam,
            strings.duaCatQuran,
            strings.duaCatHadith,
            strings.duaCatNamaz,
            strings.duaCatShifa,
            strings.duaCatDaily,
            strings.duaCatCustom
        )
    }

    var searchQuery by remember(initialSearchQuery) { mutableStateOf(initialSearchQuery) }
    var selectedCategoryFilter by remember(strings, initialCategory) {
        mutableStateOf(
            when (initialCategory) {
                "Bir Günüm Duaları", strings.duaCatOneDay -> strings.duaCatOneDay
                "Tevbe & İstiğfar", strings.duaCatTevbe -> strings.duaCatTevbe
                "Sabah Duaları", strings.duaCatSabah -> strings.duaCatSabah
                "Akşam Duaları", strings.duaCatAksam -> strings.duaCatAksam
                "Kur'an'dan Dualar", strings.duaCatQuran -> strings.duaCatQuran
                "Hadis Duaları", strings.duaCatHadith -> strings.duaCatHadith
                "Namaz Duaları", strings.duaCatNamaz -> strings.duaCatNamaz
                "Şifa & Sığınma", strings.duaCatShifa -> strings.duaCatShifa
                "Günlük İhtiyaç", strings.duaCatDaily -> strings.duaCatDaily
                "Özel Dualarım", strings.duaCatCustom -> strings.duaCatCustom
                else -> strings.duaCatAll
            }
        )
    }
    var localShareData by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    val allDuas = DuaCatalog.allDuas + customDuas

    val filteredDuas = remember(searchQuery, selectedCategoryFilter, allDuas, strings) {
        allDuas.filter { dua ->
            val trans = strings.duaTranslations[dua.id]
            val worshipTrans = strings.worshipTranslations[dua.id.removePrefix("cat_")]
            val title = if (dua.id.startsWith("custom_")) dua.title else (trans?.title ?: worshipTrans?.title ?: dua.title)
            val subCategory = if (dua.id.startsWith("custom_")) dua.subCategory else (trans?.subCategory ?: dua.subCategory)
            val pronunciation = if (dua.id.startsWith("custom_")) dua.turkish else (trans?.turkish ?: dua.turkish)
            val meaning = if (dua.id.startsWith("custom_")) dua.meaning else (trans?.meaning ?: worshipTrans?.meaning ?: dua.meaning)
            val source = if (dua.id.startsWith("custom_")) dua.source else (trans?.source ?: worshipTrans?.description ?: dua.source)
            val virtue = if (dua.id.startsWith("custom_")) (dua.virtue ?: "") else (trans?.virtue ?: worshipTrans?.virtueOrHadith ?: dua.virtue ?: "")

            val matchesCategory = when (selectedCategoryFilter) {
                strings.duaCatAll, "Tümü", "All", "الكل", "Semua", "تمام" -> true
                strings.duaCatOneDay, "Bir Günüm Duaları" -> dua.subCategory == "Bir Günüm Duaları" || dua.id.startsWith("cat_")
                strings.duaCatTevbe, "Tevbe & İstiğfar" -> dua.title.contains("İstiğfar", ignoreCase = true) ||
                        dua.title.contains("Tevbe", ignoreCase = true) ||
                        title.contains("İstiğfar", ignoreCase = true) ||
                        title.contains("Istighfar", ignoreCase = true) ||
                        title.contains("Repentance", ignoreCase = true) ||
                        title.contains("استغفار", ignoreCase = true) ||
                        title.contains("Taubat", ignoreCase = true) ||
                        title.contains("توبہ", ignoreCase = true) ||
                        dua.id.contains("istigfar", ignoreCase = true)
                strings.duaCatSabah, "Sabah Duaları" -> dua.title.contains("Sabah", ignoreCase = true) ||
                        dua.subCategory.contains("Sabah", ignoreCase = true) ||
                        title.contains("Morning", ignoreCase = true) ||
                        title.contains("الصباح", ignoreCase = true) ||
                        title.contains("Pagi", ignoreCase = true) ||
                        title.contains("صبح", ignoreCase = true) ||
                        dua.id.contains("sabah") || dua.id.contains("uyanis")
                strings.duaCatAksam, "Akşam Duaları" -> dua.title.contains("Akşam", ignoreCase = true) ||
                        dua.subCategory.contains("Akşam", ignoreCase = true) ||
                        title.contains("Evening", ignoreCase = true) ||
                        title.contains("المساء", ignoreCase = true) ||
                        title.contains("Sore", ignoreCase = true) ||
                        title.contains("شام", ignoreCase = true) ||
                        dua.id.contains("uyku") || dua.id.contains("aksam")
                strings.duaCatQuran, "Kur'an'dan Dualar" -> dua.subCategory.contains("Ayet", ignoreCase = true) ||
                        dua.subCategory.contains("Kur'an", ignoreCase = true) ||
                        dua.source.contains("Suresi", ignoreCase = true) ||
                        dua.source.contains("Surah", ignoreCase = true) ||
                        dua.source.contains("سورة", ignoreCase = true) ||
                        dua.source.contains("QS.", ignoreCase = true) ||
                        dua.id.startsWith("d_nuh") || dua.id.startsWith("a_ay_basi") ||
                        dua.id.startsWith("y_mirac") || dua.id.startsWith("d_yunus") ||
                        dua.id.startsWith("d_yolculuk") || dua.id.startsWith("d_zihin") ||
                        dua.id.startsWith("d_ana_baba")
                strings.duaCatHadith, "Hadis Duaları" -> dua.subCategory.contains("Hadis", ignoreCase = true) ||
                        dua.subCategory.contains("Sünnet", ignoreCase = true) ||
                        dua.source.contains("Buhârî", ignoreCase = true) ||
                        dua.source.contains("Bukhari", ignoreCase = true) ||
                        dua.source.contains("Müslim", ignoreCase = true) ||
                        dua.source.contains("Muslim", ignoreCase = true) ||
                        dua.source.contains("Tirmizî", ignoreCase = true) ||
                        dua.source.contains("Tirmidhi", ignoreCase = true) ||
                        dua.source.contains("رواه", ignoreCase = true)
                strings.duaCatNamaz, "Namaz Duaları" -> dua.subCategory.contains("Namaz", ignoreCase = true) ||
                        dua.subCategory.contains("Tesbihat", ignoreCase = true) ||
                        dua.id.contains("ezan") || dua.id.contains("abdest") || dua.id.contains("cami")
                strings.duaCatShifa, "Şifa & Sığınma" -> dua.title.contains("Şifa", ignoreCase = true) ||
                        dua.subCategory.contains("Sığınma", ignoreCase = true) ||
                        dua.subCategory.contains("Korunma", ignoreCase = true) ||
                        title.contains("Healing", ignoreCase = true) ||
                        title.contains("Protection", ignoreCase = true) ||
                        title.contains("شفاء", ignoreCase = true) ||
                        title.contains("حفظ", ignoreCase = true) ||
                        title.contains("Syifa", ignoreCase = true) ||
                        title.contains("شفا", ignoreCase = true) ||
                        dua.id.contains("sifa") || dua.id.contains("nazar") || dua.id.contains("sikinti")
                strings.duaCatDaily, "Günlük İhtiyaç" -> dua.timeType == DuaTimeType.GUNLUK || dua.timeType == DuaTimeType.DURUMSAL
                strings.duaCatCustom, "Özel Dualarım" -> dua.subCategory == "Özel Dualarım" || dua.id.startsWith("custom_")
                else -> true
            }

            val matchesSearch = searchQuery.isBlank() ||
                    dua.title.contains(searchQuery, ignoreCase = true) ||
                    title.contains(searchQuery, ignoreCase = true) ||
                    dua.turkish.contains(searchQuery, ignoreCase = true) ||
                    pronunciation.contains(searchQuery, ignoreCase = true) ||
                    dua.meaning.contains(searchQuery, ignoreCase = true) ||
                    meaning.contains(searchQuery, ignoreCase = true) ||
                    dua.arabic.contains(searchQuery, ignoreCase = true) ||
                    dua.subCategory.contains(searchQuery, ignoreCase = true) ||
                    subCategory.contains(searchQuery, ignoreCase = true) ||
                    virtue.contains(searchQuery, ignoreCase = true) ||
                    source.contains(searchQuery, ignoreCase = true)

            matchesCategory && matchesSearch
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 14.dp)
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        GradientHeader(
            title = strings.gridDuas,
            onNavigateBack = onNavigateBack,
            gradientColors = listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF2563EB))
        )
        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = {
                Text(
                    text = strings.duaSearchPlaceholder,
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = strings.duaSearch,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { searchQuery = "" }) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.duaClear,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Category Filter Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            categories.forEach { category ->
                val isSelected = selectedCategoryFilter == category
                Surface(
                    onClick = { selectedCategoryFilter = category },
                    shape = RoundedCornerShape(16.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                    ),
                    shadowElevation = if (isSelected) 1.dp else 0.dp
                ) {
                    Text(
                        text = category,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Duas List
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "$selectedCategoryFilter (${filteredDuas.size} ${strings.duaCountSuffix})",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            items(filteredDuas, key = { it.id }) { dua ->
                EnhancedDuaCard(
                    dua = dua,
                    isFavorite = dua.id in favoriteIds,
                    onToggleFavorite = {
                        val trans = strings.duaTranslations[dua.id]
                        val worshipTrans = strings.worshipTranslations[dua.id.removePrefix("cat_")]
                        val title = if (dua.id.startsWith("custom_")) dua.title else (trans?.title ?: worshipTrans?.title ?: dua.title)
                        val meaning = if (dua.id.startsWith("custom_")) dua.meaning else (trans?.meaning ?: worshipTrans?.meaning ?: dua.meaning.ifBlank { dua.turkish })
                        val source = if (dua.id.startsWith("custom_")) dua.source else (trans?.source ?: worshipTrans?.description ?: dua.source)
                        val category = if (dua.id.startsWith("custom_")) dua.subCategory else (trans?.subCategory ?: dua.subCategory)
                        onToggleFavorite(
                            dua.id,
                            title,
                            dua.arabic,
                            meaning,
                            source,
                            category
                        )
                    },
                    onOpenZikirmatik = onOpenZikirmatik,
                    onShare = { content, title, source ->
                        localShareData = Triple(content, title, source)
                        onShare(content, title, source)
                    }
                )
            }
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
}

@Composable
fun EnhancedDuaCard(
    dua: DetailedDuaItem,
    isFavorite: Boolean = false,
    onToggleFavorite: () -> Unit = {},
    onOpenZikirmatik: ((dhikrTitle: String) -> Unit)? = null,
    onShare: (String, String, String) -> Unit
) {
    val strings = LocalAppStrings.current
    val duaTrans = strings.duaTranslations[dua.id]
    val worshipTrans = strings.worshipTranslations[dua.id.removePrefix("cat_")]
    val displayTitle = if (dua.id.startsWith("custom_")) dua.title else (duaTrans?.title ?: worshipTrans?.title ?: dua.title)
    val displaySubCategory = if (dua.id.startsWith("custom_")) dua.subCategory else (duaTrans?.subCategory ?: dua.subCategory)
    val displayPronunciation = if (dua.id.startsWith("custom_")) dua.turkish else (duaTrans?.turkish ?: dua.turkish)
    val displayMeaning = if (dua.id.startsWith("custom_")) dua.meaning else (duaTrans?.meaning ?: worshipTrans?.meaning ?: dua.meaning)
    val displaySource = if (dua.id.startsWith("custom_")) dua.source else (duaTrans?.source ?: worshipTrans?.description ?: dua.source)
    val displayVirtue = if (dua.id.startsWith("custom_")) (dua.virtue ?: "") else (duaTrans?.virtue ?: worshipTrans?.virtueOrHadith ?: dua.virtue ?: "")

    val context = LocalContext.current
    var isExpanded by remember { mutableStateOf(false) }
    var chantCount by remember { mutableIntStateOf(0) }
    val isIstigfarOrZikir = displayTitle.contains("İstiğfar", ignoreCase = true) ||
            displayTitle.contains("Istighfar", ignoreCase = true) ||
            displayTitle.contains("استغفار", ignoreCase = true) ||
            displayTitle.contains("Tevbe", ignoreCase = true) ||
            displayTitle.contains("Taubat", ignoreCase = true) ||
            displayTitle.contains("توبہ", ignoreCase = true) ||
            displaySubCategory.contains("İstiğfar", ignoreCase = true) ||
            displaySubCategory.contains("Istighfar", ignoreCase = true) ||
            displaySubCategory.contains("Zikir", ignoreCase = true) ||
            displaySubCategory.contains("Dhikr", ignoreCase = true) ||
            dua.id.contains("istigfar", ignoreCase = true)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.5.dp,
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { isExpanded = !isExpanded }
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = displaySubCategory,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = if (isFavorite) strings.duaRemoveFavorite else strings.duaAddFavorite,
                            tint = if (isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    val copyMsg = strings.duaCopied
                    IconButton(
                        onClick = {
                            val clip = "$displayTitle\n\n${dua.arabic}\n\n$displayPronunciation\n\n${strings.duaMeaningLabel} $displayMeaning\n\n${strings.duaSourceLabel}: $displaySource"
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Dua", clip))
                            Toast.makeText(context, copyMsg, Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = strings.duaCopy,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    IconButton(
                        onClick = {
                            val shareContent = "${dua.arabic}\n\n$displayPronunciation\n\n$displayMeaning"
                            onShare(shareContent, displayTitle, displaySource)
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = strings.duaShare,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Arabic text
            if (dua.arabic.isNotBlank()) {
                Text(
                    text = dua.arabic,
                    fontSize = 18.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                    lineHeight = 30.sp,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            // Pronunciation / Reading
            if (displayPronunciation.isNotBlank()) {
                Text(
                    text = displayPronunciation,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    lineHeight = 19.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Meaning
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.background,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = strings.duaMeaningLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = displayMeaning,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 18.sp
                    )
                }
            }

            // Virtue & Source (when present)
            if (displayVirtue.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = displayVirtue,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Istighfar / Dhikr counter
            if (isIstigfarOrZikir) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.TouchApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (displayTitle.contains("İstiğfar", ignoreCase = true) ||
                                    displayTitle.contains("Istighfar", ignoreCase = true) ||
                                    displayTitle.contains("استغفار", ignoreCase = true)
                                ) strings.actionPerformIstighfar else strings.actionPerformDhikr,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            if (chantCount > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ) {
                                    Text(
                                        text = String.format(strings.duaChantedCount, chantCount),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Button(
                                onClick = { chantCount++ },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(30.dp)
                            ) {
                                Text(
                                    text = if (chantCount == 0) strings.duaChantOnce else "+1 ($chantCount)",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            if (onOpenZikirmatik != null) {
                                OutlinedButton(
                                    onClick = { onOpenZikirmatik(displayTitle) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimaryContainer),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text(
                                        text = strings.duaOpenInDhikr,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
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
