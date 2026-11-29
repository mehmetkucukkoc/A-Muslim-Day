package com.example.core.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.NoAccounts
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private const val STORE_URL = "https://play.google.com/store/apps/details?id=com.aistudio.muslumaninbirgunu.vbrzkm"

/**
 * The occasional, quiet reminder that the app lives on voluntary support. It never interrupts: no
 * pop-ups and no notifications, only a card at the bottom of Today, and only when all of these hold:
 * the app has been used on at least 10 days over at least two weeks, the last reminder was 90 days
 * ago or more, there was no donation in the past year, and the user did not turn it off.
 * A card that is left alone disappears by itself after a week.
 */
object DonationNudge {
    private const val PREFS = "core_support"
    private const val MIN_ACTIVE_DAYS = 10
    private const val MIN_AGE_DAYS = 14L
    private const val PAUSE_DAYS = 90L
    private const val AFTER_DONATION_DAYS = 365L
    private const val VISIBLE_DAYS = 7L

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun date(c: Context, key: String) = prefs(c).getString(key, null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }

    /** Counts days on which the app was opened; only a number and two dates are kept. */
    fun recordActiveDay(c: Context, today: LocalDate = LocalDate.now()) {
        val p = prefs(c)
        if (p.getString("last_active", null) == today.toString()) return
        val e = p.edit()
            .putString("last_active", today.toString())
            .putInt("active_days", p.getInt("active_days", 0) + 1)
        if (!p.contains("first_seen")) e.putString("first_seen", today.toString())
        e.apply()
    }

    fun shouldShow(c: Context, today: LocalDate = LocalDate.now()): Boolean {
        val p = prefs(c)
        if (p.getBoolean("never", false)) return false
        if (p.getInt("active_days", 0) < MIN_ACTIVE_DAYS) return false
        val first = date(c, "first_seen") ?: return false
        if (ChronoUnit.DAYS.between(first, today) < MIN_AGE_DAYS) return false
        date(c, "donated")?.let { if (ChronoUnit.DAYS.between(it, today) < AFTER_DONATION_DAYS) return false }
        date(c, "dismissed")?.let { if (ChronoUnit.DAYS.between(it, today) < PAUSE_DAYS) return false }
        val shown = date(c, "shown_on")
        if (shown != null && ChronoUnit.DAYS.between(shown, today) >= VISIBLE_DAYS) {
            // Left alone for a week: put it away until the next window.
            p.edit().putString("dismissed", today.toString()).remove("shown_on").apply()
            return false
        }
        if (shown == null) p.edit().putString("shown_on", today.toString()).apply()
        return true
    }

    fun later(c: Context, today: LocalDate = LocalDate.now()) {
        prefs(c).edit().putString("dismissed", today.toString()).remove("shown_on").apply()
    }

    /** False after "don't ask again" or within a year of a donation; used by the gratitude card too. */
    fun mayAsk(c: Context, today: LocalDate = LocalDate.now()): Boolean {
        if (prefs(c).getBoolean("never", false)) return false
        date(c, "donated")?.let { if (ChronoUnit.DAYS.between(it, today) < AFTER_DONATION_DAYS) return false }
        return true
    }

    fun never(c: Context) {
        prefs(c).edit().putBoolean("never", true).remove("shown_on").apply()
    }

    fun markDonated(c: Context, today: LocalDate = LocalDate.now()) {
        prefs(c).edit().putString("donated", today.toString()).remove("shown_on").apply()
    }
}

