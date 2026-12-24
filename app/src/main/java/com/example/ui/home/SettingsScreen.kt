package com.example.ui.home

import androidx.compose.ui.draw.clip
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppThemeMode
import com.example.data.ReaderPreferences
import com.example.data.ReadingColorMode
import com.example.data.ScrollMode
import com.example.engine.HardwareTierPreference

@Composable
fun SettingsScreen(
    preferences: ReaderPreferences,
    diskCacheKb: Long,
    onSetAppThemeMode: (AppThemeMode) -> Unit,
    onSetReadingColorMode: (ReadingColorMode) -> Unit,
    onSetScrollMode: (ScrollMode) -> Unit,
    onSetAutoCrop: (Boolean) -> Unit,
    onSetKeepScreenOn: (Boolean) -> Unit,
    onSetShowTelemetryHud: (Boolean) -> Unit,
    onSetVolumeKeyNav: (Boolean) -> Unit,
    onSetReflowFontScale: (Float) -> Unit,
    onSetHardwareTierOverride: (HardwareTierPreference) -> Unit,
    onClearCaches: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item { HighlightTitle("Settings") }
        item { Text("Appearance", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        item {
            GlassCard {
                ChoiceLine("Theme", preferences.appThemeMode.label, preferences.appThemeMode, AppThemeMode.entries, { it.label }, onSetAppThemeMode)
                ChoiceLine("Page colour", preferences.readingColorMode.shortLabel, preferences.readingColorMode, ReadingColorMode.entries, { it.label }, onSetReadingColorMode)
            }
        }
        item { Text("Reading", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        item {
            GlassCard {
                ToggleLine("Trim margins", preferences.autoCropMargins, onSetAutoCrop)
                ToggleLine("Keep screen awake", preferences.keepScreenOn, onSetKeepScreenOn)
                ToggleLine("Volume keys turn pages", preferences.volumeKeyNavigation, onSetVolumeKeyNav)
                ChoiceLine("Layout", preferences.scrollMode.label, preferences.scrollMode, ScrollMode.entries, { it.label }, onSetScrollMode)
                SettingLine("Text view size", {}) { Text("${(preferences.reflowFontScale * 100).toInt()}%") }
                SlimSlider(preferences.reflowFontScale, onSetReflowFontScale, 0.85f..1.80f)
            }
        }
        item { Text("Performance and storage", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        item {
            GlassCard {
                ToggleLine("Performance readout", preferences.showTelemetryHud, onSetShowTelemetryHud)
                ChoiceLine("Memory use", preferences.hardwareTierOverride.label.substringBefore(" ("), preferences.hardwareTierOverride, HardwareTierPreference.entries, { it.label }, onSetHardwareTierOverride)
                SettingLine("Clear cache", onClearCaches) { Text("$diskCacheKb KB  ›", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(
            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh).padding(16.dp),
        ) { content() }
    }
}

@Composable
private fun ToggleSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.width(12.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
