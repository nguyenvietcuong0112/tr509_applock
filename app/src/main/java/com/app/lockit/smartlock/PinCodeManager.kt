package com.app.lockit.smartlock

import android.content.Context
import android.content.SharedPreferences
import android.preference.PreferenceManager
import java.util.HashSet

class PinCodeManager(context: Context) {
    val sharedPreferences: SharedPreferences =
        PreferenceManager.getDefaultSharedPreferences(context.applicationContext)
    @Volatile
    private var lockedAppsCache: Set<String>? = null

    private val preferenceChangeListener =
        SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (PREF_LOCKED_APPS_KEY == key) {
                refreshLockedAppsCache()
            }
        }

    init {
        refreshLockedAppsCache()
        sharedPreferences.registerOnSharedPreferenceChangeListener(preferenceChangeListener)
    }

    @Synchronized
    private fun refreshLockedAppsCache() {
        val set = sharedPreferences.getStringSet(PREF_LOCKED_APPS_KEY, HashSet()) ?: HashSet()
        lockedAppsCache = HashSet(set)
    }

    fun savePinCode(pinCode: String) {
        sharedPreferences.edit().putString(PREF_PIN_CODE_KEY, pinCode).apply()
    }

    fun getPinCode(): String = sharedPreferences.getString(PREF_PIN_CODE_KEY, "") ?: ""
    fun isPinCodeSet(): Boolean = sharedPreferences.contains(PREF_PIN_CODE_KEY)

    fun validatePinCode(enteredPinCode: String): Boolean {
        val isValid = enteredPinCode == getPinCode()
        if (isValid) resetFailedAttempts() else incrementFailedAttempts()
        return isValid
    }

    fun getLockType(): Int = sharedPreferences.getInt(PREF_LOCK_TYPE, 0)
    fun setLockType(type: Int) = sharedPreferences.edit().putInt(PREF_LOCK_TYPE, type).apply()
    fun getFailedAttemptsCount(): Int = sharedPreferences.getInt(PREF_FAILED_ATTEMPTS_COUNT, 0)
    private fun incrementFailedAttempts() {
        sharedPreferences.edit().putInt(PREF_FAILED_ATTEMPTS_COUNT, getFailedAttemptsCount() + 1).apply()
    }

    fun resetFailedAttempts() {
        sharedPreferences.edit().putInt(PREF_FAILED_ATTEMPTS_COUNT, 0).apply()
    }

    fun getFailedAttemptsLimit(): Int = sharedPreferences.getInt(PREF_FAILED_ATTEMPTS_LIMIT, 3)

    fun lockApp(packageName: String) {
        val current = sharedPreferences.getStringSet(PREF_LOCKED_APPS_KEY, HashSet()) ?: HashSet()
        val copy = HashSet(current)
        copy.add(packageName)
        sharedPreferences.edit().putStringSet(PREF_LOCKED_APPS_KEY, copy).apply()
        lockedAppsCache = copy
    }

    fun unlockApp(packageName: String) {
        val current = sharedPreferences.getStringSet(PREF_LOCKED_APPS_KEY, HashSet()) ?: HashSet()
        val copy = HashSet(current)
        copy.remove(packageName)
        sharedPreferences.edit().putStringSet(PREF_LOCKED_APPS_KEY, copy).apply()
        lockedAppsCache = copy
        resetTempUnlock(packageName)
    }

    fun isAppLocked(packageName: String): Boolean {
        if (lockedAppsCache == null) refreshLockedAppsCache()
        return lockedAppsCache!!.contains(packageName)
    }

    private fun k(pkg: String): String = TEMP_UNLOCK_PREFIX + pkg

    fun unlockAppTemporarily(packageName: String, graceMs: Long) {
        val until = System.currentTimeMillis() + kotlin.math.max(0L, graceMs)
        sharedPreferences.edit().putLong(k(packageName), until).apply()
    }

    fun isAppTemporarilyUnlocked(packageName: String): Boolean {
        val until = sharedPreferences.getLong(k(packageName), 0L)
        if (until <= 0L) return false
        if (System.currentTimeMillis() < until) return true
        sharedPreferences.edit().remove(k(packageName)).apply()
        return false
    }

    fun resetTempUnlock(packageName: String) {
        sharedPreferences.edit().remove(k(packageName)).apply()
    }

    fun getLockedPackages(): Set<String> {
        if (lockedAppsCache == null) refreshLockedAppsCache()
        return HashSet(lockedAppsCache!!)
    }

    fun clearAllTempUnlocks() {
        val all = sharedPreferences.all
        val ed = sharedPreferences.edit()
        for (key in all.keys) {
            if (key.startsWith(TEMP_UNLOCK_PREFIX)) {
                ed.remove(key)
            }
        }
        ed.apply()
    }

    fun saveTheme(isImage: Boolean, value: Int) {
        sharedPreferences.edit().putBoolean(PREF_THEME_IS_IMAGE, isImage).putInt(PREF_THEME_VALUE, value).apply()
    }

    fun isThemeImage(): Boolean = sharedPreferences.getBoolean(PREF_THEME_IS_IMAGE, true)
    fun getThemeValue(): Int = sharedPreferences.getInt(PREF_THEME_VALUE, R.drawable.bg_lock_gradient)
    fun isIntruderSelfieEnabled(): Boolean = sharedPreferences.getBoolean(PREF_INTRUDER_SELFIE_ENABLED, false)
    fun setIntruderSelfieEnabled(enabled: Boolean) {
        sharedPreferences.edit().putBoolean(PREF_INTRUDER_SELFIE_ENABLED, enabled).apply()
    }

    companion object {
        private const val PREF_PIN_CODE_KEY = "pin_code"
        private const val PREF_LOCKED_APPS_KEY = "locked_apps"
        private const val TEMP_UNLOCK_PREFIX = "temp_unlock_until_"
        private const val PREF_LOCK_TYPE = "lock_type"
        private const val PREF_FAILED_ATTEMPTS_LIMIT = "failed_attempts_limit"
        private const val PREF_FAILED_ATTEMPTS_COUNT = "failed_attempts_count"
        private const val PREF_INTRUDER_SELFIE_ENABLED = "intruder_selfie_enabled"
        private const val PREF_THEME_IS_IMAGE = "theme_is_image"
        private const val PREF_THEME_VALUE = "theme_value"
    }
}
