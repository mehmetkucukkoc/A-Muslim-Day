package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TextFields
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.core.ui.ArabicFont
import com.example.ui.theme.LocalAppStrings
import com.example.ui.theme.AppStrings
import com.example.util.IslamicCardImageGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class ShareCardTheme(
    val bgGradient: List<Color>,
    val headerTextColor: Color,
    val arabicTextColor: Color,
    val bodyTextColor: Color,
    val accentBorderColor: Color,
    val containerBg: Color,
    val badgeBg: Color,
    val badgeText: Color,
    val generatorTheme: IslamicCardImageGenerator.CardTheme
) {
    EMERALD_GOLD(
        bgGradient = listOf(Color(0xFF064E3B), Color(0xFF022C22)),
        headerTextColor = Color(0xFFFDE68A),
        arabicTextColor = Color(0xFFFEF3C7),
        bodyTextColor = Color(0xFFE2E8F0),
        accentBorderColor = Color(0xFFF59E0B),
        containerBg = Color(0xFF042F2C).copy(alpha = 0.6f),
        badgeBg = Color(0xFFF59E0B).copy(alpha = 0.2f),
        badgeText = Color(0xFFFDE68A),
        generatorTheme = IslamicCardImageGenerator.CardTheme.EMERALD_GOLD
    ),
    MIDNIGHT_BLUE(
        bgGradient = listOf(Color(0xFF0F172A), Color(0xFF1E293B)),
        headerTextColor = Color(0xFF38BDF8),
        arabicTextColor = Color(0xFFF8FAFC),
        bodyTextColor = Color(0xFFCBD5E1),
        accentBorderColor = Color(0xFF38BDF8),
        containerBg = Color(0xFF0B1329).copy(alpha = 0.7f),
        badgeBg = Color(0xFF38BDF8).copy(alpha = 0.2f),
        badgeText = Color(0xFFBAE6FD),
        generatorTheme = IslamicCardImageGenerator.CardTheme.MIDNIGHT_BLUE
    ),
    WARM_PARCHMENT(
        bgGradient = listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)),
        headerTextColor = Color(0xFF78350F),
        arabicTextColor = Color(0xFF451A03),
        bodyTextColor = Color(0xFF292524),
        accentBorderColor = Color(0xFFD97706),
        containerBg = Color(0xFFFFFFFF).copy(alpha = 0.75f),
        badgeBg = Color(0xFFD97706).copy(alpha = 0.15f),
        badgeText = Color(0xFF78350F),
        generatorTheme = IslamicCardImageGenerator.CardTheme.WARM_PARCHMENT
    ),
    PEARL_MINIMAL(
        bgGradient = listOf(Color(0xFFF8FAFC), Color(0xFFF1F5F9)),
        headerTextColor = Color(0xFF0F766E),
        arabicTextColor = Color(0xFF0F172A),
        bodyTextColor = Color(0xFF334155),
        accentBorderColor = Color(0xFF0D9488),
        containerBg = Color(0xFFFFFFFF),
        badgeBg = Color(0xFF0D9488).copy(alpha = 0.12f),
        badgeText = Color(0xFF0F766E),
        generatorTheme = IslamicCardImageGenerator.CardTheme.PEARL_MINIMAL
    )
}

fun ShareCardTheme.getDisplayName(strings: AppStrings): String = when (this) {
    ShareCardTheme.EMERALD_GOLD -> strings.shareThemeEmeraldGold
    ShareCardTheme.MIDNIGHT_BLUE -> strings.shareThemeMidnightBlue
    ShareCardTheme.WARM_PARCHMENT -> strings.shareThemeWarmParchment
    ShareCardTheme.PEARL_MINIMAL -> strings.shareThemePearlMinimal
}

