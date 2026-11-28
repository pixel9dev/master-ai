# Master AI

[![Master AI CI](https://img.shields.io/badge/CI-GitHub%20Actions-2088FF?logo=githubactions&logoColor=white)](docs/ci-workflow.yml)
[![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org/docs/multiplatform.html)
[![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.12.2-4285F4?logo=jetpackcompose&logoColor=white)](https://www.jetbrains.com/lp/compose-multiplatform/)

**Master AI** is an open-source Kotlin Multiplatform (KMP) + Compose Multiplatform application built for **Senior / Lead Artificial Intelligence Engineers**. It teaches and simulates real production architecture across Generative AI, LangGraph autonomous agents, AWS AI services, PostgreSQL `pgvector`, LLMOps evaluation & cost optimization, India DPDP Act 2023 privacy guardrails, and leading a 24-engineer AI delivery organization.

---

## Core AI Engineering Alignment

| AI Engineer Competency | Implemented Inside Master AI |
| :--- | :--- |
| **Generative AI, LLMs, Prompt Engineering, NLP** | Track 1 (`KV Prompt Caching`, `Pydantic Structured Outputs`, `Prompt Injection Defense`, `Model Selection`) |
| **LangChain, LangGraph, Autonomous Agents, Tool Calling, HITL** | Track 2 + **LangGraph & AWS Blueprint Lab** (`PostgresSaver`, bounded cycles, `interrupt()` HITL gates, idempotent TypeScript/Python tool endpoints) |
| **RAG, Document Intelligence, Python, PostgreSQL (`pgvector`), TS/Node.js** | Track 3 (`Hybrid RRF: tsvector + HNSW pgvector`, Row-Level Security, table-preserving OCR chunks) |
| **AWS AI Services (`Amazon Bedrock`, `SageMaker`, `Textract`)** | Track 4 (`Bedrock Converse + Guardrails + PrivateLink`, `SageMaker LoRA + vLLM/Async`, `Textract S3/SNS/SQS`) |
| **Model Gateways, Eval Frameworks, MLOps/LLMOps, Cost/Latency ROI** | Track 5 + **LLM Cost, Latency & ROI Optimizer Lab** (Semantic routing, RAGAS faithfulness CI gates, OpenTelemetry FinOps) |
| **Responsible AI, PII Protection & India DPDP Act 2023** | Track 6 + **DPDP & PII Guardrail Lab** (Live regex scanner for Aadhaar/PAN/IFSC/Phone/CTC, Sec 5/6/8/12 compliance score & prompt redaction) |
| **Enterprise Process Re-engineering (Payroll, Compliance, Onboarding, Recruitment, Client Servicing)** | Blueprint Designer covering all 5 workflows + Shadow -> Copilot -> Bounded Autonomy rollouts |
| **Leading & Mentoring 24 Engineers + Stakeholder ROI** | Track 7 + Interview Matrix (`4 stream-aligned pods`, RFC checklists, CFO/COO net realized savings scorecards) |

---

## Features & Screens

1. **AI Readiness Command Center (`Home`)**
   - Weighted Readiness Gauge across 6 engineering pillars & Rank progression (*AI Practitioner* -> *Principal AI Engineering Lead*).
   - Daily Architecture Scenario + 7 comprehensive tracks (21 modules with Python, SQL `pgvector`, TypeScript, and AWS Boto3 snippets + Mastery Quizzes).
2. **Live AI Trends Radar (`Trends`)**
   - Syncs live papers and engineering discussions via **Ktor** from **Hugging Face Daily Papers** and **Hacker News Algolia**, merged with a curated Enterprise AI Radar and linked directly to learning tracks.
3. **Interactive AI Architect Labs (`Labs`)**
   - **Cost, Latency & ROI Modeler**: Tune daily volume, context tokens, KV cache hit %, and model routing (`Frontier` vs `80/20 Router` vs `Fast Distilled` vs `SageMaker LoRA`) to calculate monthly spend, blended latency, ROI multiple, and annual savings.
   - **LangGraph + AWS Blueprint Designer**: Generates node-by-node graph topologies, `pgvector` schemas, HITL triggers, and failure recovery policies for Payroll, Compliance, Onboarding, Recruitment, and Client Servicing.
   - **DPDP Act 2023 & PII Guardrail Simulator**: Inspects prompts for sensitive Indian & enterprise PII (`Aadhaar`, `PAN`, `IFSC`, `Email`, `Phone`, `CTC`), outputs Gateway-redacted payloads, and scores DPDP controls.
4. **AI Engineer Interview Arena & Competency Matrix (`Interview`)**
   - Live keyskill readiness pills + Core, Senior, and 24-Engineer Lead interview scenarios with evaluation signals, principal-grade model answers, and self-check quizzes.
5. **Portfolio Profile & Theme Switcher (`Profile`)**
   - Shareable Readiness Transcript, Studio Light / Midnight Navy theme toggle, and KMP module overview.

---

## Multiplatform Architecture

- **`:shared`** (`com.android.kotlin.multiplatform.library` + `jvm` + `iosArm64` / `iosSimulatorArm64`)
  - `commonMain`: Pure Kotlin domain engines (`ReadinessCalculator`, `CostOptimizerEngine`, `PiiGuardrailEngine`, `ArchitectureBlueprintEngine`, `UrlSecurity`), curriculum & interview banks, Ktor `TrendsRepository`, UDF `MasterAiViewModel`, and Compose Multiplatform Material 3 UI (`1.12.2`).
  - `androidMain`: Ktor `OkHttp`, `SharedPreferences`, safe HTTPS intent navigator.
  - `iosMain`: `MainViewController()`, Ktor `Darwin`, `NSUserDefaults`.
  - `jvmMain`: Desktop Compose entry point (`DesktopMain.kt`), Ktor `CIO`, `java.util.prefs.Preferences`.
- **`:androidApp`** (`com.android.application`)
  - Edge-to-edge `MainActivity` with dynamic light/dark system bars and `MasterAiApplication`.
- **`iosApp/`**
  - SwiftUI wrapper (`iOSApp.swift`, `ContentView.swift`) embedding `SharedUI`.

See [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) and [SECURITY.md](SECURITY.md) for architecture and security details.

---

## Build & Verification

### Run Shared KMP, Android Host & Unit Tests
```bash
./gradlew :shared:jvmTest :shared:testAndroidHostTest :androidApp:testDebugUnitTest
```

### Run Android Lint & Build Debug / Release APKs
```bash
./gradlew :androidApp:lintDebug :androidApp:assembleDebug :androidApp:assembleRelease
```

### Run Android Instrumented UI Tests (Connected Device / Emulator)
```bash
./gradlew :androidApp:connectedDebugAndroidTest
```

### Run Desktop Preview (JVM)
```bash
./gradlew :shared:jvmRun -DmainClass=com.pixel9.masterai.DesktopMainKt
```
