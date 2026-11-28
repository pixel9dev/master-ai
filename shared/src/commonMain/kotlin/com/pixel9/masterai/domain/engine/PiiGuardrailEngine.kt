package com.pixel9.masterai.domain.engine

import com.pixel9.masterai.domain.model.DpdpControlCheck
import com.pixel9.masterai.domain.model.PiiCategory
import com.pixel9.masterai.domain.model.PiiCheckResult
import com.pixel9.masterai.domain.model.PiiFinding

/**
 * Detects sensitive PII & enterprise payroll/compliance fields and maps controls to India's DPDP Act 2023.
 */
object PiiGuardrailEngine {
    const val MAX_PROMPT_CHARS = 8_000

    private val aadhaarRegex = Regex("""\b\d{4}[\s-]?\d{4}[\s-]?\d{4}\b""")
    private val panRegex = Regex("""\b[A-Z]{5}\d{4}[A-Z]\b""")
    private val emailRegex = Regex("""\b[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}\b""")
    private val phoneRegex = Regex("""(?:\+91[\s-]?)?\b[6-9]\d{9}\b""")
    private val ifscRegex = Regex("""\b[A-Z]{4}0[A-Z0-9]{6}\b""")
    private val salaryRegex = Regex("""(?i)(?:â‚¹|INR|Rs\.?)\s?\d[\d,]*(?:\.\d+)?(?:\s?(?:LPA|lakhs?|cr|crores?))?""")

    val mandatoryControls: List<DpdpControlCheck> = listOf(
        DpdpControlCheck(
            id = "dpdp_consent",
            title = "Itemized Consent & Notice Gate",
            sectionRef = "DPDP Sec 5 & Sec 6",
            description = "Verify explicit purpose-specific consent token before invoking external LLM APIs."
        ),
        DpdpControlCheck(
            id = "dpdp_redaction",
            title = "Pre-LLM PII Tokenization & Redaction",
            sectionRef = "DPDP Sec 8(5)",
            description = "Mask Aadhaar, PAN, IFSC, phone & email in gateway middleware prior to Bedrock/LLM calls."
        ),
        DpdpControlCheck(
            id = "dpdp_minimization",
            title = "Data Minimization & Zero-Retention Inference",
            sectionRef = "DPDP Sec 8(7)",
            description = "Send only scoped context chunks; disable vendor prompt logging and enforce regional data residency."
        ),
        DpdpControlCheck(
            id = "dpdp_erasure",
            title = "Right to Erasure Across Vector Index",
            sectionRef = "DPDP Sec 12",
            description = "Maintain tenant/principal metadata keys in PostgreSQL pgvector for deterministic deletion."
        ),
        DpdpControlCheck(
            id = "dpdp_audit",
            title = "Immutable Audit Log & Breach Telemetry",
            sectionRef = "DPDP Sec 8(6)",
            description = "Record anonymized trace IDs, policy verdicts, and anomaly alerts in SIEM without storing raw PII."
        )
    )

    val samplePayloads: List<Pair<String, String>> = listOf(
        "Payroll Anomaly Ticket" to "Employee Rohan Verma (PAN: ABCDE1234F, Aadhaar: 4123 8899 5544) reported TDS mismatch on INR 28,50,000 CTC. Credit to IFSC HDFC0001234, notify rohan.verma@corp-example.in or +91 9876543210.",
        "Onboarding KYC Request" to "Verify candidate Priya Nair (email: priya.nair@mail.com, phone: 9811223344, PAN: BNZPM2501K) before provisioning AWS Bedrock sandbox.",
        "Clean Anonymized Prompt" to "Summarize Q3 payroll compliance exception policy for Band-4 engineering contractor tier without personal identifiers."
    )

    fun inspect(rawPrompt: String, enabledControlIds: Set<String>): PiiCheckResult {
        val boundedPrompt = rawPrompt.take(MAX_PROMPT_CHARS)
        val findings = mutableListOf<PiiFinding>()
        var redacted = boundedPrompt

        fun scan(regex: Regex, category: PiiCategory, tokenPrefix: String) {
            regex.findAll(redacted).forEach { match ->
                val raw = match.value
                val masked = if (raw.length > 4) {
                    "${raw.take(2)}***${raw.takeLast(2)}"
                } else "***"
                findings += PiiFinding(
                    category = category,
                    maskedToken = masked,
                    dpdpSection = category.dpdpSection,
                    severity = category.severity
                )
            }
            redacted = regex.replace(redacted, "[REDACTED_$tokenPrefix]")
        }

        scan(aadhaarRegex, PiiCategory.AADHAAR, "AADHAAR")
        scan(panRegex, PiiCategory.PAN, "PAN")
        scan(ifscRegex, PiiCategory.BANK_IFSC, "IFSC")
        scan(emailRegex, PiiCategory.EMAIL, "EMAIL")
        scan(phoneRegex, PiiCategory.PHONE_IN, "PHONE")
        scan(salaryRegex, PiiCategory.SALARY_CTC, "COMPENSATION")

        val controlsScore = ((enabledControlIds.size.toDouble() / mandatoryControls.size.toDouble()) * 70.0).toInt()
        val piiPenalty = if (findings.isEmpty()) 30 else {
            if ("dpdp_redaction" in enabledControlIds) 25 else 0
        }
        val score = (controlsScore + piiPenalty).coerceIn(0, 100)

        val verdict = when {
            findings.isNotEmpty() && "dpdp_redaction" !in enabledControlIds ->
                "BLOCKED: ${findings.size} sensitive PII item(s) detected and pre-LLM redaction is OFF. Violates DPDP Sec 8(5)."
            findings.isNotEmpty() && score >= 80 ->
                "SAFE TO ROUTE (REDACTED): ${findings.size} PII item(s) neutralized via gateway masking before LLM invocation."
            findings.isNotEmpty() ->
                "CONDITIONAL: PII redacted, but enable remaining DPDP Sec 5/6/12 controls for production compliance."
            score >= 85 ->
                "COMPLIANT: Zero raw PII detected and DPDP governance controls active."
            else ->
                "REVIEW: Zero PII detected in payload, complete remaining DPDP operational controls."
        }

        return PiiCheckResult(
            originalCharCount = boundedPrompt.length,
            redactedPrompt = redacted,
            findings = findings,
            guardrailComplianceScore = score,
            verdict = verdict
        )
    }
}
