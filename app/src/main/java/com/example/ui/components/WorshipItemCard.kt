package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DaySpecificType
import com.example.ui.WorshipDisplayItem
import com.example.ui.theme.*

private data class DayCardColors(
    val cardBg: Color,
    val borderColor: Color,
    val themeColor: Color,
    val badgeBg: Color,
    val badgeTextColor: Color
)

@Composable
fun WorshipItemCard(
    item: WorshipDisplayItem,
    isActivePeriod: Boolean = false,
    onToggle: () -> Unit,
    onDeleteCustom: (() -> Unit)? = null,
    onOpenTasbihat: ((prayerKey: String) -> Unit)? = null,
    onOpenQuranSurah: ((surahNumber: Int) -> Unit)? = null,
    onOpenDua: ((queryOrCategory: String) -> Unit)? = null,
    onOpenCevsen: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val strings = com.example.ui.theme.LocalAppStrings.current
    var isExpanded by remember { mutableStateOf(false) }

    val isFarz = item.category == com.example.data.model.WorshipCategory.FARZ
    val isSunnet = item.category == com.example.data.model.WorshipCategory.SUNNET

    // Specific item action determinations
    val isTasbihat = item.id.contains("tasbihat", ignoreCase = true)
    val isNebeOrIstigfar = !isTasbihat && (item.id == "evening_istighfar_adhkar" ||
            item.title.contains("Nebe", ignoreCase = true) ||
            item.description.contains("Nebe", ignoreCase = true))
    val isYasin = !isTasbihat && (item.id == "morning_quran" ||
            item.title.contains("Yâsîn", ignoreCase = true) ||
            item.title.contains("Yasin", ignoreCase = true) ||
            item.description.contains("Yâsîn", ignoreCase = true) ||
            item.description.contains("Yasin", ignoreCase = true))
    val isMulk = !isTasbihat && (item.id == "mulk_surah" ||
            item.title.contains("Mülk", ignoreCase = true) ||
            item.title.contains("Tebâreke", ignoreCase = true) ||
            item.description.contains("Mülk", ignoreCase = true))
    val isKehf = !isTasbihat && (item.id == "friday_kahf_surah" ||
            item.title.contains("Kehf", ignoreCase = true) ||
            item.description.contains("Kehf", ignoreCase = true))
    val isFetih = !isTasbihat && (item.title.contains("Fetih", ignoreCase = true) ||
            item.description.contains("Fetih", ignoreCase = true))
    val isCevsen = !isTasbihat && (item.title.contains("Cevşen", ignoreCase = true) ||
            item.description.contains("Cevşen", ignoreCase = true))
    val isIstigfar = !isTasbihat && !isNebeOrIstigfar && (item.id == "seher_istighfar" ||
            item.id.contains("istighfar") ||
            item.title.contains("İstiğfar", ignoreCase = true) ||
            item.description.contains("İstiğfar", ignoreCase = true))
    val isGeneralQuran = !isTasbihat && item.category == com.example.data.model.WorshipCategory.KURAN &&
            !isNebeOrIstigfar && !isYasin && !isMulk && !isKehf && !isFetih
    val isGeneralDua = !isTasbihat && item.category == com.example.data.model.WorshipCategory.DUA &&
            !isIstigfar && !isNebeOrIstigfar

    val hasActionButtons = isTasbihat || isNebeOrIstigfar || isIstigfar || isYasin || isMulk || isKehf || isFetih ||
            isCevsen || isGeneralQuran || isGeneralDua ||
            (onDeleteCustom != null)

    val hasDetails = item.virtueOrHadith.isNotEmpty() ||
            !item.arabicDua.isNullOrEmpty() ||
            !item.turkishDua.isNullOrEmpty() ||
            !item.meaning.isNullOrEmpty() ||
            item.description.isNotEmpty() ||
            !item.rakahsOrCount.isNullOrEmpty() ||
            hasActionButtons

    // Day-specific dynamic coloring logic
    val (cardBg, borderColor, themeColor, badgeBg, badgeTextColor) = when {
        item.isCompleted -> {
            DayCardColors(
                Color(0xFFF0FDF4),
                Color(0xFFA7F3D0),
                MaterialTheme.colorScheme.primary,
                MaterialTheme.colorScheme.primaryContainer,
                MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
        isActivePeriod -> {
            if (isFarz) {
                // Vakti gelmiş FARZ (Çok belirgin)
                DayCardColors(
                    Color(0xFFDCFCE7),
                    Color(0xFF22C55E),
                    Color(0xFF166534),
                    Color(0xFFBBF7D0),
                    Color(0xFF14532D)
                )
            } else if (isSunnet) {
                // Vakti gelmiş SÜNNET (Belirgin Teal)
                DayCardColors(
                    Color(0xFFCCFBF1),
                    Color(0xFF14B8A6),
                    Color(0xFF0F766E),
                    Color(0xFF99F6E4),
                    Color(0xFF115E59)
                )
            } else {
                // Vakti gelmiş diğer ibadetler
                DayCardColors(
                    Color(0xFFF3E8FF),
                    Color(0xFFC084FC),
                    Color(0xFF7E22CE),
                    Color(0xFFE9D5FF),
                    Color(0xFF581C87)
                )
            }
        }
        item.daySpecificType != DaySpecificType.NONE -> {
            when (item.daySpecificType) {
                DaySpecificType.FRIDAY -> DayCardColors(Color(0xFFECFDF5), Color(0xFF6EE7B7), MaterialTheme.colorScheme.primary, Color(0xFFD1FAE5), Color(0xFF047857))
                DaySpecificType.THURSDAY -> DayCardColors(Color(0xFFFFFBEB), Color(0xFFFCD34D), Color(0xFFD97706), Color(0xFFFEF3C7), Color(0xFF92400E))
                DaySpecificType.MONDAY -> DayCardColors(Color(0xFFEFF6FF), Color(0xFF93C5FD), Color(0xFF2563EB), Color(0xFFDBEAFE), Color(0xFF1D4ED8))
                DaySpecificType.SPECIAL_DAY -> DayCardColors(Color(0xFFFFF1F2), Color(0xFFFDA4AF), Color(0xFFE11D48), Color(0xFFFFE4E6), Color(0xFFBE185D))
                else -> DayCardColors(Color.White, Color(0xFFE2E8F0), MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.surfaceVariant, MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        else -> {
            if (isFarz) {
                // Vakti gelmemiş FARZ (Hafif yeşil/gri)
                DayCardColors(
                    Color(0xFFF8FAFC),
                    Color(0xFF94A3B8),
                    Color(0xFF166534),
                    Color(0xFFE2E8F0),
                    Color(0xFF0F172A)
                )
            } else if (isSunnet) {
                // Vakti gelmemiş SÜNNET (Hafif teal/gri)
                DayCardColors(
                    Color(0xFFF8FAFC),
                    Color(0xFF94A3B8),
                    Color(0xFF0F766E),
                    Color(0xFFE2E8F0),
                    Color(0xFF0F172A)
                )
            } else {
                DayCardColors(
                    Color.White,
                    Color(0xFFE2E8F0),
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.surfaceVariant,
                    MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 2.5.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = androidx.compose.foundation.BorderStroke(if (isActivePeriod || item.daySpecificType != DaySpecificType.NONE || isFarz || isSunnet) 1.2.dp else 1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (item.isCompleted) 0.dp else if (isActivePeriod) 2.dp else 0.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp)
        ) {
            // Day badge if applicable (e.g. "Cuma Gününe Özel", "Perşembe Gününe Özel", "Pazartesi Gününe Özel")
            if (item.dayBadge != null) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = badgeBg,
                    modifier = Modifier.padding(bottom = 5.dp)
                ) {
                    Text(
                        text = item.dayBadge,
                        color = badgeTextColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
                    )
                }
            }

            // Ana Satır: İbadet İsmi ve Tamamla Butonu + Açılır Ok
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Sol Taraf: İbadetin İsmi
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = if (item.isCompleted) FontWeight.SemiBold else FontWeight.Bold,
                    color = if (item.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    lineHeight = 19.sp,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { if (hasDetails) isExpanded = !isExpanded else onToggle() }
                        .padding(end = 8.dp)
                )

                // Sağ Taraf: Tamamla / Yapıldı Butonu ve Detay Oku
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (item.isCompleted) {
                        Button(
                            onClick = onToggle,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = themeColor,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = strings.doneState,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = strings.doneState,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        OutlinedButton(
                            onClick = onToggle,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = cardBg,
                                contentColor = themeColor
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                width = 1.1.dp,
                                color = themeColor.copy(alpha = 0.85f)
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CheckCircle,
                                contentDescription = com.example.ui.theme.LocalAppStrings.current.completeAction,
                                modifier = Modifier.size(13.dp),
                                tint = themeColor
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = if (item.isCompleted) com.example.ui.theme.LocalAppStrings.current.completedAction else com.example.ui.theme.LocalAppStrings.current.completeAction,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColor
                            )
                        }
                    }

                    if (hasDetails) {
                        IconButton(
                            onClick = { isExpanded = !isExpanded },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = if (isExpanded) "Detayları Gizle" else "Detayları Göster",
                                tint = if (isExpanded) themeColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Açılır-Kapanır Bölüm: Hızlı Eylemler (Nebe Oku, İstiğfar Çek vb.), Rekat/Adet, Kategori, Açıklama, Hadis, Dualar, Münacat ve Sünnetler
            AnimatedVisibility(
                visible = isExpanded && hasDetails,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                ) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        thickness = 0.8.dp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    // 1. Durum: Tüm Namaz Tesbihatları (Sabah, Öğle, İkindi, Akşam, Yatsı)
                    if (isTasbihat) {
                        if (onOpenTasbihat != null) {
                            val prayerKey = when {
                                item.id.contains("fajr", ignoreCase = true) -> "FAJR"
                                item.id.contains("dhuhr", ignoreCase = true) -> "DHUHR"
                                item.id.contains("asr", ignoreCase = true) -> "ASR"
                                item.id.contains("maghrib", ignoreCase = true) -> "MAGHRIB"
                                item.id.contains("isha", ignoreCase = true) -> "ISHA"
                                else -> "FAJR"
                            }
                            Button(
                                onClick = { onOpenTasbihat(prayerKey) },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = Color.White
                                ),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .height(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.actionStartTasbih,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    } else if (isNebeOrIstigfar) {
                        // 2. Durum: İstiğfar & Nebe Kartı (Üstte Nebe Suresi Oku, Altta İstiğfar Çek)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (onOpenQuranSurah != null) {
                                Button(
                                    onClick = { onOpenQuranSurah(78) },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.primary,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp),
                                        tint = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.actionReadNebe,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            if (onOpenDua != null) {
                                Button(
                                    onClick = { onOpenDua("Tevbe & İstiğfar") },
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = Color.White
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TouchApp,
                                        contentDescription = null,
                                        modifier = Modifier.size(17.dp),
                                        tint = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = strings.actionPerformIstighfar,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Açıklama Metni
                        if (item.description.isNotEmpty()) {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                            )
                        }

                        // Hadis / Fazilet Kartı
                        if (item.virtueOrHadith.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                border = androidx.compose.foundation.BorderStroke(0.8.dp, MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier
                                            .size(15.dp)
                                            .padding(top = 1.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.virtueOrHadith,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    } else {
                        // 3. Durum: Diğer Tüm İbadetler (Namazlar, Sünnetler, Diğer Sureler ve Zikirler)
                        if (isIstigfar || isYasin || isMulk || isKehf || isFetih || isCevsen || isGeneralQuran || isGeneralDua) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isIstigfar && onOpenDua != null) {
                                    Button(
                                        onClick = { onOpenDua("Tevbe & İstiğfar") },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.TouchApp,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.actionPerformIstighfar, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                } else if (isYasin && onOpenQuranSurah != null) {
                                    Button(
                                        onClick = { onOpenQuranSurah(36) },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.actionReadYasin, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                } else if (isMulk && onOpenQuranSurah != null) {
                                    Button(
                                        onClick = { onOpenQuranSurah(67) },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.actionReadMulk, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                } else if (isKehf && onOpenQuranSurah != null) {
                                    Button(
                                        onClick = { onOpenQuranSurah(18) },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.actionReadKehf, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                } else if (isFetih && onOpenQuranSurah != null) {
                                    Button(
                                        onClick = { onOpenQuranSurah(48) },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.actionReadFetih, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                } else if (isCevsen && onOpenCevsen != null) {
                                    Button(
                                        onClick = onOpenCevsen,
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Shield,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.actionReadCevsen, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                } else if (isGeneralQuran && onOpenQuranSurah != null) {
                                    Button(
                                        onClick = { onOpenQuranSurah(1) },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.actionReadQuran, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                } else if (isGeneralDua && onOpenDua != null) {
                                    Button(
                                        onClick = { onOpenDua(item.title) },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            contentColor = Color.White
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.TouchApp,
                                            contentDescription = null,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(strings.actionOpenInDuas, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Rozetler: Rekat / Miktar ve Kategori
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 6.dp)
                        ) {
                            if (!item.rakahsOrCount.isNullOrEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = item.rakahsOrCount,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            val strings = com.example.ui.theme.LocalAppStrings.current
                            val catName = when (item.category) {
                                com.example.data.model.WorshipCategory.FARZ -> strings.catFarz
                                com.example.data.model.WorshipCategory.SUNNET -> strings.catSunnet
                                com.example.data.model.WorshipCategory.NAFILE -> strings.catNafile
                                com.example.data.model.WorshipCategory.ZIKIR -> strings.catZikir
                                com.example.data.model.WorshipCategory.DUA -> strings.catDua
                                com.example.data.model.WorshipCategory.KURAN -> strings.catKuran
                                com.example.data.model.WorshipCategory.RAMAZAN -> strings.catRamazan
                                com.example.data.model.WorshipCategory.OZEL_GUN -> strings.catOzelGun
                            }
                            
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = catName,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }

                        // Açıklama Metni
                        if (item.description.isNotEmpty()) {
                            Text(
                                text = item.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }

                        // Arapça Dua / Metin
                        if (!item.arabicDua.isNullOrEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = item.arabicDua,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }

                        // Türkçe Okunuş
                        if (!item.turkishDua.isNullOrEmpty()) {
                            Column(modifier = Modifier.padding(vertical = 3.dp)) {
                                Text(
                                    text = "Okunuşu:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = item.turkishDua,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        // Anlamı / Meali
                        if (!item.meaning.isNullOrEmpty()) {
                            Column(modifier = Modifier.padding(vertical = 3.dp)) {
                                Text(
                                    text = "Anlamı:",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                Text(
                                    text = item.meaning,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    lineHeight = 16.sp
                                )
                            }
                        }

                        // Hadis / Fazilet / Sünnet / Münacat Kartı
                        if (item.virtueOrHadith.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                border = androidx.compose.foundation.BorderStroke(0.8.dp, MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier
                                            .size(15.dp)
                                            .padding(top = 1.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = item.virtueOrHadith,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }

                    // Özel ibadet silme butonu
                    if (onDeleteCustom != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onDeleteCustom,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFFE11D48)
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECDD3)),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .align(Alignment.End)
                                .height(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Sil",
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Özel İbadeti Sil", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
