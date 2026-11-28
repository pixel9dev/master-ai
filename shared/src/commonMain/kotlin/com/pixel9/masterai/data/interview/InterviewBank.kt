package com.pixel9.masterai.data.interview

import com.pixel9.masterai.domain.model.InterviewDifficulty
import com.pixel9.masterai.domain.model.InterviewQuestion
import com.pixel9.masterai.domain.model.SkillPillar

object InterviewBank {
    val questions: List<InterviewQuestion> = listOf(
        InterviewQuestion(
            id = "iv_langgraph_hitl",
            pillar = SkillPillar.GENAI_AGENTS,
            difficulty = InterviewDifficulty.SENIOR,
            question = "Design an autonomous Payroll & Compliance agent using LangGraph with crash recovery and Human-in-the-Loop approvals.",
            contextPrompt = "Finance handles 40,000 employee claims/month. Mistakes carry statutory penalties.",
            keySignals = listOf(
                "Typed state schema + bounded retry_count",
                "PostgresSaver checkpointer keyed by thread_id",
                "LangGraph interrupt_before ERP commit on variance or low confidence",
                "Deterministic arithmetic in Python/SQL rather than LLM math"
            ),
            modelAnswer = "Model the workflow as a stateful LangGraph with Textract ingestion -> DPDP PII Vault -> pgvector Policy Retriever -> Deterministic Calculator -> Judge Gate. Persist transitions with PostgresSaver so multi-hour human approvals resume cleanly across pod restarts. Trigger interrupt() whenever variance exceeds INR 10,000 or faithfulness falls below 0.88.",
            selfCheckQuestion = "What component allows a LangGraph approval flow to survive container restarts while waiting 6 hours for a Finance manager?",
            selfCheckOptions = listOf(
                "In-memory Python dict",
                "PostgresSaver checkpointer keyed by workflow thread_id",
                "CSS sessionStorage",
                "Increasing LLM max_tokens"
            ),
            selfCheckCorrectIndex = 1
        ),
        InterviewQuestion(
            id = "iv_pgvector_rls",
            pillar = SkillPillar.DATA_POSTGRES,
            difficulty = InterviewDifficulty.SENIOR,
            question = "How do you architect multi-tenant RAG in PostgreSQL with pgvector so cross-client data leakage is impossible?",
            contextPrompt = "Enterprise B2B platform serving 120 corporate clients on shared RDS PostgreSQL.",
            keySignals = listOf(
                "Row-Level Security (RLS) policy bound to session tenant_id",
                "Hybrid retrieval: HNSW cosine + GIN tsvector with RRF",
                "Mitigating selective filter recall loss (iterative scan / partitioning)",
                "ACID updates & DPDP Sec 12 erasure by data_principal_id"
            ),
            modelAnswer = "Enforce PostgreSQL Row-Level Security on doc_chunks tied to `current_setting('app.tenant_id')` set per transaction by the Python/TS API layer. Combine HNSW vector indexing with tsvector lexical search via Reciprocal Rank Fusion. For small tenants where post-filtering starves top-K, enable pgvector iterative scans or partition large tables by tenant tier.",
            selfCheckQuestion = "Why is PostgreSQL Row-Level Security (RLS) critical alongside pgvector HNSW queries?",
            selfCheckOptions = listOf(
                "It speeds up GPU quantization",
                "It guarantees tenant isolation at the database engine layer regardless of prompt bugs",
                "It automatically translates documents",
                "It replaces TLS encryption"
            ),
            selfCheckCorrectIndex = 1
        ),
        InterviewQuestion(
            id = "iv_aws_bedrock_vs_sm",
            pillar = SkillPillar.AWS_AI_STACK,
            difficulty = InterviewDifficulty.SENIOR,
            question = "When should your team deploy on Amazon Bedrock vs fine-tuning an open-weight model on Amazon SageMaker?",
            contextPrompt = "Stakeholders want fast time-to-market for 4 workflows while controlling long-term inference spend.",
            keySignals = listOf(
                "Bedrock Converse API for rapid launch, multi-model agility & Guardrails",
                "RAG first for mutable facts; LoRA fine-tuning for format/domain behavior",
                "SageMaker vLLM / Async Inference at sustained high-volume predictable workloads",
                "AWS PrivateLink & IAM data perimeter"
            ),
            modelAnswer = "Start on Amazon Bedrock via PrivateLink using the unified Converse API and Bedrock Guardrails for rapid iteration and zero GPU ops. Move specific high-volume, schema-stable sub-tasks (e.g. ticket classification or extraction >150k req/day) to LoRA fine-tuned open-weight models on SageMaker vLLM once golden eval datasets prove lower TCO and equal accuracy.",
            selfCheckQuestion = "Which AWS service is best suited for scanning multi-page payroll PDFs with tables before Bedrock reasoning?",
            selfCheckOptions = listOf(
                "Amazon Textract (StartDocumentAnalysis with TABLES + FORMS)",
                "Amazon Route 53",
                "AWS CloudTrail only",
                "Amazon ElastiCache Memcached"
            ),
            selfCheckCorrectIndex = 0
        ),
        InterviewQuestion(
            id = "iv_model_gateway",
            pillar = SkillPillar.MLOPS_EVAL,
            difficulty = InterviewDifficulty.SENIOR,
            question = "Design a reusable AI Model Gateway and CI/CD evaluation framework for an enterprise IT services org.",
            contextPrompt = "Multiple squads are integrating Python and TypeScript/Node.js apps with LLMs.",
            keySignals = listOf(
                "Single Model Gateway: auth, PII masking, rate limits, semantic cache, fallback routing",
                "OpenTelemetry cost, TTFT, P95 latency & cached token metrics",
                "CI/CD golden dataset + RAGAS retrieval/faithfulness gates",
                "Shadow canary replay before production cutover"
            ),
            modelAnswer = "Expose an internal OpenAI/Converse-compatible Gateway in FastAPI/Node that enforces tenant token budgets, pre-LLM PII tokenization, semantic caching, and cross-region Bedrock failover. Gate every prompt/model PR in CI against a versioned golden set measuring Retrieval Recall@K, Faithfulness (>=0.90), JSON Schema validity (100%), and cost-per-task.",
            selfCheckQuestion = "In CI/CD LLMOps, why measure Context Recall separately from Answer Faithfulness?",
            selfCheckOptions = listOf(
                "To isolate whether failures originate in retrieval/chunking vs LLM generation",
                "Because Python cannot compute both",
                "To disable caching",
                "To increase prompt length"
            ),
            selfCheckCorrectIndex = 0
        ),
        InterviewQuestion(
            id = "iv_dpdp_2023",
            pillar = SkillPillar.RESPONSIBLE_DPDP,
            difficulty = InterviewDifficulty.LEAD_24_ENG,
            question = "How do you architect Generative AI workflows for compliance with India's DPDP Act 2023?",
            contextPrompt = "Apps process employee Aadhaar/PAN, bank details, and client support transcripts.",
            keySignals = listOf(
                "Sec 5/6: Purpose-specific itemized consent & metadata tagging",
                "Sec 8(5): Pre-LLM PII tokenization + encryption + PrivateLink",
                "Sec 8(7): Zero vendor data retention & S3 lifecycle purge TTL",
                "Sec 12: Deterministic erasure across Postgres rows, pgvector & checkpoints"
            ),
            modelAnswer = "Enforce consent-purpose verification at the API gateway, tokenize Aadhaar/PAN/IFSC/email/phone in a KMS-backed vault before LLM calls, disable provider prompt retention via Bedrock enterprise controls, tag all pgvector chunks with `data_principal_id` for deterministic Sec 12 erasure, and auto-purge raw Textract intake files after verification.",
            selfCheckQuestion = "What breaks DPDP Act 2023 Section 12 Right-to-Erasure compliance in many naive RAG builds?",
            selfCheckOptions = listOf(
                "Using dark mode UI",
                "Storing personal text in vector databases without `data_principal_id` metadata to delete derived embeddings",
                "Using TypeScript instead of Python",
                "Caching static system prompts"
            ),
            selfCheckCorrectIndex = 1
        ),
        InterviewQuestion(
            id = "iv_lead_24_engineers",
            pillar = SkillPillar.AI_LEADERSHIP,
            difficulty = InterviewDifficulty.LEAD_24_ENG,
            question = "You are hired to lead and mentor a team of 24 AI engineers delivering enterprise automation. How do you structure the org and measure business ROI?",
            contextPrompt = "Leadership expects measurable savings across recruitment, onboarding, payroll, and client servicing.",
            keySignals = listOf(
                "4 stream-aligned pods (Platform/Gateway, Agents, RAG/Docs, LLMOps/Evals)",
                "Pod Tech Leads, weekly architecture RFC clinics, shared reusable templates",
                "Pre-agreed ops baselines with Finance/COO (AHT, cost/case, SLA)",
                "Shadow -> Copilot -> Bounded Autonomy rollout with Net Savings scorecard"
            ),
            modelAnswer = "Organize the 24 engineers into four 6-person pods\u2014AI Platform/Gateway, Agentic Workflows, RAG & Document Intelligence, and LLMOps/Evals\u2014each anchored by a Tech Lead. Eliminate duplication through mandatory Gateway & Eval templates and concise RFC reviews. Align with business stakeholders on pre-project baselines and report Net Realized Savings (labor/error savings minus full AWS/API/HITL cost).",
            selfCheckQuestion = "Which metric gives CFOs and business stakeholders the truest measure of enterprise AI adoption?",
            selfCheckOptions = listOf(
                "Raw model parameter count",
                "Net realized operational savings (hours/cost saved minus full AI infra & review spend) + cycle-time reduction",
                "Number of prompts edited per week",
                "Total tokens sent regardless of resolution"
            ),
            selfCheckCorrectIndex = 1
        ),
        InterviewQuestion(
            id = "iv_cost_latency_roi",
            pillar = SkillPillar.MLOPS_EVAL,
            difficulty = InterviewDifficulty.CORE,
            question = "A client-servicing RAG assistant has a 4.2s P95 latency and rising Bedrock bill. Walk through your systematic optimization plan.",
            contextPrompt = "Average prompt is 6,500 tokens with 45k daily requests.",
            keySignals = listOf(
                "Profile TTFT vs decode vs retrieval latency spans",
                "Reorder prefix for KV prompt caching (~90% cached input discount)",
                "Shrink top-K chunks via hybrid search + reranking (6500 -> 2200 tokens)",
                "Cascade 80% routine intents to fast model tier + semantic FAQ cache"
            ),
            modelAnswer = "First inspect OpenTelemetry spans to split retrieval, rerank, prefill TTFT, and decode time. Trim noisy chunks from 6,500 to ~2,000 tokens using hybrid pgvector + reranking. Pin static system prompts at prefix for KV-cache hits, stream tokens immediately, and route routine intents to Haiku/Nova Lite via the Model Gateway.",
            selfCheckQuestion = "Which single change reduces BOTH input token cost and Time-To-First-Token (TTFT) simultaneously?",
            selfCheckOptions = listOf(
                "Doubling temperature",
                "Context compression via top-K reranking + prefix KV prompt caching",
                "Removing database indexes",
                "Disabling streaming"
            ),
            selfCheckCorrectIndex = 1
        ),
        InterviewQuestion(
            id = "iv_ts_python_interop",
            pillar = SkillPillar.DATA_POSTGRES,
            difficulty = InterviewDifficulty.CORE,
            question = "How do you integrate Python AI/LangGraph services cleanly with an enterprise TypeScript/Node.js backend?",
            contextPrompt = "Core enterprise apps run on TypeScript/Node.js & PostgreSQL; AI workloads run in Python.",
            keySignals = listOf(
                "Clean REST + SSE/WebSocket contracts via FastAPI & OpenAPI/Zod",
                "Async queue (SQS) for long-running document/batch workflows",
                "Shared PostgreSQL database with explicit schema ownership & migrations",
                "Correlation trace IDs across Node BFF -> Python AI Service -> Bedrock"
            ),
            modelAnswer = "Run TypeScript/Node.js as the auth-terminating BFF & enterprise connector layer, delegating AI reasoning over typed OpenAPI REST/SSE endpoints (for interactive streaming) or SQS workers (for Textract/batch jobs) to Python FastAPI + LangGraph services. Propagate `X-Correlation-Id` and `tenant_id` claims end-to-end with shared PostgreSQL schemas.",
            selfCheckQuestion = "What pattern works best when a TypeScript backend triggers a 45-second multi-page Textract + LangGraph job?",
            selfCheckOptions = listOf(
                "Hold an unbuffered 45-second synchronous HTTP socket open",
                "Enqueue via SQS/job ID and push status via webhook/SSE polling backed by Postgres state",
                "Execute OCR inside browser JavaScript",
                "Retry synchronously every 100ms"
            ),
            selfCheckCorrectIndex = 1
        )
    )
}
