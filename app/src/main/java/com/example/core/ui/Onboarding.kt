package com.example.core.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Man
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.NoAccounts
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.Woman
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.model.Gender
import com.example.core.model.Madhhab
import com.example.core.model.CalendarType
import com.example.core.model.Profile

/** Whether the short first-run guide has been shown. */
object OnboardingStore {
    private const val PREFS = "core_onboarding"
    fun done(c: Context): Boolean = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("done", false)
    fun markDone(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("done", true).apply()
}

private val ObGold = Color(0xFFFFD27A)
private val ObGoldDeep = Color(0xFFE8B04A)
private val ObInk = Color(0xFF14204A)
private const val STEPS = 4

/**
 * Three short steps before any permission is asked: what the app promises, the two choices that
 * change the times and reminders, and why location and notifications are needed.
 */
@Composable
fun OnboardingScreen(profile: Profile, onSave: (Profile) -> Unit, onFinish: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    BackHandler(enabled = step > 0) { step -= 1 }
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF0E1735), Color(0xFF1A2757), Color(0xFF262C66))))
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 22.dp)) {
            TopBar(step = step, onBack = { step -= 1 }, onSkip = { step = STEPS - 1 })
            AnimatedContent(
                targetState = step,
                transitionSpec = {
                    val dir = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(380, easing = FastOutSlowInEasing)) { it * dir / 3 } + fadeIn(tween(320))) togetherWith
                        (slideOutHorizontally(tween(300)) { -it * dir / 3 } + fadeOut(tween(200)))
                },
                modifier = Modifier.weight(1f).fillMaxWidth(),
                label = "onboarding"
            ) { s ->
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    when (s) {
                        0 -> WelcomeStep()
                        1 -> PrefsStep(profile, onSave)
                        2 -> CalendarStep(profile, onSave)
                        else -> PermissionsStep()
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }
            MainButton(
                text = stringResource(if (step < STEPS - 1) R.string.ob_next else R.string.ob_start),
                onClick = { if (step < STEPS - 1) step += 1 else onFinish() }
            )
        }
    }
}

@Composable
private fun TopBar(step: Int, onBack: () -> Unit, onSkip: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 4.dp).height(44.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) {
            if (step > 0) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.08f))
                        .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape).clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.tool_back), tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
        Row(Modifier.weight(1f).padding(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(STEPS) { i ->
                val c by animateColorAsState(if (i <= step) ObGold else Color.White.copy(alpha = 0.16f), tween(400), label = "seg")
                Box(Modifier.weight(1f).height(4.dp).background(c, RoundedCornerShape(50)))
            }
        }
        Box(Modifier.width(64.dp), contentAlignment = Alignment.CenterEnd) {
            if (step < STEPS - 1) {
                Text(
                    stringResource(R.string.ob_skip), color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp, fontWeight = FontWeight.Medium,
                    modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onSkip).padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
        }
    }
}

/** A glowing emblem at the top of each step: soft halo, a thin ring and a gold-rimmed disc. */
@Composable
private fun Emblem(icon: ImageVector, size: Dp = 240.dp) {
    val t = rememberInfiniteTransition(label = "emblem")
    val pulse by t.animateFloat(0.9f, 1.06f, infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "pulse")
    val twinkle by t.animateFloat(0.25f, 0.9f, infiniteRepeatable(tween(1800), RepeatMode.Reverse), label = "twinkle")
    Box(Modifier.fillMaxWidth().height(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(size * 0.92f).graphicsLayer { scaleX = pulse; scaleY = pulse }
                .background(Brush.radialGradient(listOf(ObGold.copy(alpha = 0.24f), Color.Transparent)), CircleShape)
        )
        Box(Modifier.size(size * 0.66f).border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape))
        Box(Modifier.size(size * 0.52f).border(1.dp, ObGold.copy(alpha = 0.18f), CircleShape))
        Box(
            Modifier.size(size * 0.40f)
                .background(Brush.linearGradient(listOf(Color(0xFF34418A), Color(0xFF18214D))), CircleShape)
                .border(1.5.dp, ObGold.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = ObGold, modifier = Modifier.size(size * 0.19f))
        }
        Spark(Modifier.offset(x = size * -0.36f, y = size * -0.26f), 6.dp, twinkle)
        Spark(Modifier.offset(x = size * 0.33f, y = size * -0.33f), 4.dp, 1.15f - twinkle)
        Spark(Modifier.offset(x = size * 0.40f, y = size * 0.18f), 5.dp, twinkle)
        Spark(Modifier.offset(x = size * -0.30f, y = size * 0.30f), 3.dp, 1.15f - twinkle)
    }
}

