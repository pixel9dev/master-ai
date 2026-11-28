# Master AI — System & Multiplatform Architecture

## 1. Module Dependency Graph

```mermaid
flowchart LR
    androidApp[":androidApp\nMainActivity + Edge-to-Edge Host"] --> shared[":shared\n(KMP Library + Compose UI)"]
    iosApp["iosApp/\n(SwiftUI Host)"] --> shared
    desktop["JVM Desktop Main"] --> shared

    subgraph sharedModules [":shared Source Sets"]
        common["commonMain\nDomain Engines, Curriculum,\nLive Trends, UDF ViewModel,\nMaterial 3 Compose UI"]
        androidMain["androidMain\nOkHttp Ktor, SharedPrefs,\nHTTPS Intent Navigator"]
        iosMain["iosMain\nMainViewController, Darwin Ktor,\nNSUserDefaults"]
        jvmMain["jvmMain\nCIO Ktor, Preferences, Desktop"]
        common --> androidMain
        common --> iosMain
        common --> jvmMain
    end
```

## 2. Domain Engines (`commonMain`)

- **`ReadinessCalculator`**: Weighted readiness calculation across 6 AI Engineer pillars (`GENAI_AGENTS`, `AWS_AI_STACK`, `DATA_POSTGRES`, `MLOPS_EVAL`, `RESPONSIBLE_DPDP`, `AI_LEADERSHIP`), deriving rank progression and competency coverage %.
- **`CostOptimizerEngine`**: Models monthly token inference spend across `FRONTIER_REASONING`, `ROUTED_HYBRID_80_20`, `FAST_DISTILLED`, and `SAGEMAKER_LORA`, applying KV prompt cache discounts, TTFT + decode latency blending, and Net Business Savings.
- **`PiiGuardrailEngine`**: Scans inbound enterprise prompts (bounded at 8,000 chars) for Aadhaar, PAN, IFSC, Email, Mobile (`+91`), and Compensation figures, mapping risks to India's DPDP Act 2023 sections (`Sec 5/6/8/12`) and generating redacted prompts.
- **`ArchitectureBlueprintEngine`**: Generates multi-node LangGraph + AWS (`Bedrock`, `Textract`, `SageMaker`) + PostgreSQL `pgvector` topologies and HITL triggers for Payroll, Compliance, Onboarding, Recruitment, and Client Servicing.
- **`UrlSecurity`**: Enforces strict `https://` scheme and host validation on external research links before intent navigation.
