package com.remind.assistant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Help
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.remind.assistant.model.Reminder
import com.remind.assistant.model.ReminderViewModel
import com.remind.assistant.voice.GrammarCorrector
import com.remind.assistant.voice.VoiceRecognitionManager

@Composable
fun OverlayContent(
    onDismiss: () -> Unit,
    onVoiceToggle: (Boolean) -> Unit,
    viewModel: ReminderViewModel? = null
) {
    var voiceEnabled by remember { mutableStateOf(false) }
    var reminderText by remember { mutableStateOf("") }
    var aiResponse by remember { mutableStateOf<String?>(null) }
    val voiceManager = remember { VoiceRecognitionManager() }
    
    Column(
        modifier = Modifier
            .width(320.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = "Secure Reminder Assistant",
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = reminderText,
            onValueChange = { reminderText = it },
            label = { Text("Voice or text reminder") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            minLines = 2
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = {
                    voiceEnabled = !voiceEnabled
                    onVoiceToggle(voiceEnabled)
                    aiResponse = null
                    if (voiceEnabled) {
                        voiceManager.startListening { text ->
                            reminderText = text
                        }
                    } else {
                        voiceManager.stopListening()
                    }
                }
            ) {
                Icon(
                    imageVector = if (voiceEnabled) Icons.Default.MicOff else Icons.Default.Mic,
                    contentDescription = if (voiceEnabled) "Disable voice" else "Enable voice",
                    tint = if (voiceEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
            
            Button(
                onClick = {
                    val corrected = GrammarCorrector.correct(reminderText)
                    reminderText = corrected
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Fix Grammar")
            }
            
            Button(
                onClick = {
                    aiResponse = GrammarCorrector.getCodingHelp(reminderText)
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("AI Help")
            }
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
            Text("Add Reminder")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        aiResponse?.let { response ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text(
                    text = "AI: $response",
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
        
        Text(
            text = "Close | Voice ${if (voiceEnabled) "ON" else "OFF"}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
            modifier = Modifier.clickable { onDismiss() }
        )
    }
}