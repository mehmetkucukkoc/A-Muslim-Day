package com.example.core.ui

import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.background
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.EventRepeat
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.FormatQuote
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.local.FavoriteEntity
import com.example.ui.WorshipViewModel
import com.example.ui.components.ShareCardDialog
import com.example.util.CityLocation

/**
 * Tools carried over from the previous version. Each opens on its own, straight from Settings,
 * and Back returns to the new app; the old home screen is no longer shown.
 */
enum class Tool(@StringRes val title: Int, @StringRes val detail: Int, val icon: ImageVector) {
    PRAYER_TRACKER(R.string.tool_prayer_tracker, R.string.tool_prayer_tracker_d, Icons.Outlined.TaskAlt),
    KAZA(R.string.tool_kaza, R.string.tool_kaza_d, Icons.Outlined.EventRepeat),
    KHATAM(R.string.tool_khatam, R.string.tool_khatam_d, Icons.Outlined.MenuBook),
    DHIKR_TRACKER(R.string.tool_dhikr_tracker, R.string.tool_dhikr_tracker_d, Icons.Outlined.Fingerprint),
    ESMA(R.string.tool_esma, R.string.tool_esma_d, Icons.Outlined.AutoAwesome),
    ZAKAT(R.string.tool_zakat, R.string.tool_zakat_d, Icons.Outlined.Calculate),
    HADITH(R.string.tool_hadith, R.string.tool_hadith_d, Icons.Outlined.FormatQuote),
    CEVSEN(R.string.tool_cevsen, R.string.tool_cevsen_d, Icons.Outlined.AutoStories),
    ILMIHAL(R.string.tool_ilmihal, R.string.tool_ilmihal_d, Icons.Outlined.School),
    FAVORITES(R.string.tool_favorites, R.string.tool_favorites_d, Icons.Outlined.FavoriteBorder),
    /** Opened from Settings, the end of Today and the gratitude card; not listed with the tools. */
    SUPPORT(R.string.tool_support, R.string.tool_support_d, Icons.Outlined.VolunteerActivism),
    /** Opened from the promise card in Settings; not listed with the tools. */
    PROMISE(R.string.promise_title, R.string.promise_card_title, Icons.Outlined.VolunteerActivism)
}

/** The Tools tab in the bottom bar. */
@Composable
fun ToolsTab(onOpen: (Tool) -> Unit) {
    Column(Modifier.fillMaxSize().background(Sky.Ground).verticalScroll(rememberScrollState())) {
        // Same hero as the tool screens, so the tab and the pages it opens look like one family.
        Box(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)).background(HeaderBrush)
        ) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = 60.dp, y = (-50).dp).size(200.dp)
                    .background(Brush.radialGradient(listOf(Color(0x33FFD27A), Color.Transparent)), CircleShape)
            )
            Text(
                stringResource(R.string.tools_title),
                fontSize = 30.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = Color.White,
                modifier = Modifier.statusBarsPadding().padding(start = 24.dp, top = 28.dp, bottom = 26.dp)
            )
        }
        Spacer(Modifier.height(12.dp))
        ToolsList(onOpen = onOpen, showLabel = false)
        Spacer(Modifier.height(32.dp))
    }
}

private val ToolTints = listOf(
    Color(0xFF3FA796), Color(0xFFE08A3C), Color(0xFF6C7BF0), Color(0xFFB073E6),
    Color(0xFFE0A33C), Color(0xFF3F8FD6), Color(0xFF4CAF7A), Color(0xFFD9667A)
)

/** The list of tools. */
@Composable
fun ToolsList(onOpen: (Tool) -> Unit, showLabel: Boolean = true) {
    Column {
        if (showLabel) Text(
            stringResource(R.string.tools_title).uppercase(),
            fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp, color = Sky.Muted,
            modifier = Modifier.padding(start = 24.dp, top = 20.dp, bottom = 6.dp)
        )
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Sky.Card,
            border = BorderStroke(1.dp, Sky.Line.copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        ) {
            Column {
                Tool.entries.filter { it != Tool.PROMISE && it != Tool.SUPPORT }.forEachIndexed { i, tool ->
                    if (i > 0) HorizontalDivider(color = Sky.Line.copy(alpha = 0.6f), modifier = Modifier.padding(start = 70.dp))
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpen(tool) }.padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Each tool gets its own soft colour tile.
                        val tint = ToolTints[i % ToolTints.size]
                        Box(
                            Modifier.size(40.dp).background(tint.copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(tool.icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(tool.title), fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Sky.Ink)
                            Text(stringResource(tool.detail), fontSize = 12.sp, color = Sky.Muted)
                        }
                        Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Sky.Muted)
                    }
                }
            }
        }
    }
}

/**
 * Shows one carried-over tool full screen. The Qur'an reader and the mushaf page reader that the
 * khatam tracker opens are handled here too, so Back always leads somewhere sensible.
 */
