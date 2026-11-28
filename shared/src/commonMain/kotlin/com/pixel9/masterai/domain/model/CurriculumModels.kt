package com.pixel9.masterai.domain.model

data class CodeSnippet(
    val language: String,
    val title: String,
    val code: String
)

data class QuizQuestion(
    val id: String,
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class LearningModule(
    val id: String,
    val trackId: String,
    val title: String,
    val subtitle: String,
    val estimatedMinutes: Int,
    val keySkills: List<String>,
    val executiveSummary: String,
    val architectureNotes: List<String>,
    val codeSnippet: CodeSnippet,
    val failureMode: String,
    val quiz: List<QuizQuestion>,
    val isProLabBonus: Boolean = false
)

data class LearningTrack(
    val id: String,
    val title: String,
    val tagline: String,
    val pillar: SkillPillar,
    val targetRoleOutcome: String,
    val modules: List<LearningModule>
)

data class TrackProgress(
    val track: LearningTrack,
    val completedCount: Int,
    val totalCount: Int,
    val averageQuizPercent: Int
) {
    val completionFraction: Float
        get() = if (totalCount == 0) 0f else completedCount.toFloat() / totalCount.toFloat()
}

enum class MasteryRank(
    val title: String,
    val minReadinessPercent: Int,
    val summary: String
) {
    AI_PRACTITIONER(
        title = "AI Practitioner",
        minReadinessPercent = 0,
        summary = "Building core LLM, Python, and prompt foundations."
    ),
    AI_SOLUTIONS_ENGINEER(
        title = "AI Solutions Engineer",
        minReadinessPercent = 35,
        summary = "Shipping RAG, pgvector, and AWS Bedrock integrations."
    ),
    SENIOR_AI_ARCHITECT(
        title = "Senior AI Architect",
        minReadinessPercent = 65,
        summary = "Designing LangGraph agents, gateways, evals & DPDP guardrails."
    ),
    PRINCIPAL_AI_LEAD(
        title = "Principal AI Engineering Lead",
        minReadinessPercent = 85,
        summary = "Interview-ready to lead 24+ engineers and enterprise AI ROI."
    );

    companion object {
        fun fromReadiness(percent: Int): MasteryRank =
            entries.lastOrNull { percent >= it.minReadinessPercent } ?: AI_PRACTITIONER
    }
}
