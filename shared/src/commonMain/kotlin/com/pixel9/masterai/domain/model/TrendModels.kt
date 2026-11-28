package com.pixel9.masterai.domain.model

enum class TrendCategory(val label: String) {
    ALL("All"),
    AGENTS("Agents & LangGraph"),
    AWS_INFRA("AWS & Infra"),
    LLMS_RAG("RAG & Models"),
    MLOPS_EVAL("LLMOps & Eval"),
    DPDP_GOVERNANCE("DPDP & Safety")
}

enum class TrendSourceType(val badge: String) {
    STRATEGIC_RADAR("Radar"),
    HF_DAILY_PAPERS("HF Paper"),
    HN_ENGINEERING("HN Signal")
}

data class AiTrendItem(
    val id: String,
    val title: String,
    val summary: String,
    val category: TrendCategory,
    val sourceType: TrendSourceType,
    val sourceLabel: String,
    val impactScore: Int,
    val publishedLabel: String,
    val whyItMattersForRole: String,
    val actionTags: List<String>,
    val linkedTrackId: String,
    val url: String
)

data class TrendFeedState(
    val items: List<AiTrendItem> = emptyList(),
    val isRefreshing: Boolean = false,
    val lastSyncMessage: String = "Curated Radar ready",
    val liveCount: Int = 0
)
