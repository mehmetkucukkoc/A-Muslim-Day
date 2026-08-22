package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.*

data class PrayerCheckPrompt(
    val prayerKey: String,          // "FAJR", "DUHA", "DHUHR", "ASR", "MAGHRIB", "ISHA", "TAHAJJUD"
    val prayerTitle: String,        // "Sabah Namazı", "Kuşluk Namazı", "Öğle Namazı", "İkindi Namazı", "Akşam Namazı", "Yatsı Namazı", "Teheccüd Namazı"
    val questionText: String,       // "Sabah namazını kıldın mı?", "Kuşluk namazını kıldın mı?", "Öğle namazını kıldın mı?"
    val timePeriodName: String,     // "Sabah Vakti", "Kuşluk & İşrak Vakti", "Öğle Vakti", "İkindi Vakti", "Akşam Vakti", "Yatsı Vakti", "Seher & Teheccüd"
    val timeRangeStr: String,       // "13:12 - 16:45"
    val worshipId: String,          // "fajr_fard", "duha_prayer", "dhuhr_fard", "asr_fard", "maghrib_fard", "isha_fard", "tahajjud_prayer"
    val relatedWorshipIds: List<String> = listOf(worshipId),
    val tasbihatKey: String? = null,
    val virtueOrHadith: String = ""
)

@Composable
fun PrayerCheckPopupDialog(
    prompt: PrayerCheckPrompt,
    onAnswerPrayed: () -> Unit,
    onAnswerNotPrayed: () -> Unit,
    onOpenTasbihat: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val strings = com.example.ui.theme.LocalAppStrings.current
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(16.dp),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 10.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header badge with Crescent / Mosque icon
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(MaterialTheme.colorScheme.primaryContainer, Color(0xFFD1FAE5))
                            )
                        )
                        .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when (prompt.prayerKey) {
                            "FAJR" -> Icons.Default.WbTwilight
                            "DUHA" -> Icons.Default.WbSunny
                            "DHUHR" -> Icons.Default.LightMode
                            "ASR" -> Icons.Default.FilterDrama
                            "MAGHRIB" -> Icons.Default.WbTwilight
                            "ISHA" -> Icons.Default.Bedtime
                            else -> Icons.Default.Nightlight
                        },
                        contentDescription = "Vakit İkonu",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Vakit & Zaman Rozeti
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AccessTime,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${prompt.timePeriodName} (${prompt.timeRangeStr})",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Ana Soru Başlığı (Örn: "Öğle namazını kıldın mı?")
                Text(
                    text = prompt.questionText,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    letterSpacing = (-0.4).sp,
                    lineHeight = 28.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Açıklama / Fazilet
                if (prompt.virtueOrHadith.isNotEmpty()) {
                    Text(
                        text = prompt.virtueOrHadith,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                } else {
                    Text(
                        text = strings.promptSubtext,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                }

                // Buton 1: "Evet, Kıldım" (Büyük Yeşil Buton)
                Button(
                    onClick = onAnswerPrayed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.yesPrayed,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Buton 2: "Henüz Kılmadım" (Outlined Buton)
                OutlinedButton(
                    onClick = onAnswerNotPrayed,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.notYetPrayed,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Buton 3: Tesbihat Aç (Eğer Tesbihatı varsa)
                if (prompt.tasbihatKey != null && onOpenTasbihat != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(
                        onClick = {
                            onOpenTasbihat(prompt.tasbihatKey)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoStories,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${prompt.prayerTitle} ${strings.viewTasbihatSuffix}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}
