package com.coftalol.launcher.data

import android.content.Context

data class LauncherSettings(
    val theme: String = "Evergreen",
    val accent: String = "#55D878",
    val showNews: Boolean = true,
    val showServerFavorites: Boolean = true,
    val crosshair: Boolean = true,
    val crosshairShape: String = "Cross",
    val attackIndicator: Boolean = true,
    val fpsCounter: Boolean = false,
    val cpsCounter: Boolean = false,
    val keystrokes: Boolean = false,
    val coordinates: Boolean = false,
    val crosshairSize: Float = 1f,
    val crosshairOpacity: Float = 1f,
    val hudScale: Float = 1f,
    val hudX: Float = 0.5f,
    val hudY: Float = 0.5f,
    val serverFavorites: List<String> = emptyList(),
)

object LauncherSettingsStore {
    private const val PREFS = "cofta_launcher"

    fun load(context: Context): LauncherSettings {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return LauncherSettings(
            theme = prefs.getString("theme", "Evergreen") ?: "Evergreen",
            accent = prefs.getString("accent", "#55D878") ?: "#55D878",
            showNews = prefs.getBoolean("show_news", true),
            showServerFavorites = prefs.getBoolean("show_servers", true),
            crosshair = prefs.getBoolean("crosshair", true),
            crosshairShape = prefs.getString("crosshair_shape", "Cross") ?: "Cross",
            attackIndicator = prefs.getBoolean("attack_indicator", true),
            fpsCounter = prefs.getBoolean("fps_counter", false),
            cpsCounter = prefs.getBoolean("cps_counter", false),
            keystrokes = prefs.getBoolean("keystrokes", false),
            coordinates = prefs.getBoolean("coordinates", false),
            crosshairSize = prefs.getFloat("crosshair_size", 1f).coerceIn(0.5f, 2f),
            crosshairOpacity = prefs.getFloat("crosshair_opacity", 1f).coerceIn(0.2f, 1f),
            hudScale = prefs.getFloat("hud_scale", 1f).coerceIn(0.6f, 1.6f),
            hudX = prefs.getFloat("hud_x", 0.5f).coerceIn(0.1f, 0.9f),
            hudY = prefs.getFloat("hud_y", 0.5f).coerceIn(0.1f, 0.9f),
            serverFavorites = prefs.getString("server_favorites", "")
                .orEmpty()
                .split('\n')
                .filter(String::isNotBlank),
        )
    }

    fun save(context: Context, settings: LauncherSettings) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("theme", settings.theme)
            .putString("accent", settings.accent)
            .putBoolean("show_news", settings.showNews)
            .putBoolean("show_servers", settings.showServerFavorites)
            .putBoolean("crosshair", settings.crosshair)
            .putString("crosshair_shape", settings.crosshairShape)
            .putBoolean("attack_indicator", settings.attackIndicator)
            .putBoolean("fps_counter", settings.fpsCounter)
            .putBoolean("cps_counter", settings.cpsCounter)
            .putBoolean("keystrokes", settings.keystrokes)
            .putBoolean("coordinates", settings.coordinates)
            .putFloat("crosshair_size", settings.crosshairSize)
            .putFloat("crosshair_opacity", settings.crosshairOpacity)
            .putFloat("hud_scale", settings.hudScale)
            .putFloat("hud_x", settings.hudX)
            .putFloat("hud_y", settings.hudY)
            .putString("server_favorites", settings.serverFavorites.joinToString("\n"))
            .apply()
    }

    fun reset(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .clear()
            .apply()
    }
}
