package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Vibrator
import android.os.VibrationEffect
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.CustomWorshipEntity
import com.example.data.local.DhikrEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.KazaEntity
import com.example.data.local.PrayerNotificationEntity
import com.example.data.local.WorshipProgressEntity
import com.example.data.model.DaySpecificType
import com.example.data.model.TimePeriod
import com.example.data.model.UserProfile
import com.example.data.model.WorshipCategory
import com.example.data.model.WorshipDefinition
import com.example.data.repository.WorshipRepository
import com.example.util.CityLocation
import com.example.util.GoogleAuthHelper
import com.example.util.GoogleAuthResult
import com.example.util.HijriCalendarHelper
import com.example.util.HijriDateInfo
import com.example.util.IslamicDataCatalog
import com.example.util.LocationHelper
import com.example.util.NotificationHelper
import com.example.util.PrayerAlarmScheduler
import com.example.util.PrayerTimesCalculator
import com.example.util.PrayerTimesData
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class WorshipDisplayItem(
    val id: String,
    val title: String,
    val period: TimePeriod,
    val category: WorshipCategory,
    val description: String,
    val virtueOrHadith: String,
    val rakahsOrCount: String? = null,
    val arabicDua: String? = null,
    val turkishDua: String? = null,
    val meaning: String? = null,
    val isCustom: Boolean = false,
    val customDbId: Long? = null,
    val isCompleted: Boolean = false,
    val isRamadanOnly: Boolean = false,
    val isFridayOnly: Boolean = false,
    val isThursdayOnly: Boolean = false,
    val isMondayOnly: Boolean = false,
    val isSpecialFastDay: Boolean = false,
    val daySpecificType: DaySpecificType = DaySpecificType.NONE,
    val dayBadge: String? = null
)

data class ActivityRingMetrics(
    val farzCompleted: Int = 0,
    val farzTotal: Int = 5,
    val farzProgress: Float = 0f,
    val sunnahCompleted: Int = 0,
    val sunnahTotal: Int = 0,
    val sunnahProgress: Float = 0f,
    val dhikrCompleted: Int = 0,
    val dhikrTotal: Int = 0,
    val dhikrProgress: Float = 0f,
    val streakDays: Int = 7
)

data class MainUiState(
    val selectedDate: String = "",
    val selectedDateFormatted: String = "",
    val isToday: Boolean = true,
    val selectedCity: CityLocation = PrayerTimesCalculator.defaultCities[0],
    val prayerTimes: PrayerTimesData = PrayerTimesCalculator.calculateTimes(PrayerTimesCalculator.defaultCities[0]),
    val hijriInfo: HijriDateInfo = HijriCalendarHelper.getHijriDate(),
    val isRamadanModeEnabled: Boolean = false,
    val selectedCategory: WorshipCategory? = null,
    val selectedPeriod: TimePeriod? = null,
    val allWorships: List<WorshipDisplayItem> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val completionPercentage: Float = 0f,
    val activityRings: ActivityRingMetrics = ActivityRingMetrics(),
    val dhikrs: List<DhikrEntity> = emptyList(),
    val kazaRecord: KazaEntity = KazaEntity(),
    val notificationSettings: List<PrayerNotificationEntity> = emptyList(),
    val allProgressHistory: List<WorshipProgressEntity> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val selectedTheme: com.example.ui.theme.AppThemeOption = com.example.ui.theme.AppThemeOption.MEDINA_EMERALD,
    val fontScale: com.example.ui.theme.AppFontScale = com.example.ui.theme.AppFontScale.NORMAL,
    val currentTab: Int = 0, // 0: Günlük İbadetler, 1: Zikirmatik, 2: Dualar & Kaynaklar, 3: Profil & İlerleme, 4: Bildirimler
    val snackbarMessage: String? = null,
    val activePrayerPrompt: com.example.ui.components.PrayerCheckPrompt? = null,
    val showPrayerPromptDialog: Boolean = false,
    val isDetectingLocation: Boolean = false,
    val favorites: List<FavoriteEntity> = emptyList(),
    val favoriteItemIds: Set<String> = emptySet(),
    val hatimProgress: List<com.example.data.local.HatimProgressEntity> = emptyList(),
val showAuthDialog: Boolean = false,
    val authDialogMessage: String? = null
)


    private fun getLocaleForLanguage(lang: String): Locale {
        return when (lang) {
            "en" -> Locale.ENGLISH
            "ar" -> Locale("ar")
            "id" -> Locale("id")
            "ur" -> Locale("ur")
            else -> Locale("tr", "TR")
        }
    }


    private fun formatDisplayDate(date: Date, lang: String): String {
        val locale = when (lang) {
            "en" -> Locale.ENGLISH
            "ar" -> Locale("ar")
            "id" -> Locale("id")
            "ur" -> Locale("ur")
            else -> Locale("tr", "TR")
        }
        return SimpleDateFormat("d MMMM yyyy, EEEE", locale).format(date)
    }

class WorshipViewModel(application: Application) : AndroidViewModel(application) {

    private lateinit var repository: WorshipRepository
    private val hatimGroupsRepo = com.example.data.repository.HatimGroupsRepository()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private var sessionDismissedPrayerKey: String? = null