/** Four short promises at the top of Settings, with a link to the full explanation. */
@Composable
fun PromiseCard(onOpen: () -> Unit, onSupport: () -> Unit) {
    Surface(
        onClick = onOpen,
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Column(Modifier.background(HeaderBrush).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(stringResource(R.string.promise_card_title), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PromisePill(Icons.Outlined.Block, stringResource(R.string.promise_point_no_ads), Modifier.weight(1f))
                PromisePill(Icons.Outlined.VolunteerActivism, stringResource(R.string.promise_point_no_subs), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PromisePill(Icons.Outlined.NoAccounts, stringResource(R.string.promise_point_no_account), Modifier.weight(1f))
                PromisePill(Icons.Outlined.VisibilityOff, stringResource(R.string.promise_point_no_tracking), Modifier.weight(1f))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.promise_card_more), color = Sky.Sun, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Sky.Sun)
            }
            // The app runs on voluntary support only, so the way to give sits right here.
            Surface(onClick = onSupport, shape = RoundedCornerShape(50), color = Sky.Sun, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(vertical = 11.dp), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.VolunteerActivism, contentDescription = null, tint = Color(0xFF1C2A5C), modifier = Modifier.size(18.dp))
                    Text(
                        stringResource(R.string.promise_support_button), color = Color(0xFF1C2A5C), fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PromisePill(icon: ImageVector, text: String, modifier: Modifier) {
    Row(
        modifier.background(Color.White.copy(alpha = 0.10f), RoundedCornerShape(12.dp)).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = Sky.Sun, modifier = Modifier.size(18.dp))
        Text(text, color = Color.White, fontSize = 13.sp, lineHeight = 16.sp)
    }
}

/** "Our promise": exactly what the app keeps, what it sends and how it is funded. */
@Composable
fun PromiseScreen(onBack: () -> Unit, onSupport: () -> Unit) {
    ToolScaffold(title = stringResource(R.string.promise_title), onBack = onBack, subtitle = stringResource(R.string.promise_subtitle)) {
        item {
            PromiseSection(Icons.Outlined.PhoneAndroid, stringResource(R.string.promise_sec_device)) {
                Body(stringResource(R.string.promise_device_body))
            }
        }
        item {
            PromiseSection(Icons.Outlined.CloudOff, stringResource(R.string.promise_sec_never)) {
                Body(stringResource(R.string.promise_never_body))
            }
        }
        item {
            PromiseSection(Icons.Outlined.Public, stringResource(R.string.promise_sec_internet)) {
                Body(stringResource(R.string.promise_internet_intro))
                listOf(R.string.promise_net_times, R.string.promise_net_quran, R.string.promise_net_mosques, R.string.promise_net_place).forEach {
                    Row(verticalAlignment = Alignment.Top) {
                        Text("•", color = Sky.Teal, fontSize = 14.sp, modifier = Modifier.padding(end = 8.dp))
                        Body(stringResource(it))
                    }
                }
            }
        }
        item {
            PromiseSection(Icons.Outlined.VolunteerActivism, stringResource(R.string.promise_sec_funding)) {
                Body(stringResource(R.string.promise_funding_body))
                PrimaryButton(stringResource(R.string.promise_support_button), onClick = onSupport)
            }
        }
    }
}

@Composable
private fun PromiseSection(icon: ImageVector, title: String, content: @Composable () -> Unit) {
    KitCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.size(36.dp).background(Sky.TealBg, CircleShape), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = null, tint = Sky.Teal, modifier = Modifier.size(20.dp))
            }
            Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
        }
        content()
    }
}

@Composable
private fun Body(text: String) {
    Text(text, fontSize = 14.sp, lineHeight = 21.sp, color = Sky.InkSoft)
}

/** The gentle reminder card at the bottom of Today. */
@Composable
fun DonationNudgeCard(dark: Boolean, onSupport: () -> Unit, onLater: () -> Unit, onNever: () -> Unit) {
    val bg = if (dark) Sky.NightCard else Sky.Card
    val ink = if (dark) Color.White else Sky.Ink
    val soft = if (dark) Color(0xFFC9D2EE) else Sky.InkSoft
    Surface(shape = RoundedCornerShape(18.dp), color = bg, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Outlined.VolunteerActivism, contentDescription = null, tint = Sky.Amber, modifier = Modifier.size(22.dp))
                Text(stringResource(R.string.nudge_title), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ink)
            }
            Text(stringResource(R.string.nudge_body), fontSize = 14.sp, lineHeight = 20.sp, color = soft)
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onNever) { Text(stringResource(R.string.nudge_never), fontSize = 12.sp, color = soft) }
                androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                TextButton(onClick = onLater) { Text(stringResource(R.string.nudge_later), color = soft) }
                TextButton(onClick = onSupport) { Text(stringResource(R.string.nudge_support), color = Sky.Amber, fontWeight = FontWeight.SemiBold) }
            }
        }
    }
}

/** Rating and sharing, for people who would like to help without paying. */
@Composable
fun OtherWaysToHelp(onPromise: () -> Unit) {
    val context = LocalContext.current
    val shareText = stringResource(R.string.support_share_text, STORE_URL)
    SectionLabel(stringResource(R.string.support_other_ways))
    HelpRow(Icons.Outlined.StarOutline, stringResource(R.string.support_rate), stringResource(R.string.support_rate_d)) {
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${context.packageName}"))
        try {
            context.startActivity(market.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: ActivityNotFoundException) {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(STORE_URL)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        }
    }
    HelpRow(Icons.Outlined.Share, stringResource(R.string.support_share), stringResource(R.string.support_share_d)) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, shareText)
        runCatching { context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
    }
    HelpRow(Icons.Outlined.VisibilityOff, stringResource(R.string.support_promise_link), stringResource(R.string.promise_card_title), onPromise)
}

@Composable
private fun HelpRow(icon: ImageVector, title: String, detail: String, onClick: () -> Unit) {
    KitCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Icon(icon, contentDescription = null, tint = Sky.Teal, modifier = Modifier.size(24.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
                Text(detail, fontSize = 13.sp, color = Sky.Muted)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = Sky.Muted)
        }
    }
}
