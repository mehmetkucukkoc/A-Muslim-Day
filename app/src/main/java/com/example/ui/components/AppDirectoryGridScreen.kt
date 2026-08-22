package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class ModernFeatureItem(
    val id: String,
    val title: String,
    val icon: ImageVector,
    val gradientColors: List<Color>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDirectoryGridScreen(
    currentLanguage: String = "tr",
    onLanguageChange: (String) -> Unit = {},
    onNavigateToWorships: () -> Unit,
    onNavigateToQuran: () -> Unit,
    onNavigateToHadisler: () -> Unit,
    onNavigateToEsmaulHusna: () -> Unit,
    onNavigateToCevsen: () -> Unit,
    onNavigateToDuas: () -> Unit,
    onNavigateToTasbihat: () -> Unit,
    onNavigateToIlmihal: () -> Unit,
    onOpenPrayerTimes: () -> Unit,
    onNavigateToKazaTracker: () -> Unit,
    onNavigateToFavorites: () -> Unit = {},
    onNavigateToZikirmatik: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenNearbyMosques: () -> Unit,
    onOpenNotifications: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onOpenAuth: () -> Unit = {},
    onNavigateToSettings: () -> Unit,
onNavigateToHatim: () -> Unit = {},
    onOpenSupport: () -> Unit = {},
    onOpenShareCardExample: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val strings = com.example.ui.theme.LocalAppStrings.current
    var showLanguageDialog by remember { mutableStateOf(false) }
    val features = remember(strings) {
        listOf(
            // 1. Bir Günüm
            ModernFeatureItem(
                id = "my_day",
                title = strings.gridMyDay,
                icon = Icons.Default.Today,
                gradientColors = listOf(Color(0xFF059669), Color(0xFF10B981))
            ),

            // 2. Kur'an-ı Kerim
            ModernFeatureItem(
                id = "quran",
                title = strings.gridQuran,
                icon = Icons.Default.AutoStories,
                gradientColors = listOf(Color(0xFF0D9488), Color(0xFF14B8A6))
            ),
            // Hatim Takibi
            ModernFeatureItem(
                id = "hatim",
                title = strings.gridHatim,
                icon = Icons.Default.MenuBook,
                gradientColors = listOf(Color(0xFF047857), Color(0xFF34D399))
            ),
            // 3. Hadisler
            ModernFeatureItem(
                id = "hadisler",
                title = strings.gridHadiths,
                icon = Icons.Default.FormatQuote,
                gradientColors = listOf(Color(0xFF9333EA), Color(0xFFC084FC))
            ),
            // 4. Esma-ül Hüsna
            ModernFeatureItem(
                id = "esmaul_husna",
                title = strings.gridNamesOfAllah,
                icon = Icons.Default.Diamond,
                gradientColors = listOf(Color(0xFF0F766E), Color(0xFF14B8A6))
            ),
            // 5. Cevşen
            ModernFeatureItem(
                id = "cevsen",
                title = strings.gridCevsen,
                icon = Icons.Default.Shield,
                gradientColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B))
            ),
            // 6. Dualar
            ModernFeatureItem(
                id = "supplications",
                title = strings.gridDuas,
                icon = Icons.Default.MenuBook,
                gradientColors = listOf(Color(0xFF2563EB), Color(0xFF3B82F6))
            ),
            // 7. Tesbihatlar
            ModernFeatureItem(
                id = "prayer_tasbihat",
                title = strings.gridTasbihat,
                icon = Icons.Default.List,
                gradientColors = listOf(Color(0xFF047857), Color(0xFF059669))
            ),
            // 8. İlmihal
            ModernFeatureItem(
                id = "ilmihal",
                title = strings.gridIlmihal,
                icon = Icons.Default.Psychology,
                gradientColors = listOf(Color(0xFFCA8A04), Color(0xFFEAB308))
            ),
            // 9. Namaz Vakitleri
            ModernFeatureItem(
                id = "prayer_times",
                title = strings.gridPrayerTimes,
                icon = Icons.Default.Schedule,
                gradientColors = listOf(Color(0xFFEA580C), Color(0xFFF97316))
            ),
            // 10. Kaza Takibi
            ModernFeatureItem(
                id = "kaza_tracker",
                title = strings.gridKazaTracker,
                icon = Icons.Default.Calculate,
                gradientColors = listOf(Color(0xFFE11D48), Color(0xFFF43F5E))
            ),
            
            // 11. Favorilerim
            ModernFeatureItem(
                id = "favorites",
                title = strings.gridFavorites,
                icon = Icons.Default.Bookmark,
                gradientColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B))
            ),
            // 12. Zikirmatik
            ModernFeatureItem(
                id = "dhikr",
                title = strings.gridZikirmatik,
                icon = Icons.Default.TouchApp,
                gradientColors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))
            ),
            // 13. Kıble Pusulası
            ModernFeatureItem(
                id = "qibla_compass",
                title = strings.gridQibla,
                icon = Icons.Default.Explore,
                gradientColors = listOf(Color(0xFF16A34A), Color(0xFF22C55E))
            ),
            // 14. Yakındaki Camiler
            ModernFeatureItem(
                id = "nearby_mosques",
                title = strings.gridMosques,
                icon = Icons.Default.Mosque,
                gradientColors = listOf(Color(0xFF0891B2), Color(0xFF06B6D4))
            ),
            // 15. Bildirim
            ModernFeatureItem(
                id = "notifications",
                title = strings.gridNotifications,
                icon = Icons.Default.NotificationsActive,
                gradientColors = listOf(Color(0xFFDC2626), Color(0xFFEF4444))
            ),
            // 16. Profil / Oturum Aç
            ModernFeatureItem(
                id = "user_profile",
                title = strings.gridProfile,
                icon = Icons.Default.Person,
                gradientColors = listOf(Color(0xFF059669), Color(0xFF10B981))
            ),
            // 17. Ayarlar
            ModernFeatureItem(
                id = "app_settings",
                title = strings.gridSettings,
                icon = Icons.Default.Settings,
                gradientColors = listOf(Color(0xFF4B5563), Color(0xFF6B7280))
            ),
            // 18. Destek Ol
            ModernFeatureItem(
                id = "support_us",
                title = strings.gridSupport,
                icon = Icons.Default.Favorite,
                gradientColors = listOf(Color(0xFFE11D48), Color(0xFFF43F5E))
            ),
            // 19. Paylaşım Kartı Oluştur
            ModernFeatureItem(
                id = "share_card_example",
                title = strings.gridShareCard,
                icon = Icons.Default.Share,
                gradientColors = listOf(Color(0xFF047857), Color(0xFF10B981))
            ),
            // 20. Dil Seçimi / Language
            ModernFeatureItem(
                id = "language_selection",
                title = strings.profileMenuLanguageSelection,
                icon = Icons.Default.Language,
                gradientColors = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))
            )
        )
    }

    fun handleItemClick(item: ModernFeatureItem) {
        when (item.id) {
"my_day" -> onNavigateToWorships()
            "quran" -> onNavigateToQuran()
            "hatim" -> onNavigateToHatim()
            "hadisler" -> onNavigateToHadisler()
            "esmaul_husna" -> onNavigateToEsmaulHusna()
            "cevsen" -> onNavigateToCevsen()
            "supplications" -> onNavigateToDuas()
            "prayer_tasbihat" -> onNavigateToTasbihat()
            "ilmihal" -> onNavigateToIlmihal()
            "prayer_times" -> onOpenPrayerTimes()
            "kaza_tracker" -> onNavigateToKazaTracker()
            "favorites" -> onNavigateToFavorites()
            "dhikr" -> onNavigateToZikirmatik()
            "qibla_compass" -> onOpenQibla()
            "nearby_mosques" -> onOpenNearbyMosques()
            "notifications" -> onOpenNotifications()
            "user_profile" -> onNavigateToProfile()
            "app_settings" -> onNavigateToSettings()
            "support_us" -> onOpenSupport()
            "share_card_example" -> onOpenShareCardExample()
            "language_selection" -> showLanguageDialog = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Apps,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = com.example.ui.theme.LocalAppStrings.current.appDirectoryTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(features, key = { it.id }) { item ->
                ModernAppDirectoryCard(
                    item = item,
                    onClick = { handleItemClick(item) }
                )
            }

            item(span = { GridItemSpan(2) }) {
                Spacer(modifier = Modifier.height(20.dp))
            }
        }

        if (showLanguageDialog) {
            AlertDialog(
                onDismissRequest = { showLanguageDialog = false },
                title = {
                    Text(
                        text = strings.profileMenuLanguageSelection,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val languages = listOf(
                            "tr" to "Türkçe",
                            "en" to "English",
                            "ar" to "العربية",
                            "id" to "Bahasa Indonesia",
                            "ur" to "اردو"
                        )
                        languages.forEach { (code, name) ->
                            val isSelected = currentLanguage == code
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        onLanguageChange(code)
                                        showLanguageDialog = false
                                    }
                                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                Text(
                                    text = name,
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showLanguageDialog = false }) {
                        Text(strings.cancel)
                    }
                },
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
fun ModernAppDirectoryCard(
    item: ModernFeatureItem,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Modern App Squircle Icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(elevation = 3.dp, shape = RoundedCornerShape(16.dp), spotColor = item.gradientColors.first().copy(alpha = 0.4f))
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.linearGradient(item.gradientColors)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            // Title Only
            Text(
                text = item.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}