package com.maletych.expensetracker.data.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Зашифроване сховище (AES-256, ключ у Android Keystore).
 * Зберігаємо фінансовий PIN-код (лише як солений SHA-256 хеш) та місячний бюджет.
 */
class SecureStorage(context: Context) : BudgetStore {

    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "expense_secure_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun hasPin(): Boolean = prefs.contains(KEY_PIN_HASH)

    fun savePin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()
        prefs.edit()
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hash(pin, salt))
            .apply()
    }

    fun verifyPin(pin: String): Boolean {
        val salt = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val stored = prefs.getString(KEY_PIN_HASH, null) ?: return false
        return MessageDigest.isEqual(stored.toByteArray(), hash(pin, salt).toByteArray())
    }

    override fun saveMonthlyBudget(amount: Double) {
        prefs.edit().putString(KEY_BUDGET, amount.toString()).apply()
    }

    override fun getMonthlyBudget(): Double =
        prefs.getString(KEY_BUDGET, null)?.toDoubleOrNull() ?: DEFAULT_BUDGET

    private fun hash(pin: String, salt: String): String =
        MessageDigest.getInstance("SHA-256").digest((salt + pin).toByteArray()).toHex()

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }

    companion object {
        private const val KEY_PIN_HASH = "PIN_HASH"
        private const val KEY_PIN_SALT = "PIN_SALT"
        private const val KEY_BUDGET = "MONTHLY_BUDGET"
        const val DEFAULT_BUDGET = 20_000.0
    }
}
