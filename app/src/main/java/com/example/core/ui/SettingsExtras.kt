package com.example.core.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.core.data.CoreRepository
import com.example.core.model.Prayer
import com.example.core.model.Profile
import com.example.core.notify.AdhanSettings
import com.example.core.notify.ReminderScheduler
import com.example.core.time.PrayerOffsets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val OkGreen = Color(0xFF2E8B57)
private val WarnAmber = Color(0xFFC77700)

@StringRes
private fun shortPrayerName(p: Prayer): Int = when (p) {
    Prayer.FAJR -> R.string.pt_s_fajr
    Prayer.SUNRISE -> R.string.pt_s_sunrise
    Prayer.DHUHR -> R.string.pt_s_dhuhr
    Prayer.ASR -> R.string.pt_s_asr
    Prayer.MAGHRIB -> R.string.pt_s_maghrib
    Prayer.ISHA -> R.string.pt_s_isha
}

@StringRes
fun adhanPresetName(p: AdhanSettings.Preset): Int = when (p) {
    AdhanSettings.Preset.CLASSIC -> R.string.adhan_preset_classic
    AdhanSettings.Preset.AAQIB -> R.string.adhan_preset_aaqib
    AdhanSettings.Preset.LONG -> R.string.adhan_preset_long
}

/** Where today's times come from, plus the per-prayer minute fine-tuning. [onChanged] reloads and reschedules. */
@Composable
fun TimesSourceRows(profile: Profile, onChanged: () -> Unit) {
    val context = LocalContext.current
    val repo = remember { CoreRepository(context) }
    val place = profile.place
    val diyanet = place != null && repo.times.diyanet.appliesTo(profile)
    val source = when {
        diyanet -> repo.times.diyanet.districtLabel(place!!)
            ?.let { stringResource(R.string.set_times_source_diyanet, it) }
            ?: stringResource(R.string.set_times_source_diyanet_pending)
        else -> stringResource(R.string.set_times_source_calc)
    }
    var showTune by remember { mutableStateOf(false) }
    var adjusted by remember { mutableStateOf(PrayerOffsets.any(context)) }

    ExtraRow(stringResource(R.string.set_times_source), source, onClick = null)
    HorizontalDivider(color = Sky.Line, modifier = Modifier.padding(start = 16.dp))
    ExtraRow(
        stringResource(R.string.set_fine_tune),
        stringResource(if (adjusted) R.string.set_fine_tune_some else R.string.set_fine_tune_d),
        onClick = { showTune = true }
    )

    if (showTune) {
        FineTuneDialog(onDismiss = {
            showTune = false
            adjusted = PrayerOffsets.any(context)
            onChanged()
        })
    }
}

@Composable
private fun FineTuneDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var version by remember { mutableIntStateOf(0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Sky.Card,
        title = { Text(stringResource(R.string.set_fine_tune), color = Sky.Ink) },
        text = {
            Column {
                Text(stringResource(R.string.set_fine_tune_d), fontSize = 13.sp, color = Sky.Muted)
                Spacer(Modifier.size(8.dp))
                Prayer.values().forEach { p ->
                    val value = remember(version) { PrayerOffsets.get(context, p) }
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Text(stringResource(shortPrayerName(p)), fontSize = 15.sp, color = Sky.Ink, modifier = Modifier.weight(1f))
                        IconButton(onClick = { PrayerOffsets.set(context, p, value - 1); version++ }, enabled = value > -PrayerOffsets.LIMIT) {
                            Text("−", fontSize = 22.sp, color = Sky.Ink)
                        }
                        Text(
                            if (value == 0) "0" else stringResource(R.string.minutes_signed_fmt, value),
                            fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                            color = if (value == 0) Sky.Muted else Sky.Ink,
                            modifier = Modifier.width(64.dp)
                        )
                        IconButton(onClick = { PrayerOffsets.set(context, p, value + 1); version++ }, enabled = value < PrayerOffsets.LIMIT) {
                            Text("+", fontSize = 22.sp, color = Sky.Ink)
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.fine_tune_done), color = Sky.Ink) } },
        dismissButton = {
            TextButton(onClick = { PrayerOffsets.reset(context); version++ }) {
                Text(stringResource(R.string.fine_tune_reset), color = Sky.Muted)
            }
        }
    )
}

/** Row that opens the list of ready-made, openly licensed adhan recordings. */
@Composable
fun AdhanPresetRow(onPicked: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    ExtraRow(stringResource(R.string.adhan_presets), stringResource(R.string.adhan_presets_d), onClick = { open = true })
    if (open) AdhanPresetDialog(onDismiss = { open = false }, onPicked = { open = false; onPicked() })
}

