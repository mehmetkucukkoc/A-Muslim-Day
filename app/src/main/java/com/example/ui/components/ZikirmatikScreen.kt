package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DhikrEntity
import com.example.data.local.KazaEntity
import com.example.ui.theme.*
import com.example.ui.theme.LocalAppStrings
import com.example.util.DhikrDefinition
import com.example.util.IslamicDataCatalog
import com.example.util.DhikrTranslations


@Composable
fun ZikirmatikScreen(
    inputDhikrs: List<DhikrEntity>,
    onIncrement: (DhikrEntity) -> Unit,
    onDecrement: (DhikrEntity) -> Unit,
    onReset: (DhikrEntity) -> Unit,
    onAddCustomDhikr: (title: String, arabic: String, meaning: String, target: Int) -> Unit = { _, _, _, _ -> },
    onUpdateDhikr: (DhikrEntity) -> Unit = {},
    onDeleteDhikr: (DhikrEntity) -> Unit = {},
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
        var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var expandedDhikrKey by remember { mutableStateOf<String?>(null) }

    // Dialog & Interactive Tasbih States
    var showAddCustomDialog by remember { mutableStateOf(false) }
    var editingTargetDhikr by remember { mutableStateOf<DhikrEntity?>(null) }
    var interactiveTasbihDhikr by remember { mutableStateOf<DhikrEntity?>(null) }

    // Audio & Haptic Toggle States
    var isAudioGlobalEnabled by remember { mutableStateOf(true) }
    var isHapticGlobalEnabled by remember { mutableStateOf(true) }

    val context = LocalContext.current
    val strings = LocalAppStrings.current


    // Map rich metadata from catalog
    val catalogMap = remember {
        IslamicDataCatalog.defaultDhikrs.associateBy { it.key }
    

    }
    val userLanguage = when(strings) {
        is com.example.ui.theme.EnglishStrings -> "en"
        is com.example.ui.theme.ArabicStrings -> "ar"
        is com.example.ui.theme.IndonesianStrings -> "id"
        is com.example.ui.theme.UrduStrings -> "ur"
        else -> "tr"
    
    }
    val dhikrs = remember(inputDhikrs, userLanguage) {
        inputDhikrs.map { entity ->
            val loc = DhikrTranslations.getLocalizedDhikr(entity.dhikrKey, userLanguage)
            if (loc != null) {
                entity.copy(
                    title = loc.title,
                    meaning = loc.meaning
                )
            }
             else entity
        
    
    
    // Dynamic list combining database entities and catalog definitions
        }
    }
    val displayList = remember(dhikrs, searchQuery, selectedCategory) {
        val allDhikrItems = if (dhikrs.isNotEmpty()) {
            dhikrs
        }
         else {
            IslamicDataCatalog.defaultDhikrs.map { def ->
                DhikrEntity(
                    dhikrKey = def.key,
                    title = def.title,
                    arabicText = def.arabic,
                    meaning = def.meaning,
                    count = 0,
                    target = def.target,
                    totalEver = 0
                )
            
        

            }
        }
        allDhikrItems.filter { dhikr ->
            val meta = catalogMap[dhikr.dhikrKey]
            val locDhikr = DhikrTranslations.getLocalizedDhikr(dhikr.dhikrKey, userLanguage)
            val isCustomItem = dhikr.dhikrKey.startsWith("custom_")
            val customCatLabel = strings.tasbihAddCustomTitle.split(" ").firstOrNull() ?: "Custom"
            val itemCategory = if (isCustomItem) customCatLabel else (locDhikr?.category ?: meta?.category ?: "General")
            
            val categoryMatch = selectedCategory == null || 
                    (selectedCategory == customCatLabel && isCustomItem) ||
                    (selectedCategory != customCatLabel && itemCategory == selectedCategory)

            val queryMatch = searchQuery.trim().isEmpty() ||
                    dhikr.title.contains(searchQuery, ignoreCase = true) ||
                    dhikr.meaning.contains(searchQuery, ignoreCase = true) ||
                    (meta?.turkish?.contains(searchQuery, ignoreCase = true) == true) ||
                    (meta?.virtue?.contains(searchQuery, ignoreCase = true) == true)
            categoryMatch && queryMatch
        
    

    // Unique Categories
        }
    }
    val categories = remember(dhikrs, userLanguage) {
        val hasCustom = dhikrs.any { it.dhikrKey.startsWith("custom_") }
        val customCatLabel = strings.tasbihAddCustomTitle.split(" ").firstOrNull() ?: "Custom"
        val allLabel = strings.allCategory
        val baseCategories = listOf(allLabel) + dhikrs.filter { !it.dhikrKey.startsWith("custom_") }.map { DhikrTranslations.getLocalizedDhikr(it.dhikrKey, userLanguage)?.category ?: "" }.distinct()
        if (hasCustom) baseCategories + listOf(customCatLabel) else baseCategories
    

    }
    val totalDhikrCount = remember(dhikrs) {
        dhikrs.sumOf { it.count.toLong() }
    

    }
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Header: Zikirmatik Title & Özel Zikir Ekle Button Only
            item(key = "header_section") {
                Spacer(modifier = Modifier.height(2.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFF065F46),
                                        Color(0xFF047857),
                                        Color(0xFF059669)
                                    )
                                )
                            )
                            .padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(onClick = onNavigateBack, modifier = Modifier.size(28.dp).padding(end = 6.dp)) {
                                    Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                                }
                                Text(
                                    text = strings.tasbihScreenTitle,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                color = Color.White
                            )
                            } // Close the inner Row

                            Button(
                                onClick = { showAddCustomDialog = true },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.tasbihAddCustom,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }
            
            // 2. Search Bar
                item(key = "search_bar") {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        placeholder = {
                            Text(
                                strings.search,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = strings.search,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = strings.clear,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface
                        )
                    )
                }

                // 3. Category Filter Chips
                item(key = "category_filters") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        items(categories) { cat ->
                            val allLabel = strings.allCategory
                            val isSelected = if (cat == allLabel) selectedCategory == null else selectedCategory == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedCategory = if (cat == allLabel) null else cat
                                },
                                label = {
                                    Text(
                                        text = cat,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                        }
                    }
                }

                // 4. Dhikr Cards List
                if (displayList.isEmpty()) {
                    item(key = "empty_state") {
                        EmptyStateComponent(
                            icon = Icons.Default.SearchOff,
                            title = strings.tasbihNoResults,
                            description = "Aradığınız kriterlere uygun zikir bulunamadı.",
                            modifier = Modifier.padding(vertical = 24.dp),
                            actionButton = {
                                Button(
                                    onClick = { showAddCustomDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.tasbihAddCustomTitle)
                                }
                            }
                        )
                    }
                } else {
                    items(
                        items = displayList,
                        key = { it.dhikrKey }
                    ) { dhikr ->
                        val meta = catalogMap[dhikr.dhikrKey]
                        val isExpanded = expandedDhikrKey == dhikr.dhikrKey
                        val isCustomItem = dhikr.dhikrKey.startsWith("custom_")

                        DhikrListItemCard(
                            dhikr = dhikr,
                            meta = meta,
                            isCustomItem = isCustomItem,
                            isExpanded = isExpanded,
                            onToggleExpand = {
                                expandedDhikrKey = if (isExpanded) null else dhikr.dhikrKey
                            },
                            onReset = {
                                onReset(dhikr)
                                triggerHapticDhikr(context, 0, dhikr.target, isHapticGlobalEnabled)
                            },
                            onOpenInteractiveTasbih = {
                                interactiveTasbihDhikr = dhikr
                            },
                            onEditTarget = {
                                editingTargetDhikr = dhikr
                            },
                            onDelete = {
                                onDeleteDhikr(dhikr)
                            }
                        )
                    }
                }
                
                item(key = "bottom_spacer") {
                    Spacer(modifier = Modifier.height(28.dp))
                }
            }
        }
        
        if (showAddCustomDialog) {
        AddCustomDhikrDialog(
            onDismiss = { showAddCustomDialog = false },
            onConfirm = { title, arabic, meaning, target ->
                onAddCustomDhikr(title, arabic, meaning, target)
                showAddCustomDialog = false
            
        }
        )
    

    // --- Edit Target Dialog ---
    }
    editingTargetDhikr?.let { dhikrToEdit ->
        EditDhikrTargetDialog(
            dhikr = dhikrToEdit,
            onDismiss = { editingTargetDhikr = null },
            onSaveTarget = { newTarget ->
                onUpdateDhikr(dhikrToEdit.copy(target = newTarget))
                editingTargetDhikr = null
            
        }
        )
    

    // --- Interactive Real Tasbih Full Modal ---
    }
    interactiveTasbihDhikr?.let { activeDhikr ->
        // Find current live state from dhikrs
        val liveDhikr = dhikrs.find { it.dhikrKey == activeDhikr.dhikrKey } ?: activeDhikr
        InteractiveTasbihModal(
            dhikr = liveDhikr,
            onIncrement = { onIncrement(liveDhikr) },
            onDecrement = { onDecrement(liveDhikr) },
            onReset = { onReset(liveDhikr) },
            onDismiss = { interactiveTasbihDhikr = null }
        )
    
}

}
@Composable
private fun DhikrListItemCard(
    dhikr: DhikrEntity,
    meta: DhikrDefinition?,
    isCustomItem: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onReset: () -> Unit,
    onOpenInteractiveTasbih: () -> Unit,
    onEditTarget: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalAppStrings.current


    val displayTitle = dhikr.title
    val userLanguage = when(strings) {
        is com.example.ui.theme.EnglishStrings -> "en"
        is com.example.ui.theme.ArabicStrings -> "ar"
        is com.example.ui.theme.IndonesianStrings -> "id"
        is com.example.ui.theme.UrduStrings -> "ur"
        else -> "tr"
    }
    val meta = IslamicDataCatalog.defaultDhikrs.find { it.key == dhikr.dhikrKey }
    val isCustomItem = dhikr.dhikrKey.startsWith("custom_")
    val displayCategory = if (isCustomItem) strings.tasbihAddCustomTitle.split(" ").firstOrNull() ?: "Custom" else DhikrTranslations.getLocalizedDhikr(dhikr.dhikrKey, userLanguage)?.category ?: "General"
    val displayMeaning = dhikr.meaning
    val displayVirtue = if (isCustomItem) "" else (DhikrTranslations.getLocalizedDhikr(dhikr.dhikrKey, userLanguage)?.virtue ?: meta?.virtue ?: "")

    val target = if (dhikr.target > 0) dhikr.target else (meta?.target ?: 33)
    val count = dhikr.count
    val isTargetReached = count >= target && target > 0
    val tour = if (target > 0) count / target else 0
    val cycleCount = if (target > 0) count % target else count
    val progress = if (target > 0) ((count % target).toFloat() / target).coerceIn(0f, 1f) else 0f
    val rotateChevron by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f, label = "chevron")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isTargetReached) Color(0xFFF0FDF4) else MaterialTheme.colorScheme.surface
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (isTargetReached) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Top Row: Title + Category on Left | Target Badge + Chevron on Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onToggleExpand() }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = displayTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (isTargetReached) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = strings.completedAction,
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = if (tour > 0) "${strings.tasbihTour} $tour" else strings.tasbihatCompletedCount,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                
                            
                        
                    

                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))

                    val categoryLabel = if (isCustomItem) strings.tasbihAddCustomTitle.split(" ").firstOrNull() ?: "Custom" else DhikrTranslations.getLocalizedDhikr(dhikr.dhikrKey, userLanguage)?.category ?: "General"
                    categoryLabel?.let { cat ->
                        Text(
                            text = cat,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                    
                

                // Expand Chevron
                    }
                }
                IconButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) strings.close else strings.expand,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(rotateChevron)
                    )
                
            

            // Progress Bar
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (isTargetReached) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )

            // Main Interactive Row: Left (Sayaç & Tur Bilgisi) | Right (Başla Butonu)
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Tur ve Sayı Bilgi Rozeti
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "$cycleCount / $target",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isTargetReached) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                        )
                        if (tour > 0) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFFEF3C7)
                            ) {
                                Text(
                                    text = "${strings.tasbihTour} $tour",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            
                        
                    
                            }
                        }
                    }
                    Text(
                        text = "${strings.tasbihTotal} $count ${strings.tasbihZikr}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                

                // Zikre Başla Butonu (Zikirmatik Açılır Penceresini Başlatır)
                }
                Button(
                    onClick = onOpenInteractiveTasbih,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                    modifier = Modifier.height(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.tasbihStart,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                
            

            // Collapsible Section (Açılır Kapanır Açıklama Bölümü)
                }
            }
            AnimatedVisibility(
                visible = isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 10.dp)
                ) {
                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f), thickness = 0.8.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    // Arabic Text (Calligraphy Card)
                    val arabicText = if (dhikr.arabicText.isNotEmpty()) dhikr.arabicText else (meta?.arabic ?: "")
                    if (arabicText.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Text(
                                text = arabicText,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                lineHeight = 28.sp
                            )
                        
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    

                    // Turkish Transliteration / Okunuşu
                    }
                    val turkishReading = if (isCustomItem) "" else (DhikrTranslations.getLocalizedDhikr(dhikr.dhikrKey, userLanguage)?.turkish ?: meta?.turkish ?: "")
                    if (turkishReading.isNotEmpty()) {
                        Text(
                            text = strings.tasbihVirtueAndMeaning.split(" ").firstOrNull() ?: "Reading",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = turkishReading,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 1.dp, bottom = 6.dp)
                        )
                    }
                    

                    // Meaning / Anlamı
                    val meaningText = if (isCustomItem) dhikr.meaning else displayMeaning
                    if (meaningText.isNotEmpty()) {
                        Text(
                            text = strings.tasbihVirtueAndMeaning.split(" ").lastOrNull() ?: "Meaning",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = meaningText,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp,
                            modifier = Modifier.padding(top = 1.dp, bottom = 6.dp)
                        )
                    

                    // Virtue / Fazilet
                    }
                    val virtueText = DhikrTranslations.getLocalizedDhikr(dhikr.dhikrKey, userLanguage)?.virtue ?: meta?.virtue ?: ""
                    if (virtueText.isNotEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFFFEF3C7).copy(alpha = 0.6f),
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier
                                        .size(15.dp)
                                        .padding(top = 1.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text(
                                        text = strings.tasbihVirtue,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                    Text(
                                        text = virtueText,
                                        fontSize = 11.5.sp,
                                        color = Color(0xFF78350F),
                                        lineHeight = 15.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                
                            
                        
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    

                    // Bottom Action Row: Total count, Reset, Delete (if custom)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.tasbihTotal} ${dhikr.totalEver + dhikr.count}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = onEditTarget,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = strings.dhikrTarget,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = strings.tasbihTargetFormat(target),
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            
                            Spacer(modifier = Modifier.width(4.dp))

                            if (isCustomItem) {
                                TextButton(
                                    onClick = onDelete,
                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = strings.tasbihDelete,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = strings.tasbihDelete,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                                
                                Spacer(modifier = Modifier.width(4.dp))
                            

                            }
                            TextButton(
                                onClick = onReset,
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = strings.tasbihReset,
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            
                        
                    
                
            
        
    
}

                        }
                    }
                }
            }
        }
    }
}
@Composable
fun AddCustomDhikrDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, arabic: String, meaning: String, target: Int) -> Unit
) {
    val strings = LocalAppStrings.current
    var title by remember { mutableStateOf("") }
    var arabic by remember { mutableStateOf("") }
    var meaning by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("100") }

    val presetTemplates = listOf(
        Triple("Subhânallâh", "سُبْحَانَ اللَّهِ", 33),
        Triple("Elhamdülillâh", "الْحَمْدُ لِلَّهِ", 33),
        Triple("Allâhü Ekber", "اللَّهُ أَكْبَرُ", 33),
        Triple("Lâ ilâhe illallâh", "لَا إِلٰهَ إِلَّا اللَّهُ", 100),
        Triple("70 İstiğfâr", "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ", 70),
        Triple("1000 Lâ Havle", "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ", 1000),
        Triple("1000 Hasbünallâh", "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ", 1000),
        Triple("100 Lâ İlâhe İllallâh", "لَا إِلٰهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ", 100)
    )

    val targetPresets = listOf(33, 99, 100, 313, 500, 1000, 5000)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.AddCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.tasbihAddCustomTitle,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Quick Presets Chips
                Text(
                    text = strings.tasbihTemplates,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presetTemplates) { template ->
                        SuggestionChip(
                            onClick = {
                                title = template.first
                                arabic = template.second
                                targetText = template.third.toString()
                            },
                            label = { Text(template.first, fontSize = 11.sp) }
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(2.dp))

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(strings.tasbihAddCustomTitle.split(" ").firstOrNull() ?: "Custom") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) targetText = it },
                    label = { Text(strings.dhikrTarget) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(targetPresets) { preset ->
                        SuggestionChip(
                            onClick = { targetText = preset.toString() },
                            label = { Text(preset.toString(), fontSize = 11.sp) }
                        )
                    }
                }
                
                OutlinedTextField(
                    value = arabic,
                    onValueChange = { arabic = it },
                    label = { Text(strings.tasbihVirtueAndMeaning.split(" ").firstOrNull() ?: "Reading") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
                
                OutlinedTextField(
                    value = meaning,
                    onValueChange = { meaning = it },
                    label = { Text(strings.tasbihVirtueAndMeaning.split(" ").lastOrNull() ?: "Meaning") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        val parsedTarget = targetText.toIntOrNull() ?: 100
                        onConfirm(title.trim(), arabic.trim(), meaning.trim(), parsedTarget)
                    }
                },
                enabled = title.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text(strings.tasbihAddCustomTitle.split(" ").firstOrNull() ?: "Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}

@Composable
fun EditDhikrTargetDialog(
    dhikr: DhikrEntity,
    onDismiss: () -> Unit,
    onSaveTarget: (Int) -> Unit
) {
    val strings = LocalAppStrings.current
    var targetText by remember { mutableStateOf(dhikr.target.toString()) }
    val presets = listOf(33, 99, 100, 313, 500, 1000, 5000)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = strings.dhikrTarget,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = targetText,
                    onValueChange = { if (it.isEmpty() || it.all { char -> char.isDigit() }) targetText = it },
                    label = { Text(strings.dhikrTarget) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                // Presets
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(presets) { preset ->
                        SuggestionChip(
                            onClick = { targetText = preset.toString() },
                            label = { Text(preset.toString(), fontSize = 11.sp) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedTarget = targetText.toIntOrNull()
                    if (parsedTarget != null && parsedTarget > 0) {
                        onSaveTarget(parsedTarget)
                    }
                },
                enabled = (targetText.toIntOrNull() ?: 0) > 0,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Kaydet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        },
        shape = RoundedCornerShape(16.dp),
        containerColor = MaterialTheme.colorScheme.surface
    )
}
