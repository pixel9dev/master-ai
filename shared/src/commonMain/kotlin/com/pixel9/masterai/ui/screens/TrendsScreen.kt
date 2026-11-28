package com.pixel9.masterai.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pixel9.masterai.domain.model.AiTrendItem
import com.pixel9.masterai.domain.model.TrendCategory
import com.pixel9.masterai.domain.model.TrendSourceType
import com.pixel9.masterai.ui.components.SectionHeader
import com.pixel9.masterai.ui.components.StatusBadge
import com.pixel9.masterai.ui.state.MasterAiUiState
import com.pixel9.masterai.ui.theme.LocalMasterAiColors

@Composable
fun TrendsScreen(
    state: MasterAiUiState,
    onRefresh: () -> Unit,
    onSelectCategory: (TrendCategory) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleBookmarkedOnly: () -> Unit,
    onToggleBookmark: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenLinkedTrack: (String) -> Unit
) {
    val ext = LocalMasterAiColors.current
    val filteredItems = remember(
        state.trendFeed.items,
        state.trendCategory,
        state.trendSearchQuery,
        state.bookmarkedTrendsOnly,
        state.progress.bookmarkedTrendIds
    ) {
        state.trendFeed.items.filter { item ->
            val matchesCat = state.trendCategory == TrendCategory.ALL || item.category == state.trendCategory
            val q = state.trendSearchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                item.title.contains(q, ignoreCase = true) ||
                item.summary.contains(q, ignoreCase = true) ||
                item.actionTags.any { it.contains(q, ignoreCase = true) }
            val matchesSaved = !state.bookmarkedTrendsOnly || item.id in state.progress.bookmarkedTrendIds
            matchesCat && matchesQuery && matchesSaved
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Live AI Trends & Radar",
                subtitle = state.trendFeed.lastSyncMessage,
                trailing = {
                    Button(
                        onClick = onRefresh,
                        enabled = !state.trendFeed.isRefreshing,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        if (state.trendFeed.isRefreshing) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        Spacer(Modifier.width(6.dp))
                        Text("Sync")
                    }
                }
            )
        }

        item {
            OutlinedTextField(
                value = state.trendSearchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search LangGraph, Bedrock, pgvector, DPDP...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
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
                    selected = state.bookmarkedTrendsOnly,
                    onClick = onToggleBookmarkedOnly,
                    colors = chipColors,
                    label = { Text("Saved (${state.progress.bookmarkedTrendIds.size})") }
                )
                TrendCategory.entries.forEach { category ->
                    FilterChip(
                        selected = state.trendCategory == category,
                        onClick = { onSelectCategory(category) },
                        colors = chipColors,
                        label = { Text(category.label) }
                    )
                }
            }
        }

        if (filteredItems.isEmpty()) {
            item(contentType = "empty_trends") {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    Text(
                        text = "No matching trends for current filters. Clear search or tap Sync.",
                        modifier = Modifier.padding(18.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = ext.amber
                    )
                }
            }
        } else {
            items(filteredItems, key = { it.id }, contentType = { "trend_card" }) { item ->
                TrendCard(
                    item = item,
                    isBookmarked = item.id in state.progress.bookmarkedTrendIds,
                    onToggleBookmark = { onToggleBookmark(item.id) },
                    onOpenUrl = { onOpenUrl(item.url) },
                    onOpenLinkedTrack = { onOpenLinkedTrack(item.linkedTrackId) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TrendCard(
    item: AiTrendItem,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onOpenUrl: () -> Unit,
    onOpenLinkedTrack: () -> Unit
) {
    val ext = LocalMasterAiColors.current
    val sourceColor = when (item.sourceType) {
        TrendSourceType.STRATEGIC_RADAR -> ext.emerald
        TrendSourceType.HF_DAILY_PAPERS -> ext.amber
        TrendSourceType.HN_ENGINEERING -> ext.cyan
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(15.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusBadge(text = item.sourceType.badge, color = sourceColor)
                    StatusBadge(text = "Impact ${item.impactScore}", color = ext.indigo)
                }
                IconButton(onClick = onToggleBookmark, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = "Save trend",
                        tint = if (isBookmarked) ext.amber else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(text = item.title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                text = item.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(8.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, ext.cyan.copy(alpha = 0.25f))
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text("Why Hiring Managers Ask This", style = MaterialTheme.typography.labelMedium, color = ext.cyan)
                    Spacer(Modifier.height(2.dp))
                    Text(text = item.whyItMattersForRole, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item.actionTags.forEach { tag ->
                    StatusBadge(text = tag, color = MaterialTheme.colorScheme.secondary)
                }
                StatusBadge(text = item.publishedLabel, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenUrl,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Source")
                }
                Button(
                    onClick = onOpenLinkedTrack,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("Master Skill")
                }
            }
        }
    }
}
