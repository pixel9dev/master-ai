package com.pixel9.masterai.data.curriculum

import com.pixel9.masterai.domain.model.CodeSnippet
import com.pixel9.masterai.domain.model.LearningModule
import com.pixel9.masterai.domain.model.LearningTrack
import com.pixel9.masterai.domain.model.QuizQuestion
import com.pixel9.masterai.domain.model.SkillPillar

internal object TracksCoreAndAgents {

    val trackGenAi = LearningTrack(
        id = "track_genai",
        title = "GenAI, LLMs & Prompt Engineering",
        tagline = "Master transformer inference economics, structured outputs, and model selection.",
        pillar = SkillPillar.GENAI_AGENTS,
        targetRoleOutcome = "Select optimal LLMs for accuracy, latency, and cost across enterprise tasks.",
        modules = listOf(
            LearningModule(
                id = "mod_llm_economics",
                trackId = "track_genai",
                title = "LLM Inference, KV-Cache & Token Economics",
                subtitle = "Prefill vs decode latency, quantization, and cost modeling",
                estimatedMinutes = 12,
                keySkills = listOf("LLMs", "Generative AI", "AI Algorithms", "Cost Optimization"),
                executiveSummary = "Production AI leaders optimize two distinct phases: compute-bound prefill (TTFT) and memory-bandwidth-bound decode (TPOT). Prompt caching and model routing slash 60-80% of spend.",
                architectureNotes = listOf(
                    "Keep stable system prompts and tool definitions at the prefix to maximize KV prompt cache hits (~90% input discount).",
                    "Separate TTFT-sensitive chat workloads from batch extraction pipelines where throughput matters more than single-stream latency.",
                    "Quantizing open-weight models (FP8 / AWQ INT4) on SageMaker lowers VRAM footprint without sacrificing structured extraction quality."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Prompt-Cache-Friendly Message Ordering",
                    code = """
# Put static policy & schemas FIRST so provider KV-cache reuses prefill
messages = [
    {"role": "system", "content": [
        {"type": "text", "text": ENTERPRISE_POLICY_V4, "cache_control": {"type": "ephemeral"}},
        {"type": "text", "text": TOOL_JSON_SCHEMAS}
    ]},
    {"role": "user", "content": f"Ticket #{ticket_id}: {sanitized_query}"}
]
                    """.trimIndent()
                ),
                failureMode = "Placing dynamic timestamps or user IDs at line 1 of the system prompt invalidates 100% of KV prompt cache hits.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_llm_1",
                        prompt = "Which LLM generation phase dominates Time-To-First-Token (TTFT) for long RAG contexts?",
                        options = listOf(
                            "Decode phase (autoregressive token-by-token generation)",
                            "Prefill phase (parallel prompt attention computation)",
                            "Tokenizer byte-pair encoding only",
                            "JSON schema post-validation"
                        ),
                        correctIndex = 1,
                        explanation = "Prefill processes all input tokens in parallel and scales with context length, directly determining TTFT."
                    ),
                    QuizQuestion(
                        id = "q_llm_2",
                        prompt = "Why should volatile variables (current timestamp, trace ID) appear AFTER static system instructions?",
                        options = listOf(
                            "To bypass Bedrock content filters",
                            "To preserve prefix matching for KV-cache / prompt caching",
                            "Because JSON forbids timestamps in system prompts",
                            "To increase output token limits"
                        ),
                        correctIndex = 1,
                        explanation = "Prompt caching relies on exact token-prefix matching; any early mutation busts the entire cache."
                    )
                )
            ),
            LearningModule(
                id = "mod_prompt_structured",
                trackId = "track_genai",
                title = "Structured Outputs, Tool Schemas & Prompt Defense",
                subtitle = "Zero-parse-error Pydantic contracts and prompt injection defense",
                estimatedMinutes = 14,
                keySkills = listOf("Prompt Engineering", "NLP", "Python", "Responsible AI"),
                executiveSummary = "Enterprise apps cannot parse brittle prose. Use constrained JSON schema decoding, strict Pydantic validation, and delimiter isolation to defend against indirect prompt injection.",
                architectureNotes = listOf(
                    "Prefer native `tool_use` / `response_format` structured decoding over regex extraction from Markdown.",
                    "Include an explicit `confidence: float` and `missing_fields: list[str]` field so workflows escalate cleanly instead of hallucinating.",
                    "Separate untrusted OCR/email text inside XML tags (`<untrusted_doc>`) and validate tool calls against RBAC allowlists."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Pydantic Structured Output Contract",
                    code = """
from pydantic import BaseModel, Field

class PayrollDecision(BaseModel):
    category: str = Field(description="TAX_PROOF | OVERTIME | REIMBURSEMENT")
    requires_human_review: bool
    confidence: float = Field(ge=0.0, le=1.0)
    policy_citations: list[str]
    rationale: str

structured_llm = llm.with_structured_output(PayrollDecision, strict=True)
                    """.trimIndent()
                ),
                failureMode = "Letting retrieved PDF text invoke arbitrary SQL or HTTP tools without parameter schema + RBAC checks causes indirect prompt injection.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_prompt_1",
                        prompt = "What is the most reliable way to enforce strict machine-readable output from an LLM in production?",
                        options = listOf(
                            "Ask politely in ALL CAPS to return valid JSON",
                            "Constrained tool/schema decoding + Pydantic validation with retry",
                            "Use regex string splitting on triple backticks",
                            "Increase temperature to 1.2 for richer formatting"
                        ),
                        correctIndex = 1,
                        explanation = "Constrained schema decoding paired with Pydantic validation guarantees type-safe outputs."
                    ),
                    QuizQuestion(
                        id = "q_prompt_2",
                        prompt = "How should untrusted user/document text be protected against indirect prompt injection?",
                        options = listOf(
                            "Trust retrieved documents since they come from S3",
                            "Isolate data delimiters, strip system overrides, and enforce tool RBAC",
                            "Convert the prompt to uppercase",
                            "Disable streaming responses"
                        ),
                        correctIndex = 1,
                        explanation = "Defense in depth isolates untrusted text and validates every tool invocation against caller permissions."
                    )
                )
            ),
            LearningModule(
                id = "mod_model_selection",
                trackId = "track_genai",
                title = "Model Selection & Routing: Accuracy vs Latency vs Cost",
                subtitle = "Golden benchmarks and confidence-cascaded routing",
                estimatedMinutes = 11,
                keySkills = listOf("Generative AI", "LLMs", "Model Optimization", "ROI"),
                executiveSummary = "Sending every classification or FAQ query to a flagship reasoning model burns 5x-12x budget unnecessarily. A confidence-cascaded model router unlocks massive ROI.",
                architectureNotes = listOf(
                    "Tier 1 (80% traffic): Fast distilled models (Haiku / Nova Lite) handle triage, entity extraction, and simple RAG.",
                    "Tier 2 (20% traffic): Frontier reasoning models handle multi-document policy reconciliation and complex synthesis.",
                    "Track Accuracy-per-Dollar on a 200-sample golden set before promoting any model change."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Semantic Complexity Router",
                    code = """
def route_model(intent: str, doc_tokens: int, risk_tier: str) -> str:
    if risk_tier == "COMPLIANCE_CRITICAL" or doc_tokens > 18_000:
        return "bedrock/anthropic.claude-sonnet-4"
    if intent in {"GREETING", "STATUS_CHECK", "TICKET_TAGGING"}:
        return "bedrock/amazon.nova-lite"
    return "bedrock/anthropic.claude-haiku"
                    """.trimIndent()
                ),
                failureMode = "Routing purely on token count misses short-but-high-stakes compliance queries requiring frontier reasoning.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_sel_1",
                        prompt = "What best characterizes a tiered semantic model router?",
                        options = listOf(
                            "Always picks the largest model regardless of task",
                            "Routes routine intents to fast low-cost models and escalates complex/high-risk tasks",
                            "Randomly load-balances across providers",
                            "Trains a new LLM per HTTP request"
                        ),
                        correctIndex = 1,
                        explanation = "Cascaded routing achieves near-frontier accuracy at a fraction of average cost and latency."
                    ),
                    QuizQuestion(
                        id = "q_sel_2",
                        prompt = "Which metric best guides business-aligned model selection?",
                        options = listOf(
                            "Parameter count alone",
                            "Task accuracy vs P95 latency vs cost per resolved workflow",
                            "Model release date",
                            "Context window maximum size"
                        ),
                        correctIndex = 1,
                        explanation = "Enterprise AI selection balances evaluation accuracy, SLA latency, and unit economics."
                    )
                )
            )
        )
    )

    val trackAgents = LearningTrack(
        id = "track_agents",
        title = "Autonomous Agents: LangChain & LangGraph",
        tagline = "Build stateful cyclic workflows, reliable tool calling, and human-in-the-loop gates.",
        pillar = SkillPillar.GENAI_AGENTS,
        targetRoleOutcome = "Design production multi-agent graphs with Postgres persistence and HITL.",
        modules = listOf(
            LearningModule(
                id = "mod_langgraph_state",
                trackId = "track_agents",
                title = "Stateful LangGraph Workflows & Postgres Checkpointing",
                subtitle = "Directed cyclic graphs, reducers, and crash recovery",
                estimatedMinutes = 16,
                keySkills = listOf("LangGraph", "LangChain", "Python", "PostgreSQL"),
                executiveSummary = "Linear chains break in real enterprise ops. LangGraph models typed state transitions with cycles, bounded retries, and PostgresSaver durability so agents survive restarts and human pauses.",
                architectureNotes = listOf(
                    "Model graph state as an explicit TypedDict / Pydantic schema with `Annotated` list reducers for message history.",
                    "Always enforce `max_steps` / recursion limits and deterministic stop conditions on self-correction loops.",
                    "Use `PostgresSaver` checkpointer keyed by `thread_id` so multi-day onboarding or payroll approvals resume cleanly."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "LangGraph Typed State & Bounded Loop",
                    code = """
from typing import Annotated, TypedDict
from langgraph.graph import StateGraph, END
from langgraph.graph.message import add_messages

class AgentState(TypedDict):
    messages: Annotated[list, add_messages]
    retry_count: int
    verdict: str

def route_after_eval(state: AgentState) -> str:
    if state["verdict"] == "PASS" or state["retry_count"] >= 2:
        return "human_gate" if state["verdict"] != "PASS" else END
    return "revise_draft"
                    """.trimIndent()
                ),
                failureMode = "Unbounded cyclic loops without `retry_count` caps cause runaway token spend and infinite tool calls.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_lg_1",
                        prompt = "Why does production LangGraph use `PostgresSaver` instead of in-memory checkpointing?",
                        options = listOf(
                            "To speed up GPU matrix multiplication",
                            "To persist graph state across pod restarts and pause/resume for human approvals",
                            "To replace vector embeddings",
                            "To bypass API rate limits"
                        ),
                        correctIndex = 1,
                        explanation = "Persistent Postgres checkpoints preserve exact graph state across horizontal scaling and async HITL pauses."
                    ),
                    QuizQuestion(
                        id = "q_lg_2",
                        prompt = "What prevents infinite token-burning loops in an agentic reflection graph?",
                        options = listOf(
                            "Increasing temperature to 1.0",
                            "Explicit `retry_count` state bounds and deterministic escalation edges",
                            "Disabling structured outputs",
                            "Removing conditional edges"
                        ),
                        correctIndex = 1,
                        explanation = "Bounded retries plus deterministic escalation to human review cap both latency and cost."
                    )
                )
            ),
            LearningModule(
                id = "mod_tool_calling",
                trackId = "track_agents",
                title = "Production Tool Calling & Idempotent Enterprise APIs",
                subtitle = "Typed tools, dry-run validation, and compensating rollbacks",
                estimatedMinutes = 14,
                keySkills = listOf("LangChain", "Tool Calling", "REST APIs", "TypeScript/Node.js"),
                executiveSummary = "Giving an LLM write access to HRIS, payroll, or CRM APIs requires idempotency keys, strict Zod/Pydantic schemas, and scoped user-context credentials.",
                architectureNotes = listOf(
                    "Bind caller identity from JWT session context\u2014never let the LLM pass `employee_id` or `tenant_id` as free text.",
                    "Separate read-only lookup tools from mutating tools; route mutations through confirmation or idempotency keys.",
                    "Return compact, structured tool errors (`code`, `hint`) so the agent self-corrects cleanly instead of crashing."
                ),
                codeSnippet = CodeSnippet(
                    language = "typescript",
                    title = "Idempotent Node.js/TS Enterprise Tool Endpoint",
                    code = """
// TypeScript tool bridge invoked by LangGraph ToolNode
app.post("/tools/payroll/create-adjustment", requireScope("payroll:write"), async (req, res) => {
  const { idempotencyKey, employeeId, amountInr, reason } = AdjustmentSchema.parse(req.body);
  const existing = await pg.query("SELECT id FROM adjustments WHERE idempotency_key = $1", [idempotencyKey]);
  if (existing.rowCount > 0) return res.json({ status: "ALREADY_APPLIED", id: existing.rows[0].id });
  const created = await applyAdjustment({ idempotencyKey, employeeId, amountInr, reason });
  return res.status(201).json({ status: "PENDING_APPROVAL", id: created.id });
});
                    """.trimIndent()
                ),
                failureMode = "Retrying a non-idempotent payout or ticket-creation tool after a network timeout duplicates enterprise transactions.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_tool_1",
                        prompt = "Where should `tenant_id` and caller authorization come from during LLM tool execution?",
                        options = listOf(
                            "Extracted by the LLM from chat text",
                            "Injected server-side from verified auth/JWT context",
                            "Stored in a public client cookie",
                            "Guessed by the embedding model"
                        ),
                        correctIndex = 1,
                        explanation = "Never trust LLM-generated identity parameters; bind auth context server-side to prevent privilege escalation."
                    ),
                    QuizQuestion(
                        id = "q_tool_2",
                        prompt = "Why must mutating agent tools require idempotency keys?",
                        options = listOf(
                            "To make prompts shorter",
                            "To prevent duplicate writes when LangGraph/HTTP retries after timeouts",
                            "To compress JSON payloads",
                            "To disable PostgreSQL transactions"
                        ),
                        correctIndex = 1,
                        explanation = "Idempotency keys make retries safe across distributed agent tool invocations."
                    )
                )
            ),
            LearningModule(
                id = "mod_hitl_supervisor",
                trackId = "track_agents",
                title = "Multi-Agent Supervisors & Human-in-the-Loop Gates",
                subtitle = "Interrupts, confidence thresholds, and SLA escalation",
                estimatedMinutes = 15,
                keySkills = listOf("LangGraph", "AI Agents", "Human-in-the-Loop", "AI Solutions"),
                executiveSummary = "Enterprise autonomy is earned gradually: start with supervisor routing, interrupt before high-impact side effects, and log human edits as gold-standard eval/fine-tuning data.",
                architectureNotes = listOf(
                    "Use `interrupt()` / `interrupt_before` before ERP commits, offer letters, or client refunds.",
                    "Keep multi-agent subgraphs focused (3-6 well-defined tools per specialist) to avoid tool-selection confusion.",
                    "Capture every human override to continuously calibrate confidence thresholds and expand regression suites."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "LangGraph Interrupt Gate for Payroll Release",
                    code = """
from langgraph.types import interrupt

def payroll_release_node(state: dict) -> dict:
    if state["variance_inr"] > 10_000 or state["faithfulness"] < 0.88:
        approval = interrupt({
            "action": "RELEASE_PAYROLL_EXCEPTION",
            "variance_inr": state["variance_inr"],
            "evidence": state["citations"]
        })
        if not approval.get("approved"):
            return {"status": "REJECTED_BY_FINANCE"}
    return {"status": "APPROVED_FOR_ERP"}
                    """.trimIndent()
                ),
                failureMode = "Giving one monolithic agent 35 tools degrades tool-choice accuracy and complicates permission auditing.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_hitl_1",
                        prompt = "What is the biggest reliability advantage of a Supervisor + Specialist subgraph architecture?",
                        options = listOf(
                            "It eliminates the need for databases",
                            "Each specialist handles a small, scoped toolset and clear domain contract",
                            "It removes all latency from LLM calls",
                            "It automatically passes DPDP audits without code"
                        ),
                        correctIndex = 1,
                        explanation = "Narrowly scoped specialist nodes dramatically improve tool-calling precision and maintainability."
                    ),
                    QuizQuestion(
                        id = "q_hitl_2",
                        prompt = "What happens to human reviewer corrections in a mature HITL loop?",
                        options = listOf(
                            "They are discarded immediately",
                            "They become golden evaluation cases and calibration feedback",
                            "They bypass all logging",
                            "They disable automated tests"
                        ),
                        correctIndex = 1,
                        explanation = "Human corrections form a high-signal flywheel for golden eval datasets and threshold tuning."
                    )
                )
            )
        )
    )

    val trackRagPostgres = LearningTrack(
        id = "track_rag_pg",
        title = "Enterprise RAG, Docs & PostgreSQL pgvector",
        tagline = "Build hybrid retrieval, HNSW vector indexes, and Document Intelligence pipelines.",
        pillar = SkillPillar.DATA_POSTGRES,
        targetRoleOutcome = "Unify relational SQL RBAC and dense vector search inside PostgreSQL.",
        modules = listOf(
            LearningModule(
                id = "mod_hybrid_rag",
                trackId = "track_rag_pg",
                title = "Hybrid RAG, Reciprocal Rank Fusion & Reranking",
                subtitle = "Combining dense vectors with BM25/tsvector and cross-encoders",
                estimatedMinutes = 14,
                keySkills = listOf("RAG", "NLP", "PostgreSQL", "AI Algorithms"),
                executiveSummary = "Pure cosine similarity fails on exact SKU codes, section numbers (DPDP Sec 8), and employee IDs. Hybrid search (BM25 + Dense Vector + Reranker) is the enterprise baseline.",
                architectureNotes = listOf(
                    "Use Reciprocal Rank Fusion (RRF) to merge sparse lexical matches (`ts_rank_cd`) with dense vector similarity.",
                    "Retrieve top-40 candidates cheaply, then cross-encode rerank down to top-6 high-precision chunks before prompting.",
                    "Use structure-aware chunking (headers, tables preserved as Markdown/HTML) rather than naive fixed character splits."
                ),
                codeSnippet = CodeSnippet(
                    language = "sql",
                    title = "PostgreSQL Hybrid RRF Query (tsvector + pgvector)",
                    code = """
WITH semantic AS (
  SELECT id, ROW_NUMBER() OVER (ORDER BY embedding <=> $1) AS r
  FROM policy_chunks WHERE tenant_id = $3 LIMIT 40
),
lexical AS (
  SELECT id, ROW_NUMBER() OVER (ORDER BY ts_rank_cd(tsv, plainto_tsquery($2)) DESC) AS r
  FROM policy_chunks WHERE tenant_id = $3 AND tsv @@ plainto_tsquery($2) LIMIT 40
)
SELECT c.id, c.content,
       COALESCE(1.0 / (60 + s.r), 0) + COALESCE(1.0 / (60 + l.r), 0) AS rrf_score
FROM policy_chunks c
LEFT JOIN semantic s ON c.id = s.id
LEFT JOIN lexical l ON c.id = l.id
WHERE s.id IS NOT NULL OR l.id IS NOT NULL
ORDER BY rrf_score DESC LIMIT 8;
                    """.trimIndent()
                ),
                failureMode = "Splitting financial or compliance tables across arbitrary 500-token boundaries severs column headers from numbers.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_rag_1",
                        prompt = "Why does enterprise RAG pair vector similarity with PostgreSQL `tsvector` lexical search?",
                        options = listOf(
                            "To double storage costs intentionally",
                            "Vector search captures semantics while lexical search catches exact IDs, codes & statutory sections",
                            "Because pgvector cannot filter by tenant_id",
                            "To avoid chunking documents"
                        ),
                        correctIndex = 1,
                        explanation = "Hybrid search combines semantic recall with exact token precision for identifiers and policy codes."
                    ),
                    QuizQuestion(
                        id = "q_rag_2",
                        prompt = "What role does a Cross-Encoder Reranker play in RAG?",
                        options = listOf(
                            "Generates user login tokens",
                            "Jointly scores query-chunk pairs on top-K candidates for higher top-6 precision",
                            "Replaces PostgreSQL indexes",
                            "Compresses PNG images"
                        ),
                        correctIndex = 1,
                        explanation = "Cross-encoders jointly attend over query + document text, sharply boosting relevance of the final context window."
                    )
                )
            ),
            LearningModule(
                id = "mod_pgvector_scale",
                trackId = "track_rag_pg",
                title = "PostgreSQL pgvector Indexing, RLS & Iterative Scans",
                subtitle = "HNSW tuning, tenant isolation, and ACID vector updates",
                estimatedMinutes = 15,
                keySkills = listOf("PostgreSQL", "Python", "REST APIs", "Responsible AI"),
                executiveSummary = "Running PostgreSQL with `pgvector` keeps permissions, transactional state, and embeddings in one ACID store\u2014eliminating sync drift between relational DBs and external vector silos.",
                architectureNotes = listOf(
                    "Prefer `HNSW` (`m=16, ef_construction=64`) over `IVFFlat` for zero-retraining incremental inserts and superior recall.",
                    "Apply PostgreSQL Row-Level Security (RLS) on `tenant_id` / `department_scope` so unauthorized chunks never enter context.",
                    "Watch post-filter recall starvation: enable pgvector iterative index scans or partition by tenant for selective filters."
                ),
                codeSnippet = CodeSnippet(
                    language = "sql",
                    title = "pgvector HNSW Index + Row-Level Security",
                    code = """
CREATE TABLE doc_chunks (
  id UUID PRIMARY KEY,
  tenant_id UUID NOT NULL,
  embedding vector(1024) NOT NULL,
  content TEXT NOT NULL
);
CREATE INDEX idx_chunks_hnsw ON doc_chunks USING hnsw (embedding vector_cosine_ops)
  WITH (m = 16, ef_construction = 64);
ALTER TABLE doc_chunks ENABLE ROW LEVEL SECURITY;
CREATE POLICY tenant_isolation ON doc_chunks
  USING (tenant_id = current_setting('app.tenant_id')::uuid);
                    """.trimIndent()
                ),
                failureMode = "Filtering a global HNSW index by a small tenant (`1%` of rows) without iterative scan or partitioning returns fewer than K rows.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_pg_1",
                        prompt = "Why is HNSW generally preferred over IVFFlat in dynamic enterprise RAG tables?",
                        options = listOf(
                            "HNSW requires no training step and preserves recall under continuous inserts/updates",
                            "IVFFlat doesn't support cosine similarity",
                            "HNSW stores text without vectors",
                            "HNSW automatically translates languages"
                        ),
                        correctIndex = 0,
                        explanation = "HNSW builds an incremental graph structure without centroid retraining as data changes."
                    ),
                    QuizQuestion(
                        id = "q_pg_2",
                        prompt = "What happens when `WHERE tenant_id = ...` matches only 0.5% of rows during standard top-40 HNSW lookup?",
                        options = listOf(
                            "PostgreSQL crashes",
                            "Post-filtering can starve results and return far fewer than K relevant chunks",
                            "Recall automatically hits 100%",
                            "Embedding dimensions double"
                        ),
                        correctIndex = 1,
                        explanation = "Selective metadata predicates require iterative HNSW scans, partial indexes, or tenant partitioning."
                    )
                )
            ),
            LearningModule(
                id = "mod_doc_intelligence",
                trackId = "track_rag_pg",
                title = "Document Intelligence: Tables, Forms & Confidence Routing",
                subtitle = "Parsing invoices, payslips, and multi-column compliance PDFs",
                estimatedMinutes = 13,
                keySkills = listOf("Document Intelligence", "Python", "Textract", "RAG"),
                executiveSummary = "Enterprise processes (payroll, onboarding, compliance) run on messy scans, merged table cells, and signatures\u2014not clean Markdown. Preserve layout geometry during extraction.",
                architectureNotes = listOf(
                    "Extract key-value pairs and table grids explicitly instead of flattening multi-column PDFs into garbled reading order.",
                    "Attach page number, bounding box, and OCR confidence score as chunk metadata for clickable audit citations.",
                    "Auto-route scans with confidence < 85% or handwritten annotations to human verification queues."
                ),
                codeSnippet = CodeSnippet(
                    language = "python",
                    title = "Table-Preserving Document Chunk Metadata",
                    code = """
chunk_record = {
    "doc_id": doc_id,
    "page_number": block.page,
    "block_type": "TABLE_ROW",
    "ocr_confidence": round(block.confidence, 3),
    "markdown_table": render_table_markdown(block.cells),
    "needs_human_ocr_check": block.confidence < 0.85
}
                    """.trimIndent()
                ),
                failureMode = "Flattening two-column contracts or payslip tables line-by-line corrupts numbers across unrelated columns.",
                quiz = listOf(
                    QuizQuestion(
                        id = "q_doc_1",
                        prompt = "How should complex payslip or invoice tables be stored for LLM/RAG consumption?",
                        options = listOf(
                            "Strip all whitespace into one giant line",
                            "Preserve row/column structure as Markdown/JSON with page & confidence metadata",
                            "Discard numbers and keep headings only",
                            "Convert text into base64 inside the prompt"
                        ),
                        correctIndex = 1,
                        explanation = "Structured Markdown/JSON preserves column alignment and prevents numerical cross-talk."
                    ),
                    QuizQuestion(
                        id = "q_doc_2",
                        prompt = "What should trigger an automatic OCR human-review flag?",
                        options = listOf(
                            "Every PDF over 2 pages",
                            "Low field-level OCR confidence or mismatched arithmetic totals",
                            "Any uppercase character",
                            "Using UTF-8 encoding"
                        ),
                        correctIndex = 1,
                        explanation = "Confidence thresholds combined with deterministic total checks catch noisy scans before downstream automation."
                    )
                )
            )
        )
    )
}
