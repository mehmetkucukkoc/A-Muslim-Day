package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.KazaEntity
import com.example.ui.theme.*
import com.example.ui.theme.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KazaTrackerScreen(
    kazaRecord: KazaEntity,
    onUpdateKaza: (KazaEntity) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showEditDebtDialog by remember { mutableStateOf(false) }

    // Total namaz kaza
    val totalPrayerKaza = remember(kazaRecord) {
        kazaRecord.fajrCount + kazaRecord.dhuhrCount + kazaRecord.asrCount +
                kazaRecord.maghribCount + kazaRecord.ishaCount + kazaRecord.witrCount
    }

    fun updateCount(prayerType: String, delta: Int) {
        val updated = when (prayerType) {
            "fajr" -> kazaRecord.copy(fajrCount = maxOf(0, kazaRecord.fajrCount + delta))
            "dhuhr" -> kazaRecord.copy(dhuhrCount = maxOf(0, kazaRecord.dhuhrCount + delta))
            "asr" -> kazaRecord.copy(asrCount = maxOf(0, kazaRecord.asrCount + delta))
            "maghrib" -> kazaRecord.copy(maghribCount = maxOf(0, kazaRecord.maghribCount + delta))
            "isha" -> kazaRecord.copy(ishaCount = maxOf(0, kazaRecord.ishaCount + delta))
            "witr" -> kazaRecord.copy(witrCount = maxOf(0, kazaRecord.witrCount + delta))
            "fasting" -> kazaRecord.copy(fastingCount = maxOf(0, kazaRecord.fastingCount + delta))
            else -> kazaRecord
        }
        onUpdateKaza(updated)
    }

    androidx.activity.compose.BackHandler(onBack = onClose)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Spacer(modifier = Modifier.height(2.dp))
        GradientHeader(
            title = LocalAppStrings.current.kazaTitle,
            onNavigateBack = onClose,
            gradientColors = listOf(Color(0xFFBE123C), Color(0xFFE11D48), Color(0xFFF43F5E)),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            // 1. Özet Kartı
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 0.5.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = LocalAppStrings.current.kazaTotalDebt,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "$totalPrayerKaza",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = if (totalPrayerKaza > 0) Color(0xFFE11D48) else MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = "${kazaRecord.fastingCount}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            Button(
                                onClick = { showEditDebtDialog = true },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = "Düzenle",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = com.example.ui.theme.LocalAppStrings.current.kazaEnterAmount,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // 2. Namaz Vakitleri Kaza Sayaçları
            item {
                Text(
                    text = LocalAppStrings.current.kazaPrayerTimes,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            item {
                KazaRowItem(
                    title = "Sabah Namazı Kazası",
                    subtitle = "2 Rekat Farz",
                    count = kazaRecord.fajrCount,
                    onIncrement = { updateCount("fajr", 1) },
                    onDecrement = { updateCount("fajr", -1) }
                )
            }

            item {
                KazaRowItem(
                    title = "Öğle Namazı Kazası",
                    subtitle = "4 Rekat Farz",
                    count = kazaRecord.dhuhrCount,
                    onIncrement = { updateCount("dhuhr", 1) },
                    onDecrement = { updateCount("dhuhr", -1) }
                )
            }

            item {
                KazaRowItem(
                    title = "İkindi Namazı Kazası",
                    subtitle = "4 Rekat Farz",
                    count = kazaRecord.asrCount,
                    onIncrement = { updateCount("asr", 1) },
                    onDecrement = { updateCount("asr", -1) }
                )
            }

            item {
                KazaRowItem(
                    title = "Akşam Namazı Kazası",
                    subtitle = "3 Rekat Farz",
                    count = kazaRecord.maghribCount,
                    onIncrement = { updateCount("maghrib", 1) },
                    onDecrement = { updateCount("maghrib", -1) }
                )
            }

            item {
                KazaRowItem(
                    title = "Yatsı Namazı Kazası",
                    subtitle = "4 Rekat Farz",
                    count = kazaRecord.ishaCount,
                    onIncrement = { updateCount("isha", 1) },
                    onDecrement = { updateCount("isha", -1) }
                )
            }

            item {
                KazaRowItem(
                    title = "Vitir Vacip Kazası",
                    subtitle = "3 Rekat Vacip",
                    count = kazaRecord.witrCount,
                    onIncrement = { updateCount("witr", 1) },
                    onDecrement = { updateCount("witr", -1) }
                )
            }

            // 3. Oruç Kazası
            item {
                Text(
                    text = LocalAppStrings.current.kazaFasting,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            item {
                KazaRowItem(
                    title = LocalAppStrings.current.fastKazaTitle,
                    subtitle = LocalAppStrings.current.fastKazaSubtitle,
                    count = kazaRecord.fastingCount,
                    onIncrement = { updateCount("fasting", 1) },
                    onDecrement = { updateCount("fasting", -1) }
                )
            }

            item {
                // Bilgilendirme Notu
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = LocalAppStrings.current.kazaInfoText,
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }

    // Toplu Miktar Giriş Dialogu
    if (showEditDebtDialog) {
        var fajrInput by remember { mutableStateOf(kazaRecord.fajrCount.toString()) }
        var dhuhrInput by remember { mutableStateOf(kazaRecord.dhuhrCount.toString()) }
        var asrInput by remember { mutableStateOf(kazaRecord.asrCount.toString()) }
        var maghribInput by remember { mutableStateOf(kazaRecord.maghribCount.toString()) }
        var ishaInput by remember { mutableStateOf(kazaRecord.ishaCount.toString()) }
        var witrInput by remember { mutableStateOf(kazaRecord.witrCount.toString()) }
        var fastingInput by remember { mutableStateOf(kazaRecord.fastingCount.toString()) }

        AlertDialog(
            onDismissRequest = { showEditDebtDialog = false },
            title = {
                Text(
                    text = LocalAppStrings.current.kazaEditTotal,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = fajrInput,
                            onValueChange = { fajrInput = it },
                            label = { Text("Sabah (Vakit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = dhuhrInput,
                            onValueChange = { dhuhrInput = it },
                            label = { Text("Öğle (Vakit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = asrInput,
                            onValueChange = { asrInput = it },
                            label = { Text("İkindi (Vakit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = maghribInput,
                            onValueChange = { maghribInput = it },
                            label = { Text("Akşam (Vakit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = ishaInput,
                            onValueChange = { ishaInput = it },
                            label = { Text("Yatsı (Vakit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = witrInput,
                            onValueChange = { witrInput = it },
                            label = { Text("Vitir (Vakit)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = fastingInput,
                            onValueChange = { fastingInput = it },
                            label = { Text("Oruç (Gün)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = kazaRecord.copy(
                            fajrCount = fajrInput.toIntOrNull() ?: 0,
                            dhuhrCount = dhuhrInput.toIntOrNull() ?: 0,
                            asrCount = asrInput.toIntOrNull() ?: 0,
                            maghribCount = maghribInput.toIntOrNull() ?: 0,
                            ishaCount = ishaInput.toIntOrNull() ?: 0,
                            witrCount = witrInput.toIntOrNull() ?: 0,
                            fastingCount = fastingInput.toIntOrNull() ?: 0
                        )
                        onUpdateKaza(updated)
                        showEditDebtDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(com.example.ui.theme.LocalAppStrings.current.kazaSave, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDebtDialog = false }) {
                    Text(com.example.ui.theme.LocalAppStrings.current.kazaCancel, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            },
            shape = RoundedCornerShape(16.dp),
            containerColor = Color.White
        )
    }
}

@Composable
fun KazaRowItem(
    title: String,
    subtitle: String,
    count: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 0.5.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Decrement Button (-)
                IconButton(
                    onClick = onDecrement,
                    enabled = count > 0,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(if (count > 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Azalt",
                        tint = if (count > 0) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Count Badge
                Box(
                    modifier = Modifier
                        .widthIn(min = 46.dp)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$count",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = if (count > 0) Color(0xFFE11D48) else MaterialTheme.colorScheme.onPrimaryContainer,
                        textAlign = TextAlign.Center
                    )
                }

                // Increment Button (+)
                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Arttır",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
