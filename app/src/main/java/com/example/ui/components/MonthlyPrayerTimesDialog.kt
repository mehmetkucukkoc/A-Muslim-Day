package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*
import com.example.util.CityLocation
import com.example.util.PrayerTimesCalculator
import com.example.util.PrayerTimesData
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyPrayerTimesScreen(
    city: CityLocation,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = com.example.ui.theme.LocalAppStrings.current
    val userLocale = when (strings) {
        is com.example.ui.theme.EnglishStrings -> java.util.Locale("en")
        is com.example.ui.theme.ArabicStrings -> java.util.Locale("ar")
        is com.example.ui.theme.IndonesianStrings -> java.util.Locale("id")
        is com.example.ui.theme.UrduStrings -> java.util.Locale("ur")
        else -> java.util.Locale("tr", "TR")
    }
    var selectedTab by remember { mutableIntStateOf(0) } // 0: 30 Günlük İmsakiye, 1: Kandiller & Özel Geceler, 2: İftar Menüsü & Hadisler

    // Handle back button press
    androidx.activity.compose.BackHandler(onBack = onDismiss)

    // Live circular timer state
    var nowCalendar by remember { mutableStateOf(Calendar.getInstance()) }
    LaunchedEffect(Unit) {
        while (isActive) {
            nowCalendar = Calendar.getInstance()
            delay(1000) // update seconds
        }
    }

    val todayTimes = remember(city, nowCalendar.get(Calendar.DAY_OF_YEAR)) {
        PrayerTimesCalculator.calculateTimes(city, Calendar.getInstance())
    }

    // Calculate live seconds to Iftar (Maghrib) or Sahur (Imsak)
    val (countdownLabel, countdownSeconds, isCountdownToIftar) = remember(todayTimes, nowCalendar) {
        val nowMin = nowCalendar.get(Calendar.HOUR_OF_DAY) * 60 + nowCalendar.get(Calendar.MINUTE)
        val nowSec = nowMin * 60 + nowCalendar.get(Calendar.SECOND)

        val imsakParts = todayTimes.fajr.split(":").map { it.toInt() }
        val imsakSec = (imsakParts[0] * 60 + imsakParts[1]) * 60

        val iftarParts = todayTimes.maghrib.split(":").map { it.toInt() }
        val iftarSec = (iftarParts[0] * 60 + iftarParts[1]) * 60

        if (nowSec < imsakSec) {
            Triple(strings.timeUntilImsak, imsakSec - nowSec, false)
        } else if (nowSec < iftarSec) {
            Triple(strings.timeUntilIftar, iftarSec - nowSec, true)
        } else {
            val nextSahurSec = (24 * 3600) + imsakSec - nowSec
            Triple(strings.timeUntilNextImsak, nextSahurSec, false)
        }
    }

    val hours = countdownSeconds / 3600
    val minutes = (countdownSeconds % 3600) / 60
    val seconds = countdownSeconds % 60
    val formattedCountdown = String.format("%02d:%02d:%02d", hours, minutes, seconds)

    // Generate 30 days of prayer times starting today
    val monthlyTimes = remember(city, userLocale) {
        val list = mutableListOf<Pair<String, PrayerTimesData>>()
        val sdf = SimpleDateFormat("dd MMM EEE", userLocale)
        val cal = Calendar.getInstance()

        for (i in 0 until 30) {
            val dateLabel = if (i == 0) "${strings.today} (${sdf.format(cal.time)})" else sdf.format(cal.time)
            val times = PrayerTimesCalculator.calculateTimes(city, cal)
            list.add(Pair(dateLabel, times))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        list
    }

    val kandilList = remember {
        listOf(
            Triple(strings.kandilRegaibTitle, strings.kandilRegaibDate, strings.kandilRegaibDesc),
            Triple(strings.kandilMirajTitle, strings.kandilMirajDate, strings.kandilMirajDesc),
            Triple(strings.kandilBeratTitle, strings.kandilBeratDate, strings.kandilBeratDesc),
            Triple(strings.ramadanStartTitle, strings.ramadanStartDate, strings.ramadanStartDesc),
            Triple(strings.kandilQadrTitle, strings.kandilQadrDate, strings.kandilQadrDesc),
            Triple(strings.eidFitrTitle, strings.eidFitrDate, strings.eidFitrDesc),
            Triple(strings.eidAdhaTitle, strings.eidAdhaDate, strings.eidAdhaDesc)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DateRange,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = strings.monthlyTimesTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = city.name,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = strings.notifBack)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            // Live Circular Countdown Card (İftara / Sahura Kalan Süre)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = if (isCountdownToIftar) {
                                        listOf(Color(0xFF047857), Color(0xFF059669), Color(0xFF10B981))
                                    } else {
                                        listOf(Color(0xFF581C87), Color(0xFF7E22CE), Color(0xFF9333EA))
                                    }
                                ),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = countdownLabel,
                                    color = Color.White.copy(alpha = 0.9f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = formattedCountdown,
                                    color = Color.White,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "${strings.today} ${strings.prayerFajr}: ${todayTimes.fajr} • ${strings.prayerMaghrib}: ${todayTimes.maghrib}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.5.sp
                                )
                            }

                            // Share Today's Iftar times
                            IconButton(
                                onClick = {
                                    val text = "🌙 ${city.name} ${strings.monthlyTimesTitle}:\n${strings.prayerFajr}: ${todayTimes.fajr}\n${strings.prayerSunrise}: ${todayTimes.sunrise}\n${strings.prayerDhuhr}: ${todayTimes.dhuhr}\n${strings.prayerAsr}: ${todayTimes.asr}\n${strings.prayerMaghrib}: ${todayTimes.maghrib}\n${strings.prayerIsha}: ${todayTimes.isha}\n\n(${strings.appTitle})"
                                    val sendIntent = Intent().apply {
                                        action = Intent.ACTION_SEND
                                        putExtra(Intent.EXTRA_TEXT, text)
                                        type = "text/plain"
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, strings.shareIftarTimes))
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Share,
                                    contentDescription = strings.duaShare,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // 3'lü Segment: 📅 30 Günlük İmsakiye | 🌟 Kandiller | 🥣 İftar Menüsü & Hadis
                TabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.clip(RoundedCornerShape(16.dp)),
                    indicator = {},
                    divider = {}
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(strings.tabImsakiye, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(strings.tabKandiller, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        text = { Text(strings.tabIftarMenu, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                when (selectedTab) {
                    0 -> {
                        // 30-Day Table View
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 7.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.tableDate, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.3f))
                                Text(strings.prayerFajr, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                Text(strings.prayerSunrise, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                Text(strings.prayerDhuhr, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                Text(strings.prayerAsr, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                Text(strings.prayerMaghrib, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                Text(strings.prayerIsha, color = Color.White, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            itemsIndexed(monthlyTimes) { idx, item ->
                                val isTodayRow = idx == 0
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isTodayRow) MaterialTheme.colorScheme.primaryContainer else if (idx % 2 == 0) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                                    border = if (isTodayRow) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = item.first,
                                            fontSize = 10.5.sp,
                                            fontWeight = if (isTodayRow) FontWeight.Black else FontWeight.Medium,
                                            color = if (isTodayRow) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1.3f)
                                        )
                                        Text(item.second.fajr, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                        Text(item.second.sunrise, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                        Text(item.second.dhuhr, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                        Text(item.second.asr, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                        Text(item.second.maghrib, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = AppleRoseDark, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                        Text(item.second.isha, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, modifier = Modifier.weight(0.9f))
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        // Kandiller & Mübarek Geceler
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(kandilList) { (title, date, desc) ->
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.secondaryContainer
                                            ) {
                                                Text(date, fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(desc, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Sünnet İftar Menüsü & Sahih Oruç Hadisleri
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Restaurant, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(strings.iftarSunnahGuide, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(strings.ramadanRules, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, lineHeight = 16.sp)
                                    }
                                }
                            }

                            item {
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(strings.sahihHadith, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF92400E))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(strings.fastingJoyHadith, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF78350F))
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(strings.fastingJoyHadithSource, fontSize = 10.5.sp, color = Color(0xFFB45309))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
