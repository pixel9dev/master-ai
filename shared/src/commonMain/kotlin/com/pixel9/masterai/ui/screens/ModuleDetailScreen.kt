package com.pixel9.masterai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixel9.masterai.data.curriculum.MasterAiCurriculum
import com.pixel9.masterai.ui.components.CodeSnippetCard
import com.pixel9.masterai.ui.components.StatusBadge
import com.pixel9.masterai.ui.theme.LocalMasterAiColors
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ModuleDetailScreen(
    moduleId: String,
    isCompleted: Boolean,
    bestScore: Int?,
    onBack: () -> Unit,
    onCompleteQuiz: (scorePercent: Int) -> Unit
) {
    val module = MasterAiCurriculum.findModule(moduleId) ?: return
    val track = MasterAiCurriculum.findTrack(module.trackId)
    val ext = LocalMasterAiColors.current

    val selectedAnswers = remember(moduleId) { mutableStateMapOf<String, Int>() }
    var submitted by remember(moduleId) { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track?.title ?: "AI Module",
                        style = MaterialTheme.typography.labelMedium,
                        color = ext.cyan
                    )
                    Text(text = module.title, style = MaterialTheme.typography.titleLarge)
                }
                if (isCompleted) {
                    StatusBadge(text = "Mastered ${bestScore ?: 100}%", color = ext.emerald)
                }
            }
        }

        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StatusBadge(text = "${module.estimatedMinutes} min read", color = ext.indigo)
                module.keySkills.forEach { skill ->
                    StatusBadge(text = skill, color = ext.cyan)
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Executive Brief", style = MaterialTheme.typography.titleMedium, color = ext.cyan)
                    Spacer(Modifier.height(6.dp))
                    Text(text = module.executiveSummary, style = MaterialTheme.typography.bodyLarge)
                    Spacer(Modifier.height(12.dp))
                    Text("Production Architecture Notes", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(6.dp))
                    module.architectureNotes.forEachIndexed { index, note ->
                        Row(modifier = Modifier.padding(vertical = 4.dp)) {
                            Text(
                                text = "${index + 1}. ",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.emerald
                            )
                            Text(text = note, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }

        item {
            CodeSnippetCard(snippet = module.codeSnippet)
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ext.rose.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, ext.rose.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = ext.rose)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Production Failure Mode to Avoid",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.rose
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(text = module.failureMode, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Mastery Checkpoint Quiz", style = MaterialTheme.typography.titleMedium, color = ext.amber)
                    Spacer(Modifier.height(10.dp))

                    module.quiz.forEachIndexed { qIdx, q ->
                        Text(
                            text = "Q${qIdx + 1}. ${q.prompt}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.height(6.dp))
                        val chosen = selectedAnswers[q.id]
                        q.options.forEachIndexed { optIdx, option ->
                            val isSelected = chosen == optIdx
                            val borderColor = when {
                                submitted && optIdx == q.correctIndex -> ext.emerald
                                submitted && isSelected && optIdx != q.correctIndex -> ext.rose
                                isSelected -> ext.cyan
                                else -> MaterialTheme.colorScheme.outlineVariant
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 3.dp)
                                    .clickable(enabled = !submitted) { selectedAnswers[q.id] = optIdx },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = borderColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(text = option, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                        if (submitted) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = q.explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.emerald
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                    }

                    Button(
                        onClick = {
                            if (!submitted) {
                                submitted = true
                                val correct = module.quiz.count { selectedAnswers[it.id] == it.correctIndex }
                                val pct = ((correct.toDouble() / module.quiz.size.coerceAtLeast(1)) * 100.0).roundToInt()
                                onCompleteQuiz(pct)
                            } else {
                                onBack()
                            }
                        },
                        enabled = submitted || selectedAnswers.size == module.quiz.size,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (!submitted) "Submit & Record Mastery (+80 XP)" else "Back to Learning Tracks")
                    }
                }
            }
        }
    }
}
