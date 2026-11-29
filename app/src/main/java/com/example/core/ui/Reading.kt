package com.example.core.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.util.QuranTranslations
import com.example.ui.WorshipViewModel

/**
 * Where the reader stopped in the Qur'an: the last surah opened in the verse reader, or the last
 * mushaf page. Kept on the phone only.
 */
object ReadingStore {
    private const val PREFS = "core_reading"
    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** A mushaf page the Today card asked the Qur'an tab to open, read once. */
    private var pendingPage: Int = 0

    fun lastSurah(c: Context): Int = prefs(c).getInt("surah", 0)
    fun lastPage(c: Context): Int = prefs(c).getInt("page", 0)
    fun lastWasPage(c: Context): Boolean = prefs(c).getString("mode", "surah") == "page"

    fun saveSurah(c: Context, surah: Int) {
        if (surah > 0) prefs(c).edit().putInt("surah", surah).putString("mode", "surah").apply()
    }

    fun savePage(c: Context, page: Int) {
        if (page > 0) prefs(c).edit().putInt("page", page).putString("mode", "page").apply()
    }

    fun requestPage(page: Int) { pendingPage = page }

    /** A surah, and a verse in it, that a Today item asked the Qur'an tab to open, read once. */
    private var pendingSurah: Int = 0
    private var pendingVerse: Int = 0
    private var pendingVerseSurah: Int = 0

    fun requestSurah(surah: Int, verse: Int = 1) {
        pendingSurah = surah; pendingVerse = verse; pendingVerseSurah = surah
    }
    fun consumePendingSurah(): Int = pendingSurah.also { pendingSurah = 0 }
    fun consumePendingVerse(surah: Int): Int =
        if (pendingVerseSurah == surah) pendingVerse.also { pendingVerse = 0; pendingVerseSurah = 0 } else 0
    fun consumePendingPage(): Int = pendingPage.also { pendingPage = 0 }
}

private const val MUSHAF_PAGES = 604

/** "Continue where you left off": the last surah or page and the khatm so far, one tap away. */
@Composable
fun ContinueReadingCard(language: String, dark: Boolean, onOpen: () -> Unit) {
    val context = LocalContext.current
    val surah = remember { ReadingStore.lastSurah(context) }
    val page = remember { ReadingStore.lastPage(context) }
    val byPage = remember { ReadingStore.lastWasPage(context) && page > 0 }
    if (surah <= 0 && page <= 0) return
    val vm: WorshipViewModel = viewModel()
    val ui by vm.uiState.collectAsState()
    val readPages = remember(ui.hatimProgress) { ui.hatimProgress.count { it.type == "PAGE" && it.isRead } }
    val gold = Color(0xFFFFD27A)

    val title = if (byPage) stringResource(R.string.cont_page, page)
    else QuranTranslations.getLocalizedSurahInfo(surah.coerceAtLeast(1), language).name

    Surface(
        onClick = {
            if (byPage) ReadingStore.requestPage(page)
            onOpen()
        },
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = if (dark) 0.10f else 0.0f)),
        shadowElevation = 3.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(Modifier.background(HeaderBrush).padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(42.dp).background(gold.copy(alpha = 0.16f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = gold, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.cont_title), color = Color.White.copy(alpha = 0.65f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    Text(
                        title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(shape = CircleShape, color = gold, modifier = Modifier.size(40.dp)) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color(0xFF1C2A5C), modifier = Modifier.size(22.dp))
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(Modifier.weight(1f).height(5.dp).background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(50))) {
                    Box(Modifier.fillMaxWidth(readPages / MUSHAF_PAGES.toFloat()).height(5.dp).background(gold, RoundedCornerShape(50)))
                }
                Text(stringResource(R.string.cont_khatam, readPages), color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
            }
        }
    }
}
