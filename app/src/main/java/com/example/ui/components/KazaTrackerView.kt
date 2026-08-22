package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.KazaEntity
import com.example.ui.theme.*
import com.example.ui.theme.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun KazaTrackerView(
    kazaRecord: KazaEntity,
    onUpdateKaza: (KazaEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var editDialogItem by remember { mutableStateOf<Pair<String, Int>?>(null) } // (FieldKey, CurrentCount)

    val strings = com.example.ui.theme.LocalAppStrings.current
    val userLocale = remember(strings) {
        when (strings) {
            is com.example.ui.theme.EnglishStrings -> java.util.Locale("en")
            is com.example.ui.theme.ArabicStrings -> java.util.Locale("ar")
            is com.example.ui.theme.IndonesianStrings -> java.util.Locale("id")
            is com.example.ui.theme.UrduStrings -> java.util.Locale("ur")
            else -> java.util.Locale("tr", "TR")
        }
    }
    var selectedPaceDaysPerDay by remember { mutableIntStateOf(6) } // 1 vakit (1), 1 tam gün (6), 2 tam gün (12)

    val totalPrayerKaza = remember(kazaRecord) {
        kazaRecord.fajrCount + kazaRecord.dhuhrCount + kazaRecord.asrCount +
                kazaRecord.maghribCount + kazaRecord.ishaCount + kazaRecord.witrCount
    }

    val estimatedDays = remember(totalPrayerKaza, selectedPaceDaysPerDay) {
        if (totalPrayerKaza == 0) 0 else {
            val pace = selectedPaceDaysPerDay.coerceAtLeast(1)
            (totalPrayerKaza + pace - 1) / pace
        }
    }

    val estimatedFinishDateStr = remember(estimatedDays, userLocale) {
        if (estimatedDays == 0) "Borcunuz Yok" else {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, estimatedDays)
            val sdf = SimpleDateFormat("d MMMM yyyy", userLocale)
            sdf.format(cal.time)
        }
    }

    val fontScale = LocalFontScale.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // 1. Özet & Akıllı Bitiş Tarihi Tahmin Kartı (Forecast Engine)
        item(key = "kaza_summary_card") {
            Spacer(modifier = Modifier.height(2.dp))
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (totalPrayerKaza == 0 && kazaRecord.fastingCount == 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .background(ApplePurple.copy(alpha = 0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Assessment,
                                    contentDescription = null,
                                    tint = ApplePurple,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = LocalAppStrings.current.kazaTotalPlan,
                                    fontSize = (15 * fontScale).sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (totalPrayerKaza == 0) "Elhamdülillah kaza namazı borcunuz bulunmuyor" else "Toplam $totalPrayerKaza vakit (~${totalPrayerKaza / 6} günlük kaza)",
                                    fontSize = (12 * fontScale).sp,
                                    color = if (totalPrayerKaza == 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (totalPrayerKaza > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Pace Selector (Günde kaç kaza kılınacak?)
                        Text(
                            text = "🎯 Günlük Kaza Hedef Temponuz:",
                            fontSize = (12 * fontScale).sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            FilterChip(
                                selected = selectedPaceDaysPerDay == 1,
                                onClick = { selectedPaceDaysPerDay = 1 },
                                label = { Text("Günde 1 Vakit", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = selectedPaceDaysPerDay == 6,
                                onClick = { selectedPaceDaysPerDay = 6 },
                                label = { Text("Günde 1 Günlük", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                            FilterChip(
                                selected = selectedPaceDaysPerDay == 12,
                                onClick = { selectedPaceDaysPerDay = 12 },
                                label = { Text("Günde 2 Günlük", fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Target Finish Date Forecast Banner
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EventAvailable,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text(
                                        text = "Tahmini Bitiş: $estimatedFinishDateStr",
                                        fontSize = (12.5 * fontScale).sp,
                                        fontWeight = FontWeight.Black,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = "Bu tempoyla yaklaşık $estimatedDays günde tüm kaza borçlarınızı sıfırlayabilirsiniz.",
                                        fontSize = (11 * fontScale).sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Namaz Kaza Kartları
        item(key = "kaza_prayers_header") {
            Text(
                text = "Vakit Namazları Kazası",
                fontSize = (13 * fontScale).sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }

        item(key = "fajr_kaza") {
            KazaCounterCard(
                title = "Sabah Namazı (2 Rekat)",
                count = kazaRecord.fajrCount,
                badge = "Farz",
                badgeColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onDelta = { delta ->
                    val newCount = (kazaRecord.fajrCount + delta).coerceAtLeast(0)
                    onUpdateKaza(kazaRecord.copy(fajrCount = newCount, lastUpdated = System.currentTimeMillis()))
                },
                onManualEdit = { editDialogItem = Pair("FAJR", kazaRecord.fajrCount) },
                fontScale = fontScale
            )
        }

        item(key = "dhuhr_kaza") {
            KazaCounterCard(
                title = "Öğle Namazı (4 Rekat)",
                count = kazaRecord.dhuhrCount,
                badge = "Farz",
                badgeColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onDelta = { delta ->
                    val newCount = (kazaRecord.dhuhrCount + delta).coerceAtLeast(0)
                    onUpdateKaza(kazaRecord.copy(dhuhrCount = newCount, lastUpdated = System.currentTimeMillis()))
                },
                onManualEdit = { editDialogItem = Pair("DHUHR", kazaRecord.dhuhrCount) },
                fontScale = fontScale
            )
        }

        item(key = "asr_kaza") {
            KazaCounterCard(
                title = "İkindi Namazı (4 Rekat)",
                count = kazaRecord.asrCount,
                badge = "Farz",
                badgeColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onDelta = { delta ->
                    val newCount = (kazaRecord.asrCount + delta).coerceAtLeast(0)
                    onUpdateKaza(kazaRecord.copy(asrCount = newCount, lastUpdated = System.currentTimeMillis()))
                },
                onManualEdit = { editDialogItem = Pair("ASR", kazaRecord.asrCount) },
                fontScale = fontScale
            )
        }

        item(key = "maghrib_kaza") {
            KazaCounterCard(
                title = "Akşam Namazı (3 Rekat)",
                count = kazaRecord.maghribCount,
                badge = "Farz",
                badgeColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onDelta = { delta ->
                    val newCount = (kazaRecord.maghribCount + delta).coerceAtLeast(0)
                    onUpdateKaza(kazaRecord.copy(maghribCount = newCount, lastUpdated = System.currentTimeMillis()))
                },
                onManualEdit = { editDialogItem = Pair("MAGHRIB", kazaRecord.maghribCount) },
                fontScale = fontScale
            )
        }

        item(key = "isha_kaza") {
            KazaCounterCard(
                title = "Yatsı Namazı (4 Rekat)",
                count = kazaRecord.ishaCount,
                badge = "Farz",
                badgeColor = MaterialTheme.colorScheme.onPrimaryContainer,
                onDelta = { delta ->
                    val newCount = (kazaRecord.ishaCount + delta).coerceAtLeast(0)
                    onUpdateKaza(kazaRecord.copy(ishaCount = newCount, lastUpdated = System.currentTimeMillis()))
                },
                onManualEdit = { editDialogItem = Pair("ISHA", kazaRecord.ishaCount) },
                fontScale = fontScale
            )
        }

        item(key = "witr_kaza") {
            KazaCounterCard(
                title = "Vitir Namazı (3 Rekat)",
                count = kazaRecord.witrCount,
                badge = "Vacip",
                badgeColor = MaterialTheme.colorScheme.onSecondaryContainer,
                onDelta = { delta ->
                    val newCount = (kazaRecord.witrCount + delta).coerceAtLeast(0)
                    onUpdateKaza(kazaRecord.copy(witrCount = newCount, lastUpdated = System.currentTimeMillis()))
                },
                onManualEdit = { editDialogItem = Pair("WITR", kazaRecord.witrCount) },
                fontScale = fontScale
            )
        }

        // 3. Oruç Kazası
        item(key = "kaza_fasting_header") {
            Text(
                text = "Oruç Kazası",
                fontSize = (13 * fontScale).sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, start = 4.dp)
            )
        }

        item(key = "fasting_kaza") {
            KazaCounterCard(
                title = LocalAppStrings.current.fastKazaTitle,
                count = kazaRecord.fastingCount,
                badge = "Gün",
                badgeColor = AppleFlame,
                onDelta = { delta ->
                    val newCount = (kazaRecord.fastingCount + delta).coerceAtLeast(0)
                    onUpdateKaza(kazaRecord.copy(fastingCount = newCount, lastUpdated = System.currentTimeMillis()))
                },
                onManualEdit = { editDialogItem = Pair("FASTING", kazaRecord.fastingCount) },
                fontScale = fontScale
            )
        }

        item(key = "kaza_bottom_spacer") {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    // Doğrudan sayı girme dialog'u
    editDialogItem?.let { (fieldKey, currentCount) ->
        var inputVal by remember { mutableStateOf(currentCount.toString()) }

        AlertDialog(
            onDismissRequest = { editDialogItem = null },
            title = {
                Text(
                    text = LocalAppStrings.current.kazaEditCount,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column {
                    Text(
                        text = "Kalan toplam kaza miktarını doğrudan giriniz:",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = inputVal,
                        onValueChange = { inputVal = it.filter { ch -> ch.isDigit() } },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val count = inputVal.toIntOrNull() ?: 0
                        val updated = when (fieldKey) {
                            "FAJR" -> kazaRecord.copy(fajrCount = count)
                            "DHUHR" -> kazaRecord.copy(dhuhrCount = count)
                            "ASR" -> kazaRecord.copy(asrCount = count)
                            "MAGHRIB" -> kazaRecord.copy(maghribCount = count)
                            "ISHA" -> kazaRecord.copy(ishaCount = count)
                            "WITR" -> kazaRecord.copy(witrCount = count)
                            "FASTING" -> kazaRecord.copy(fastingCount = count)
                            else -> kazaRecord
                        }
                        onUpdateKaza(updated.copy(lastUpdated = System.currentTimeMillis()))
                        editDialogItem = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(LocalAppStrings.current.apply)
                }
            },
            dismissButton = {
                TextButton(onClick = { editDialogItem = null }) {
                    Text(LocalAppStrings.current.cancel)
                }
            }
        )
    }
}

@Composable
private fun KazaCounterCard(
    title: String,
    count: Int,
    badge: String,
    badgeColor: Color,
    onDelta: (Int) -> Unit,
    onManualEdit: () -> Unit,
    fontScale: Float
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = title,
                        fontSize = (13.5 * fontScale).sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = badgeColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = badgeColor,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                        )
                    }
                }

                Surface(
                    onClick = onManualEdit,
                    color = Color.Transparent,
                    modifier = Modifier.padding(top = 2.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "$count",
                            fontSize = (19 * fontScale).sp,
                            fontWeight = FontWeight.Black,
                            color = if (count > 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "kalan ✎",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Hızlı butonlar: -1, +1, +5, +10
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // -1 Butonu
                FilledTonalButton(
                    onClick = { onDelta(-1) },
                    enabled = count > 0,
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 4.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = AppleRose.copy(alpha = 0.12f),
                        contentColor = AppleRose
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("-1", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                // +1 Butonu
                Button(
                    onClick = { onDelta(1) },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("+1", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                // +5 Butonu
                FilledTonalButton(
                    onClick = { onDelta(5) },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("+5", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }

                // +10 Butonu
                FilledTonalButton(
                    onClick = { onDelta(10) },
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("+10", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}