@Composable
private fun Spark(modifier: Modifier, dot: Dp, alpha: Float) {
    Box(modifier.size(dot).background(ObGold.copy(alpha = alpha.coerceIn(0f, 1f)), CircleShape))
}

@Composable
private fun WelcomeStep() {
    Emblem(Icons.Outlined.NightsStay)
    Text(stringResource(R.string.intro_app_name).uppercase(), color = ObGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
    Spacer(Modifier.height(10.dp))
    Title(stringResource(R.string.ob_welcome_title))
    Spacer(Modifier.height(10.dp))
    Body(stringResource(R.string.ob_welcome_body))
    Spacer(Modifier.height(22.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PromiseTile(Icons.Outlined.Block, stringResource(R.string.promise_point_no_ads), Modifier.weight(1f))
        PromiseTile(Icons.Outlined.VolunteerActivism, stringResource(R.string.promise_point_no_subs), Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        PromiseTile(Icons.Outlined.NoAccounts, stringResource(R.string.promise_point_no_account), Modifier.weight(1f))
        PromiseTile(Icons.Outlined.PhoneAndroid, stringResource(R.string.promise_point_no_tracking), Modifier.weight(1f))
    }
}

/** Which calendar leads on the Today screen; the other is shown small underneath. */
@Composable
private fun CalendarStep(profile: Profile, onSave: (Profile) -> Unit) {
    Emblem(Icons.Outlined.CalendarMonth, size = 170.dp)
    Title(stringResource(R.string.ob_calendar_title))
    Spacer(Modifier.height(8.dp))
    Body(stringResource(R.string.ob_calendar_body))
    Spacer(Modifier.height(20.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        CalendarType.values().forEach { c ->
            ChoiceCard(stringResource(calendarName(c)), null, c == profile.calendar, Modifier.weight(1f)) { onSave(profile.copy(calendar = c)) }
        }
    }
    Spacer(Modifier.height(14.dp))
    Text(
        stringResource(if (profile.calendar == CalendarType.HIJRI) R.string.calendar_hijri_d else R.string.calendar_gregorian_d),
        color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp, lineHeight = 18.sp, textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PrefsStep(profile: Profile, onSave: (Profile) -> Unit) {
    Emblem(Icons.Outlined.Tune, size = 170.dp)
    Title(stringResource(R.string.ob_prefs_title))
    Spacer(Modifier.height(8.dp))
    Body(stringResource(R.string.ob_prefs_body))
    Spacer(Modifier.height(20.dp))

    Label(stringResource(R.string.set_madhhab))
    val madhhabs = Madhhab.values().toList()
    madhhabs.chunked(2).forEach { pair ->
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 10.dp)) {
            pair.forEach { m ->
                ChoiceCard(stringResource(madhhabName(m)), null, m == profile.madhhab, Modifier.weight(1f)) { onSave(profile.copy(madhhab = m)) }
            }
        }
    }
    Text(
        stringResource(if (profile.madhhab == Madhhab.HANAFI) R.string.madhhab_hanafi_d else R.string.madhhab_others_d),
        color = Color.White.copy(alpha = 0.6f), fontSize = 13.sp, lineHeight = 18.sp, textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(bottom = 18.dp)
    )

    Label(stringResource(R.string.set_gender))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Gender.values().forEach { g ->
            val icon = when (g) {
                Gender.MALE -> Icons.Outlined.Man
                Gender.FEMALE -> Icons.Outlined.Woman
                Gender.UNSPECIFIED -> Icons.Outlined.PersonOutline
            }
            ChoiceCard(stringResource(genderName(g)), icon, g == profile.gender, Modifier.weight(1f)) { onSave(profile.copy(gender = g)) }
        }
    }
    Spacer(Modifier.height(18.dp))
    Text(
        stringResource(R.string.ob_method_note), color = Color.White.copy(alpha = 0.55f), fontSize = 13.sp, lineHeight = 18.sp,
        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun PermissionsStep() {
    Emblem(Icons.Outlined.NotificationsActive)
    Title(stringResource(R.string.ob_perm_title))
    Spacer(Modifier.height(22.dp))
    PermissionCard(Icons.Outlined.LocationOn, stringResource(R.string.ob_perm_location))
    Spacer(Modifier.height(12.dp))
    // Prayer-time notifications use the phone's own sound; there is no adhan any more.
    PermissionCard(Icons.Outlined.NotificationsActive, stringResource(R.string.ob_perm_notif))
}

@Composable
private fun Title(text: String) {
    Text(
        text, color = Color.White, fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.SemiBold,
        fontFamily = FontFamily.Serif, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun Body(text: String) {
    Text(
        text, color = Color.White.copy(alpha = 0.72f), fontSize = 15.sp, lineHeight = 22.sp,
        textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)
    )
}

@Composable
private fun Label(text: String) {
    Text(
        text.uppercase(), color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
        letterSpacing = 1.2.sp, modifier = Modifier.fillMaxWidth().padding(start = 4.dp, bottom = 10.dp)
    )
}

@Composable
private fun PromiseTile(icon: ImageVector, text: String, modifier: Modifier) {
    Column(
        modifier.background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(22.dp))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp)).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(40.dp).background(ObGold.copy(alpha = 0.15f), RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = ObGold, modifier = Modifier.size(22.dp))
        }
        Text(text, color = Color.White, fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ChoiceCard(title: String, icon: ImageVector?, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) ObGold.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f),
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) ObGold else Color.White.copy(alpha = 0.10f)),
        modifier = modifier
    ) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = if (icon != null) 16.dp else 15.dp)) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (icon != null) Icon(icon, contentDescription = null, tint = if (selected) ObGold else Color.White.copy(alpha = 0.7f), modifier = Modifier.size(28.dp))
                Text(
                    title, color = if (selected) ObGold else Color.White, fontSize = 14.sp, lineHeight = 18.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium, textAlign = TextAlign.Center
                )
            }
            if (selected) {
                Box(
                    Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-6).dp).size(18.dp).background(ObGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, contentDescription = null, tint = ObInk, modifier = Modifier.size(12.dp))
                }
            }
        }
    }
}

@Composable
private fun PermissionCard(icon: ImageVector, text: String) {
    Row(
        Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(22.dp))
            .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(22.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(46.dp).background(ObGold.copy(alpha = 0.15f), RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null, tint = ObGold, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(text, color = Color.White, fontSize = 14.sp, lineHeight = 20.sp)
    }
}

/** The one big button at the bottom: a warm gold pill with an arrow badge at its end. */
@Composable
private fun MainButton(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 18.dp).height(60.dp)
    ) {
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xFFFFE3A3), ObGoldDeep))), contentAlignment = Alignment.Center) {
            Text(text, color = ObInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
            Box(
                Modifier.align(Alignment.CenterEnd).padding(end = 7.dp).size(46.dp).background(ObInk, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = ObGold, modifier = Modifier.size(22.dp))
            }
        }
    }
}
