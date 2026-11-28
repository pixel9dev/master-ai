package com.pixel9.masterai.domain.model

/**
 * Core engineering competency pillars aligned to enterprise AI Engineer & AI Lead roles.
 */
enum class SkillPillar(
    val shortTitle: String,
    val fullTitle: String,
    val weight: Float,
    val jdKeywords: List<String>
) {
    GENAI_AGENTS(
        shortTitle = "GenAI & Agents",
        fullTitle = "Generative AI, LLMs, LangChain & LangGraph",
        weight = 0.24f,
        jdKeywords = listOf("Generative AI", "LLMs", "LangChain", "LangGraph", "Tool Calling", "Prompt Engineering")
    ),
    AWS_AI_STACK(
        shortTitle = "AWS AI Stack",
        fullTitle = "Amazon Bedrock, SageMaker & Textract",
        weight = 0.18f,
        jdKeywords = listOf("Amazon Bedrock", "SageMaker", "Textract", "Document Intelligence")
    ),
    DATA_POSTGRES(
        shortTitle = "RAG & Postgres",
        fullTitle = "RAG, Python, REST APIs, TypeScript & PostgreSQL",
        weight = 0.18f,
        jdKeywords = listOf("RAG", "Python", "PostgreSQL", "pgvector", "REST APIs", "TypeScript/Node.js")
    ),
    MLOPS_EVAL(
        shortTitle = "LLMOps & ROI",
        fullTitle = "Model Gateways, Eval Frameworks, Latency & Cost Optimization",
        weight = 0.16f,
        jdKeywords = listOf("MLOps/LLMOps", "CI/CD", "Model Evaluation", "Model Gateway", "Cost Optimization")
    ),
    RESPONSIBLE_DPDP(
        shortTitle = "DPDP & Safety",
        fullTitle = "Responsible AI, PII Protection & India DPDP Act 2023",
        weight = 0.12f,
        jdKeywords = listOf("Responsible AI", "PII Protection", "Data Privacy", "DPDP Act 2023")
    ),
    AI_LEADERSHIP(
        shortTitle = "Leadership",
        fullTitle = "Mentoring 24 Engineers, Process Re-engineering & Stakeholder ROI",
        weight = 0.12f,
        jdKeywords = listOf("Team of 24 Engineers", "Stakeholders", "Payroll/Compliance/Onboarding", "Business Outcomes")
    )
}
