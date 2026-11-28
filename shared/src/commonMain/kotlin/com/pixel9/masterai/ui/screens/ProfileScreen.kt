package com.pixel9.masterai.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Architecture
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixel9.masterai.ui.components.SectionHeader
import com.pixel9.masterai.ui.components.StatusBadge
import com.pixel9.masterai.ui.state.MasterAiUiState
import com.pixel9.masterai.ui.theme.LocalMasterAiColors

@Composable
fun ProfileScreen(
    state: MasterAiUiState,
    onToggleTheme: () -> Unit,
    onShareTranscript: () -> Unit
) {
    val ext = LocalMasterAiColors.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(contentType = "header") {
            SectionHeader(
                title = "Engineer Profile & Portfolio",
                subtitle = "Kotlin Multiplatform · AI Engineer Readiness"
            )
        }

        item(contentType = "readiness_card") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, ext.cyan.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Portfolio Readiness", style = MaterialTheme.typography.titleMedium)
                        StatusBadge(text = state.readiness.rank.title, color = ext.indigo)
                    }
                    Text(
                        text = "Overall Score: ${state.readiness.overallPercent}% · ${state.progress.xp} XP · ${state.readiness.completedModules}/${state.readiness.totalModules} Modules · ${state.progress.answeredInterviewIds.size} Interview Scenarios",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onShareTranscript,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Share AI Engineer Readiness Transcript")
                    }
                }
            }
        }

        item(contentType = "prefs_card") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = ext.cyan)
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text("Midnight Navy Mode", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Switch between Studio Light and Midnight Navy dark theme",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(checked = state.progress.darkThemeEnabled, onCheckedChange = { onToggleTheme() })
                    }
                }
            }
        }

        item(contentType = "architecture_card") {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Architecture, contentDescription = null, tint = ext.indigo)
                        Spacer(Modifier.width(8.dp))
                        Text("KMP Multiplatform Architecture", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "• :shared/commonMain — Compose Multiplatform UI, UDF ViewModel, Readiness Engine, Cost/ROI Modeler, DPDP PII Guardrail Engine, LangGraph Blueprint Generator, Ktor Live Trends Client.\n• :shared/androidMain & :androidApp — OkHttp Ktor client, SharedPreferences persistence, edge-to-edge Activity.\n• :shared/iosMain & iosApp — SwiftUI host, MainViewController, Darwin Ktor client, NSUserDefaults.\n• :shared/jvmMain & commonTest — Desktop JVM target and cross-platform automated unit tests.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
