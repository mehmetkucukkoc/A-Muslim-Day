package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.LocalAppStrings
import com.example.data.local.PrayerNotificationEntity
import com.example.ui.theme.*
import com.example.util.PrayerTimesData

@Composable
fun NotificationSettingsScreen(
    notificationSettings: List<PrayerNotificationEntity>,
    prayerTimes: PrayerTimesData,
    onUpdateSetting: (PrayerNotificationEntity) -> Unit,
    onEnableAll: (Boolean) -> Unit,
    onTestNotification: (PrayerNotificationEntity) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    androidx.activity.compose.BackHandler(onBack = onClose)
    
    var selectedCategoryIndex by remember { mutableIntStateOf(0) }
    val categories = listOf(
        strings.notifCatAll,
        strings.notifCatPrayer,
        strings.notifCatFasting,
        strings.notifCatDhikr
    )
    
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }
    
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasNotificationPermission = isGranted
    }
    
    val allEnabled = notificationSettings.isNotEmpty() && notificationSettings.all { it.isEnabled }
    
    // Yalnızca geçerli anahtarları listele
    val validKeys = remember {
        listOf("FAJR", "SUNRISE", "DUHA", "DHUHR", "ASR", "MAGHRIB", "AWWABIN", "ISHA", "TAHAJJUD", "IFTAR", "SAHUR", "FASTING_SUNNAH", "FRIDAY_KAHF", "MORNING_DHIKR", "EVENING_DHIKR", "NIGHT_MULK")
    }
    
    // Gelen ayarları filtrele (çöp/eski kayıtları gizle)
    val cleanSettings = remember(notificationSettings) {
        validKeys.mapNotNull { key -> 
            notificationSettings.find { it.prayerKey == key } 
        }
    }
    
    val filteredSettings = remember(cleanSettings, selectedCategoryIndex) {
        when (selectedCategoryIndex) {
            1 -> cleanSettings.filter {
                it.prayerKey in listOf("FAJR", "SUNRISE", "DUHA", "DHUHR", "ASR", "MAGHRIB", "AWWABIN", "ISHA", "TAHAJJUD")
            }
            2 -> cleanSettings.filter {
                it.prayerKey in listOf("IFTAR", "SAHUR", "FASTING_SUNNAH")
            }
            3 -> cleanSettings.filter {
                it.prayerKey in listOf("FRIDAY_KAHF", "MORNING_DHIKR", "EVENING_DHIKR", "NIGHT_MULK")
            }
            else -> cleanSettings
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
    ) {
        // 1. Üst Başlık & Geri Butonu (Sabit)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(36.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = strings.notifBack,
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = strings.notificationScreenTitle,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        
        // 2. Kategori Sekmeleri (Scrollable Tab Row)
        ScrollableTabRow(
            selectedTabIndex = selectedCategoryIndex,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.primary,
            edgePadding = 14.dp,
            divider = {},
            indicator = { tabPositions ->
                if (selectedCategoryIndex < tabPositions.size) {
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedCategoryIndex]),
                        color = MaterialTheme.colorScheme.primary,
                        height = 3.dp
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
        ) {
            categories.forEachIndexed { index, title ->
                Tab(
                    selected = selectedCategoryIndex == index,
                    onClick = { selectedCategoryIndex = index },
                    text = { 
                        Text(
                            text = title, 
                            fontWeight = if (selectedCategoryIndex == index) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 14.sp
                        ) 
                    },
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 3. İzin Uyarısı
            if (!hasNotificationPermission) {
                item(key = "permission_warning") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.notifPermissionNeededTitle,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = strings.notifPermissionNeededDesc,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                                )
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                TextButton(onClick = {
                                    permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                }) {
                                    Text(strings.notifGrantPermission, color = MaterialTheme.colorScheme.onErrorContainer, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            
            // 4. Genel Kontrol (Tümünü Aç/Kapat)
            item(key = "master_toggle") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                        .size(42.dp)
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = strings.notifEnableAllTitle,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (allEnabled) strings.notifAllActiveDesc else strings.notifSomeInactiveDesc,
                                        fontSize = 12.sp,
                                        color = if (allEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            
                            Switch(
                                checked = allEnabled,
                                onCheckedChange = { enable ->
                                    onEnableAll(enable)
                                },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            )
                        }
                    }
                }
            }

            // 5. Seçili Kategori İçeriği
            items(
                items = filteredSettings,
                key = { it.prayerKey }
            ) { setting ->
                EnhancedNotificationCard(
                    setting = setting,
                    timeString = getCalculatedTimeString(setting.prayerKey, prayerTimes, strings),
                    strings = strings,
                    onUpdate = onUpdateSetting,
                    onTest = { onTestNotification(setting) }
                )
            }
            
            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
private fun EnhancedNotificationCard(
    setting: PrayerNotificationEntity,
    timeString: String,
    strings: AppStrings,
    onUpdate: (PrayerNotificationEntity) -> Unit,
    onTest: () -> Unit
) {
    var expandedOffsetMenu by remember { mutableStateOf(false) }
    val offsetOptions = listOf(0, 10, 15, 30, 45, 60)

    val icon = getNotificationIcon(setting.prayerKey)
    val categoryBadge = getCategoryBadge(setting.prayerKey, strings)
    val localizedDisplayName = getNotificationDisplayName(setting.prayerKey, setting.displayName, strings)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (setting.isEnabled) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (setting.isEnabled) 1.dp else 0.dp),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (setting.isEnabled) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Ana Başlık Satırı & Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(
                                if (setting.isEnabled) categoryBadge.color.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surfaceVariant,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (setting.isEnabled) categoryBadge.color else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = localizedDisplayName,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (setting.isEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = categoryBadge.color.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    text = categoryBadge.label,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = categoryBadge.color,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }

                            if (timeString.isNotEmpty()) {
                                Text(
                                    text = strings.notifTimePrefix.format(timeString),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (setting.isEnabled) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Switch(
                    checked = setting.isEnabled,
                    onCheckedChange = { isChecked ->
                        onUpdate(setting.copy(isEnabled = isChecked))
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = MaterialTheme.colorScheme.primary,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                )
            }

            // Aktif ise Detay Ayarları
            if (setting.isEnabled) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Zamanlama Seçici Dropdown
                    Box {
                        OutlinedButton(
                            onClick = { expandedOffsetMenu = true },
                            shape = RoundedCornerShape(16.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.onSurface
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (setting.offsetMinutes == 0) strings.notifExactTime else strings.notifMinBefore.format(setting.offsetMinutes),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        DropdownMenu(
                            expanded = expandedOffsetMenu,
                            onDismissRequest = { expandedOffsetMenu = false }
                        ) {
                            offsetOptions.forEach { offset ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = if (offset == 0) strings.notifExactTimeWithZero else strings.notifMinBeforeDropdown.format(offset),
                                            fontWeight = if (setting.offsetMinutes == offset) FontWeight.Bold else FontWeight.Normal,
                                            color = if (setting.offsetMinutes == offset) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        onUpdate(setting.copy(offsetMinutes = offset))
                                        expandedOffsetMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Ses & Titreşim Chip'leri
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = setting.soundEnabled,
                            onClick = { onUpdate(setting.copy(soundEnabled = !setting.soundEnabled)) },
                            label = { Text(strings.notifSound, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (setting.soundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )

                        FilterChip(
                            selected = setting.vibrationEnabled,
                            onClick = { onUpdate(setting.copy(vibrationEnabled = !setting.vibrationEnabled)) },
                            label = { Text(strings.notifVibrate, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Vibration,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Test Bildirimi Satırı
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (setting.offsetMinutes == 0) strings.notifTimingExactDesc else strings.notifTimingAdvanceDesc.format(setting.offsetMinutes),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    TextButton(
                        onClick = onTest,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.notifSendTest,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            }
        }
    }
}

private data class CategoryBadgeInfo(val label: String, val color: Color)

@Composable
private fun getCategoryBadge(prayerKey: String, strings: AppStrings): CategoryBadgeInfo {
    val upperKey = prayerKey.uppercase().trim()
    return when {
        upperKey in listOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA") -> CategoryBadgeInfo(strings.notifBadgeFard, MaterialTheme.colorScheme.onPrimaryContainer)
        upperKey in listOf("SUNRISE", "DUHA", "AWWABIN") -> CategoryBadgeInfo(strings.notifBadgeSunnahNafl, MaterialTheme.colorScheme.onSecondaryContainer)
        upperKey in listOf("TAHAJJUD") -> CategoryBadgeInfo(strings.notifBadgeNight, ApplePurple)
        upperKey in listOf("IFTAR", "SAHUR", "FASTING_SUNNAH") || upperKey.contains("IFTAR") || upperKey.contains("SAHUR") -> CategoryBadgeInfo(strings.notifBadgeFasting, AppleFlame)
        upperKey in listOf("FRIDAY_KAHF") -> CategoryBadgeInfo(strings.notifBadgeFriday, MaterialTheme.colorScheme.onTertiaryContainer)
        upperKey in listOf("MORNING_DHIKR", "EVENING_DHIKR", "NIGHT_MULK") -> CategoryBadgeInfo(strings.notifBadgeDhikr, MaterialTheme.colorScheme.primary)
        else -> CategoryBadgeInfo(strings.notifBadgeWorship, MaterialTheme.colorScheme.onPrimaryContainer)
    }
}

private fun getNotificationIcon(prayerKey: String): ImageVector {
    val upperKey = prayerKey.uppercase().trim()
    return when {
        upperKey == "FAJR" -> Icons.Default.NightsStay
        upperKey == "SUNRISE" || upperKey == "DUHA" -> Icons.Default.WbSunny
        upperKey in listOf("DHUHR", "ASR", "MAGHRIB", "ISHA") -> Icons.Default.Mosque
        upperKey == "AWWABIN" -> Icons.Default.WbTwilight
        upperKey == "TAHAJJUD" -> Icons.Default.NightsStay
        upperKey in listOf("IFTAR", "FASTING_IFTAR") || upperKey.contains("IFTAR") -> Icons.Default.WbTwilight
        upperKey in listOf("SAHUR", "FASTING_SAHUR") || upperKey.contains("SAHUR") -> Icons.Default.NightsStay
        upperKey == "FASTING_SUNNAH" -> Icons.Default.CheckCircle
        upperKey == "FRIDAY_KAHF" -> Icons.Default.MenuBook
        upperKey in listOf("MORNING_DHIKR", "EVENING_DHIKR") -> Icons.Default.TouchApp
        upperKey == "NIGHT_MULK" -> Icons.Default.MenuBook
        else -> Icons.Default.NotificationsActive
    }
}

private fun getCalculatedTimeString(prayerKey: String, times: PrayerTimesData, strings: AppStrings): String {
    val upperKey = prayerKey.uppercase().trim()
    return when {
        upperKey == "FAJR" -> times.fajr
        upperKey == "SUNRISE" -> times.sunrise
        upperKey == "DUHA" -> strings.notifDuhaTime
        upperKey == "DHUHR" -> times.dhuhr
        upperKey == "ASR" -> times.asr
        upperKey == "MAGHRIB" -> times.maghrib
        upperKey in listOf("IFTAR", "FASTING_IFTAR") || upperKey.contains("IFTAR") -> "${times.maghrib} ${strings.notifIftarSuffix}"
        upperKey in listOf("SAHUR", "FASTING_SAHUR") || upperKey.contains("SAHUR") -> "${times.fajr} ${strings.notifSahurSuffix}"
        upperKey == "AWWABIN" -> strings.notifAwwabinTime
        upperKey == "ISHA" -> times.isha
        upperKey == "TAHAJJUD" -> times.tahajjud
        upperKey == "FASTING_SUNNAH" -> strings.notifFastingSunnahTime
        upperKey == "FRIDAY_KAHF" -> strings.notifFridayKahfTime
        upperKey == "MORNING_DHIKR" -> times.sunrise
        upperKey == "EVENING_DHIKR" -> times.maghrib
        upperKey == "NIGHT_MULK" -> "22:30"
        else -> ""
    }
}
