package com.masterai.app.platform

expect object ExternalNavigator {
    fun openUrl(url: String): Boolean
    fun shareText(title: String, body: String): Boolean
}
