package com.pixel9.masterai.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProgressState(
    val completedModuleIds: Set<String> = emptySet(),
    val quizBestScores: Map<String, Int> = emptyMap(),
    val bookmarkedTrendIds: Set<String> = emptySet(),
    val unlockedProLabIds: Set<String> = emptySet(),
    val answeredInterviewIds: Set<String> = emptySet(),
    val dpdpControlIds: Set<String> = setOf("dpdp_consent", "dpdp_redaction"),
    val xp: Int = 0,
    val streakDays: Int = 1,
    val dailyChallengeSolved: Boolean = false,
    val darkThemeEnabled: Boolean = false
)
