package com.remind.assistant.security

import android.content.Context
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.PrivateKey
import java.security.PublicKey
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import kotlin.random.Random

class EncryptionManager(context: Context) {
    
    private val encryptedPrefs = EncryptedSharedPreferences.create(
        "secure_prefs",
        "master_key_alias",
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )
    
    private val rsaCipher: Cipher = Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding")
    
    init {
        KeyPairGenerator.getInstance("RSA").apply {
            initialize(2048)
            val keyPair = generateKeyPair()
            val publicKey = keyPair.public
            val privateKey = keyPair.private
            
            saveKeyPair(publicKey, privateKey)
        }
    }
    
    private fun saveKeyPair(publicKey: PublicKey, privateKey: PrivateKey) {
        val publicKeyStr = Base64.encodeToString(publicKey.encoded, Base64.NO_WRAP)
        val privateKeyStr = Base64.encodeToString(privateKey.encoded, Base64.NO_WRAP)
        
        encryptedPrefs.edit()
            .putString("public_key", publicKeyStr)
            .putString("private_key", privateKeyStr)
            .apply()
    }
    
    fun getPublicKey(): PublicKey? {
        val keyStr = encryptedPrefs.getString("public_key", null) ?: return null
        val keyBytes = Base64.decode(keyStr, Base64.NO_WRAP)
        val spec = X509EncodedKeySpec(keyBytes)
        return KeyFactory.getInstance("RSA").generatePublic(spec)
    }
    
    fun encryptMessage(message: String, recipientPublicKey: PublicKey): EncryptedMessage {
        val aesKey = generateAESKey()
        val iv = ByteArray(16).also { Random.nextBytes(it) }
        val ivSpec = IvParameterSpec(iv)
        
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, aesKey, ivSpec)
        
        val encryptedMessage = cipher.doFinal(message.toByteArray(Charsets.UTF_8))
        val authTag = cipher.iv
        
        rsaCipher.init(Cipher.ENCRYPT_MODE, recipientPublicKey)
        val encryptedKey = rsaCipher.doFinal(aesKey.encoded)
        
        return EncryptedMessage(
            message = Base64.encodeToString(encryptedMessage, Base64.NO_WRAP),
            key = Base64.encodeToString(encryptedKey, Base64.NO_WRAP),
            iv = Base64.encodeToString(iv, Base64.NO_WRAP)
        )
    }
    
    fun decryptMessage(encrypted: EncryptedMessage): String {
        val privateKeyStr = encryptedPrefs.getString("private_key", null) ?: throw SecurityException("No private key")
        val privateKeyBytes = Base64.decode(privateKeyStr, Base64.NO_WRAP)
        val keySpec = java.security.spec.PKCS8EncodedKeySpec(privateKeyBytes)
        val privateKey = KeyFactory.getInstance("RSA").generatePrivate(keySpec)
        
        rsaCipher.init(Cipher.DECRYPT_MODE, privateKey)
        val aesKeyBytes = rsaCipher.doFinal(Base64.decode(encrypted.key, Base64.NO_WRAP))
        
        val aesKey = javax.crypto.spec.SecretKeySpec(aesKeyBytes, "AES")
        val iv = Base64.decode(encrypted.iv, Base64.NO_WRAP)
        val ivSpec = IvParameterSpec(iv)
        
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, aesKey, ivSpec)
        
        val decrypted = cipher.doFinal(Base64.decode(encrypted.message, Base64.NO_WRAP))
        return String(decrypted, Charsets.UTF_8)
    }
    
    private fun generateAESKey(): SecretKey {
        val keyGen = KeyGenerator.getInstance("AES")
        keyGen.init(256)
        return keyGen.generateKey()
    }
    
    data class EncryptedMessage(
        val message: String,
        val key: String,
        val iv: String
    )
}