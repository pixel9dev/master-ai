package com.pixel9.masterai.platform

expect object ExternalNavigator {
    fun openUrl(url: String): Boolean
    fun shareText(title: String, body: String): Boolean
}
