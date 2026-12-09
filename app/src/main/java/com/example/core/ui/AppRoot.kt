package com.example.core.ui

import androidx.compose.material.icons.outlined.Apps
import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material.icons.outlined.ImportContacts
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.WorshipViewModel
import com.example.core.i18n.AppLanguage
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.getStringsForLanguage
import com.example.util.CityLocation

private data class Tab(val label: Int, val icon: ImageVector)

private val TABS = listOf(
    Tab(R.string.tab_today, Icons.Outlined.WbTwilight),
    Tab(R.string.tab_quran, Icons.Outlined.ImportContacts),
    Tab(R.string.tab_dhikr, Icons.Outlined.TouchApp),
    Tab(R.string.tools_title, Icons.Outlined.Apps),
    Tab(R.string.tab_me, Icons.Outlined.Person)
)

@Composable
fun AppRoot(todayVm: TodayViewModel = viewModel()) {
    val state by todayVm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var tab by rememberSaveable { mutableIntStateOf(0) }
    var openTool by rememberSaveable { mutableStateOf<String?>(null) }
    var showQibla by rememberSaveable { mutableStateOf(false) }
    var dhikrSection by rememberSaveable { mutableIntStateOf(DhikrSection.TESBIHAT) }
    var dhikrFocus by remember { mutableStateOf<String?>(null) }
    val legacyLanguage = legacyCode(AppLanguage.effective(context))
    LaunchedEffect(Unit) { todayVm.ensureContentLanguage() }
    LegacyHost(language = legacyLanguage) { ShareCardHost() }
    CoreTheme { GratitudeHost(onSupport = { openTool = Tool.SUPPORT.name }) }
    // The app opens straight on Today; the verse and hadith of the day are on the Today list itself.
    // A short guide on the very first start, before any permission is asked. People updating from an
    // earlier version already have a place and skip it.
    var onboarded by rememberSaveable { mutableStateOf(OnboardingStore.done(context) || state.profile.place != null) }
    if (!onboarded) {
        CoreTheme {
            OnboardingScreen(
                profile = state.profile,
                onSave = { todayVm.saveProfile(it, false) },
                onFinish = { OnboardingStore.markDone(context); onboarded = true }
            )
        }
        return
    }

    val notificationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    val askNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        todayVm.onPermissionResult()
        askNotifications()
    }

    val requestLocation: () -> Unit = {
        if (state.hasLocationPermission) todayVm.locate()
        else locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    // Location is taken automatically: refreshed on every start when allowed (times follow the
    // traveller), asked for once when the app has no place yet. Notifications are asked after it,
    // so the two permission questions never collide.
    LaunchedEffect(Unit) {
        when {
            state.hasLocationPermission -> { todayVm.locate(); askNotifications() }
            state.profile.place == null -> locationLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            else -> askNotifications()
        }
    }

    val tool = openTool?.let { name -> Tool.entries.firstOrNull { it.name == name } }
    if (tool != null) {
        val place = state.profile.place
        LegacyHost(language = legacyLanguage) {
            ToolScreen(
                tool = tool,
                place = CityLocation(place?.name ?: "", place?.latitude ?: 21.4225, place?.longitude ?: 39.8262),
                hasPlace = place != null,
                language = legacyLanguage,
                onClose = { openTool = null; todayVm.reload() },
                onOpenQibla = { openTool = null; showQibla = true },
                onOpenDhikr = { openTool = null; dhikrSection = DhikrSection.DHIKR; tab = 2 }
            )
        }
        return
    }

    if (showQibla) {
        val place = state.profile.place
        BackHandler { showQibla = false }
        LegacyHost(language = legacyLanguage) {
            QiblaToolScreen(
                place = CityLocation(place?.name ?: "", place?.latitude ?: 21.4225, place?.longitude ?: 39.8262),
                hasPlace = place != null,
                onBack = { showQibla = false }
            )
        }
        return
    }

    // The guided tour comes once the main screen has its times, after the first setup; it can be shown
    // again from the Me tab, which brings the user back to Today for it.
    LaunchedEffect(state.today != null) {
        if (state.today != null && !TourStore.done(context)) TourStore.active = true
    }
    LaunchedEffect(TourStore.active) { if (TourStore.active) tab = 0 }

    CoreTheme {
      Box(Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                NavigationBar(containerColor = Sky.Card) {
                    TABS.forEachIndexed { index, t ->
                        NavigationBarItem(
                            modifier = Modifier.tourTarget("tab_$index"),
                            selected = tab == index,
                            onClick = { tab = index },
                            icon = { Icon(t.icon, contentDescription = null) },
                            label = { Text(stringResource(t.label), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = Sky.Ink,
                                selectedTextColor = Sky.Ink,
                                indicatorColor = Sky.AmberBg,
                                unselectedIconColor = Sky.Muted,
                                unselectedTextColor = Sky.Muted
                            )
                        )
                    }
                }
            }
        ) { padding ->
            Box(Modifier.fillMaxSize().padding(bottom = padding.calculateBottomPadding())) {
                when (tab) {
                    0 -> TodayScreen(
                        state = state,
                        onRequestLocation = requestLocation,
                        onToggleDone = { todayVm.toggleDone(it) },
                        onPlanFast = { r -> r.fastDate?.let { todayVm.planFast(it) } },
                        onOpenQibla = { showQibla = true },
                        onOpenSupport = { openTool = Tool.SUPPORT.name },
                        onOpenQuran = { tab = 1 },
                        quranLanguage = legacyLanguage,
                        onOpenQuranFor = { r ->
                            // Each Qur'an item opens its own surah; the daily reading goes on where it stopped.
                            when (r.ruleId) {
                                "kahf" -> ReadingStore.requestSurah(18)
                                "baqarah_end" -> ReadingStore.requestSurah(2, 285)
                                "isra_zumar" -> ReadingStore.requestSurah(17)
                                "mulk" -> ReadingStore.requestSurah(67)
                            }
                            tab = 1
                        },
                        onOpenDhikr = { r ->
                            // Each item opens its own remembrance, not just the first page of the Dhikr tab.
                            val (section, focus) = when {
                                r.ruleId == "wake_dua" -> DhikrSection.DUAS to "waking"
                                r.ruleId == "adhan_dua" -> DhikrSection.DUAS to "adhan"
                                r.ruleId == "bedtime" -> DhikrSection.DUAS to "sleeping"
                                r.ruleId == "friday_hour" -> DhikrSection.DUAS to null
                                r.ruleId == "after_prayer_dhikr" -> DhikrSection.TESBIHAT to "@p0"
                                r.ruleId == "tesbihat_dhuhr" -> DhikrSection.TESBIHAT to "@p1"
                                r.ruleId == "tesbihat_asr" -> DhikrSection.TESBIHAT to "@p2"
                                r.ruleId == "tesbihat_maghrib" -> DhikrSection.TESBIHAT to "@p3"
                                r.ruleId == "tesbihat_isha" -> DhikrSection.TESBIHAT to "@p4"
                                r.ruleId == "friday_salawat" -> DhikrSection.DHIKR to "salawat"
                                r.ruleId == "morning_adhkar" -> DhikrSection.DHIKR to "@morning"
                                r.ruleId == "evening_adhkar" -> DhikrSection.DHIKR to "@evening"
                                else -> DhikrSection.DHIKR to null
                            }
                            dhikrSection = section
                            dhikrFocus = focus
                            tab = 2
                        }
                    )
                    1 -> LegacyHost(language = legacyLanguage) {
                        QuranTab(language = legacyLanguage)
                    }
                    2 -> DhikrTab(
                        section = dhikrSection,
                        onSectionChange = { dhikrSection = it },
                        focus = dhikrFocus,
                        onFocusConsumed = { dhikrFocus = null },
                        onOpenTracker = { openTool = Tool.DHIKR_TRACKER.name }
                    )
                    3 -> ToolsTab(onOpen = { openTool = it.name })
                    else -> MeScreen(
                        profile = state.profile,
                        locating = state.locating,
                        onSave = { p, chose -> todayVm.saveProfile(p, chose) },
                        onLocate = requestLocation,
                        onOpenTool = { openTool = it.name }
                    )
                }
            }
        }
        if (TourStore.active && tab == 0) {
            TourOverlay(onFinish = { TourStore.markDone(context); TourStore.active = false })
        }
      }
    }
}

/** Screens carried over from the previous version still read their texts from LocalAppStrings. */
@Composable
private fun LegacyHost(language: String, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalAppStrings provides getStringsForLanguage(language)) {
        CoreTheme { content() }
    }
}

/** The screens kept from the previous version have their own texts in five languages. */
private fun legacyCode(language: AppLanguage): String = when (language) {
    AppLanguage.TURKISH -> "tr"
    AppLanguage.ARABIC -> "ar"
    AppLanguage.INDONESIAN, AppLanguage.MALAY -> "id"
    AppLanguage.URDU -> "ur"
    else -> "en"
}
