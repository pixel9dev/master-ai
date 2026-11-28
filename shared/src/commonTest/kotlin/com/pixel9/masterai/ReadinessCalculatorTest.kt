package com.pixel9.masterai

import com.pixel9.masterai.data.curriculum.MasterAiCurriculum
import com.pixel9.masterai.domain.engine.ReadinessCalculator
import com.pixel9.masterai.domain.model.MasteryRank
import com.pixel9.masterai.domain.model.UserProgressState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ReadinessCalculatorTest {

    @Test
    fun initialEmptyProgressStartsAsPractitionerWithLowScore() {
        val snapshot = ReadinessCalculator.evaluate(
            tracks = MasterAiCurriculum.tracks,
            progress = UserProgressState()
        )
        assertEquals(0, snapshot.completedModules)
        assertEquals(MasterAiCurriculum.allModules.size, snapshot.totalModules)
        assertEquals(MasteryRank.AI_PRACTITIONER, snapshot.rank)
        assertEquals(0, snapshot.overallPercent)
    }

    @Test
    fun completingAllModulesAndInterviewsReachesPrincipalLead() {
        val allModules = MasterAiCurriculum.allModules.map { it.id }.toSet()
        val perfectScores = allModules.associateWith { 100 }
        val progress = UserProgressState(
            completedModuleIds = allModules,
            quizBestScores = perfectScores,
            answeredInterviewIds = setOf("iv_1", "iv_2", "iv_3", "iv_4", "iv_5"),
            unlockedProLabIds = setOf("pro_1", "pro_2"),
            dpdpControlIds = setOf("dpdp_consent", "dpdp_redaction", "dpdp_minimization", "dpdp_erasure", "dpdp_audit")
        )
        val snapshot = ReadinessCalculator.evaluate(MasterAiCurriculum.tracks, progress)
        assertTrue(snapshot.overallPercent >= 90, "Expected >=90%, got ${snapshot.overallPercent}")
        assertEquals(MasteryRank.PRINCIPAL_AI_LEAD, snapshot.rank)
        assertTrue(snapshot.jdSkills.all { it.isReady })
    }
}
