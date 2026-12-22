package com.coftalol.launcher.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coftalol.launcher.data.LauncherSettings

private val accentOptions = listOf(
    "Green" to "#55D878",
    "Blue" to "#66C7FF",
    "Violet" to "#C69BFF",
    "Amber" to "#FFB454",
)

@Composable
fun SettingsScreen(
    settings: LauncherSettings,
    onChange: (LauncherSettings) -> Unit,
    onReset: () -> Unit,
) {
    var showResetDialog by rememberSaveable { mutableStateOf(false) }
    ScreenColumn {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        SectionCard(title = "Home screen") {
            SettingToggle(
                title = "Show launcher news",
                description = "Display the offline news card on Home.",
                checked = settings.showNews,
                onCheckedChange = { onChange(settings.copy(showNews = it)) },
            )
            SettingToggle(
                title = "Show server favorites",
                description = "Display saved Bedrock addresses on Home.",
                checked = settings.showServerFavorites,
                onCheckedChange = { onChange(settings.copy(showServerFavorites = it)) },
            )
        }
        SectionCard(title = "Appearance") {
            Text("Theme", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Evergreen", "Obsidian", "Moss").forEach { theme ->
                    FilterChip(
                        selected = settings.theme == theme,
                        onClick = { onChange(settings.copy(theme = theme)) },
                        label = { Text(theme) },
                    )
                }
            }
            Text("Accent color", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                accentOptions.forEach { (label, hex) ->
                    FilterChip(
                        selected = settings.accent == hex,
                        onClick = { onChange(settings.copy(accent = hex)) },
                        label = { Text(label) },
                    )
                }
            }
        }
        SectionCard(title = "PvP HUD preferences", eyebrow = "PREVIEW ONLY") {
            Text(
                "These preferences are saved locally. Android does not let this launcher read Minecraft's live game state or draw an in-game HUD without separate integrations and permissions.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            HudPreview(settings)
            SettingToggle(
                "Custom crosshair",
                "Shown in the preview below only.",
                settings.crosshair,
                { onChange(settings.copy(crosshair = it)) },
            )
            Text("Crosshair shape", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Cross", "Dot", "Circle").forEach { shape ->
                    FilterChip(
                        selected = settings.crosshairShape == shape,
                        onClick = { onChange(settings.copy(crosshairShape = shape)) },
                        label = { Text(shape) },
                    )
                }
            }
            SettingToggle(
                "Attack indicator",
                "Preference only; not connected to game combat state.",
                settings.attackIndicator,
                { onChange(settings.copy(attackIndicator = it)) },
            )
            SettingToggle(
                "FPS counter",
                "No live Minecraft frame data is available.",
                settings.fpsCounter,
                { onChange(settings.copy(fpsCounter = it)) },
            )
            SettingToggle(
                "CPS counter",
                "No Minecraft input events are monitored.",
                settings.cpsCounter,
                { onChange(settings.copy(cpsCounter = it)) },
            )
            SettingToggle(
                "Keystrokes",
                "Not available from the launcher while the game is active.",
                settings.keystrokes,
                { onChange(settings.copy(keystrokes = it)) },
            )
            SettingToggle(
                "Coordinates",
                "Minecraft does not expose live coordinates to this app.",
                settings.coordinates,
                { onChange(settings.copy(coordinates = it)) },
            )
            SettingSlider(
                label = "Crosshair size",
                value = settings.crosshairSize,
                valueRange = 0.5f..2f,
                onValueChange = { onChange(settings.copy(crosshairSize = it)) },
                displayValue = "${(settings.crosshairSize * 100).toInt()}%",
            )
            SettingSlider(
                label = "Crosshair opacity",
                value = settings.crosshairOpacity,
                valueRange = 0.2f..1f,
                onValueChange = { onChange(settings.copy(crosshairOpacity = it)) },
                displayValue = "${(settings.crosshairOpacity * 100).toInt()}%",
            )
            SettingSlider(
                label = "HUD preview scale",
                value = settings.hudScale,
                valueRange = 0.6f..1.6f,
                onValueChange = { onChange(settings.copy(hudScale = it)) },
                displayValue = "${(settings.hudScale * 100).toInt()}%",
            )
            SettingSlider(
                label = "Preview horizontal position",
                value = settings.hudX,
                valueRange = 0.1f..0.9f,
                onValueChange = { onChange(settings.copy(hudX = it)) },
                displayValue = "${(settings.hudX * 100).toInt()}%",
            )
            SettingSlider(
                label = "Preview vertical position",
                value = settings.hudY,
                valueRange = 0.1f..0.9f,
                onValueChange = { onChange(settings.copy(hudY = it)) },
                displayValue = "${(settings.hudY * 100).toInt()}%",
            )
        }
        TextButton(onClick = { showResetDialog = true }) {
            Text("Reset to defaults")
        }
    }
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset settings?") },
            text = { Text("This restores the default theme, HUD preferences, and saved server list.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    onReset()
                }) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun HudPreview(settings: LauncherSettings) {
    val accent = accentOptions.firstOrNull { it.second == settings.accent }
        ?.second
        ?.let { Color(android.graphics.Color.parseColor(it)) }
        ?: MaterialTheme.colorScheme.primary
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.background),
    ) {
        if (!settings.crosshair) return@Canvas
        val center = Offset(size.width * settings.hudX, size.height * settings.hudY)
        val arm = 8.dp.toPx() * settings.crosshairSize * settings.hudScale
        val gap = 3.dp.toPx() * settings.crosshairSize
        val stroke = 2.dp.toPx() * settings.crosshairSize
        val color = accent.copy(alpha = settings.crosshairOpacity)
        when (settings.crosshairShape) {
            "Dot" -> drawCircle(color, radius = stroke * 1.5f, center = center)
            "Circle" -> drawCircle(
                color,
                radius = arm,
                center = center,
                style = Stroke(width = stroke),
            )
            else -> {
                drawLine(color, Offset(center.x - gap - arm, center.y), Offset(center.x - gap, center.y), stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(center.x + gap, center.y), Offset(center.x + gap + arm, center.y), stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(center.x, center.y - gap - arm), Offset(center.x, center.y - gap), stroke, cap = StrokeCap.Round)
                drawLine(color, Offset(center.x, center.y + gap), Offset(center.x, center.y + gap + arm), stroke, cap = StrokeCap.Round)
            }
        }
    }
}

@Composable
private fun SettingToggle(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, color = MaterialTheme.colorScheme.onSurface)
            Text(
                description,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingSlider(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    displayValue: String,
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, color = MaterialTheme.colorScheme.onSurface)
            Text(displayValue, color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
        }
        Slider(value = value, onValueChange = onValueChange, valueRange = valueRange)
    }
}
