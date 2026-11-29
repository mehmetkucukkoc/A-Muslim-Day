cat << 'INNER_EOF' > app/src/main/java/com/example/ui/components/ZakatCalculatorScreen.kt
package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ZakatCalculatorScreen(
    onNavigateBack: () -> Unit
) {
    var cashAmount by remember { mutableStateOf("") }
    var goldAmount by remember { mutableStateOf("") } // in grams
    var silverAmount by remember { mutableStateOf("") } // in grams
    var debtsAmount by remember { mutableStateOf("") }
    
    // Hardcoded for example, ideally fetched from an API
    val goldPricePerGram = 2800.0 // Try to keep it somewhat realistic
    val silverPricePerGram = 32.0 
    
    val cash = cashAmount.toDoubleOrNull() ?: 0.0
    val gold = goldAmount.toDoubleOrNull() ?: 0.0
    val silver = silverAmount.toDoubleOrNull() ?: 0.0
    val debts = debtsAmount.toDoubleOrNull() ?: 0.0
    
    val totalAssets = cash + (gold * goldPricePerGram) + (silver * silverPricePerGram)
    val netAssets = totalAssets - debts
    
    // Nisap threshold is roughly 80.18 grams of gold
    val nisapThreshold = 80.18 * goldPricePerGram
    
    val isEligible = netAssets >= nisapThreshold
    val zakatAmount = if (isEligible) netAssets * 0.025 else 0.0
    
    var showInfo by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Zekât Hesaplayıcı", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(
                    text = "Varlıklarınızı Giriniz",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                OutlinedTextField(
                    value = cashAmount,
                    onValueChange = { cashAmount = it },
                    label = { Text("Nakit Para ve Dövizler (TL)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.MonetizationOn, null) },
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = goldAmount,
                    onValueChange = { goldAmount = it },
                    label = { Text("Altın (Gram)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.MonetizationOn, null) },
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = silverAmount,
                    onValueChange = { silverAmount = it },
                    label = { Text("Gümüş (Gram)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.MonetizationOn, null) },
                    singleLine = true
                )
            }
            item {
                OutlinedTextField(
                    value = debtsAmount,
                    onValueChange = { debtsAmount = it },
                    label = { Text("Borçlarınız (TL)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = { Icon(Icons.Default.MonetizationOn, null) },
                    singleLine = true
                )
            }
            
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEligible) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Net Varlık: ₺${String.format("%.2f", netAssets.coerceAtLeast(0.0))}",
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Nisap Miktarı (80.18gr Altın): ₺${String.format("%.2f", nisapThreshold)}",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        
                        if (isEligible) {
                            Text(
                                text = "Zekât Düşüyor",
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Ödenmesi Gereken Zekât",
                                fontSize = 16.sp
                            )
                            Text(
                                text = "₺${String.format("%.2f", zakatAmount)}",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = "Varlığınız nisap miktarının altında olduğu için zekât farz değildir.",
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 16.sp
                            )
                        }
                    }
                }
            }
            
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clickable { showInfo = !showInfo },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Info, 
                                    contentDescription = "Bilgi",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Zekât Nasıl Hesaplanır?",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Icon(
                                if (showInfo) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                contentDescription = "Genişlet/Daralt",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        
                        AnimatedVisibility(visible = showInfo) {
                            Column(
                                modifier = Modifier.padding(top = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "• Zekât, İslam'ın beş şartından biridir ve nisap miktarına ulaşan mala sahip olan Müslümanlara farzdır.",
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "• Nisap Miktarı: Zenginliğin asgari ölçüsüdür. Altın için 80.18 gram, gümüş için 595 gram olarak kabul edilir.",
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "• Hesaplama Yöntemi: Nakit, altın, döviz ve ticaret malları toplanır. Varsa vadesi gelmiş borçlar çıkarılır (Net Varlık).",
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "• Net varlığınız nisap miktarını aşıyorsa ve bu varlığın üzerinden tam bir kamerî yıl geçmişse, toplam üzerinden %2.5 (1/40) oranında zekât verilir.",
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Not: Bu hesaplama sadece genel bilgi amaçlıdır. Altın fiyatları ve kur değişkenlik gösterebilir. Kesin ve detaylı bilgi için yerel Diyanet işleri veya güvenilir fıkhî kaynaklara danışınız.",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                )
                            }
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}
INNER_EOF
