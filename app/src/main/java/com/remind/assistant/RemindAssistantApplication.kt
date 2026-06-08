package com.remind.assistant

import android.app.Application
import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import com.remind.assistant.security.EncryptionManager

class RemindAssistantApplication : Application() {
    
    companion object {
        lateinit var instance: RemindAssistantApplication
            private set
        lateinit var encryptionManager: EncryptionManager
            private set
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        encryptionManager = EncryptionManager(this)
    }
}