package com.synth.launcher

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Bg = Color(0xFF0B0912)
private val Panel = Color(0xFF171321)
private val Purple = Color(0xFF9B72F2)
private val Muted = Color(0xFFAAA3B9)
private val White = Color(0xFFF7F3FF)
private val Green = Color(0xFF8BD5A8)
private val Orange = Color(0xFFFFC078)

data class ScriptDoc(val id: String, val name: String, val code: String)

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

private fun loadScripts(context: android.content.Context): List<ScriptDoc> {
    val raw = context.getSharedPreferences("synth_scripts", 0).getString("documents", null)
        ?: return listOf(ScriptDoc("welcome", "welcome.luau", "-- Welcome to Synth 0.2.0\n-- Your scripts are saved locally.\n\nlocal message = \"Hello, Synth!\"\nprint(message)"))
    return try {
        val array = JSONArray(raw)
        (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            ScriptDoc(item.getString("id"), item.getString("name"), item.getString("code"))
        }.ifEmpty { listOf(ScriptDoc("welcome", "welcome.luau", "-- Start writing Luau here.\n")) }
    } catch (_: Exception) {
        listOf(ScriptDoc("welcome", "welcome.luau", "-- Start writing Luau here.\n"))
    }
}

private fun saveScripts(context: android.content.Context, docs: List<ScriptDoc>) {
    val array = JSONArray()
    docs.forEach { doc ->
        array.put(JSONObject().put("id", doc.id).put("name", doc.name).put("code", doc.code))
    }
    context.getSharedPreferences("synth_scripts", 0).edit()
        .putString("documents", array.toString()).apply()
}

private class LuaSyntaxHighlight : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val builder = AnnotatedString.Builder(text.text)
        val source = text.text
        val commentColor = Color(0xFF7F9B86)
        val stringColor = Color(0xFFE6B477)
        val keywordColor = Color(0xFFC5A0FF)
        val numberColor = Color(0xFF8BC9E8)

        Regex("--[^\\n]*").findAll(source).forEach {
            builder.addStyle(SpanStyle(color = commentColor), it.range.first, it.range.last + 1)
        }
        Regex("\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'").findAll(source).forEach {
            builder.addStyle(SpanStyle(color = stringColor), it.range.first, it.range.last + 1)
        }
        Regex("\\b(local|function|end|if|then|else|elseif|for|while|do|repeat|until|return|and|or|not|nil|true|false|break|in)\\b")
            .findAll(source).forEach {
                builder.addStyle(SpanStyle(color = keywordColor, fontWeight = FontWeight.Bold),
                    it.range.first, it.range.last + 1)
            }
        Regex("\\b\\d+(?:\\.\\d+)?\\b").findAll(source).forEach {
            builder.addStyle(SpanStyle(color = numberColor), it.range.first, it.range.last + 1)
        }
        return TransformedText(builder.toAnnotatedString(), OffsetMapping.Identity)
    }
}

