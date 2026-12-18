package com.synth.launcher

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Bg = Color(0xFF0B0912)
private val Panel = Color(0xFF171321)
private val Purple = Color(0xFF9B72F2)
private val Muted = Color(0xFFAAA3B9)
private val White = Color(0xFFF7F3FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(11, 9, 18)
        window.navigationBarColor = android.graphics.Color.rgb(11, 9, 18)
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            window.isNavigationBarContrastEnforced = false
            window.isStatusBarContrastEnforced = false
        }
        setContent { SynthApp() }
    }
}

@Composable
fun SynthApp() {
    var page by remember { mutableStateOf("Home") }
    var script by remember {
        mutableStateOf("-- Welcome to Synth\n-- Write and save your Luau snippets here.\n\nprint(\"Hello, Synth!\")")
    }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Purple,
        onBackground = White, onSurface = White
    )) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Bg,
            contentColor = White
        ) {
        Column(
            Modifier.fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(42.dp).background(
                        Brush.linearGradient(listOf(Purple, Color(0xFF5434A0))),
                        RoundedCornerShape(14.dp)
                    ),
                    contentAlignment = Alignment.Center
                ) { Text("S", fontSize = 24.sp, fontWeight = FontWeight.Black, color = White) }
                Spacer(Modifier.width(11.dp))
                Column {
                    Text("SYNTH", fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    Text("LAUNCHER  •  LUAU STUDIO", fontSize = 9.sp, color = Muted, letterSpacing = 1.sp)
                }
                Spacer(Modifier.weight(1f))
                Text("v0.1.0", color = Muted, fontSize = 11.sp)
            }
            Spacer(Modifier.height(22.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Home", "Editor", "Library", "Settings").forEach { item ->
                    val active = page == item
                    Box(
                        Modifier.weight(1f).background(
                            if (active) Purple.copy(alpha = .20f) else Panel,
                            RoundedCornerShape(12.dp)
                        ).border(1.dp, if (active) Purple.copy(alpha = .6f) else Color.Transparent,
                            RoundedCornerShape(12.dp))
                        .clickable { page = item }.padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(item, fontSize = 11.sp, color = if (active) White else Muted,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            when (page) {
                "Home" -> HomePage(onEditor = { page = "Editor" })
                "Editor" -> EditorPage(script, { script = it })
                "Library" -> LibraryPage()
                else -> SettingsPage()
            }
        }
        }
    }
}

@Composable
private fun HomePage(onEditor: () -> Unit) {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Box(
                Modifier.fillMaxWidth().background(
                    Brush.linearGradient(listOf(Color(0xFF30204D), Color(0xFF171321))),
                    RoundedCornerShape(22.dp)
                ).padding(20.dp)
            ) {
                Column {
                    Text("YOUR SPACE. YOUR SCRIPTS.", color = Purple, fontSize = 10.sp,
                        letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(9.dp))
                    Text("Welcome to Synth", fontSize = 25.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(7.dp))
                    Text("A lightweight game launcher and Luau workspace.",
                        color = Muted, fontSize = 13.sp)
                    Spacer(Modifier.height(17.dp))
                    Button(onClick = onEditor, colors = ButtonDefaults.buttonColors(
                        containerColor = Purple, contentColor = White
                    )) { Text("Open editor") }
                }
            }
        }
        item { SectionTitle("GAME LAUNCHER") }
        item {
            Surface(color = Panel, shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(17.dp)) {
                    Text("Roblox", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(5.dp))
                    Text("Open Roblox using the official app. Game launching will be added in a later update.",
                        color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                    Spacer(Modifier.height(12.dp))
                    Text("OFFICIAL APP LAUNCH • COMING SOON", color = Purple,
                        fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item { SectionTitle("QUICK TOOLS") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniTile("⌘", "Luau editor", Modifier.weight(1f), onEditor)
                MiniTile("▤", "Script library", Modifier.weight(1f), onEditor)
            }
        }
        item {
            Text("Note: Scripts are for local learning and sandbox testing. Synth does not inject code into Roblox or execute scripts inside Roblox games.",
                color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
        }
    }
}

@Composable
private fun EditorPage(script: String, onScriptChange: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Text("Luau Editor", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(5.dp))
        Text("Draft and manage your own scripts", color = Muted, fontSize = 12.sp)
        Spacer(Modifier.height(16.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("untitled.luau", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("LOCAL DRAFT", color = Muted, fontSize = 9.sp)
        }
        Spacer(Modifier.height(8.dp))
        BasicTextField(
            value = script,
            onValueChange = onScriptChange,
            modifier = Modifier.fillMaxWidth().weight(1f)
                .background(Color(0xFF100D18), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0xFF342947), RoundedCornerShape(14.dp))
                .padding(14.dp),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = Color(0xFFDCCBFF), fontSize = 13.sp, lineHeight = 21.sp
            )
        )
        Spacer(Modifier.height(12.dp))
        Text("Execution is not enabled in this first UI build. A safe local sandbox is planned.",
            color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun LibraryPage() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Script Library", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Your saved snippets will appear here.", color = Muted, fontSize = 12.sp)
        Surface(color = Panel, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("No saved scripts yet", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("Create a draft in the editor. Import and export options are coming next.",
                    color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SettingsPage() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        SettingRow("Appearance", "Dark purple theme")
        SettingRow("App version", "0.1.0 • Initial UI")
        SettingRow("About Synth", "Standalone launcher and Luau workspace")
    }
}

@Composable
private fun SectionTitle(value: String) {
    Text(value, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold,
        letterSpacing = 1.5.sp)
}

@Composable
private fun MiniTile(symbol: String, title: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier.clickable(onClick = onClick), color = Panel, shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(15.dp)) {
            Text(symbol, color = Purple, fontSize = 22.sp)
            Spacer(Modifier.height(8.dp))
            Text(title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SettingRow(title: String, subtitle: String) {
    Surface(color = Panel, shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Text(title, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
    }
}
