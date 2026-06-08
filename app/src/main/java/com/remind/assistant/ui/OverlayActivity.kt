package com.remind.assistant.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.remind.assistant.voice.VoiceRecognitionManager

class OverlayActivity : ComponentActivity() {
    
    private lateinit var voiceManager: VoiceRecognitionManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        voiceManager = VoiceRecognitionManager(this)
        
        setContent {
            OverlayContent(
                onDismiss = { finish() },
                onVoiceToggle = { enabled ->
                    if (enabled) {
                        voiceManager.startListening { text ->
                            // Handle voice input
                        }
                    } else {
                        voiceManager.stopListening()
                    }
                }
            )
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        voiceManager.stopListening()
    }
}