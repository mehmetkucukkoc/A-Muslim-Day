package com.example.core.ui

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.util.CityLocation
import com.example.util.QiblaHelper
import java.text.NumberFormat
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val QiblaNight = Brush.verticalGradient(listOf(Color(0xFF0B1226), Color(0xFF14204A), Color(0xFF243566)))
private val Gold = Color(0xFFFFD27A)
private val GoldDeep = Color(0xFFE8B04A)

/**
 * Qibla compass. The dial turns with the phone (north stays north); the Ka'bah sits on the rim at the
 * qibla bearing. Turn until it reaches the gold marker at the top: the ring lights up and the phone
 * gives a short tap.
 */
@Composable
fun QiblaToolScreen(place: CityLocation, hasPlace: Boolean, onBack: () -> Unit) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val bearing = remember(place) { QiblaHelper.calculateQiblaBearing(place.latitude, place.longitude).toFloat() }
    val distance = remember(place) { QiblaHelper.calculateDistanceToKaaba(place.latitude, place.longitude) }
    var heading by remember { mutableFloatStateOf(0f) }
    var hasSensor by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        if (sensor == null) {
            hasSensor = false
            onDispose { }
        } else {
            val rot = FloatArray(9)
            val orient = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(e: SensorEvent) {
                    SensorManager.getRotationMatrixFromVector(rot, e.values)
                    SensorManager.getOrientation(rot, orient)
                    val deg = ((Math.toDegrees(orient[0].toDouble()) + 360) % 360).toFloat()
                    // Light smoothing so the dial does not shake.
                    var diff = deg - heading
                    if (diff > 180) diff -= 360
                    if (diff < -180) diff += 360
                    heading = (heading + diff * 0.15f + 360) % 360
                }
                override fun onAccuracyChanged(s: Sensor?, a: Int) {}
            }
            sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val dialTurn = if (hasSensor) -heading else 0f
    // How far the Ka'bah is from the top marker, in degrees (-180..180).
    var off = (bearing + dialTurn) % 360
    if (off > 180) off -= 360
    if (off < -180) off += 360
    val aligned = hasSensor && abs(off) < 4f
    LaunchedEffect(aligned) { if (aligned) haptics.performHapticFeedback(HapticFeedbackType.LongPress) }

    val pulse by rememberInfiniteTransition(label = "qibla").animateFloat(
        0f, 1f, infiniteRepeatable(tween(1400), RepeatMode.Reverse), label = "pulse"
    )
    val ringColor by animateColorAsState(if (aligned) Gold else Color.White.copy(alpha = 0.18f), label = "ring")

    ToolScaffold(title = stringResource(R.string.qibla), onBack = onBack) {
        if (!hasPlace) {
            item { EmptyState(stringResource(R.string.mosques_no_location)) }
            return@ToolScaffold
        }
        item {
            Surface(shape = RoundedCornerShape(28.dp), color = Color.Transparent, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                Column(
                    Modifier.background(QiblaNight).padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(place.name, fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Box(Modifier.fillMaxWidth().aspectRatio(1f), contentAlignment = Alignment.Center) {
                        Canvas(Modifier.fillMaxSize()) {
                            drawCompass(dialTurn, bearing, aligned, ringColor, pulse)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                if (hasSensor) "${abs(off).roundToInt()}°" else "${bearing.roundToInt()}°",
                                fontSize = 40.sp, fontWeight = FontWeight.Bold,
                                color = if (aligned) Gold else Color.White
                            )
                            Text(
                                if (hasSensor) stringResource(if (aligned) R.string.qibla_aligned else R.string.qibla_turn_kaaba)
                                else stringResource(R.string.qibla_no_sensor),
                                fontSize = 13.sp, lineHeight = 18.sp, textAlign = TextAlign.Center,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.padding(horizontal = 64.dp)
                            )
                        }
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                InfoTile(stringResource(R.string.qibla_angle_label), "${bearing.roundToInt()}°", Modifier.weight(1f))
                InfoTile(stringResource(R.string.qibla_distance_label), "${NumberFormat.getIntegerInstance().format(distance)} km", Modifier.weight(1f))
            }
        }
        if (hasSensor) item { NoteText(stringResource(R.string.qibla_calibrate)) }
    }
}

@Composable
private fun InfoTile(label: String, value: String, modifier: Modifier) {
    Surface(shape = RoundedCornerShape(18.dp), color = Sky.Card, modifier = modifier) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, fontSize = 12.sp, color = Sky.Muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Sky.Ink, maxLines = 1)
        }
    }
}

