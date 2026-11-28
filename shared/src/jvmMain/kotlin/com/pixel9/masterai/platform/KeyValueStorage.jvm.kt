package com.pixel9.masterai.platform

import java.util.prefs.Preferences

actual object PlatformKeyValueStorage {
    private val prefs: Preferences by lazy {
        Preferences.userRoot().node("com/pixel9/masterai")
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
