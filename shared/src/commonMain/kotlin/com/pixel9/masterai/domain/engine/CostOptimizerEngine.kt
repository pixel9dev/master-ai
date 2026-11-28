package com.pixel9.masterai.domain.engine

import com.pixel9.masterai.domain.model.CostOptimizationInput
import com.pixel9.masterai.domain.model.CostOptimizationResult
import com.pixel9.masterai.domain.model.ModelTierOption
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Models LLM token economics, prompt caching, model routing, latency, and business ROI.
 */
object CostOptimizerEngine {
    private const val DAYS_PER_MONTH = 30.0
    private const val USD_TO_INR = 84.5

    fun calculate(input: CostOptimizationInput): CostOptimizationResult {
        val monthlyRequests = input.dailyRequests.toDouble() * DAYS_PER_MONTH
        val cacheRatio = (input.cacheHitPercent.coerceIn(0, 90)) / 100.0
        // Cached input tokens typically carry ~90% discount on Bedrock/Anthropic-class endpoints.
        val effectiveInputMultiplier = (1.0 - cacheRatio) + (cacheRatio * 0.10)

        val inputMillions = (monthlyRequests * input.avgInputTokens * effectiveInputMultiplier) / 1_000_000.0
        val outputMillions = (monthlyRequests * input.avgOutputTokens) / 1_000_000.0

        val tier = input.modelTier
        val monthlyInferenceCost =
            (inputMillions * tier.inputPerMillionUsd) + (outputMillions * tier.outputPerMillionUsd)

        val frontier = ModelTierOption.FRONTIER_REASONING
        val unoptimizedInputM = (monthlyRequests * input.avgInputTokens) / 1_000_000.0
        val unoptimizedFrontierCost =
            (unoptimizedInputM * frontier.inputPerMillionUsd) + (outputMillions * frontier.outputPerMillionUsd)

        val infraSavings = max(0.0, unoptimizedFrontierCost - monthlyInferenceCost)
        val automatedRequests = monthlyRequests * (input.automationRatePercent.coerceIn(10, 95) / 100.0)
        val grossBusinessValue = automatedRequests * input.manualOpsCostPerRequestUsd
        val netMonthlySavings = max(0.0, grossBusinessValue - monthlyInferenceCost)
        val annualNetSavings = netMonthlySavings * 12.0
        val annualInrCrores = (annualNetSavings * USD_TO_INR) / 10_000_000.0

        val cacheLatencyBenefit = (cacheRatio * 0.25)
        val outputGenMs = (input.avgOutputTokens * 1.4).roundToInt()
        val blendedLatency = ((tier.avgTtftMs * (1.0 - cacheLatencyBenefit)) + outputGenMs).roundToInt()
        val roiMultiple = if (monthlyInferenceCost > 0.0) grossBusinessValue / monthlyInferenceCost else 0.0

        val recommendation = when {
            tier == ModelTierOption.FRONTIER_REASONING && input.dailyRequests >= 20_000 ->
                "High spend alert: Introduce a Semantic Model Gateway (80% Fast / 20% Frontier) + semantic prompt caching to cut inference cost by ~65-75% without hurting accuracy."
            tier == ModelTierOption.FAST_DISTILLED && input.avgInputTokens > 4_000 ->
                "Add Bedrock Prompt Caching + Hybrid RAG reranking to compress context tokens and protect reasoning accuracy."
            tier == ModelTierOption.SAGEMAKER_LORA ->
                "Strong unit economics for predictable schemas (classification, extraction). Monitor GPU utilization & vLLM batching concurrency."
            else ->
                "Well-balanced Gateway profile: route simple intents to Bedrock Haiku/Nova Lite, reserve Sonnet/Frontier for multi-step LangGraph synthesis, and enforce token budgets per tenant."
        }

        return CostOptimizationResult(
            monthlyInferenceCostUsd = monthlyInferenceCost,
            unoptimizedFrontierCostUsd = unoptimizedFrontierCost,
            monthlyInfraSavingsUsd = infraSavings,
            monthlyBusinessValueUsd = grossBusinessValue,
            annualNetSavingsUsd = annualNetSavings,
            annualNetSavingsInrCrores = annualInrCrores,
            blendedLatencyMs = blendedLatency,
            roiMultiple = roiMultiple,
            architecturalRecommendation = recommendation
        )
    }
}
