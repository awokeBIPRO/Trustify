package com.trustify.app.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

enum class TilePanicAction(val label: String) {
    DECOY_MODE("Decoy Phone Mode"),
    FAKE_DEAD("Fake \"Phone is Off\""),
    LOCKSCREEN("Unified Lockscreen")
}

enum class DeadScreenWakeTarget(val label: String) {
    LOCKSCREEN("Wake to Unified Lockscreen"),
    REAL_DASHBOARD("Wake Directly to Real Mode")
}

class SecurityManager(context: Context) {
    private val prefs: SharedPreferences = createSecurePrefs(context.applicationContext)

    private fun createSecurePrefs(context: Context): SharedPreferences {
        return try {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                PREFS_NAME,
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        } catch (_: Exception) {
            context.getSharedPreferences(PREFS_NAME_FALLBACK, Context.MODE_PRIVATE)
        }
    }

    fun isSetupComplete(): Boolean =
        prefs.getBoolean(KEY_SETUP_COMPLETE, false) &&
            !prefs.getString(KEY_REAL_PIN_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_DECOY_PIN_HASH, null).isNullOrBlank()

    fun completeSetup(realPin: String, decoyPin: String, pattern: List<GestureStep>) {
        prefs.edit()
            .putString(KEY_REAL_PIN_HASH, PinCrypto.hashPin(realPin))
            .putString(KEY_DECOY_PIN_HASH, PinCrypto.hashPin(decoyPin))
            .putInt(KEY_PIN_LENGTH, maxOf(realPin.length, decoyPin.length).coerceIn(4, 6))
            .putString(KEY_SECRET_PATTERN, GestureStep.serialize(pattern))
            .putBoolean(KEY_SETUP_COMPLETE, true)
            .apply()
    }

    fun updateRealPin(newPin: String): Boolean {
        if (PinCrypto.verifyPin(newPin, prefs.getString(KEY_DECOY_PIN_HASH, null))) {
            return false // Cannot match decoy PIN
        }
        prefs.edit()
            .putString(KEY_REAL_PIN_HASH, PinCrypto.hashPin(newPin))
            .apply()
        return true
    }

    fun updateDecoyPin(newPin: String): Boolean {
        if (PinCrypto.verifyPin(newPin, prefs.getString(KEY_REAL_PIN_HASH, null))) {
            return false // Cannot match real PIN
        }
        prefs.edit()
            .putString(KEY_DECOY_PIN_HASH, PinCrypto.hashPin(newPin))
            .apply()
        return true
    }

    fun authenticatePin(candidate: String): PinAuthResult {
        return PinCrypto.evaluateDualPin(
            candidate = candidate,
            realHash = prefs.getString(KEY_REAL_PIN_HASH, null),
            decoyHash = prefs.getString(KEY_DECOY_PIN_HASH, null)
        )
    }

    fun getSecretPattern(): List<GestureStep> =
        GestureStep.deserialize(prefs.getString(KEY_SECRET_PATTERN, null))

    fun setSecretPattern(pattern: List<GestureStep>) {
        prefs.edit()
            .putString(KEY_SECRET_PATTERN, GestureStep.serialize(pattern))
            .apply()
    }

    fun isScreenPinningEnabled(): Boolean =
        prefs.getBoolean(KEY_SCREEN_PINNING, true)

    fun setScreenPinningEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SCREEN_PINNING, enabled).apply()
    }

    fun isHapticOnSecretWake(): Boolean =
        prefs.getBoolean(KEY_HAPTIC_WAKE, true)

    fun setHapticOnSecretWake(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_HAPTIC_WAKE, enabled).apply()
    }

    fun getTilePanicAction(): TilePanicAction {
        val raw = prefs.getString(KEY_TILE_ACTION, TilePanicAction.DECOY_MODE.name)
        return TilePanicAction.entries.firstOrNull { it.name == raw } ?: TilePanicAction.DECOY_MODE
    }

    fun setTilePanicAction(action: TilePanicAction) {
        prefs.edit().putString(KEY_TILE_ACTION, action.name).apply()
    }

    fun getDeadScreenWakeTarget(): DeadScreenWakeTarget {
        val raw = prefs.getString(KEY_DEAD_WAKE_TARGET, DeadScreenWakeTarget.LOCKSCREEN.name)
        return DeadScreenWakeTarget.entries.firstOrNull { it.name == raw }
            ?: DeadScreenWakeTarget.LOCKSCREEN
    }

    fun setDeadScreenWakeTarget(target: DeadScreenWakeTarget) {
        prefs.edit().putString(KEY_DEAD_WAKE_TARGET, target.name).apply()
    }

    companion object {
        private const val PREFS_NAME = "trustify_secure_prefs"
        private const val PREFS_NAME_FALLBACK = "trustify_prefs_fallback"
        private const val KEY_SETUP_COMPLETE = "setup_complete"
        private const val KEY_REAL_PIN_HASH = "real_pin_hash"
        private const val KEY_DECOY_PIN_HASH = "decoy_pin_hash"
        private const val KEY_PIN_LENGTH = "pin_length"
        private const val KEY_SECRET_PATTERN = "secret_pattern"
        private const val KEY_SCREEN_PINNING = "screen_pinning"
        private const val KEY_HAPTIC_WAKE = "haptic_wake"
        private const val KEY_TILE_ACTION = "tile_action"
        private const val KEY_DEAD_WAKE_TARGET = "dead_wake_target"
    }
}
