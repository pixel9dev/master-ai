package com.pixel9.masterai.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixel9.masterai.data.curriculum.MasterAiCurriculum
import com.pixel9.masterai.data.interview.InterviewBank
import com.pixel9.masterai.data.trends.TrendsRepository
import com.pixel9.masterai.domain.engine.ArchitectureBlueprintEngine
import com.pixel9.masterai.domain.engine.CostOptimizerEngine
import com.pixel9.masterai.domain.engine.PiiGuardrailEngine
import com.pixel9.masterai.domain.engine.ReadinessCalculator
import com.pixel9.masterai.domain.engine.ReadinessSnapshot
import com.pixel9.masterai.domain.model.AgentArchitectureBlueprint
import com.pixel9.masterai.domain.model.CostOptimizationInput
import com.pixel9.masterai.domain.model.CostOptimizationResult
import com.pixel9.masterai.domain.model.EnterpriseWorkflowType
import com.pixel9.masterai.domain.model.InterviewDifficulty
import com.pixel9.masterai.domain.model.ModelTierOption
import com.pixel9.masterai.domain.model.PiiCheckResult
import com.pixel9.masterai.domain.model.TrendCategory
import com.pixel9.masterai.domain.model.TrendFeedState
import com.pixel9.masterai.domain.model.UserProgressState
import com.pixel9.masterai.platform.ExternalNavigator
import com.pixel9.masterai.platform.createPlatformHttpClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab(val title: String) {
    HOME("Home"),
    TRENDS("Trends"),
    LABS("Labs"),
    INTERVIEW("Interview"),
    PROFILE("Profile")
}

enum class LabSection(val title: String) {
    COST_ROI("Cost & ROI"),
    BLUEPRINT("LangGraph + AWS"),
    DPDP_PII("DPDP & PII")
}

data class MasterAiUiState(
    val selectedTab: MainTab = MainTab.HOME,
    val selectedModuleId: String? = null,
    val progress: UserProgressState = UserProgressState(),
    val readiness: ReadinessSnapshot = ReadinessCalculator.evaluate(
        MasterAiCurriculum.tracks,
        UserProgressState()
    ),
    val dailySelectedOption: Int? = null,
    val dailySubmitted: Boolean = false,
    val trendFeed: TrendFeedState = TrendFeedState(),
    val trendCategory: TrendCategory = TrendCategory.ALL,
    val trendSearchQuery: String = "",
    val bookmarkedTrendsOnly: Boolean = false,
    val selectedLab: LabSection = LabSection.COST_ROI,
    val costInput: CostOptimizationInput = CostOptimizationInput(),
    val costResult: CostOptimizationResult = CostOptimizerEngine.calculate(CostOptimizationInput()),
    val selectedWorkflow: EnterpriseWorkflowType = EnterpriseWorkflowType.PAYROLL,
    val blueprint: AgentArchitectureBlueprint = ArchitectureBlueprintEngine.generate(EnterpriseWorkflowType.PAYROLL),
    val piiPromptText: String = PiiGuardrailEngine.samplePayloads.first().second,
    val piiResult: PiiCheckResult = PiiGuardrailEngine.inspect(
        PiiGuardrailEngine.samplePayloads.first().second,
        UserProgressState().dpdpControlIds
    ),
    val interviewDifficulty: InterviewDifficulty? = null,
    val expandedInterviewId: String? = InterviewBank.questions.first().id,
    val toastMessage: String? = null
) {
    companion object {
        const val PRO_LAB_COST_REPORT = "pro_lab_cost_cfo"
        const val PRO_LAB_CHAOS_RUNBOOK = "pro_lab_chaos_runbook"
    }
}

class MasterAiViewModel : ViewModel() {

    private val httpClient = createPlatformHttpClient()
    private val trendsRepository = TrendsRepository(httpClient)

    private val initialProgress = ProgressStore.load()
    private val initialReadiness = ReadinessCalculator.evaluate(MasterAiCurriculum.tracks, initialProgress)
    private val _uiState = MutableStateFlow(
        MasterAiUiState(
            progress = initialProgress,
            readiness = initialReadiness,
            trendFeed = trendsRepository.initialRadarState(),
            piiResult = PiiGuardrailEngine.inspect(
                PiiGuardrailEngine.samplePayloads.first().second,
                initialProgress.dpdpControlIds
            )
        )
    )
    val uiState: StateFlow<MasterAiUiState> = _uiState.asStateFlow()

