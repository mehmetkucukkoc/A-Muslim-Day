package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppStrings
import com.example.data.local.FavoriteEntity
import com.example.data.model.UserProfile
import com.example.ui.theme.AppStrings

enum class FavoriteCategoryTab(val id: String, val icon: ImageVector) {
    ALL("ALL", Icons.Default.AllInclusive),
    AYAH("AYAH", Icons.Default.MenuBook),
    HADITH("HADITH", Icons.Default.FormatQuote),
    DUA("DUA", Icons.Default.VolunteerActivism),
    TASBIHAT("TASBIHAT", Icons.Default.TouchApp),
    CEVSEN("CEVSEN", Icons.Default.Shield),
    ESMAUL_HUSNA("ESMAUL_HUSNA", Icons.Default.AutoAwesome);

    fun getTitle(strings: AppStrings): String = when (this) {
        ALL -> strings.favoritesTabAll
        AYAH -> strings.favoritesTabAyah
        HADITH -> strings.favoritesTabHadith
        DUA -> strings.favoritesTabDua
        TASBIHAT -> strings.favoritesTabTasbihat
        CEVSEN -> strings.favoritesTabCevsen
        ESMAUL_HUSNA -> strings.favoritesTabEsmaulHusna
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    favorites: List<FavoriteEntity>,
    userProfile: UserProfile,
    onRemoveFavorite: (id: Long) -> Unit,
    onOpenShareCard: (title: String, arabic: String, meaning: String, source: String) -> Unit,
    onOpenAuth: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    BackHandler(onBack = onClose)

    var selectedTab by remember { mutableStateOf(FavoriteCategoryTab.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    // Filter list
    val filteredFavorites = remember(favorites, selectedTab, searchQuery) {
        favorites.filter { fav ->
            val matchesTab = when (selectedTab) {
                FavoriteCategoryTab.ALL -> true
                FavoriteCategoryTab.AYAH -> fav.itemType == "AYAH"
                FavoriteCategoryTab.HADITH -> fav.itemType == "HADITH"
                FavoriteCategoryTab.DUA -> fav.itemType == "DUA"
                FavoriteCategoryTab.TASBIHAT -> fav.itemType == "TASBIHAT"
                FavoriteCategoryTab.CEVSEN -> fav.itemType == "CEVSEN"
                FavoriteCategoryTab.ESMAUL_HUSNA -> fav.itemType == "ESMAUL_HUSNA"
            }
            val matchesSearch = if (searchQuery.isBlank()) true else {
                fav.title.contains(searchQuery, ignoreCase = true) ||
                        fav.meaning.contains(searchQuery, ignoreCase = true) ||
                        fav.arabicText.contains(searchQuery, ignoreCase = true) ||
                        fav.source.contains(searchQuery, ignoreCase = true) ||
                        fav.category.contains(searchQuery, ignoreCase = true)
            }
            matchesTab && matchesSearch
        }
    }

    // Counts per category
    val counts = remember(favorites) {
        mapOf(
            FavoriteCategoryTab.ALL to favorites.size,
            FavoriteCategoryTab.AYAH to favorites.count { it.itemType == "AYAH" },
            FavoriteCategoryTab.HADITH to favorites.count { it.itemType == "HADITH" },
            FavoriteCategoryTab.DUA to favorites.count { it.itemType == "DUA" },
            FavoriteCategoryTab.TASBIHAT to favorites.count { it.itemType == "TASBIHAT" },
            FavoriteCategoryTab.CEVSEN to favorites.count { it.itemType == "CEVSEN" },
            FavoriteCategoryTab.ESMAUL_HUSNA to favorites.count { it.itemType == "ESMAUL_HUSNA" }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        GradientHeader(
            title = strings.favoritesTitle,
            onNavigateBack = onClose,
            gradientColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFFBBF24)),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            rightContent = {
                IconButton(
                    onClick = {
                        isSearchActive = !isSearchActive
                        if (!isSearchActive) searchQuery = ""
                    }
                ) {
                    Icon(
                        imageVector = if (isSearchActive) Icons.Default.Close else Icons.Default.Search,
                        contentDescription = if (isSearchActive) strings.close else strings.search,
                        tint = Color.White
                    )
                }
            }
        )
        if (isSearchActive) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.favoritesSearchPlaceholder) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            )
        }

