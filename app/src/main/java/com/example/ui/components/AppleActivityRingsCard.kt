package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ActivityRingMetrics
import com.example.ui.theme.*

@Composable
fun AppleActivityRingsCard(
    metrics: ActivityRingMetrics,
    totalCompleted: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val animatedFarz by animateFloatAsState(
        targetValue = metrics.farzProgress,
        animationSpec = tween(durationMillis = 800),
        label = "farzRing"
    )
    val animatedSunnah by animateFloatAsState(
        targetValue = metrics.sunnahProgress,
        animationSpec = tween(durationMillis = 900),
        label = "sunnahRing"
    )
    val animatedDhikr by animateFloatAsState(
        targetValue = metrics.dhikrProgress,
        animationSpec = tween(durationMillis = 1000),
        label = "dhikrRing"
    )

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header: Title & Streak Flame Badge (Apple Fitness / Fabulous style)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "GÜNLÜK İBADET HALKALARI",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        letterSpacing = 1.2.sp
                    )
                    Text(
                        text = "Ruhani Aktivite & Takip",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Apple Fitness Streak Badge
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AppleFlame.copy(alpha = 0.12f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, AppleFlame.copy(alpha = 0.3f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = null,
                            tint = AppleFlame,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${metrics.streakDays} Gün Seri",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AppleFlame
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Main Rings Row: Concentric Rings Canvas on Left + Ring Legends on Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Concentric Activity Rings Canvas
                Box(
                    modifier = Modifier
                        .size(130.dp)
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val primaryContainerColor = MaterialTheme.colorScheme.primaryContainer
                    val primaryColor = MaterialTheme.colorScheme.primary
                    val secondaryContainerColor = MaterialTheme.colorScheme.secondaryContainer
                    val secondaryColor = MaterialTheme.colorScheme.secondary
                    val tertiaryContainerColor = MaterialTheme.colorScheme.tertiaryContainer
                    val tertiaryColor = MaterialTheme.colorScheme.tertiary

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 10.dp.toPx()
                        val spacing = 3.dp.toPx()
                        val center = Offset(size.width / 2f, size.height / 2f)

                        // Outer Ring: Farz Namazlar (Apple Emerald)
                        val r1 = (size.minDimension / 2f) - (strokeWidth / 2f)
                        // Track
                        drawCircle(
                            color = primaryContainerColor,
                            radius = r1,
                            center = center,
                            style = Stroke(width = strokeWidth)
                        )
                        // Progress Arc
                        if (animatedFarz > 0f) {
                            drawArc(
                                color = primaryColor,
                                startAngle = -90f,
                                sweepAngle = (animatedFarz * 360f).coerceIn(0f, 360f),
                                useCenter = false,
                                topLeft = Offset(center.x - r1, center.y - r1),
                                size = Size(r1 * 2, r1 * 2),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        // Middle Ring: Sünnet & Nafile (Apple Amber Gold)
                        val r2 = r1 - strokeWidth - spacing
                        drawCircle(
                            color = secondaryContainerColor,
                            radius = r2,
                            center = center,
                            style = Stroke(width = strokeWidth)
                        )
                        if (animatedSunnah > 0f) {
                            drawArc(
                                color = secondaryColor,
                                startAngle = -90f,
                                sweepAngle = (animatedSunnah * 360f).coerceIn(0f, 360f),
                                useCenter = false,
                                topLeft = Offset(center.x - r2, center.y - r2),
                                size = Size(r2 * 2, r2 * 2),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }

                        // Inner Ring: Zikir & Tilavet (Apple Cyan Blue)
                        val r3 = r2 - strokeWidth - spacing
                        drawCircle(
                            color = tertiaryContainerColor,
                            radius = r3,
                            center = center,
                            style = Stroke(width = strokeWidth)
                        )
                        if (animatedDhikr > 0f) {
                            drawArc(
                                color = tertiaryColor,
                                startAngle = -90f,
                                sweepAngle = (animatedDhikr * 360f).coerceIn(0f, 360f),
                                useCenter = false,
                                topLeft = Offset(center.x - r3, center.y - r3),
                                size = Size(r3 * 2, r3 * 2),
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                            )
                        }
                    }

                    // Center Mini Sparkle/Percentage
                    val overallPercentage = if (totalCount > 0) ((totalCompleted.toFloat() / totalCount) * 100).toInt() else 0
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "%$overallPercentage",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Right Metrics Breakdown (Apple Fitness Style)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Farz Metric
                    RingLegendRow(
                        dotColor = MaterialTheme.colorScheme.primary,
                        title = "Farz Namazlar",
                        progressText = "${metrics.farzCompleted} / ${metrics.farzTotal}",
                        percentage = (metrics.farzProgress * 100).toInt()
                    )

                    // Sünnet & Nafile Metric
                    RingLegendRow(
                        dotColor = MaterialTheme.colorScheme.secondary,
                        title = "Sünnet & Nafile",
                        progressText = "${metrics.sunnahCompleted} / ${metrics.sunnahTotal}",
                        percentage = (metrics.sunnahProgress * 100).toInt()
                    )

                    // Zikir & Tilavet Metric
                    RingLegendRow(
                        dotColor = MaterialTheme.colorScheme.tertiary,
                        title = "Zikir & Tilavet",
                        progressText = "${metrics.dhikrCompleted} / ${metrics.dhikrTotal}",
                        percentage = (metrics.dhikrProgress * 100).toInt()
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Bottom Motivational Banner (Fabulous / Gentler Streak style)
            val remaining = (totalCount - totalCompleted).coerceAtLeast(0)
            val motivationText = when {
                remaining == 0 && totalCount > 0 -> "Maşallah! Bugün tüm ibadet halkalarını kapattınız."
                remaining <= 3 -> "Harika gidiyorsun! Halkaları kapatmaya sadece $remaining ibadet kaldı."
                else -> "Günün bereketini yakalamak için halkaları doldurmaya devam et."
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (remaining == 0) Icons.Default.CheckCircle else Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = if (remaining == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = motivationText,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun RingLegendRow(
    dotColor: Color,
    title: String,
    progressText: String,
    percentage: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = progressText,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = dotColor
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "(%$percentage)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
