package com.example.core.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.model.CalcMethod
import com.example.core.model.Density
import com.example.core.model.CalendarType
import com.example.core.model.Gender
import com.example.core.model.Madhhab
import com.example.core.model.Profile
import com.example.core.notify.ReminderScheduler
import com.example.core.notify.AdhanService
import com.example.core.notify.AdhanSettings
import com.example.core.notify.NextPrayerNotifier
import com.example.core.i18n.AppLanguage
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Man
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Woman
import androidx.compose.ui.graphics.vector.ImageVector

@StringRes fun methodName(m: CalcMethod): Int = when (m) {
    CalcMethod.MWL -> R.string.method_mwl
    CalcMethod.ISNA -> R.string.method_isna
    CalcMethod.EGYPT -> R.string.method_egypt
    CalcMethod.UMM_AL_QURA -> R.string.method_umm_al_qura
    CalcMethod.KARACHI -> R.string.method_karachi
    CalcMethod.TURKEY_DIYANET -> R.string.method_turkey
    CalcMethod.INDONESIA_KEMENAG -> R.string.method_kemenag
}

@StringRes fun madhhabName(m: Madhhab): Int = when (m) {
    Madhhab.HANAFI -> R.string.madhhab_hanafi
    Madhhab.SHAFII -> R.string.madhhab_shafii
    Madhhab.MALIKI -> R.string.madhhab_maliki
    Madhhab.HANBALI -> R.string.madhhab_hanbali
}

@StringRes fun genderName(g: Gender): Int = when (g) {
    Gender.MALE -> R.string.gender_male
    Gender.FEMALE -> R.string.gender_female
    Gender.UNSPECIFIED -> R.string.gender_unspecified
}

@StringRes fun textSizeName(t: TextSize): Int = when (t) {
    TextSize.SMALL -> R.string.ts_small
    TextSize.NORMAL -> R.string.ts_normal
    TextSize.LARGE -> R.string.ts_large
    TextSize.XLARGE -> R.string.ts_xlarge
}

@StringRes fun themeName(m: ThemeMode): Int = when (m) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

@StringRes fun calendarName(c: CalendarType): Int = when (c) {
    CalendarType.HIJRI -> R.string.calendar_hijri
    CalendarType.GREGORIAN -> R.string.calendar_gregorian
}

@StringRes fun densityTitle(d: Density): Int = when (d) {
    Density.ESSENTIAL -> R.string.density_essential_t
    Density.STANDARD -> R.string.density_standard_t
    Density.COMPLETE -> R.string.density_complete_t
}

@StringRes fun densityDetail(d: Density): Int = when (d) {
    Density.ESSENTIAL -> R.string.density_essential_d
    Density.STANDARD -> R.string.density_standard_d
    Density.COMPLETE -> R.string.density_complete_d
}

@StringRes fun densityName(d: Density): Int = when (d) {
    Density.ESSENTIAL -> R.string.density_essential
    Density.STANDARD -> R.string.density_standard
    Density.COMPLETE -> R.string.density_complete
}

