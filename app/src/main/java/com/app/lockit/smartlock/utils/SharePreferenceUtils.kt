package com.app.lockit.smartlock.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mallegan.ads.util.Admob

class SharePreferenceUtils(context: Context) {
    private val sharePreference: SharedPreferences =
        context.getSharedPreferences(AI_MONEY_NAME, Context.MODE_PRIVATE)
    private val gson: Gson = Gson()

    fun getCurrentValue(): Int = sharePreference.getInt(COUNTER_KEY, 0)

    fun incrementCounter() {
        sharePreference.edit().putInt(COUNTER_KEY, getCurrentValue() + 1).apply()
    }

    fun <T> saveObject(key: String, obj: T) {
        val json = gson.toJson(obj)
        sharePreference.edit().putString(key, json).apply()
    }

    fun <T> getObject(key: String, classType: Class<T>): T? {
        val json = sharePreference.getString(key, null) ?: return null
        return gson.fromJson(json, classType)
    }

    fun <T> getListObject(key: String, classType: Class<T>): List<T> {
        val json = sharePreference.getString(key, null) ?: return ArrayList()
        val type = TypeToken.getParameterized(List::class.java, classType).type
        return gson.fromJson(json, type)
    }

    fun saveBoolean(key: String, value: Boolean) {
        sharePreference.edit().putBoolean(key, value).apply()
    }

    fun getBoolean(key: String, defaultValue: Boolean): Boolean =
        sharePreference.getBoolean(key, defaultValue)

    fun saveString(key: String, value: String?) {
        sharePreference.edit().putString(key, value).apply()
    }

    fun getString(key: String, defaultValue: String?): String? =
        sharePreference.getString(key, defaultValue)

    fun saveInt(key: String, value: Int) {
        sharePreference.edit().putInt(key, value).apply()
    }

    fun getInt(key: String, defaultValue: Int): Int = sharePreference.getInt(key, defaultValue)

    fun saveLong(key: String, value: Long) {
        sharePreference.edit().putLong(key, value).apply()
    }

    fun getLong(key: String, defaultValue: Long): Long = sharePreference.getLong(key, defaultValue)

    fun remove(key: String) {
        sharePreference.edit().remove(key).apply()
    }

    fun clearAll() {
        sharePreference.edit().clear().apply()
    }

    companion object {
        private const val AI_MONEY_NAME = "AI_MONEY_NAME"
        private const val PREFS_NAME = "CurrencyPrefs"
        private const val KEY_SELECTED_CURRENCY = "SelectedCurrency"
        private const val COUNTER_KEY = "counter_value"

        @Volatile
        private var instance: SharePreferenceUtils? = null

        @JvmStatic
        fun getInstance(context: Context): SharePreferenceUtils {
            if (instance == null) {
                synchronized(SharePreferenceUtils::class.java) {
                    if (instance == null) {
                        instance = SharePreferenceUtils(context)
                    }
                }
            }
            return instance!!
        }

        @JvmStatic
        fun isOrganic(context: Context): Boolean {
            return Admob.getInstance().isLoadFullAds
        }

        @JvmStatic
        fun setOrganicValue(context: Context, value: Boolean) {
            val pre = context.getSharedPreferences("data", Context.MODE_PRIVATE)
            val editor = pre.edit()
            editor.putBoolean("organic", value)
            editor.apply()
        }

        @JvmStatic
        fun saveSelectedCurrencyCode(context: Context, code: String?) {
            val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            sharedPreferences.edit().putString(KEY_SELECTED_CURRENCY, code).apply()
        }

        @JvmStatic
        fun getSelectedCurrencyCode(context: Context): String? {
            val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            return sharedPreferences.getString(KEY_SELECTED_CURRENCY, "")
        }
    }
}
