package com.pixel9.masterai.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.pixel9.masterai.data.curriculum.MasterAiCurriculum
import com.pixel9.masterai.domain.model.TrackProgress
import com.pixel9.masterai.ui.components.DonutProgressRing
import com.pixel9.masterai.ui.components.ReadinessHeroCard
import com.pixel9.masterai.ui.components.SectionHeader
import com.pixel9.masterai.ui.components.StatusBadge
import com.pixel9.masterai.ui.state.LabSection
import com.pixel9.masterai.ui.state.MasterAiUiState
import com.pixel9.masterai.ui.theme.LocalMasterAiColors
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    state: MasterAiUiState,
    onSelectDailyOption: (Int) -> Unit,
    onSubmitDailyChallenge: () -> Unit,
    onOpenModule: (String) -> Unit,
    onGoToTrends: () -> Unit,
    onGoToLabs: (LabSection) -> Unit,
    onGoToInterview: () -> Unit
) {
    val ext = LocalMasterAiColors.current
    var expandedTrackId by rememberSaveable { mutableStateOf(MasterAiCurriculum.tracks.first().id) }

    val nextPendingModuleId = remember(state.progress.completedModuleIds) {
        MasterAiCurriculum.allModules
            .firstOrNull { it.id !in state.progress.completedModuleIds }
            ?.id ?: MasterAiCurriculum.allModules.first().id
    }

    val ringColors = remember(ext) {
        listOf(
            ext.indigo,
            ext.emerald,
            ext.amber,
            ext.cyan,
            Color(0xFF7C3AED),
            ext.rose,
            ext.indigo
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(contentType = "eyebrow") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "AI ENGINEER STUDIO",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Master enterprise AI",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }

        item {
            ReadinessHeroCard(
                readiness = state.readiness,
                xp = state.progress.xp,
                streakDays = state.progress.streakDays,
                onContinueClick = { onOpenModule(nextPendingModuleId) },
                onOpenLabsClick = { onGoToLabs(LabSection.COST_ROI) }
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuickStripTile(
                    icon = Icons.Rounded.School,
                    label = "Next Track",
                    accent = ext.indigo,
                    onClick = { onOpenModule(nextPendingModuleId) },
                    modifier = Modifier.weight(1f)
                )
                QuickStripTile(
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    label = "AI Radar",
                    accent = ext.emerald,
                    onClick = onGoToTrends,
                    modifier = Modifier.weight(1f)
                )
                QuickStripTile(
                    icon = Icons.Rounded.Analytics,
                    label = "ROI Lab",
                    accent = ext.amber,
                    onClick = { onGoToLabs(LabSection.COST_ROI) },
                    modifier = Modifier.weight(1f)
                )
                QuickStripTile(
                    icon = Icons.Rounded.Quiz,
                    label = "Mock Prep",
                    accent = ext.rose,
                    onClick = onGoToInterview,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Quick tools",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolCard(
                        icon = Icons.Rounded.Analytics,
                        title = "LLM Cost & ROI",
                        subtitle = "Token FinOps",
                        accent = ext.indigo,
                        onClick = { onGoToLabs(LabSection.COST_ROI) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickToolCard(
                        icon = Icons.Rounded.Hub,
                        title = "LangGraph + AWS",
                        subtitle = "5 Agent Blueprints",
                        accent = ext.cyan,
                        onClick = { onGoToLabs(LabSection.BLUEPRINT) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickToolCard(
                        icon = Icons.Rounded.Security,
                        title = "DPDP Act & PII",
                        subtitle = "Gateway Guardrail",
                        accent = ext.emerald,
                        onClick = { onGoToLabs(LabSection.DPDP_PII) },
                        modifier = Modifier.weight(1f)
                    )
                    QuickToolCard(
                        icon = Icons.Rounded.Quiz,
                        title = "JD Skill Matrix",
                        subtitle = "24-Eng Leadership",
                        accent = ext.amber,
                        onClick = onGoToInterview,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            DailyChallengeCard(
                selectedOption = state.dailySelectedOption,
                submitted = state.dailySubmitted,
                alreadySolved = state.progress.dailyChallengeSolved,
                onSelectOption = onSelectDailyOption,
                onSubmit = onSubmitDailyChallenge
            )
        }

        item {
            SectionHeader(
                title = "AI Mastery Tracks",
                subtitle = "7 role-aligned tracks \u2022 ${state.readiness.totalModules} engineering modules"
            )
        }

        itemsIndexed(
            items = state.readiness.trackProgress,
            key = { _, tp -> tp.track.id },
            contentType = { _, _ -> "track_card" }
        ) { idx, trackProgress ->
            TrackAccordionCard(
                trackProgress = trackProgress,
                ringColor = ringColors[idx % ringColors.size],
                completedModuleIds = state.progress.completedModuleIds,
                quizScores = state.progress.quizBestScores,
                expanded = expandedTrackId == trackProgress.track.id,
                onToggleExpand = {
                    expandedTrackId = if (expandedTrackId == trackProgress.track.id) "" else trackProgress.track.id
                },
                onOpenModule = onOpenModule
            )
        }
    }
}

@Composable
private fun QuickStripTile(
    icon: ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(accent.copy(alpha = 0.13f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun QuickToolCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(accent.copy(alpha = 0.13f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
            }
            Text(text = title, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DailyChallengeCard(
    selectedOption: Int?,
    submitted: Boolean,
    alreadySolved: Boolean,
    onSelectOption: (Int) -> Unit,
    onSubmit: () -> Unit
) {
    val ext = LocalMasterAiColors.current
    val challenge = MasterAiCurriculum.dailyChallenge
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = ext.amber, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Daily Architecture Scenario", style = MaterialTheme.typography.titleMedium)
                }
                StatusBadge(
                    text = if (alreadySolved) "Solved" else "+40 XP",
                    color = if (alreadySolved) ext.emerald else ext.amber
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = challenge.prompt,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.height(10.dp))
            challenge.options.forEachIndexed { idx, option ->
                val isSelected = selectedOption == idx
                val border = when {
                    submitted && idx == challenge.correctIndex -> ext.emerald
                    submitted && isSelected && idx != challenge.correctIndex -> ext.rose
                    isSelected -> ext.indigo
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp)
                        .clickable(enabled = !submitted) { onSelectOption(idx) },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, border)
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                            contentDescription = null,
                            tint = border,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            if (!submitted) {
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onSubmit,
                    enabled = selectedOption != null,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Verify Architecture Choice")
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = ext.emerald.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = challenge.explanation,
                        modifier = Modifier.padding(10.dp),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrackAccordionCard(
    trackProgress: TrackProgress,
    ringColor: Color,
    completedModuleIds: Set<String>,
    quizScores: Map<String, Int>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenModule: (String) -> Unit
) {
    val ext = LocalMasterAiColors.current
    val track = trackProgress.track
    val percent = (trackProgress.completionFraction * 100f).roundToInt()
    val nextModule = track.modules.firstOrNull { it.id !in completedModuleIds }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DonutProgressRing(
                    percent = percent,
                    ringColor = ringColor,
                    size = 48.dp,
                    strokeWidth = 5.dp
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusBadge(text = track.pillar.shortTitle, color = ringColor)
                        Icon(
                            imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(text = track.title, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "${trackProgress.completedCount}/${trackProgress.totalCount} modules \u2022 ${if (trackProgress.averageQuizPercent > 0) "Avg ${trackProgress.averageQuizPercent}%" else "Ready"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (nextModule != null) {
                        Text(
                            text = "Next: ${nextModule.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 14.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Role Outcome: ${track.targetRoleOutcome}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ringColor
                    )
                    Spacer(Modifier.height(8.dp))
                    track.modules.forEach { module ->
                        val isDone = module.id in completedModuleIds
                        val best = quizScores[module.id]
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { onOpenModule(module.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (isDone) ext.emerald.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = if (isDone) ext.emerald else ringColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = module.title, style = MaterialTheme.typography.labelLarge)
                                    Text(
                                        text = "${module.estimatedMinutes} min \u2022 ${module.subtitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        module.keySkills.take(3).forEach { skill ->
                                            StatusBadge(text = skill, color = ringColor)
                                        }
                                        if (best != null) {
                                            StatusBadge(text = "Quiz $best%", color = ext.emerald)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
