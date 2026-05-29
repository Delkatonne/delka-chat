package com.example

import android.util.Base64
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

object CryptoEngine {

    // Helper to generate a new RSA 2048-bit key pair for end-to-end user identity authentication
    fun generateRSAKeyPair(): KeyPair {
        val keyGen = KeyPairGenerator.getInstance("RSA")
        keyGen.initialize(2048)
        return keyGen.generateKeyPair()
    }

    // Convert RSA Public Key to Base64 String
    fun rsaPublicKeyToString(keyPair: KeyPair): String {
        return Base64.encodeToString(keyPair.public.encoded, Base64.NO_WRAP)
    }

    // Convert RSA Private Key to Base64 String
    fun rsaPrivateKeyToString(keyPair: KeyPair): String {
        return Base64.encodeToString(keyPair.private.encoded, Base64.NO_WRAP)
    }

    // Generate a fresh symmetric AES-256 bit key for a newly created private salon
    fun generateAESKey(): String {
        val keyGen = KeyGenerator.getInstance("AES")
        keyGen.init(256)
        val key = keyGen.generateKey()
        return Base64.encodeToString(key.encoded, Base64.NO_WRAP)
    }

    // Symmetric encryption containing CBC padding and unique random Initialization Vector (IV)
    fun encryptAES(plainText: String, aesKeyStr: String): Pair<String, String> {
        return try {
            val decodedKey = Base64.decode(aesKeyStr, Base64.NO_WRAP)
            val secretKey = SecretKeySpec(decodedKey, "AES")
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            
            // Generate a secure random 16-byte initialization vector
            val ivBytes = ByteArray(16)
            SecureRandom().nextBytes(ivBytes)
            val ivSpec = IvParameterSpec(ivBytes)
            
            cipher.init(Cipher.ENCRYPT_MODE, secretKey, ivSpec)
            val cipherTextBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            
            val cipherTextBase64 = Base64.encodeToString(cipherTextBytes, Base64.NO_WRAP)
            val ivBase64 = Base64.encodeToString(ivBytes, Base64.NO_WRAP)
            
            Pair(cipherTextBase64, ivBase64)
        } catch (e: Exception) {
            e.printStackTrace()
            Pair("FAILED_ENCRYPTION", "")
        }
    }

    // Symmetric decryption of ciphertext with room AES key and matching IV
    fun decryptAES(cipherText: String, aesKeyStr: String, ivStr: String): String {
        if (cipherText.isEmpty() || aesKeyStr.isEmpty() || ivStr.isEmpty()) return cipherText
        return try {
            val decodedKey = Base64.decode(aesKeyStr, Base64.NO_WRAP)
            val decodedIv = Base64.decode(ivStr, Base64.NO_WRAP)
            val decodedCipherText = Base64.decode(cipherText, Base64.NO_WRAP)
            
            val secretKey = SecretKeySpec(decodedKey, "AES")
            val ivSpec = IvParameterSpec(decodedIv)
            val cipher = Cipher.getInstance("AES/CBC/PKCS5Padding")
            
            cipher.init(Cipher.DECRYPT_MODE, secretKey, ivSpec)
            val decryptedBytes = cipher.doFinal(decodedCipherText)
            String(decryptedBytes, Charsets.UTF_8)
        } catch (e: Exception) {
            e.printStackTrace()
            "[🔒 Chiffré de bout en bout]"
        }
    }
}