@Composable
fun ShareCardDialog(
    content: String,
    title: String,
    source: String,
    arabicText: String? = null,
    transliteration: String? = null,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val graphicsLayer = rememberGraphicsLayer()
    var isSharingImage by remember { mutableStateOf(false) }
    var selectedTheme by remember { mutableStateOf(ShareCardTheme.EMERALD_GOLD) }
    // "on Google Play" in the app's language: shown on the card instead of the long store link.
    val storeLine = stringResource(R.string.share_store_line)
    val translit = transliteration?.trim().orEmpty()

    // Parse arabic text if content contains arabic and separate arabic from body
    val (extractedArabic, extractedBody) = remember(content, arabicText) {
        if (!arabicText.isNullOrBlank()) {
            arabicText to content
        } else {
            val lines = content.split("\n\n")
            val arabicPattern = Regex("[\\u0600-\\u06FF\\u0750-\\u077F\\u08A0-\\u08FF\\uFB50-\\uFDFF\\uFE70-\\uFEFF]")
            val firstArabicLine = lines.firstOrNull { arabicPattern.containsMatchIn(it) }
            if (firstArabicLine != null) {
                val remainingLines = lines.filter { it != firstArabicLine }.joinToString("\n\n")
                firstArabicLine to (if (remainingLines.isNotBlank()) remainingLines else "")
            } else {
                null to content
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.90f)
                .padding(vertical = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
            ) {
                // Header (Kapat & Başlık)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = strings.shareCardTitle,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.shareCardSubtitle,
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.shareCardClose,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Tema Seçici Butonlar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ShareCardTheme.values().forEach { theme ->
                        val isSelected = selectedTheme == theme
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            border = if (isSelected) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                            modifier = Modifier.clickable { selectedTheme = theme }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(theme.bgGradient.first())
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = theme.getDisplayName(strings),
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // =====================================================================
                // KART ÖNİZLEME (ÖZEL İSLAMİ TASARIMLI GÖRSEL KART)
                // =====================================================================
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .drawWithContent {
                            graphicsLayer.record {
                                this@drawWithContent.drawContent()
                            }
                            drawLayer(graphicsLayer)
                        }
                        .clip(RoundedCornerShape(16.dp))
                        .background(selectedTheme.bgGradient.first())
                        .border(
                            BorderStroke(1.5.dp, selectedTheme.accentBorderColor.copy(alpha = 0.7f)),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Üst İslami Motif & Besmele
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "⊰ ❖ ⊱",
                                fontSize = 12.sp,
                                color = selectedTheme.headerTextColor.copy(alpha = 0.8f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = selectedTheme.badgeBg
                            ) {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontSize = 13.sp,
                                    lineHeight = 26.sp,
                                    fontFamily = ArabicFont,
                                    fontWeight = FontWeight.Normal,
                                    color = selectedTheme.badgeText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "⊰ ❖ ⊱",
                                fontSize = 12.sp,
                                color = selectedTheme.headerTextColor.copy(alpha = 0.8f)
                            )
                        }

                        // Besmelenin esreleri başlık rozetine değmesin diye arada geniş boşluk
                        Spacer(modifier = Modifier.height(20.dp))

                        // Başlık Rozeti
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = selectedTheme.badgeBg,
                            border = BorderStroke(0.8.dp, selectedTheme.accentBorderColor.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = title.uppercase(),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Black,
                                color = selectedTheme.headerTextColor,
                                letterSpacing = 0.5.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Arapça Metin (Varsa)
                        if (!extractedArabic.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = selectedTheme.containerBg,
                                border = BorderStroke(0.8.dp, selectedTheme.accentBorderColor.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = extractedArabic,
                                        fontSize = 20.sp,
                                        fontFamily = ArabicFont,
                                        fontWeight = FontWeight.Normal,
                                        color = selectedTheme.arabicTextColor,
                                        lineHeight = 38.sp,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                        }

                        // Okunuş (italik, soluk) ve Meal (düz), Dualar sayfasındaki gibi ayrı stillerde
                        if (extractedBody.isNotBlank() || translit.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = selectedTheme.containerBg,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (translit.isNotBlank()) {
                                        Text(
                                            text = translit,
                                            fontSize = 12.5.sp,
                                            lineHeight = 18.sp,
                                            fontStyle = FontStyle.Italic,
                                            color = selectedTheme.bodyTextColor.copy(alpha = 0.72f),
                                            textAlign = TextAlign.Start
                                        )
                                    }
                                    if (extractedBody.isNotBlank()) {
                                        Text(
                                            text = extractedBody,
                                            fontSize = 13.sp,
                                            lineHeight = 19.sp,
                                            fontWeight = FontWeight.Normal,
                                            color = selectedTheme.bodyTextColor,
                                            textAlign = TextAlign.Start
                                        )
                                    }
                                }
                            }
                        }

                        // Kaynak / Açıklama
                        if (source.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.MenuBook,
                                    contentDescription = null,
                                    tint = selectedTheme.headerTextColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = source,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = selectedTheme.headerTextColor
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Alt Bilgi & Uygulama İmzası & Link
                        Divider(
                            color = selectedTheme.accentBorderColor.copy(alpha = 0.3f),
                            thickness = 0.8.dp,
                            modifier = Modifier.padding(horizontal = 24.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = selectedTheme.accentBorderColor,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = strings.shareCardAppSignature,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = selectedTheme.headerTextColor
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = null,
                                    tint = selectedTheme.accentBorderColor,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = storeLine,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = selectedTheme.bodyTextColor.copy(alpha = 0.75f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Alt Aksiyon Butonları (Görsel Kartı Paylaş, Kopyala, Metin)
                val appShareLink = "https://play.google.com/store/apps/details?id=com.aistudio.muslumaninbirgunu.vbrzkm"
                val fullShareText = remember(title, content, source, extractedArabic, extractedBody, translit, strings) {
                    buildString {
                        appendLine("✨ $title ✨")
                        appendLine()
                        if (!extractedArabic.isNullOrBlank()) {
                            appendLine(extractedArabic)
                            appendLine()
                        }
                        if (translit.isNotBlank()) {
                            appendLine(translit)
                            appendLine()
                        }
                        if (extractedBody.isNotBlank()) {
                            appendLine(extractedBody)
                            appendLine()
                        }
                        if (source.isNotBlank()) {
                            val sourcePrefixFormatted = if (strings.shareCardSourcePrefix.contains("%s")) {
                                String.format(strings.shareCardSourcePrefix, source)
                            } else {
                                "${strings.shareCardSourcePrefix}: $source"
                            }
                            appendLine("📖 $sourcePrefixFormatted")
                            appendLine()
                        }
                        appendLine("📱 ${strings.shareCardAppSignatureWithApp}")
                        val appLinkFormatted = if (strings.shareCardAppLinkPrefix.contains("%s")) {
                            String.format(strings.shareCardAppLinkPrefix, appShareLink)
                        } else {
                            "${strings.shareCardAppLinkPrefix}: $appShareLink"
                        }
                        append("🔗 $appLinkFormatted")
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Ana Buton: Görsel Kartı Paylaş (Resim Olarak WhatsApp / Sosyal Medya)
                    Button(
                        onClick = {
                            if (isSharingImage) return@Button
                            isSharingImage = true
                            coroutineScope.launch(Dispatchers.IO) {
                                try {
                                    val chooserTitle = if (strings.shareCardChooserTitle.contains("%s")) {
                                        String.format(strings.shareCardChooserTitle, title)
                                    } else {
                                        "$title ${strings.shareCardShareButton}"
                                    }
                                    IslamicCardImageGenerator.shareCardImage(
                                        context = context,
                                        title = title,
                                        arabicText = extractedArabic,
                                        turkishText = extractedBody,
                                        transliteration = translit,
                                        source = source,
                                        theme = selectedTheme.generatorTheme,
                                        appSignature = strings.shareCardAppSignature,
                                        storeLine = storeLine,
                                        sourcePrefix = strings.shareCardSourcePrefix,
                                        chooserTitle = chooserTitle
                                    )
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                } finally {
                                    withContext(Dispatchers.Main) {
                                        isSharingImage = false
                                        onDismiss()
                                    }
                                }
                            }
                        },
                        enabled = !isSharingImage,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                    ) {
                        if (isSharingImage) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.shareCardPreparing,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.shareCardShareButton,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Alt Butonlar: Kopyala ve Metin Olarak Paylaş
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText(title, fullShareText)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, strings.shareCardCopiedToast, Toast.LENGTH_SHORT).show()
                                onDismiss()
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.ContentCopy,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.shareCardCopyButton, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent().apply {
                                    action = Intent.ACTION_SEND
                                    putExtra(Intent.EXTRA_TEXT, fullShareText)
                                    putExtra(Intent.EXTRA_SUBJECT, title)
                                    type = "text/plain"
                                }
                                val chooserTitle = if (strings.shareCardChooserTitle.contains("%s")) {
                                    String.format(strings.shareCardChooserTitle, title)
                                } else {
                                    "$title ${strings.shareCardShareButton} (${strings.shareCardShareTextButton})"
                                }
                                val shareIntent = Intent.createChooser(sendIntent, chooserTitle)
                                context.startActivity(shareIntent)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.TextFields,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.shareCardShareTextButton, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}