@Composable
fun SynthApp() {
    val context = LocalContext.current
    val documents = remember { mutableStateListOf<ScriptDoc>().apply { addAll(loadScripts(context)) } }
    var selectedId by remember { mutableStateOf(documents.first().id) }
    var page by remember { mutableStateOf("Home") }
    var dialog by remember { mutableStateOf<String?>(null) }
    var nameInput by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("All changes saved on this device") }
    val selected = documents.firstOrNull { it.id == selectedId } ?: documents.first()

    LaunchedEffect(documents.toList()) { saveScripts(context, documents.toList()) }

    fun updateSelected(code: String) {
        val index = documents.indexOfFirst { it.id == selectedId }
        if (index >= 0) documents[index] = documents[index].copy(code = code)
        status = "Saved locally"
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val imported = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                    ?: error("Could not read selected file")
                val displayName = uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                    ?: "imported.luau"
                val doc = ScriptDoc(UUID.randomUUID().toString(), displayName, imported)
                documents.add(doc)
                selectedId = doc.id
                page = "Editor"
                status = "Imported $displayName"
            } catch (e: Exception) {
                Toast.makeText(context, "Import failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(selected.code) }
                    ?: error("Could not write file")
                Toast.makeText(context, "Script exported", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Bg, surface = Panel, primary = Purple,
        onBackground = White, onSurface = White
    )) {
        Surface(modifier = Modifier.fillMaxSize(), color = Bg, contentColor = White) {
            Column(
                Modifier.fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(42.dp).background(
                            Brush.linearGradient(listOf(Purple, Color(0xFF5434A0))),
                            RoundedCornerShape(14.dp)
                        ), contentAlignment = Alignment.Center
                    ) { Text("S", fontSize = 24.sp, fontWeight = FontWeight.Black) }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("SYNTH", fontSize = 20.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                        Text("LAUNCHER  •  LUAU STUDIO", fontSize = 9.sp, color = Muted, letterSpacing = 1.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("v0.2.0", color = Muted, fontSize = 11.sp)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    listOf("Home", "Editor", "Library", "Settings").forEach { item ->
                        val active = page == item
                        Box(
                            Modifier.weight(1f).background(
                                if (active) Purple.copy(alpha = .20f) else Panel, RoundedCornerShape(12.dp)
                            ).border(1.dp, if (active) Purple.copy(alpha = .65f) else Color.Transparent,
                                RoundedCornerShape(12.dp))
                                .clickable { page = item }.padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(item, fontSize = 10.sp,
                                color = if (active) White else Muted,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
                when (page) {
                    "Home" -> HomePage(onEditor = { page = "Editor" })
                    "Editor" -> EditorPage(
                        documents = documents,
                        selectedId = selectedId,
                        onSelect = { selectedId = it },
                        onCodeChange = ::updateSelected,
                        onNew = {
                            val doc = ScriptDoc(UUID.randomUUID().toString(),
                                "script${documents.size + 1}.luau", "-- New Luau script\n")
                            documents.add(doc)
                            selectedId = doc.id
                        },
                        onImport = { importLauncher.launch(arrayOf("text/*", "application/octet-stream")) },
                        onExport = { exportLauncher.launch(selected.name) },
                        onRename = { nameInput = selected.name; dialog = "rename" },
                        onDelete = { dialog = "delete" },
                        status = status
                    )
                    "Library" -> LibraryPage(documents, onOpen = { selectedId = it; page = "Editor" })
                    else -> SettingsPage()
                }
            }
        }
    }

    if (dialog == "rename") {
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Rename script", color = White) },
            text = {
                OutlinedTextField(value = nameInput, onValueChange = { nameInput = it },
                    singleLine = true, label = { Text("File name") })
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = nameInput.trim()
                    if (clean.isNotEmpty()) {
                        val index = documents.indexOfFirst { it.id == selectedId }
                        if (index >= 0) documents[index] = documents[index].copy(
                            name = if (clean.endsWith(".lua") || clean.endsWith(".luau")) clean else "$clean.luau"
                        )
                    }
                    dialog = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancel") } },
            containerColor = Panel
        )
    }
    if (dialog == "delete") {
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text("Delete script?", color = White) },
            text = { Text("This removes ${selected.name} from your local Synth library.", color = Muted) },
            confirmButton = {
                TextButton(onClick = {
                    if (documents.size > 1) {
                        documents.removeAll { it.id == selectedId }
                        selectedId = documents.first().id
                    } else {
                        documents[0] = ScriptDoc(UUID.randomUUID().toString(), "welcome.luau", "-- Start writing Luau here.\n")
                        selectedId = documents[0].id
                    }
                    dialog = null
                }) { Text("Delete", color = Color(0xFFFF8A8A)) }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Cancel") } },
            containerColor = Panel
        )
    }
}

@Composable
private fun HomePage(onEditor: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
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
                Text("Your portable Luau workspace.", color = Muted, fontSize = 13.sp)
                Spacer(Modifier.height(17.dp))
                Button(onClick = onEditor, colors = ButtonDefaults.buttonColors(
                    containerColor = Purple, contentColor = White
                )) { Text("Open editor") }
            }
        }
        Text("GAME LAUNCHER", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp)
        Surface(color = Panel, shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.fillMaxWidth().padding(17.dp)) {
                Text("Roblox", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(5.dp))
                Text("Launch Roblox using its official app. Synth does not inject scripts into Roblox.",
                    color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                Spacer(Modifier.height(12.dp))
                Text("OFFICIAL APP LAUNCH • PLANNED", color = Purple,
                    fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Text("LOCAL WORKSPACE", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 1.5.sp)
        Surface(color = Panel, shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                Text("Edit • Save • Import • Export", fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(5.dp))
                Text("Write Luau locally and keep your scripts on this device.", color = Muted, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun EditorPage(
    documents: SnapshotStateList<ScriptDoc>,
    selectedId: String,
    onSelect: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onNew: () -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    status: String
) {
    val selected = documents.first { it.id == selectedId }
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Luau Editor", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("Local scripts • auto-saved", color = Muted, fontSize = 11.sp)
            }
            TextButton(onClick = onNew) { Text("+ New", color = Purple) }
        }
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            documents.forEach { doc ->
                Surface(
                    color = if (doc.id == selectedId) Purple.copy(alpha = .24f) else Panel,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.clickable { onSelect(doc.id) }
                ) {
                    Text(doc.name, modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        color = if (doc.id == selectedId) White else Muted, fontSize = 11.sp)
                }
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            SmallAction("Import", onImport)
            SmallAction("Export", onExport)
            SmallAction("Rename", onRename)
            SmallAction("Delete", onDelete)
        }
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(selected.name, color = Purple, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("LUAU", color = Muted, fontSize = 9.sp)
        }
        Spacer(Modifier.height(7.dp))
        BasicTextField(
            value = selected.code,
            onValueChange = onCodeChange,
            modifier = Modifier.fillMaxWidth().weight(1f)
                .background(Color(0xFF100D18), RoundedCornerShape(14.dp))
                .border(1.dp, Color(0xFF342947), RoundedCornerShape(14.dp))
                .padding(13.dp),
            textStyle = androidx.compose.ui.text.TextStyle(
                color = Color(0xFFDCCBFF), fontSize = 13.sp, lineHeight = 21.sp
            ),
            cursorBrush = SolidColor(Purple),
            visualTransformation = LuaSyntaxHighlight()
        )
        Spacer(Modifier.height(8.dp))
        Text(status, color = Green, fontSize = 10.sp)
        Spacer(Modifier.height(4.dp))
        Text("Local editor only. Roblox game execution and injection are not supported.",
            color = Muted, fontSize = 10.sp, lineHeight = 14.sp)
    }
}

@Composable
private fun SmallAction(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, contentPadding = PaddingValues(horizontal = 7.dp, vertical = 2.dp)) {
        Text(label, color = Purple, fontSize = 10.sp)
    }
}

@Composable
private fun LibraryPage(documents: List<ScriptDoc>, onOpen: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Script Library", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("${documents.size} scripts saved on this device", color = Muted, fontSize = 12.sp)
        documents.forEach { doc ->
            Surface(color = Panel, shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().clickable { onOpen(doc.id) }) {
                Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(doc.name, fontWeight = FontWeight.SemiBold)
                        Text("${doc.code.lineSequence().count()} lines", color = Muted, fontSize = 10.sp)
                    }
                    Text("OPEN  ›", color = Purple, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SettingsPage() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Settings", fontSize = 23.sp, fontWeight = FontWeight.Bold)
        SettingRow("Appearance", "Dark purple theme")
        SettingRow("App version", "0.2.0 • Editor upgrade")
        SettingRow("Storage", "Scripts are stored locally on this device")
        SettingRow("About Synth", "Standalone launcher and Luau workspace")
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
