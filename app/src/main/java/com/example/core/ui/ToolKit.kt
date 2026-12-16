package com.example.core.ui

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

/** Header colours shared by every secondary screen, so they read as one family with Today and Remembrance. */
val HeaderBrush = Brush.linearGradient(listOf(Color(0xFF101A3A), Color(0xFF1C2A5C), Color(0xFF2A2F6B)))

/**
 * The frame of every tool screen: a deep-blue header with Back and the title, a scrolling body on the
 * light ground. The app carries no ads.
 */
@Composable
fun ToolScaffold(
    title: String,
    onBack: () -> Unit,
    subtitle: String? = null,
    header: (@Composable ColumnScope.() -> Unit)? = null,
    titleIcon: ImageVector? = null,
    content: LazyListScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(Sky.Ground)) {
        // Hero header: night gradient with rounded lower corners, a soft glow and a round glass Back button.
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .background(HeaderBrush)
        ) {
            Box(
                Modifier.align(Alignment.TopEnd).offset(x = 60.dp, y = (-50).dp).size(200.dp)
                    .background(Brush.radialGradient(listOf(Color(0x33FFD27A), Color.Transparent)), CircleShape)
            )
            Column(
                Modifier.fillMaxWidth().statusBarsPadding().padding(start = 16.dp, end = 20.dp, top = 8.dp, bottom = 22.dp)
            ) {
                Box(
                    Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.10f))
                        .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape).clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.tool_back), tint = Color.White, modifier = Modifier.size(20.dp))
                }
                Row(Modifier.padding(start = 4.dp, top = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        title, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif,
                        maxLines = 2, overflow = TextOverflow.Ellipsis, lineHeight = 34.sp,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (titleIcon != null) {
                        Spacer(Modifier.width(10.dp))
                        Icon(titleIcon, contentDescription = null, tint = Sky.Sun, modifier = Modifier.size(28.dp))
                    }
                }
                if (subtitle != null) {
                    Text(
                        subtitle, color = Color.White.copy(alpha = 0.65f), fontSize = 13.sp, lineHeight = 19.sp,
                        modifier = Modifier.padding(start = 4.dp, top = 6.dp)
                    )
                }
                if (header != null) {
                    Column(Modifier.padding(start = 4.dp, top = 14.dp)) { header() }
                }
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            state = rememberLazyListState(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
            content = content
        )
        Spacer(Modifier.navigationBarsPadding())
    }
}

/** A soft card: large radius, hairline border, no heavy shadow. */
@Composable
fun KitCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val m = modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
    val shape = RoundedCornerShape(24.dp)
    val border = BorderStroke(1.dp, Sky.Line.copy(alpha = 0.7f))
    if (onClick != null) {
        Surface(onClick = onClick, shape = shape, color = Sky.Card, border = border, modifier = m) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
        }
    } else {
        Surface(shape = shape, color = Sky.Card, border = border, modifier = m) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = content)
        }
    }
}

@Composable
fun SectionLabel(text: String) {
    Row(
        Modifier.padding(start = 22.dp, end = 24.dp, top = 20.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(width = 14.dp, height = 3.dp).background(Color(0xFFE8B04A), RoundedCornerShape(2.dp)))
        Spacer(Modifier.width(8.dp))
        Text(text.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp, color = Sky.Muted)
    }
}

@Composable
fun NoteText(text: String, modifier: Modifier = Modifier) {
    Text(text, fontSize = 13.sp, lineHeight = 19.sp, color = Sky.InkSoft, modifier = modifier.padding(horizontal = 24.dp, vertical = 8.dp))
}

@Composable
fun SearchField(value: String, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        singleLine = true,
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = Sky.Muted) },
        placeholder = { Text(stringResource(R.string.kit_search), maxLines = 1) },
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Sky.Card, unfocusedContainerColor = Sky.Card,
            focusedBorderColor = Sky.Ink.copy(alpha = 0.5f), unfocusedBorderColor = Sky.Line.copy(alpha = 0.7f)
        ),
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

/** A horizontally scrolling row of choices; long labels are cut with an ellipsis instead of overflowing. */
@Composable
fun ChoiceChips(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(labels) { i, label ->
            val on = i == selected
            Surface(
                onClick = { onSelect(i) },
                shape = RoundedCornerShape(50),
                color = if (on) Sky.Ink else Sky.Card,
                border = if (on) null else BorderStroke(1.dp, Sky.Line.copy(alpha = 0.7f))
            ) {
                Text(
                    label, fontSize = 13.sp, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, color = if (on) Sky.OnInk else Sky.Ink,
                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 240.dp).padding(horizontal = 16.dp, vertical = 9.dp)
                )
            }
        }
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(containerColor = Sky.Ink, contentColor = Sky.OnInk),
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp)
    ) {
        Text(text, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun NumberInput(label: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    OutlinedTextField(
        value = value,
        onValueChange = { v -> onChange(v.filter { it.isDigit() || it == '.' || it == ',' }.replace(',', '.')) },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Sky.Ink, unfocusedBorderColor = Sky.Line.copy(alpha = 0.8f)),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
fun EmptyState(text: String) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 32.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(64.dp).background(Brush.radialGradient(listOf(Color(0x40E8B04A), Color.Transparent)), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(Modifier.size(18.dp).background(Color(0xFFE8B04A).copy(alpha = 0.8f), CircleShape))
        }
        Spacer(Modifier.height(14.dp))
        Text(text, fontSize = 14.sp, color = Sky.Muted, lineHeight = 21.sp, textAlign = TextAlign.Center)
    }
}
