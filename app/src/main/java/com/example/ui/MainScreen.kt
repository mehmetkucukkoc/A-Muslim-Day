package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.LocalAppStrings
import com.example.data.model.TimePeriod
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: WorshipViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAddCustomDialog by remember { mutableStateOf(false) }
    var showNotificationSettings by remember { mutableStateOf(false) }
    var showQiblaCompass by remember { mutableStateOf(false) }
    var showMonthlyTimes by remember { mutableStateOf(false) }
    var shareData by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    var showNearbyMosques by remember { mutableStateOf(false) }
    var showUserProfileDialog by remember { mutableStateOf(false) }
    var showAppSettingsDialog by remember { mutableStateOf(false) }
    var showSupportAppDialog by remember { mutableStateOf(false) }
    
    var showKazaTrackerDialog by remember { mutableStateOf(false) }
    var showIlmihalDialog by remember { mutableStateOf(false) }
    var showHadislerDialog by remember { mutableStateOf(false) }
    var showEsmaulHusnaDialog by remember { mutableStateOf(false) }
    var showQuranScreen by remember { mutableStateOf(false) }
    var showHatimScreen by remember { mutableStateOf(false) }
    
    var showHatimReaderScreen by remember { mutableStateOf(false) }
    var hatimReaderInitialSurah by remember { mutableIntStateOf(1) }
    var quranInitialSurahNumber by remember { mutableIntStateOf(1) }
    var initialDuaSearchQuery by remember { mutableStateOf("") }
    var initialDuaCategory by remember { mutableStateOf("Tümü") }
    var showCevsenScreen by remember { mutableStateOf(false) }
    var showTasbihatScreen by remember { mutableStateOf(false) }
    var tasbihatInitialPrayerKey by remember { mutableStateOf("FAJR") }
    var showFavoritesScreen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                val fineGranted = androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.ACCESS_FINE_LOCATION
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                val coarseGranted = androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.ACCESS_COARSE_LOCATION
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                
                if (fineGranted || coarseGranted) {
                    viewModel.fetchCurrentLocation(context, showFeedback = false)
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        uiState.snackbarMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    val chronologicalPeriods = remember {
        listOf(
            TimePeriod.TEHECCUD_SEHER,
            TimePeriod.SABAH_IMSAK,
            TimePeriod.ISRAK_DUSLUK,
            TimePeriod.OGLE,
            TimePeriod.IKINDI,
            TimePeriod.AKSAM,
            TimePeriod.YATSI_GECE,
            TimePeriod.GUN_BOYU
        )
    }

    val groupedByPeriod = remember(uiState.allWorships) {
        chronologicalPeriods.mapNotNull { period ->
            val itemsForPeriod = uiState.allWorships.filter { it.period == period }
            if (itemsForPeriod.isNotEmpty()) {
                period to itemsForPeriod
            } else null
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
    Box(modifier = Modifier.weight(1f)) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(BackgroundLight),
            containerColor = BackgroundLight,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        androidx.compose.foundation.Image(
                            painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.ic_app_logo),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = com.example.ui.theme.LocalAppStrings.current.appTitle,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            color = OnSurfaceLight,
                            letterSpacing = (-0.3).sp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(end = 10.dp)
                    ) {
                        // Profil / Seviye Kısayolu
                        Surface(
                            onClick = {
                                showUserProfileDialog = true
                            },
                            shape = CircleShape,
                            color = SurfaceVariantLight,
                            modifier = Modifier.size(34.dp),
                            border = androidx.compose.foundation.BorderStroke(1.5.dp, if (uiState.userProfile.isLoggedIn) AppleEmerald else BorderLight)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                if (uiState.userProfile.isLoggedIn && !uiState.userProfile.photoUrl.isNullOrEmpty()) {
                                    coil.compose.AsyncImage(
                                        model = uiState.userProfile.photoUrl,
                                        contentDescription = "Profil",
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                } else if (uiState.userProfile.isLoggedIn) {
                                    Text(
                                        text = uiState.userProfile.displayName.take(1).uppercase(),
                                        color = AppleEmeraldDark,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Person,
                                        contentDescription = "Profil",
                                        tint = OnSurfaceVariantLight,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceLight
                )
            )
        },
        bottomBar = {
            Column {
            NavigationBar(
                windowInsets = WindowInsets.navigationBars,
                containerColor = SurfaceLight,
                tonalElevation = 4.dp
            ) {
                NavigationBarItem(
                    selected = uiState.currentTab == 0,
                    onClick = {
                        viewModel.setTab(0)
                        showNotificationSettings = false
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Today,
                            contentDescription = LocalAppStrings.current.tabMyDay
                        )
                    },
                    label = { Text(LocalAppStrings.current.tabMyDay, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppleEmeraldDark,
                        selectedTextColor = AppleEmeraldDark,
                        indicatorColor = AppleEmeraldTrack
                    )
                )
                NavigationBarItem(
                    selected = uiState.currentTab == 1,
                    onClick = {
                        viewModel.setTab(1)
                        showNotificationSettings = false
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = LocalAppStrings.current.tabZikirmatik
                        )
                    },
                    label = { Text(LocalAppStrings.current.tabZikirmatik, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppleEmeraldDark,
                        selectedTextColor = AppleEmeraldDark,
                        indicatorColor = AppleEmeraldTrack
                    )
                )
                NavigationBarItem(
                    selected = uiState.currentTab == 2,
                    onClick = {
                        viewModel.setTab(2)
                        showNotificationSettings = false
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.MenuBook,
                            contentDescription = LocalAppStrings.current.tabDuas
                        )
                    },
                    label = { Text(LocalAppStrings.current.tabDuas, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppleEmeraldDark,
                        selectedTextColor = AppleEmeraldDark,
                        indicatorColor = AppleEmeraldTrack
                    )
                )
                NavigationBarItem(
                    selected = uiState.currentTab == 3,
                    onClick = {
                        viewModel.setTab(3)
                        showNotificationSettings = false
                    },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Apps,
                            contentDescription = LocalAppStrings.current.tabProfile
                        )
                    },
                    label = { Text(LocalAppStrings.current.tabProfile, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = AppleEmeraldDark,
                        selectedTextColor = AppleEmeraldDark,
                        indicatorColor = AppleEmeraldTrack
                    )
                )
            }
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            androidx.compose.animation.Crossfade(
                targetState = Pair(showNotificationSettings, uiState.currentTab),
                label = "MainScreen_Crossfade"
            ) { (showNotif, currentTab) ->
                when {
                    showNotif -> {
                    NotificationSettingsScreen(
                        notificationSettings = uiState.notificationSettings,
                        prayerTimes = uiState.prayerTimes,
                        onUpdateSetting = { viewModel.updateNotificationSetting(it) },
                        onEnableAll = { viewModel.enableAllNotifications(it) },
                        onTestNotification = { viewModel.testNotification(it) },
                        onClose = { showNotificationSettings = false }
                    )
                }

                currentTab == 0 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(BackgroundLight),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item(key = "tab_my_day_header") {
                            com.example.ui.components.GradientHeader(
                                title = com.example.ui.theme.LocalAppStrings.current.tabMyDay,
                                onNavigateBack = null,
                                gradientColors = listOf(androidx.compose.ui.graphics.Color(0xFFEA580C), androidx.compose.ui.graphics.Color(0xFFF97316), androidx.compose.ui.graphics.Color(0xFFFB923C)),
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                        // 1. Gün / Tarih Seçici (Kompakt ve derli toplu)
                        item(key = "top_date_navigator") {
                            TopDateNavigator(
                                selectedDateStr = uiState.selectedDate,
                                dateFormatted = uiState.selectedDateFormatted,
                                hijriInfo = uiState.hijriInfo,
                                isToday = uiState.isToday,
                                onPreviousDay = { viewModel.selectDateOffset(-1) },
                                onNextDay = { viewModel.selectDateOffset(1) },
                                onTodayClick = { viewModel.resetToToday() }
                            )
                        }

                        // 2. Sıradaki Namaz Vakti (Günün altında kompakt)
                        item(key = "compact_prayer_card") {
                            CompactNextPrayerCard(
                                prayerTimes = uiState.prayerTimes,
                                selectedCity = uiState.selectedCity,
                                onCitySelected = { viewModel.setCity(it) },
                                onOpenNotificationSettings = { showNotificationSettings = true },
                                onOpenPrayerCheck = { viewModel.openPrayerCheckPromptManual() }
                            )
                        }

                        // 3. Ramazan Özel Banner (Varsa)
                        item(key = "ramadan_banner") {
                            RamadanSpecialBanner(
                                hijriInfo = uiState.hijriInfo,
                                isRamadanModeEnabled = uiState.isRamadanModeEnabled,
                                onToggleRamadanMode = { viewModel.toggleRamadanMode() }
                            )
                        }

                        // 4. Zaman Dilimlerine Göre İbadet Listesi
                        val currentActivePeriod = when (uiState.prayerTimes.activePrayerIndex) {
                            0 -> com.example.data.model.TimePeriod.SABAH_IMSAK
                            1 -> com.example.data.model.TimePeriod.ISRAK_DUSLUK
                            2 -> com.example.data.model.TimePeriod.OGLE
                            3 -> com.example.data.model.TimePeriod.IKINDI
                            4 -> com.example.data.model.TimePeriod.AKSAM
                            5 -> com.example.data.model.TimePeriod.YATSI_GECE
                            else -> com.example.data.model.TimePeriod.GUN_BOYU
                        }

                        groupedByPeriod.forEach { (period, periodItems) ->
                            val periodCompletedCount = periodItems.count { it.isCompleted }
                            val periodTotalCount = periodItems.size
                            val isPeriodActive = period == currentActivePeriod

                            item(key = "period_header_${period.name}") {
                                Spacer(modifier = Modifier.height(2.dp))
                                PeriodSectionHeader(
                                    period = period,
                                    completedCount = periodCompletedCount,
                                    totalCount = periodTotalCount,
                                    isActivePeriod = isPeriodActive
                                )
                            }

                            items(
                                items = periodItems,
                                key = { it.id }
                            ) { item ->
                                WorshipItemCard(
                                    item = item,
                                    isActivePeriod = isPeriodActive,
                                    onToggle = { viewModel.toggleWorship(item) },
                                    onDeleteCustom = if (item.isCustom && item.customDbId != null) {
                                        { viewModel.deleteCustomWorship(item.customDbId) }
                                    } else null,
                                    onOpenTasbihat = { prayerKey ->
                                        tasbihatInitialPrayerKey = prayerKey
                                        showTasbihatScreen = true
                                    },
                                    onOpenQuranSurah = { surahNumber ->
                                        quranInitialSurahNumber = surahNumber
                                        showQuranScreen = true
                                    },
                                    onOpenDua = { queryOrCategory ->
                                        if (queryOrCategory.contains("İstiğfar", ignoreCase = true) || queryOrCategory.contains("Tevbe", ignoreCase = true)) {
                                            initialDuaCategory = "Tevbe & İstiğfar"
                                            initialDuaSearchQuery = ""
                                        } else {
                                            initialDuaCategory = "Tümü"
                                            initialDuaSearchQuery = queryOrCategory
                                        }
                                        viewModel.setTab(2)
                                    },
                                    onOpenCevsen = {
                                        showCevsenScreen = true
                                    }
                                )
                            }
                        }

                        // 6. Özel İbadet Ekleme Butonu
                        item(key = "add_custom_button") {
                            Spacer(modifier = Modifier.height(2.dp))
                            AddCustomWorshipButton(
                                onClick = { showAddCustomDialog = true }
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }
                }

                currentTab == 1 -> {
                    ZikirmatikScreen(
                        inputDhikrs = uiState.dhikrs,
                        onIncrement = { viewModel.incrementDhikr(it) },
                        onDecrement = { viewModel.decrementDhikr(it) },
                        onReset = { viewModel.resetDhikr(it) },
                        onAddCustomDhikr = { title, arabic, meaning, target ->
                            viewModel.addCustomDhikr(title, arabic, meaning, target)
                        },
                        onUpdateDhikr = { viewModel.updateDhikr(it) },
                        onDeleteDhikr = { viewModel.deleteDhikr(it) },
                        onNavigateBack = { viewModel.setTab(0) }
                    )
                }

                currentTab == 2 -> {
                    val customDuasFromWorships = uiState.allWorships
                        .filter { it.isCustom }
                        .map { item ->
                            com.example.util.DetailedDuaItem(
                                id = item.id,
                                title = item.title,
                                timeType = com.example.util.DuaTimeType.DURUMSAL,
                                subCategory = "Özel Dualarım",
                                arabic = item.arabicDua ?: "",
                                turkish = item.turkishDua ?: "",
                                meaning = item.description.takeIf { it.isNotBlank() } ?: "Bu ibadeti 'Bir Günüm' sayfasından siz eklediniz.",
                                source = "Kendi Eklediklerim",
                                virtue = item.virtueOrHadith
                            )
                        }

                    DuasAndResourcesScreen(
                        initialSearchQuery = initialDuaSearchQuery,
                        initialCategory = initialDuaCategory,
                        favoriteIds = uiState.favoriteItemIds,
                        customDuas = customDuasFromWorships,
                        onToggleFavorite = { id, title, arabic, meaning, source, category ->
                            viewModel.toggleFavorite(
                                com.example.data.local.FavoriteEntity(
                                    itemId = id,
                                    itemType = category,
                                    title = title,
                                    arabicText = arabic,
                                    meaning = meaning,
                                    source = source,
                                    category = category
                                )
                            ) {
                                viewModel.openAuthDialog("Favorilere eklemek için lütfen önce oturum açın.")
                            }
                        },
                        onOpenZikirmatik = { dhikrTitle ->
                            viewModel.setTab(1)
                        },
                        onShare = { content, title, source ->
                            shareData = Triple(content, title, source)
                        },
                        onNavigateBack = { viewModel.setTab(0) },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                currentTab == 3 -> {
                    val currentStrings = com.example.ui.theme.LocalAppStrings.current
                    AppDirectoryGridScreen(
                        
                        currentLanguage = uiState.userProfile.language,
                        onLanguageChange = { code -> viewModel.setLanguage(code) },
                        onNavigateToWorships = { viewModel.setTab(0) },
                        onNavigateToQuran = { showQuranScreen = true },
                        onNavigateToHatim = { showHatimScreen = true },
                        onNavigateToHadisler = { showHadislerDialog = true },
                        onNavigateToEsmaulHusna = { showEsmaulHusnaDialog = true },
                        onNavigateToCevsen = { showCevsenScreen = true },
                        onNavigateToDuas = { viewModel.setTab(2) },
                        onNavigateToTasbihat = {
                            tasbihatInitialPrayerKey = "FAJR"
                            showTasbihatScreen = true
                        },
                        onNavigateToIlmihal = { showIlmihalDialog = true },
                        onOpenPrayerTimes = { showMonthlyTimes = true },
                        onNavigateToKazaTracker = { showKazaTrackerDialog = true },
                        onNavigateToFavorites = { showFavoritesScreen = true },
                        onNavigateToZikirmatik = { viewModel.setTab(1) },
                        onOpenQibla = { showQiblaCompass = true },
                        onOpenNearbyMosques = { showNearbyMosques = true },
                        onOpenNotifications = { showNotificationSettings = true },
                        onNavigateToProfile = { showUserProfileDialog = true },
                        onOpenAuth = { viewModel.openAuthDialog() },
                        onNavigateToSettings = { showAppSettingsDialog = true },
                        onOpenSupport = { showSupportAppDialog = true },
                        onOpenShareCardExample = {
                            shareData = Triple(
                                currentStrings.shareCardExampleContent,
                                currentStrings.shareCardExampleTitle,
                                currentStrings.shareCardExampleSource
                            )
                        }
                    )
                }
            }
            } // End Crossfade
        }
    }

    // Modal full-screen screens OUTSIDE the main Scaffold
    if (showFavoritesScreen) {
        FavoritesScreen(
            favorites = uiState.favorites,
            userProfile = uiState.userProfile,
            onRemoveFavorite = { viewModel.removeFavorite(it) },
            onOpenShareCard = { title, arabic, meaning, source ->
                val content = if (arabic.isNotBlank()) "$arabic\n\n$meaning" else meaning
                shareData = Triple(content, title, source)
            },
            onOpenAuth = {
                viewModel.openAuthDialog("Favorilerinizi kaydetmek ve senkronize etmek için lütfen giriş yapın.")
            },
            onClose = { showFavoritesScreen = false },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showCevsenScreen) {
        CevsenReaderScreen(
            onClose = { showCevsenScreen = false },
            favoriteIds = uiState.favoriteItemIds,
            onToggleFavorite = { id, title, arabic, meaning, source, category ->
                viewModel.toggleFavorite(
                    com.example.data.local.FavoriteEntity(
                        itemId = id,
                        itemType = category,
                        title = title,
                        arabicText = arabic,
                        meaning = meaning,
                        source = source,
                        category = category
                    )
                ) {
                    viewModel.openAuthDialog("Favorilere eklemek için lütfen önce oturum açın.")
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showTasbihatScreen) {
        PrayerTasbihatScreen(
            initialPrayerKey = tasbihatInitialPrayerKey,
            onClose = { showTasbihatScreen = false },
            favoriteIds = uiState.favoriteItemIds,
            onToggleFavorite = { id, title, arabic, meaning, source, category ->
                viewModel.toggleFavorite(
                    com.example.data.local.FavoriteEntity(
                        itemId = id,
                        itemType = category,
                        title = title,
                        arabicText = arabic,
                        meaning = meaning,
                        source = source,
                        category = category
                    )
                ) {
                    viewModel.openAuthDialog("Favorilere eklemek için lütfen önce oturum açın.")
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showQuranScreen) {
        QuranReaderScreen(
            initialSurahNumber = quranInitialSurahNumber,
            currentLanguage = uiState.userProfile.language,
            onClose = { showQuranScreen = false },
            favoriteIds = uiState.favoriteItemIds,
            onToggleFavorite = { id, title, arabic, meaning, source, category ->
                viewModel.toggleFavorite(
                    com.example.data.local.FavoriteEntity(
                        itemId = id,
                        itemType = category,
                        title = title,
                        arabicText = arabic,
                        meaning = meaning,
                        source = source,
                        category = category
                    )
                ) {
                    viewModel.openAuthDialog("Favorilere eklemek için lütfen önce oturum açın.")
                }
            },
            onShare = { content, title, source ->
                shareData = Triple(content, title, source)
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showHatimScreen) {
        KhatamTrackerScreen(
            viewModel = viewModel,
            onNavigateBack = { showHatimScreen = false },
            
            onOpenSurahReader = { surahNum ->
                hatimReaderInitialSurah = surahNum
                showHatimReaderScreen = true
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showKazaTrackerDialog) {
        KazaTrackerScreen(
            kazaRecord = uiState.kazaRecord,
            onUpdateKaza = { viewModel.updateKaza(it) },
            onClose = { showKazaTrackerDialog = false },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showIlmihalDialog) {
        IlmihalScreen(
            onClose = { showIlmihalDialog = false },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showHadislerDialog) {
        HadislerScreen(
            onClose = { showHadislerDialog = false },
            favoriteIds = uiState.favoriteItemIds,
            onToggleFavorite = { id, title, arabic, meaning, source, category ->
                viewModel.toggleFavorite(
                    com.example.data.local.FavoriteEntity(
                        itemId = id,
                        itemType = category,
                        title = title,
                        arabicText = arabic,
                        meaning = meaning,
                        source = source,
                        category = category
                    )
                ) {
                    viewModel.openAuthDialog("Favorilere eklemek için lütfen önce oturum açın.")
                }
            },
            onShare = { content, title, source ->
                shareData = Triple(content, title, source)
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    


    if (showQiblaCompass) {
        com.example.ui.components.QiblaCompassScreen(
            selectedCity = uiState.selectedCity,
            onClose = { showQiblaCompass = false },
            onRequestCurrentLocation = { },
            currentLanguage = uiState.userProfile.language
        )
    }

    if (showNearbyMosques) {
        com.example.ui.components.NearbyMosqueFinderScreen(
            currentCity = uiState.selectedCity,
            onClose = { showNearbyMosques = false },
            onOpenQibla = { 
                showNearbyMosques = false
                showQiblaCompass = true 
            }
        )
    }

    if (showEsmaulHusnaDialog) {
        com.example.ui.components.EsmaulHusnaScreen(
            onClose = { showEsmaulHusnaDialog = false },
            favoriteIds = uiState.favoriteItemIds,
            onToggleFavorite = { id, title, arabic, meaning, source, category ->
                viewModel.toggleFavorite(
                    com.example.data.local.FavoriteEntity(
                        itemId = id,
                        itemType = category,
                        title = title,
                        arabicText = arabic,
                        meaning = meaning,
                        source = source,
                        category = category
                    )
                ) {
                    viewModel.openAuthDialog("Favorilere eklemek için lütfen önce oturum açın.")
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showUserProfileDialog) {
        com.example.ui.components.UserProfileScreen(
            userProfile = uiState.userProfile,
            activityRings = uiState.activityRings,
            totalCompleted = uiState.completedCount,
            totalCount = uiState.totalCount,
            onGoogleSignIn = { viewModel.signInWithGoogle(context) },
            onOpenAuth = { viewModel.openAuthDialog() },
            onNavigateToFavorites = { 
                showUserProfileDialog = false
                showFavoritesScreen = true 
            },
            onLanguageChange = { viewModel.setLanguage(it) },
            onSignOut = { viewModel.signOut(context) },
            onClose = { showUserProfileDialog = false },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showSupportAppDialog) {
        com.example.ui.components.SupportAppScreen(
            onClose = { showSupportAppDialog = false },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (shareData != null) {
        com.example.ui.components.ShareCardDialog(
            content = shareData!!.first,
            title = shareData!!.second,
            source = shareData!!.third,
            onDismiss = { shareData = null }
        )
    }

    if (showNotificationSettings) {
        com.example.ui.components.NotificationSettingsScreen(
            notificationSettings = uiState.notificationSettings,
            prayerTimes = uiState.prayerTimes,
            onUpdateSetting = { viewModel.updateNotificationSetting(it) },
            onEnableAll = { viewModel.enableAllNotifications(it) },
            onTestNotification = { viewModel.testNotification(it) },
            onClose = { showNotificationSettings = false },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showAppSettingsDialog) {
        com.example.ui.components.AppSettingsScreen(
            selectedTheme = uiState.selectedTheme,
            fontScale = uiState.fontScale,
            currentLanguage = uiState.userProfile.language,
            onLanguageChange = { viewModel.setLanguage(it) },
            onSelectTheme = { viewModel.setAppTheme(it) },
            onSelectFontScale = { viewModel.setFontScale(it) },
            onOpenNotificationSettings = { 
                showAppSettingsDialog = false
                showNotificationSettings = true 
            },
            onExportBackup = { viewModel.exportBackupJson() },
            onImportBackup = { viewModel.importBackupJson(it) },
            onClose = { showAppSettingsDialog = false },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showHatimReaderScreen) {
        com.example.ui.components.HatimReaderScreen(
            initialSurahNumber = hatimReaderInitialSurah,
            viewModel = viewModel,
            onClose = { showHatimReaderScreen = false },
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showMonthlyTimes) {
        com.example.ui.components.MonthlyPrayerTimesScreen(
            city = uiState.selectedCity,
            onDismiss = { showMonthlyTimes = false }
        )
    }
}

    }
    Box(modifier = Modifier.fillMaxWidth().background(SurfaceLight).navigationBarsPadding()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Reklamları Kaldır",
                fontSize = 11.sp,
                color = AppleEmeraldDark,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .padding(vertical = 4.dp)
                    .clickable {
                        viewModel.openAuthDialog("Reklamları kaldırma özelliği yakında eklenecektir.")
                    }
            )
            com.example.ui.components.AdBanner()
        }
    }
}