package com.tuapp.asistenteinfantil.parent

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest

class PinManager(context: Context) {
    private val prefs = EncryptedSharedPreferences.create(context, "parent_secure", MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build(), EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV, EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM)
    fun hasPin() = prefs.contains("pin_hash")
    fun setPin(pin: String) { require(pin.length in 4..8 && pin.all(Char::isDigit)); prefs.edit().putString("pin_hash", hash(pin)).apply() }
    fun verify(pin: String) = prefs.getString("pin_hash", null) == hash(pin)
    private fun hash(value: String) = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
}
