package com.example.core.ui

import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

/**
 * A short guided tour over the main screen: the screen is dimmed, one part at a time is lit up with a
 * line on what it does. Shown once after the first setup; it can be skipped, and shown again from
 * the Me tab.
 */
object TourStore {
    private const val PREFS = "core_tour"
    var active by mutableStateOf(false)
    fun done(c: Context): Boolean = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("done", false)
    fun markDone(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("done", true).apply()
    fun startAgain() { active = true }
}

/** Where each lit-up part sits on the screen, in root coordinates. */
object TourTargets {
    val rects = mutableStateMapOf<String, Rect>()
}

@Composable
fun Modifier.tourTarget(key: String): Modifier {
    DisposableEffect(key) { onDispose { TourTargets.rects.remove(key) } }
    return this.onGloballyPositioned { TourTargets.rects[key] = it.boundsInRoot() }
}

private class TourStep(
    val target: String, @StringRes val title: Int, @StringRes val body: Int,
    val extendDown: androidx.compose.ui.unit.Dp = 0.dp, val cardAbove: Boolean = false
)

private val STEPS = listOf(
    TourStep("dial", R.string.tour_dial_t, R.string.tour_dial_b),
    // The list heading alone says little: the first rows under it are lit too, and the card goes above.
    TourStep("list", R.string.tour_list_t, R.string.tour_list_b, extendDown = 210.dp, cardAbove = true),
    TourStep("calendar", R.string.tour_cal_t, R.string.tour_cal_b),
    TourStep("tab_1", R.string.tour_quran_t, R.string.tour_quran_b),
    TourStep("tab_2", R.string.tour_dhikr_t, R.string.tour_dhikr_b),
    TourStep("tab_3", R.string.tour_tools_t, R.string.tour_tools_b),
    TourStep("tab_4", R.string.tour_me_t, R.string.tour_me_b)
)

// Fixed colours, so the card reads the same over the light day sky and the dark Ramadan theme.
private val TourGold = Color(0xFFFFD27A)
private val TourCard = Color(0xFFFFFCF5)
private val TourInk = Color(0xFF14204A)
private val TourBody = Color(0xFF3A4570)
private val TourMuted = Color(0xFF7A84A6)

@Composable
fun TourOverlay(onFinish: () -> Unit) {
    var index by remember { mutableIntStateOf(0) }
    var origin by remember { mutableStateOf(Offset.Zero) }
    val step = STEPS[index]
    val last = index == STEPS.lastIndex
    val density = LocalDensity.current
    BackHandler { onFinish() }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        val heightPx = constraints.maxHeight.toFloat()
        val widthPx = constraints.maxWidth.toFloat()
        // A part that is not on screen (scrolled away) is not lit; the card then sits in the middle.
        val hole = TourTargets.rects[step.target]
            ?.translate(-origin.x, -origin.y)
            ?.takeIf { it.height > 0f && it.bottom > 0f && it.top < heightPx && it.width > 0f }
            ?.let { r ->
                val extra = with(density) { step.extendDown.toPx() }
                Rect(r.left.coerceAtLeast(0f), r.top.coerceAtLeast(0f), r.right.coerceAtMost(widthPx), (r.bottom + extra).coerceAtMost(heightPx))
            }
        val pad = with(density) { 6.dp.toPx() }
        val radius = with(density) { 16.dp.toPx() }

        Canvas(Modifier.fillMaxSize().graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)) {
            drawRect(Color(0xCC0B1230))
            if (hole != null) {
                val r = hole.inflate(pad)
                drawRoundRect(Color.Black, topLeft = r.topLeft, size = r.size, cornerRadius = CornerRadius(radius), blendMode = BlendMode.Clear)
                drawRoundRect(TourGold, topLeft = r.topLeft, size = r.size, cornerRadius = CornerRadius(radius), style = Stroke(width = 2.dp.toPx()))
            }
        }

        val card: @Composable (Modifier) -> Unit = { m ->
            Surface(shape = RoundedCornerShape(20.dp), color = TourCard, shadowElevation = 8.dp, modifier = m.widthIn(max = 420.dp).fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.tour_step, index + 1, STEPS.size), fontSize = 12.sp, color = TourMuted)
                    Text(stringResource(step.title), fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = TourInk)
                    Text(stringResource(step.body), fontSize = 15.sp, lineHeight = 21.sp, color = TourBody)
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (!last) TextButton(onClick = onFinish) { Text(stringResource(R.string.tour_skip), color = TourMuted) }
                        Spacer(Modifier.weight(1f))
                        if (index > 0) TextButton(onClick = { index-- }) { Text(stringResource(R.string.tour_back), color = TourBody) }
                        Button(
                            onClick = { if (last) onFinish() else index++ },
                            colors = ButtonDefaults.buttonColors(containerColor = TourGold, contentColor = TourInk)
                        ) { Text(stringResource(if (last) R.string.tour_done else R.string.tour_next)) }
                    }
                }
            }
        }

        val gap = 16.dp
        when {
            hole == null -> card(Modifier.align(Alignment.Center).padding(horizontal = 20.dp))
            !step.cardAbove && hole.center.y < heightPx / 2 -> {
                val top = with(density) { (hole.bottom + pad).toDp() } + gap
                card(Modifier.align(Alignment.TopCenter).padding(top = top, start = 20.dp, end = 20.dp))
            }
            else -> {
                val bottom = with(density) { (heightPx - hole.top + pad).toDp() } + gap
                card(Modifier.align(Alignment.BottomCenter).padding(bottom = bottom, start = 20.dp, end = 20.dp))
            }
        }
    }
}
