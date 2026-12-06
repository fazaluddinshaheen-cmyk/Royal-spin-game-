package com.example.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Cryptographic PBKDF2-HMAC-SHA256 Master Code hashing & constant-time verification.
 * No PIN or master code is ever hardcoded in the app binary.
 */
object MasterCodeHasher {
    private const val ITERATIONS = 100_000
    private const val KEY_BITS = 256

    fun hashPin(pin: String): Pair<String, String> {
        val saltBytes = ByteArray(16).apply { SecureRandom().nextBytes(this) }
        val hashBytes = derive(pin, saltBytes)
        val saltB64 = Base64.encodeToString(saltBytes, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(hashBytes, Base64.NO_WRAP)
        return saltB64 to hashB64
    }

    fun verifyPin(pin: String, saltB64: String, expectedHashB64: String): Boolean {
        return try {
            val saltBytes = Base64.decode(saltB64, Base64.NO_WRAP)
            val expectedBytes = Base64.decode(expectedHashB64, Base64.NO_WRAP)
            val candidateBytes = derive(pin, saltBytes)
            MessageDigest.isEqual(candidateBytes, expectedBytes)
        } catch (_: Exception) {
            false
        }
    }

    private fun derive(pin: String, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin.toCharArray(), salt, ITERATIONS, KEY_BITS)
        return try {
            val skf = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            skf.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