@Composable
fun MeScreen(
    profile: Profile,
    locating: Boolean,
    onSave: (Profile, Boolean) -> Unit,
    onLocate: () -> Unit,
    onOpenTool: (Tool) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var adhanOn by remember { mutableStateOf(AdhanSettings.enabled(context)) }
    var adhanFajr by remember { mutableStateOf(AdhanSettings.includeFajr(context)) }
    var soundName by remember { mutableStateOf(AdhanSettings.soundName(context)) }
    var preset by remember { mutableStateOf(AdhanSettings.preset(context)) }
    var testing by remember { mutableStateOf(false) }
    var nextOn by remember { mutableStateOf(NextPrayerNotifier.enabled(context)) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null && AdhanSettings.importAudio(context, uri)) {
            soundName = AdhanSettings.soundName(context)
            preset = null
        }
    }
    Column(
        modifier = modifier.fillMaxSize().background(Sky.Ground).verticalScroll(rememberScrollState()).statusBarsPadding()
    ) {
        Text(
            stringResource(R.string.me_title), fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Sky.Ink,
            modifier = Modifier.padding(start = 24.dp, top = 16.dp, bottom = 12.dp)
        )

        PromiseCard(onOpen = { onOpenTool(Tool.PROMISE) }, onSupport = { onOpenTool(Tool.SUPPORT) })

        Group {
            NavRow(
                title = stringResource(R.string.set_location),
                value = if (locating) stringResource(R.string.locating) else profile.place?.name ?: "—",
                onClick = onLocate
            )
            Divider()
            ChoiceRow(R.string.set_method, CalcMethod.values().toList(), profile.method, { methodName(it) }) {
                onSave(profile.copy(method = it), true)
            }
            Divider()
            TimesSourceRows(profile, onChanged = { onSave(profile, false) })
            Divider()
            ChoiceRow(
                R.string.set_madhhab, Madhhab.values().toList(), profile.madhhab, { madhhabName(it) },
                subtitle = R.string.set_madhhab_d,
                detail = { if (it == Madhhab.HANAFI) R.string.madhhab_hanafi_d else R.string.madhhab_others_d }
            ) {
                onSave(profile.copy(madhhab = it), true)
            }
            Divider()
            ChoiceRow(
                R.string.set_gender, Gender.values().toList(), profile.gender, { genderName(it) },
                subtitle = R.string.set_gender_d,
                detail = {
                    when (it) {
                        Gender.MALE -> R.string.gender_male_d
                        Gender.FEMALE -> R.string.gender_female_d
                        Gender.UNSPECIFIED -> R.string.gender_unspecified_d
                    }
                },
                icon = {
                    when (it) {
                        Gender.MALE -> Icons.Outlined.Man
                        Gender.FEMALE -> Icons.Outlined.Woman
                        Gender.UNSPECIFIED -> Icons.Outlined.PersonOutline
                    }
                }
            ) {
                onSave(profile.copy(gender = it), false)
            }
            Divider()
            ChoiceRow(
                R.string.set_density, Density.values().toList(), profile.density, { densityTitle(it) },
                subtitle = R.string.set_density_d,
                detail = { densityDetail(it) },
                icon = {
                    when (it) {
                        Density.ESSENTIAL -> Icons.Outlined.NotificationsNone
                        Density.STANDARD -> Icons.Outlined.Notifications
                        Density.COMPLETE -> Icons.Outlined.NotificationsActive
                    }
                }
            ) {
                onSave(profile.copy(density = it), false)
            }
            Divider()
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.set_hijri_adjust), fontSize = 15.sp, color = Sky.Ink)
                    Text(stringResource(R.string.days_fmt, profile.hijriAdjust), fontSize = 13.sp, color = Sky.Muted)
                }
                IconButton(onClick = { onSave(profile.copy(hijriAdjust = (profile.hijriAdjust - 1).coerceAtLeast(-2)), false) }) {
                    Text("−", fontSize = 22.sp, color = Sky.Ink)
                }
                IconButton(onClick = { onSave(profile.copy(hijriAdjust = (profile.hijriAdjust + 1).coerceAtMost(2)), false) }) {
                    Text("+", fontSize = 22.sp, color = Sky.Ink)
                }
            }
            Divider()
            ChoiceRow(
                R.string.set_calendar, CalendarType.values().toList(), profile.calendar, { calendarName(it) },
                subtitle = R.string.set_calendar_d,
                detail = { if (it == CalendarType.HIJRI) R.string.calendar_hijri_d else R.string.calendar_gregorian_d }
            ) {
                onSave(profile.copy(calendar = it), false)
            }
        }

        Group {
            LanguageRow()
            Divider()
            ChoiceRow(
                R.string.set_theme, ThemeMode.values().toList(), ThemeSettings.mode, { themeName(it) },
                icon = {
                    when (it) {
                        ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
                        ThemeMode.LIGHT -> Icons.Outlined.LightMode
                        ThemeMode.DARK -> Icons.Outlined.DarkMode
                    }
                }
            ) {
                ThemeSettings.save(context, it)
            }
            Divider()
            ChoiceRow(R.string.set_text_size, TextSize.values().toList(), ThemeSettings.textSize, { textSizeName(it) }, scale = { it.scale }) {
                ThemeSettings.saveTextSize(context, it)
            }
        }

        Group { BackupRows() }

        Group {
            ToggleRow(R.string.set_next_prayer_notif, R.string.set_next_prayer_notif_d, nextOn) {
                nextOn = it
                NextPrayerNotifier.setEnabled(context, it)
            }
        }

        Group { NotifTypeRows() }


        Group {
            ToggleRow(R.string.set_traveling, R.string.set_traveling_d, profile.traveling) {
                onSave(profile.copy(traveling = it), false)
            }
            if (profile.gender != Gender.MALE) {
                Divider()
                ToggleRow(R.string.set_excused, R.string.set_excused_d, profile.excused) {
                    onSave(profile.copy(excused = it), false)
                }
            }
        }

        ReliabilityCard()

        Group {
            NavRow(stringResource(R.string.set_tour), stringResource(R.string.set_tour_d)) { TourStore.startAgain() }
            Divider()
            SourcesRow()
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun LanguageRow() {
    val context = LocalContext.current
    var open by remember { mutableStateOf(false) }
    val current = AppLanguage.stored(context)
    Column {
        NavRow(
            title = stringResource(R.string.set_language),
            value = if (current == AppLanguage.SYSTEM) stringResource(R.string.lang_system) else current.nativeName,
            onClick = { open = true }
        )
        if (open) {
            ChoiceSheet(
                title = stringResource(R.string.set_language),
                subtitle = null,
                options = AppLanguage.entries.map { SheetOption(if (it == AppLanguage.SYSTEM) stringResource(R.string.lang_system) else it.nativeName) },
                selectedIndex = AppLanguage.entries.indexOf(current),
                onSelect = { i ->
                    val lang = AppLanguage.entries[i]
                    if (lang != current) {
                        AppLanguage.save(context, lang)
                        (context as? Activity)?.recreate()
                    }
                },
                onDismiss = { open = false }
            )
        }
    }
}

@Composable
private fun Group(content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Sky.Card,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column { content() }
    }
}