private fun DrawScope.drawCompass(dialTurn: Float, bearing: Float, aligned: Boolean, ringColor: Color, pulse: Float) {
    val c = Offset(size.width / 2, size.height / 2)
    val r = size.minDimension / 2 - 18.dp.toPx()

    // Glow when facing the qibla.
    if (aligned) {
        for (k in 3 downTo 1) {
            drawCircle(Gold.copy(alpha = 0.06f * k + 0.05f * pulse), r + (6 * k).dp.toPx() * (0.8f + 0.2f * pulse), c)
        }
    }
    drawCircle(Color.White.copy(alpha = 0.04f), r, c)
    drawCircle(ringColor, r, c, style = Stroke(if (aligned) 3.dp.toPx() else 1.5.dp.toPx()))

    rotate(dialTurn, c) {
        // Ticks every 5°, longer every 30°.
        for (d in 0 until 360 step 5) {
            val major = d % 30 == 0
            val len = (if (major) 12 else 6).dp.toPx()
            val a = Math.toRadians(d.toDouble() - 90)
            val outer = Offset(c.x + (r - 6.dp.toPx()) * cos(a).toFloat(), c.y + (r - 6.dp.toPx()) * sin(a).toFloat())
            val inner = Offset(c.x + (r - 6.dp.toPx() - len) * cos(a).toFloat(), c.y + (r - 6.dp.toPx() - len) * sin(a).toFloat())
            drawLine(Color.White.copy(alpha = if (major) 0.55f else 0.22f), inner, outer, strokeWidth = (if (major) 2f else 1.2f).dp.toPx(), cap = StrokeCap.Round)
        }
        // North: a small red triangle inside the ticks.
        val n = Path().apply {
            moveTo(c.x, c.y - r + 24.dp.toPx())
            lineTo(c.x - 7.dp.toPx(), c.y - r + 38.dp.toPx())
            lineTo(c.x + 7.dp.toPx(), c.y - r + 38.dp.toPx())
            close()
        }
        drawPath(n, Color(0xFFFF6B6B))
        // The Ka'bah on the rim at the qibla bearing, with a faint line from the centre.
        rotate(bearing, c) {
            drawLine(Gold.copy(alpha = 0.35f), c, Offset(c.x, c.y - r + 40.dp.toPx()), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            drawKaaba(Offset(c.x, c.y - r))
        }
    }

    // Fixed marker at the top: where the phone points.
    val m = Path().apply {
        moveTo(c.x, c.y - r - 2.dp.toPx())
        lineTo(c.x - 9.dp.toPx(), c.y - r - 16.dp.toPx())
        lineTo(c.x + 9.dp.toPx(), c.y - r - 16.dp.toPx())
        close()
    }
    drawPath(m, if (aligned) Gold else Color.White)
}

/** A small Ka'bah: black cube with a gold band, on a soft gold halo. */
private fun DrawScope.drawKaaba(center: Offset) {
    val s = 22.dp.toPx()
    drawCircle(Gold.copy(alpha = 0.25f), s * 0.95f, center)
    val topLeft = Offset(center.x - s / 2, center.y - s / 2)
    drawRect(Color(0xFF111111), topLeft, Size(s, s))
    drawRect(GoldDeep, Offset(topLeft.x, topLeft.y + s * 0.28f), Size(s, s * 0.14f))
    drawRect(Gold.copy(alpha = 0.9f), topLeft, Size(s, s), style = Stroke(1.dp.toPx()))
}
