package com.pixel9.masterai.domain.engine

import com.pixel9.masterai.domain.model.JdSkillCoverage
import com.pixel9.masterai.domain.model.LearningTrack
import com.pixel9.masterai.domain.model.MasteryRank
import com.pixel9.masterai.domain.model.SkillPillar
import com.pixel9.masterai.domain.model.TrackProgress
import com.pixel9.masterai.domain.model.UserProgressState
import kotlin.math.roundToInt

data class ReadinessSnapshot(
    val overallPercent: Int,
    val rank: MasteryRank,
    val pillarScores: Map<SkillPillar, Int>,
    val trackProgress: List<TrackProgress>,
    val jdSkills: List<JdSkillCoverage>,
    val completedModules: Int,
    val totalModules: Int
)

/**
 * Calculates AI Engineer readiness across curriculum tracks, quizzes, labs, and interviews.
 */
object ReadinessCalculator {

    fun evaluate(
        tracks: List<LearningTrack>,
        progress: UserProgressState
    ): ReadinessSnapshot {
        val trackProgressList = tracks.map { track ->
            val total = track.modules.size
            val done = track.modules.count { it.id in progress.completedModuleIds }
            val quizPercents = track.modules.mapNotNull { module ->
                progress.quizBestScores[module.id]
            }
            val avgQuiz = if (quizPercents.isEmpty()) 0 else quizPercents.average().roundToInt()
            TrackProgress(
                track = track,
                completedCount = done,
                totalCount = total,
                averageQuizPercent = avgQuiz
            )
        }

        val pillarScores = SkillPillar.entries.associateWith { pillar ->
            val matchingTracks = trackProgressList.filter { it.track.pillar == pillar }
            val trackScore = if (matchingTracks.isEmpty()) 0.0 else {
                matchingTracks.map { tp ->
                    val completionScore = tp.completionFraction * 70.0
                    val quizScore = (tp.averageQuizPercent / 100.0) * 30.0
                    completionScore + quizScore
                }.average()
            }
            val hasEngagement = progress.completedModuleIds.isNotEmpty() ||
                progress.answeredInterviewIds.isNotEmpty() ||
                progress.unlockedProLabIds.isNotEmpty() ||
                progress.dailyChallengeSolved
            val interviewBoost = (progress.answeredInterviewIds.size * 2.5).coerceAtMost(12.0)
            val dpdpBoost = if (pillar == SkillPillar.RESPONSIBLE_DPDP && (hasEngagement || progress.dpdpControlIds.size > 2)) {
                (progress.dpdpControlIds.size * 4.0).coerceAtMost(16.0)
            } else 0.0
            val labBoost = (progress.unlockedProLabIds.size * 3.0).coerceAtMost(9.0)

            (trackScore + interviewBoost * 0.5 + dpdpBoost + labBoost).roundToInt().coerceIn(0, 100)
        }

        val weightedOverall = SkillPillar.entries.sumOf { pillar ->
            (pillarScores[pillar] ?: 0) * pillar.weight.toDouble()
        }.roundToInt().coerceIn(0, 100)

        val jdSkills = SkillPillar.entries.flatMap { pillar ->
            val score = pillarScores[pillar] ?: 0
            pillar.jdKeywords.map { keyword ->
                JdSkillCoverage(
                    skillName = keyword,
                    pillar = pillar,
                    masteryPercent = score,
                    isReady = score >= 65
                )
            }
        }

        val totalModules = tracks.sumOf { it.modules.size }
        val completedModules = tracks.sumOf { t ->
            t.modules.count { it.id in progress.completedModuleIds }
        }

        return ReadinessSnapshot(
            overallPercent = weightedOverall,
            rank = MasteryRank.fromReadiness(weightedOverall),
            pillarScores = pillarScores,
            trackProgress = trackProgressList,
            jdSkills = jdSkills,
            completedModules = completedModules,
            totalModules = totalModules
        )
    }
}
