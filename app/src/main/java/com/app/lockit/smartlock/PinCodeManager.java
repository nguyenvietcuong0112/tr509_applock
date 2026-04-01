package com.app.lockit.smartlock;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class PinCodeManager {

    // ----- Keys -----
    private static final String PREF_PIN_CODE_KEY = "pin_code";
    private static final String PREF_LOCKED_APPS_KEY = "locked_apps";
    private static final String TEMP_UNLOCK_PREFIX = "temp_unlock_until_";

    // Pro Feature Keys
    private static final String PREF_LOCK_TYPE = "lock_type";
    private static final String PREF_FAILED_ATTEMPTS_LIMIT = "failed_attempts_limit";
    private static final String PREF_FAILED_ATTEMPTS_COUNT = "failed_attempts_count";

    public final SharedPreferences sharedPreferences;

    public PinCodeManager(Context context) {
        this.sharedPreferences = PreferenceManager.getDefaultSharedPreferences(
                context.getApplicationContext());
    }

    // ----- PIN & Security -----
    public void savePinCode(String pinCode) {
        sharedPreferences.edit().putString(PREF_PIN_CODE_KEY, pinCode).apply();
    }

    public String getPinCode() {
        return sharedPreferences.getString(PREF_PIN_CODE_KEY, "");
    }

    public boolean isPinCodeSet() {
        return sharedPreferences.contains(PREF_PIN_CODE_KEY);
    }

    public boolean validatePinCode(String enteredPinCode) {
        boolean isValid = enteredPinCode.equals(getPinCode());
        if (isValid) {
            resetFailedAttempts();
        } else {
            incrementFailedAttempts();
        }
        return isValid;
    }

    // ----- Pro Settings -----
    public int getLockType() {
        return sharedPreferences.getInt(PREF_LOCK_TYPE, 0); // Default PIN
    }

    public void setLockType(int type) {
        sharedPreferences.edit().putInt(PREF_LOCK_TYPE, type).apply();
    }

    // ----- Failed Attempts Logic -----
    public int getFailedAttemptsCount() {
        return sharedPreferences.getInt(PREF_FAILED_ATTEMPTS_COUNT, 0);
    }

    private void incrementFailedAttempts() {
        int count = getFailedAttemptsCount() + 1;
        sharedPreferences.edit().putInt(PREF_FAILED_ATTEMPTS_COUNT, count).apply();
    }

    public void resetFailedAttempts() {
        sharedPreferences.edit().putInt(PREF_FAILED_ATTEMPTS_COUNT, 0).apply();
    }

    public int getFailedAttemptsLimit() {
        return sharedPreferences.getInt(PREF_FAILED_ATTEMPTS_LIMIT, 3);
    }

    // ----- Locked apps list -----
    public void lockApp(String packageName) {
        Set<String> current = sharedPreferences.getStringSet(PREF_LOCKED_APPS_KEY, new HashSet<>());
        Set<String> copy = new HashSet<>(current);
        copy.add(packageName);
        sharedPreferences.edit().putStringSet(PREF_LOCKED_APPS_KEY, copy).apply();
    }

    public void unlockApp(String packageName) {
        Set<String> current = sharedPreferences.getStringSet(PREF_LOCKED_APPS_KEY, new HashSet<>());
        Set<String> copy = new HashSet<>(current);
        copy.remove(packageName);
        sharedPreferences.edit().putStringSet(PREF_LOCKED_APPS_KEY, copy).apply();
        resetTempUnlock(packageName);
    }

    public boolean isAppLocked(String packageName) {
        Set<String> current = sharedPreferences.getStringSet(PREF_LOCKED_APPS_KEY, new HashSet<>());
        return current.contains(packageName);
    }

    // ----- Temporary unlocks -----
    private String k(String pkg) {
        return TEMP_UNLOCK_PREFIX + pkg;
    }

    public void unlockAppTemporarily(String packageName, long graceMs) {
        long until = System.currentTimeMillis() + Math.max(0, graceMs);
        sharedPreferences.edit().putLong(k(packageName), until).apply();
    }

    public boolean isAppTemporarilyUnlocked(String packageName) {
        long until = sharedPreferences.getLong(k(packageName), 0L);
        if (until <= 0L)
            return false;
        if (System.currentTimeMillis() < until)
            return true;
        sharedPreferences.edit().remove(k(packageName)).apply();
        return false;
    }

    public void resetTempUnlock(String packageName) {
        sharedPreferences.edit().remove(k(packageName)).apply();
    }

    public void clearAllTempUnlocks() {
        Map<String, ?> all = sharedPreferences.getAll();
        SharedPreferences.Editor ed = sharedPreferences.edit();
        for (String key : all.keySet()) {
            if (key != null && key.startsWith(TEMP_UNLOCK_PREFIX)) {
                ed.remove(key);
            }
        }
        ed.apply();
    }

    // ----- Theme -----
    private static final String PREF_THEME_IS_IMAGE = "theme_is_image";
    private static final String PREF_THEME_VALUE = "theme_value";

    public void saveTheme(boolean isImage, int value) {
        sharedPreferences.edit()
                .putBoolean(PREF_THEME_IS_IMAGE, isImage)
                .putInt(PREF_THEME_VALUE, value)
                .apply();
    }

    public boolean isThemeImage() {
        return sharedPreferences.getBoolean(PREF_THEME_IS_IMAGE, true);
    }

    public int getThemeValue() {
        return sharedPreferences.getInt(PREF_THEME_VALUE, R.drawable.bg_lock_gradient);
    }
}
