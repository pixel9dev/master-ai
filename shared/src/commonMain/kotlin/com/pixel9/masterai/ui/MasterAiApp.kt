package com.pixel9.masterai.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pixel9.masterai.ui.components.MasterAiBrandBadge
import com.pixel9.masterai.ui.components.MasterAiSplashOverlay
import com.pixel9.masterai.ui.components.StatusBadge
import com.pixel9.masterai.ui.screens.HomeScreen
import com.pixel9.masterai.ui.screens.InterviewScreen
import com.pixel9.masterai.ui.screens.LabsScreen
import com.pixel9.masterai.ui.screens.ModuleDetailScreen
import com.pixel9.masterai.ui.screens.ProfileScreen
import com.pixel9.masterai.ui.screens.TrendsScreen
import com.pixel9.masterai.ui.state.MainTab
import com.pixel9.masterai.ui.state.MasterAiViewModel
import com.pixel9.masterai.ui.theme.LocalMasterAiColors
import com.pixel9.masterai.ui.theme.MasterAiTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MasterAiApp(
    onThemeChanged: (Boolean) -> Unit = {},
    showSplash: Boolean = true,
    viewModel: MasterAiViewModel = viewModel { MasterAiViewModel() }
) {
    val state by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    var splashVisible by rememberSaveable { mutableStateOf(showSplash) }

    LaunchedEffect(state.progress.darkThemeEnabled) {
        onThemeChanged(state.progress.darkThemeEnabled)
    }

    LaunchedEffect(state.toastMessage) {
        val message = state.toastMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearToast()
        }
    }

    MasterAiTheme(darkTheme = state.progress.darkThemeEnabled) {
        val ext = LocalMasterAiColors.current
        val navItemColors = NavigationBarItemDefaults.colors(
            selectedIconColor = MaterialTheme.colorScheme.primary,
            selectedTextColor = MaterialTheme.colorScheme.primary,
            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    if (state.selectedModuleId == null) {
                        TopAppBar(
                            title = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    MasterAiBrandBadge(
                                        size = 33.dp,
                                        borderWidth = 1.3.dp,
                                        showSparkle = false
                                    )
                                    Spacer(Modifier.width(9.dp))
                                    Text("Master AI", style = MaterialTheme.typography.titleLarge)
                                    Spacer(Modifier.width(8.dp))
                                    StatusBadge(
                                        text = "${state.readiness.overallPercent}% Ready",
                                        color = ext.emerald
                                    )
                                }
                            },
                        actions = {
                            IconButton(onClick = viewModel::toggleDarkTheme) {
                                Icon(
                                    imageVector = if (state.progress.darkThemeEnabled) {
                                        Icons.Rounded.LightMode
                                    } else {
                                        Icons.Rounded.DarkMode
                                    },
                                    contentDescription = "Toggle Light or Dark Theme",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (state.selectedModuleId == null) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        MainTab.entries.forEach { tab ->
                            val icon = when (tab) {
                                MainTab.HOME -> Icons.Rounded.AutoAwesome
                                MainTab.TRENDS -> Icons.AutoMirrored.Rounded.TrendingUp
                                MainTab.LABS -> Icons.Rounded.Science
                                MainTab.INTERVIEW -> Icons.Rounded.Quiz
                                MainTab.PROFILE -> Icons.Rounded.Person
                            }
                            NavigationBarItem(
                                selected = state.selectedTab == tab,
                                onClick = { viewModel.selectTab(tab) },
                                colors = navItemColors,
                                icon = { Icon(icon, contentDescription = tab.title) },
                                label = { Text(tab.title, maxLines = 1) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                val activeModuleId = state.selectedModuleId
                if (activeModuleId != null) {
                    ModuleDetailScreen(
                        moduleId = activeModuleId,
                        isCompleted = activeModuleId in state.progress.completedModuleIds,
                        bestScore = state.progress.quizBestScores[activeModuleId],
                        onBack = viewModel::closeModule,
                        onCompleteQuiz = { score -> viewModel.completeModuleQuiz(activeModuleId, score) }
                    )
                } else {
                    when (state.selectedTab) {
                        MainTab.HOME -> HomeScreen(
                            state = state,
                            onSelectDailyOption = viewModel::selectDailyOption,
                            onSubmitDailyChallenge = viewModel::submitDailyChallenge,
                            onOpenModule = viewModel::openModule,
                            onGoToTrends = { viewModel.selectTab(MainTab.TRENDS) },
                            onGoToLabs = { lab ->
                                viewModel.selectLab(lab)
                                viewModel.selectTab(MainTab.LABS)
                            },
                            onGoToInterview = { viewModel.selectTab(MainTab.INTERVIEW) }
                        )

                        MainTab.TRENDS -> TrendsScreen(
                            state = state,
                            onRefresh = viewModel::refreshTrends,
                            onSelectCategory = viewModel::setTrendCategory,
                            onSearchChange = viewModel::setTrendSearch,
                            onToggleBookmarkedOnly = viewModel::toggleBookmarkedTrendsOnly,
                            onToggleBookmark = viewModel::toggleTrendBookmark,
                            onOpenUrl = viewModel::openExternalLink,
                            onOpenLinkedTrack = viewModel::openTrackFirstModule
                        )

                        MainTab.LABS -> LabsScreen(
                            state = state,
                            onSelectLab = viewModel::selectLab,
                            onUpdateCostInput = viewModel::updateCostInput,
                            onSelectWorkflow = viewModel::selectWorkflow,
                            onUpdatePiiPrompt = viewModel::updatePiiPrompt,
                            onToggleDpdpControl = viewModel::toggleDpdpControl,
                            onUnlockProLab = viewModel::unlockProPlaybook
                        )

                        MainTab.INTERVIEW -> InterviewScreen(
                            state = state,
                            onSelectDifficulty = viewModel::setInterviewDifficulty,
                            onToggleExpand = viewModel::toggleInterviewExpand,
                            onRecordSelfCheck = viewModel::recordInterviewSelfCheck
                        )

                        MainTab.PROFILE -> ProfileScreen(
                            state = state,
                            onToggleTheme = viewModel::toggleDarkTheme,
                            onShareTranscript = viewModel::shareReadinessTranscript
                        )
                    }
                }
            }
            }

            AnimatedVisibility(
                visible = splashVisible,
                exit = fadeOut(animationSpec = tween(durationMillis = 420))
            ) {
                MasterAiSplashOverlay(
                    darkTheme = state.progress.darkThemeEnabled,
                    onFinished = { splashVisible = false }
                )
            }
        }
    }
}
