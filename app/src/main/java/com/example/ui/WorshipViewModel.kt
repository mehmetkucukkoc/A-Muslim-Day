package com.example.ui

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.FavoriteEntity
import com.example.data.local.HatimProgressEntity
import com.example.data.local.KazaEntity
import com.example.data.repository.WorshipRepository
import com.example.util.QuranCatalog
import com.example.util.QuranRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** What the library tools (favourites, kaza, khatm) show; all of it is kept in the app's Room database. */
data class LibraryUiState(
    val kazaRecord: KazaEntity = KazaEntity(),
    val favorites: List<FavoriteEntity> = emptyList(),
    val favoriteItemIds: Set<String> = emptySet(),
    val hatimProgress: List<HatimProgressEntity> = emptyList(),
    val keepScreenOnWhileReading: Boolean = true
)

/**
 * Shared state for the Qur'an reader, the khatm tracker, favourites and the kaza counter.
 * Prayer times, reminders and the Today screen live in the core package and do not go through here.
 */
class WorshipViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WorshipRepository(AppDatabase.getDatabase(application).worshipDao())
    private val prefs = application.getSharedPreferences("app_settings_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(
        LibraryUiState(keepScreenOnWhileReading = prefs.getBoolean("keep_screen_on_while_reading", true))
    )
    val uiState: StateFlow<LibraryUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllFavorites().collect { list ->
                _uiState.update { it.copy(favorites = list, favoriteItemIds = list.map { f -> f.itemId }.toSet()) }
            }
        }
        viewModelScope.launch {
            repository.getAllHatimProgress().collect { list -> _uiState.update { it.copy(hatimProgress = list) } }
        }
        viewModelScope.launch {
            repository.getKazaRecord().collect { kaza -> _uiState.update { it.copy(kazaRecord = kaza) } }
        }
        viewModelScope.launch(Dispatchers.IO) {
            runCatching { QuranRepository.preload(application) }
        }
    }

    fun updateKaza(kaza: KazaEntity) {
        viewModelScope.launch {
            repository.updateKaza(kaza)
            vibrate(40)
        }
    }

    fun toggleFavorite(favorite: FavoriteEntity, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            if (favorite.itemId in _uiState.value.favoriteItemIds) repository.removeFavoriteByItemId(favorite.itemId)
            else repository.addFavorite(favorite)
            vibrate(35)
            onDone()
        }
    }

    fun removeFavorite(id: Long) {
        viewModelScope.launch {
            repository.removeFavoriteById(id)
            vibrate(35)
        }
    }

    fun toggleSurahRead(surahNumber: Int) = toggleHatim("surah_$surahNumber", "SURAH", surahNumber, 20)

    fun togglePageRead(pageNumber: Int) = toggleHatim("page_$pageNumber", "PAGE", pageNumber, 15)

    private fun toggleHatim(id: String, type: String, number: Int, buzz: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val read = _uiState.value.hatimProgress.any { it.id == id && it.isRead }
            repository.setHatimItemRead(id, type, number, !read)
                .onFailure { Log.e("WorshipViewModel", "Could not update $id", it) }
            vibrate(buzz)
        }
    }

    /** Marks pages 1…[maxPage] as read, and every surah that ends on or before that page. */
    fun markPageAndPreviousRead(maxPage: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val now = System.currentTimeMillis()
            val pages = (1..maxPage).map { HatimProgressEntity(id = "page_$it", type = "PAGE", number = it, isRead = true, completedAt = now) }
            val surahs = QuranCatalog.surahs.sortedBy { it.number }
            val finished = surahs.filterIndexed { i, s ->
                val end = surahs.getOrNull(i + 1)?.startPage?.minus(1)?.coerceAtLeast(s.startPage) ?: 604
                end <= maxPage
            }.map { HatimProgressEntity(id = "surah_${it.number}", type = "SURAH", number = it.number, isRead = true, completedAt = now) }
            repository.setHatimItemsRead(pages + finished)
                .onFailure { Log.e("WorshipViewModel", "Could not mark pages up to $maxPage", it) }
            vibrate(30)
        }
    }

    fun setJuzRead(juzNumber: Int, isRead: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val (start, end) = QuranRepository.getJuzPageRange(juzNumber)
            if (isRead) {
                val now = System.currentTimeMillis()
                repository.setHatimItemsRead((start..end).map { HatimProgressEntity(id = "page_$it", type = "PAGE", number = it, isRead = true, completedAt = now) })
            } else {
                repository.deleteHatimItems((start..end).map { "page_$it" })
            }
            vibrate(30)
        }
    }

    fun resetHatim() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearAllHatim()
            vibrate(50)
        }
    }

    private fun vibrate(ms: Long) {
        try {
            val vibrator = getApplication<Application>().getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(ms)
            }
        } catch (_: Exception) {
        }
    }
}
