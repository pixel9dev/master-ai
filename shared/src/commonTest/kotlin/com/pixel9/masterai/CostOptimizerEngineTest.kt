package com.pixel9.masterai

import com.pixel9.masterai.domain.engine.CostOptimizerEngine
import com.pixel9.masterai.domain.model.CostOptimizationInput
import com.pixel9.masterai.domain.model.ModelTierOption
import kotlin.test.Test
import kotlin.test.assertTrue

class CostOptimizerEngineTest {

    @Test
    fun routedHybridBeatsUnoptimizedFrontierOnCostAndLatency() {
        val frontierInput = CostOptimizationInput(
            dailyRequests = 50_000,
            avgInputTokens = 3_000,
            avgOutputTokens = 500,
            cacheHitPercent = 0,
            modelTier = ModelTierOption.FRONTIER_REASONING
        )
        val hybridInput = frontierInput.copy(
            cacheHitPercent = 45,
            modelTier = ModelTierOption.ROUTED_HYBRID_80_20
        )

        val frontierResult = CostOptimizerEngine.calculate(frontierInput)
        val hybridResult = CostOptimizerEngine.calculate(hybridInput)

        assertTrue(hybridResult.monthlyInferenceCostUsd < frontierResult.monthlyInferenceCostUsd)
        assertTrue(hybridResult.blendedLatencyMs < frontierResult.blendedLatencyMs)
        assertTrue(hybridResult.monthlyInfraSavingsUsd > 0.0)
        assertTrue(hybridResult.roiMultiple > 1.0)
        assertTrue(hybridResult.annualNetSavingsInrCrores > 0.0)
    }
}
