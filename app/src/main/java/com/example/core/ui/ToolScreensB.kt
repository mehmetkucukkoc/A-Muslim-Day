package com.example.core.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import com.example.R
import com.example.ui.theme.LocalAppStrings
import com.example.util.CevsenCatalog
import com.example.util.EsmaulHusnaCatalog
import com.example.util.HadithCatalog
import com.example.util.IlmihalCatalog

/** Saving a text to favourites: id, title, arabic, meaning, source, category. */
typealias ToggleFavorite = (String, String, String, String, String, String) -> Unit

@Composable
private fun CardActions(source: String, favorite: Boolean, onFavorite: () -> Unit, onShare: () -> Unit, onDhikr: (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(source, fontSize = 12.sp, color = Sky.Muted, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        if (onDhikr != null) {
            IconButton(onClick = onDhikr) { Icon(Icons.Filled.Fingerprint, contentDescription = stringResource(R.string.esma_dhikr), tint = Sky.Amber) }
        }
        IconButton(onClick = onShare) { Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.share), tint = Sky.Muted) }
        IconButton(onClick = onFavorite) {
            Icon(
                if (favorite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = stringResource(if (favorite) R.string.kit_favorite_remove else R.string.kit_favorite_add),
                tint = if (favorite) Sky.Critical else Sky.Muted
            )
        }
    }
}

// ---------------------------------------------------------------- 99 Names

