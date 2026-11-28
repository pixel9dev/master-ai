package com.pixel9.masterai.domain.engine

import com.pixel9.masterai.domain.model.AgentArchitectureBlueprint
import com.pixel9.masterai.domain.model.EnterpriseWorkflowType
import com.pixel9.masterai.domain.model.GraphNodeSpec

/**
 * Generates production LangGraph + AWS + PostgreSQL architectures for enterprise business processes.
 */
object ArchitectureBlueprintEngine {

    fun generate(workflow: EnterpriseWorkflowType): AgentArchitectureBlueprint {
        return when (workflow) {
            EnterpriseWorkflowType.PAYROLL -> AgentArchitectureBlueprint(
                workflow = workflow,
                title = workflow.title,
                businessImpactMetric = workflow.cycleTimeReduction,
                nodes = listOf(
                    GraphNodeSpec(
                        stepOrder = 1,
                        nodeName = "Ingest & Textract Extractor",
                        responsibility = "Parse timesheets, tax proofs (Form 12BB), and reimbursement PDFs.",
                        stackComponent = "Amazon Textract + S3 + SQS",
                        guardrailNote = "Virus scan + SHA-256 deduplication before OCR"
                    ),
                    GraphNodeSpec(
                        stepOrder = 2,
                        nodeName = "DPDP PII Vault Node",
                        responsibility = "Tokenize PAN, Aadhaar, and bank IFSC via gateway vault.",
                        stackComponent = "Python FastAPI Gateway + KMS",
                        guardrailNote = "Raw identifiers never cross into LLM context"
                    ),
                    GraphNodeSpec(
                        stepOrder = 3,
                        nodeName = "LangGraph Policy Reasoner",
                        responsibility = "Compare payroll rules & statutory slabs via pgvector hybrid RAG.",
                        stackComponent = "LangGraph + PostgreSQL pgvector + Bedrock Sonnet",
                        guardrailNote = "Deterministic SQL verification for all tax arithmetic"
                    ),
                    GraphNodeSpec(
                        stepOrder = 4,
                        nodeName = "Human-in-the-Loop Approval",
                        responsibility = "Pause graph with Postgres checkpointer when variance > INR 10,000.",
                        stackComponent = "LangGraph interrupt_before + Slack/Portal UI",
                        guardrailNote = "Dual-control sign-off before ERP payout commit"
                    )
                ),
                awsServices = listOf("Amazon Bedrock (Claude Sonnet/Haiku)", "Amazon Textract", "AWS KMS", "Amazon RDS PostgreSQL"),
                postgresSchemaHint = "payroll_chunks (id, policy_year, state_code, content, embedding vector(1024), HNSW index) + langgraph_checkpoints",
                humanInTheLoopTrigger = "Any variance > INR 10,000, negative net-pay flag, or low RAG groundedness (< 0.85).",
                failureRecoveryPolicy = "Idempotent transaction keys per pay period + exponential backoff + fallback to deterministic rules engine."
            )

            EnterpriseWorkflowType.COMPLIANCE -> AgentArchitectureBlueprint(
                workflow = workflow,
                title = workflow.title,
                businessImpactMetric = workflow.cycleTimeReduction,
                nodes = listOf(
                    GraphNodeSpec(
                        stepOrder = 1,
                        nodeName = "Document & Evidence Collector",
                        responsibility = "Extract clauses from vendor DPAs, SOC2 reports, and regulatory circulars.",
                        stackComponent = "Amazon Textract + TypeScript Ingestion Worker",
                        guardrailNote = "Checksum provenance tracking per source clause"
                    ),
                    GraphNodeSpec(
                        stepOrder = 2,
                        nodeName = "Cross-Encoder Retrieval Node",
                        responsibility = "Retrieve matching DPDP Act 2023 & RBI obligations with exact citations.",
                        stackComponent = "PostgreSQL pgvector + SageMaker Reranker",
                        guardrailNote = "Reject answers lacking verbatim section citations"
                    ),
                    GraphNodeSpec(
                        stepOrder = 3,
                        nodeName = "Gap Classifier & Risk Scorer",
                        responsibility = "Map missing controls into Critical/High/Medium remediation tickets.",
                        stackComponent = "LangGraph Cyclic Evaluator + Bedrock Guardrails",
                        guardrailNote = "Structured JSON schema validation via Pydantic v2"
                    ),
                    GraphNodeSpec(
                        stepOrder = 4,
                        nodeName = "DPO Sign-Off Gate",
                        responsibility = "Present side-by-side clause diff for Data Protection Officer attestation.",
                        stackComponent = "HITL Review Console + Audit Ledger",
                        guardrailNote = "Immutable audit trail stored for 7 years"
                    )
                ),
                awsServices = listOf("Amazon Bedrock Guardrails", "Amazon SageMaker (BGE Reranker)", "Amazon Textract", "CloudWatch SIEM"),
                postgresSchemaHint = "regulatory_clauses (clause_id, statute, section_num, embedding vector(1024)) + compliance_attestations",
                humanInTheLoopTrigger = "Mandatory DPO approval for every CRITICAL regulatory gap or cross-border transfer clause.",
                failureRecoveryPolicy = "Zero silent hallucination: return `NEEDS_LEGAL_REVIEW` when citation confidence < 0.88."
            )

            EnterpriseWorkflowType.ONBOARDING -> AgentArchitectureBlueprint(
                workflow = workflow,
                title = workflow.title,
                businessImpactMetric = workflow.cycleTimeReduction,
                nodes = listOf(
                    GraphNodeSpec(
                        stepOrder = 1,
                        nodeName = "Intent & Role Router",
                        responsibility = "Classify new-hire requests (hardware, IAM, benefits, policy Q&A).",
                        stackComponent = "Model Gateway + Bedrock Haiku",
                        guardrailNote = "RBAC scoping by employee grade & location"
                    ),
                    GraphNodeSpec(
                        stepOrder = 2,
                        nodeName = "KYC Document Verifier",
                        responsibility = "Extract offer letters, degree certs & IDs with field-level confidence.",
                        stackComponent = "Amazon Textract AnalyzeID + Python Worker",
                        guardrailNote = "DPDP purpose-limited retention (auto-purge after verification)"
                    ),
                    GraphNodeSpec(
                        stepOrder = 3,
                        nodeName = "Tool-Calling Provisioner",
                        responsibility = "Create Jira IT tasks, Slack groups, and LMS enrollments via REST APIs.",
                        stackComponent = "LangChain ToolNode + Node.js/TS Connectors",
                        guardrailNote = "Least-privilege OAuth tokens & dry-run validation"
                    ),
                    GraphNodeSpec(
                        stepOrder = 4,
                        nodeName = "Manager Escalation Checkpoint",
                        responsibility = "Request manager approval for elevated cloud/database IAM permissions.",
                        stackComponent = "LangGraph Checkpoint + Teams/Slack Webhook",
                        guardrailNote = "Auto-expires stale approval links after 24h"
                    )
                ),
                awsServices = listOf("Amazon Bedrock", "Amazon Textract", "AWS Step Functions / ECS", "RDS PostgreSQL"),
                postgresSchemaHint = "onboarding_sessions (hire_id, stage, state_json, consent_id, ttl_expires_at)",
                humanInTheLoopTrigger = "Any privileged AWS/Prod access request or KYC confidence score below 92%.",
                failureRecoveryPolicy = "Compensating rollback actions if downstream IAM API fails mid-workflow."
            )

            EnterpriseWorkflowType.RECRUITMENT -> AgentArchitectureBlueprint(
                workflow = workflow,
                title = workflow.title,
                businessImpactMetric = workflow.cycleTimeReduction,
                nodes = listOf(
                    GraphNodeSpec(
                        stepOrder = 1,
                        nodeName = "Resume Parser & Bias Scrubber",
                        responsibility = "Extract structured skills/projects while stripping age, gender, photo & address.",
                        stackComponent = "Textract + Python Bias-Masking Pipeline",
                        guardrailNote = "Fairness & Responsible AI anti-bias stripping"
                    ),
                    GraphNodeSpec(
                        stepOrder = 2,
                        nodeName = "Hybrid Rubric Matcher",
                        responsibility = "Match candidate graph against JD must-haves using SQL filters + vector similarity.",
                        stackComponent = "PostgreSQL (GIN + pgvector) + SageMaker Embeddings",
                        guardrailNote = "Explainable per-skill evidence citations required"
                    ),
                    GraphNodeSpec(
                        stepOrder = 3,
                        nodeName = "Tailored Technical Probe Generator",
                        responsibility = "Generate role-specific system design questions based on candidate's actual stack.",
                        stackComponent = "LangGraph + Bedrock Sonnet",
                        guardrailNote = "Never auto-reject solely via black-box LLM score"
                    ),
                    GraphNodeSpec(
                        stepOrder = 4,
                        nodeName = "Recruiter & Hiring Manager Review",
                        responsibility = "Surface ranked evidence packet for human shortlist decision.",
                        stackComponent = "ATS Webhook + REST API",
                        guardrailNote = "100% human final decision on shortlisting/rejection"
                    )
                ),
                awsServices = listOf("Amazon Bedrock", "Amazon SageMaker Embeddings", "Amazon Textract", "RDS PostgreSQL"),
                postgresSchemaHint = "candidate_profiles (anonymized_id, skills_tsvector, years_exp, embedding vector(1024))",
                humanInTheLoopTrigger = "Every shortlist/rejection decision requires explicit human recruiter confirmation.",
                failureRecoveryPolicy = "Deterministic keyword + SQL fallback if embedding service degrades."
            )

            EnterpriseWorkflowType.CLIENT_SERVICING -> AgentArchitectureBlueprint(
                workflow = workflow,
                title = workflow.title,
                businessImpactMetric = workflow.cycleTimeReduction,
                nodes = listOf(
                    GraphNodeSpec(
                        stepOrder = 1,
                        nodeName = "Omnichannel Triage & SLA Classifier",
                        responsibility = "Detect urgency, sentiment, contract tier, and PII in inbound client tickets.",
                        stackComponent = "Bedrock Haiku + Guardrails",
                        guardrailNote = "Prompt injection & jailbreak filter at ingress"
                    ),
                    GraphNodeSpec(
                        stepOrder = 2,
                        nodeName = "Multi-Tenant Knowledge Graph RAG",
                        responsibility = "Retrieve tenant-isolated SLA runbooks, past tickets, and API logs.",
                        stackComponent = "PostgreSQL RLS + pgvector + LangChain",
                        guardrailNote = "Row-Level Security prevents cross-tenant data leakage"
                    ),
                    GraphNodeSpec(
                        stepOrder = 3,
                        nodeName = "Diagnostic Tool Agent",
                        responsibility = "Run read-only status/billing queries to assemble root-cause context.",
                        stackComponent = "LangGraph Supervisor + TypeScript Service API",
                        guardrailNote = "Strict read-only tool scope for autonomous steps"
                    ),
                    GraphNodeSpec(
                        stepOrder = 4,
                        nodeName = "Draft vs Escalate Router",
                        responsibility = "Auto-send cited Tier-1 guidance or escalate SLA breaches to Account Lead.",
                        stackComponent = "Evaluation Judge + CRM Integration",
                        guardrailNote = "Real-time faithfulness check >= 0.90 before auto-reply"
                    )
                ),
                awsServices = listOf("Amazon Bedrock", "Bedrock Guardrails", "RDS PostgreSQL (RLS)", "CloudWatch LLMOps"),
                postgresSchemaHint = "kb_articles (tenant_id, doc_id, content, embedding vector(1024)) WITH ROW LEVEL SECURITY",
                humanInTheLoopTrigger = "Refunds, contract amendments, angry sentiment, or faithfulness judge score < 0.90.",
                failureRecoveryPolicy = "Seamless handoff to human agent with full structured summary and retrieved citations."
            )
        }
    }
}
