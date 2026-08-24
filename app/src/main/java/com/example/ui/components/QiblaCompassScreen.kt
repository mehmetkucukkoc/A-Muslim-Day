package com.example.ui.components

import com.example.ui.theme.LocalAppStrings
import androidx.compose.material3.MaterialTheme

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.animation.animateContentSize
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.util.CityLocation
import com.example.util.QiblaHelper
import kotlin.math.*

@Composable
fun QiblaCompassScreen(
    selectedCity: CityLocation,
    onClose: (() -> Unit)? = null,
    onRequestCurrentLocation: (() -> Unit)? = null,
    currentLanguage: String = "tr",
    modifier: Modifier = Modifier
) {
    val currentCity = selectedCity
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    // Compass sensor state
    var azimuth by remember { mutableFloatStateOf(0f) }
    var hasCompassSensor by remember { mutableStateOf(true) }
    var lastVibrateTime by remember { mutableLongStateOf(0L) }

    // Calculate Qibla bearing and distance for the current location
    val qiblaBearing = remember(currentCity) {
        QiblaHelper.calculateQiblaBearing(currentCity.latitude, currentCity.longitude)
    }

    val distanceToMecca = remember(currentCity) {
        QiblaHelper.calculateDistanceToKaaba(currentCity.latitude, currentCity.longitude)
    }

    // Register sensor listener with multi-stage fallback
    DisposableEffect(Unit) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationVectorSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val hasAnySensor = rotationVectorSensor != null || (accelSensor != null && magSensor != null)
        hasCompassSensor = hasAnySensor

        val listener = object : SensorEventListener {
            private val rotationMatrix = FloatArray(9)
            private val orientationAngles = FloatArray(3)
            private val lastAccelerometer = FloatArray(3)
            private val lastMagnetometer = FloatArray(3)
            private var isAccelSet = false
            private var isMagSet = false

            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return

                when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> {
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        SensorManager.getOrientation(rotationMatrix, orientationAngles)
                        var degree = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                        degree = (degree + 360) % 360
                        azimuth = smoothAngle(azimuth, degree, 0.15f)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, lastAccelerometer, 0, event.values.size)
                        isAccelSet = true
                        calculateAzimuthIfReady()
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, lastMagnetometer, 0, event.values.size)
                        isMagSet = true
                        calculateAzimuthIfReady()
                    }
                }
            }

            private fun calculateAzimuthIfReady() {
                if (isAccelSet && isMagSet) {
                    val success = SensorManager.getRotationMatrix(
                        rotationMatrix,
                        null,
                        lastAccelerometer,
                        lastMagnetometer
                    )
                    if (success) {
                        SensorManager.getOrientation(rotationMatrix, orientationAngles)
                        var degree = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
                        degree = (degree + 360) % 360
                        azimuth = smoothAngle(azimuth, degree, 0.15f)
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (rotationVectorSensor != null) {
            sensorManager?.registerListener(listener, rotationVectorSensor, SensorManager.SENSOR_DELAY_UI)
        } else {
            accelSensor?.let { sensorManager?.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magSensor?.let { sensorManager?.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        }

        onDispose {
            sensorManager?.unregisterListener(listener)
        }
    }

    // Angle difference between current heading and Qibla
    val angleDifference = remember(azimuth, qiblaBearing) {
        var diff = (qiblaBearing - azimuth) % 360
        if (diff < -180) diff += 360
        if (diff > 180) diff -= 360
        diff
    }

    val isAligned = abs(angleDifference) <= 4f

    // Trigger subtle haptic vibration when perfectly aligned
    LaunchedEffect(isAligned) {
        if (isAligned && System.currentTimeMillis() - lastVibrateTime > 1500) {
            lastVibrateTime = System.currentTimeMillis()
            vibrateDevice(context)
        }
    }

    val animatedRotation by animateFloatAsState(
        targetValue = -azimuth,
        animationSpec = spring(stiffness = 300f),
        label = "compass_rotation"
    )

    val animatedDialColor by animateColorAsState(
        targetValue = if (isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        label = "dial_color"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Üst Başlık & Konum Kartı
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Explore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = strings.qiblaTitle,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${currentCity.name} • $distanceToMecca ${strings.qiblaDistanceToKaaba}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (onRequestCurrentLocation != null) {
                        IconButton(
                            onClick = onRequestCurrentLocation,
                            modifier = Modifier
                                .size(34.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MyLocation,
                                contentDescription = strings.qiblaRefreshLocation,
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (onClose != null) {
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .size(34.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = strings.mosqueClose,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        if (!hasCompassSensor) {
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.8f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = strings.qiblaNoSensorWarning,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Durum Rozeti (Hizalandı / Döndürün)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.animateContentSize()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = if (isAligned) Icons.Default.CheckCircle else Icons.Default.NearMe,
                    contentDescription = null,
                    tint = if (isAligned) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                val turnText = if (angleDifference > 0) {
                    String.format(strings.qiblaTurnRight, abs(angleDifference).toInt())
                } else {
                    String.format(strings.qiblaTurnLeft, abs(angleDifference).toInt())
                }
                Text(
                    text = if (isAligned) strings.qiblaAligned else String.format(strings.qiblaAngleFormat, qiblaBearing.toInt(), turnText),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAligned) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 3. Pusula Görseli
        Box(
            modifier = Modifier
                .size(280.dp)
                .shadow(
                    elevation = if (isAligned) 12.dp else 4.dp,
                    shape = CircleShape,
                    ambientColor = if (isAligned) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.1f),
                    spotColor = if (isAligned) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.2f)
                )
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(
                    width = if (isAligned) 3.dp else 1.5.dp,
                    color = if (isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            val outlineVariantColor = MaterialTheme.colorScheme.outlineVariant
            val onSurfaceColor = MaterialTheme.colorScheme.onSurface
            val onSurfaceVariantColor = MaterialTheme.colorScheme.onSurfaceVariant
            val primaryColor = MaterialTheme.colorScheme.primary

            // Dönen Pusula Kadranı
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp)
                    .rotate(animatedRotation)
            ) {
                val center = Offset(size.width / 2, size.height / 2)
                val radius = size.minDimension / 2

                // Dış Çember Çizgisi
                drawCircle(
                    color = outlineVariantColor.copy(alpha = 0.6f),
                    radius = radius,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                // Derece Çizgileri
                for (i in 0 until 360 step 15) {
                    val angleRad = Math.toRadians(i.toDouble() - 90)
                    val isMajor = i % 90 == 0
                    val isMedium = i % 45 == 0

                    val tickLength = when {
                        isMajor -> 14.dp.toPx()
                        isMedium -> 9.dp.toPx()
                        else -> 5.dp.toPx()
                    }

                    val startX = center.x + (radius - tickLength) * cos(angleRad).toFloat()
                    val startY = center.y + (radius - tickLength) * sin(angleRad).toFloat()
                    val endX = center.x + radius * cos(angleRad).toFloat()
                    val endY = center.y + radius * sin(angleRad).toFloat()

                    drawLine(
                        color = if (isMajor) onSurfaceColor else onSurfaceVariantColor.copy(alpha = 0.5f),
                        start = Offset(startX, startY),
                        end = Offset(endX, endY),
                        strokeWidth = if (isMajor) 2.dp.toPx() else 1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Kıble Hedef Çizgisi ve İkonu (Kabe Yönü)
                val qiblaRad = Math.toRadians(qiblaBearing.toDouble() - 90)
                val qiblaX = center.x + (radius - 28.dp.toPx()) * cos(qiblaRad).toFloat()
                val qiblaY = center.y + (radius - 28.dp.toPx()) * sin(qiblaRad).toFloat()

                // Kıbleye doğru parlayan yeşil çizgi
                drawLine(
                    color = primaryColor,
                    start = center,
                    end = Offset(qiblaX, qiblaY),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )

                // Kıble Kabe Noktası
                drawCircle(
                    color = primaryColor,
                    radius = 8.dp.toPx(),
                    center = Offset(qiblaX, qiblaY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.dp.toPx(),
                    center = Offset(qiblaX, qiblaY)
                )

                // Kuzey İğnesi (Kırmızı)
                val northRad = Math.toRadians(-90.0)
                val northX = center.x + (radius - 20.dp.toPx()) * cos(northRad).toFloat()
                val northY = center.y + (radius - 20.dp.toPx()) * sin(northRad).toFloat()

                drawLine(
                    color = AppleRose,
                    start = center,
                    end = Offset(northX, northY),
                    strokeWidth = 2.5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Sabit Üst Gösterge İbre (Telefonun baktığı yön)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.align(Alignment.TopCenter).padding(top = 4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = if (isAligned) MaterialTheme.colorScheme.primary else AppleRose,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Merkez Kabe Sembolü / Derece Bilgisi
            Surface(
                shape = CircleShape,
                color = if (isAligned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                shadowElevation = 4.dp,
                border = androidx.compose.foundation.BorderStroke(2.dp, if (isAligned) Color.White else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.size(72.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "🕋",
                            fontSize = 18.sp
                        )
                        Text(
                            text = "${azimuth.toInt()}°",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Black,
                            color = if (isAligned) Color.White else onSurfaceColor
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 4. Detaylı Metrik Kartları
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MetricCard(
                title = strings.qiblaAngleMetric,
                value = "${qiblaBearing.toInt()}°",
                subtitle = getDirectionName(qiblaBearing, strings),
                icon = Icons.Default.CompassCalibration,
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                title = strings.qiblaCompassHeading,
                value = "${azimuth.toInt()}°",
                subtitle = getDirectionName(azimuth, strings),
                icon = Icons.Default.Navigation,
                modifier = Modifier.weight(1f)
            )

            MetricCard(
                title = strings.qiblaKaabaDistance,
                value = "$distanceToMecca",
                subtitle = strings.qiblaKilometers,
                icon = Icons.Default.Place,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5. Kalibrasyon & Kullanım Rehberi Kartı
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.qiblaTipsTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = strings.qiblaTipsBody,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

private fun smoothAngle(current: Float, target: Float, factor: Float): Float {
    var diff = (target - current) % 360
    if (diff < -180) diff += 360
    if (diff > 180) diff -= 360
    return (current + diff * factor + 360) % 360
}

private fun getDirectionName(degrees: Float, strings: AppStrings): String {
    val d = (degrees % 360 + 360) % 360
    return when {
        d >= 337.5 || d < 22.5 -> strings.directionNorth
        d >= 22.5 && d < 67.5 -> strings.directionNorthEast
        d >= 67.5 && d < 112.5 -> strings.directionEast
        d >= 112.5 && d < 157.5 -> strings.directionSouthEast
        d >= 157.5 && d < 202.5 -> strings.directionSouth
        d >= 202.5 && d < 247.5 -> strings.directionSouthWest
        d >= 247.5 && d < 292.5 -> strings.directionWest
        d >= 292.5 && d < 337.5 -> strings.directionNorthWest
        else -> strings.directionNorth
    }
}

private fun vibrateDevice(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vibratorManager?.defaultVibrator?.vibrate(
                VibrationEffect.createPredefined(VibrationEffect.EFFECT_HEAVY_CLICK)
            )
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(50)
            }
        }
    } catch (_: Exception) {}
}

