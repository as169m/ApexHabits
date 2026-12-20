package com.example.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Offline security utilities:
 * - Salted PBKDF2-HMAC-SHA256 PIN hashing (never stores PIN in plain text)
 * - Password-based AES-256-GCM encryption for offline backups
 * - Android Keystore helper for sensitive local keys
 */
object SecurityManager {
    private const val PBKDF2_ALGO = "PBKDF2WithHmacSHA256"
    private const val PBKDF2_ITERATIONS = 100_000
    private const val KEY_LENGTH_BITS = 256
    private const val GCM_TAG_BITS = 128
    private const val GCM_IV_LEN = 12
    private const val KEYSTORE_ALIAS = "apex_habits_master_key"

    fun generateSalt(): ByteArray {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes
    }

    fun hashPin(pin: String, saltBase64: String? = null): Pair<String, String> {
        val salt = if (saltBase64.isNullOrBlank()) generateSalt() else Base64.decode(saltBase64, Base64.NO_WRAP)
        val spec = PBEKeySpec(pin.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        val derived = SecretKeyFactory.getInstance(PBKDF2_ALGO).generateSecret(spec).encoded
        return Base64.encodeToString(derived, Base64.NO_WRAP) to Base64.encodeToString(salt, Base64.NO_WRAP)
    }

    fun verifyPin(pin: String, storedHash: String, storedSalt: String): Boolean {
        if (storedHash.isBlank() || storedSalt.isBlank()) return false
        val (computed, _) = hashPin(pin, storedSalt)
        return constantTimeEquals(computed, storedHash)
    }

    private fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) return false
        var diff = 0
        for (i in a.indices) diff = diff or (a[i].code xor b[i].code)
        return diff == 0
    }

    fun encryptWithPassword(plainText: String, password: String): String {
        val salt = generateSalt()
        val iv = ByteArray(GCM_IV_LEN).also { SecureRandom().nextBytes(it) }
        val key = deriveAesKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        val cipherBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
        val combined = salt + iv + cipherBytes
        return "APEXENC1:" + Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    fun decryptWithPassword(payload: String, password: String): String {
        require(payload.startsWith("APEXENC1:")) { "Unsupported backup format" }
        val raw = Base64.decode(payload.removePrefix("APEXENC1:"), Base64.NO_WRAP)
        require(raw.size > 16 + GCM_IV_LEN) { "Corrupted encrypted backup" }
        val salt = raw.copyOfRange(0, 16)
        val iv = raw.copyOfRange(16, 16 + GCM_IV_LEN)
        val cipherBytes = raw.copyOfRange(16 + GCM_IV_LEN, raw.size)
        val key = deriveAesKey(password, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
        return String(cipher.doFinal(cipherBytes), Charsets.UTF_8)
    }

    private fun deriveAesKey(password: String, salt: ByteArray): SecretKey {
        val spec = PBEKeySpec(password.toCharArray(), salt, PBKDF2_ITERATIONS, KEY_LENGTH_BITS)
        val bytes = SecretKeyFactory.getInstance(PBKDF2_ALGO).generateSecret(spec).encoded
        return SecretKeySpec(bytes, "AES")
    }

    fun ensureKeystoreKey(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        val existing = ks.getKey(KEYSTORE_ALIAS, null)
        if (existing is SecretKey) return existing
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }

    fun canUseBiometric(context: Context): Boolean {
        return try {
            val km = context.getSystemService(Context.KEYGUARD_SERVICE) as android.app.KeyguardManager
            km.isDeviceSecure
        } catch (_: Exception) {
            false
        }
    }
}