@Composable
fun EsmaToolScreen(favoriteIds: Set<String>, onToggleFavorite: ToggleFavorite, onBack: () -> Unit) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }
    val names = remember { EsmaulHusnaCatalog.names }
    var dhikrId by rememberSaveable { mutableIntStateOf(0) }
    names.firstOrNull { it.id == dhikrId }?.let { e ->
        EsmaDhikrScreen(
            number = e.id, name = e.name, arabic = e.arabic,
            meaning = strings.esmaTranslations[e.id] ?: e.meaning,
            target = e.zikrCount.coerceAtLeast(1),
            onBack = { dhikrId = 0 }
        )
        return
    }
    val shown = names.filter {
        query.isBlank() || it.name.contains(query, true) || it.arabic.contains(query) ||
            (strings.esmaTranslations[it.id] ?: it.meaning).contains(query, true)
    }
    ToolScaffold(title = stringResource(R.string.tool_esma), onBack = onBack, subtitle = stringResource(R.string.esma_intro)) {
        item { SearchField(query) { query = it } }
        if (shown.isEmpty()) item { EmptyState(stringResource(R.string.kit_empty)) }
        items(shown, key = { it.id }) { e ->
            val meaning = strings.esmaTranslations[e.id] ?: e.meaning
            val id = "esma_${e.id}"
            KitCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${e.id}", fontSize = 13.sp, color = Sky.Muted, modifier = Modifier.padding(end = 12.dp))
                    Text(e.name, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Text(e.arabic, style = ArabicStyle, fontSize = 26.sp, color = Sky.Ink)
                }
                Text(meaning, fontSize = 14.sp, lineHeight = 20.sp, color = Sky.InkSoft)
                val esmaTitle = stringResource(R.string.tool_esma)
                CardActions(
                    source = stringResource(R.string.esma_abjad, e.zikrCount),
                    favorite = id in favoriteIds,
                    onFavorite = { onToggleFavorite(id, e.name, e.arabic, meaning, "", "ESMAUL_HUSNA") },
                    onShare = { ShareCards.show(esmaTitle, e.arabic, "${e.name}\n\n$meaning", e.name) },
                    onDhikr = { dhikrId = e.id }
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Hadith collection

@Composable
fun HadithToolScreen(favoriteIds: Set<String>, onToggleFavorite: ToggleFavorite, onBack: () -> Unit) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val hadiths = remember(strings) { HadithCatalog.getHadiths(strings.languageCode, strings) }
    val categories = remember(strings) { HadithCatalog.getCategories(strings) }
    var cat by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    val key = categories.getOrNull(cat)?.key ?: "all"
    val shown = hadiths.filter {
        (key == "all" || it.categoryKey == key) &&
            (query.isBlank() || it.text.contains(query, true) || it.narrator.contains(query, true) || it.source.contains(query, true))
    }
    ToolScaffold(title = stringResource(R.string.tool_hadith), onBack = onBack) {
        item { SearchField(query) { query = it } }
        item { ChoiceChips(categories.map { it.name }, cat) { cat = it } }
        if (shown.isEmpty()) item { EmptyState(stringResource(R.string.kit_empty)) }
        items(shown) { h ->
            val id = "hadith_${h.id}"
            KitCard {
                Text(h.category, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Sky.Amber, maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (h.arabic.isNotBlank()) {
                    Text(h.arabic, style = ArabicStyle, fontSize = 20.sp, lineHeight = 36.sp, color = Sky.Ink, modifier = Modifier.fillMaxWidth())
                }
                Text(h.text, fontSize = 15.sp, lineHeight = 22.sp, color = Sky.Ink)
                if (h.narrator.isNotBlank()) Text(h.narrator, fontSize = 13.sp, fontStyle = FontStyle.Italic, color = Sky.InkSoft)
                if (h.lesson.isNotBlank()) {
                    Text(stringResource(R.string.hadith_lesson), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Sky.Teal)
                    Text(h.lesson, fontSize = 14.sp, lineHeight = 20.sp, color = Sky.InkSoft)
                }
                CardActions(
                    source = h.source,
                    favorite = id in favoriteIds,
                    onFavorite = { onToggleFavorite(id, h.category, h.arabic, h.text, h.source, "HADITH") },
                    onShare = { ShareCards.show(h.category, h.arabic, listOf(h.text, h.narrator).filter { it.isNotBlank() }.joinToString("\n\n"), h.source) }
                )
            }
        }
    }
}

// ---------------------------------------------------------------- Ilmihal

@Composable
fun IlmihalToolScreen(language: String, onBack: () -> Unit) {
    val categories = remember(language) { IlmihalCatalog.getCategories(language) }
    val topics = remember(language) { IlmihalCatalog.getTopics(language) }
    var cat by rememberSaveable { mutableIntStateOf(0) }
    var query by rememberSaveable { mutableStateOf("") }
    var openId by rememberSaveable { mutableStateOf<String?>(null) }
    val open = topics.firstOrNull { it.id == openId }

    if (open != null) {
        BackHandler { openId = null }
        ToolScaffold(title = open.title, onBack = { openId = null }, subtitle = open.category) {
            item { KitCard { Text(open.summary, fontSize = 15.sp, lineHeight = 22.sp, color = Sky.Ink) } }
            items(open.details) { d ->
                KitCard { Text(d, fontSize = 15.sp, lineHeight = 22.sp, color = Sky.Ink) }
            }
            open.evidences?.takeIf { it.isNotBlank() }?.let { ev ->
                item { SectionLabel(stringResource(R.string.ilmihal_evidence)) }
                item { KitCard { Text(ev, fontSize = 14.sp, lineHeight = 21.sp, color = Sky.InkSoft) } }
            }
        }
        return
    }

    val all = categories.firstOrNull()
    val chosen = categories.getOrNull(cat)
    val shown = topics.filter {
        (cat == 0 || chosen == null || chosen == all || it.category == chosen) &&
            (query.isBlank() || it.title.contains(query, true) || it.summary.contains(query, true))
    }
    ToolScaffold(title = stringResource(R.string.tool_ilmihal), onBack = onBack) {
        item { SearchField(query) { query = it } }
        item { ChoiceChips(categories, cat) { cat = it } }
        if (shown.isEmpty()) item { EmptyState(stringResource(R.string.kit_empty)) }
        items(shown) { t ->
            KitCard(onClick = { openId = t.id }) {
                Text(t.category, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Sky.Amber, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(t.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
                Text(t.summary, fontSize = 14.sp, lineHeight = 20.sp, color = Sky.InkSoft, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

// ---------------------------------------------------------------- Jawshan

@Composable
fun CevsenToolScreen(favoriteIds: Set<String>, onToggleFavorite: ToggleFavorite, onBack: () -> Unit) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val babs = remember(strings) { CevsenCatalog.getBabs(strings) }
    var open by rememberSaveable { mutableIntStateOf(0) }

    if (open > 0) {
        val bab = babs.firstOrNull { it.babNumber == open }
        if (bab != null) {
            BackHandler { open = 0 }
            val id = "cevsen_${bab.babNumber}"
            ToolScaffold(title = stringResource(R.string.cevsen_part, bab.babNumber), onBack = { open = 0 }, subtitle = bab.title) {
                item {
                    KitCard {
                        Text(bab.arabicBody.ifBlank { bab.fullArabic }, style = ArabicStyle, fontSize = 22.sp, lineHeight = 42.sp, color = Sky.Ink, modifier = Modifier.fillMaxWidth())
                        if (bab.refrainArabic.isNotBlank()) {
                            Text(bab.refrainArabic, style = ArabicStyle, fontSize = 20.sp, lineHeight = 38.sp, color = Sky.Teal, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                if (bab.turkishReading.isNotBlank()) {
                    item { SectionLabel(stringResource(R.string.cevsen_reading)) }
                    item {
                        KitCard {
                            Text(bab.turkishReading, fontSize = 15.sp, lineHeight = 23.sp, fontStyle = FontStyle.Italic, color = Sky.Ink)
                            if (bab.refrainTurkishReading.isNotBlank()) Text(bab.refrainTurkishReading, fontSize = 14.sp, lineHeight = 21.sp, color = Sky.Teal)
                        }
                    }
                }
                if (bab.turkishMeaning.isNotBlank()) {
                    item { SectionLabel(stringResource(R.string.cevsen_meaning)) }
                    item {
                        KitCard {
                            Text(bab.turkishMeaning, fontSize = 15.sp, lineHeight = 23.sp, color = Sky.Ink)
                            if (bab.refrainTurkishMeaning.isNotBlank()) Text(bab.refrainTurkishMeaning, fontSize = 14.sp, lineHeight = 21.sp, color = Sky.Teal)
                        }
                    }
                }
                item {
                    KitCard {
                        val part = stringResource(R.string.cevsen_part, bab.babNumber)
                        CardActions(
                            source = part,
                            favorite = id in favoriteIds,
                            onFavorite = { onToggleFavorite(id, bab.title, bab.fullArabic, bab.turkishMeaning, "Cevşen", "CEVSEN") },
                            onShare = { ShareCards.show(bab.title, bab.fullArabic, bab.turkishMeaning, part) }
                        )
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { if (open > 1) open-- }, enabled = open > 1, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.cevsen_prev), maxLines = 1, overflow = TextOverflow.Ellipsis, color = Sky.Ink)
                        }
                        OutlinedButton(onClick = { if (open < babs.size) open++ }, enabled = open < babs.size, modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.cevsen_next), maxLines = 1, overflow = TextOverflow.Ellipsis, color = Sky.Ink)
                        }
                    }
                }
            }
            return
        }
    }

    ToolScaffold(title = stringResource(R.string.tool_cevsen), onBack = onBack) {
        items(babs, key = { it.babNumber }) { b ->
            KitCard(onClick = { open = b.babNumber }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${b.babNumber}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Sky.Teal,
                        textAlign = TextAlign.Center, modifier = Modifier.padding(end = 14.dp)
                    )
                    Text(b.title, fontSize = 15.sp, color = Sky.Ink, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}


/**
 * Dhikr of one of the Beautiful Names, counted up to its abjad value. Tap anywhere to count; the
 * count of the day is kept with the other dhikr, so it shows in the dhikr tracker too.
 */
@Composable
private fun EsmaDhikrScreen(number: Int, name: String, arabic: String, meaning: String, target: Int, onBack: () -> Unit) {
    val context = LocalContext.current
    val store = remember { DhikrStore(context) }
    val id = "esma_$number"
    var count by remember { mutableIntStateOf(store.count(id)) }
    val haptic = LocalHapticFeedback.current
    BackHandler(onBack = onBack)
    val done = count >= target
    val ring by animateFloatAsState(((count % target).toFloat() / target).let { if (done && count % target == 0) 1f else it }, label = "esma_ring")
    val gold = Color(0xFFFFD27A)

    Box(
        Modifier.fillMaxSize().background(HeaderBrush)
            .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {
                count += 1
                store.setCount(id, count)
                haptic.performHapticFeedback(if (count % target == 0) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
            }
    ) {
        Box(
            Modifier.align(Alignment.TopEnd).offset(x = 80.dp, y = (-60).dp).size(260.dp)
                .background(Brush.radialGradient(listOf(Color(0x33FFD27A), Color.Transparent)), CircleShape)
        )
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.10f))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape).clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.tool_back), tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Spacer(Modifier.weight(1f))
                Surface(
                    onClick = { count = 0; store.setCount(id, 0) },
                    shape = RoundedCornerShape(50), color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                ) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.esma_dhikr_reset), color = Color.White, fontSize = 13.sp)
                    }
                }
            }
            Spacer(Modifier.weight(0.5f))
            Text(arabic, style = ArabicStyle, fontSize = 48.sp, color = Color.White, textAlign = TextAlign.Center)
            Text(name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, textAlign = TextAlign.Center)
            Text(
                meaning, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp, lineHeight = 19.sp, textAlign = TextAlign.Center,
                maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            Text(stringResource(R.string.esma_abjad, target), color = gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(0.5f))
            Box(
                Modifier.size(240.dp).drawBehind {
                    val s = 10.dp.toPx()
                    val d = size.minDimension - s
                    val tl = Offset((size.width - d) / 2f, (size.height - d) / 2f)
                    drawArc(Color.White.copy(alpha = 0.12f), -90f, 360f, false, topLeft = tl, size = Size(d, d), style = Stroke(width = s))
                    if (ring > 0f) drawArc(gold, -90f, 360f * ring, false, topLeft = tl, size = Size(d, d), style = Stroke(width = s, cap = StrokeCap.Round))
                },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$count", color = Color.White, fontSize = 64.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
                    Text(stringResource(R.string.esma_dhikr_of_fmt, target), color = Color.White.copy(alpha = 0.6f), fontSize = 14.sp)
                }
            }
            Spacer(Modifier.weight(0.5f))
            Text(
                stringResource(if (done) R.string.esma_dhikr_done else R.string.esma_dhikr_tap),
                color = if (done) gold else Color.White.copy(alpha = 0.6f), fontSize = 14.sp, textAlign = TextAlign.Center
            )
            Spacer(Modifier.weight(0.4f))
        }
    }
}
