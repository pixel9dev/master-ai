package com.pixel9.masterai.platform

import android.content.Intent
import android.net.Uri
import com.pixel9.masterai.domain.engine.UrlSecurity

actual object ExternalNavigator {
    actual fun openUrl(url: String): Boolean {
        val safeUrl = UrlSecurity.sanitizeHttpsUrlOrNull(url) ?: return false
        return runCatching {
            val context = AndroidPlatformContext.currentActivity() ?: AndroidPlatformContext.requireAppContext()
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    actual fun shareText(title: String, body: String): Boolean = runCatching {
        val context = AndroidPlatformContext.currentActivity() ?: AndroidPlatformContext.requireAppContext()
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        val chooser = Intent.createChooser(sendIntent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
        true
    }.getOrDefault(false)
}
