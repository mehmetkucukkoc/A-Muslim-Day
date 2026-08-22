package com.example.ui.components

import androidx.compose.material3.MaterialTheme

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TimePeriod
import com.example.data.model.WorshipCategory
import com.example.ui.WorshipDisplayItem
import com.example.ui.theme.*

@Composable
fun WorshipFilterChips(
    worshipItems: List<WorshipDisplayItem>,
    selectedCategory: WorshipCategory?,
    selectedPeriod: TimePeriod?,
    onCategoryFilterSelected: (WorshipCategory?) -> Unit,
    onPeriodFilterSelected: (TimePeriod?) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = com.example.ui.theme.LocalAppStrings.current
    val allLabel = strings.filterAll

    val chronologicalPeriods = listOf(
        TimePeriod.TEHECCUD_SEHER,
        TimePeriod.SABAH_IMSAK,
        TimePeriod.ISRAK_DUSLUK,
        TimePeriod.OGLE,
        TimePeriod.IKINDI,
        TimePeriod.AKSAM,
        TimePeriod.YATSI_GECE,
        TimePeriod.GUN_BOYU
    )

    Column(modifier = modifier.fillMaxWidth()) {
        // Category Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null && selectedPeriod == null,
                onClick = {
                    onCategoryFilterSelected(null)
                    onPeriodFilterSelected(null)
                },
                label = { Text("$allLabel (${worshipItems.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                shape = RoundedCornerShape(16.dp),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White,
                    containerColor = MaterialTheme.colorScheme.surface,
                    labelColor = MaterialTheme.colorScheme.onSurface
                ),
                border = FilterChipDefaults.filterChipBorder(
                    enabled = true,
                    selected = selectedCategory == null && selectedPeriod == null,
                    borderColor = if (selectedCategory == null && selectedPeriod == null) Color.Transparent else MaterialTheme.colorScheme.outlineVariant
                )
            )

            WorshipCategory.values().forEach { category ->
                val count = worshipItems.count { it.category == category }
                if (count > 0) {
                    val isSel = selectedCategory == category
                    val catColor = when (category) {
                        WorshipCategory.FARZ -> MaterialTheme.colorScheme.primary
                        WorshipCategory.SUNNET -> MaterialTheme.colorScheme.secondary
                        WorshipCategory.NAFILE -> Color(0xFFE11D48)
                        WorshipCategory.ZIKIR -> MaterialTheme.colorScheme.onTertiaryContainer
                        WorshipCategory.DUA -> Color(0xFFD97706)
                        WorshipCategory.KURAN -> ApplePurple
                        WorshipCategory.RAMAZAN -> Color(0xFF9333EA)
                        WorshipCategory.OZEL_GUN -> Color(0xFFBE185D)
                    }

                    val catName = when (category) {
                        WorshipCategory.FARZ -> strings.catFarz
                        WorshipCategory.SUNNET -> strings.catSunnet
                        WorshipCategory.NAFILE -> strings.catNafile
                        WorshipCategory.ZIKIR -> strings.catZikir
                        WorshipCategory.DUA -> strings.catDua
                        WorshipCategory.KURAN -> strings.catKuran
                        WorshipCategory.RAMAZAN -> strings.catRamazan
                        WorshipCategory.OZEL_GUN -> strings.catOzelGun
                    }

                    FilterChip(
                        selected = isSel,
                        onClick = { onCategoryFilterSelected(category) },
                        label = { Text("$catName ($count)", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(16.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = catColor,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurface
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSel,
                            borderColor = if (isSel) Color.Transparent else MaterialTheme.colorScheme.outlineVariant
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Time Period Filter
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            chronologicalPeriods.forEach { period ->
                val count = worshipItems.count { it.period == period }
                if (count > 0) {
                    val isSelected = selectedPeriod == period
                    val translatedTitle = when (period) {
                        TimePeriod.TEHECCUD_SEHER -> strings.periodTeheccud
                        TimePeriod.SABAH_IMSAK -> strings.periodSabah
                        TimePeriod.ISRAK_DUSLUK -> strings.periodIsrak
                        TimePeriod.OGLE -> strings.periodOgle
                        TimePeriod.IKINDI -> strings.periodIkindi
                        TimePeriod.AKSAM -> strings.periodAksam
                        TimePeriod.YATSI_GECE -> strings.periodYatsi
                        TimePeriod.GUN_BOYU -> strings.periodGunBoyu
                    }
                    SuggestionChip(
                        onClick = { onPeriodFilterSelected(if (isSelected) null else period) },
                        label = {
                            Text(
                                text = translatedTitle,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                            )
                        },
                        shape = RoundedCornerShape(16.dp),
                        border = if (isSelected) {
                            SuggestionChipDefaults.suggestionChipBorder(
                                enabled = true,
                                borderColor = MaterialTheme.colorScheme.primary,
                                borderWidth = 1.2.dp
                            )
                        } else SuggestionChipDefaults.suggestionChipBorder(
                            enabled = true,
                            borderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        colors = SuggestionChipDefaults.suggestionChipColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PeriodSectionHeader(
    period: TimePeriod,
    completedCount: Int,
    totalCount: Int,
    isActivePeriod: Boolean = false,
    modifier: Modifier = Modifier
) {
    val strings = com.example.ui.theme.LocalAppStrings.current
    val translatedTitle = when (period) {
        TimePeriod.TEHECCUD_SEHER -> strings.periodTeheccud
        TimePeriod.SABAH_IMSAK -> strings.periodSabah
        TimePeriod.ISRAK_DUSLUK -> strings.periodIsrak
        TimePeriod.OGLE -> strings.periodOgle
        TimePeriod.IKINDI -> strings.periodIkindi
        TimePeriod.AKSAM -> strings.periodAksam
        TimePeriod.YATSI_GECE -> strings.periodYatsi
        TimePeriod.GUN_BOYU -> strings.periodGunBoyu
    }

    val (periodIcon, iconTint, bgTint) = when (period) {
        TimePeriod.TEHECCUD_SEHER -> Triple(Icons.Default.NightsStay, Color(0xFF6366F1), Color(0xFFEEF2FF))
        TimePeriod.SABAH_IMSAK -> Triple(Icons.Default.WbTwilight, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
        TimePeriod.ISRAK_DUSLUK -> Triple(Icons.Default.WbSunny, MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondaryContainer)
        TimePeriod.OGLE -> Triple(Icons.Default.LightMode, Color(0xFFD97706), Color(0xFFFEF3C7))
        TimePeriod.IKINDI -> Triple(Icons.Default.WbCloudy, Color(0xFFEA580C), Color(0xFFFFEDD5))
        TimePeriod.AKSAM -> Triple(Icons.Default.Flare, ApplePurple, Color(0xFFF3E8FF))
        TimePeriod.YATSI_GECE -> Triple(Icons.Default.Bedtime, Color(0xFF2563EB), Color(0xFFDBEAFE))
        TimePeriod.GUN_BOYU -> Triple(Icons.Default.AllInclusive, MaterialTheme.colorScheme.onPrimaryContainer, MaterialTheme.colorScheme.primaryContainer)
    }

    val isAllCompleted = completedCount == totalCount && totalCount > 0

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp, start = 2.dp, end = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(bgTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = periodIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(14.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = translatedTitle,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (isActivePeriod) {
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFFDCFCE7),
                    border = androidx.compose.foundation.BorderStroke(0.8.dp, Color(0xFF22C55E))
                ) {
                    val strings = com.example.ui.theme.LocalAppStrings.current
                    Text(
                        text = strings.nowStr,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF166534),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = if (isAllCompleted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            border = if (isAllCompleted) androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)) else null
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)
            ) {
                if (isAllCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                    text = "$completedCount / $totalCount",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isAllCompleted) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AddCustomWorshipButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(
            1.2.dp,
            androidx.compose.ui.graphics.Brush.horizontalGradient(
                listOf(MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), MaterialTheme.colorScheme.primaryContainer)
            )
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                // "+" Icon Badge
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, Color(0xFF047857))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = com.example.ui.theme.LocalAppStrings.current.addCustomWorshipTitle,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                val strings = com.example.ui.theme.LocalAppStrings.current
                Column {
                    Text(
                        text = strings.addCustomWorshipTitle,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = strings.addCustomWorshipDesc,
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
