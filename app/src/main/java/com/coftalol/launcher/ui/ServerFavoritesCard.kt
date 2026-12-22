package com.coftalol.launcher.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.weight
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun ServerFavoritesCard(
    favorites: List<String>,
    onAddFavorite: (String, String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
) {
    var host by rememberSaveable { mutableStateOf("") }
    var port by rememberSaveable { mutableStateOf("19132") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    SectionCard(title = "Server favorites", eyebrow = "BEDROCK • OFFLINE") {
        Text(
            "Save addresses for quick reference. Joining a server still happens in Minecraft.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = host,
            onValueChange = { host = it; error = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Server address") },
            singleLine = true,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = port,
                onValueChange = { value ->
                    if (value.all(Char::isDigit)) {
                        port = value
                        error = null
                    }
                },
                modifier = Modifier.weight(1f),
                label = { Text("Port") },
                singleLine = true,
            )
            OutlinedButton(
                onClick = {
                    val normalizedHost = host.trim()
                    val parsedPort = port.toIntOrNull()
                    when {
                        normalizedHost.isEmpty() ||
                            normalizedHost.length > 253 ||
                            !normalizedHost.matches(Regex("[A-Za-z0-9._:-]+")) ->
                            error = "Enter a valid server address."
                        parsedPort == null || parsedPort !in 1..65535 ->
                            error = "Enter a port between 1 and 65535."
                        else -> {
                            onAddFavorite(normalizedHost, parsedPort.toString())
                            host = ""
                            port = "19132"
                            error = null
                        }
                    }
                },
                modifier = Modifier.height(56.dp),
            ) {
                Text("Add")
            }
        }
        if (error != null) {
            Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
        }
        if (favorites.isEmpty()) {
            Text(
                "No saved servers yet.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                favorites.forEach { favorite ->
                    val address = favorite.substringBeforeLast('|', favorite)
                    val savedPort = favorite.substringAfterLast('|', "")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(address, fontWeight = FontWeight.Medium)
                            Text(
                                "Port $savedPort",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                        TextButton(onClick = { onRemoveFavorite(favorite) }) {
                            Text("Remove")
                        }
                    }
                }
            }
        }
    }
}