    init {
        refreshTrends()
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab, selectedModuleId = null) }
    }

    fun openModule(moduleId: String) {
        _uiState.update { it.copy(selectedModuleId = moduleId) }
    }

    fun closeModule() {
        _uiState.update { it.copy(selectedModuleId = null) }
    }

    fun openTrackFirstModule(trackId: String) {
        val module = MasterAiCurriculum.findTrack(trackId)?.modules?.firstOrNull() ?: return
        _uiState.update { it.copy(selectedTab = MainTab.HOME, selectedModuleId = module.id) }
    }

    fun selectDailyOption(index: Int) {
        _uiState.update { it.copy(dailySelectedOption = index) }
    }

    fun submitDailyChallenge() {
        val current = _uiState.value
        val selected = current.dailySelectedOption ?: return
        val correct = selected == MasterAiCurriculum.dailyChallenge.correctIndex
        val xpGain = if (!current.progress.dailyChallengeSolved && correct) 40 else if (!current.progress.dailyChallengeSolved) 15 else 0
        if (xpGain > 0) {
            updateProgress {
                it.copy(
                    dailyChallengeSolved = true,
                    xp = it.xp + xpGain
                )
            }
        }
        _uiState.update {
            it.copy(
                dailySubmitted = true,
                toastMessage = if (correct) "Daily Mastery nailed! +$xpGain XP" else "Reviewed solution (+$xpGain XP)"
            )
        }
    }

    fun completeModuleQuiz(moduleId: String, scorePercent: Int) {
        val current = _uiState.value
        val firstCompletion = moduleId !in current.progress.completedModuleIds
        val previousBest = current.progress.quizBestScores[moduleId] ?: 0
        val newBest = maxOf(previousBest, scorePercent)
        val xpGain = (if (firstCompletion) 80 else 0) + if (scorePercent > previousBest) (scorePercent / 2) else 0

        updateProgress {
            it.copy(
                completedModuleIds = it.completedModuleIds + moduleId,
                quizBestScores = it.quizBestScores + (moduleId to newBest),
                xp = it.xp + xpGain
            )
        }

        val msg = if (firstCompletion) {
            "Module mastered ($scorePercent%)! +$xpGain XP"
        } else {
            "Quiz score recorded: $scorePercent% (Best: $newBest%)"
        }
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun refreshTrends() {
        if (_uiState.value.trendFeed.isRefreshing) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(trendFeed = it.trendFeed.copy(isRefreshing = true))
            }
            val updated = trendsRepository.refreshTrends()
            _uiState.update { it.copy(trendFeed = updated) }
        }
    }

    fun setTrendCategory(category: TrendCategory) {
        _uiState.update { it.copy(trendCategory = category) }
    }

    fun setTrendSearch(query: String) {
        _uiState.update { it.copy(trendSearchQuery = query) }
    }

    fun toggleBookmarkedTrendsOnly() {
        _uiState.update { it.copy(bookmarkedTrendsOnly = !it.bookmarkedTrendsOnly) }
    }

    fun toggleTrendBookmark(trendId: String) {
        updateProgress {
            val updated = if (trendId in it.bookmarkedTrendIds) {
                it.bookmarkedTrendIds - trendId
            } else {
                it.bookmarkedTrendIds + trendId
            }
            it.copy(bookmarkedTrendIds = updated)
        }
    }

    fun openExternalLink(url: String) {
        val opened = ExternalNavigator.openUrl(url)
        if (!opened) {
            _uiState.update { it.copy(toastMessage = "Blocked or unavailable URL") }
        }
    }

    fun selectLab(lab: LabSection) {
        _uiState.update { it.copy(selectedLab = lab) }
    }

    fun updateCostInput(
        dailyRequests: Int? = null,
        avgInputTokens: Int? = null,
        cacheHitPercent: Int? = null,
        modelTier: ModelTierOption? = null,
        automationRatePercent: Int? = null
    ) {
        _uiState.update { state ->
            val updated = state.costInput.copy(
                dailyRequests = dailyRequests ?: state.costInput.dailyRequests,
                avgInputTokens = avgInputTokens ?: state.costInput.avgInputTokens,
                cacheHitPercent = cacheHitPercent ?: state.costInput.cacheHitPercent,
                modelTier = modelTier ?: state.costInput.modelTier,
                automationRatePercent = automationRatePercent ?: state.costInput.automationRatePercent
            )
            state.copy(
                costInput = updated,
                costResult = CostOptimizerEngine.calculate(updated)
            )
        }
    }

    fun selectWorkflow(workflow: EnterpriseWorkflowType) {
        _uiState.update {
            it.copy(
                selectedWorkflow = workflow,
                blueprint = ArchitectureBlueprintEngine.generate(workflow)
            )
        }
    }

    fun updatePiiPrompt(text: String) {
        _uiState.update { state ->
            state.copy(
                piiPromptText = text,
                piiResult = PiiGuardrailEngine.inspect(text, state.progress.dpdpControlIds)
            )
        }
    }

    fun toggleDpdpControl(controlId: String) {
        updateProgress { prev ->
            val nextControls = if (controlId in prev.dpdpControlIds) {
                prev.dpdpControlIds - controlId
            } else {
                prev.dpdpControlIds + controlId
            }
            prev.copy(dpdpControlIds = nextControls)
        }
        _uiState.update { state ->
            state.copy(
                piiResult = PiiGuardrailEngine.inspect(state.piiPromptText, state.progress.dpdpControlIds)
            )
        }
    }

    fun unlockProPlaybook(proLabId: String) {
        if (proLabId in _uiState.value.progress.unlockedProLabIds) return
        updateProgress {
            it.copy(
                unlockedProLabIds = it.unlockedProLabIds + proLabId,
                xp = it.xp + 40
            )
        }
        _uiState.update {
            it.copy(toastMessage = "Architecture playbook unlocked! +40 XP")
        }
    }

    fun setInterviewDifficulty(difficulty: InterviewDifficulty?) {
        _uiState.update { it.copy(interviewDifficulty = difficulty) }
    }

    fun toggleInterviewExpand(questionId: String) {
        _uiState.update {
            it.copy(expandedInterviewId = if (it.expandedInterviewId == questionId) null else questionId)
        }
    }

    fun recordInterviewSelfCheck(questionId: String, isCorrect: Boolean) {
        val current = _uiState.value
        val firstSolve = questionId !in current.progress.answeredInterviewIds
        if (isCorrect) {
            updateProgress {
                it.copy(
                    answeredInterviewIds = it.answeredInterviewIds + questionId,
                    xp = it.xp + if (firstSolve) 50 else 0
                )
            }
            _uiState.update {
                it.copy(
                    toastMessage = if (firstSolve) "Interview scenario verified! +50 XP" else "Scenario verified!"
                )
            }
        } else {
            _uiState.update {
                it.copy(toastMessage = "Review the model answer & signals, then retry self-check.")
            }
        }
    }

    fun toggleDarkTheme() {
        val nextDark = !_uiState.value.progress.darkThemeEnabled
        updateProgress { it.copy(darkThemeEnabled = nextDark) }
    }

    fun shareReadinessTranscript() {
        val snap = _uiState.value.readiness
        val progress = _uiState.value.progress
        val pillarsSummary = snap.pillarScores.entries.joinToString("\n") { (pillar, score) ->
            "- ${pillar.shortTitle}: $score%"
        }
        val text = buildString {
            appendLine("Master AI — AI Engineer Readiness Transcript")
            appendLine("Overall Readiness: ${snap.overallPercent}% (${snap.rank.title})")
            appendLine("Modules Completed: ${snap.completedModules}/${snap.totalModules} | XP: ${progress.xp}")
            appendLine()
            appendLine("Core Skill Pillars:")
            append(pillarsSummary)
            appendLine()
            append("Built with Kotlin Multiplatform + Compose Multiplatform")
        }
        val shared = ExternalNavigator.shareText("Master AI Readiness Transcript", text)
        _uiState.update {
            it.copy(
                toastMessage = if (shared) "Opening share sheet..." else "Transcript ready: ${snap.overallPercent}% (${snap.rank.title})"
            )
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    private fun updateProgress(transform: (UserProgressState) -> UserProgressState) {
        _uiState.update { current ->
            val updatedProgress = transform(current.progress)
            ProgressStore.save(updatedProgress)
            val updatedReadiness = ReadinessCalculator.evaluate(MasterAiCurriculum.tracks, updatedProgress)
            current.copy(
                progress = updatedProgress,
                readiness = updatedReadiness
            )
        }
    }

    override fun onCleared() {
        httpClient.close()
        super.onCleared()
    }
}
