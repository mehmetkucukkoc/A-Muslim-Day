package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brightness3
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.HijriDateInfo

@Composable
fun RamadanSpecialBanner(
    hijriInfo: HijriDateInfo,
    isRamadanModeEnabled: Boolean,
    onToggleRamadanMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val showBanner = isRamadanModeEnabled || hijriInfo.specialDayTitle != null

    AnimatedVisibility(visible = showBanner) {
        Card(
            modifier = modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = if (isRamadanModeEnabled || hijriInfo.isRamadan) {
                                listOf(Color(0xFF581C87), Color(0xFF7E22CE), Color(0xFF9333EA))
                            } else {
                                listOf(Color(0xFF831843), Color(0xFF9D174D), Color(0xFFBE185D))
                            }
                        ),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.2f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isRamadanModeEnabled || hijriInfo.isRamadan) Icons.Default.Nightlight else Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFFDE047),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            val strings = com.example.ui.theme.LocalAppStrings.current
                            Text(
                                text = if (isRamadanModeEnabled || hijriInfo.isRamadan) {
                                    hijriInfo.specialDayTitle ?: strings.ramadanActive
                                } else {
                                    hijriInfo.specialDayTitle ?: strings.specialDayActive
                                },
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isRamadanModeEnabled || hijriInfo.isRamadan) {
                                    strings.ramadanDesc
                                } else {
                                    hijriInfo.specialDayDescription ?: strings.specialDayDesc
                                },
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp,
                                lineHeight = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    val strings = com.example.ui.theme.LocalAppStrings.current
                    FilterChip(
                        selected = isRamadanModeEnabled,
                        onClick = onToggleRamadanMode,
                        label = {
                            Text(
                                text = if (isRamadanModeEnabled) strings.ramadanOpen else strings.ramadanLabel,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFDE047),
                            selectedLabelColor = Color(0xFF581C87),
                            selectedLeadingIconColor = Color(0xFF581C87),
                            containerColor = Color.White.copy(alpha = 0.15f),
                            labelColor = Color.White,
                            iconColor = Color.White
                        )
                    )
                }
            }
        }
    }
}
