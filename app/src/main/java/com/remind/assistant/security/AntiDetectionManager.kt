package com.remind.assistant.security

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Debug
import android.provider.Settings
import android.telephony.TelephonyManager
import kotlin.system.exitProcess

class AntiDetectionManager(private val context: Context) {
    
    fun isCompromised(): Boolean {
        return isRooted() || isDebuggerAttached() || isEmulator() || isTampered() || hasProxy()
    }
    
    fun performSecurityCheck(): Boolean {
        if (isCompromised()) {
            triggerSecurityExit()
            return false
        }
        return true
    }
    
    private fun isRooted(): Boolean {
        val rootPaths = arrayOf(
            "/system/app/Superuser.apk",
            "/system/xbin/su",
            "/system/bin/su",
            "/sbin/su",
            "/su/bin/su",
            "/magisk/trampoline",
            "/magiskinit",
            "/.boot_analyse",
            "/cache/backup",
            "/data/backup"
        )
        
        rootPaths.forEach { path ->
            if (java.io.File(path).exists()) return true
        }
        
        return runCatching {
            Runtime.getRuntime().exec(arrayOf("su", "--version"))
            true
        }.getOrDefault(false)
    }
    
    private fun isDebuggerAttached(): Boolean {
        return Debug.isDebuggerConnected() || Debug.waiter()
    }
    
    private fun isEmulator(): Boolean {
        return (Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.startsWith("unknown") ||
                Build.MODEL.contains("google_sdk") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for x86") ||
                Build.MANUFACTURER.contains("Genymotion") ||
                Build.HARDWARE.contains("ranchu") ||
                Build.HARDWARE.contains("goldfish"))
    }
    
    private fun isTampered(): Boolean {
        val expectedSignatures = getExpectedSignatures()
        val currentSignature = getAppSignature()
        return !expectedSignatures.contains(currentSignature)
    }
    
    private fun hasProxy(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_PROXY)
        } else false
    }
    
    private fun getAppSignature(): String {
        val packageInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNING_CERTIFICATES
            )
        } else {
            context.packageManager.getPackageInfo(
                context.packageName,
                PackageManager.GET_SIGNATURES
            )
        }
        
        return runCatching {
            android.util.Base64.encodeToString(
                packageInfo.signatures[0].toByteArray(),
                android.util.Base64.NO_WRAP
            )
        }.getOrDefault("")
    }
    
    private fun getExpectedSignatures(): List<String> {
        return listOf(
            "YOUR_EXPECTED_SIGNATURE_HERE"
        )
    }
    
    private fun triggerSecurityExit() {
        android.widget.Toast.makeText(
            context,
            "Security violation detected",
            android.widget.Toast.LENGTH_LONG
        ).show()
        
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            exitProcess(0)
        }, 1000)
    }
    
    fun detectNetworkSniffing(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val capabilities = cm.getNetworkCapabilities(network) ?: return false
        
        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) && 
            Settings.Global.getInt(context.contentResolver, "wifi_scan_always_enabled", 0) == 1 -> true
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED).not() -> true
            else -> false
        }
    }
}