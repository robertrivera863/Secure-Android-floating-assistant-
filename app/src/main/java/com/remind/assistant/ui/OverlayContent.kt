package com.remind.assistant.ui

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.remind.assistant.ai.AiClient
import com.remind.assistant.model.ReminderViewModel
import com.remind.assistant.settings.AiSettingsStore
import com.remind.assistant.voice.GrammarCorrector
import com.remind.assistant.voice.VoiceRecognitionManager
import kotlinx.coroutines.launch

@Composable
fun OverlayContent(
    onDismiss: () -> Unit,
    onVoiceToggle: (Boolean) -> Unit,
    viewModel: ReminderViewModel? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = remember { AiSettingsStore(context) }
    val aiClient = remember { AiClient(settings) }
    val voiceManager = remember { VoiceRecognitionManager(context) }

    var voiceEnabled by remember { mutableStateOf(false) }
    var reminderText by remember { mutableStateOf("") }
    var aiResponse by remember { mutableStateOf<String?>(null) }
    var answerAll by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .width(320.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text("Study Overlay", style = MaterialTheme.typography.titleMedium)

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = reminderText,
            onValueChange = { reminderText = it },
            label = { Text("Notes or question") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            IconButton(
                onClick = {
                    voiceEnabled = !voiceEnabled
                    onVoiceToggle(voiceEnabled)
                    if (voiceEnabled) {
                        voiceManager.startListening { text -> reminderText = text }
                    } else {
                        voiceManager.stopListening()
                    }
                }
            ) {
                Icon(
                    imageVector = if (voiceEnabled) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = "Voice toggle"
                )
            }

            Button(
                onClick = { reminderText = GrammarCorrector.correct(reminderText) },
                modifier = Modifier.weight(1f)
            ) {
                Text("Fix grammar")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !answerAll,
                onClick = { answerAll = false },
                label = { Text("One") }
            )
            FilterChip(
                selected = answerAll,
                onClick = { answerAll = true },
                label = { Text("All Qs") }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                scope.launch {
                    busy = true
                    aiClient.answerQuestions(reminderText, answerAll)
                        .onSuccess { aiResponse = it }
                        .onFailure { aiResponse = it.message ?: "AI request failed." }
                    busy = false
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = reminderText.isNotBlank() && settings.isConfigured() && !busy
        ) {
            Text(if (busy) "Thinking..." else "Ask AI")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = {
                viewModel?.addReminder(reminderText)
                reminderText = ""
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = reminderText.isNotBlank()
        ) {
            Text("Save reminder")
        }

        aiResponse?.let { response ->
            Spacer(modifier = Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("AI", style = MaterialTheme.typography.labelMedium)
                        TextButton(onClick = { copyToClipboard(context, response) }) {
                            Text("Copy")
                        }
                    }
                    Text(response, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Clear",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.clickable {
                    reminderText = ""
                    aiResponse = null
                }
            )
            Text(
                text = "Close",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.clickable { onDismiss() }
            )
        }
    }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("study_overlay", text))
    Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show()
}
