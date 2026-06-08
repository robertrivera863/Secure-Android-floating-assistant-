package com.remind.assistant.ui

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.remind.assistant.voice.VoiceRecognitionManager

@Composable
fun OverlayContent(
    onDismiss: () -> Unit,
    onVoiceToggle: (Boolean) -> Unit
) {
    var voiceEnabled by remember { mutableStateOf(false) }
    var reminderText by remember { mutableStateOf("") }
    val voiceManager = remember { VoiceRecognitionManager() }
    
    Column(
        modifier = Modifier
            .width(300.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Text(
            text = "Secure Assistant",
            style = MaterialTheme.typography.titleMedium
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        OutlinedTextField(
            value = reminderText,
            onValueChange = { reminderText = it },
            label = { Text("Add reminder") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = {
                    voiceEnabled = !voiceEnabled
                    onVoiceToggle(voiceEnabled)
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
                    contentDescription = if (voiceEnabled) "Disable voice" else "Enable voice"
                )
            }
            
            Button(
                onClick = {
                    // Add reminder logic
                    voiceManager.correctGrammar(reminderText)
                }
            ) {
                Text("Fix Grammar")
            }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text(
            text = "Overlay active - Tap outside to minimize",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
    }
}