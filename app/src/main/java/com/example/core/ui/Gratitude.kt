package com.example.core.ui

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import com.example.R
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** Moments worth a quiet "may Allah accept it". */
enum class Milestone(@StringRes val body: Int) {
    DAY(R.string.gr_day),
    KHATAM(R.string.gr_khatam),
    DHIKR(R.string.gr_dhikr),
    KAZA_DAY(R.string.gr_kaza_day),
    KAZA_WEEK(R.string.gr_kaza_week),
    KAZA_MONTH(R.string.gr_kaza_month),
    KAZA_DONE(R.string.gr_kaza_done)
}

/**
 * A small card that congratulates the user when they finish something. It never blocks the screen,
 * hides by itself, and only now and then (at most once every [SUPPORT_GAP_DAYS] days, never after
 * "don't ask again" or a recent donation) adds one quiet line about supporting the app.
 */
object Gratitude {
    private const val PREFS = "core_gratitude"
    private const val SUPPORT_GAP_DAYS = 21L
    /** Prayers made up per milestone: one day (5 + witr), one week, then every month. */
    private const val KAZA_DAY = 6
    private const val KAZA_WEEK = 42
    private const val KAZA_MONTH = 180

    data class Shown(val milestone: Milestone, val askSupport: Boolean)

    var pending by mutableStateOf<Shown?>(null)
        private set

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun show(c: Context, m: Milestone, today: LocalDate = LocalDate.now()) {
        val p = prefs(c)
        // Everyday milestones are mentioned once a day at most.
        if (m == Milestone.DAY || m == Milestone.DHIKR) {
            val key = "last_${m.name}"
            if (p.getString(key, null) == today.toString()) return
            p.edit().putString(key, today.toString()).apply()
        }
        val lastAsk = p.getString("last_ask", null)?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
        // Finishing the day's dhikr may bring the support line once a day; other moments only now and then.
        val ask = DonationNudge.mayAsk(c, today) && (
            m == Milestone.DHIKR || lastAsk == null || ChronoUnit.DAYS.between(lastAsk, today) >= SUPPORT_GAP_DAYS
        )
        if (ask) p.edit().putString("last_ask", today.toString()).apply()
        pending = Shown(m, ask)
    }

    fun dismiss() { pending = null }

    /** Called when one missed prayer is ticked off; [remaining] is the total left afterwards. */
    fun onKazaMadeUp(c: Context, remaining: Int) {
        val p = prefs(c)
        val n = p.getInt("kaza_made", 0) + 1
        p.edit().putInt("kaza_made", n).apply()
        when {
            remaining == 0 -> show(c, Milestone.KAZA_DONE)
            n == KAZA_DAY -> show(c, Milestone.KAZA_DAY)
            n == KAZA_WEEK -> show(c, Milestone.KAZA_WEEK)
            n % KAZA_MONTH == 0 -> show(c, Milestone.KAZA_MONTH)
        }
    }

    /** A plus tap undoes a mistaken minus, so the running count stays honest. */
    fun onKazaAdded(c: Context) {
        val p = prefs(c)
        p.edit().putInt("kaza_made", (p.getInt("kaza_made", 0) - 1).coerceAtLeast(0)).apply()
    }
}

@Composable
fun GratitudeHost(onSupport: () -> Unit) {
    val shown = Gratitude.pending ?: return
    val density = LocalDensity.current
    LaunchedEffect(shown) {
        delay(if (shown.askSupport) 14_000 else 7_000)
        if (Gratitude.pending == shown) Gratitude.dismiss()
    }
    val bottomGap = with(density) { 96.dp.roundToPx() }
    // Placed against the window itself (not the composable that hosts it), above the bottom bar;
    // touches outside the card go straight through to the screen underneath.
    val position = remember(bottomGap) {
        object : PopupPositionProvider {
            override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize) =
                IntOffset((windowSize.width - popupContentSize.width) / 2, (windowSize.height - popupContentSize.height - bottomGap).coerceAtLeast(0))
        }
    }
    Popup(
        popupPositionProvider = position,
        onDismissRequest = { Gratitude.dismiss() },
        properties = PopupProperties(focusable = false, dismissOnClickOutside = false, dismissOnBackPress = false)
    ) {
        val visible = remember(shown) { MutableTransitionState(false).apply { targetState = true } }
        AnimatedVisibility(visibleState = visible, enter = fadeIn() + slideInVertically { it / 2 }) {
            val context = LocalContext.current
            GratitudeCard(shown, onSupport = { Gratitude.dismiss(); onSupport() }, onNever = { DonationNudge.never(context); Gratitude.dismiss() })
        }
    }
}