    private val _uiState = MutableStateFlow(
        MainUiState(
            selectedDate = dateFormat.format(Date()),
            selectedDateFormatted = formatDisplayDate(Date(), application.getSharedPreferences("app_settings_prefs", android.content.Context.MODE_PRIVATE).getString("app_language", "en") ?: "en")
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private var dataObservationJob: Job? = null

    init {
        try {

        android.util.Log.i("AppStartup", "WorshipViewModel: init started")
        val db = AppDatabase.getDatabase(application)
        android.util.Log.i("AppStartup", "WorshipViewModel: AppDatabase created")
        repository = WorshipRepository(db.worshipDao())
        android.util.Log.i("AppStartup", "WorshipViewModel: Repository created")

        val langPrefs = application.getSharedPreferences("app_settings_prefs", android.content.Context.MODE_PRIVATE)
        val savedLang = langPrefs.getString("app_language", "en") ?: "en"

        val initialHijri = repository.getHijriInfo()
        android.util.Log.i("AppStartup", "WorshipViewModel: Before getSavedCity")
        val savedCity = PrayerAlarmScheduler.getSavedCity(application)
        android.util.Log.i("AppStartup", "WorshipViewModel: After getSavedCity")
        val initialPrayerTimes = repository.getPrayerTimes(savedCity)
        android.util.Log.i("AppStartup", "WorshipViewModel: After getPrayerTimes")
        _uiState.update {
            it.copy(
                selectedDateFormatted = formatDisplayDate(Date(), savedLang),
                selectedCity = savedCity,
                prayerTimes = initialPrayerTimes,
                hijriInfo = initialHijri,
                isRamadanModeEnabled = initialHijri.isRamadan,
                userProfile = it.userProfile.copy(language = savedLang)
            )
        }

        viewModelScope.launch {
            try {
                repository.initializeDefaultDhikrsIfNeeded()
                repository.initializeDefaultNotificationsIfNeeded()
                PrayerAlarmScheduler.scheduleAllAlarms(application)
                // Auto fetch location if permission is granted (silent on startup)
                fetchCurrentLocation(application, showFeedback = false)

                // Restore signed-in Google account if available
                val savedUser = GoogleAuthHelper.getSavedUserLocally(application)
                if (savedUser != null) {
                    _uiState.update {
                        it.copy(
                            userProfile = it.userProfile.copy(
                                isLoggedIn = true,
                                userId = savedUser.uid,
                                displayName = savedUser.displayName,
                                email = savedUser.email,
                                photoUrl = savedUser.photoUrl
                            )
                        )
                    }
                }
            } catch (_: Exception) {}
        }

        // Observe Favorites
        viewModelScope.launch {
            repository.getAllFavorites().collect { favList ->
                val idSet = favList.map { it.itemId }.toSet()
                _uiState.update { it.copy(favorites = favList, favoriteItemIds = idSet) }
            }
        }

        // Observe Hatim Progress
        viewModelScope.launch {
            repository.getAllHatimProgress().collect { hatimList ->
                _uiState.update { it.copy(hatimProgress = hatimList) }
            }
        }

        // Observe Hatim Groups
        viewModelScope.launch {
            hatimGroupsRepo.observeUserGroups().collect { groups ->
}
        }

        // Start single observation for current date
        refreshDataForSelectedDate(_uiState.value.selectedDate)

        // Periodic timer to keep prayer countdown accurate and fetch location
        viewModelScope.launch {
            while (isActive) {
                try {
                    updatePrayerTimes()
                } catch (_: Exception) {}
                delay(30_000) // update every 30 seconds
            }
        }
        
        // Periodic timer for automatic location updates every 5 minutes
        viewModelScope.launch {
            while (isActive) {
                try {
                    val app = getApplication<Application>()
                    // Only fetch silently if location permission is already granted
                    val fineLocationGranted = androidx.core.content.ContextCompat.checkSelfPermission(
                        app, android.Manifest.permission.ACCESS_FINE_LOCATION
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                    val coarseLocationGranted = androidx.core.content.ContextCompat.checkSelfPermission(
                        app, android.Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                    if (fineLocationGranted || coarseLocationGranted) {
                        fetchCurrentLocation(app, showFeedback = false)
                    }
                } catch (_: Exception) {}
                delay(5 * 60 * 1000L) // update every 5 minutes
            }
        }
    
        } catch (e: Exception) {
            android.util.Log.e("AppStartup", "FATAL ViewModel Init", e)
        }
    }

    fun fetchCurrentLocation(context: Context, showFeedback: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isDetectingLocation = true) }
            try {
                val loc = LocationHelper.getCurrentLocation(context)
                if (loc != null) {
                    setCity(loc)
                    if (showFeedback) {
                        showSnackbar("Konum tespit edildi: ${loc.name}")
                    }
                } else {
                    if (showFeedback) {
                        showSnackbar("Konum alınamadı. Lütfen cihaz GPS'ini açıp tekrar deneyin.")
                    }
                }
            } catch (e: Exception) {
                if (showFeedback) {
                    showSnackbar("Konum hatası: ${e.localizedMessage ?: "Bilinmeyen hata"}")
                }
            } finally {
                _uiState.update { it.copy(isDetectingLocation = false) }
            }
        }
    }

    private fun updatePrayerTimes() {
        val currentState = _uiState.value
        val updatedTimes = repository.getPrayerTimes(currentState.selectedCity)
        _uiState.update { it.copy(prayerTimes = updatedTimes) }
    }

    private fun recalculateWorshipItems(
        progressList: List<WorshipProgressEntity>,
        customList: List<CustomWorshipEntity>,
        dhikrList: List<DhikrEntity>,
        notifList: List<PrayerNotificationEntity>,
        kazaRecord: KazaEntity,
        allProgressHistory: List<WorshipProgressEntity> = emptyList()
    ): MainUiState {
        val currentState = _uiState.value
        val progressMap = progressList.associate { it.worshipId to it.isCompleted }

        val calendar = Calendar.getInstance().apply {
            try {
                time = dateFormat.parse(currentState.selectedDate) ?: Date()
            } catch (_: Exception) {
                time = Date()
            }
        }
        val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
        val isFriday = dayOfWeek == Calendar.FRIDAY
        val isThursday = dayOfWeek == Calendar.THURSDAY
        val isMonday = dayOfWeek == Calendar.MONDAY
        val isRamadan = currentState.isRamadanModeEnabled || currentState.hijriInfo.isRamadan
        val isWhiteDays = currentState.hijriInfo.isWhiteDays
        val isSpecialFast = isMonday || isThursday || isWhiteDays || isRamadan

        val currentStrings = com.example.ui.theme.getStringsForLanguage(currentState.userProfile.language)
        
        // Filter default worships according to day rules
        val activeDefaults = IslamicDataCatalog.allDefaultWorships.filter { def ->
            if (def.isRamadanOnly && !isRamadan) return@filter false
            if (def.isFridayOnly && !isFriday) return@filter false
            if (def.isThursdayOnly && !isThursday) return@filter false
            if (def.isMondayOnly && !isMonday) return@filter false
            if (def.isWhiteDaysOnly && !isWhiteDays) return@filter false
            if (def.isSpecialFastDay && !isSpecialFast && !isRamadan) return@filter false
            true
        }.map { def ->
            val translation = currentStrings.worshipTranslations[def.id]
            WorshipDisplayItem(
                id = def.id,
                title = translation?.title ?: def.title,
                period = def.period,
                category = def.category,
                description = translation?.description ?: def.description,
                virtueOrHadith = translation?.virtueOrHadith ?: def.virtueOrHadith,
                rakahsOrCount = when {
                    def.rakahsOrCount == null -> null
                    def.rakahsOrCount.contains("Rekat Sünnet") -> String.format(currentStrings.rakahCountSunnah, def.rakahsOrCount.replace(Regex("[^0-9-]"), "").trim())
                    def.rakahsOrCount.contains("Rekat") -> String.format(currentStrings.rakahCount, def.rakahsOrCount.replace(Regex("[^0-9-]"), "").trim())
                    def.rakahsOrCount.contains("Defa") -> String.format(currentStrings.timesCount, def.rakahsOrCount.replace(Regex("[^0-9-]"), "").trim())
                    def.rakahsOrCount.contains("Sahur") -> currentStrings.sahurAndIntention
                    else -> def.rakahsOrCount // Custom or unmatched
                },
                arabicDua = def.arabicDua,
                turkishDua = def.turkishDua,
                meaning = translation?.meaning ?: def.meaning,
                isCustom = false,
                isCompleted = progressMap[def.id] == true,
                isRamadanOnly = def.isRamadanOnly,
                isFridayOnly = def.isFridayOnly,
                isThursdayOnly = def.isThursdayOnly,
                isMondayOnly = def.isMondayOnly,
                isSpecialFastDay = def.isSpecialFastDay,
                daySpecificType = def.daySpecificType,
                dayBadge = def.dayBadge
            )
        }

        // Add custom user worship items
        val activeCustoms = customList.map { custom ->
            val cat = try {
                WorshipCategory.valueOf(custom.category)
            } catch (e: Exception) {
                WorshipCategory.NAFILE
            }
            val per = try {
                TimePeriod.valueOf(custom.period)
            } catch (e: Exception) {
                TimePeriod.GUN_BOYU
            }
            val id = "custom_${custom.id}"
            WorshipDisplayItem(
                id = id,
                title = custom.title,
                period = per,
                category = cat,
                description = custom.description,
                virtueOrHadith = custom.virtue,
                isCustom = true,
                customDbId = custom.id,
                isCompleted = progressMap[id] == true
            )
        }

        val allItems = activeDefaults + activeCustoms
        val completedCount = allItems.count { it.isCompleted }
        val totalCount = allItems.size
        val percentage = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

        val farzItems = allItems.filter { it.category == WorshipCategory.FARZ }
        val farzCompleted = farzItems.count { it.isCompleted }
        val farzTotal = farzItems.size.coerceAtLeast(1)

        val sunnahItems = allItems.filter { it.category == WorshipCategory.SUNNET || it.category == WorshipCategory.NAFILE }
        val sunnahCompleted = sunnahItems.count { it.isCompleted }
        val sunnahTotal = sunnahItems.size.coerceAtLeast(1)

        val dhikrItems = allItems.filter { it.category == WorshipCategory.ZIKIR || it.category == WorshipCategory.DUA || it.category == WorshipCategory.KURAN || it.category == WorshipCategory.RAMAZAN || it.category == WorshipCategory.OZEL_GUN }
        val dhikrCompleted = dhikrItems.count { it.isCompleted }
        val dhikrTotal = dhikrItems.size.coerceAtLeast(1)

        val totalDhikrSum = dhikrList.sumOf { it.count.toLong() }

        val rings = ActivityRingMetrics(
            farzCompleted = farzCompleted,
            farzTotal = farzTotal,
            farzProgress = (farzCompleted.toFloat() / farzTotal).coerceIn(0f, 1f),
            sunnahCompleted = sunnahCompleted,
            sunnahTotal = sunnahTotal,
            sunnahProgress = (sunnahCompleted.toFloat() / sunnahTotal).coerceIn(0f, 1f),
            dhikrCompleted = dhikrCompleted,
            dhikrTotal = dhikrTotal,
            dhikrProgress = (dhikrCompleted.toFloat() / dhikrTotal).coerceIn(0f, 1f),
            streakDays = if (completedCount > 0 || currentState.userProfile.isStreakFreezeActive) 7 else 6
        )

        // Calculate XP and level
        val baseWorshipXp = completedCount * 15
        val totalXp = (baseWorshipXp + (totalDhikrSum / 10).toInt() + 80).coerceAtLeast(80)
        val level = (totalXp / 100) + 1
        val levelTitle = when (level) {
            1 -> "Gayretli Salih"
            2 -> "İstikamet Ehli"
            3 -> "Takva Yolcusu"
            4 -> "İhlas Muhafızı"
            else -> "İhsan Mertebesi"
        }
        val nextLevelXp = level * 100

        val updatedProfile = currentState.userProfile.copy(
            level = level,
            levelTitle = levelTitle,
            currentXp = totalXp % 100,
            nextLevelXp = 100,
            totalCompletedWorships = completedCount + 35,
            totalDhikrCount = totalDhikrSum
        )

        val currentPrompt = computeCurrentPrayerPrompt(currentState.prayerTimes)
        val isPromptCompleted = progressMap[currentPrompt.worshipId] == true
        val shouldShowPrompt = !isPromptCompleted && (sessionDismissedPrayerKey != currentPrompt.prayerKey)

        return currentState.copy(
            allWorships = allItems,
            completedCount = completedCount,
            totalCount = totalCount,
            completionPercentage = percentage,
            activityRings = rings,
            dhikrs = dhikrList,
            kazaRecord = kazaRecord,
            notificationSettings = notifList,
            allProgressHistory = allProgressHistory,
            userProfile = updatedProfile,
            activePrayerPrompt = currentPrompt,
            showPrayerPromptDialog = shouldShowPrompt
        )
    }

    fun toggleWorship(item: WorshipDisplayItem) {
        viewModelScope.launch {
            repository.toggleWorshipCompletion(_uiState.value.selectedDate, item.id, item.isCompleted)
            vibrateDevice(50)
        }
    }

    fun selectDateOffset(daysOffset: Int) {
        val cal = Calendar.getInstance()
        if (_uiState.value.selectedDate.isNotEmpty()) {
            try {
                val parsed = dateFormat.parse(_uiState.value.selectedDate)
                if (parsed != null) cal.time = parsed
            } catch (_: Exception) {}
        }
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        val newDateStr = dateFormat.format(cal.time)
        val newDisplayStr = formatDisplayDate(cal.time, _uiState.value.userProfile.language)
        val todayStr = dateFormat.format(Date())
        val newHijri = repository.getHijriInfo(cal)

        _uiState.update {
            it.copy(
                selectedDate = newDateStr,
                selectedDateFormatted = newDisplayStr,
                isToday = newDateStr == todayStr,
                hijriInfo = newHijri
            )
        }
        refreshDataForSelectedDate(newDateStr)
    }

    fun resetToToday() {
        val today = Date()
        val todayStr = dateFormat.format(today)
        val cal = Calendar.getInstance()
        _uiState.update {
            it.copy(
                selectedDate = todayStr,
                selectedDateFormatted = formatDisplayDate(today, _uiState.value.userProfile.language),
                isToday = true,
                hijriInfo = repository.getHijriInfo(cal)
            )
        }
        refreshDataForSelectedDate(todayStr)
    }

    private fun refreshDataForSelectedDate(dateStr: String) {
        dataObservationJob?.cancel()
        dataObservationJob = viewModelScope.launch {
            try {
                combine(
                    combine(
                        repository.getProgressForDate(dateStr),
                        repository.getAllCustomWorships(),
                        repository.getAllDhikrs()
                    ) { progressList, customList, dhikrList ->
                        Triple(progressList, customList, dhikrList)
                    },
                    combine(
                        repository.getNotificationSettings(),
                        repository.getKazaRecord(),
                        repository.getAllProgress()
                    ) { notifList, kazaRecord, allProgress ->
                        Triple(notifList, kazaRecord, allProgress)
                    }
                ) { (progressList, customList, dhikrList), (notifList, kazaRecord, allProgress) ->
                    recalculateWorshipItems(progressList, customList, dhikrList, notifList, kazaRecord, allProgress)
                }.collect { updatedState ->
                    _uiState.update { updatedState }
                }
            } catch (_: Exception) {}
        }
    }

    fun updateKaza(kaza: KazaEntity) {
        viewModelScope.launch {
            repository.updateKaza(kaza)
            vibrateDevice(40)
        }
    }

    fun setCity(city: CityLocation) {
        val updatedTimes = repository.getPrayerTimes(city)
        PrayerAlarmScheduler.saveCity(getApplication(), city)

        val langCode = when (city.countryCode) {
            "TR" -> "tr"
            "ID" -> "id"
            "PK" -> "ur"
            "SA", "AE", "EG", "IQ", "SY", "JO", "LB", "QA", "KW", "OM", "BH", "YE", "MA", "DZ", "TN", "LY", "SD", "PS", "MR", "SO", "DJ", "KM" -> "ar"
            else -> {
                if (city.name.contains("İstanbul", true) || city.name.contains("Ankara", true) || city.province == "Konya") "tr"
                else "en"
            }
        }

        _uiState.update {
            it.copy(
                selectedCity = city,
                prayerTimes = updatedTimes,
                userProfile = it.userProfile.copy(language = langCode)
            )
        }
        val langPrefs = getApplication<android.app.Application>().getSharedPreferences("app_settings_prefs", Context.MODE_PRIVATE)
        langPrefs.edit().putString("app_language", langCode).apply()

        PrayerAlarmScheduler.scheduleAllAlarms(getApplication())
    }

    fun toggleRamadanMode() {
        val newMode = !_uiState.value.isRamadanModeEnabled
        _uiState.update { it.copy(isRamadanModeEnabled = newMode) }
        refreshDataForSelectedDate(_uiState.value.selectedDate)
    }

    fun setCategoryFilter(category: WorshipCategory?) {
        _uiState.update {
            it.copy(selectedCategory = if (it.selectedCategory == category) null else category)
        }
    }

    fun setPeriodFilter(period: TimePeriod?) {
        _uiState.update {
            it.copy(selectedPeriod = if (it.selectedPeriod == period) null else period)
        }
    }

    fun setTab(tabIndex: Int) {
        _uiState.update { it.copy(currentTab = tabIndex) }
    }

    fun signInWithGoogle(context: Context) {
        viewModelScope.launch {
            when (val result = GoogleAuthHelper.signIn(context)) {
                is GoogleAuthResult.Success -> {
                    _uiState.update {
                        it.copy(
                            userProfile = it.userProfile.copy(
                                isLoggedIn = true,
                                userId = result.user.uid,
                                displayName = result.user.displayName,
                                email = result.user.email,
                                photoUrl = result.user.photoUrl
                            )
                        )
                    }
                    showSnackbar("Google ile hoş geldiniz, ${result.user.displayName}!")
                }
                is GoogleAuthResult.Cancelled -> {
                    // Kullanıcı iptal etti
                }
                is GoogleAuthResult.Error -> {
                    showSnackbar(result.message)
                }
            }
        }
    }

    fun openAuthDialog(message: String? = null) {
        _uiState.update { it.copy(showAuthDialog = true, authDialogMessage = message) }
    }

    fun closeAuthDialog() {
        _uiState.update { it.copy(showAuthDialog = false, authDialogMessage = null) }
    }

    fun onEmailLoginSuccess(name: String, email: String) {
        _uiState.update {
            it.copy(
                userProfile = it.userProfile.copy(
                    isLoggedIn = true,
                    userId = "user_email_${email.replace(".", "_")}",
                    displayName = name,
                    email = email,
                    photoUrl = null
                )
            )
        }
        showSnackbar("Hoş geldiniz, $name!")
    }

    fun onEmailRegisterSuccess(name: String, email: String) {
        _uiState.update {
            it.copy(
                userProfile = it.userProfile.copy(
                    isLoggedIn = true,
                    userId = "user_email_${email.replace(".", "_")}",
                    displayName = name,
                    email = email,
                    photoUrl = null
                )
            )
        }
        showSnackbar("Hesabınız onaylandı! Hoş geldiniz, $name.")
    }

    fun toggleFavorite(favorite: FavoriteEntity, onRequireLogin: () -> Unit) {
        if (!_uiState.value.userProfile.isLoggedIn) {
            onRequireLogin()
            return
        }

        viewModelScope.launch {
            val isFav = favorite.itemId in _uiState.value.favoriteItemIds
            if (isFav) {
                repository.removeFavoriteByItemId(favorite.itemId)
                showSnackbar("Favorilerden kaldırıldı.")
            } else {
                repository.addFavorite(favorite)
                showSnackbar("Favorilere eklendi.")
            }
            vibrateDevice(35)
        }
    }

    fun removeFavorite(id: Long) {
        viewModelScope.launch {
            repository.removeFavoriteById(id)
            showSnackbar("Favorilerden kaldırıldı.")
            vibrateDevice(35)
        }
    }

    fun signOut(context: Context) {
        viewModelScope.launch {
            GoogleAuthHelper.signOut(context)
            _uiState.update {
                it.copy(
                    userProfile = it.userProfile.copy(
                        isLoggedIn = false,
                        userId = "",
                        displayName = "Misafir Kullanıcı",
                        email = "",
                        photoUrl = null
                    )
                )
            }
            showSnackbar("Hesaptan güvenle çıkış yapıldı.")
        }
    }

    fun toggleStreakFreeze() {
        val currentStatus = _uiState.value.userProfile.isStreakFreezeActive
        val newStatus = !currentStatus
        _uiState.update {
            it.copy(
                userProfile = it.userProfile.copy(
                    isStreakFreezeActive = newStatus,
                    streakFreezeAvailable = if (newStatus) (it.userProfile.streakFreezeAvailable - 1).coerceAtLeast(0) else it.userProfile.streakFreezeAvailable
                )
            )
        }
        if (newStatus) {
            showSnackbar("Takibi Bozma Kalkanı devrede. Zinciriniz korunuyor!")
        } else {
            showSnackbar("Takibi Bozma Kalkanı devre dışı bırakıldı.")
        }
    }

    fun incrementDhikr(dhikr: DhikrEntity) {
        viewModelScope.launch {
            repository.incrementDhikr(dhikr.dhikrKey)
            vibrateDevice(40)
        }
    }

    fun incrementDhikrByKey(key: String) {
        viewModelScope.launch {
            repository.incrementDhikr(key)
            vibrateDevice(40)
        }
    }

    fun resetBadges() {
        _uiState.update { state ->
            val resetBadgesList = com.example.data.model.getResetBadges()
            state.copy(
                userProfile = state.userProfile.copy(
                    badges = resetBadgesList,
                    currentXp = 0,
                    level = 1,
                    levelTitle = "Gayretli Salih"
                )
            )
        }
        showSnackbar("Tüm rozetler sıfırlandı.")
    }

    fun decrementDhikr(dhikr: DhikrEntity) {
        viewModelScope.launch {
            repository.decrementDhikr(dhikr.dhikrKey)
            vibrateDevice(30)
        }
    }

    fun resetDhikr(dhikr: DhikrEntity) {
        viewModelScope.launch {
            repository.resetDhikr(dhikr.dhikrKey)
            vibrateDevice(70)
        }
    }

    fun addCustomDhikr(title: String, arabicText: String, meaning: String, target: Int) {
        viewModelScope.launch {
            repository.addCustomDhikr(title, arabicText, meaning, target)
            showSnackbar("Özel vird kaydedildi: $title")
        }
    }

    fun updateDhikr(dhikr: DhikrEntity) {
        viewModelScope.launch {
            repository.updateDhikr(dhikr)
            showSnackbar("Zikir güncellendi.")
        }
    }

    fun deleteDhikr(dhikr: DhikrEntity) {
        viewModelScope.launch {
            repository.deleteDhikr(dhikr.dhikrKey)
            showSnackbar("Zikir silindi.")
        }
    }

    fun addCustomWorship(title: String, category: String, period: String, description: String, virtue: String) {
        viewModelScope.launch {
            repository.addCustomWorship(title, category, period, description, virtue)
            showSnackbar("Özel ibadet başarıyla eklendi.")
        }
    }

    fun deleteCustomWorship(id: Long) {
        viewModelScope.launch {
            repository.deleteCustomWorship(id)
            showSnackbar("İbadet silindi.")
        }
    }

    fun updateNotificationSetting(setting: PrayerNotificationEntity) {
        viewModelScope.launch {
            repository.updateNotificationSetting(setting)
            PrayerAlarmScheduler.scheduleAllAlarms(getApplication())
        }
    }

    private fun getCurrentStrings(): com.example.ui.theme.AppStrings {
        val lang = getApplication<Application>()
            .getSharedPreferences("app_settings_prefs", android.content.Context.MODE_PRIVATE)
            .getString("app_language", "en") ?: "en"
        return com.example.ui.theme.getStringsForLanguage(lang)
    }

    fun enableAllNotifications(enable: Boolean) {
        viewModelScope.launch {
            val currentSettings = _uiState.value.notificationSettings
            currentSettings.forEach { setting ->
                repository.updateNotificationSetting(setting.copy(isEnabled = enable))
            }
            PrayerAlarmScheduler.scheduleAllAlarms(getApplication())
            val strings = getCurrentStrings()
            if (enable) {
                showSnackbar(strings.notifAllEnabledSnackbar)
            } else {
                showSnackbar(strings.notifAllDisabledSnackbar)
            }
        }
    }

    fun testNotification(setting: PrayerNotificationEntity) {
        val strings = getCurrentStrings()
        val localizedName = com.example.ui.theme.getNotificationDisplayName(setting.prayerKey, setting.displayName, strings)
        NotificationHelper.showTestNotification(
            context = getApplication(),
            prayerKey = setting.prayerKey,
            prayerName = localizedName,
            offsetMinutes = setting.offsetMinutes,
            soundEnabled = setting.soundEnabled,
            vibrationEnabled = setting.vibrationEnabled
        )
        showSnackbar(strings.notifTestSentSnackbar.format(localizedName))
    }

    fun setAppTheme(theme: com.example.ui.theme.AppThemeOption) {
        _uiState.update { it.copy(selectedTheme = theme) }
        showSnackbar("Tema değiştirildi: ${theme.displayName}")
    }

    fun setLanguage(langCode: String) {
        val langPrefs = getApplication<Application>().getSharedPreferences("app_settings_prefs", android.content.Context.MODE_PRIVATE)
        langPrefs.edit().putString("app_language", langCode).apply()
        
        val cal = Calendar.getInstance()
        try {
            cal.time = dateFormat.parse(_uiState.value.selectedDate) ?: Date()
        } catch (_: Exception) {}
        val newDisplayStr = formatDisplayDate(cal.time, langCode)

        _uiState.update { 
            it.copy(
                userProfile = it.userProfile.copy(language = langCode),
                selectedDateFormatted = newDisplayStr
            )
        }
        refreshDataForSelectedDate(_uiState.value.selectedDate)
        val msg = when (langCode) {
            "en" -> "Language changed to English"
            "ar" -> "تم تغيير اللغة إلى العربية"
            "id" -> "Bahasa diubah"
            "ur" -> "زبان تبدیل کر دی گئی"
            else -> "Uygulama dili Türkçe olarak ayarlandı"
        }
        showSnackbar(msg)
    }

    fun setFontScale(scale: com.example.ui.theme.AppFontScale) {
        _uiState.update { it.copy(fontScale = scale) }
        showSnackbar("Yazı boyutu güncellendi: ${scale.displayName}")
    }

    fun exportBackupJson(): String {
        val state = _uiState.value
        val kaza = state.kazaRecord
        val dhikrs = state.dhikrs
        val user = state.userProfile
        
        val sb = StringBuilder()
        sb.append("{\n")
        sb.append("  \"version\": 1,\n")
        sb.append("  \"exportDate\": \"${state.selectedDate}\",\n")
        sb.append("  \"level\": ${user.level},\n")
        sb.append("  \"currentXp\": ${user.currentXp},\n")
        sb.append("  \"streakDays\": ${user.streakDays},\n")
        sb.append("  \"gemsCount\": ${user.gemsCount},\n")
        sb.append("  \"kaza\": {\n")
        sb.append("    \"fajrCount\": ${kaza.fajrCount},\n")
        sb.append("    \"dhuhrCount\": ${kaza.dhuhrCount},\n")
        sb.append("    \"asrCount\": ${kaza.asrCount},\n")
        sb.append("    \"maghribCount\": ${kaza.maghribCount},\n")
        sb.append("    \"ishaCount\": ${kaza.ishaCount},\n")
        sb.append("    \"witrCount\": ${kaza.witrCount},\n")
        sb.append("    \"fastingCount\": ${kaza.fastingCount}\n")
        sb.append("  },\n")
        sb.append("  \"dhikrCount\": ${dhikrs.size}\n")
        sb.append("}")
        return sb.toString()
    }

    fun importBackupJson(jsonString: String) {
        try {
            // Simple robust parser for our standard export format
            var level = 1
            var xp = 0
            var streak = 1
            var gems = 180
            var fajr = 0; var dhuhr = 0; var asr = 0; var maghrib = 0; var isha = 0; var witr = 0; var fasting = 0

            val lines = jsonString.lines()
            for (line in lines) {
                val trimmed = line.trim().replace(",", "")
                when {
                    trimmed.startsWith("\"level\":") -> level = trimmed.substringAfter(":").trim().toIntOrNull() ?: level
                    trimmed.startsWith("\"currentXp\":") -> xp = trimmed.substringAfter(":").trim().toIntOrNull() ?: xp
                    trimmed.startsWith("\"streakDays\":") -> streak = trimmed.substringAfter(":").trim().toIntOrNull() ?: streak
                    trimmed.startsWith("\"gemsCount\":") || trimmed.startsWith("\"ihlasStones\":") -> gems = trimmed.substringAfter(":").trim().toIntOrNull() ?: gems
                    trimmed.startsWith("\"fajrCount\":") || trimmed.startsWith("\"sabah\":") -> fajr = trimmed.substringAfter(":").trim().toIntOrNull() ?: fajr
                    trimmed.startsWith("\"dhuhrCount\":") || trimmed.startsWith("\"ogle\":") -> dhuhr = trimmed.substringAfter(":").trim().toIntOrNull() ?: dhuhr
                    trimmed.startsWith("\"asrCount\":") || trimmed.startsWith("\"ikindi\":") -> asr = trimmed.substringAfter(":").trim().toIntOrNull() ?: asr
                    trimmed.startsWith("\"maghribCount\":") || trimmed.startsWith("\"aksam\":") -> maghrib = trimmed.substringAfter(":").trim().toIntOrNull() ?: maghrib
                    trimmed.startsWith("\"ishaCount\":") || trimmed.startsWith("\"yatsi\":") -> isha = trimmed.substringAfter(":").trim().toIntOrNull() ?: isha
                    trimmed.startsWith("\"witrCount\":") || trimmed.startsWith("\"vitir\":") -> witr = trimmed.substringAfter(":").trim().toIntOrNull() ?: witr
                    trimmed.startsWith("\"fastingCount\":") || trimmed.startsWith("\"oruc\":") -> fasting = trimmed.substringAfter(":").trim().toIntOrNull() ?: fasting
                }
            }

            val updatedKaza = _uiState.value.kazaRecord.copy(
                fajrCount = fajr,
                dhuhrCount = dhuhr,
                asrCount = asr,
                maghribCount = maghrib,
                ishaCount = isha,
                witrCount = witr,
                fastingCount = fasting
            )

            updateKaza(updatedKaza)

            _uiState.update {
                it.copy(
                    userProfile = it.userProfile.copy(
                        level = level,
                        currentXp = xp,
                        streakDays = streak,
                        gemsCount = gems
                    )
                )
            }
            showSnackbar("Yedek veriler başarıyla geri yüklendi! ✅")
        } catch (_: Exception) {
            showSnackbar("Yedek dosyası okunamadı veya biçim geçersiz.")
        }
    }

    fun computeCurrentPrayerPrompt(prayerTimes: PrayerTimesData, calendar: Calendar = Calendar.getInstance()): com.example.ui.components.PrayerCheckPrompt {
        val strings = com.example.ui.theme.getStringsForLanguage(_uiState.value.userProfile.language)
        fun parseHour(timeStr: String): Double {
            val parts = timeStr.split(":")
            if (parts.size >= 2) {
                val h = parts[0].trim().toDoubleOrNull() ?: 0.0
                val m = parts[1].trim().toDoubleOrNull() ?: 0.0
                return h + m / 60.0
            }
            return 0.0
        }

        val nowHours = calendar.get(Calendar.HOUR_OF_DAY) + (calendar.get(Calendar.MINUTE) / 60.0)
        val fajrH = parseHour(prayerTimes.fajr)
        val sunriseH = parseHour(prayerTimes.sunrise)
        val dhuhrH = parseHour(prayerTimes.dhuhr)
        val asrH = parseHour(prayerTimes.asr)
        val maghribH = parseHour(prayerTimes.maghrib)
        val ishaH = parseHour(prayerTimes.isha)
        val tahajjudH = (fajrH - 1.5 + 24.0) % 24.0

        return when {
            // Sabah: İmsak ile Güneş arası
            nowHours >= fajrH && nowHours < sunriseH -> {
                com.example.ui.components.PrayerCheckPrompt(
                    prayerKey = "FAJR",
                    prayerTitle = strings.promptFajrTitle,
                    questionText = strings.promptFajrQuestion,
                    timePeriodName = strings.promptFajrDesc,
                    timeRangeStr = "${prayerTimes.fajr} - ${prayerTimes.sunrise}",
                    worshipId = "fajr_fard",
                    relatedWorshipIds = listOf("fajr_fard", "fajr_sunnah"),
                    tasbihatKey = "FAJR",
                    virtueOrHadith = strings.promptFajrHadith
                )
            }
            // Kuşluk & İşrak: Güneş ile Öğle arası
            nowHours >= sunriseH && nowHours < dhuhrH -> {
                com.example.ui.components.PrayerCheckPrompt(
                    prayerKey = "DUHA",
                    prayerTitle = strings.promptDuhaTitle,
                    questionText = strings.promptDuhaQuestion,
                    timePeriodName = strings.promptDuhaDesc,
                    timeRangeStr = "${prayerTimes.sunrise} - ${prayerTimes.dhuhr}",
                    worshipId = "duha_prayer",
                    relatedWorshipIds = listOf("duha_prayer", "ishraq_prayer"),
                    tasbihatKey = null,
                    virtueOrHadith = strings.promptDuhaHadith
                )
            }
            // Öğle: Öğle ile İkindi arası
            nowHours >= dhuhrH && nowHours < asrH -> {
                com.example.ui.components.PrayerCheckPrompt(
                    prayerKey = "DHUHR",
                    prayerTitle = strings.promptDhuhrTitle,
                    questionText = strings.promptDhuhrQuestion,
                    timePeriodName = strings.promptDhuhrDesc,
                    timeRangeStr = "${prayerTimes.dhuhr} - ${prayerTimes.asr}",
                    worshipId = "dhuhr_fard",
                    relatedWorshipIds = listOf("dhuhr_fard", "dhuhr_first_sunnah", "dhuhr_last_sunnah"),
                    tasbihatKey = "DHUHR",
                    virtueOrHadith = strings.promptDhuhrHadith
                )
            }
            // İkindi: İkindi ile Akşam arası
            nowHours >= asrH && nowHours < maghribH -> {
                com.example.ui.components.PrayerCheckPrompt(
                    prayerKey = "ASR",
                    prayerTitle = strings.promptAsrTitle,
                    questionText = strings.promptAsrQuestion,
                    timePeriodName = strings.promptAsrDesc,
                    timeRangeStr = "${prayerTimes.asr} - ${prayerTimes.maghrib}",
                    worshipId = "asr_fard",
                    relatedWorshipIds = listOf("asr_fard", "asr_sunnah"),
                    tasbihatKey = "ASR",
                    virtueOrHadith = strings.promptAsrHadith
                )
            }
            // Akşam: Akşam ile Yatsı arası
            nowHours >= maghribH && nowHours < ishaH -> {
                com.example.ui.components.PrayerCheckPrompt(
                    prayerKey = "MAGHRIB",
                    prayerTitle = strings.promptMaghribTitle,
                    questionText = strings.promptMaghribQuestion,
                    timePeriodName = strings.promptMaghribDesc,
                    timeRangeStr = "${prayerTimes.maghrib} - ${prayerTimes.isha}",
                    worshipId = "maghrib_fard",
                    relatedWorshipIds = listOf("maghrib_fard", "maghrib_sunnah"),
                    tasbihatKey = "MAGHRIB",
                    virtueOrHadith = strings.promptMaghribHadith
                )
            }
            // Yatsı: Yatsı ile Gece (Teheccüd) arası
            nowHours >= ishaH || (tahajjudH < fajrH && nowHours < tahajjudH) -> {
                com.example.ui.components.PrayerCheckPrompt(
                    prayerKey = "ISHA",
                    prayerTitle = strings.promptIshaTitle,
                    questionText = strings.promptIshaQuestion,
                    timePeriodName = strings.promptIshaDesc,
                    timeRangeStr = "${prayerTimes.isha} - ${prayerTimes.fajr}",
                    worshipId = "isha_fard",
                    relatedWorshipIds = listOf("isha_fard", "isha_first_sunnah", "isha_last_sunnah", "witr_prayer"),
                    tasbihatKey = "ISHA",
                    virtueOrHadith = strings.promptIshaHadith
                )
            }
            // Teheccüd / Seher: Gece son 3'te bir ile İmsak arası
            else -> {
                com.example.ui.components.PrayerCheckPrompt(
                    prayerKey = "TAHAJJUD",
                    prayerTitle = strings.promptTahajjudTitle,
                    questionText = strings.promptTahajjudQuestion,
                    timePeriodName = strings.promptTahajjudDesc,
                    timeRangeStr = "${prayerTimes.tahajjud} - ${prayerTimes.fajr}",
                    worshipId = "tahajjud_prayer",
                    relatedWorshipIds = listOf("tahajjud_prayer"),
                    tasbihatKey = null,
                    virtueOrHadith = strings.promptTahajjudHadith
                )
            }
        }
    }

    fun answerPrayerPrompt(prayed: Boolean) {
        val prompt = _uiState.value.activePrayerPrompt ?: return
        sessionDismissedPrayerKey = prompt.prayerKey
        _uiState.update { it.copy(showPrayerPromptDialog = false) }

        if (prayed) {
            val todayStr = dateFormat.format(Date())
            viewModelScope.launch {
                // Mark worship in repository
                prompt.relatedWorshipIds.forEach { id ->
                    repository.toggleWorshipCompletion(todayStr, id, false)
                }
                vibrateDevice(80)
                val strings = com.example.ui.theme.getStringsForLanguage(_uiState.value.userProfile.language)
                showSnackbar(String.format(strings.promptMarkedCompleted, prompt.prayerTitle))
            }
        } else {
            val strings = com.example.ui.theme.getStringsForLanguage(_uiState.value.userProfile.language)
            showSnackbar(String.format(strings.promptNotCompletedYet, prompt.prayerTitle))
        }
    }

    fun dismissPrayerPrompt() {
        val prompt = _uiState.value.activePrayerPrompt
        if (prompt != null) {
            sessionDismissedPrayerKey = prompt.prayerKey
        }
        _uiState.update { it.copy(showPrayerPromptDialog = false) }
    }

    fun openPrayerCheckPromptManual() {
        sessionDismissedPrayerKey = null
        val prompt = computeCurrentPrayerPrompt(_uiState.value.prayerTimes)
        _uiState.update {
            it.copy(
                activePrayerPrompt = prompt,
                showPrayerPromptDialog = true
            )
        }
    }

    fun showSnackbar(message: String) {
        _uiState.update { it.copy(snackbarMessage = message) }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun vibrateDevice(durationMs: Long) {
        try {
            val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator != null && vibrator.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(durationMs)
                }
            }
        } catch (_: Exception) {}
    }

