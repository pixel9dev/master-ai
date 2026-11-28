package com.pixel9.masterai.domain.model

enum class ModelTierOption(
    val displayName: String,
    val providerHint: String,
    val inputPerMillionUsd: Double,
    val outputPerMillionUsd: Double,
    val avgTtftMs: Int,
    val qualityScore: Int
) {
    FRONTIER_REASONING(
        displayName = "Frontier Model (100% Claude Sonnet / GPT-4o class)",
        providerHint = "Amazon Bedrock Frontier Tier",
        inputPerMillionUsd = 3.00,
        outputPerMillionUsd = 15.00,
        avgTtftMs = 920,
        qualityScore = 96
    ),
    ROUTED_HYBRID_80_20(
        displayName = "Semantic Router (80% Fast / 20% Frontier)",
        providerHint = "Model Gateway + Bedrock Haiku/Sonnet",
        inputPerMillionUsd = 0.85,
        outputPerMillionUsd = 4.20,
        avgTtftMs = 440,
        qualityScore = 93
    ),
    FAST_DISTILLED(
        displayName = "Fast Distilled (Bedrock Haiku / Nova Lite)",
        providerHint = "Low-Latency High-Volume Tier",
        inputPerMillionUsd = 0.25,
        outputPerMillionUsd = 1.25,
        avgTtftMs = 290,
        qualityScore = 84
    ),
    SAGEMAKER_LORA(
        displayName = "Fine-Tuned Open-Weight (SageMaker vLLM)",
        providerHint = "Provisioned GPU Endpoint (Llama/Qwen)",
        inputPerMillionUsd = 0.45,
        outputPerMillionUsd = 0.90,
        avgTtftMs = 340,
        qualityScore = 90
    )
}

data class CostOptimizationInput(
    val dailyRequests: Int = 50_000,
    val avgInputTokens: Int = 2_200,
    val avgOutputTokens: Int = 450,
    val cacheHitPercent: Int = 35,
    val modelTier: ModelTierOption = ModelTierOption.ROUTED_HYBRID_80_20,
    val manualOpsCostPerRequestUsd: Double = 0.45,
    val automationRatePercent: Int = 72
)

data class CostOptimizationResult(
    val monthlyInferenceCostUsd: Double,
    val unoptimizedFrontierCostUsd: Double,
    val monthlyInfraSavingsUsd: Double,
    val monthlyBusinessValueUsd: Double,
    val annualNetSavingsUsd: Double,
    val annualNetSavingsInrCrores: Double,
    val blendedLatencyMs: Int,
    val roiMultiple: Double,
    val architecturalRecommendation: String
)

enum class EnterpriseWorkflowType(
    val title: String,
    val department: String,
    val cycleTimeReduction: String
) {
    PAYROLL(
        title = "Autonomous Payroll Exception Agent",
        department = "Finance & Payroll Ops",
        cycleTimeReduction = "74% faster exception resolution"
    ),
    COMPLIANCE(
        title = "DPDP & Regulatory Compliance Auditor",
        department = "Legal, Risk & InfoSec",
        cycleTimeReduction = "82% faster policy attestation"
    ),
    ONBOARDING(
        title = "Employee Onboarding Concierge",
        department = "People Ops & IT Provisioning",
        cycleTimeReduction = "68% fewer HR/IT tickets"
    ),
    RECRUITMENT(
        title = "Technical Recruitment Screening Agent",
        department = "Talent Acquisition",
        cycleTimeReduction = "61% reduction in time-to-shortlist"
    ),
    CLIENT_SERVICING(
        title = "Enterprise Client Servicing Copilot",
        department = "Customer Success & SLA Desk",
        cycleTimeReduction = "55% faster Tier-1/2 SLA turnaround"
    )
}

data class GraphNodeSpec(
    val stepOrder: Int,
    val nodeName: String,
    val responsibility: String,
    val stackComponent: String,
    val guardrailNote: String
)

data class AgentArchitectureBlueprint(
    val workflow: EnterpriseWorkflowType,
    val title: String,
    val businessImpactMetric: String,
    val nodes: List<GraphNodeSpec>,
    val awsServices: List<String>,
    val postgresSchemaHint: String,
    val humanInTheLoopTrigger: String,
    val failureRecoveryPolicy: String
)

enum class PiiCategory(
    val label: String,
    val dpdpSection: String,
    val severity: String
) {
    AADHAAR("Aadhaar Number", "Sec 4 & Sec 8(5) Security Safeguards", "CRITICAL"),
    PAN("Indian PAN Card", "Sec 5 Notice & Purpose Limitation", "HIGH"),
    EMAIL("Personal Email", "Sec 6 Verifiable Consent", "MEDIUM"),
    PHONE_IN("Indian Mobile (+91)", "Sec 6 Consent & Sec 12 Erasure", "MEDIUM"),
    BANK_IFSC("Bank IFSC / Account", "Sec 8(5) Reasonable Security Safeguards", "CRITICAL"),
    SALARY_CTC("Compensation / Payroll Figure", "Sec 5 Data Minimization", "HIGH")
}

data class PiiFinding(
    val category: PiiCategory,
    val maskedToken: String,
    val dpdpSection: String,
    val severity: String
)

data class DpdpControlCheck(
    val id: String,
    val title: String,
    val sectionRef: String,
    val description: String
)

data class PiiCheckResult(
    val originalCharCount: Int,
    val redactedPrompt: String,
    val findings: List<PiiFinding>,
    val guardrailComplianceScore: Int,
    val verdict: String
)
