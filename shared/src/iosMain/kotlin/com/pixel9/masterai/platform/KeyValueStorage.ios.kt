package com.pixel9.masterai.platform

import platform.Foundation.NSUserDefaults

actual object PlatformKeyValueStorage {
    private val defaults = NSUserDefaults.standardUserDefaults

    actual fun readString(key: String): String? = defaults.stringForKey(key)

    actual fun writeString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    actual fun remove(key: String) {
        defaults.removeObjectForKey(key)
    }
}
