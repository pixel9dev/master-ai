package com.pixel9.masterai

import com.pixel9.masterai.domain.engine.PiiGuardrailEngine
import com.pixel9.masterai.domain.model.PiiCategory
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PiiGuardrailEngineTest {

    @Test
    fun detectsAndRedactsIndianPiiPayloads() {
        val sample = PiiGuardrailEngine.samplePayloads.first().second
        val allControls = PiiGuardrailEngine.mandatoryControls.map { it.id }.toSet()
        val result = PiiGuardrailEngine.inspect(sample, allControls)

        val detectedCategories = result.findings.map { it.category }.toSet()
        assertTrue(PiiCategory.PAN in detectedCategories)
        assertTrue(PiiCategory.AADHAAR in detectedCategories)
        assertTrue(PiiCategory.BANK_IFSC in detectedCategories)
        assertTrue(PiiCategory.EMAIL in detectedCategories)
        assertTrue(PiiCategory.PHONE_IN in detectedCategories)

        assertFalse(result.redactedPrompt.contains("ABCDE1234F"))
        assertFalse(result.redactedPrompt.contains("HDFC0001234"))
        assertTrue(result.guardrailComplianceScore >= 85)
    }

    @Test
    fun blocksSensitivePayloadWhenRedactionControlDisabled() {
        val sample = PiiGuardrailEngine.samplePayloads.first().second
        val result = PiiGuardrailEngine.inspect(sample, setOf("dpdp_consent"))
        assertTrue(result.verdict.startsWith("BLOCKED"))
    }
}
