package com.goldenagent.app.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.goldenagent.app.presentation.viewmodel.ChatViewModel
import com.goldenagent.app.presentation.viewmodel.WorkspaceViewModel
import com.goldenagent.app.presentation.viewmodel.TerminalViewModel
import com.goldenagent.app.presentation.viewmodel.ModelsViewModel
import com.goldenagent.app.presentation.viewmodel.McpViewModel

@Composable fun SplashScreen(onDone: () -> Unit) {
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(600); onDone() }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("GoldenAgent", style = MaterialTheme.typography.displaySmall)
    }
}

@Composable fun LoginScreen(onLogin: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Button(onClick = onLogin) { Text("Continue") }
    }
}

@Composable fun DashboardScreen(nav: NavController) {
    val navItems = listOf(
        "Chat" to com.goldenagent.app.presentation.navigation.Routes.Chat,
        "Workspace" to com.goldenagent.app.presentation.navigation.Routes.Workspace,
        "Terminal" to com.goldenagent.app.presentation.navigation.Routes.Terminal,
        "GitHub" to com.goldenagent.app.presentation.navigation.Routes.Github,
        "Models" to com.goldenagent.app.presentation.navigation.Routes.Models,
        "Plugins" to com.goldenagent.app.presentation.navigation.Routes.Plugins,
        "MCP" to com.goldenagent.app.presentation.navigation.Routes.Mcp,
        "Memory" to com.goldenagent.app.presentation.navigation.Routes.Memory,
        "Logs" to com.goldenagent.app.presentation.navigation.Routes.Logs,
        "Downloads" to com.goldenagent.app.presentation.navigation.Routes.Downloads,
    )
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("GoldenAgent Dashboard", style = MaterialTheme.typography.headlineMedium) }
        items(navItems) { (label, route) ->
            ElevatedCard(onClick = { nav.navigate(route) }, modifier = Modifier.fillMaxWidth()) {
                Text(label, Modifier.padding(16.dp), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable fun ChatScreen(vm: ChatViewModel = hiltViewModel()) {
    val messages by vm.messages.collectAsState()
    val input by vm.input.collectAsState()
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(messages) { m ->
                Card { Text("${m.role}: ${m.content}", Modifier.padding(8.dp)) }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = input, onValueChange = vm::setInput, modifier = Modifier.weight(1f), placeholder = { Text("Ask GoldenAgent...") })
            Spacer(Modifier.width(8.dp))
            Button(onClick = vm::send, enabled = input.isNotBlank()) { Text("Send") }
        }
    }
}

@Composable fun WorkspaceScreen(vm: WorkspaceViewModel = hiltViewModel()) {
    val files by vm.files.collectAsState()
    val content by vm.currentContent.collectAsState()
    Row(Modifier.fillMaxSize()) {
        Column(Modifier.width(220.dp).padding(8.dp)) {
            Text("Files", style = MaterialTheme.typography.titleMedium)
            files.forEach { f ->
                TextButton(onClick = { vm.open(f.name) }) { Text(f.name) }
            }
        }
        Column(Modifier.weight(1f).padding(8.dp)) {
            OutlinedTextField(value = content, onValueChange = vm::edit, modifier = Modifier.weight(1f).fillMaxWidth(), textStyle = LocalTextStyle.current.copy(fontFamily = FontFamily.Monospace))
            Row { Button(onClick = vm::save) { Text("Save") } }
        }
    }
}

@Composable fun TerminalScreen(vm: TerminalViewModel = hiltViewModel()) {
    val output by vm.output.collectAsState()
    val input by vm.command.collectAsState()
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Card(Modifier.weight(1f).fillMaxWidth()) {
            Text(output, Modifier.padding(8.dp), fontFamily = FontFamily.Monospace)
        }
        Row {
            OutlinedTextField(input, vm::setCommand, Modifier.weight(1f), placeholder = { Text("sh command") })
            Button(onClick = vm::run) { Text("Run") }
        }
        Text("Local shell • ADB/Shizuku/Termux/SSH bridges available with user consent", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable fun GithubScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("GitHub", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(8.dp))
        Text("Clone / Pull / Push / Commit / Branches / Diff / Issues / PRs")
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = "", onValueChange = {}, label = { Text("Repository URL / owner/repo") }, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = {}) { Text("Clone") }
            OutlinedButton(onClick = {}) { Text("Pull") }
            OutlinedButton(onClick = {}) { Text("Push") }
        }
        Spacer(Modifier.height(8.dp))
        Text("Connect a GitHub PAT in Settings → SecureStorage to enable authenticated operations.", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable fun ModelsScreen(vm: ModelsViewModel = hiltViewModel()) {
    val providers by vm.providers.collectAsState()
    val active by vm.activeId.collectAsState()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("AI Models", style = MaterialTheme.typography.headlineMedium) }
        items(providers) { p ->
            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("${p.name} – ${p.type}", style = MaterialTheme.typography.titleMedium)
                    Text("${p.baseUrl} • ${p.model}", style = MaterialTheme.typography.bodySmall)
                    Row {
                        Button(onClick = { vm.setActive(p.id) }, enabled = p.id != active) {
                            Text(if (p.id == active) "Active" else "Use")
                        }
                    }
                }
            }
        }
        item { Text("Providers: Ollama, OpenAI, Anthropic, Gemini, LM Studio, llama.cpp / GGUF, Custom REST", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable fun PluginsScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Plugins", style = MaterialTheme.typography.headlineMedium)
        Text("Dynamic plugins, versioning, permission sandbox. Plugin SDK: com.goldenagent.pluginsdk")
        Spacer(Modifier.height(8.dp))
        Button(onClick = {}) { Text("Install Plugin (.gap)") }
    }
}

