package com.example.core.ui

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.content.Hadith
import com.example.core.content.Source
import com.example.core.content.Verse

@Composable
fun sourceLabel(source: Source): String = when (source) {
    is Source.Quran -> stringResource(R.string.src_quran, source.ref)
    is Source.Bukhari -> stringResource(R.string.src_bukhari, source.number)
    is Source.Muslim -> stringResource(R.string.src_muslim, source.number)
    is Source.AbuDawud -> stringResource(R.string.src_abudawud, source.number)
    is Source.Tirmidhi -> stringResource(R.string.src_tirmidhi, source.number)
}

/** Arabic is always right-to-left, whatever language the app is in. */
val ArabicStyle = TextStyle(fontFamily = ArabicFont, textDirection = TextDirection.Rtl, textAlign = TextAlign.Right)

@Composable
fun DailyContentSection(verse: Verse?, hadith: Hadith?, dark: Boolean) {
    if (verse == null && hadith == null) return
    val muted = if (dark) Color(0xFFA9B6DA) else Sky.Muted
    Text(
        stringResource(R.string.reflection_title).uppercase(),
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        color = muted,
        modifier = Modifier.padding(start = 24.dp, top = 24.dp, bottom = 4.dp)
    )
    verse?.let { VerseCard(it, dark) }
    hadith?.let { HadithCard(it, dark) }
}

@Composable
private fun VerseCard(verse: Verse, dark: Boolean) {
    val context = LocalContext.current
    val reference = stringResource(R.string.src_quran, "${verse.surahName} ${verse.ref.key}")
    val translator = verse.translator?.let { stringResource(R.string.translation_by, it) }
    val label = stringResource(R.string.verse_of_day)
    ReflectionCard(
        label = label,
        arabic = verse.arabic,
        text = verse.translation,
        missingText = if (verse.translation == null && !isArabicUi()) stringResource(R.string.translation_offline) else null,
        reference = reference,
        footnote = translator,
        dark = dark,
        onShare = { ShareCards.show(label, verse.arabic, verse.translation, reference) }
    )
}

@Composable
private fun HadithCard(hadith: Hadith, dark: Boolean) {
    val context = LocalContext.current
    val reference = stringResource(R.string.src_bukhari, hadith.ref.number)
    val empty = hadith.arabic == null && hadith.translation == null
    val label = stringResource(R.string.hadith_of_day)
    ReflectionCard(
        label = label,
        arabic = hadith.arabic,
        text = hadith.translation,
        missingText = if (empty) stringResource(R.string.hadith_offline) else null,
        reference = reference,
        footnote = if (hadith.englishFallback) stringResource(R.string.hadith_english_note) else null,
        dark = dark,
        onShare = { ShareCards.show(label, hadith.arabic, hadith.translation, reference) }
    )
}

@Composable
private fun isArabicUi(): Boolean = stringResource(R.string.lang_code) == "ar"

@Composable
private fun ReflectionCard(
    label: String,
    arabic: String?,
    text: String?,
    missingText: String?,
    reference: String,
    footnote: String?,
    dark: Boolean,
    onShare: () -> Unit
) {
    var open by rememberSaveable(reference) { mutableStateOf(false) }
    val ink = if (dark) Color.White else Sky.Ink
    val soft = if (dark) Color(0xFFC9D2EE) else Sky.InkSoft
    val muted = if (dark) Color(0xFFA9B6DA) else Sky.Muted
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (dark) Sky.NightCard else Sky.Card,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .animateContentSize()
            .clickable { open = !open }
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(label, color = if (dark) Sky.Moon else Sky.Amber, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                IconButton(onClick = onShare) {
                    Icon(Icons.Outlined.Share, contentDescription = stringResource(R.string.share), tint = muted)
                }
            }
            if (!arabic.isNullOrBlank()) {
                Text(
                    arabic,
                    style = ArabicStyle,
                    fontSize = 22.sp,
                    lineHeight = 40.sp,
                    color = ink,
                    maxLines = if (open) Int.MAX_VALUE else 4,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (!text.isNullOrBlank()) {
                Text(
                    text,
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    color = soft,
                    maxLines = if (open) Int.MAX_VALUE else 5,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (missingText != null) Text(missingText, fontSize = 13.sp, color = muted)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(reference, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = muted, modifier = Modifier.weight(1f))
                Spacer(Modifier.width(8.dp))
                Text(stringResource(if (open) R.string.read_less else R.string.read_more), fontSize = 12.sp, color = ink)
            }
            if (footnote != null) Text(footnote, fontSize = 11.sp, color = muted)
        }
    }
}

fun share(context: Context, parts: List<String>) {
    val text = (parts.filter { it.isNotBlank() } + context.getString(R.string.shared_from_app)).joinToString("\n\n")
    val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
    runCatching { context.startActivity(Intent.createChooser(intent, null)) }
}
