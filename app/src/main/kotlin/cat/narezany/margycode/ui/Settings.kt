package cat.narezany.margycode.ui

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import cat.narezany.margycode.BuildConfig
import cat.narezany.margycode.Brain
import cat.narezany.margycode.tr

@Composable
fun SettingsScreen(brain: Brain, back: () -> Unit) {
    var rules by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) { rules = withContext(Dispatchers.IO) { brain.rulesFile.takeIf { it.exists() }?.readText().orEmpty() } }
    var wipe by remember { mutableStateOf(false) }
    val uri = LocalUriHandler.current
    Page(tr("РќР°СЃС‚СЂРѕР№РєРё", "Settings"), back) { mod ->
        Column(mod.verticalScroll(rememberScrollState()).navigationBarsPadding().imePadding()) {
            Section(tr("РћС„РѕСЂРјР»РµРЅРёРµ", "Look"))
            for ((v, label) in listOf("system" to tr("РљР°Рє РІ СЃРёСЃС‚РµРјРµ", "As the system"), "light" to tr("РЎРІРµС‚Р»Р°СЏ", "Light"), "dark" to tr("РўС‘РјРЅР°СЏ", "Dark"))) {
                Row(Modifier.fillMaxWidth().clickable { brain.update { it.copy(theme = v) } }.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(brain.prefs.theme == v, { brain.update { it.copy(theme = v) } })
                    Text(label)
                }
            }
            if (Build.VERSION.SDK_INT >= 31) Row(
                Modifier.fillMaxWidth().clickable { brain.update { it.copy(dynamic = !it.dynamic) } }.padding(horizontal = 24.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Р¦РІРµС‚Р° РѕР±РѕРµРІ", "Wallpaper colours"))
                    Text(tr("Р’РјРµСЃС‚Рѕ РјСЏС‚РЅРѕРіРѕ", "Instead of the mint"), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(brain.prefs.dynamic, { v -> brain.update { it.copy(dynamic = v) } })
            }

            Section(tr("РџСЂР°РІРёР»Р° РґР»СЏ РјРѕРґРµР»Рё", "Rules for the model"))
            Text(tr("РћР±С‰РёР№ AGENTS.md opencode: С‡С‚Рѕ РјРѕРґРµР»СЊ РґРѕР»Р¶РЅР° РїРѕРјРЅРёС‚СЊ РІ РєР°Р¶РґРѕРј С‡Р°С‚Рµ.",
                "opencode's global AGENTS.md: what the model keeps in mind in every chat."),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 4.dp))
            rules?.let { r ->
                OutlinedTextField(r, { rules = it }, minLines = 3, maxLines = 12,
                    placeholder = { Text(tr("РќР°РїСЂРёРјРµСЂ: РѕС‚РІРµС‡Р°Р№ РєСЂР°С‚РєРѕ Рё РїРѕ-СЂСѓСЃСЃРєРё", "For example: answer briefly")) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp))
                TextButton({ scope.launch { runCatching { brain.saveRules(r) } } }, Modifier.padding(start = 12.dp)) {
                    Text(tr("РЎРѕС…СЂР°РЅРёС‚СЊ РїСЂР°РІРёР»Р°", "Save the rules"))
                }
            }

            Section(tr("Р¤Р°Р№Р»С‹", "Files"))
            var folders by remember { mutableStateOf(false) }
            Row(Modifier.fillMaxWidth().clickable { folders = true }.padding(horizontal = 24.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("РџР°РїРєР° РґР»СЏ РЅРѕРІС‹С… С‡Р°С‚РѕРІ", "Folder for new chats"))
                    Text(brain.folderLabel(brain.folder().absolutePath), style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (folders) FolderDialog(brain) { folders = false }
            Row(Modifier.fillMaxWidth().clickable { brain.screens.add("linux") }.padding(horizontal = 24.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Linux РґР»СЏ РјРѕРґРµР»Рё", "Linux for the model"))
                    Text(when {
                        !brain.linux.installed -> tr("РќРµ СѓСЃС‚Р°РЅРѕРІР»РµРЅ: РєРѕРјР°РЅРґС‹ РёРґСѓС‚ РІ РѕР±РѕР»РѕС‡РєСѓ Android", "Not installed: commands go to Android's shell")
                        brain.prefs.linux -> "Alpine ${brain.linux.version.orEmpty()}"
                        else -> tr("РЈСЃС‚Р°РЅРѕРІР»РµРЅ, РІС‹РєР»СЋС‡РµРЅ", "Installed, off")
                    }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Section(tr("Р”Р°РЅРЅС‹Рµ", "Data"))
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton({ brain.screens.add("config") }) { Text(tr("РќР°СЃС‚СЂРѕР№РєРё opencode (opencode.json)", "opencode settings (opencode.json)")) }
                OutlinedButton({ brain.restart() }) { Text(tr("РџРµСЂРµР·Р°РїСѓСЃС‚РёС‚СЊ opencode", "Restart opencode")) }
                OutlinedButton({ wipe = true }, enabled = brain.sessions.isNotEmpty()) { Text(tr("РЈРґР°Р»РёС‚СЊ РІСЃРµ С‡Р°С‚С‹", "Delete every chat")) }
            }

            Section(tr("Рћ РїСЂРёР»РѕР¶РµРЅРёРё", "About"))
            Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Logo(44)
                    Column(Modifier.padding(start = 14.dp)) {
                        Text("MargyCode ${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Original by Narezany • port by arsebor100", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(tr("Р’РЅСѓС‚СЂРё СЂР°Р±РѕС‚Р°РµС‚ РЅР°СЃС‚РѕСЏС‰РёР№ opencode 2.2.5 (MIT), СЃРѕР±СЂР°РЅРЅС‹Р№ РїРѕРґ Android РЅР° РѕС„РёС†РёР°Р»СЊРЅРѕРј Bun. РљР»СЋС‡Рё Рё С‡Р°С‚С‹ С…СЂР°РЅСЏС‚СЃСЏ С‚РѕР»СЊРєРѕ РЅР° С‚РµР»РµС„РѕРЅРµ.",
                    "Inside runs real opencode 2.2.5 (MIT), built for Android on the official Bun. Keys and chats stay on the phone."),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(tr("РЎРґРµР»Р°РЅРѕ СЃ Claude Opus 5.5", "Made with Claude Opus 5.5"), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline)
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton({ uri.openUri("https://narez.xyz") }) { Text("narez.xyz") }
                    TextButton({ uri.openUri("https://opencode.ai") }) { Text("opencode.ai") }
                    TextButton({ uri.openUri("https://models.dev") }) { Text("models.dev") }
                    TextButton({ uri.openUri("https://github.com/arsebor100") }) { Text("github.com/arsebor100") }
                }
            }

            Spacer(Modifier.height(10.dp))
            androidx.compose.material3.Card(
                modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp),
                colors = androidx.compose.material3.CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("32-bit port", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("MargyCode ported to armeabi-v7a (32-bit) by arsebor100 with OpenCode.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton({ uri.openUri("https://github.com/Arsebor100/MargyCode-arm32-clean") }) { Text("GitHub") }
                        TextButton({ uri.openUri("https://t.me/arsebor100") }) { Text("Telegram") }
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (wipe) AlertDialog(
        onDismissRequest = { wipe = false },
        title = { Text(tr("РЈРґР°Р»РёС‚СЊ РІСЃРµ С‡Р°С‚С‹?", "Delete every chat?")) },
        text = { Text(tr("Р’РµСЂРЅСѓС‚СЊ РёС… Р±СѓРґРµС‚ РЅРµР»СЊР·СЏ.", "They can't be brought back.")) },
        confirmButton = { TextButton({ brain.sessions.toList().forEach { brain.delete(it) }; wipe = false }) { Text(tr("РЈРґР°Р»РёС‚СЊ", "Delete")) } },
        dismissButton = { TextButton({ wipe = false }) { Text(tr("РћС‚РјРµРЅР°", "Cancel")) } },
    )
}


