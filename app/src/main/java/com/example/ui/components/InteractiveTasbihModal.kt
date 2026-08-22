package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.SoundEffectConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.DhikrEntity
import com.example.ui.theme.*
import com.example.ui.theme.LocalAppStrings
import com.example.util.IslamicDataCatalog
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Modern & Otantik İslami Tezhip Rozetli Zikirmatik Modalı
 * Kullanıcı görselindeki zümrüt yeşili madalyon, altın tezhip çerçevesi,
 * Arapça hat, Türkçe okunuş/meal ve ergonomik kontroller içerir.
 */
@Composable
fun InteractiveTasbihModal(
    dhikr: DhikrEntity,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    val coroutineScope = rememberCoroutineScope()

    var isAudioEnabled by remember { mutableStateOf(true) }
    var isHapticEnabled by remember { mutableStateOf(true) }

    var localCount by remember(dhikr.dhikrKey) { mutableIntStateOf(dhikr.count) }
    LaunchedEffect(dhikr.count) {
        if (dhikr.count != localCount && kotlin.math.abs(dhikr.count - localCount) > 1) {
            localCount = dhikr.count
        }
    }

    val target = if (dhikr.target > 0) dhikr.target else 33
    val currentTour = if (target > 0) localCount / target else 0
    val cycleCount = if (target > 0) localCount % target else localCount
    val isTourJustCompleted = target > 0 && localCount > 0 && (localCount % target == 0)

    // Metadata lookup from catalog for rich virtues and pronunciations
    val catalogMeta = remember(dhikr.dhikrKey) {
        IslamicDataCatalog.defaultDhikrs.find { it.key == dhikr.dhikrKey }
    }

    val arabicText = if (dhikr.arabicText.isNotEmpty()) dhikr.arabicText else (catalogMeta?.arabic ?: "سُبْحَانَ اللَّهِ")
    val turkishReading = catalogMeta?.turkish ?: dhikr.title
    val meaningText = if (dhikr.meaning.isNotEmpty()) dhikr.meaning else (catalogMeta?.meaning ?: "Allah'ı her türlü eksiklikten tenzih ederim")
    val virtueText = catalogMeta?.virtue ?: ""

    // Button press animation scale
    val buttonScale = remember { Animatable(1f) }

    fun performStepIncrement() {
        val nextCount = localCount + 1
        localCount = nextCount
        onIncrement()
        if (isAudioEnabled) playClickSound(context)
        triggerHapticDhikr(context, nextCount, target, isHapticEnabled)

        coroutineScope.launch {
            buttonScale.animateTo(0.93f, animationSpec = tween(40))
            buttonScale.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }

    fun performReset() {
        localCount = 0
        onReset()
        triggerHapticDhikr(context, 0, target, isHapticEnabled)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFFAF8F5)), // Sıcak krem / parşömen arka plan
            color = Color(0xFFFAF8F5)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Arka plan İslami Geometrik Yıldız Dokusu (Subtle Islamic Background Ornamentation)
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawIslamicBackgroundPattern(size, Color(0xFF047857).copy(alpha = 0.035f))
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .systemBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // --- 1. Üst Bar: Kapat Butonu & Küçük "Zikirmatik" Başlığı ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(38.dp)
                                .background(Color.Black.copy(alpha = 0.05f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Kapat",
                                tint = Color(0xFF1F2937),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Üst Ortadaki Yeşil Noktalı Başlık Rozeti
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF059669))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = strings.tabZikirmatik,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF065F46)
                            )
                        }

                        // Sağ Boşluk / Dengeleme
                        Spacer(modifier = Modifier.size(38.dp))
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // --- 2. Arapça Hat, Okunuş & Anlam Başlığı ---
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp)
                    ) {
                        // Arapça Metin
                        Text(
                            text = arabicText,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF111827),
                            textAlign = TextAlign.Center,
                            lineHeight = 44.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Türkçe Okunuş (Altın / Kehribar Vurgulu)
                        Text(
                            text = turkishReading,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB45309), // Amber-700
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Anlam
                        Text(
                            text = meaningText,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = Color(0xFF4B5563),
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // --- 3. Merkez: İslami Tezhip Rozet & Zümrüt Zikir Sayacı Butonu ---
                    Box(
                        modifier = Modifier
                            .size(310.dp)
                            .scale(buttonScale.value)
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { performStepIncrement() }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Tezhip Rozet Motifi (Mandala Petals + Gold Inlays Canvas)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawIslamicTezhipRosette(size)
                        }

                        // İçteki Zümrüt Yeşili 3D Madalyon
                        Box(
                            modifier = Modifier
                                .size(210.dp)
                                .clip(CircleShape)
                                .shadow(elevation = 12.dp, shape = CircleShape, ambientColor = Color(0xFF064E3B), spotColor = Color(0xFF047857))
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            Color(0xFF10B981), // Parlak Zümrüt Üst
                                            Color(0xFF059669), // Zümrüt Gövde
                                            Color(0xFF047857), // Koyu Zümrüt
                                            Color(0xFF064E3B)  // Derin Gölge
                                        ),
                                        center = Offset(210f * 0.9f, 210f * 0.7f),
                                        radius = 320f
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            // Üst Cam Yansıma Vurgusu (Gloss Highlight)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                val path = Path().apply {
                                    moveTo(w * 0.2f, h * 0.12f)
                                    quadraticTo(w * 0.5f, h * 0.05f, w * 0.8f, h * 0.12f)
                                    quadraticTo(w * 0.5f, h * 0.42f, w * 0.2f, h * 0.12f)
                                    close()
                                }
                                drawPath(
                                    path = path,
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.38f),
                                            Color.White.copy(alpha = 0.02f)
                                        )
                                    )
                                )
                            }

                            // Ortadaki Sayı ve Zikir İsmi
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "$cycleCount",
                                    fontSize = 58.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color.White,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 60.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = dhikr.title.uppercase(),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White.copy(alpha = 0.9f),
                                    letterSpacing = 2.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1
                                )
                                if (currentTour > 0) {
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(0xFFFEF3C7).copy(alpha = 0.92f)
                                    ) {
                                        Text(
                                            text = "${strings.tasbihTour.uppercase()} $currentTour",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = Color(0xFF92400E),
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // --- 4. Kontrol Paneli: [Sıfırla] | [Tur & Hedef Bilgisi] | [Ses & Titreşim] ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Sol Bölüm: ↺ Sıfırla Butonu
                        Surface(
                            onClick = { performReset() },
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White,
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE5E7EB)),
                            shadowElevation = 1.dp,
                            modifier = Modifier
                                .width(90.dp)
                                .height(44.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Sıfırla",
                                    tint = Color(0xFF4B5563),
                                    modifier = Modifier.size(17.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strings.tasbihReset,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF374151)
                                )
                            }
                        }

                        // Orta Bölüm: Tur, Döngü Sayacı & Hedef
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "${strings.tasbihTour}: $currentTour",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (currentTour > 0) Color(0xFFB45309) else Color(0xFF6B7280)
                                )
                                Text(
                                    text = "•",
                                    fontSize = 12.sp,
                                    color = Color(0xFF9CA3AF)
                                )
                                Text(
                                    text = "${strings.dhikrTarget}: $target",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF6B7280)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "$cycleCount / $target",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = if (isTourJustCompleted || currentTour > 0) Color(0xFF047857) else Color(0xFF111827)
                            )
                            Text(
                                text = "${strings.tasbihTotal} $localCount",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF9CA3AF)
                            )
                        }

                        // Sağ Bölüm: Ses ve Titreşim Butonları
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Ses Aç/Kapat Butonu
                            Surface(
                                onClick = { isAudioEnabled = !isAudioEnabled },
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isAudioEnabled) Color(0xFF10B981).copy(alpha = 0.5f) else Color(0xFFE5E7EB)
                                ),
                                shadowElevation = 1.dp,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (isAudioEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                        contentDescription = "Ses",
                                        tint = if (isAudioEnabled) Color(0xFF059669) else Color(0xFF9CA3AF),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            // Titreşim Butonu
                            Surface(
                                onClick = { isHapticEnabled = !isHapticEnabled },
                                shape = RoundedCornerShape(16.dp),
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    if (isHapticEnabled) Color(0xFFD97706).copy(alpha = 0.5f) else Color(0xFFE5E7EB)
                                ),
                                shadowElevation = 1.dp,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Vibration,
                                        contentDescription = "Titreşim",
                                        tint = if (isHapticEnabled) Color(0xFFD97706) else Color(0xFF9CA3AF),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // --- 5. Alt Bölüm: Günün Ayeti / Fazilet & Paylaşım Kartı ---
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF3F4F6)),
                        shadowElevation = 1.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.MenuBook,
                                        contentDescription = null,
                                        tint = Color(0xFFB45309),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = strings.tasbihVirtueAndMeaning,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF92400E),
                                        letterSpacing = 0.5.sp
                                    )
                                }

                                IconButton(
                                    onClick = {
                                        val shareText = "${dhikr.title}\n$arabicText\n$turkishReading\n$meaningText\n\n$virtueText"
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, "Zikri Paylaş"))
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Paylaş",
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            if (virtueText.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = virtueText,
                                    fontSize = 12.sp,
                                    color = Color(0xFF4B5563),
                                    lineHeight = 17.sp
                                )
                            } else {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = meaningText,
                                    fontSize = 12.sp,
                                    color = Color(0xFF4B5563),
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Arka plan için zarif İslami yıldız geometrisi deseni çizer
 */
private fun drawIslamicBackgroundPattern(size: Size, color: Color) {
    val step = 64f
    val cols = (size.width / step).toInt() + 2
    val rows = (size.height / step).toInt() + 2

    for (c in 0..cols) {
        for (r in 0..rows) {
            val cx = c * step
            val cy = r * step
            // 8 köşeli yıldız motifi noktaları
            val rOuter = 16f
            val rInner = 8f
            // Basit İslami yıldız
            val path = Path()
            for (i in 0 until 16) {
                val angle = (i * PI / 8.0).toFloat()
                val radius = if (i % 2 == 0) rOuter else rInner
                val x = cx + radius * cos(angle)
                val y = cy + radius * sin(angle)
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
        }
    }
}

/**
 * Zikir sayacı etrafındaki 16 yapraklı otantik Osmanlı/İslam Tezhip rozetini çizer
 */
private fun DrawScope.drawIslamicTezhipRosette(canvasSize: Size) {
    val cx = canvasSize.width / 2f
    val cy = canvasSize.height / 2f
    val baseRadius = 105.dp.toPx() // Merkez butonun yarıçapı
    val petalCount = 16

    val goldOutline = Color(0xFFD4AF37)
    val goldDark = Color(0xFF996515)
    val tealInlay = Color(0xFF0F766E)
    val navyInlay = Color(0xFF1E3A8A)
    val emeraldInlay = Color(0xFF065F46)
    val floralCream = Color(0xFFFFFBEB)

    // Dış Halka İnce Altın Boncuklar
    for (i in 0 until 48) {
        val angle = (i * 2 * PI / 48.0).toFloat()
        val beadRadius = baseRadius + 44.dp.toPx()
        val bx = cx + beadRadius * cos(angle)
        val by = cy + beadRadius * sin(angle)
        drawCircle(
            color = if (i % 3 == 0) goldOutline else goldDark.copy(alpha = 0.6f),
            radius = if (i % 3 == 0) 2.2.dp.toPx() else 1.2.dp.toPx(),
            center = Offset(bx, by)
        )
    }

    // 16 Adet Tezhip Yaprağı (Ornate Petals)
    for (i in 0 until petalCount) {
        val angle = (i * 2 * PI / petalCount.toDouble()).toFloat()
        val nextAngle = ((i + 1) * 2 * PI / petalCount.toDouble()).toFloat()
        val midAngle = (angle + nextAngle) / 2f

        val rOuter = baseRadius + 38.dp.toPx()
        val rInner = baseRadius - 2.dp.toPx()
        val rMid = baseRadius + 22.dp.toPx()

        val p1x = cx + rInner * cos(angle)
        val p1y = cy + rInner * sin(angle)

        val p2x = cx + rOuter * cos(midAngle)
        val p2y = cy + rOuter * sin(midAngle)

        val p3x = cx + rInner * cos(nextAngle)
        val p3y = cy + rInner * sin(nextAngle)

        val ctrl1x = cx + rMid * cos(angle + 0.1f)
        val ctrl1y = cy + rMid * sin(angle + 0.1f)

        val ctrl2x = cx + rMid * cos(nextAngle - 0.1f)
        val ctrl2y = cy + rMid * sin(nextAngle - 0.1f)

        // Dış Yaprak Gövdesi (Krem & Altın Dolgulu)
        val petalPath = Path().apply {
            moveTo(p1x, p1y)
            quadraticTo(ctrl1x, ctrl1y, p2x, p2y)
            quadraticTo(ctrl2x, ctrl2y, p3x, p3y)
            close()
        }

        // Yaprak dolgusu
        drawPath(
            path = petalPath,
            brush = Brush.radialGradient(
                colors = listOf(
                    floralCream,
                    Color(0xFFFEF3C7),
                    Color(0xFFFDE68A)
                ),
                center = Offset(p2x, p2y),
                radius = 60f
            ),
            style = Fill
        )

        // Yaprak Altın Sınır Çizgisi
        drawPath(
            path = petalPath,
            color = goldOutline,
            style = Stroke(width = 1.4.dp.toPx())
        )

        // Yaprak İçi Turkuaz / Zümrüt / Lacivert Mineli Damla
        val rInlayCenter = baseRadius + 18.dp.toPx()
        val inlayX = cx + rInlayCenter * cos(midAngle)
        val inlayY = cy + rInlayCenter * sin(midAngle)

        val inlayColor = when (i % 3) {
            0 -> tealInlay
            1 -> navyInlay
            else -> emeraldInlay
        }

        drawCircle(
            color = inlayColor,
            radius = 5.dp.toPx(),
            center = Offset(inlayX, inlayY)
        )
        drawCircle(
            color = goldOutline,
            radius = 5.dp.toPx(),
            center = Offset(inlayX, inlayY),
            style = Stroke(width = 1.dp.toPx())
        )

        // Küçük Tepe Noktası Boncuğu
        drawCircle(
            color = goldOutline,
            radius = 2.dp.toPx(),
            center = Offset(p2x, p2y)
        )
    }

    // İç Çerçeve Altın Çember
    drawCircle(
        color = goldOutline,
        radius = baseRadius + 1.dp.toPx(),
        center = Offset(cx, cy),
        style = Stroke(width = 2.dp.toPx())
    )
    drawCircle(
        color = goldDark,
        radius = baseRadius + 3.dp.toPx(),
        center = Offset(cx, cy),
        style = Stroke(width = 1.dp.toPx())
    )
}

fun playClickSound(context: Context) {
    try {
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        audioManager?.playSoundEffect(SoundEffectConstants.CLICK, 1.0f)
    } catch (_: Exception) {}
}

fun triggerHapticDhikr(context: Context, count: Int, target: Int, isHapticEnabled: Boolean) {
    if (!isHapticEnabled) return
    try {
        val isTargetReached = target > 0 && count % target == 0
        val is33or66 = count > 0 && (count % 33 == 0 && count % 99 != 0)
        val is99 = count > 0 && count % 99 == 0
        val is100 = count > 0 && count % 100 == 0

        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        } ?: return

        if (!vibrator.hasVibrator()) return

        when {
            isTargetReached || is100 -> {
                val timings = longArrayOf(0, 80, 50, 120, 50, 240)
                val amplitudes = intArrayOf(0, 180, 0, 220, 0, 255)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(timings, -1)
                }
            }
            is99 -> {
                val timings = longArrayOf(0, 45, 50, 45, 50, 45)
                val amplitudes = intArrayOf(0, 200, 0, 200, 0, 255)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(timings, -1)
                }
            }
            is33or66 -> {
                val timings = longArrayOf(0, 50, 60, 60)
                val amplitudes = intArrayOf(0, 200, 255)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createWaveform(timings, amplitudes, -1))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(timings, -1)
                }
            }
            else -> {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_CLICK))
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(25, 120))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(25)
                }
            }
        }
    } catch (_: Exception) {}
}
