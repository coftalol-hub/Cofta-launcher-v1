package com.coftalol.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF20C878)
private val Background = Color(0xFF101512)
private val Panel = Color(0xFF1A241E)
private val Muted = Color(0xFF9BA99F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CoftaApp() }
    }
}

@Composable
fun CoftaApp() {
    var tab by remember { mutableStateOf("Home") }
    var crosshair by remember { mutableStateOf(true) }
    var attackIndicator by remember { mutableStateOf(true) }
    var cpsCounter by remember { mutableStateOf(false) }
    var selectedVersion by remember { mutableStateOf("Bedrock 1.21+") }

    MaterialTheme(colorScheme = darkColorScheme(
        primary = Forest, background = Background, surface = Panel,
        onPrimary = Color.Black, onBackground = Color.White, onSurface = Color.White
    )) {
        Scaffold(containerColor = Background, bottomBar = {
            NavigationBar(containerColor = Panel) {
                listOf("Home", "Features", "Settings").forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = {
                            Icon(
                                when (item) {
                                    "Home" -> Icons.Default.Home
                                    "Features" -> Icons.Default.Tune
                                    else -> Icons.Default.Settings
                                }, contentDescription = item
                            )
                        },
                        label = { Text(item) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Forest, selectedTextColor = Forest,
                            indicatorColor = Color(0xFF263B2E),
                            unselectedIconColor = Muted, unselectedTextColor = Muted
                        )
                    )
                }
            }
        }) { padding ->
            Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(42.dp).background(Forest, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.SportsEsports, null, tint = Color.Black)
                    }
                    Spacer(Modifier.width(11.dp))
                    Column(Modifier.weight(1f)) {
                        Text("COFTA", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color.White)
                        Text("LAUNCHER • MOBILE EDITION", fontSize = 10.sp, color = Muted, letterSpacing = 1.2.sp)
                    }
                    Surface(color = Color(0xFF20382A), shape = RoundedCornerShape(50)) {
                        Text("BETA", color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp))
                    }
                }

                when (tab) {
                    "Home" -> {
                        Box(Modifier.fillMaxWidth().height(180.dp)
                            .background(Color(0xFF20372A), RoundedCornerShape(20.dp))
                            .border(1.dp, Color(0xFF31563F), RoundedCornerShape(20.dp))
                            .padding(18.dp)) {
                            Column(Modifier.align(Alignment.CenterStart)) {
                                Text("READY TO PLAY?", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                Text("Your Minecraft
setup, your way.", fontSize = 25.sp,
                                    fontWeight = FontWeight.ExtraBold, lineHeight = 29.sp)
                                Spacer(Modifier.height(12.dp))
                                Text("Customize your mobile PvP experience.", color = Muted, fontSize = 12.sp)
                            }
                            Icon(Icons.Default.SportsEsports, null,
                                Modifier.align(Alignment.CenterEnd).size(74.dp), tint = Color(0xFF477A57))
                        }
                        SectionTitle("GAME PROFILE")
                        Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(16.dp)).padding(15.dp)) {
                            Text("Minecraft edition", color = Muted, fontSize = 12.sp)
                            Spacer(Modifier.height(7.dp))
                            var expanded by remember { mutableStateOf(false) }
                            Box {
                                Row(Modifier.fillMaxWidth().clickable { expanded = true }
                                    .background(Color(0xFF26332B), RoundedCornerShape(10.dp)).padding(13.dp),
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text(selectedVersion, Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                                    Icon(Icons.Default.ExpandMore, null, tint = Forest)
                                }
                                DropdownMenu(expanded, { expanded = false }) {
                                    listOf("Bedrock 1.21+", "Bedrock (latest)", "Java (coming soon)").forEach {
                                        DropdownMenuItem(text = { Text(it) }, onClick = {
                                            selectedVersion = it; expanded = false
                                        })
                                    }
                                }
                            }
                            Spacer(Modifier.height(13.dp))
                            Button(onClick = { tab = "Features" }, modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = Forest),
                                shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Default.Tune, null, tint = Color.Black)
                                Spacer(Modifier.width(8.dp))
                                Text("CUSTOMIZE FEATURES", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text("Quick note: this is the starter app shell. It does not install, launch, or modify Minecraft yet.",
                            color = Muted, fontSize = 11.sp)
                    }
                    "Features" -> {
                        SectionTitle("CLIENT-SIDE FEATURES")
                        Text("Toggle the overlays you want in your setup.", color = Muted, fontSize = 13.sp)
                        FeatureToggle("Custom crosshair", "Preview and configure your aim reticle.", crosshair) { crosshair = it }
                        FeatureToggle("Attack indicator", "Show an attack cooldown indicator.", attackIndicator) { attackIndicator = it }
                        FeatureToggle("CPS counter", "Display clicks per second in your HUD.", cpsCounter) { cpsCounter = it }
                        SectionTitle("COMING NEXT")
                        InfoTile("HUD editor", "Move and resize overlay elements.")
                        InfoTile("Crosshair editor", "Color, size, gap and thickness controls.")
                        InfoTile("Profiles", "Save different PvP layouts.")
                    }
                    else -> {
                        SectionTitle("APP SETTINGS")
                        InfoTile("Appearance", "Cofta green theme is enabled.")
                        InfoTile("Build", "Version 1.0 • Android starter project")
                        InfoTile("Account", "Microsoft sign-in is not connected in this prototype.")
                        InfoTile("About", "Made for the Cofta community.")
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(title, color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
}

@Composable
fun FeatureToggle(title: String, subtitle: String, enabled: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(3.dp))
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        Switch(checked = enabled, onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = Forest))
    }
}

@Composable
fun InfoTile(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(14.dp)).padding(15.dp)) {
        Text(title, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(3.dp))
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}
