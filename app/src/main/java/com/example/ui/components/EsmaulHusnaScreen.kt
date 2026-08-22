package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.DhikrEntity
import com.example.data.model.EsmaulHusna
import com.example.ui.theme.*
import com.example.util.EsmaulHusnaCatalog

import androidx.compose.material.icons.outlined.Share

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EsmaulHusnaScreen(
    onClose: () -> Unit,
    onSaveDhikrCount: ((DhikrEntity) -> Unit)? = null,
    favoriteIds: Set<String> = emptySet(),
    onToggleFavorite: (id: String, title: String, arabic: String, meaning: String, source: String, category: String) -> Unit = { _, _, _, _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val strings = com.example.ui.theme.LocalAppStrings.current
    androidx.activity.compose.BackHandler(onBack = onClose)

    var activeEsmaDhikr by remember { mutableStateOf<DhikrEntity?>(null) }
    var localShareData by remember { mutableStateOf<Triple<String, String, String>?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        GradientHeader(
            title = strings.tabEsmaulHusna,
            onNavigateBack = onClose,
            gradientColors = listOf(Color(0xFF0F766E), Color(0xFF0D9488), Color(0xFF14B8A6)),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(EsmaulHusnaCatalog.names, key = { it.id }) { esma ->
                val esmaFavId = "esma_${esma.id}"
                val isFav = esmaFavId in favoriteIds
                EsmaCard(
                    esma = esma,
                    isFavorite = isFav,
                    strings = strings,
                    onToggleFavorite = {
                        onToggleFavorite(
                            esmaFavId,
                            "${esma.id}. ${esma.name}",
                            esma.arabic,
                            strings.esmaTranslations[esma.id] ?: esma.meaning,
                            "${strings.ebcedValue}: ${esma.zikrCount}",
                            strings.tabEsmaulHusna
                        )
                    },
                    onStartDhikr = {
                        activeEsmaDhikr = DhikrEntity(
                            dhikrKey = "esma_${esma.id}",
                            title = esma.name,
                            arabicText = esma.arabic,
                            meaning = strings.esmaTranslations[esma.id] ?: esma.meaning,
                            target = esma.zikrCount,
                            count = 0
                        )
                    },
                    onShare = {
                        localShareData = Triple(
                            "${esma.arabic}\n\n${esma.name}: ${strings.esmaTranslations[esma.id] ?: esma.meaning}\n\n${strings.ebcedValue}: ${esma.zikrCount}",
                            strings.tabEsmaulHusna,
                            "${esma.id}. ${esma.name}"
                        )
                    }
                )
            }
        }
    }

    if (localShareData != null) {
        ShareCardDialog(
            content = localShareData!!.first,
            title = localShareData!!.second,
            source = localShareData!!.third,
            onDismiss = { localShareData = null }
        )
    }

    // Esma-ül Hüsna Zikirmatik Modalı
    activeEsmaDhikr?.let { dhikr ->
        InteractiveTasbihModal(
            dhikr = dhikr,
            onIncrement = {
                val updated = dhikr.copy(count = dhikr.count + 1)
                activeEsmaDhikr = updated
                onSaveDhikrCount?.invoke(updated)
            },
            onDecrement = {
                if (dhikr.count > 0) {
                    val updated = dhikr.copy(count = dhikr.count - 1)
                    activeEsmaDhikr = updated
                    onSaveDhikrCount?.invoke(updated)
                }
            },
            onReset = {
                val updated = dhikr.copy(count = 0)
                activeEsmaDhikr = updated
                onSaveDhikrCount?.invoke(updated)
            },
            onDismiss = {
                activeEsmaDhikr = null
            }
        )
    }
}

@Composable
private fun EsmaCard(
    esma: EsmaulHusna,
    isFavorite: Boolean = false,
    strings: AppStrings,
    onToggleFavorite: () -> Unit = {},
    onStartDhikr: () -> Unit,
    onShare: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onStartDhikr() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            // Üst Satır: No + Türkçe İsim | Arapça Hat
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = esma.id.toString(),
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = esma.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Text(
                    text = esma.arabic,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Right
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Anlam
            Text(
                text = strings.esmaTranslations[esma.id] ?: esma.meaning,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Alt Satır: Ebced Sayısı & Başla Butonu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Ebced Rozeti
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFEF3C7),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = strings.ebced,
                            tint = Color(0xFFD97706),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${strings.ebced}: ${esma.zikrCount}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Star else Icons.Default.StarBorder,
                            contentDescription = if (isFavorite) strings.removeFromFav else strings.addToFav,
                            tint = if (isFavorite) Color(0xFFF59E0B) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onShare,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Share,
                            contentDescription = "Paylaş",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Başla Butonu (Zikirmatik Açılır Penceresi Olarak Başlatır)
                    Button(
                        onClick = onStartDhikr,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.startDhikr,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
