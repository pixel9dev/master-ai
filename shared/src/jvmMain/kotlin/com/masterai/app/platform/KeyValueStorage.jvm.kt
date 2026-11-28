package com.masterai.app.platform

import java.util.prefs.Preferences

actual object PlatformKeyValueStorage {
    private val prefs: Preferences by lazy {
        Preferences.userRoot().node("com/masterai/app")
    }

    actual fun readString(key: String): String? = prefs.get(key, null)

    actual fun writeString(key: String, value: String) {
        prefs.put(key, value)
        prefs.flush()
    }

    actual fun remove(key: String) {
        prefs.remove(key)
        prefs.flush()
    }
}