@Composable
fun ToolScreen(
    tool: Tool,
    place: CityLocation,
    hasPlace: Boolean,
    language: String,
    onClose: () -> Unit,
    onOpenQibla: () -> Unit,
    onOpenDhikr: () -> Unit = {}
) {
    val vm: WorshipViewModel = viewModel()
    val ui by vm.uiState.collectAsState()
    var mushafPage by rememberSaveable { mutableIntStateOf(0) }
    var surah by rememberSaveable { mutableIntStateOf(0) }
    var share by remember { mutableStateOf<Triple<String, String, String>?>(null) }
    // Support and the promise page link to each other; Back returns to the screen that was opened.
    var shown by rememberSaveable(tool) { mutableStateOf(tool) }

    val toggleFavorite: (String, String, String, String, String, String) -> Unit = { id, title, arabic, meaning, source, category ->
        vm.toggleFavorite(
            FavoriteEntity(itemId = id, itemType = category, title = title, arabicText = arabic, meaning = meaning, source = source, category = category)
        ) {}
    }

    when {
        mushafPage > 0 -> {
            BackHandler { mushafPage = 0 }
            HatimReaderScreen(
                initialPageNumber = mushafPage,
                viewModel = vm,
                keepScreenOn = ui.keepScreenOnWhileReading,
                language = language,
                onOpenSurahReader = { mushafPage = 0; surah = it },
                onClose = { mushafPage = 0 },
                modifier = Modifier.fillMaxSize()
            )
        }
        surah > 0 -> {
            BackHandler { surah = 0 }
            QuranReaderScreen(
                initialSurahNumber = surah,
                currentLanguage = language,
                keepScreenOn = ui.keepScreenOnWhileReading,
                onClose = { surah = 0 },
                onOpenMushafPage = { surah = 0; mushafPage = it },
                onShare = { c, t, s -> share = Triple(c, t, s) },
                favoriteIds = ui.favoriteItemIds,
                onToggleFavorite = toggleFavorite,
                modifier = Modifier.fillMaxSize()
            )
        }
        else -> {
            BackHandler { if (shown != tool) shown = tool else onClose() }
            Box(Modifier.fillMaxSize()) {
                when (shown) {
                    Tool.PRAYER_TRACKER -> PrayerTrackerToolScreen(onBack = onClose)
                    Tool.KAZA -> KazaToolScreen(record = ui.kazaRecord, onUpdate = { vm.updateKaza(it) }, onBack = onClose)
                    Tool.KHATAM -> KhatamTrackerScreen(
                        viewModel = vm,
                        language = language,
                        onNavigateBack = onClose,
                        onOpenPageReader = { mushafPage = it },
                        onOpenSurahReader = { surah = it },
                        modifier = Modifier.fillMaxSize()
                    )
                    Tool.DHIKR_TRACKER -> DhikrTrackerToolScreen(onBack = onClose, onOpenDhikr = onOpenDhikr)
                    Tool.ESMA -> EsmaToolScreen(ui.favoriteItemIds, toggleFavorite, onBack = onClose)
                    Tool.ZAKAT -> ZakatToolScreen(onBack = onClose)
                    Tool.HADITH -> HadithToolScreen(ui.favoriteItemIds, toggleFavorite, onBack = onClose)
                    Tool.CEVSEN -> CevsenToolScreen(ui.favoriteItemIds, toggleFavorite, onBack = onClose)
                    Tool.ILMIHAL -> IlmihalToolScreen(language = language, onBack = onClose)
                    Tool.FAVORITES -> FavoritesToolScreen(favorites = ui.favorites, onRemove = { vm.removeFavorite(it) }, onBack = onClose)
                    Tool.SUPPORT -> SupportToolScreen(
                        onBack = { if (shown != tool) shown = tool else onClose() },
                        onPromise = { shown = Tool.PROMISE }
                    )
                    Tool.PROMISE -> PromiseScreen(
                        onBack = { if (shown != tool) shown = tool else onClose() },
                        onSupport = { shown = Tool.SUPPORT }
                    )
                }
            }
        }
    }

    share?.let { (content, title, source) ->
        ShareCardDialog(content = content, title = title, source = source, onDismiss = { share = null })
    }
}

/** The Qur'an tab: the verse-by-verse reader, with favourites, sharing and the mushaf page view. */
@Composable
fun QuranTab(language: String) {
    val vm: WorshipViewModel = viewModel()
    val ui by vm.uiState.collectAsState()
    val context = LocalContext.current
    // Opens where the reader stopped; the Today card can ask for a mushaf page directly.
    var mushafPage by rememberSaveable { mutableIntStateOf(ReadingStore.consumePendingPage()) }
    var surah by rememberSaveable { mutableIntStateOf(ReadingStore.lastSurah(context).coerceAtLeast(1)) }
    // A Today item (al-Mulk, al-Kahf, the end of al-Baqarah...) opens its own surah.
    remember {
        val asked = ReadingStore.consumePendingSurah()
        if (asked > 0) { surah = asked; mushafPage = 0; ReadingStore.saveSurah(context, asked) }
        0
    }
    var share by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    if (mushafPage > 0) {
        HatimReaderScreen(
            initialPageNumber = mushafPage,
            viewModel = vm,
            keepScreenOn = ui.keepScreenOnWhileReading,
            language = language,
            onOpenSurahReader = { mushafPage = 0; surah = it },
            onClose = { mushafPage = 0 },
            modifier = Modifier.fillMaxSize()
        )
    } else {
        QuranReaderScreen(
            initialSurahNumber = surah,
            currentLanguage = language,
            keepScreenOn = ui.keepScreenOnWhileReading,
            onOpenMushafPage = { mushafPage = it },
            onShare = { c, t, s -> share = Triple(c, t, s) },
            favoriteIds = ui.favoriteItemIds,
            onSurahChange = { surah = it; ReadingStore.saveSurah(context, it) },
            onToggleFavorite = { id, title, arabic, meaning, source, category ->
                vm.toggleFavorite(
                    FavoriteEntity(itemId = id, itemType = category, title = title, arabicText = arabic, meaning = meaning, source = source, category = category)
                ) {}
            },
            modifier = Modifier.fillMaxSize()
        )
    }
    share?.let { (content, title, source) ->
        ShareCardDialog(content = content, title = title, source = source, onDismiss = { share = null })
    }
}
