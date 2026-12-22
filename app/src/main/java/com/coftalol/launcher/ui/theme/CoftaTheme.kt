package com.coftalol.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Accents = mapOf(
    "#55D878" to Color(0xFF55D878),
    "#66C7FF" to Color(0xFF66C7FF),
    "#C69BFF" to Color(0xFFC69BFF),
    "#FFB454" to Color(0xFFFFB454),
)

@Composable
fun CoftaTheme(
    themeName: String = "Evergreen",
    accentHex: String = "#55D878",
    content: @Composable () -> Unit,
) {
    val background = when (themeName) {
        "Obsidian" -> Color(0xFF08090B)
        "Moss" -> Color(0xFF10140F)
        else -> Color(0xFF0B100D)
    }
    val accent = Accents[accentHex] ?: Accents.getValue("#55D878")
    val scheme = darkColorScheme(
        primary = accent,
        onPrimary = Color(0xFF07100A),
        secondary = accent,
        background = background,
        surface = if (themeName == "Obsidian") Color(0xFF141619) else Color(0xFF151B17),
        surfaceVariant = Color(0xFF202722),
        onBackground = Color(0xFFE7EEE9),
        onSurface = Color(0xFFE7EEE9),
        onSurfaceVariant = Color(0xFFB2BDB5),
        outline = Color(0xFF39443D),
    )
    MaterialTheme(colorScheme = scheme, content = content)
}
