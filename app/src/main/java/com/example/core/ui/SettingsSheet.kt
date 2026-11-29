package com.example.core.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

/** One choice in a [ChoiceSheet]. */
class SheetOption(
    val title: String,
    val detail: String? = null,
    val icon: ImageVector? = null,
    val titleScale: Float = 1f
)

private val SheetGold = Color(0xFFE8B04A)

/**
 * A settings choice that slides up from the bottom: a title, a line on what the setting does, and
 * each option as a card with what it means. Picking one saves it and closes the sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChoiceSheet(
    title: String,
    subtitle: String?,
    options: List<SheetOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = state,
        containerColor = Sky.Ground,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = {
            Box(Modifier.padding(top = 12.dp, bottom = 6.dp).size(width = 40.dp, height = 4.dp).background(Sky.Line, RoundedCornerShape(50)))
        }
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp).navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(title, fontSize = 24.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif, color = Sky.Ink)
            if (subtitle != null) Text(subtitle, fontSize = 14.sp, lineHeight = 20.sp, color = Sky.InkSoft)
            Spacer(Modifier.height(4.dp))
            options.forEachIndexed { i, o ->
                val on = i == selectedIndex
                Surface(
                    onClick = {
                        onSelect(i)
                        scope.launch { state.hide() }.invokeOnCompletion { onDismiss() }
                    },
                    shape = RoundedCornerShape(20.dp),
                    color = if (on) SheetGold.copy(alpha = 0.12f) else Sky.Card,
                    border = BorderStroke(if (on) 1.5.dp else 1.dp, if (on) SheetGold else Sky.Line.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (o.icon != null) {
                            Box(
                                Modifier.size(42.dp).background((if (on) SheetGold else Sky.InkSoft).copy(alpha = 0.14f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(o.icon, contentDescription = null, tint = if (on) SheetGold else Sky.InkSoft, modifier = Modifier.size(22.dp))
                            }
                            Spacer(Modifier.width(14.dp))
                        }
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(o.title, fontSize = (16f * o.titleScale).sp, fontWeight = FontWeight.SemiBold, color = Sky.Ink)
                            if (o.detail != null) Text(o.detail, fontSize = 13.sp, lineHeight = 19.sp, color = Sky.InkSoft)
                        }
                        Spacer(Modifier.width(12.dp))
                        Box(
                            Modifier.size(24.dp).then(
                                if (on) Modifier.background(SheetGold, CircleShape) else Modifier.border(1.5.dp, Sky.Muted, CircleShape)
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (on) Icon(Icons.Filled.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
