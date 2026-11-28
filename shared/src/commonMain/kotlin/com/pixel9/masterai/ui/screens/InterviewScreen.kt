package com.pixel9.masterai.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixel9.masterai.data.interview.InterviewBank
import com.pixel9.masterai.domain.model.InterviewDifficulty
import com.pixel9.masterai.domain.model.InterviewQuestion
import com.pixel9.masterai.ui.components.SectionHeader
import com.pixel9.masterai.ui.components.StatusBadge
import com.pixel9.masterai.ui.state.MasterAiUiState
import com.pixel9.masterai.ui.theme.LocalMasterAiColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InterviewScreen(
    state: MasterAiUiState,
    onSelectDifficulty: (InterviewDifficulty?) -> Unit,
    onToggleExpand: (String) -> Unit,
    onRecordSelfCheck: (String, Boolean) -> Unit
) {
    val ext = LocalMasterAiColors.current
    val questions = remember(state.interviewDifficulty) {
        InterviewBank.questions.filter {
            state.interviewDifficulty == null || it.difficulty == state.interviewDifficulty
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "AI Engineer Interview & JD Matrix",
                subtitle = "${state.progress.answeredInterviewIds.size}/${InterviewBank.questions.size} scenarios verified"
            )
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Job Description Keyskill Match", style = MaterialTheme.typography.titleMedium)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        state.readiness.jdSkills.forEach { jdSkill ->
                            val color = if (jdSkill.isReady) ext.emerald else ext.cyan
                            StatusBadge(
                                text = "${jdSkill.skillName} \u2022 ${jdSkill.masteryPercent}%",
                                color = color
                            )
                        }
                    }
                }
            }
        }

        item {
            val chipColors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.interviewDifficulty == null,
                    onClick = { onSelectDifficulty(null) },
                    colors = chipColors,
                    label = { Text("All Levels") }
                )
                InterviewDifficulty.entries.forEach { diff ->
                    FilterChip(
                        selected = state.interviewDifficulty == diff,
                        onClick = { onSelectDifficulty(diff) },
                        colors = chipColors,
                        label = { Text(diff.label) }
                    )
                }
            }
        }

        items(questions, key = { it.id }, contentType = { "interview_card" }) { q ->
            InterviewScenarioCard(
                question = q,
                expanded = state.expandedInterviewId == q.id,
                isSolved = q.id in state.progress.answeredInterviewIds,
                onToggleExpand = { onToggleExpand(q.id) },
                onSubmitSelfCheck = { isCorrect -> onRecordSelfCheck(q.id, isCorrect) }
            )
        }
    }
}

@Composable
private fun InterviewScenarioCard(
    question: InterviewQuestion,
    expanded: Boolean,
    isSolved: Boolean,
    onToggleExpand: () -> Unit,
    onSubmitSelfCheck: (Boolean) -> Unit
) {
    val ext = LocalMasterAiColors.current
    var showModelAnswer by remember(question.id) { mutableStateOf(false) }
    var selectedOpt by remember(question.id) { mutableStateOf<Int?>(null) }
    var checked by remember(question.id) { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(
            1.dp,
            if (isSolved) ext.emerald.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(15.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        StatusBadge(text = question.difficulty.label, color = ext.indigo)
                        StatusBadge(text = question.pillar.shortTitle, color = ext.cyan)
                        if (isSolved) {
                            StatusBadge(text = "Verified", color = ext.emerald)
                        }
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = null
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(text = question.question, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = question.contextPrompt,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(start = 15.dp, end = 15.dp, bottom = 15.dp)) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Spacer(Modifier.height(10.dp))

                    Text("Interviewer Evaluation Signals", style = MaterialTheme.typography.labelLarge, color = ext.amber)
                    Spacer(Modifier.height(4.dp))
                    question.keySignals.forEach { sig ->
                        Text("\u2022 $sig", style = MaterialTheme.typography.bodySmall)
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showModelAnswer = !showModelAnswer },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (showModelAnswer) "Hide Principal Architecture Answer" else "Reveal Principal Architecture Answer")
                    }

                    AnimatedVisibility(visible = showModelAnswer) {
                        Surface(
                            modifier = Modifier.padding(top = 8.dp),
                            color = ext.emerald.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ext.emerald.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = question.modelAnswer,
                                modifier = Modifier.padding(12.dp),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Quick Check: ${question.selfCheckQuestion}",
                        style = MaterialTheme.typography.labelLarge,
                        color = ext.cyan
                    )
                    Spacer(Modifier.height(6.dp))
                    question.selfCheckOptions.forEachIndexed { idx, opt ->
                        val isSelected = selectedOpt == idx
                        val border = when {
                            checked && idx == question.selfCheckCorrectIndex -> ext.emerald
                            checked && isSelected && idx != question.selfCheckCorrectIndex -> ext.rose
                            isSelected -> ext.cyan
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clickable {
                                    selectedOpt = idx
                                    checked = false
                                },
                            shape = RoundedCornerShape(10.dp),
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
                                Text(text = opt, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = {
                            checked = true
                            val ok = selectedOpt == question.selfCheckCorrectIndex
                            onSubmitSelfCheck(ok)
                        },
                        enabled = selectedOpt != null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Check Answer (+50 XP)")
                    }
                }
            }
        }
    }
}
