package com.pixel9.masterai.data.trends

import com.pixel9.masterai.domain.engine.UrlSecurity
import com.pixel9.masterai.domain.model.AiTrendItem
import com.pixel9.masterai.domain.model.TrendCategory
import com.pixel9.masterai.domain.model.TrendFeedState
import com.pixel9.masterai.domain.model.TrendSourceType
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsText
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
private data class HfDailyPaperResponse(
    val paper: HfPaperDto? = null,
    val title: String? = null,
    val summary: String? = null,
    val publishedAt: String? = null
)

@Serializable
private data class HfPaperDto(
    val id: String = "",
    val title: String = "",
    val summary: String = "",
    @SerialName("ai_summary") val aiSummary: String? = null,
    @SerialName("ai_keywords") val aiKeywords: List<String> = emptyList(),
    val upvotes: Int = 0
)

@Serializable
private data class HnSearchResponse(
    val hits: List<HnHitDto> = emptyList()
)

@Serializable
private data class HnHitDto(
    val objectID: String = "",
    val title: String? = null,
    val url: String? = null,
    val points: Int? = null,
    @SerialName("created_at") val createdAt: String? = null
)

/**
 * Combines curated AI Engineer radar signals with live Hugging Face Daily Papers & Hacker News AI feeds.
 */
