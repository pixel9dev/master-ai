package com.pixel9.masterai

import com.pixel9.masterai.data.curriculum.MasterAiCurriculum
import com.pixel9.masterai.data.interview.InterviewBank
import com.pixel9.masterai.data.trends.CuratedTrendsBank
import com.pixel9.masterai.domain.engine.ArchitectureBlueprintEngine
import com.pixel9.masterai.domain.model.EnterpriseWorkflowType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class CurriculumAndBlueprintTest {

    @Test
    fun curriculumTracksAndQuizzesAreValid() {
        assertEquals(7, MasterAiCurriculum.tracks.size)
        assertTrue(MasterAiCurriculum.allModules.size >= 21)

        val moduleIds = MasterAiCurriculum.allModules.map { it.id }
        assertEquals(moduleIds.size, moduleIds.toSet().size, "Duplicate module IDs detected")

        MasterAiCurriculum.allModules.forEach { mod ->
            assertTrue(mod.quiz.isNotEmpty(), "Module ${mod.id} must have quiz questions")
            assertTrue(mod.codeSnippet.code.isNotBlank(), "Module ${mod.id} missing code snippet")
            mod.quiz.forEach { q ->
                assertTrue(q.correctIndex in q.options.indices, "Invalid answer index in ${q.id}")
            }
        }
    }

    @Test
    fun allEnterpriseWorkflowsProduceValidBlueprints() {
        EnterpriseWorkflowType.entries.forEach { workflow ->
            val bp = ArchitectureBlueprintEngine.generate(workflow)
            assertTrue(bp.nodes.size >= 4)
            assertTrue(bp.awsServices.isNotEmpty())
            assertTrue(bp.postgresSchemaHint.isNotBlank())
        }
    }

    @Test
    fun interviewBankAndTrendsReferenceValidCurriculumTracks() {
        val trackIds = MasterAiCurriculum.tracks.map { it.id }.toSet()
        CuratedTrendsBank.strategicTrends.forEach { trend ->
            assertTrue(trend.linkedTrackId in trackIds, "Unknown track ${trend.linkedTrackId}")
        }
        InterviewBank.questions.forEach { q ->
            assertTrue(q.selfCheckCorrectIndex in q.selfCheckOptions.indices)
            assertNotNull(MasterAiCurriculum.tracks.firstOrNull { it.pillar == q.pillar })
        }
    }
}
