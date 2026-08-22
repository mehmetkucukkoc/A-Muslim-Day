package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.PrayerTasbihatCatalog
import com.example.util.TasbihatStep

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTasbihatScreen(
    initialPrayerKey: String = "FAJR",
    onClose: (() -> Unit)? = null,
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (id: String, title: String, arabic: String, meaning: String, source: String, category: String) -> Unit = { _, _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val strings = com.example.ui.theme.LocalAppStrings.current
    val context = LocalContext.current
    if (onClose != null) {
        BackHandler(onBack = onClose)
    }

    val tasbihatList = remember(strings) { PrayerTasbihatCatalog.getLocalizedTasbihats(strings) }
    var selectedPrayerIndex by remember {
        val initialIndex = tasbihatList.indexOfFirst {
            it.prayerKey.equals(initialPrayerKey, ignoreCase = true)
        }.coerceAtLeast(0)
        mutableIntStateOf(initialIndex)
    }

    val currentTasbihat = tasbihatList[selectedPrayerIndex]

    // Step Counters State Map for interactive counting
    val stepCounts = remember(selectedPrayerIndex) {
        mutableStateMapOf<Int, Int>().apply {
            currentTasbihat.steps.forEach { step ->
                put(step.stepOrder, 0)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        GradientHeader(
            title = "${strings.tasbihatTitle} - ${currentTasbihat.prayerName}",
            onNavigateBack = { onClose?.invoke() },
            gradientColors = listOf(Color(0xFF047857), Color(0xFF059669), Color(0xFF10B981)),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Vakit Seçim Sekmeleri (Sabah, Öğle, İkindi, Akşam, Yatsı) - Sade & Temiz
            ScrollableTabRow(
                selectedTabIndex = selectedPrayerIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                edgePadding = 16.dp,
                divider = {}
            ) {
                tasbihatList.forEachIndexed { index, item ->
                    val isSelected = selectedPrayerIndex == index
                    Tab(
                        selected = isSelected,
                        onClick = { selectedPrayerIndex = index },
                        text = {
                            Text(
                                text = item.tabName,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 14.sp,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Vakit Bilgi Başlığı Kartı
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 0.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mosque,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(22.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = currentTasbihat.prayerName,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${strings.tasbihatAsrSharifLabel}: ${currentTasbihat.asrSharifTitle}",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = "${currentTasbihat.steps.size} ${strings.tasbihatSectionCountLabel}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Maddeler Halinde Tesbihat Kartları
                itemsIndexed(currentTasbihat.steps, key = { _, s -> "${currentTasbihat.prayerKey}_${s.stepOrder}" }) { index, step ->
                    val count = stepCounts[step.stepOrder] ?: 0
                    val isTargetDone = step.countTarget > 1 && count >= step.countTarget

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (isTargetDone) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant),
                        shadowElevation = 0.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            // Sıra Rozeti ve Okunma Vakti (Örn: "1.", "2." ve "Farzdan Sonra Okunur")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    // Sıra Rozeti (1., 2. vb.)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isTargetDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "${step.stepOrder}.",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isTargetDone) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Okunma Zamanı / Kuralı Rozeti
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = step.timingBadge,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                // Favori, Kopyala & Paylaş Butonları
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val tasbihatFavId = "tasbihat_${currentTasbihat.prayerKey}_${step.stepOrder}"
                                    val isFav = tasbihatFavId in favoriteIds

                                    IconButton(
                                        onClick = {
                                            onToggleFavorite(
                                                tasbihatFavId,
                                                "${currentTasbihat.prayerName} - ${step.title}",
                                                step.arabicText,
                                                step.turkishMeaning.ifBlank { step.turkishReading },
                                                "${currentTasbihat.prayerName} (${step.timingBadge})",
                                                strings.gridTasbihat
                                            )
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = if (isFav) strings.duaRemoveFavorite else strings.duaAddFavorite,
                                            tint = if (isFav) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(17.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            val clip = "${step.stepOrder}. ${step.title} (${step.timingBadge})\n\n${step.arabicText}\n\n${strings.pronunciationLabel}\n${step.turkishReading}\n\n${strings.meaningLabel}\n${step.turkishMeaning}"
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(ClipData.newPlainText(step.title, clip))
                                            Toast.makeText(context, "${step.title} ${strings.copied}", Toast.LENGTH_SHORT).show()
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.ContentCopy,
                                            contentDescription = strings.duaCopy,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            val shareText = "📿 ${currentTasbihat.prayerName} - ${step.stepOrder}. ${strings.tasbihatItemLabel} (${step.timingBadge}):\n${step.title}\n\n${step.arabicText}\n\n${strings.pronunciationLabel}\n${step.turkishReading}\n\n${strings.meaningLabel}\n${step.turkishMeaning}\n\n(${strings.appTitle})"
                                            val sendIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                putExtra(Intent.EXTRA_TEXT, shareText)
                                                type = "text/plain"
                                            }
                                            context.startActivity(Intent.createChooser(sendIntent, strings.tasbihatShareTitle))
                                        },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Share,
                                            contentDescription = strings.duaShare,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Madde Başlığı & Alt Açıklama
                            Text(
                                text = step.title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (step.subtitle.isNotBlank()) {
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = step.subtitle,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Arapça Metin
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primaryContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = step.arabicText,
                                    fontSize = 19.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    lineHeight = 33.sp,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Okunuşu
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = strings.pronunciationLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = step.turkishReading,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 19.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            // Anlamı
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = strings.meaningLabel,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = step.turkishMeaning,
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        lineHeight = 18.sp
                                    )
                                }
                            }

                            // Fazilet Notu (Varsa)
                            if (step.noteOrVirtue.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Info,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = step.noteOrVirtue,
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            lineHeight = 16.sp
                                        )
                                    }
                                }
                            }

                            // Sayaç Butonu (Hedef > 1 ise: örn 10 Tehlilat, 7 Ecirna, 33-33-33 Tesbih)
                            if (step.countTarget > 1) {
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Button(
                                        onClick = {
                                            val current = stepCounts[step.stepOrder] ?: 0
                                            val next = current + 1
                                            stepCounts[step.stepOrder] = next
                                            if (next == step.countTarget) {
                                                Toast.makeText(context, "${step.title} ${strings.completed} (${step.countTarget}x)", Toast.LENGTH_SHORT).show()
                                            }
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        colors = ButtonDefaults.buttonColors(
                                             containerColor = if (isTargetDone) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (isTargetDone) Icons.Default.CheckCircle else Icons.Default.TouchApp,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isTargetDone) "${strings.tasbihatCompletedCount} ($count / ${step.countTarget})" else "${strings.tasbihatCountButtonLabel}: $count / ${step.countTarget}",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                    }

                                    if (count > 0) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        IconButton(
                                            onClick = { stepCounts[step.stepOrder] = 0 },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = strings.tasbihatResetTooltip,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
