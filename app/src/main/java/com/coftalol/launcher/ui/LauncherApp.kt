package com.coftalol.launcher.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.PackageInfo
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.coftalol.launcher.data.LauncherSettings
import com.coftalol.launcher.data.LauncherSettingsStore
import com.coftalol.launcher.ui.theme.CoftaTheme

private const val MINECRAFT_PACKAGE = "com.mojang.minecraftpe"

private enum class LauncherTab(val label: String) {
    Home("Home"),
    Versions("Versions"),
    Mods("Mods"),
    Settings("Settings"),
    Account("Account"),
    About("About"),
}

@Composable
fun LauncherApp() {
    val context = LocalContext.current
    var settings by remember { mutableStateOf(LauncherSettingsStore.load(context)) }
    var selectedTab by rememberSaveable { mutableStateOf(LauncherTab.Home.name) }
    val currentTab = LauncherTab.valueOf(selectedTab)

    LaunchedEffect(settings) {
        LauncherSettingsStore.save(context, settings)
    }

    CoftaTheme(themeName = settings.theme, accentHex = settings.accent) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Header()
                ScrollableTabRow(
                    selectedTabIndex = LauncherTab.entries.indexOf(currentTab),
                    edgePadding = 12.dp,
                    containerColor = MaterialTheme.colorScheme.background,
                    contentColor = MaterialTheme.colorScheme.primary,
                ) {
                    LauncherTab.entries.forEach { tab ->
                        Tab(
                            selected = currentTab == tab,
                            onClick = { selectedTab = tab.name },
                            text = { Text(tab.label) },
                        )
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    AnimatedContent(targetState = currentTab, label = "tab-navigation") { tab ->
                        when (tab) {
                            LauncherTab.Home -> HomeScreen(
                                context = context,
                                settings = settings,
                                onLaunch = { launchMinecraft(context) },
                                onAddFavorite = { host, port ->
                                    val favorite = "$host|$port"
                                    if (favorite !in settings.serverFavorites) {
                                        settings = settings.copy(
                                            serverFavorites = settings.serverFavorites + favorite,
                                        )
                                    }
                                },
                                onRemoveFavorite = { favorite ->
                                    settings = settings.copy(
                                        serverFavorites = settings.serverFavorites - favorite,
                                    )
                                },
                            )
                            LauncherTab.Versions -> VersionsScreen(
                                context = context,
                                onLaunch = { launchMinecraft(context) },
                            )
                            LauncherTab.Mods -> ModsScreen()
                            LauncherTab.Settings -> SettingsScreen(
                                settings = settings,
                                onChange = { settings = it },
                                onReset = {
                                    LauncherSettingsStore.reset(context)
                                    settings = LauncherSettings()
                                },
                            )
                            LauncherTab.Account -> AccountScreen()
                            LauncherTab.About -> AboutScreen()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = "COFTA",
                color = MaterialTheme.colorScheme.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 3.sp,
            )
            Text(
                text = "LAUNCHER",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
            )
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = CircleShape,
        ) {
            Text(
                text = "BEDROCK",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
        }
    }
}

@Composable
private fun HomeScreen(
    context: Context,
    settings: LauncherSettings,
    onLaunch: () -> Unit,
    onAddFavorite: (String, String) -> Unit,
    onRemoveFavorite: (String) -> Unit,
) {
    val minecraftInfo = remember { installedMinecraft(context) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.extraLarge,
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Text(
                    text = "YOUR NEXT WORLD STARTS HERE",
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Ready to play?",
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = minecraftInfo?.let { "Minecraft Bedrock ${it.versionName ?: ""} detected" }
                        ?: "Minecraft for Android was not detected",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = onLaunch,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Text(
                        text = if (minecraftInfo == null) "CHECK MINECRAFT INSTALL" else "PLAY MINECRAFT",
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                    )
                }
                Text(
                    text = "Opens the installed Minecraft app. This launcher does not install or modify the game.",
                    modifier = Modifier.padding(top = 10.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                )
            }
        }

        if (settings.showNews) {
            SectionCard(title = "Launcher news", eyebrow = "OFFLINE") {
                Text(
                    text = "Cofta Launcher is ready for local setup. No online news feed is configured, so this section works offline.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp,
                )
            }
        }

        if (settings.showServerFavorites) {
            ServerFavoritesCard(
                favorites = settings.serverFavorites,
                onAddFavorite = onAddFavorite,
                onRemoveFavorite = onRemoveFavorite,
            )
        }
    }
}

@Composable
private fun VersionsScreen(context: Context, onLaunch: () -> Unit) {
    val minecraftInfo = remember { installedMinecraft(context) }
    ScreenColumn {
        Text("Versions", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(
            "Bedrock for Android only. The launcher reports the installed app; it does not download, downgrade, or manage game versions.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        SectionCard(title = "Installed game") {
            InfoRow("Product", "Minecraft Bedrock for Android")
            InfoRow("Package", MINECRAFT_PACKAGE)
            InfoRow("Status", if (minecraftInfo == null) "Not detected" else "Installed")
            InfoRow("Version", minecraftInfo?.versionName ?: "Unavailable")
            if (minecraftInfo != null) {
                OutlinedButton(onClick = onLaunch, modifier = Modifier.fillMaxWidth()) {
                    Text("Open Minecraft")
                }
            }
        }
        SectionCard(title = "Compatibility") {
            InfoRow("Android", "Android 11+ required")
            InfoRow("Game integration", "Launches the installed Android package")
            InfoRow("Java Edition", "Not supported")
            InfoRow("Xbox authentication", "Not implemented")
        }
        SectionCard(title = "Xbox server information") {
            Text(
                "Save server addresses on Home for reference. Bedrock does not expose a supported general-purpose launcher intent for joining arbitrary servers, so joining still happens inside Minecraft.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ModsScreen() {
    ScreenColumn {
        Text("Mods & add-ons", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        SectionCard(title = "Not managed by this launcher", eyebrow = "BEDROCK") {
            Text(
                "Minecraft Bedrock add-ons are not installed or changed by Cofta Launcher. Android app sandboxing prevents this app from safely editing Minecraft's private game data.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "Use Minecraft's supported import flow for .mcpack or .mcworld files. No mod has been downloaded or applied here.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun AccountScreen() {
    ScreenColumn {
        Text("Account", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        SectionCard(title = "Microsoft account", eyebrow = "NOT CONNECTED") {
            Text(
                "Microsoft sign-in is not configured in this build. No sign-in is simulated and no credentials or tokens are requested or stored.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(10.dp))
            Text(
                "A production integration requires a registered Microsoft public-client application, the supported OAuth authorization-code flow with PKCE, and Xbox/Minecraft service-token exchange. This app does not yet include those services.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        SectionCard(title = "Profile") {
            InfoRow("Gamertag", "Unavailable")
            InfoRow("Xbox profile", "Unavailable")
        }
    }
}

@Composable
private fun AboutScreen() {
    ScreenColumn {
        Text("About", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        SectionCard(title = "Cofta Launcher") {
            InfoRow("Version", "1.0.0")
            InfoRow("Platform", "Android 11 and newer")
            InfoRow("Game target", "Minecraft Bedrock for Android")
            InfoRow("Edition", "Unofficial companion launcher")
        }
        SectionCard(title = "What works") {
            Text(
                "Launches the installed Minecraft app, detects its package version, saves launcher preferences offline, and manages server-address favorites.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        SectionCard(title = "Credits") {
            Text(
                "Built with Kotlin, Jetpack Compose, and the Android SDK.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        SectionCard(title = "Not implemented") {
            Text(
                "Microsoft/Xbox sign-in, game-version downloads, add-on installation, in-game HUD overlays/counters, and a live news feed require additional integrations and are not claimed as supported.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            "Minecraft is a trademark of Mojang Studios. Cofta Launcher is an unofficial third-party application.",
            modifier = Modifier.padding(horizontal = 4.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 12.sp,
        )
    }
}

@Suppress("DEPRECATION")
private fun installedMinecraft(context: Context): PackageInfo? {
    return try {
        context.packageManager.getPackageInfo(MINECRAFT_PACKAGE, 0)
    } catch (_: PackageManager.NameNotFoundException) {
        null
    }
}

private fun launchMinecraft(context: Context) {
    val intent = context.packageManager.getLaunchIntentForPackage(MINECRAFT_PACKAGE)
    if (intent == null) {
        Toast.makeText(context, "Minecraft for Android is not installed.", Toast.LENGTH_LONG).show()
        return
    }
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "Could not open Minecraft on this device.", Toast.LENGTH_LONG).show()
    }
}