@Composable
private fun AdhanPresetDialog(onDismiss: () -> Unit, onPicked: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf<AdhanSettings.Preset?>(null) }
    var failed by remember { mutableStateOf(false) }
    val current = remember { AdhanSettings.preset(context) }
    AlertDialog(
        onDismissRequest = { if (busy == null) onDismiss() },
        containerColor = Sky.Card,
        title = { Text(stringResource(R.string.adhan_presets), color = Sky.Ink) },
        text = {
            Column {
                AdhanSettings.Preset.values().forEach { p ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable(enabled = busy == null) {
                            busy = p
                            failed = false
                            scope.launch {
                                val ok = withContext(Dispatchers.IO) { AdhanSettings.downloadPreset(context, p) }
                                busy = null
                                if (ok) onPicked() else failed = true
                            }
                        }.padding(vertical = 6.dp)
                    ) {
                        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
                            if (busy == p) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = Sky.Ink)
                            else RadioButton(selected = current == p, onClick = null, colors = RadioButtonDefaults.colors(selectedColor = Sky.Ink))
                        }
                        Text(stringResource(adhanPresetName(p)), fontSize = 15.sp, color = Sky.Ink)
                    }
                }
                if (busy != null) Text(stringResource(R.string.adhan_downloading), fontSize = 13.sp, color = Sky.Muted)
                if (failed) Text(stringResource(R.string.adhan_download_failed), fontSize = 13.sp, color = WarnAmber)
                Spacer(Modifier.size(10.dp))
                Text(stringResource(R.string.adhan_credit_title), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Sky.Muted)
                AdhanSettings.Preset.values().forEach { p ->
                    Text(p.credit, fontSize = 11.sp, color = Sky.Muted, lineHeight = 15.sp)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, enabled = busy == null) { Text(stringResource(R.string.fine_tune_done), color = Sky.Ink) }
        }
    )
}

/** Shows, on one card, the three things that decide whether reminders arrive on time. */
@Composable
fun ReliabilityCard() {
    val context = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                tick++
                ReminderScheduler.rescheduleAll(context)
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose { owner.lifecycle.removeObserver(observer) }
    }
    val notifOk = remember(tick) { NotificationManagerCompat.from(context).areNotificationsEnabled() }
    val exactOk = remember(tick) { ReminderScheduler.canScheduleExact(context) }
    // Reminders use exact, idle-proof alarms, so the battery optimisation exemption is not needed.
    val problems = listOf(notifOk, exactOk).count { !it }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Sky.Card,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column {
            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.rel_title), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink, modifier = Modifier.weight(1f))
                Box(
                    Modifier.background((if (problems == 0) OkGreen else WarnAmber).copy(alpha = 0.14f), CircleShape)
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        if (problems == 0) stringResource(R.string.rel_all_ok) else stringResource(R.string.rel_needs_fmt, problems),
                        fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (problems == 0) OkGreen else WarnAmber
                    )
                }
            }
            Text(
                stringResource(R.string.rel_intro2), fontSize = 13.sp, color = Sky.Muted,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 4.dp)
            )
            StatusRow(R.string.rel_notifications, notifOk, R.string.rel_notifications_ok, R.string.rel_notifications_off) {
                openNotificationSettings(context)
            }
            HorizontalDivider(color = Sky.Line, modifier = Modifier.padding(start = 16.dp))
            StatusRow(R.string.rel_exact, exactOk, R.string.rel_exact_ok, R.string.rel_exact_off) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    launch(context, Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}")))
                }
            }
            Text(
                stringResource(R.string.rel_tip), fontSize = 12.sp, color = Sky.Muted, lineHeight = 17.sp,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 14.dp)
            )
        }
    }
}

@Composable
private fun StatusRow(@StringRes title: Int, ok: Boolean, @StringRes okText: Int, @StringRes badText: Int, onFix: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onFix).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            if (ok) Icons.Filled.CheckCircle else Icons.Filled.ErrorOutline,
            contentDescription = null,
            tint = if (ok) OkGreen else WarnAmber,
            modifier = Modifier.size(22.dp)
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(title), fontSize = 15.sp, color = Sky.Ink)
            Text(stringResource(if (ok) okText else badText), fontSize = 13.sp, color = if (ok) Sky.Muted else WarnAmber)
        }
    }
}

@Composable
private fun ExtraRow(title: String, value: String, onClick: (() -> Unit)?) {
    Column(
        Modifier.fillMaxWidth().let { if (onClick != null) it.clickable(onClick = onClick) else it }.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(title, fontSize = 15.sp, color = Sky.Ink)
        Text(value, fontSize = 13.sp, color = Sky.Muted)
    }
}

private fun ignoresBatteryOptimizations(context: Context): Boolean {
    val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return true
    return pm.isIgnoringBatteryOptimizations(context.packageName)
}

private fun openNotificationSettings(context: Context) {
    val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    } else {
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
    }
    if (!launch(context, intent)) {
        launch(context, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")))
    }
}

private fun launch(context: Context, intent: Intent): Boolean = runCatching {
    context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    true
}.getOrDefault(false)
