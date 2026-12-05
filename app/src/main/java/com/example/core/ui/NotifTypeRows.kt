package com.example.core.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.notify.NotifType
import com.example.core.notify.ReminderScheduler

/**
 * One switch per kind of notification. Turning a kind off silences its reminders; everything stays
 * listed on the Today screen. The list is folded by default so Settings stays short.
 */
@Composable
fun NotifTypeRows() {
    val context = LocalContext.current
    var open by rememberSaveable { mutableStateOf(false) }
    val state = remember { mutableStateMapOf<NotifType, Boolean>().apply { NotifType.values().forEach { put(it, NotifType.enabled(context, it)) } } }
    Column {
        Row(
            Modifier.fillMaxWidth().clickable { open = !open }.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.nt_title), fontSize = 15.sp, color = Sky.Ink)
                Text(
                    stringResource(R.string.nt_on_count, state.values.count { it }, state.size),
                    fontSize = 13.sp, color = Sky.Muted
                )
            }
            Icon(
                if (open) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = null, tint = Sky.Muted
            )
        }
        if (open) {
            Text(
                stringResource(R.string.nt_subtitle), fontSize = 13.sp, lineHeight = 18.sp, color = Sky.Muted,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 6.dp)
            )
            NotifType.values().forEach { type ->
                HorizontalDivider(color = Sky.Line, modifier = Modifier.padding(start = 16.dp))
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(type.title), fontSize = 14.sp, color = Sky.Ink, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    Switch(
                        checked = state[type] == true,
                        onCheckedChange = { on ->
                            state[type] = on
                            NotifType.setEnabled(context, type, on)
                            ReminderScheduler.rescheduleAll(context)
                        },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Sky.Ink,
                            checkedThumbColor = Sky.OnInk,
                            uncheckedTrackColor = Sky.Line,
                            uncheckedThumbColor = Sky.Muted,
                            uncheckedBorderColor = Sky.Muted
                        )
                    )
                }
            }
        }
    }
}
