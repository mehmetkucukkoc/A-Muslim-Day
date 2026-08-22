package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.CityLocation
import com.example.util.HijriDateInfo
import com.example.util.PrayerTimesCalculator
import com.example.util.PrayerTimesData

@Composable
fun PrayerHeaderCard(
    prayerTimes: PrayerTimesData,
    hijriInfo: HijriDateInfo,
    selectedCity: CityLocation,
    onCitySelected: (CityLocation) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCityMenu by remember { mutableStateOf(false) }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF065F46), // Deep rich emerald
                            Color(0xFF047857), // Apple emerald
                            Color(0xFF0F766E)  // Dark teal
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(18.dp)
        ) {
            Column {
                // Top Row: City Picker & Notification Quick Jump
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // City Picker Pill (Apple iOS Translucent Glass Style)
                    Box {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showCityMenu = true },
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = "Şehir Seçimi",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = selectedCity.name,
                                    color = Color.White,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showCityMenu,
                            onDismissRequest = { showCityMenu = false }
                        ) {
                            PrayerTimesCalculator.defaultCities.forEach { city ->
                                DropdownMenuItem(
                                    text = { Text(city.name, fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        onCitySelected(city)
                                        showCityMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Notification Button
                    IconButton(
                        onClick = onOpenNotificationSettings,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.18f), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Ezan Bildirim Ayarları",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Countdown Live Banner (Apple Fitness Dynamic Stat Box)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Black.copy(alpha = 0.22f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = translatePrayerName(prayerTimes.nextPrayerName, com.example.ui.theme.LocalAppStrings.current),
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "${prayerTimes.remainingTimeFormatted.replace("sa", com.example.ui.theme.LocalAppStrings.current.hoursShort).replace("dk", com.example.ui.theme.LocalAppStrings.current.minutesShort)} ${com.example.ui.theme.LocalAppStrings.current.timeRemaining}",
                                color = MaterialTheme.colorScheme.secondary,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        // Mini Clock Arc Indicator
                        Surface(
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.15f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "LIVE",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 6 Prayer Times Horizontal Bar (Apple Watch Time Capsules)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PrayerTimePill(com.example.ui.theme.LocalAppStrings.current.prayerFajr, prayerTimes.fajr, isActive = prayerTimes.activePrayerIndex == 0)
                    PrayerTimePill(com.example.ui.theme.LocalAppStrings.current.prayerSunrise, prayerTimes.sunrise, isActive = prayerTimes.activePrayerIndex == 1)
                    PrayerTimePill(com.example.ui.theme.LocalAppStrings.current.prayerDhuhr, prayerTimes.dhuhr, isActive = prayerTimes.activePrayerIndex == 2)
                    PrayerTimePill(com.example.ui.theme.LocalAppStrings.current.prayerAsr, prayerTimes.asr, isActive = prayerTimes.activePrayerIndex == 3)
                    PrayerTimePill(com.example.ui.theme.LocalAppStrings.current.prayerMaghrib, prayerTimes.maghrib, isActive = prayerTimes.activePrayerIndex == 4)
                    PrayerTimePill(com.example.ui.theme.LocalAppStrings.current.prayerIsha, prayerTimes.isha, isActive = prayerTimes.activePrayerIndex == 5)
                }
            }
        }
    }
}

@Composable
private fun PrayerTimePill(
    name: String,
    time: String,
    isActive: Boolean
) {
    val bgColor = if (isActive) MaterialTheme.colorScheme.secondary else Color.White.copy(alpha = 0.14f)
    val textColor = if (isActive) Color(0xFF78350F) else Color.White
    val subColor = if (isActive) Color(0xFF78350F).copy(alpha = 0.85f) else Color.White.copy(alpha = 0.75f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .padding(horizontal = 7.dp, vertical = 7.dp)
    ) {
        Text(
            text = name,
            color = subColor,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = time,
            color = textColor,
            fontSize = 12.5.sp,
            fontWeight = if (isActive) FontWeight.Black else FontWeight.Bold
        )
    }
}

fun translatePrayerName(name: String, strings: com.example.ui.theme.AppStrings): String {
    return when {
        name.contains("İmsak", true) || name.contains("Sabah", true) || name.contains("Fajr", true) -> strings.prayerFajr
        name.contains("Güneş", true) || name.contains("Sunrise", true) -> strings.prayerSunrise
        name.contains("Öğle", true) || name.contains("Dhuhr", true) -> strings.prayerDhuhr
        name.contains("İkindi", true) || name.contains("Asr", true) -> strings.prayerAsr
        name.contains("Akşam", true) || name.contains("Maghrib", true) -> strings.prayerMaghrib
        name.contains("Yatsı", true) || name.contains("Isha", true) -> strings.prayerIsha
        else -> name
    }
}
