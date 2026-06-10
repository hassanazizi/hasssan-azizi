package com.example.data

import android.content.Context
import android.content.SharedPreferences

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("subliminal_settings_prefs", Context.MODE_PRIVATE)

    companion object {
        const val KEY_SERVICE_ACTIVE = "service_active"
        const val KEY_FLASH_DURATION = "flash_duration"
        const val KEY_OPACITY = "opacity"
        const val KEY_MIN_INTERVAL = "min_interval"
        const val KEY_MAX_INTERVAL = "max_interval"
        const val KEY_TEXT_SIZE = "text_size"
        const val KEY_POSITION_MODE = "position_mode" // "CENTER", "TOP", "BOTTOM", "RANDOM"
    }

    var isServiceActive: Boolean
        get() = prefs.getBoolean(KEY_SERVICE_ACTIVE, false)
        set(value) = prefs.edit().putBoolean(KEY_SERVICE_ACTIVE, value).apply()

    var flashDurationMs: Long
        get() = prefs.getLong(KEY_FLASH_DURATION, 350L)
        set(value) = prefs.edit().putLong(KEY_FLASH_DURATION, value).apply()

    var opacityPercent: Int
        get() = prefs.getInt(KEY_OPACITY, 35)
        set(value) = prefs.edit().putInt(KEY_OPACITY, value).apply()

    var minIntervalSeconds: Int
        get() = prefs.getInt(KEY_MIN_INTERVAL, 6)
        set(value) = prefs.edit().putInt(KEY_MIN_INTERVAL, value).apply()

    var maxIntervalSeconds: Int
        get() = prefs.getInt(KEY_MAX_INTERVAL, 18)
        set(value) = prefs.edit().putInt(KEY_MAX_INTERVAL, value).apply()

    var textSizeSp: Int
        get() = prefs.getInt(KEY_TEXT_SIZE, 24)
        set(value) = prefs.edit().putInt(KEY_TEXT_SIZE, value).apply()

    var positionMode: String
        get() = prefs.getString(KEY_POSITION_MODE, "RANDOM") ?: "RANDOM"
        set(value) = prefs.edit().putString(KEY_POSITION_MODE, value).apply()
}
