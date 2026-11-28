package com.pixel9.masterai.data.curriculum

import com.pixel9.masterai.domain.model.CodeSnippet
import com.pixel9.masterai.domain.model.LearningModule
import com.pixel9.masterai.domain.model.LearningTrack
import com.pixel9.masterai.domain.model.QuizQuestion
import com.pixel9.masterai.domain.model.SkillPillar

internal object TracksInfraOpsLeadership {

    val trackAws = LearningTrack(
        id = "track_aws",
        title = "AWS AI Stack: Bedrock, SageMaker & Textract",
        tagline = "Deploy secure enterprise GenAI, custom fine-tuned models, and OCR pipelines on AWS.",
        pillar = SkillPillar.AWS_AI_STACK,
        targetRoleOutcome = "Architect multi-service AWS AI platforms inside private VPC boundaries.",
        modules = listOf(
            LearningModule(
                id = "mod_aws_bedrock",
                trackId = "track_aws",
                title = "Amazon Bedrock: Converse API, Guardrails & VPC Security",
                subtitle = "Unified model invocation, PII filters, and cross-region throughput",
                estimatedMinutes = 14,
                keySkills = listOf("Amazon Bedrock", "Generative AI", "Python", "Responsible AI"),
                executiveSummary = "Amazon Bedrock provides IAM-governed access to foundation models via PrivateLink\u2014keeping enterprise data inside your AWS security perimeter with zero model-training retention.",
                architectureNotes = listOf(
                    "Use the unified Bedrock `Converse` API so swapping Claude, Nova, or Llama models requires config changes\u2014not rewrites.",
                    "Attach Bedrock Guardrails for topic denial, PII masking, and contextual grounding checks at inference time.",
                    "Configure Cross-Region Inference Profiles and provisioned throughput for predictable enterprise SLA latency."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Bedrock Converse API with Guardrail & System Prompt",
                    code = """
import boto3

bedrock = boto3.client("bedrock-runtime", region_name="ap-south-1")
resp = bedrock.converse(
    modelId="apac.anthropic.claude-sonnet-4-20250514-v1:0",
    system=[{"text": "Answer strictly from cited HR policy snippets."}],
    messages=[{"role": "user", "content": [{"text": sanitized_prompt}]}],
    guardrailConfig={"guardrailIdentifier": "dpdp-pii-v2", "guardrailVersion": "1"}
)
                    """.trimIndent()
                ),
                failureMode = "Calling public SaaS endpoints without BAA/DPA or PrivateLink exposes sensitive payroll/customer payloads across unapproved borders.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_bed_1",
                        prompt = "What is the primary architectural benefit of Bedrock's `Converse` API?",
                        options = listOf(
                            "It trains custom weights from scratch",
                            "A consistent request/response & tool-calling contract across different foundation models",
                            "It replaces PostgreSQL completely",
                            "It removes IAM permissions"
                        ),
                        correctIndex = 1,
                        explanation = "Converse standardizes messages and tool use across providers, simplifying model switching and routing."
                    ),
                    QuizQuestion(
                        id = "q_bed_2",
                        prompt = "Why deploy Bedrock via AWS PrivateLink in regulated Indian enterprises?",
                        options = listOf(
                            "Traffic stays on AWS private backbone without traversing public internet",
                            "It makes tokens free",
                            "It disables TLS encryption",
                            "It converts Python into SQL"
                        ),
                        correctIndex = 0,
                        explanation = "PrivateLink keeps inference traffic within private VPC routing for strict security & DPDP compliance."
                    )
                )
            ),
            LearningModule(
                id = "mod_aws_sagemaker",
                trackId = "track_aws",
                title = "Amazon SageMaker: LoRA Fine-Tuning & Real-Time Endpoints",
                subtitle = "When to fine-tune vs RAG, vLLM serving, and GPU autoscaling",
                estimatedMinutes = 15,
                keySkills = listOf("SageMaker", "Machine Learning", "MLOps", "Python"),
                executiveSummary = "Use RAG for changing knowledge; use SageMaker LoRA fine-tuning when you need strict domain style, specialized classification, or 5x cheaper private inference on open-weight models.",
                architectureNotes = listOf(
                    "Never fine-tune to memorize volatile HR/compliance policies\u2014use RAG for knowledge and LoRA for format/behavior.",
                    "Serve fine-tuned Llama/Qwen models via LMI / vLLM containers on SageMaker with continuous batching.",
                    "Use SageMaker Inference Components & Async Inference for spiky document batches to avoid idle GPU burn."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "SageMaker Model Quality & Autoscaling Decision Rule",
                    code = """
def choose_hosting_pattern(daily_reqs: int, p95_sla_ms: int, schema_stable: bool) -> str:
    if daily_reqs > 150_000 and schema_stable:
        return "SageMaker LoRA + vLLM Inference Component (provisioned GPUs)"
    if p95_sla_ms > 15_000:
        return "SageMaker Async Inference Endpoint + SQS Dead-Letter Queue"
    return "Amazon Bedrock On-Demand + Prompt Caching"
                    """.trimIndent()
                ),
                failureMode = "Spinning up 24/7 `ml.g5.12xlarge` endpoints for low-volume internal tools wastes thousands of dollars monthly.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_sm_1",
                        prompt = "When should you choose RAG over SageMaker fine-tuning?",
                        options = listOf(
                            "When policies change weekly and responses require verifiable source citations",
                            "When reducing punctuation errors in code",
                            "When replacing SQL databases",
                            "When latency must be under 1 millisecond"
                        ),
                        correctIndex = 0,
                        explanation = "RAG keeps answers grounded in live mutable knowledge with explicit citations."
                    ),
                    QuizQuestion(
                        id = "q_sm_2",
                        prompt = "What makes SageMaker Async Inference ideal for batch compliance or recruitment parsing?",
                        options = listOf(
                            "Queues large payloads safely and scales GPUs down to zero when idle",
                            "Bypasses IAM roles",
                            "Forces 60-second HTTP timeouts",
                            "Removes S3 encryption"
                        ),
                        correctIndex = 0,
                        explanation = "Async inference handles large documents, buffers spikes via queues, and supports scale-to-zero."
                    )
                )
            ),
            LearningModule(
                id = "mod_aws_textract",
                trackId = "track_aws",
                title = "Amazon Textract: Async Document Pipelines for Ops",
                subtitle = "Forms, Tables, AnalyzeID & S3-SNS-SQS event orchestration",
                estimatedMinutes = 12,
                keySkills = listOf("Textract", "Document Intelligence", "AWS", "Python"),
                executiveSummary = "Amazon Textract turns scanned invoices, onboarding KYC forms, and compliance filings into structured key-value & table JSON at scale using asynchronous S3/SNS/SQS pipelines.",
                architectureNotes = listOf(
                    "Use `StartDocumentAnalysis` (TABLES + FORMS) with SNS/SQS completion callbacks for multi-page PDFs.",
                    "Combine Textract geometric tables with an LLM verification node to reconcile totals and flag illegible fields.",
                    "Tag S3 objects with DPDP retention TTL lifecycle rules so raw KYC images expire automatically after verification."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Textract Async Job Trigger with SNS Notification",
                    code = """
textract = boto3.client("textract", region_name="ap-south-1")
job = textract.start_document_analysis(
    DocumentLocation={"S3Object": {"Bucket": "secure-intake", "Name": s3_key}},
    FeatureTypes=["TABLES", "FORMS"],
    NotificationChannel={"SNSTopicArn": TOPIC_ARN, "RoleArn": TEXTRACT_ROLE}
)
                    """.trimIndent()
                ),
                failureMode = "Calling synchronous `analyze_document` on multi-page PDFs fails immediately or times out API Gateways.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_tx_1",
                        prompt = "How should multi-page compliance PDFs be processed with Amazon Textract?",
                        options = listOf(
                            "Synchronous API inside a 3-second UI request",
                            "Asynchronous `StartDocumentAnalysis` triggered via S3 + SNS/SQS worker",
                            "Manual screenshot cropping",
                            "Storing raw PDFs inside PostgreSQL vector columns"
                        ),
                        correctIndex = 1,
                        explanation = "Multi-page PDFs require Textract's async job pipeline coupled with SNS/SQS workers."
                    ),
                    QuizQuestion(
                        id = "q_tx_2",
                        prompt = "Why attach S3 lifecycle expiration policies on Textract KYC intake buckets?",
                        options = listOf(
                            "To delete indexes before queries run",
                            "To enforce DPDP Act 2023 data minimization & storage limitation",
                            "To double storage capacity",
                            "To improve OCR font rendering"
                        ),
                        correctIndex = 1,
                        explanation = "Retaining raw KYC documents beyond verification violates DPDP purpose/storage limitation."
                    )
                )
            )
        )
    )

    val trackLlmOps = LearningTrack(
        id = "track_llmops",
        title = "Model Gateways, LLMOps & Eval Frameworks",
        tagline = "Build reusable AI infrastructure: model gateways, CI/CD evals, and observability.",
        pillar = SkillPillar.MLOPS_EVAL,
        targetRoleOutcome = "Ship reliable AI releases with automated golden-set evals and cost telemetry.",
        modules = listOf(
            LearningModule(
                id = "mod_model_gateway",
                trackId = "track_llmops",
                title = "Reusable Enterprise AI Model Gateway",
                subtitle = "Unified routing, circuit breakers, rate limits & tenant budgets",
                estimatedMinutes = 14,
                keySkills = listOf("Model Gateway", "MLOps/LLMOps", "REST APIs", "Python"),
                executiveSummary = "Never let 12 product teams hardcode vendor SDKs and API keys. A central AI Model Gateway standardizes auth, PII scrubbing, semantic caching, fallback routing, and chargeback telemetry.",
                architectureNotes = listOf(
                    "Enforce per-team token quotas, circuit-breaker failover across regions/providers, and PII redaction in one layer.",
                    "Emit OpenTelemetry traces (`model`, `input_tokens`, `cached_tokens`, `latency_ms`, `cost_usd`, `team_id`) on every call.",
                    "Cache deterministic embeddings and repeat FAQ prompts in Redis/PostgreSQL to cut latency under 60 ms."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "FastAPI Model Gateway Fallback & Budget Hook",
                    code = """
async def invoke_with_fallback(req: GatewayRequest) -> GatewayResponse:
    enforce_team_budget(req.team_id, estimated_tokens=req.max_tokens)
    clean_prompt = pii_vault.redact(req.prompt, req.dpdp_purpose)
    for model_id in [req.primary_model, req.fallback_model]:
        try:
            return await bedrock_adapter.complete(model_id, clean_prompt)
        except ThrottlingError:
            metrics.inc("gateway.fallback", tags={"model": model_id})
    raise GatewayUnavailableError("All model routes exhausted")
                    """.trimIndent()
                ),
                failureMode = "Without a central gateway, shadow AI keys proliferate, DPDP controls fragment, and a single provider throttle breaks all workflows.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_gw_1",
                        prompt = "What is the top organizational reason to build an internal AI Model Gateway?",
                        options = listOf(
                            "Centralized PII guardrails, cost attribution, routing fallback, and governance",
                            "To replace all unit tests",
                            "To eliminate PostgreSQL",
                            "To prevent teams from writing Python"
                        ),
                        correctIndex = 0,
                        explanation = "A central gateway enforces security, observability, cost budgets, and provider resilience across teams."
                    ),
                    QuizQuestion(
                        id = "q_gw_2",
                        prompt = "Which observability fields are essential on every gateway LLM span?",
                        options = listOf(
                            "Raw customer Aadhaar numbers",
                            "Team ID, model ID, input/output/cached tokens, TTFT, P95 latency, cost USD",
                            "Developer laptop hostname only",
                            "HTML CSS styles"
                        ),
                        correctIndex = 1,
                        explanation = "Structured cost, latency, and token telemetry enable proactive FinOps and SLA monitoring without leaking PII."
                    )
                )
            ),
            LearningModule(
                id = "mod_eval_cicd",
                trackId = "track_llmops",
                title = "Evaluation Frameworks & LLMOps CI/CD Gates",
                subtitle = "Golden datasets, RAGAS faithfulness, and LLM-as-a-Judge",
                estimatedMinutes = 15,
                keySkills = listOf("Model Evaluation", "CI/CD", "MLOps/LLMOps", "RAG"),
                executiveSummary = "Prompt or model upgrades without automated regression evals are guesswork. Run retrieval precision, faithfulness, schema validity, and latency checks in CI before merging.",
                architectureNotes = listOf(
                    "Split evaluation into Retrieval (Context Recall/Precision@K) and Generation (Faithfulness, Answer Relevance, Schema Pass).",
                    "Pair deterministic assertions (regex, numeric totals, JSON schema) with calibrated LLM-as-a-Judge pairwise scoring.",
                    "Block CI/CD prompt promotions if faithfulness drops >2% or P95 cost/request regresses beyond budget."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "CI/CD Golden-Set Evaluation Gate",
                    code = """
def evaluate_release(candidate_fn, golden_cases: list[GoldenCase]) -> bool:
    scores = [score_case(candidate_fn(c.query), c) for c in golden_cases]
    faithfulness = sum(s.faithfulness for s in scores) / len(scores)
    schema_pass = all(s.valid_json for s in scores)
    avg_cost = sum(s.cost_usd for s in scores) / len(scores)
    return schema_pass and faithfulness >= 0.90 and avg_cost <= 0.012
                    """.trimIndent()
                ),
                failureMode = "Testing only 5 happy-path prompts hides silent regressions on edge-case compliance and multi-hop queries.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_ev_1",
                        prompt = "In a RAG pipeline, what does 'Faithfulness' measure?",
                        options = listOf(
                            "How fast PostgreSQL boots",
                            "Whether claims in the generated answer are supported by retrieved context chunks",
                            "Total number of tokens generated",
                            "Whether the user clicked a banner"
                        ),
                        correctIndex = 1,
                        explanation = "Faithfulness detects hallucinations by verifying every answer claim against retrieved evidence."
                    ),
                    QuizQuestion(
                        id = "q_ev_2",
                        prompt = "When a RAG answer misses the right fact, how do you isolate retrieval vs generation failure?",
                        options = listOf(
                            "Check Context Recall@K first; if the fact wasn't retrieved, fix chunking/search before tuning prompts",
                            "Increase LLM temperature",
                            "Change the UI color theme",
                            "Add more retries to the frontend"
                        ),
                        correctIndex = 0,
                        explanation = "Separating retrieval recall from generation faithfulness pinpoints the exact layer to fix."
                    )
                )
            ),
            LearningModule(
                id = "mod_monitoring_drift",
                trackId = "track_llmops",
                title = "Production Monitoring, Shadow Rollouts & Cost FinOps",
                subtitle = "Canary evaluation, semantic drift alerts, and anomaly kill-switches",
                estimatedMinutes = 12,
                keySkills = listOf("Monitoring Systems", "Cost Optimization", "LLMOps", "ROI"),
                executiveSummary = "Models and enterprise documents drift continuously. Combine shadow traffic replays, online judge sampling (5% of prod turns), and automated spend circuit breakers.",
                architectureNotes = listOf(
                    "Replay 5% of production traffic asynchronously through candidate models to benchmark real latency and judge scores.",
                    "Alert on silent failure signals: rising `fallback_triggered`, escalating `avg_output_tokens`, or falling citation rates.",
                    "Enforce hard daily spend caps per workflow so buggy agent loops cannot trigger surprise cloud bills."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Production Telemetry & Anomaly Alert Rule",
                    code = """
if window.p95_latency_ms > 3200 or window.hallucination_rate > 0.04:
    pagerduty.trigger("AI_SLA_DEGRADATION", workflow=window.workflow_id)
if window.hourly_spend_usd > workflow.budget_cap_usd:
    gateway.enable_degraded_fast_tier(window.workflow_id)
                    """.trimIndent()
                ),
                failureMode = "Silent upstream model updates or PDF template changes degrade accuracy weeks before stakeholders complain.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_mon_1",
                        prompt = "Why run asynchronous 5% online LLM-as-Judge sampling in production?",
                        options = listOf(
                            "To slow down every user response",
                            "To detect faithfulness and quality drift continuously without adding user-facing latency",
                            "To replace unit tests in CI",
                            "To bypass Bedrock IAM"
                        ),
                        correctIndex = 1,
                        explanation = "Out-of-band evaluation tracks live quality trends with zero latency impact on end users."
                    ),
                    QuizQuestion(
                        id = "q_mon_2",
                        prompt = "What is the safest automated response to a runaway agent cost spike?",
                        options = listOf(
                            "Ignore until monthly invoice arrives",
                            "Trigger gateway token cap / degrade gracefully to fast tier or human queue",
                            "Delete the database",
                            "Disable authentication"
                        ),
                        correctIndex = 1,
                        explanation = "Automated gateway circuit breakers protect budgets while preserving safe fallback paths."
                    )
                )
            )
        )
    )

    val trackDpdp = LearningTrack(
        id = "track_dpdp",
        title = "Responsible AI, PII & India DPDP Act 2023",
        tagline = "Engineer privacy-by-design, PII redaction, and DPDP compliance controls.",
        pillar = SkillPillar.RESPONSIBLE_DPDP,
        targetRoleOutcome = "Ship auditable, DPDP Act 2023 compliant enterprise AI systems.",
        modules = listOf(
            LearningModule(
                id = "mod_dpdp_act",
                trackId = "track_dpdp",
                title = "India DPDP Act 2023 for AI Engineers",
                subtitle = "Data Fiduciary duties, consent tokens, purpose limitation & erasure",
                estimatedMinutes = 15,
                keySkills = listOf("DPDP Act 2023", "Data Privacy", "Responsible AI", "Compliance"),
                executiveSummary = "Under India's Digital Personal Data Protection (DPDP) Act 2023, AI teams processing employee, candidate, or customer personal data act for Data Fiduciaries bound by notice, consent, security safeguards, and erasure.",
                architectureNotes = listOf(
                    "Purpose Limitation (Sec 5/6): Tag every AI request with a verified `consent_purpose`\u2014never repurpose payroll KYC data for unrelated model training.",
                    "Reasonable Security Safeguards (Sec 8(5)): Encrypt data at rest/transit, isolate tenants via RLS, and redact raw PII before third-party LLM calls.",
                    "Right to Erasure (Sec 12): Store `principal_id` metadata on every `pgvector` chunk and LangGraph checkpoint so deletion requests purge all derived embeddings."
                ),
                codeSnippet = CodeSnippet(
                    language = "sql",
                    title = "DPDP Sec 12 Deterministic Erasure Across Vector Store",
                    code = """
BEGIN;
DELETE FROM doc_chunks WHERE data_principal_id = $1;
DELETE FROM langgraph_checkpoints WHERE thread_id LIKE ($1 || ':%');
INSERT INTO dpdp_erasure_audit(principal_hash, completed_at) VALUES (sha256($1::bytea), NOW());
COMMIT;
                    """.trimIndent()
                ),
                failureMode = "Embedding employee PII inside unindexed vector blobs with no `data_principal_id` makes DPDP Sec 12 erasure impossible.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_dpdp_1",
                        prompt = "Why must every vector chunk in PostgreSQL store `data_principal_id` and `purpose_id`?",
                        options = listOf(
                            "To increase embedding cosine distance",
                            "To enforce DPDP purpose limitation and execute deterministic Right-to-Erasure deletions",
                            "To bypass consent notices",
                            "To compress JSON strings"
                        ),
                        correctIndex = 1,
                        explanation = "Principal & purpose metadata enable lawful scoping and complete erasure across RAG stores."
                    ),
                    QuizQuestion(
                        id = "q_dpdp_2",
                        prompt = "Does using a cloud LLM API automatically exempt an enterprise Data Fiduciary from DPDP Sec 8 safeguards?",
                        options = listOf(
                            "Yes, vendors assume 100% liability",
                            "No, the Data Fiduciary remains accountable for Data Processor contracts, minimization & security safeguards",
                            "Only if prompts use English",
                            "Only on weekends"
                        ),
                        correctIndex = 1,
                        explanation = "Under DPDP Act 2023, Data Fiduciaries remain accountable for Data Processor safeguards and breaches."
                    )
                )
            ),
            LearningModule(
                id = "mod_pii_vault",
                trackId = "track_dpdp",
                title = "Pre-LLM PII Redaction & Reversible Tokenization",
                subtitle = "Detecting Aadhaar, PAN, IFSC & phone numbers before LLM calls",
                estimatedMinutes = 13,
                keySkills = listOf("PII Protection", "Python", "Responsible AI", "Model Gateway"),
                executiveSummary = "Combine deterministic regex/checksum detectors (PAN, Aadhaar Verhoeff, IFSC) with NER models in your Model Gateway so reversible tokens (`<PAN_1>`) replace raw PII before inference.",
                architectureNotes = listOf(
                    "Replace sensitive values with deterministic session-scoped placeholders (`<PAN_1>`) and rehydrate only in authorized downstream UI/ERP layers.",
                    "Never log unredacted prompts or retrieved snippets into CloudWatch, LangSmith, or analytics lakes.",
                    "Test the PII Lab inside Master AI's Labs tab to inspect live regex + DPDP section mapping!"
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Reversible Gateway Tokenization Pattern",
                    code = """
def tokenize_pii(text: str, vault: dict[str, str]) -> str:
    # Replace Indian PAN / Aadhaar / IFSC with reversible placeholders
    for idx, match in enumerate(PAN_REGEX.finditer(text), start=1):
        token = f"<PAN_{idx}>"
        vault[token] = match.group(0)
        text = text.replace(match.group(0), token, 1)
    return text
                    """.trimIndent()
                ),
                failureMode = "Sending raw Aadhaar/PAN into debug trace logs creates a secondary breach vector even when the LLM response is clean.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_pii_1",
                        prompt = "What is the key benefit of reversible placeholder tokenization (`<PAN_1>`) over destructive masking?",
                        options = listOf(
                            "The LLM reasons over relationships without seeing raw PII, and authorized systems can rehydrate downstream",
                            "It makes the prompt completely unreadable",
                            "It turns off database encryption",
                            "It removes the need for HTTPS"
                        ),
                        correctIndex = 0,
                        explanation = "Reversible tokenization preserves reasoning utility while keeping raw PII inside your secure boundary."
                    ),
                    QuizQuestion(
                        id = "q_pii_2",
                        prompt = "Where must PII scrubbing execute in an enterprise AI architecture?",
                        options = listOf(
                            "Only in CSS styling",
                            "At the AI Gateway BEFORE invoking external or third-party LLM endpoints and before logging",
                            "After saving traces to public logs",
                            "Inside mobile banner ads"
                        ),
                        correctIndex = 1,
                        explanation = "Gateway-level ingress redaction protects both LLM payloads and observability logs."
                    )
                )
            ),
            LearningModule(
                id = "mod_fairness_guardrails",
                trackId = "track_dpdp",
                title = "Responsible AI: Bias Prevention & Auditability",
                subtitle = "Fairness in recruitment/payroll AI and explainable decision trails",
                estimatedMinutes = 12,
                keySkills = listOf("Responsible AI", "Recruitment AI", "Compliance", "AI Solutions"),
                executiveSummary = "In high-impact HR domains (recruitment, onboarding, payroll), AI systems must strip protected attributes, produce verifiable evidence citations, and keep humans in final decision loops.",
                architectureNotes = listOf(
                    "Strip candidate name, gender, age, photo, and pin code before rubric scoring in recruitment copilots.",
                    "Require cited evidence spans for every competency score\u2014never produce opaque numeric rejections.",
                    "Audit model outputs quarterly across demographic subgroups for parity and calibration drift."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Bias-Stripped Recruitment Evidence Packet",
                    code = """
def build_blind_profile(resume: ParsedResume) -> dict:
    return {
        "candidate_ref": hash_id(resume.email),
        "skills": resume.verified_skills,
        "years_relevant_exp": resume.years_relevant_exp,
        "project_summaries": scrub_entities(resume.projects, ["PERSON", "GPE", "DATE_OF_BIRTH"])
    }
                    """.trimIndent()
                ),
                failureMode = "Allowing opaque LLM scoring without blind stripping or human confirmation introduces severe hiring bias and regulatory liability.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_fair_1",
                        prompt = "In an AI recruitment screening workflow, what should the model output to hiring teams?",
                        options = listOf(
                            "An automated rejection email with zero explanation",
                            "Structured skill-by-skill evidence citations for human shortlist review",
                            "A score based on candidate postal code",
                            "Unverified assumptions about personal background"
                        ),
                        correctIndex = 1,
                        explanation = "Explainable evidence packets support fair, accountable human hiring decisions."
                    ),
                    QuizQuestion(
                        id = "q_fair_2",
                        prompt = "Why strip names, photos, and addresses before LLM resume evaluation?",
                        options = listOf(
                            "To reduce proxy demographic bias and uphold Responsible AI + DPDP minimization",
                            "To increase token count",
                            "To prevent JSON parsing",
                            "To bypass unit testing"
                        ),
                        correctIndex = 0,
                        explanation = "Blind feature extraction mitigates proxy bias and minimizes unnecessary personal data exposure."
                    )
                )
            )
        )
    )

    val trackLeadership = LearningTrack(
        id = "track_leadership",
        title = "AI Leadership: 24-Engineer Org & Business ROI",
        tagline = "Lead 24 engineers, re-engineer enterprise processes, and deliver measurable stakeholder ROI.",
        pillar = SkillPillar.AI_LEADERSHIP,
        targetRoleOutcome = "Scale pods, mentor engineers, and align AI delivery with CFO/COO KPIs.",
        modules = listOf(
            LearningModule(
                id = "mod_team_24",
                trackId = "track_leadership",
                title = "Scaling & Mentoring a 24-Engineer AI Organization",
                subtitle = "4 stream-aligned pods, RFC culture, and platform leverage",
                estimatedMinutes = 14,
                keySkills = listOf("Team Leadership (24 Engineers)", "Mentorship", "AI Architecture", "MLOps"),
                executiveSummary = "Managing 24 AI engineers efficiently fails if everyone builds bespoke prompts in silos. Organize into 4 focused pods backed by shared Model Gateway & Eval Platform standards.",
                architectureNotes = listOf(
                    "Pod Topology (24 Eng): 1) AI Platform & Gateway Pod (6), 2) Agentic Workflows Pod (6), 3) RAG & Document Intelligence Pod (6), 4) LLMOps, Evals & Responsible AI Pod (6).",
                    "Institute lightweight 2-page Architecture RFCs covering Threat Model, DPDP Checklist, Eval Thresholds, and Cost-per-Transaction.",
                    "Mentor Staff/Senior ICs through weekly architecture clinics, blameless incident reviews, and clear career rubrics."
                ),
                codeSnippet = CodeSnippet(
                    language = "markdown",
                    title = "AI Engineering RFC Gate Template (24-Eng Standard)",
                    code = """
# AI Solution RFC Checklist
1. Business Baseline: Current manual cycle time & cost/tx
2. Architecture: LangGraph nodes, Bedrock/SageMaker tier, pgvector RLS
3. Eval Gate: Golden dataset size (>=150), faithfulness >= 0.90, P95 latency
4. DPDP & Security: Consent tag, PII vault redaction, HITL escalation threshold
5. FinOps Cap: Projected monthly spend & circuit-breaker limit
                    """.trimIndent()
                ),
                failureMode = "Treating 24 engineers as one flat backlog creates merge bottlenecks, duplicated prompt wrappers, and inconsistent security posture.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_lead_1",
                        prompt = "What prevents 24 AI engineers from rebuilding incompatible LLM wrappers and RAG connectors?",
                        options = listOf(
                            "Banning code reviews",
                            "Stream-aligned pods backed by a shared Platform/Gateway Pod and mandatory RFC/Eval standards",
                            "Assigning all 24 engineers to one single file",
                            "Removing CI/CD pipelines"
                        ),
                        correctIndex = 1,
                        explanation = "Platform leverage + clear RFC/Eval guardrails let 4 pods ship independently without fragmenting architecture."
                    ),
                    QuizQuestion(
                        id = "q_lead_2",
                        prompt = "How should a Lead AI Engineer scale mentorship across 24 engineers?",
                        options = listOf(
                            "Rewrite every PR personally at midnight",
                            "Grow Tech Leads per pod, run architecture design clinics, and codify golden patterns",
                            "Skip 1:1s during delivery sprints",
                            "Avoid documenting system failures"
                        ),
                        correctIndex = 1,
                        explanation = "Multiplying leadership through Pod Leads, design clinics, and reusable blueprints scales cleanly."
                    )
                )
            ),
            LearningModule(
                id = "mod_process_reeng",
                trackId = "track_leadership",
                title = "Re-engineering Payroll, Onboarding & Client Servicing",
                subtitle = "Moving from 'chatbot wrapper' to end-to-end process transformation",
                estimatedMinutes = 13,
                keySkills = listOf("Process Re-engineering", "AI Solutions", "Payroll/Compliance", "Enterprise Ops"),
                executiveSummary = "Slapping a chat box onto broken manual workflows yields low ROI. Re-engineer the process end-to-end: eliminate redundant handoffs, combine deterministic rules with AI reasoning, and measure cycle-time compression.",
                architectureNotes = listOf(
                    "Audit every workflow before coding: keep deterministic math (tax, SLA timers) in SQL/Python and reserve LLMs for unstructured judgment.",
                    "Target high-volume, high-friction steps: Payroll exception triage, Onboarding KYC/IT provisioning, Compliance gap checks, Client SLA drafting.",
                    "Launch in shadow mode -> assisted copilot -> bounded autonomous execution with HITL gates."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Shadow -> Copilot -> Autonomous Rollout Rubric",
                    code = """
ROLLOUT_GATES = {
    "PHASE_1_SHADOW": {"hitl": "100%", "min_accuracy": 0.85, "duration_days": 14},
    "PHASE_2_COPILOT": {"hitl": "DRAFT_REVIEW", "min_accuracy": 0.91, "duration_days": 21},
    "PHASE_3_BOUNDED_AUTO": {"hitl": "EXCEPTION_ONLY", "min_accuracy": 0.95, "cost_cap_ok": True}
}
                    """.trimIndent()
                ),
                failureMode = "Automating a poorly defined process at Day 1 without shadow validation erodes stakeholder trust immediately.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_proc_1",
                        prompt = "Which computations inside a Payroll AI workflow should stay deterministic rather than LLM-generated?",
                        options = listOf(
                            "Summarizing employee email sentiment",
                            "Statutory tax slabs, net pay arithmetic, and ledger totals",
                            "Drafting polite clarification notes",
                            "Classifying ticket topics"
                        ),
                        correctIndex = 1,
                        explanation = "Keep arithmetic and statutory calculations deterministic; use LLMs for unstructured document reasoning."
                    ),
                    QuizQuestion(
                        id = "q_proc_2",
                        prompt = "What is the safest rollout progression for high-volume enterprise workflows?",
                        options = listOf(
                            "Full autonomous write access on Day 1",
                            "Shadow benchmarking -> Assisted Copilot -> Bounded Autonomy with HITL exceptions",
                            "Skip staging environments",
                            "Deploy only on Friday evenings"
                        ),
                        correctIndex = 1,
                        explanation = "Phased graduation builds real baseline metrics and stakeholder confidence."
                    )
                )
            ),
            LearningModule(
                id = "mod_stakeholder_roi",
                trackId = "track_leadership",
                title = "Stakeholder Alignment & Realized Business ROI",
                subtitle = "KPI dashboards: turnaround time, unit cost, and net savings",
                estimatedMinutes = 12,
                keySkills = listOf("Stakeholder Management", "ROI", "Business Outcomes", "AI Strategy"),
                executiveSummary = "Executives fund realized business outcomes\u2014not perplexity scores. Translate technical metrics (RAGAS, P95 latency) into CFO/COO metrics: hours saved, SLA compliance, error reduction, and net run-rate savings.",
                architectureNotes = listOf(
                    "Define baseline KPIs WITH Finance & Ops leaders before kickoff (avg handling time, exception backlog, cost per ticket).",
                    "Report Net Savings = Gross Ops Labor/Error Reduction minus Full AI Run Cost (Bedrock + SageMaker + RDS + Support).",
                    "Use Master AI's Cost & ROI Optimizer Lab to model exact executive business cases."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Executive Quarterly AI Value Scorecard",
                    code = """
quarterly_roi = {
    "workflow": "Payroll & Onboarding Automation",
    "cases_automated": 142_000,
    "turnaround_reduction_pct": 68.4,
    "gross_ops_savings_usd": 195_000,
    "total_ai_infra_cost_usd": 14_800,
    "net_realized_savings_usd": 180_200,
    "dpdp_audit_incidents": 0
}
                    """.trimIndent()
                ),
                failureMode = "Presenting only benchmark F1 scores without tracking realized turnaround time or total cloud run-rate stalls Phase-2 funding.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_roi_1",
                        prompt = "How should an AI Lead calculate Net Realized Savings for executive stakeholders?",
                        options = listOf(
                            "Count total lines of Python written",
                            "Verified operational savings minus full inference, infrastructure, and review costs",
                            "Multiply model parameter count by 100",
                            "Ignore GPU and token costs"
                        ),
                        correctIndex = 1,
                        explanation = "Credible CFO-grade ROI accounts for all inference, hosting, and HITL operational costs."
                    ),
                    QuizQuestion(
                        id = "q_roi_2",
                        prompt = "When should business baseline metrics (AHT, cost per ticket) be locked?",
                        options = listOf(
                            "Six months after launch",
                            "Before engineering build starts, aligned jointly with Ops & Finance stakeholders",
                            "Only if costs exceed budget",
                            "Never\u2014baselines change randomly"
                        ),
                        correctIndex = 1,
                        explanation = "Pre-agreed baselines prevent goalpost shifting and prove objective business impact."
                    )
                )
            )
        )
    )
}
