package com.pixel9.masterai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixel9.masterai.domain.engine.Formatters
import com.pixel9.masterai.domain.engine.PiiGuardrailEngine
import com.pixel9.masterai.domain.model.EnterpriseWorkflowType
import com.pixel9.masterai.domain.model.ModelTierOption
import com.pixel9.masterai.ui.components.SectionHeader
import com.pixel9.masterai.ui.components.StatusBadge
import com.pixel9.masterai.ui.state.LabSection
import com.pixel9.masterai.ui.state.MasterAiUiState
import com.pixel9.masterai.ui.theme.LocalMasterAiColors
import kotlin.math.roundToInt

@Composable
fun LabsScreen(
    state: MasterAiUiState,
    onSelectLab: (LabSection) -> Unit,
    onUpdateCostInput: (
        dailyRequests: Int?,
        avgInputTokens: Int?,
        cacheHitPercent: Int?,
        modelTier: ModelTierOption?,
        automationRatePercent: Int?
    ) -> Unit,
    onSelectWorkflow: (EnterpriseWorkflowType) -> Unit,
    onUpdatePiiPrompt: (String) -> Unit,
    onToggleDpdpControl: (String) -> Unit,
    onUnlockProLab: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "AI Architect Interactive Labs",
                subtitle = "Hands-on calculators & simulators for production enterprise decisions"
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LabSection.entries.forEach { section ->
                        val selected = state.selectedLab == section
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectLab(section) },
                            shape = RoundedCornerShape(50),
                            color = if (selected) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent,
                            border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant) else null
                        ) {
                            Text(
                                text = section.title,
                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        when (state.selectedLab) {
            LabSection.COST_ROI -> item {
                CostOptimizerLabContent(
                    state = state,
                    onUpdateCostInput = onUpdateCostInput,
                    onUnlockPro = { onUnlockProLab(MasterAiUiState.PRO_LAB_COST_REPORT) }
                )
            }

            LabSection.BLUEPRINT -> item {
                BlueprintLabContent(
                    state = state,
                    onSelectWorkflow = onSelectWorkflow,
                    onUnlockPro = { onUnlockProLab(MasterAiUiState.PRO_LAB_CHAOS_RUNBOOK) }
                )
            }

            LabSection.DPDP_PII -> item {
                DpdpGuardrailLabContent(
                    state = state,
                    onUpdatePiiPrompt = onUpdatePiiPrompt,
                    onToggleDpdpControl = onToggleDpdpControl
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CostOptimizerLabContent(
    state: MasterAiUiState,
    onUpdateCostInput: (Int?, Int?, Int?, ModelTierOption?, Int?) -> Unit,
    onUnlockPro: () -> Unit
) {
    val ext = LocalMasterAiColors.current
    val input = state.costInput
    val result = state.costResult
    val isProUnlocked = MasterAiUiState.PRO_LAB_COST_REPORT in state.progress.unlockedProLabIds

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, ext.cyan.copy(alpha = 0.35f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("LLM Inference Cost, Latency & ROI Modeler", style = MaterialTheme.typography.titleMedium)

                Text("Model Routing Strategy", style = MaterialTheme.typography.labelLarge, color = ext.cyan)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val chipColors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    ModelTierOption.entries.forEach { tier ->
                        FilterChip(
                            selected = input.modelTier == tier,
                            onClick = { onUpdateCostInput(null, null, null, tier, null) },
                            colors = chipColors,
                            label = { Text(tier.name.replace('_', ' ')) }
                        )
                    }
                }
                Text(
                    text = "${input.modelTier.displayName} \u2022 ${input.modelTier.providerHint}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                LabeledSlider(
                    label = "Daily Volume: ${Formatters.formatDecimal(input.dailyRequests.toDouble(), 0)} req/day",
                    value = input.dailyRequests.toFloat(),
                    range = 5_000f..250_000f,
                    onValueChange = { onUpdateCostInput((it / 5_000f).roundToInt() * 5_000, null, null, null, null) }
                )

                LabeledSlider(
                    label = "Avg Context Input: ${input.avgInputTokens} tokens",
                    value = input.avgInputTokens.toFloat(),
                    range = 500f..12_000f,
                    onValueChange = { onUpdateCostInput(null, (it / 250f).roundToInt() * 250, null, null, null) }
                )

                LabeledSlider(
                    label = "KV Prompt Cache Hit Rate: ${input.cacheHitPercent}%",
                    value = input.cacheHitPercent.toFloat(),
                    range = 0f..85f,
                    onValueChange = { onUpdateCostInput(null, null, it.roundToInt(), null, null) }
                )

                LabeledSlider(
                    label = "Ops Process Automation Rate: ${input.automationRatePercent}%",
                    value = input.automationRatePercent.toFloat(),
                    range = 20f..95f,
                    onValueChange = { onUpdateCostInput(null, null, null, null, it.roundToInt()) }
                )
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, ext.emerald.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Executive FinOps & SLA Output", style = MaterialTheme.typography.titleMedium, color = ext.emerald)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricBox("Monthly Spend", Formatters.formatUsd(result.monthlyInferenceCostUsd), ext.cyan, Modifier.weight(1f))
                    MetricBox("Monthly Saved", Formatters.formatUsd(result.monthlyInfraSavingsUsd), ext.emerald, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricBox("Blended Latency", "${result.blendedLatencyMs} ms", ext.amber, Modifier.weight(1f))
                    MetricBox("ROI Multiple", "${Formatters.formatDecimal(result.roiMultiple, 1)}x", ext.indigo, Modifier.weight(1f))
                }
                Surface(
                    color = ext.emerald.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "Annual Net Business Savings: ${Formatters.formatUsd(result.annualNetSavingsUsd)} (~INR ${Formatters.formatDecimal(result.annualNetSavingsInrCrores, 2)} Cr/yr)",
                            style = MaterialTheme.typography.labelLarge,
                            color = ext.emerald
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(text = result.architecturalRecommendation, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        ProPlaybookCard(
            title = "Pro Brief: CFO Business Case & 24-Engineer Pod Allocation",
            isUnlocked = isProUnlocked,
            unlockedBody = "Recommended FinOps Governance: Assign 1 Staff AI Platform engineer (25% FTE) to maintain Gateway semantic cache + weekly model routing evals. Cap per-workflow spend at 120% of baseline (${Formatters.formatUsd(result.monthlyInferenceCostUsd * 1.2)}/mo) and report verified hours saved vs Ops payroll ledger every sprint.",
            onUnlock = onUnlockPro
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BlueprintLabContent(
    state: MasterAiUiState,
    onSelectWorkflow: (EnterpriseWorkflowType) -> Unit,
    onUnlockPro: () -> Unit
) {
    val ext = LocalMasterAiColors.current
    val bp = state.blueprint
    val isProUnlocked = MasterAiUiState.PRO_LAB_CHAOS_RUNBOOK in state.progress.unlockedProLabIds

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val chipColors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
            EnterpriseWorkflowType.entries.forEach { wf ->
                FilterChip(
                    selected = state.selectedWorkflow == wf,
                    onClick = { onSelectWorkflow(wf) },
                    colors = chipColors,
                    label = { Text(wf.name.replace('_', ' ')) }
                )
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StatusBadge(text = bp.workflow.department, color = ext.indigo)
                Text(text = bp.title, style = MaterialTheme.typography.titleMedium)
                StatusBadge(text = bp.businessImpactMetric, color = ext.emerald)

                bp.nodes.forEach { node ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ext.cyan.copy(alpha = 0.3f))
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Node ${node.stepOrder}: ${node.nodeName}",
                                style = MaterialTheme.typography.labelLarge,
                                color = ext.cyan
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(text = node.responsibility, style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Stack: ${node.stackComponent}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.indigo
                            )
                            Text(
                                text = "Guardrail: ${node.guardrailNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = ext.amber
                            )
                        }
                    }
                }

                Text("AWS Services", style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    bp.awsServices.forEach { svc ->
                        StatusBadge(text = svc, color = ext.cyan)
                    }
                }
                Text("PostgreSQL Schema: ${bp.postgresSchemaHint}", style = MaterialTheme.typography.labelSmall, color = ext.emerald)
                Text("HITL Trigger: ${bp.humanInTheLoopTrigger}", style = MaterialTheme.typography.bodySmall)
                Text("Failure Recovery: ${bp.failureRecoveryPolicy}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        ProPlaybookCard(
            title = "Pro Runbook: Chaos Testing & Rollback Protocol",
            isUnlocked = isProUnlocked,
            unlockedBody = "1) Simulate Bedrock throttling (HTTP 429) to verify cross-region Converse failover < 800ms. 2) Inject synthetic PAN/Aadhaar strings in Textract output to confirm Gateway redaction catches 100% before LLM logs. 3) Kill worker pod mid-graph and confirm PostgresSaver resumes from exact checkpoint without duplicate ERP writes.",
            onUnlock = onUnlockPro
        )
    }
}

@Composable
private fun DpdpGuardrailLabContent(
    state: MasterAiUiState,
    onUpdatePiiPrompt: (String) -> Unit,
    onToggleDpdpControl: (String) -> Unit
) {
    val ext = LocalMasterAiColors.current
    val result = state.piiResult
    val scoreColor = when {
        result.guardrailComplianceScore >= 85 -> ext.emerald
        result.guardrailComplianceScore >= 60 -> ext.amber
        else -> ext.rose
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = ext.cyan)
                    Spacer(Modifier.width(8.dp))
                    Text("India DPDP Act 2023 PII Gateway Tester", style = MaterialTheme.typography.titleMedium)
                }

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val chipColors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    PiiGuardrailEngine.samplePayloads.forEach { (label, payload) ->
                        FilterChip(
                            selected = state.piiPromptText == payload,
                            onClick = { onUpdatePiiPrompt(payload) },
                            colors = chipColors,
                            label = { Text(label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = state.piiPromptText,
                    onValueChange = onUpdatePiiPrompt,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Test Enterprise Prompt Payload") },
                    minLines = 3,
                    maxLines = 5,
                    shape = RoundedCornerShape(12.dp)
                )

                Surface(
                    color = scoreColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, scoreColor.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "DPDP Compliance Score: ${result.guardrailComplianceScore}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = scoreColor
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(text = result.verdict, style = MaterialTheme.typography.bodySmall)
                    }
                }

                if (result.findings.isNotEmpty()) {
                    Text("Detected PII Entities (${result.findings.size})", style = MaterialTheme.typography.labelLarge)
                    result.findings.forEach { finding ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${finding.category.label}: ${finding.maskedToken}", style = MaterialTheme.typography.labelMedium)
                                StatusBadge(text = finding.dpdpSection, color = ext.rose)
                            }
                        }
                    }
                }

                Text("Gateway-Redacted LLM Payload", style = MaterialTheme.typography.labelLarge, color = ext.emerald)
                Surface(
                    color = ext.codeBackground,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ext.codeBorder)
                ) {
                    Text(
                        text = result.redactedPrompt,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.cyan
                    )
                }
            }
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("DPDP Act 2023 Architecture Controls", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(6.dp))
                PiiGuardrailEngine.mandatoryControls.forEach { control ->
                    val checked = control.id in state.progress.dpdpControlIds
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleDpdpControl(control.id) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = checked, onCheckedChange = { onToggleDpdpControl(control.id) })
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(control.title, style = MaterialTheme.typography.labelLarge)
                                StatusBadge(text = control.sectionRef, color = ext.indigo)
                            }
                            Text(
                                text = control.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProPlaybookCard(
    title: String,
    isUnlocked: Boolean,
    unlockedBody: String,
    onUnlock: () -> Unit
) {
    val ext = LocalMasterAiColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, (if (isUnlocked) ext.emerald else ext.amber).copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (isUnlocked) ext.emerald else ext.amber
                )
                Spacer(Modifier.width(8.dp))
                Text(text = title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusBadge(
                    text = if (isUnlocked) "Unlocked" else "Pro Playbook",
                    color = if (isUnlocked) ext.emerald else ext.amber
                )
            }
            if (isUnlocked) {
                Text(text = unlockedBody, style = MaterialTheme.typography.bodySmall)
            } else {
                Text(
                    text = "Unlock this senior architecture playbook and earn +40 XP toward your readiness score.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onUnlock, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Rounded.PlayCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Unlock Architecture Playbook (+40 XP)")
                }
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
private fun MetricBox(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.titleMedium, color = accent)
        }
    }
}