@Composable
private fun Divider() = HorizontalDivider(color = Sky.Line, modifier = Modifier.padding(start = 16.dp))

@Composable
private fun NavRow(title: String, value: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, fontSize = 15.sp, color = Sky.Ink)
            Text(value, fontSize = 13.sp, color = Sky.Muted)
        }
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = Sky.Muted)
    }
}

@Composable
private fun <T> ChoiceRow(
    @StringRes title: Int,
    options: List<T>,
    selected: T,
    label: (T) -> Int,
    @StringRes subtitle: Int? = null,
    detail: (T) -> Int? = { null },
    icon: (T) -> ImageVector? = { null },
    scale: (T) -> Float = { 1f },
    onSelect: (T) -> Unit
) {
    var open by remember { mutableStateOf(false) }
    NavRow(stringResource(title), stringResource(label(selected))) { open = true }
    if (open) {
        ChoiceSheet(
            title = stringResource(title),
            subtitle = subtitle?.let { stringResource(it) },
            options = options.map { o -> SheetOption(stringResource(label(o)), detail(o)?.let { stringResource(it) }, icon(o), scale(o)) },
            selectedIndex = options.indexOf(selected),
            onSelect = { onSelect(options[it]) },
            onDismiss = { open = false }
        )
    }
}

@Composable
private fun ToggleRow(@StringRes title: Int, @StringRes detail: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(stringResource(title), fontSize = 15.sp, color = Sky.Ink)
            Text(stringResource(detail), fontSize = 13.sp, color = Sky.Muted)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedTrackColor = Sky.Ink,
                checkedThumbColor = Sky.OnInk,
                uncheckedTrackColor = Sky.Line,
                uncheckedThumbColor = Sky.Muted,
                uncheckedBorderColor = Sky.Muted
            )
        )
    }
}


/** Where the Qur'an recitations, text and translations come from, with credit and links. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun SourcesRow() {
    var open by remember { mutableStateOf(false) }
    NavRow(stringResource(R.string.src_title), stringResource(R.string.src_row_d)) { open = true }
    if (open) {
        val uri = androidx.compose.ui.platform.LocalUriHandler.current
        fun visit(url: String) { runCatching { uri.openUri(url) } }
        // Opens fully and closes in one step (with a half-open stop in between it took two swipes or taps).
        val sheetState = androidx.compose.material3.rememberModalBottomSheetState(skipPartiallyExpanded = true)
        androidx.compose.material3.ModalBottomSheet(onDismissRequest = { open = false }, sheetState = sheetState, containerColor = Sky.Ground) {
            Column(
                Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    stringResource(R.string.src_title), fontSize = 22.sp, fontWeight = FontWeight.SemiBold,
                    fontFamily = androidx.compose.ui.text.font.FontFamily.Serif, color = Sky.Ink
                )
                SourceBlock(
                    stringResource(R.string.src_audio_t),
                    stringResource(R.string.src_audio_d) + "\n\n" + stringResource(R.string.src_reciters) + ": " +
                        com.example.util.QuranQari.entries.joinToString(" · ") { it.displayName },
                    "everyayah.com"
                ) { visit("https://everyayah.com") }
                SourceBlock(
                    stringResource(R.string.src_text_t),
                    stringResource(R.string.src_text_d) + "\n\nTanzil Quran Text (Uthmani). Copyright © 2007–2021 Tanzil Project. License: Creative Commons Attribution 3.0.\n\nQur'an font: Scheherazade New © SIL International, SIL Open Font License 1.1.",
                    "tanzil.net"
                ) { visit("https://tanzil.net") }
                SourceBlock(stringResource(R.string.src_meal_t), stringResource(R.string.src_meal_d), "alquran.cloud") { visit("https://alquran.cloud") }
                ThanksBlock(stringResource(R.string.src_thanks_t), stringResource(R.string.src_thanks_d))
                Text(stringResource(R.string.src_rights), fontSize = 12.sp, lineHeight = 17.sp, color = Sky.Muted)
            }
        }
    }
}

/** The thank-you part of "Sources and thanks": a soft gold card with a heart. */
@Composable
private fun ThanksBlock(title: String, body: String) {
    Surface(shape = RoundedCornerShape(18.dp), color = Sky.AmberBg, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = Sky.Amber, modifier = Modifier.size(18.dp))
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.AmberInk)
            }
            Text(body, fontSize = 13.sp, lineHeight = 19.sp, color = Sky.AmberInk)
        }
    }
}

@Composable
private fun SourceBlock(title: String, body: String, link: String, onLink: () -> Unit) {
    Surface(shape = RoundedCornerShape(18.dp), color = Sky.Card, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
            Text(body, fontSize = 13.sp, lineHeight = 19.sp, color = Sky.InkSoft)
            Text(
                stringResource(R.string.src_visit) + ": " + link + " ↗", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Sky.Amber,
                modifier = Modifier.clickable(onClick = onLink).padding(vertical = 4.dp)
            )
        }
    }
}