class TrendsRepository(
    private val httpClient: HttpClient
) {
    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    fun initialRadarState(): TrendFeedState = TrendFeedState(
        items = CuratedTrendsBank.strategicTrends,
        isRefreshing = false,
        lastSyncMessage = "Curated Enterprise Radar loaded (${CuratedTrendsBank.strategicTrends.size} core trends)",
        liveCount = 0
    )

    suspend fun refreshTrends(limit: Int = 8): TrendFeedState = coroutineScope {
        val safeLimit = limit.coerceIn(3, 20)
        val hfDeferred = async { runCatching { fetchHuggingFacePapers(safeLimit) }.getOrDefault(emptyList()) }
        val hnDeferred = async { runCatching { fetchHackerNewsSignals(safeLimit) }.getOrDefault(emptyList()) }

        val hfItems = hfDeferred.await()
        val hnItems = hnDeferred.await()
        val liveItems = (hfItems + hnItems).distinctBy { it.title.lowercase() }

        val combined = CuratedTrendsBank.strategicTrends + liveItems
        val statusMsg = if (liveItems.isNotEmpty()) {
            "Synced ${liveItems.size} live AI trends (HuggingFace + HN) + ${CuratedTrendsBank.strategicTrends.size} radar briefs"
        } else {
            "Offline or rate-limited — showing curated Enterprise AI Radar"
        }

        TrendFeedState(
            items = combined,
            isRefreshing = false,
            lastSyncMessage = statusMsg,
            liveCount = liveItems.size
        )
    }

    private suspend fun fetchHuggingFacePapers(limit: Int): List<AiTrendItem> {
        val raw = httpClient.get("https://huggingface.co/api/daily_papers?limit=$limit").bodyAsText()
        val dtos = json.decodeFromString<List<HfDailyPaperResponse>>(raw)
        return dtos.mapNotNull { entry ->
            val paper = entry.paper ?: return@mapNotNull null
            val title = (entry.title ?: paper.title).trim()
            if (title.isBlank()) return@mapNotNull null
            val summaryText = (paper.aiSummary ?: entry.summary ?: paper.summary).trim()
            val category = classifyCategory("$title $summaryText ${paper.aiKeywords.joinToString(" ")}")
            AiTrendItem(
                id = "hf_${paper.id.ifBlank { title.hashCode().toString() }}",
                title = title,
                summary = summaryText.take(260) + if (summaryText.length > 260) "..." else "",
                category = category,
                sourceType = TrendSourceType.HF_DAILY_PAPERS,
                sourceLabel = "Hugging Face Papers",
                impactScore = (75 + paper.upvotes).coerceIn(72, 97),
                publishedLabel = entry.publishedAt?.take(10) ?: "Today",
                whyItMattersForRole = mapWhyItMatters(category),
                actionTags = paper.aiKeywords.take(3).ifEmpty { listOf("Research", category.label) },
                linkedTrackId = mapTrackId(category),
                url = if (paper.id.isNotBlank()) "https://huggingface.co/papers/${paper.id}" else "https://huggingface.co/papers"
            )
        }
    }

    private suspend fun fetchHackerNewsSignals(limit: Int): List<AiTrendItem> {
        val raw = httpClient.get(
            "https://hn.algolia.com/api/v1/search?query=LLM+agent+RAG+pgvector&tags=story&hitsPerPage=$limit"
        ).bodyAsText()
        val response = json.decodeFromString<HnSearchResponse>(raw)
        return response.hits.mapNotNull { hit ->
            val title = hit.title?.trim().orEmpty()
            if (title.isBlank()) return@mapNotNull null
            val category = classifyCategory(title)
            val points = hit.points ?: 15
            AiTrendItem(
                id = "hn_${hit.objectID}",
                title = title,
                summary = "Community engineering discussion ($points pts) covering applied LLM architecture, tooling, or production lessons.",
                category = category,
                sourceType = TrendSourceType.HN_ENGINEERING,
                sourceLabel = "HN Engineering",
                impactScore = (70 + (points / 4)).coerceIn(70, 95),
                publishedLabel = hit.createdAt?.take(10) ?: "Recent",
                whyItMattersForRole = mapWhyItMatters(category),
                actionTags = listOf("Industry Signal", "$points pts"),
                linkedTrackId = mapTrackId(category),
                url = UrlSecurity.sanitizeHttpsUrlOrNull(hit.url.orEmpty())
                    ?: "https://news.ycombinator.com/item?id=${hit.objectID}"
            )
        }
    }

    internal fun classifyCategory(text: String): TrendCategory {
        val lower = text.lowercase()
        return when {
            lower.contains("privacy") || lower.contains("dpdp") || lower.contains("pii") || lower.contains("safety") || lower.contains("guardrail") ->
                TrendCategory.DPDP_GOVERNANCE
            lower.contains("agent") || lower.contains("langgraph") || lower.contains("tool") || lower.contains("workflow") ->
                TrendCategory.AGENTS
            lower.contains("aws") || lower.contains("bedrock") || lower.contains("sagemaker") || lower.contains("textract") ->
                TrendCategory.AWS_INFRA
            lower.contains("eval") || lower.contains("latency") || lower.contains("cache") || lower.contains("quant") || lower.contains("gateway") || lower.contains("mlops") ->
                TrendCategory.MLOPS_EVAL
            else -> TrendCategory.LLMS_RAG
        }
    }

    private fun mapTrackId(category: TrendCategory): String = when (category) {
        TrendCategory.AGENTS -> "track_agents"
        TrendCategory.AWS_INFRA -> "track_aws"
        TrendCategory.LLMS_RAG -> "track_rag_pg"
        TrendCategory.MLOPS_EVAL -> "track_llmops"
        TrendCategory.DPDP_GOVERNANCE -> "track_dpdp"
        TrendCategory.ALL -> "track_genai"
    }

    private fun mapWhyItMatters(category: TrendCategory): String = when (category) {
        TrendCategory.AGENTS -> "Keep agentic orchestration, tool calling, and memory design up to date for interviews & production builds."
        TrendCategory.AWS_INFRA -> "Directly relevant to Bedrock, SageMaker, and Textract enterprise deployment decisions."
        TrendCategory.LLMS_RAG -> "Informs chunking, hybrid retrieval, and vector database optimization choices."
        TrendCategory.MLOPS_EVAL -> "Helps benchmark inference latency, evaluation reliability, and unit cost economics."
        TrendCategory.DPDP_GOVERNANCE -> "Strengthens privacy controls, guardrail architecture, and DPDP compliance readiness."
        TrendCategory.ALL -> "Broadens core Generative AI and ML engineering fluency."
    }
}
