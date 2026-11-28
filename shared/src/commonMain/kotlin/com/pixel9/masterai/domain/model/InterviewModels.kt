package com.pixel9.masterai.domain.model

enum class InterviewDifficulty(val label: String) {
    CORE("Core AI Eng"),
    SENIOR("Senior Architect"),
    LEAD_24_ENG("AI Lead (24+ Eng)")
}

data class InterviewQuestion(
    val id: String,
    val pillar: SkillPillar,
    val difficulty: InterviewDifficulty,
    val question: String,
    val contextPrompt: String,
    val keySignals: List<String>,
    val modelAnswer: String,
    val selfCheckQuestion: String,
    val selfCheckOptions: List<String>,
    val selfCheckCorrectIndex: Int
)

data class JdSkillCoverage(
    val skillName: String,
    val pillar: SkillPillar,
    val masteryPercent: Int,
    val isReady: Boolean
)
