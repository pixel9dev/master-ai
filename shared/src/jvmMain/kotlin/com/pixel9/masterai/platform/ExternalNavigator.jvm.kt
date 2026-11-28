package com.pixel9.masterai.platform

import com.pixel9.masterai.domain.engine.UrlSecurity
import java.awt.Desktop
import java.net.URI

actual object ExternalNavigator {
    actual fun openUrl(url: String): Boolean {
        val safeUrl = UrlSecurity.sanitizeHttpsUrlOrNull(url) ?: return false
        return runCatching {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI(safeUrl))
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    actual fun shareText(title: String, body: String): Boolean = false
}
