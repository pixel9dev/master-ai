package com.pixel9.masterai.domain.engine

/**
 * Enforces strict HTTPS-only external URL handling to prevent unsafe intent or scheme injection.
 */
object UrlSecurity {
    private const val MAX_URL_LENGTH = 2_048

    fun isSafeHttpsUrl(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.length > MAX_URL_LENGTH) return false
        if (trimmed.any { it.isWhitespace() || it.isISOControl() }) return false
        if (!trimmed.startsWith("https://", ignoreCase = true)) return false
        val afterScheme = trimmed.substring(8)
        val authority = afterScheme.substringBefore('/').substringBefore('?').substringBefore('#')
        if (authority.isBlank() || authority.contains('@')) return false
        return authority.contains('.') && !authority.startsWith('.') && !authority.endsWith('.')
    }

    fun sanitizeHttpsUrlOrNull(raw: String): String? {
        val trimmed = raw.trim()
        return if (isSafeHttpsUrl(trimmed)) trimmed else null
    }
}
