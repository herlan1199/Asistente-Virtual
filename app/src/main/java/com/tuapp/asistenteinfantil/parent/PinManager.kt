package com.tuapp.asistenteinfantil.parent

import android.content.Context
import java.security.MessageDigest
import java.security.SecureRandom

/** PIN con sal aleatoria y derivación PBKDF2; no se almacena en texto claro. */
class PinManager(context: Context) {
    private val prefs = context.getSharedPreferences("gary_parent", Context.MODE_PRIVATE)

    @Synchronized fun verify(pin: String): Boolean {
        if (pin.length !in 4..8 || pin.any { !it.isDigit() }) return false
        val saved = prefs.getString("parent_pin_hash", null)
        val saltSaved = prefs.getString("parent_pin_salt", null)
        val legacy = prefs.getString("parent_pin", null)
        if (saved == null && legacy != null) {
            if (legacy != pin) return false
            val salt = ByteArray(16).also(SecureRandom()::nextBytes)
            prefs.edit().putString("parent_pin_salt", salt.toHex()).putString("parent_pin_hash", derive(pin, salt).toHex()).remove("parent_pin").apply()
            return true
        }
        if (saved == null || saltSaved == null) {
            val salt = ByteArray(16).also(SecureRandom()::nextBytes)
            prefs.edit().putString("parent_pin_salt", salt.toHex()).putString("parent_pin_hash", derive(pin, salt).toHex()).apply()
            return true
        }
        val expected = saved.hexToBytes()
        val actual = derive(pin, saltSaved.hexToBytes())
        return MessageDigest.isEqual(expected, actual)
    }

    fun hasPin() = prefs.contains("parent_pin_hash") || prefs.contains("parent_pin")
    private fun derive(pin: String, salt: ByteArray): ByteArray =
        javax.crypto.SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(javax.crypto.spec.PBEKeySpec(pin.toCharArray(), salt, 120_000, 256)).encoded
    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
    private fun String.hexToBytes() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()
}
