package com.pixel9.masterai.data.trends

import com.pixel9.masterai.domain.model.AiTrendItem
import com.pixel9.masterai.domain.model.TrendCategory
import com.pixel9.masterai.domain.model.TrendSourceType

object CuratedTrendsBank {

    val strategicTrends: List<AiTrendItem> = listOf(
        AiTrendItem(
            id = "trend_langgraph_durable",
            title = "Durable Stateful Agents & Checkpointed HITL Workflows",
            summary = "Enterprise teams are replacing stateless prompt chains with durable LangGraph state machines backed by PostgreSQL checkpointing and explicit human interrupts.",
            category = TrendCategory.AGENTS,
            sourceType = TrendSourceType.STRATEGIC_RADAR,
            sourceLabel = "Enterprise Radar",
            impactScore = 96,
            publishedLabel = "Core Standard",
            whyItMattersForRole = "Directly matches JD expectations for building production autonomous agents with tool calling and human-in-the-loop workflows.",
            actionTags = listOf("LangGraph", "PostgresSaver", "HITL"),
            linkedTrackId = "track_agents",
            url = "https://langchain-ai.github.io/langgraph/"
        ),
        AiTrendItem(
            id = "trend_model_gateways",
            title = "Semantic Model Gateways & Prompt Caching FinOps",
            summary = "Organizations consolidate multi-model traffic behind unified gateways enforcing semantic caching, cascading fast-to-frontier routing, and per-team cost caps.",
            category = TrendCategory.MLOPS_EVAL,
            sourceType = TrendSourceType.STRATEGIC_RADAR,
            sourceLabel = "FinOps Radar",
            impactScore = 94,
            publishedLabel = "High Adoption",
            whyItMattersForRole = "Demonstrates readiness to build reusable AI infrastructure and optimize inference cost/latency for ROI.",
            actionTags = listOf("Model Gateway", "KV Cache", "FinOps"),
            linkedTrackId = "track_llmops",
            url = "https://docs.aws.amazon.com/bedrock/"
        ),
        AiTrendItem(
            id = "trend_pgvector_hybrid",
            title = "PostgreSQL pgvector + Hybrid Lexical RAG Replaces Standalone Vector Silos",
            summary = "Engineering teams standardize on PostgreSQL with HNSW pgvector, tsvector RRF, and Row-Level Security to eliminate dual-database sync bugs and enforce tenant RBAC.",
            category = TrendCategory.LLMS_RAG,
            sourceType = TrendSourceType.STRATEGIC_RADAR,
            sourceLabel = "Data Architecture",
            impactScore = 93,
            publishedLabel = "Production Default",
            whyItMattersForRole = "Directly aligns with PostgreSQL + RAG + Python/Node.js integration requirements.",
            actionTags = listOf("PostgreSQL", "pgvector", "HNSW", "RLS"),
            linkedTrackId = "track_rag_pg",
            url = "https://github.com/pgvector/pgvector"
        ),
        AiTrendItem(
            id = "trend_bedrock_guardrails",
            title = "Amazon Bedrock Guardrails + Textract Async Document Pipelines",
            summary = "Enterprises combine AWS PrivateLink Bedrock Converse APIs, Contextual Grounding checks, and Textract table extraction for regulated payroll and onboarding automation.",
            category = TrendCategory.AWS_INFRA,
            sourceType = TrendSourceType.STRATEGIC_RADAR,
            sourceLabel = "AWS Cloud Radar",
            impactScore = 91,
            publishedLabel = "Enterprise Cloud",
            whyItMattersForRole = "Covers Amazon Bedrock, SageMaker, Textract, and document intelligence.",
            actionTags = listOf("Bedrock", "Textract", "SageMaker"),
            linkedTrackId = "track_aws",
            url = "https://aws.amazon.com/bedrock/"
        ),
        AiTrendItem(
            id = "trend_dpdp_compliance",
            title = "India DPDP Act 2023 Privacy-by-Design for GenAI & RAG",
            summary = "Indian IT services & enterprise AI deployments mandate pre-LLM PII tokenization, purpose-bound consent metadata, and Right-to-Erasure across vector embeddings.",
            category = TrendCategory.DPDP_GOVERNANCE,
            sourceType = TrendSourceType.STRATEGIC_RADAR,
            sourceLabel = "Governance Radar",
            impactScore = 95,
            publishedLabel = "Mandatory Compliance",
            whyItMattersForRole = "Explicitly highlighted in the JD: PII protection, data privacy controls, and DPDP Act 2023.",
            actionTags = listOf("DPDP 2023", "PII Vault", "Sec 12 Erasure"),
            linkedTrackId = "track_dpdp",
            url = "https://www.meity.gov.in/"
        ),
        AiTrendItem(
            id = "trend_ci_eval_judges",
            title = "Automated CI/CD Evals with Faithfulness & Cost Regression Gates",
            summary = "Leading AI teams block prompt or model changes in CI unless golden datasets pass retrieval recall, faithfulness >= 0.90, and unit-cost thresholds.",
            category = TrendCategory.MLOPS_EVAL,
            sourceType = TrendSourceType.STRATEGIC_RADAR,
            sourceLabel = "LLMOps Radar",
            impactScore = 90,
            publishedLabel = "Engineering Standard",
            whyItMattersForRole = "Core MLOps/LLMOps practice required when mentoring a 24-engineer AI team.",
            actionTags = listOf("CI/CD", "RAGAS", "LLM-as-Judge"),
            linkedTrackId = "track_llmops",
            url = "https://docs.ragas.io/"
        )
    )
}
