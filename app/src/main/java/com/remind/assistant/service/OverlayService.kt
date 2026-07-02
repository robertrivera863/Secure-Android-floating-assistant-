package com.remind.assistant.service

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.provider.Settings
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import androidx.compose.ui.platform.ViewCompositionStrategy
import com.remind.assistant.R
import com.remind.assistant.ui.OverlayContent
import com.remind.assistant.security.AntiDetectionManager
import com.remind.assistant.model.ReminderViewModel
import androidx.lifecycle.ViewModelProvider

class OverlayService : Service() {
    
    private var overlayView: View? = null
    private lateinit var windowManager: WindowManager
    private lateinit var params: WindowManager.LayoutParams
    private lateinit var antiDetection: AntiDetectionManager
    private var viewModel: ReminderViewModel? = null
    
    override fun onCreate() {
        super.onCreate()
        antiDetection = AntiDetectionManager(this)
        
        if (!antiDetection.performSecurityCheck()) {
            stopSelf()
            return
        }
        
        viewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(application)
            .create(ReminderViewModel::class.java)
        
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        
        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            } else {
                WindowManager.LayoutParams.TYPE_PHONE
            },
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        )
        
        params.x = 100
        params.y = 100
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (overlayView == null) {
            createOverlay()
        }
        return START_STICKY
    }
    
    private fun createOverlay() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            return
        }
        
        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_layout, null)
        
        val composeHost = overlayView?.findViewById<androidx.compose.ui.platform.ComposeView>(R.id.compose_host)
        composeHost?.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeHost?.setContent {
            com.remind.assistant.ui.theme.ReminAssistantTheme {
                OverlayContent(
                    onDismiss = { stopSelf() },
                    onVoiceToggle = { /* Voice state */ },
                    viewModel = viewModel
                )
            }
        }
        
        overlayView?.let {
            windowManager.addView(it, params)
        }
    }
    
    override fun onDestroy() {
        super.onDestroy()
        overlayView?.let {
            windowManager.removeView(it)
        }
        overlayView = null
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
}