    fun toggleSurahRead(surahNumber: Int) {
        viewModelScope.launch {
            val id = "surah_$surahNumber"
            val existing = _uiState.value.hatimProgress.find { it.id == id }
            val isCurrentlyRead = existing?.isRead == true
            repository.setHatimItemRead(id, "SURAH", surahNumber, !isCurrentlyRead)
            vibrateDevice(20)
        }
    }

    fun togglePageRead(pageNumber: Int) {
        viewModelScope.launch {
            val id = "page_$pageNumber"
            val existing = _uiState.value.hatimProgress.find { it.id == id }
            val isCurrentlyRead = existing?.isRead == true
            repository.setHatimItemRead(id, "PAGE", pageNumber, !isCurrentlyRead)
            vibrateDevice(15)
        }
    }

    fun markPageAndPreviousRead(maxPage: Int) {
        viewModelScope.launch {
            for (p in 1..maxPage) {
                val id = "page_$p"
                repository.setHatimItemRead(id, "PAGE", p, true)
            }
            com.example.util.QuranCatalog.surahs.forEach { surah ->
                if (surah.startPage <= maxPage) {
                    val sId = "surah_${surah.number}"
                    repository.setHatimItemRead(sId, "SURAH", surah.number, true)
                }
            }
            vibrateDevice(30)
            showSnackbar("Sayfa $maxPage ve önceki sayfalar okundu olarak işaretlendi!")
        }
    }