@Composable
private fun GratitudeCard(shown: Gratitude.Shown, onSupport: () -> Unit, onNever: () -> Unit) {
    val gold = Color(0xFFFFD27A)
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
    ) {
        Column(Modifier.background(HeaderBrush).padding(start = 16.dp, end = 6.dp, top = 12.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(38.dp).background(gold.copy(alpha = 0.16f), CircleShape),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = gold, modifier = Modifier.size(20.dp)) }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(R.string.gr_title), color = Color.White, fontSize = 17.sp,
                        fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif
                    )
                    Text(stringResource(shown.milestone.body), color = Color.White.copy(alpha = 0.78f), fontSize = 13.sp, lineHeight = 18.sp)
                }
                IconButton(onClick = { Gratitude.dismiss() }) {
                    Icon(Icons.Outlined.Close, contentDescription = stringResource(R.string.a11y_close), tint = Color.White.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
                }
            }
            if (shown.askSupport) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.10f), modifier = Modifier.padding(end = 10.dp))
                Row(
                    Modifier.fillMaxWidth().padding(top = 8.dp, end = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.gr_tea_line), color = Color.White.copy(alpha = 0.78f),
                            fontSize = 12.sp, lineHeight = 16.sp
                        )
                        Text(
                            stringResource(R.string.gr_never), color = Color.White.copy(alpha = 0.45f), fontSize = 11.sp,
                            modifier = Modifier.padding(top = 4.dp).clip(RoundedCornerShape(6.dp)).clickable { onNever() }
                        )
                    }
                    Surface(onClick = onSupport, shape = RoundedCornerShape(50), color = gold.copy(alpha = 0.18f)) {
                        Row(Modifier.padding(horizontal = 12.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("☕", fontSize = 13.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.gr_tea_button), color = gold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

/** The support card at the end of Today: warm, clearly visible, one tap to the support page. */
@Composable
fun SupportStrip(dark: Boolean, onSupport: () -> Unit) {
    val gold = Color(0xFFFFD27A)
    val beat by rememberInfiniteTransition(label = "support").animateFloat(
        initialValue = 0.9f, targetValue = 1.12f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "heart"
    )
    Surface(
        onClick = onSupport,
        shape = RoundedCornerShape(28.dp),
        color = Color.Transparent,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Box(
            Modifier.fillMaxWidth()
                .background(Brush.linearGradient(listOf(Color(0xFF1C2A5C), Color(0xFF3B2A6B), Color(0xFF8A5A2B))))
                .drawBehind {
                    val r = size.width * 0.45f
                    drawCircle(Brush.radialGradient(listOf(gold.copy(alpha = 0.30f), Color.Transparent), center = Offset(size.width, 0f), radius = r), radius = r, center = Offset(size.width, 0f))
                }
        ) {
            Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(56.dp).background(gold.copy(alpha = 0.18f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Favorite, contentDescription = null, tint = gold,
                        modifier = Modifier.size(28.dp).graphicsLayer { scaleX = beat; scaleY = beat }
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.support_card_title), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif)
                    Spacer(Modifier.height(2.dp))
                    Text(stringResource(R.string.support_strip), color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, lineHeight = 17.sp)
                    Spacer(Modifier.height(10.dp))
                    Surface(shape = RoundedCornerShape(50), color = gold) {
                        Text(
                            stringResource(R.string.support_strip_button), color = Color(0xFF0E1A2B), fontSize = 13.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }
    }
}
