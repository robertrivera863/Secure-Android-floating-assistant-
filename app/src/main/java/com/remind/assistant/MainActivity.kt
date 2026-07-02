package com.remind.assistant

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.remind.assistant.scan.ScanActivity
import com.remind.assistant.security.AntiDetectionManager
import com.remind.assistant.service.OverlayService
import com.remind.assistant.settings.AiSettingsStore
import com.remind.assistant.ui.theme.ReminAssistantTheme

class MainActivity : ComponentActivity() {

    private lateinit var antiDetection: AntiDetectionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        antiDetection = AntiDetectionManager(this)
        if (!antiDetection.performSecurityCheck()) {
            finish()
            return
        }

        val settings = AiSettingsStore(this)

        setContent {
            ReminAssistantTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen(
                        settings = settings,
                        onStartOverlay = {
                            startService(Intent(this@MainActivity, OverlayService::class.java))
                        },
                        onStopOverlay = {
                            stopService(Intent(this@MainActivity, OverlayService::class.java))
                        },
                        onOpenScan = {
                            startActivity(Intent(this@MainActivity, ScanActivity::class.java))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun MainScreen(
    settings: AiSettingsStore,
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onOpenScan: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Home", "AI Settings", "Scan")

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = tab) {
            tabs.forEachIndexed { index, label ->
                Tab(
                    selected = tab == index,
                    onClick = { tab = index },
                    text = { Text(label) }
                )
            }
        }

        when (tab) {
            0 -> HomeTab(onStartOverlay, onStopOverlay, onOpenScan)
            1 -> SettingsTab(settings)
            2 -> ScanShortcutTab(onOpenScan)
        }
    }
}

@Composable
private fun HomeTab(
    onStartOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onOpenScan: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Study Overlay", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Floating assistant for reminders and notes while browsing. Scan paper with the camera and ask AI to answer questions.",
            style = MaterialTheme.typography.bodyMedium
        )

        Button(onClick = onStartOverlay, modifier = Modifier.fillMaxWidth()) {
            Text("Start floating overlay")
        }
        OutlinedButton(onClick = onStopOverlay, modifier = Modifier.fillMaxWidth()) {
            Text("Stop overlay")
        }
        Button(onClick = onOpenScan, modifier = Modifier.fillMaxWidth()) {
            Text("Scan page with camera")
        }
        Text(
            "Add your API key under AI Settings first. Works with OpenAI-compatible providers.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun SettingsTab(settings: AiSettingsStore) {
    var apiKey by remember { mutableStateOf(settings.getApiKey()) }
    var baseUrl by remember { mutableStateOf(settings.getBaseUrl()) }
    var model by remember { mutableStateOf(settings.getModel()) }
    var preset by remember { mutableStateOf(detectPreset(baseUrl)) }
    var saved by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("AI Settings", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Bring your own API key. Supports OpenAI-compatible endpoints (OpenAI, Groq, OpenRouter, etc.).",
            style = MaterialTheme.typography.bodyMedium
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PresetChip(
                label = "OpenAI",
                selected = preset == AiPreset.OPENAI
            ) {
                preset = AiPreset.OPENAI
                baseUrl = "https://api.openai.com/v1"
                model = "gpt-4o-mini"
            }
            PresetChip(
                label = "Groq",
                selected = preset == AiPreset.GROQ
            ) {
                preset = AiPreset.GROQ
                baseUrl = "https://api.groq.com/openai/v1"
                model = "llama-3.1-8b-instant"
            }
            PresetChip(
                label = "OpenRouter",
                selected = preset == AiPreset.OPENROUTER
            ) {
                preset = AiPreset.OPENROUTER
                baseUrl = "https://openrouter.ai/api/v1"
                model = "gpt-4o-mini" // or any OpenRouter model id
            }
            PresetChip(
                label = "Custom",
                selected = preset == AiPreset.CUSTOM
            ) {
                preset = AiPreset.CUSTOM
            }
        }

        OutlinedTextField(
            value = apiKey,
            onValueChange = { apiKey = it },
            label = { Text("API key") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = baseUrl,
            onValueChange = {
                baseUrl = it
                preset = detectPreset(it)
            },
            label = { Text("API base URL") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        OutlinedTextField(
            value = model,
            onValueChange = { model = it },
            label = { Text("Model name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Button(
            onClick = {
                settings.save(apiKey, baseUrl, model)
                saved = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save settings")
        }

        if (saved) {
            Text("Saved securely on this device.", color = MaterialTheme.colorScheme.primary)
        }
    }
}

private enum class AiPreset { OPENAI, GROQ, OPENROUTER, CUSTOM }

@Composable
private fun PresetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) }
    )
}

private fun detectPreset(baseUrl: String): AiPreset =
    when (baseUrl.removeSuffix("/")) {
        "https://api.openai.com/v1" -> AiPreset.OPENAI
        "https://api.groq.com/openai/v1" -> AiPreset.GROQ
        "https://openrouter.ai/api/v1" -> AiPreset.OPENROUTER
        else -> AiPreset.CUSTOM
    }

@Composable
private fun ScanShortcutTab(onOpenScan: () -> Unit) {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Camera scan", style = MaterialTheme.typography.headlineSmall)
        Text("Open the camera scanner to read a page and send questions to your AI provider.")
        Button(onClick = onOpenScan, modifier = Modifier.fillMaxWidth()) {
            Text("Open scanner")
        }
    }
}
