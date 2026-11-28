package com.pixel9.masterai.platform

import android.content.Context
import android.content.SharedPreferences

actual object PlatformKeyValueStorage {
    private const val PREFS_NAME = "master_ai_prefs"

    private val prefs: SharedPreferences
        get() = AndroidPlatformContext.requireAppContext()
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    actual fun readString(key: String): String? = prefs.getString(key, null)

    actual fun writeString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    actual fun remove(key: String) {
        prefs.edit().remove(key).apply()
    }
}
