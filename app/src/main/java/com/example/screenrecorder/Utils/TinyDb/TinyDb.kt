package com.example.screenrecorder.Utils.TinyDb

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson

class TinyDB(context: Context) {
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("MySharedPref", Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = sharedPreferences.edit()
    private var IS_APP_PURCHASED_OR_SUBSCRIBED = "IS_APP_PURCHASED_OR_SUBSCRIBED"
    private val gson = Gson()
    private val DEV_MODE_KEY = "dev_mode"
    private val CAMERA_COUNTER = "camera_counter"
    private val GPS_COUNTER = "gps_counter"
    private val CONTACTS_COUNTER = "contacts_counter"
    private val QR_DETECTION_KEY = "qr_detection_enabled"
    private val READ_STORAGE_PERMISSION_KEY = "read_storage_permission_key"

    fun setReadStoragePermission(granted: Boolean) {
        sharedPreferences.edit { putBoolean(READ_STORAGE_PERMISSION_KEY, granted) }
    }

    fun getReadStorageCounter(): Int {
        return sharedPreferences.getInt(READ_STORAGE_PERMISSION_KEY, 0)
    }

    fun incrementReadStorageCounter() {
        val counter = getReadStorageCounter()
        sharedPreferences.edit { putInt(READ_STORAGE_PERMISSION_KEY, counter + 1) }
    }

    fun setQrDetectionEnabled(enabled: Boolean) {
        sharedPreferences.edit { putBoolean(QR_DETECTION_KEY, enabled) }
    }

    fun isQrDetectionEnabled(): Boolean {
        return sharedPreferences.getBoolean(QR_DETECTION_KEY, true)
    }

    fun getContactsCounter(): Int {
        return sharedPreferences.getInt(CONTACTS_COUNTER, 0)
    }

    fun incrementContactsCounter() {
        val counter = getContactsCounter()
        sharedPreferences.edit { putInt(CONTACTS_COUNTER, counter + 1) }
    }

    fun getCameraCounter(): Int {
        return sharedPreferences.getInt(CAMERA_COUNTER, 0)
    }

    fun incrementCameraCounter() {
        val counter = getCameraCounter()
        sharedPreferences.edit { putInt(CAMERA_COUNTER, counter + 1) }
    }

    fun getGpsCounter(): Int {
        return sharedPreferences.getInt(GPS_COUNTER, 0)
    }

    fun incrementGpsCounter() {
        val counter = getGpsCounter()
        sharedPreferences.edit { putInt(GPS_COUNTER, counter + 1) }
    }


    fun setSubscription(value: Boolean) {
        sharedPreferences.edit { putBoolean(IS_APP_PURCHASED_OR_SUBSCRIBED, value) }
    }

    fun isAppPurchased(): Boolean {
        return sharedPreferences.getBoolean(IS_APP_PURCHASED_OR_SUBSCRIBED, false)
    }

    fun saveLanguage(languageCode: String?) {
        sharedPreferences.edit { putString("selected_language", languageCode) }
    }

    fun saveLanguageName(languageName: String?) {
        sharedPreferences.edit { putString("language_name", languageName) }
    }

    fun getSavedLanguageName(): String {
        return sharedPreferences.getString("language_name", "English") ?: "English"
    }


    fun getSavedLanguage(): String {
        return sharedPreferences.getString("selected_language", "en") ?: "en"
    }

    fun saveDevMode(mode: String) {
        editor.putString(DEV_MODE_KEY, mode).apply()
    }

    fun getDevMode(): String {
        return sharedPreferences.getString(DEV_MODE_KEY, "Normal") ?: "Normal"
    }

    fun putLong(key: String, value: Long) {
        editor.putLong(key, value).apply()
    }


    fun getLong(key: String, defaultValue: Long = 0L): Long {
        return sharedPreferences.getLong(key, defaultValue)
    }

    fun putString(key: String, value: String) {
        editor.putString(key, value).apply()
    }

    fun getString(key: String): String? {
        return sharedPreferences.getString(key, null)
    }

    fun putInt(key: String, value: Int) {
        editor.putInt(key, value).apply()
    }

    fun getInt(key: String, defaultValue: Int): Int {
        return sharedPreferences.getInt(key, defaultValue)
    }

    fun putBoolean(key: String, value: Boolean) {
        editor.putBoolean(key, value).apply()
    }

    fun getBoolean(key: String, defaultValue: Boolean = false): Boolean {
        return sharedPreferences.getBoolean(key, defaultValue)
    }

    fun putDouble(key: String, value: Double) {
        editor.putLong(key, java.lang.Double.doubleToRawLongBits(value)).apply()
    }

    fun getDouble(key: String, defaultValue: Double = 0.0): Double {
        return java.lang.Double.longBitsToDouble(
            sharedPreferences.getLong(
                key, java.lang.Double.doubleToRawLongBits(defaultValue)
            )
        )
    }
}