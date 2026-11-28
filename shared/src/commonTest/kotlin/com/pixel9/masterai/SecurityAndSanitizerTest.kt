package com.pixel9.masterai

import com.pixel9.masterai.domain.engine.PiiGuardrailEngine
import com.pixel9.masterai.domain.engine.UrlSecurity
import com.pixel9.masterai.domain.model.UserProgressState
import com.pixel9.masterai.ui.state.ProgressStore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SecurityAndSanitizerTest {

    @Test
    fun urlSecurityAllowsOnlyStrictHttpsUrls() {
        assertTrue(UrlSecurity.isSafeHttpsUrl("https://huggingface.co/papers/2611.33885"))
        assertTrue(UrlSecurity.isSafeHttpsUrl("https://aws.amazon.com/bedrock/"))

        assertFalse(UrlSecurity.isSafeHttpsUrl("http://insecure.example.com/path"))
        assertFalse(UrlSecurity.isSafeHttpsUrl("javascript:alert(1)"))
        assertFalse(UrlSecurity.isSafeHttpsUrl("file:///etc/passwd"))
        assertFalse(UrlSecurity.isSafeHttpsUrl("intent://scan/#Intent;end"))
        assertFalse(UrlSecurity.isSafeHttpsUrl("https://trusted.com@evil.example/"))
        assertFalse(UrlSecurity.isSafeHttpsUrl("https://example.com/a b"))
        assertNull(UrlSecurity.sanitizeHttpsUrlOrNull("http://bad.example.com"))
    }

    @Test
    fun piiGuardrailCapsOversizedPayloadsSafely() {
        val hugePayload = "A".repeat(25_000) + " PAN: ABCDE1234F"
        val result = PiiGuardrailEngine.inspect(hugePayload, setOf("dpdp_redaction"))
        assertEquals(PiiGuardrailEngine.MAX_PROMPT_CHARS, result.originalCharCount)
    }

    @Test
    fun progressStoreSanitizesTamperedNumericValues() {
        val tampered = UserProgressState(
            xp = -500,
            streakDays = 0,
            quizBestScores = mapOf("mod_1" to 999, "mod_2" to -10)
        )
        val clean = ProgressStore.sanitize(tampered)
        assertEquals(0, clean.xp)
        assertEquals(1, clean.streakDays)
        assertEquals(100, clean.quizBestScores["mod_1"])
        assertEquals(0, clean.quizBestScores["mod_2"])
    }
}