                // Category Tabs Strip
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(FavoriteCategoryTab.values()) { tab ->
                        val isSelected = selectedTab == tab
                        val count = counts[tab] ?: 0

                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedTab = tab },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = tab.getTitle(strings),
                                        fontSize = 12.5.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (count > 0) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "($count)",
                                            fontSize = 11.sp,
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp)
                                )
                            },
                            shape = RoundedCornerShape(16.dp),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                selectedBorderColor = MaterialTheme.colorScheme.primary
                            )
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Guest Warning / Login card if user is not logged in
            if (!userProfile.isLoggedIn) {
                item(key = "guest_login_prompt") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CloudSync,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = strings.favoritesSyncTitle,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = strings.favoritesSyncDesc,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Button(
                                onClick = onOpenAuth,
                                shape = RoundedCornerShape(16.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(strings.favoritesLoginBtn, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (filteredFavorites.isEmpty()) {
                item(key = "empty_state") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = selectedTab.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (searchQuery.isNotBlank()) strings.favoritesNotFoundSearch
                                else java.lang.String.format(strings.favoritesEmptyCategory, selectedTab.getTitle(strings)),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = strings.favoritesEmptyHint,
                                fontSize = 12.5.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredFavorites,
                    key = { "${it.itemType}_${it.id}_${it.itemId}" }
                ) { item ->
                    FavoriteItemCard(
                        item = item,
                        strings = strings,
                        onRemove = { onRemoveFavorite(item.id) },
                        onShareCard = {
                            onOpenShareCard(
                                item.title,
                                item.arabicText,
                                item.meaning,
                                item.source.ifBlank { item.category }
                            )
                        },
                        onCopy = {
                            val copyContent = buildString {
                                appendLine("✨ ${item.title} ✨")
                                if (item.arabicText.isNotBlank()) {
                                    appendLine()
                                    appendLine(item.arabicText)
                                }
                                if (item.meaning.isNotBlank()) {
                                    appendLine()
                                    appendLine(item.meaning)
                                }
                                if (item.source.isNotBlank()) {
                                    appendLine()
                                    appendLine("📖 ${strings.favoritesSourceLabel} ${item.source}")
                                }
                                appendLine("📱 ${strings.appTitle}")
                            }
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText(item.title, copyContent))
                            Toast.makeText(context, strings.favoritesCopySuccess, Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FavoriteItemCard(
    item: FavoriteEntity,
    strings: AppStrings,
    onRemove: () -> Unit,
    onShareCard: () -> Unit,
    onCopy: () -> Unit
) {
    val (typeColor, typeBgColor, typeIcon, typeLabel) = when (item.itemType) {
        "AYAH" -> Quadruple(Color(0xFF047857), Color(0xFFD1FAE5), Icons.Default.MenuBook, strings.favoritesBadgeAyah)
        "HADITH" -> Quadruple(Color(0xFFB45309), Color(0xFFFEF3C7), Icons.Default.FormatQuote, strings.favoritesBadgeHadith)
        "DUA" -> Quadruple(Color(0xFF0284C7), Color(0xFFE0F2FE), Icons.Default.VolunteerActivism, strings.favoritesBadgeDua)
        "TASBIHAT" -> Quadruple(Color(0xFF7C3AED), Color(0xFFEDE9FE), Icons.Default.TouchApp, strings.favoritesBadgeTasbihat)
        "CEVSEN" -> Quadruple(Color(0xFF4338CA), Color(0xFFE0E7FF), Icons.Default.Shield, strings.favoritesBadgeCevsen)
        "ESMAUL_HUSNA" -> Quadruple(Color(0xFFBE185D), Color(0xFFFCE7F3), Icons.Default.AutoAwesome, strings.favoritesBadgeEsmaulHusna)
        else -> Quadruple(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer, Icons.Default.Bookmark, strings.favoritesBadgeDefault)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Top Bar: Badge & Remove button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = typeBgColor
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = typeIcon,
                            contentDescription = null,
                            tint = typeColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = typeLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = typeColor
                        )
                    }
                }

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = strings.favoritesRemoveFromFav,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = item.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Arabic Text if present
            if (item.arabicText.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = item.arabicText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Serif,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.End,
                        style = LocalTextStyle.current.copy(textDirection = TextDirection.Rtl),
                        lineHeight = 32.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }

            // Meaning / Description
            if (item.meaning.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = item.meaning,
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Source / Reference
            if (item.source.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MenuBook,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = item.source,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), thickness = 0.8.dp)
            Spacer(modifier = Modifier.height(8.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Copy Button
                OutlinedButton(
                    onClick = onCopy,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.copy, fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Islamic Share Story Card Button
                Button(
                    onClick = onShareCard,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.favoritesShareVisualCard, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
