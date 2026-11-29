package com.example.core.ui

import com.example.core.rules.Kind
import com.example.core.model.Level
import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.content.DailyContent
import com.example.core.content.Hadith
import com.example.core.content.Verse
import com.example.core.data.CoreRepository
import com.example.core.data.PlaceNamer
import com.example.core.hijri.HijriCalendar
import com.example.core.i18n.AppLanguage
import com.example.core.hijri.DayMode
import com.example.core.hijri.HijriDate
import com.example.core.hijri.SacredCalendar
import com.example.core.model.CalcMethod
import com.example.core.model.DayTimes
import com.example.core.model.Place
import com.example.core.model.Profile
import com.example.core.model.defaultMadhhabFor
import com.example.core.notify.ReminderScheduler
import com.example.core.rules.DayContext
import com.example.core.rules.DayPlanner
import com.example.core.rules.Reminder
import com.example.util.LocationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

data class TodayState(
    val profile: Profile = Profile(),
    val date: LocalDate = LocalDate.now(),
    val today: DayTimes? = null,
    val tomorrow: DayTimes? = null,
    val hijri: HijriDate? = null,
    val mode: DayMode = DayMode.NORMAL,
    val reminders: List<Reminder> = emptyList(),
    val done: Set<String> = emptySet(),
    val now: LocalDateTime = LocalDateTime.now(),
    val locating: Boolean = false,
    val hasLocationPermission: Boolean = false,
    val fastingToday: Boolean = false,
    val verse: Verse? = null,
    val hadith: Hadith? = null,
    /** The language the verse and hadith above are in; null until they are first loaded. */
    val contentLanguage: AppLanguage? = null
)

class TodayViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = CoreRepository(app)
    private val _state = MutableStateFlow(TodayState())
    val state: StateFlow<TodayState> = _state.asStateFlow()

    init {
        reload()
        viewModelScope.launch {
            while (true) {
                delay(30_000)
                val s = _state.value
                if (LocalDate.now() != s.date) { reload(); loadContent() } else _state.update { it.copy(now = LocalDateTime.now()) }
            }
        }
        viewModelScope.launch {
            if (_state.value.profile.place == null && _state.value.hasLocationPermission) locate() else refreshTimes()
        }
        viewModelScope.launch { relabelLegacyPlace() }
        loadContent()
    }

    private val app: Application get() = getApplication()

    /** Places saved by the previous version have long Turkish address labels; shorten them once. */
    private suspend fun relabelLegacyPlace() {
        val profile = repo.profiles.load()
        val place = profile.place ?: return
        if (!PlaceNamer.looksLegacy(place.name)) return
        val name = PlaceNamer.relabel(app, place.latitude, place.longitude, place.name)
        repo.profiles.save(profile.copy(place = place.copy(name = name)))
        reload()
    }

    /** Verse and hadith of the day: cached text first, then the network, then the next days ahead. */
    private var contentJob: Job? = null

    /**
     * Changing the app language recreates the activity but keeps this ViewModel, so the cards would
     * stay in the old language. The screen calls this on every (re)composition start.
     */
    fun ensureContentLanguage() {
        if (_state.value.contentLanguage != AppLanguage.effective(app)) loadContent()
    }

    fun loadContent() {
        contentJob?.cancel()
        contentJob = viewModelScope.launch {
            val language = AppLanguage.effective(app)
            val date = LocalDate.now()
            val adjust = repo.profiles.load().hijriAdjust
            val hijri = HijriCalendar.fromGregorian(date, adjust)
            val verseRef = DailyContent.verseRefFor(date, hijri)
            val hadithRef = DailyContent.hadithRefFor(date, hijri)
            _state.update {
                it.copy(
                    verse = DailyContent.cachedVerse(app, verseRef, language),
                    hadith = DailyContent.cachedHadith(app, hadithRef, language),
                    contentLanguage = language
                )
            }
            val verse = runCatching { DailyContent.verse(app, verseRef, language) }.getOrNull()
            val hadith = runCatching { DailyContent.hadith(app, hadithRef, language) }.getOrNull()
            _state.update { it.copy(verse = verse ?: it.verse, hadith = hadith ?: it.hadith) }
            runCatching {
                DailyContent.prefetch(app, date.plusDays(1), { d -> HijriCalendar.fromGregorian(d, adjust) }, language, days = 6)
            }
        }
    }

    private fun hasPermission(): Boolean {
        val ctx = getApplication<Application>()
        return ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }

    fun reload() {
        val profile = repo.profiles.load()
        val date = LocalDate.now()
        val ctx: DayContext? = repo.dayContext(date, profile)
        val reminders = ctx?.let { DayPlanner.plan(it) } ?: emptyList()
        _state.update {
            it.copy(
                profile = profile,
                date = date,
                today = ctx?.today,
                tomorrow = ctx?.tomorrow,
                hijri = ctx?.hijri,
                mode = ctx?.hijri?.let { h -> SacredCalendar.mode(h) } ?: DayMode.NORMAL,
                reminders = reminders,
                done = reminders.map { r -> r.id }.filter { id -> repo.profiles.isDone(id) }.toSet(),
                now = LocalDateTime.now(),
                hasLocationPermission = hasPermission(),
                fastingToday = ctx?.fastingToday ?: false
            )
        }
    }

    private suspend fun refreshTimes() {
        val fetched = runCatching { repo.times.refresh(repo.profiles.load()) }.getOrDefault(false)
        if (fetched) reload()
        ReminderScheduler.rescheduleAll(getApplication<Application>())
    }

    fun onPermissionResult() {
        reload()
        if (hasPermission()) locate()
    }

    fun locate() {
        if (_state.value.locating) return
        _state.update { it.copy(locating = true) }
        viewModelScope.launch {
            val city = withContext(Dispatchers.IO) {
                runCatching { LocationHelper.getCurrentLocation(getApplication<Application>()) }.getOrNull()
            }
            if (city != null) {
                val old = repo.profiles.load()
                val label = PlaceNamer.shortName(app, city.latitude, city.longitude, AppLanguage.locale(app))
                    ?: PlaceNamer.tidy(city.name)
                val place = Place(
                    name = label,
                    latitude = city.latitude,
                    longitude = city.longitude,
                    zoneId = ZoneId.systemDefault().id,
                    countryCode = city.countryCode
                )
                var updated = old.copy(place = place)
                if (!repo.profiles.customizedRules) {
                    updated = updated.copy(
                        method = CalcMethod.forCountry(city.countryCode),
                        madhhab = defaultMadhhabFor(city.countryCode)
                    )
                }
                repo.profiles.save(updated)
                reload()
                refreshTimes()
            }
            _state.update { it.copy(locating = false) }
        }
    }

    fun toggleDone(reminder: Reminder) {
        val value = reminder.id !in _state.value.done
        repo.profiles.setDone(reminder.id, value)
        _state.update { s -> s.copy(done = if (value) s.done + reminder.id else s.done - reminder.id) }
        ReminderScheduler.rescheduleAll(getApplication<Application>())
        if (value) {
            val s = _state.value
            val fard = s.reminders.filter { it.level == Level.FARD && it.kind == Kind.PRAYER }
            if (fard.isNotEmpty() && fard.all { it.id in s.done }) Gratitude.show(getApplication<Application>(), Milestone.DAY)
        }
    }

    fun planFast(date: LocalDate) {
        val p = repo.profiles.load()
        val key = date.toString()
        val fasts = if (key in p.plannedFasts) p.plannedFasts - key else p.plannedFasts + key
        saveProfile(p.copy(plannedFasts = fasts))
    }

    fun saveProfile(profile: Profile, userChoseRules: Boolean = false) {
        if (userChoseRules) repo.profiles.customizedRules = true
        repo.profiles.save(profile)
        reload()
        viewModelScope.launch { refreshTimes() }
    }
}
