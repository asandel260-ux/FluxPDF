package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GlassCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        content = content,
    )
}

@Composable
fun SettingLine(label: String, onClick: () -> Unit, end: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).heightIn(min = 50.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurface, fontSize = 14.sp)
        end()
    }
}

@Composable
fun <T> ChoiceLine(label: String, value: String, current: T, entries: List<T>, name: (T) -> String, pick: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        SettingLine(label, { open = true }) {
            Text("$value  ›", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
        }
        if (open) {
            androidx.compose.ui.window.Dialog(onDismissRequest = { open = false }) {
                Column(Modifier.clip(RoundedCornerShape(30.dp)).background(Panel).padding(18.dp)) {
                    Text(label, color = androidx.compose.ui.graphics.Color.White, fontSize = 18.sp)
                    entries.forEach { entry ->
                        val choose = { open = false; pick(entry) }
                        Row(Modifier.fillMaxWidth().clickable(onClick = choose), verticalAlignment = Alignment.CenterVertically) {
                            RadioButton(entry == current, choose, colors = RadioButtonDefaults.colors(
                                selectedColor = Pink, unselectedColor = androidx.compose.ui.graphics.Color.LightGray))
                            Text(name(entry), color = androidx.compose.ui.graphics.Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ToggleLine(label: String, on: Boolean, set: (Boolean) -> Unit) {
    SettingLine(label, { set(!on) }) { Switch(on, set, Modifier.scale(.8f)) }
}
