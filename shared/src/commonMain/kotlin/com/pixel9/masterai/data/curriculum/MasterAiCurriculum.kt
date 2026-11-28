package com.pixel9.masterai.data.curriculum

import com.pixel9.masterai.domain.model.LearningModule
import com.pixel9.masterai.domain.model.LearningTrack
import com.pixel9.masterai.domain.model.QuizQuestion

/**
 * Central repository of all Master AI tracks, modules, and daily mastery warmups.
 */
object MasterAiCurriculum {

    val tracks: List<LearningTrack> = listOf(
        TracksCoreAndAgents.trackGenAi,
        TracksCoreAndAgents.trackAgents,
        TracksCoreAndAgents.trackRagPostgres,
        TracksInfraOpsLeadership.trackAws,
        TracksInfraOpsLeadership.trackLlmOps,
        TracksInfraOpsLeadership.trackDpdp,
        TracksInfraOpsLeadership.trackLeadership
    )

    val allModules: List<LearningModule> = tracks.flatMap { it.modules }

    fun findTrack(trackId: String): LearningTrack? = tracks.firstOrNull { it.id == trackId }

    fun findModule(moduleId: String): LearningModule? = allModules.firstOrNull { it.id == moduleId }

    val dailyChallenge: QuizQuestion = QuizQuestion(
        id = "daily_mastery_1",
        prompt = "A 50k-req/day Payroll & Compliance copilot currently sends 100% of queries to a frontier LLM, spiking latency and spend. Which architectural change delivers the highest immediate ROI without breaking DPDP compliance?",
        options = listOf(
            "Introduce a PrivateLink AI Model Gateway with pre-LLM PII redaction, KV prompt caching, and 80/20 fast-to-frontier routing",
            "Disable evaluation tests and send raw Aadhaar numbers directly to a public SaaS endpoint",
            "Replace PostgreSQL pgvector with flat CSV files on local containers",
            "Spin up 10 always-on GPU instances without autoscaling"
        ),
        correctIndex = 0,
        explanation = "A central Gateway with PII tokenization, prompt caching, and tiered routing immediately cuts inference cost & TTFT while preserving DPDP compliance and accuracy."
    )
}
