package com.remind.assistant

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.remind.assistant.security.AntiDetectionManager
import com.remind.assistant.service.OverlayService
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
        
        setContent {
            ReminAssistantTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    MainScreen()
                }
            }
        }
    }
    
    @Composable
    fun MainScreen() {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Secure Reminder Assistant",
                style = MaterialTheme.typography.headlineMedium
            )
            
            Text(
                text = "Features:\n• Floating overlay over browser\n• End-to-end encryption\n• Voice grammar correction\n• Anti-detection protection",
                style = MaterialTheme.typography.bodyMedium
            )
            
            Button(
                onClick = { startOverlayService() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Start Floating Assistant")
            }
            
            Button(
                onClick = { stopOverlayService() },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Stop Assistant")
            }
        }
    }
    
    private fun startOverlayService() {
        val intent = Intent(this, OverlayService::class.java)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }
    
    private fun stopOverlayService() {
        val intent = Intent(this, OverlayService::class.java)
        stopService(intent)
    }
}