    fun markPageAndAfterRead(startPage: Int) {
        viewModelScope.launch {
            for (p in startPage..604) {
                val id = "page_$p"
                repository.setHatimItemRead(id, "PAGE", p, true)
            }
            com.example.util.QuranCatalog.surahs.forEach { surah ->
                if (surah.startPage >= startPage) {
                    val sId = "surah_${surah.number}"
                    repository.setHatimItemRead(sId, "SURAH", surah.number, true)
                }
            }
            vibrateDevice(30)
            showSnackbar("Sayfa $startPage ve sonraki sayfalar okundu olarak işaretlendi!")
        }
    }

    fun setJuzRead(juzNumber: Int, isRead: Boolean) {
        viewModelScope.launch {
            val startPage = (juzNumber - 1) * 20 + 1
            val endPage = if (juzNumber == 30) 604 else juzNumber * 20
            for (p in startPage..endPage) {
                val id = "page_$p"
                repository.setHatimItemRead(id, "PAGE", p, isRead)
            }
            vibrateDevice(30)
        }
    }

    fun resetHatim() {
        viewModelScope.launch {
            repository.clearAllHatim()
            vibrateDevice(50)
        }
    }

    fun createHatimGroup(groupName: String, creatorName: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = hatimGroupsRepo.createGroup(groupName, creatorName)
            if (result.isSuccess) {
                val code = result.getOrNull()
                onResult(true, code)
                showSnackbar("Hatim grubu başarıyla oluşturuldu!")
            } else {
                val msg = result.exceptionOrNull()?.message ?: "Grup oluşturulamadı"
                onResult(false, msg)
                showSnackbar(msg)
            }
        }
    }

    fun joinHatimGroup(joinCode: String, userName: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            val result = hatimGroupsRepo.joinGroup(joinCode, userName)
            if (result.isSuccess) {
                onResult(true, null)
                showSnackbar("Gruba başarıyla katıldınız!")
            } else {
                val msg = result.exceptionOrNull()?.message ?: "Gruba katılamadı"
                onResult(false, msg)
                showSnackbar(msg)
            }
        }
    }

    fun toggleGroupJuz(groupId: String, juzNumber: Int, assignedUid: String?) {
        viewModelScope.launch {
            val result = hatimGroupsRepo.toggleJuzCompletion(groupId, juzNumber, assignedUid)
            if (result.isSuccess) {
                vibrateDevice(20)
            } else {
                showSnackbar(result.exceptionOrNull()?.message ?: "İşlem başarısız")
            }
        }
    }

}
