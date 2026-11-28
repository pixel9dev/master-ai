package com.pixel9.masterai.platform

expect object PlatformKeyValueStorage {
    fun readString(key: String): String?
    fun writeString(key: String, value: String)
    fun remove(key: String)
}
