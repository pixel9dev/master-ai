package com.pixel9.masterai.platform

import com.pixel9.masterai.domain.engine.UrlSecurity
import platform.Foundation.NSURL
import platform.UIKit.UIApplication

actual object ExternalNavigator {
    actual fun openUrl(url: String): Boolean {
        val safeUrl = UrlSecurity.sanitizeHttpsUrlOrNull(url) ?: return false
        val nsUrl = NSURL.URLWithString(safeUrl) ?: return false
        UIApplication.sharedApplication.openURL(nsUrl)
        return true
    }

    actual fun shareText(title: String, body: String): Boolean = false
}
