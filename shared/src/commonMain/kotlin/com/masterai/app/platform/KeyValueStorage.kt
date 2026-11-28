package com.masterai.app.platform

expect object PlatformKeyValueStorage {
    fun readString(key: String): String?
    fun writeString(key: String, value: String)
    fun remove(key: String)
}
