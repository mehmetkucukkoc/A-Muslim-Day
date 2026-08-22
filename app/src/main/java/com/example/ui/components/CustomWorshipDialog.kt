package com.example.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.TimePeriod
import com.example.data.model.WorshipCategory

@Composable
fun CustomWorshipDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, category: String, period: String, description: String, virtue: String) -> Unit
) {
    val strings = com.example.ui.theme.LocalAppStrings.current
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var virtue by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(WorshipCategory.NAFILE) }
    var selectedPeriod by remember { mutableStateOf(TimePeriod.GUN_BOYU) }

    var expandedCatMenu by remember { mutableStateOf(false) }
    var expandedPeriodMenu by remember { mutableStateOf(false) }

    val getPeriodTitle: (com.example.data.model.TimePeriod) -> String = { period ->
        when (period) {
            com.example.data.model.TimePeriod.TEHECCUD_SEHER -> strings.periodTeheccud
            com.example.data.model.TimePeriod.SABAH_IMSAK -> strings.periodSabah
            com.example.data.model.TimePeriod.ISRAK_DUSLUK -> strings.periodIsrak
            com.example.data.model.TimePeriod.OGLE -> strings.periodOgle
            com.example.data.model.TimePeriod.IKINDI -> strings.periodIkindi
            com.example.data.model.TimePeriod.AKSAM -> strings.periodAksam
            com.example.data.model.TimePeriod.YATSI_GECE -> strings.periodYatsi
            com.example.data.model.TimePeriod.GUN_BOYU -> strings.periodGunBoyu
        }
    }


    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Özel İbadet / Hedef Ekle",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("İbadet Adı *") },
                    placeholder = { Text("Örn: 10 Sayfa Cevşen Okuma, Kaza Namazı") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Category Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandedCatMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Kategori: ${selectedCategory.displayName}")
                    }
                    DropdownMenu(
                        expanded = expandedCatMenu,
                        onDismissRequest = { expandedCatMenu = false }
                    ) {
                        WorshipCategory.values().forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.displayName) },
                                onClick = {
                                    selectedCategory = cat
                                    expandedCatMenu = false
                                }
                            )
                        }
                    }
                }

                // Time Period Selector
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { expandedPeriodMenu = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text("Zaman: ${getPeriodTitle(selectedPeriod)}")
                    }
                    DropdownMenu(
                        expanded = expandedPeriodMenu,
                        onDismissRequest = { expandedPeriodMenu = false }
                    ) {
                        TimePeriod.values().forEach { per ->
                            DropdownMenuItem(
                                text = { Text("${per.title} (${per.subtitle})") },
                                onClick = {
                                    selectedPeriod = per
                                    expandedPeriodMenu = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Açıklama (İsteğe bağlı)") },
                    placeholder = { Text("Örn: Her gün 2 rekat kaza veya 1 cüz dinleme") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = virtue,
                    onValueChange = { virtue = it },
                    label = { Text("Fazilet / Not (İsteğe bağlı)") },
                    placeholder = { Text("Kişisel niyet veya hadis notu") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(
                            title.trim(),
                            selectedCategory.name,
                            selectedPeriod.name,
                            description.trim(),
                            virtue.trim()
                        )
                    }
                },
                enabled = title.isNotBlank()
            ) {
                Text("Ekle")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("İptal")
            }
        }
    )
}