@Composable fun McpScreen(vm: McpViewModel = hiltViewModel()) {
    val tools by vm.tools.collectAsState()
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item { Text("MCP – Model Context Protocol", style = MaterialTheme.typography.headlineMedium) }
        item { Text("Client + Server • JSON-RPC • Tool discovery") }
        items(tools) { (name, desc) ->
            ListItem(headlineContent = { Text(name) }, supportingContent = { Text(desc) })
        }
    }
}

@Composable fun MemoryScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Memory", style = MaterialTheme.typography.headlineMedium)
        Text("SQLite + Vector recall • Long-term • Conversation history • Workspace memory")
    }
}

@Composable fun SettingsScreen(nav: NavController) {
    val routes = listOf(
        "Models" to com.goldenagent.app.presentation.navigation.Routes.Models,
        "Plugins" to com.goldenagent.app.presentation.navigation.Routes.Plugins,
        "MCP" to com.goldenagent.app.presentation.navigation.Routes.Mcp,
        "Memory" to com.goldenagent.app.presentation.navigation.Routes.Memory,
        "GitHub" to com.goldenagent.app.presentation.navigation.Routes.Github,
        "Logs" to com.goldenagent.app.presentation.navigation.Routes.Logs,
        "Downloads" to com.goldenagent.app.presentation.navigation.Routes.Downloads,
    )
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        routes.forEach { (label, route) ->
            OutlinedButton(onClick = { nav.navigate(route) }, modifier = Modifier.fillMaxWidth()) { Text(label) }
        }
        Spacer(Modifier.height(8.dp))
        Text("Security: Encrypted storage • Keystore • Biometric • Certificate pinning")
    }
}

@Composable fun LogsScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Logs", style = MaterialTheme.typography.headlineMedium)
        Text("Agent traces, tool calls, consent audits – stored locally, exportable.")
    }
}

@Composable fun DownloadsScreen() {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Downloads", style = MaterialTheme.typography.headlineMedium)
        Text("GGUF model downloads, build artifacts, plugin packages.")
    }
}
