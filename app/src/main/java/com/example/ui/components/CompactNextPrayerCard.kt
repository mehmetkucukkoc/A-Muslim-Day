package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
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
import com.example.util.PrayerTimesCalculator
import com.example.util.PrayerTimesData

@Composable
fun CompactNextPrayerCard(
    prayerTimes: PrayerTimesData,
    selectedCity: CityLocation,
    onCitySelected: (CityLocation) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenPrayerCheck: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showCityMenu by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF022C22), // Very Dark Teal
                            Color(0xFF065F46), // Deep Forest Green
                            Color(0xFF0D9488)  // Bright Teal
                        )
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Sol Bölüm: Sıradaki Vakit ve Geri Sayım (Yatay ve Ferah Düzen)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(enabled = onOpenPrayerCheck != null) {
                            onOpenPrayerCheck?.invoke()
                        }
                        .padding(vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = translatePrayerName(prayerTimes.nextPrayerName, com.example.ui.theme.LocalAppStrings.current),
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.3.sp,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${prayerTimes.remainingTimeFormatted
    .replace("sa", com.example.ui.theme.LocalAppStrings.current.hoursShort)
    .replace("dk", com.example.ui.theme.LocalAppStrings.current.minutesShort)} ${com.example.ui.theme.LocalAppStrings.current.timeRemaining}",
                            color = Color(0xFFCCFBF1),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Sağ Bölüm: Konum & Şehir Seçici + Bildirim
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Şehir Seçim Rozeti (Temiz ve Taşmayan Görünüm)
                    val displayCityName = remember(selectedCity.name) {
                        val firstPart = selectedCity.name.split(",").firstOrNull()?.trim() ?: selectedCity.name
                        if (firstPart.length > 14) firstPart.take(13) + "…" else firstPart
                    }

                    Box {
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showCityMenu = true },
                            color = Color.White.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = com.example.ui.theme.LocalAppStrings.current.selectCity,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = displayCityName,
                                    color = Color.White,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = showCityMenu,
                            onDismissRequest = { showCityMenu = false },
                            modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                        ) {
                            PrayerTimesCalculator.defaultCities.forEach { city ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = city.name,
                                            fontSize = 13.sp,
                                            fontWeight = if (city.name == selectedCity.name) FontWeight.Bold else FontWeight.Normal,
                                            color = if (city.name == selectedCity.name) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                                        )
                                    },
                                    onClick = {
                                        onCitySelected(city)
                                        showCityMenu = false
                                    }
                                )
                            }
                        }
                    }

                    // Bildirim Ayarları Butonu
                    Surface(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .clickable { onOpenNotificationSettings() },
                        color = Color.White.copy(alpha = 0.18f),
                        shape = CircleShape
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Bildirim Ayarları",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
