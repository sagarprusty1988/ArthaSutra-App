package com.arthasutra.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arthasutra.app.data.AgentHubState
import com.arthasutra.app.data.GoalModel
import com.arthasutra.app.data.ResearchMetric
import com.arthasutra.app.data.ResearchSuggestion
import com.arthasutra.app.data.SpecialistAgent
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoalsTab(
    hubState: AgentHubState,
    isRefreshing: Boolean = false,
    isRunningAgent: Boolean = false,
    isNotifying: Boolean = false,
    onRefresh: () -> Unit,
    onAddGoal: (JSONObject) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onSuggestionFeedback: (sugId: String, status: String) -> Unit,
    onSaveAgentConfig: (JSONObject, onDone: (Boolean) -> Unit) -> Unit,
    onDeleteAgentKey: () -> Unit,
    onToggleAllAgents: (enabled: Boolean) -> Unit,
    onToggleSingleAgent: (agentId: String, paused: Boolean) -> Unit,
    onRunAgentNow: () -> Unit,
    onNotifyAllResearch: () -> Unit,
    onNotifySingleResearch: (sugId: String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = semanticColors()
    var showAddGoal by remember { mutableStateOf(false) }
    var showAgentSetup by remember { mutableStateOf(false) }
    var suggestionFilter by remember { mutableStateOf("new") }
    var selectedAgentFilter by remember { mutableStateOf<String?>(null) }
    var pendingDeleteGoalId by remember { mutableStateOf<String?>(null) }
    var expandedSuggestion by remember { mutableStateOf<ResearchSuggestion?>(null) }

    val pulseTransition = rememberInfiniteTransition(label = "agentPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulseAlpha",
    )

    val filteredSuggestions = remember(hubState.suggestions, suggestionFilter, selectedAgentFilter) {
        hubState.suggestions
            .filter { sug ->
                when (suggestionFilter) {
                    "saved" -> sug.status in listOf("saved", "acted")
                    "all" -> sug.status != "dismissed"
                    else -> sug.status == "new"
                }
            }
            .filter { sug ->
                selectedAgentFilter == null || sug.agentId == selectedAgentFilter
            }
    }

    val hasAnyNotifiableResearch = hubState.suggestions.any { it.status != "dismissed" }
    val lastScanFriendly = formatFriendlyTimestamp(hubState.lastScanAt.ifBlank { hubState.lastRunAt })
    val activeProviderLabel = hubState.provider.replaceFirstChar { it.uppercase() }

    val displayAgents = remember(hubState.agents, hubState.hasKey, hubState.enabled, hubState.goals.size) {
        if (hubState.agents.isNotEmpty()) hubState.agents
        else listOf(
            SpecialistAgent(
                id = "goal_planner",
                name = "Goal Planner",
                shortDesc = "Tracks ₹ targets, progress & SIP pace",
                enabled = false,
                paused = true,
                state = if (hubState.hasKey) "paused" else "needs_key",
                stateLabel = if (hubState.hasKey) "Paused" else "Setup Needed",
                headlineStat = "${hubState.goals.size} goals",
                subStat = "Add target to track",
                researchCount = 0,
                newCount = 0,
            ),
            SpecialistAgent(
                id = "market_watcher",
                name = "Market Watcher",
                shortDesc = "Watches NIFTY, SENSEX & your watchlist",
                enabled = false,
                paused = true,
                state = if (hubState.hasKey) "paused" else "needs_key",
                stateLabel = if (hubState.hasKey) "Paused" else "Setup Needed",
                headlineStat = "Live Scan",
                subStat = "30m market checks",
                researchCount = 0,
                newCount = 0,
            ),
            SpecialistAgent(
                id = "risk_guard",
                name = "Risk Guard",
                shortDesc = "Spots concentration & big swings",
                enabled = false,
                paused = true,
                state = if (hubState.hasKey) "paused" else "needs_key",
                stateLabel = if (hubState.hasKey) "Paused" else "Setup Needed",
                headlineStat = "Ready",
                subStat = "Auto risk checks",
                researchCount = 0,
                newCount = 0,
            ),
        )
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
        ) {
            // 1. Live Command Hero Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (hubState.anyAgentWorking) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                        },
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                IconBadge(
                                    Icons.Rounded.AutoAwesome,
                                    if (hubState.anyAgentWorking) MaterialTheme.colorScheme.primary else colors.amber,
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .alpha(if (hubState.anyAgentWorking || isRunningAgent) pulseAlpha else 1f)
                                                .background(
                                                    when {
                                                        isRunningAgent -> MaterialTheme.colorScheme.primary
                                                        hubState.anyAgentWorking -> colors.green
                                                        hubState.hasKey -> colors.amber
                                                        else -> MaterialTheme.colorScheme.outline
                                                    },
                                                ),
                                        )
                                        Text(
                                            text = when {
                                                isRunningAgent -> "Agents Researching..."
                                                hubState.anyAgentWorking -> "${hubState.activeAgentCount} Agents Working"
                                                hubState.hasKey -> "Agents Paused"
                                                else -> "Meet Your AI Team"
                                            },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Text(
                                        text = if (hubState.hasKey) {
                                            "$activeProviderLabel • ${hubState.modelId} • ${hubState.runsToday}/${hubState.maxRunsPerDay} runs today"
                                        } else {
                                            "Bring your key once — your 3 agents watch goals & markets automatically"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            IconButton(onClick = onRefresh) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh goals and agents")
                            }
                        }

                        // Background scan & privacy status
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = buildString {
                                    append(hubState.nextCheckLabel)
                                    if (lastScanFriendly.isNotBlank()) append(" • Scan $lastScanFriendly")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        if (hubState.lastErrorFriendly.isNotBlank()) {
                            Text(hubState.lastErrorFriendly, style = MaterialTheme.typography.bodySmall, color = colors.red)
                        }

                        // Controls row
                        if (hubState.hasKey) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = onRunAgentNow,
                                    enabled = !isRunningAgent && hubState.activeAgentCount > 0,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (isRunningAgent) "Running..." else "Run Now", maxLines = 1)
                                }
                                FilledTonalButton(
                                    onClick = { onToggleAllAgents(!hubState.enabled) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(
                                        if (hubState.enabled) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (hubState.enabled) "Pause All" else "Resume All", maxLines = 1)
                                }
                                IconButton(onClick = { showAgentSetup = true }) {
                                    Icon(Icons.Rounded.Tune, contentDescription = "Agent settings")
                                }
                            }
                            if (hasAnyNotifiableResearch) {
                                OutlinedButton(
                                    onClick = onNotifyAllResearch,
                                    enabled = !isNotifying,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (isNotifying) "Sending digest..." else "Notify All Research (${hubState.suggestions.count { it.status != "dismissed" }})")
                                }
                            }
                        } else {
                            Button(
                                onClick = { showAgentSetup = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Start Your AI Team (Free-Tier Available)")
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                hubState.isolationNote,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                            )
                        }
                    }
                }
            }

            // 2. Live Market Pulse Strip (if snapshot available)
            if (hubState.marketSnapshot.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        hubState.marketSnapshot.forEach { m ->
                            val isUp = m.changePct >= 0.0
                            val toneColor = if (isUp) colors.green else colors.red
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(m.name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text("${"%,.0f".format(m.price)}", style = MaterialTheme.typography.labelMedium)
                                    Text(
                                        "${if (isUp) "+" else ""}${"%.2f".format(m.changePct)}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = toneColor,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Interactive Specialist Agents Strip
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Your Active Agents", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (selectedAgentFilter != null) {
                            TextButton(onClick = { selectedAgentFilter = null }) {
                                Text("Show All")
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        displayAgents.forEach { agent ->
                            val isSelected = selectedAgentFilter == agent.id
                            SpecialistAgentCard(
                                agent = agent,
                                selected = isSelected,
                                canToggle = hubState.hasKey && hubState.enabled,
                                onSelect = {
                                    selectedAgentFilter = if (isSelected) null else agent.id
                                },
                                onTogglePause = {
                                    onToggleSingleAgent(agent.id, !agent.paused)
                                },
                            )
                        }
                    }
                }
            }

            // 4. Research Ideas with Numbers Header + Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Research With Numbers", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (hasAnyNotifiableResearch) {
                            TextButton(onClick = onNotifyAllResearch, enabled = !isNotifying) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Notify All")
                            }
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("new" to "New (${hubState.suggestions.count { it.status == "new" }})", "saved" to "Saved", "all" to "All").forEach { (key, label) ->
                            FilterChip(
                                selected = suggestionFilter == key,
                                onClick = { suggestionFilter = key },
                                label = { Text(label) },
                            )
                        }
                        if (selectedAgentFilter != null) {
                            val label = displayAgents.firstOrNull { it.id == selectedAgentFilter }?.name ?: "Agent"
                            FilterChip(
                                selected = true,
                                onClick = { selectedAgentFilter = null },
                                label = { Text("$label ×") },
                            )
                        }
                    }
                    Text(
                        "Educational research with verified context numbers — not SEBI investment advice.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (filteredSuggestions.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                        Text(
                            if (hubState.hasKey) "No findings in this filter yet. Tap Run Now above or wait for the next 30-min scan."
                            else "Connect your API key above to let Goal Planner, Market Watcher & Risk Guard post numbers here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                }
            } else {
                items(filteredSuggestions, key = { it.id }) { sug ->
                    ResearchSuggestionCard(
                        suggestion = sug,
                        onExpand = { expandedSuggestion = sug },
                        onNotifyOne = { onNotifySingleResearch(sug.id) },
                        onFeedback = { status -> onSuggestionFeedback(sug.id, status) },
                        onOpenUrl = onOpenUrl,
                    )
                }
            }

            // 5. My Goals Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("My Goals (${hubState.goals.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Button(onClick = { showAddGoal = true }, shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Goal")
                    }
                }
            }

            if (hubState.goals.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                        Row(modifier = Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Rounded.Flag, colors.blue)
                            Text(
                                "Add a goal like Retirement, Home, or Child Education so your Goal Planner computes exact SIP & gap numbers.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(hubState.goals, key = { it.id }) { goal ->
                    GoalCard(goal = goal, onDelete = { pendingDeleteGoalId = goal.id })
                }
            }
        }
    }

    // Add Goal Dialog
    if (showAddGoal) {
        AddGoalDialog(
            onDismiss = { showAddGoal = false },
            onSave = { obj ->
                onAddGoal(obj)
                showAddGoal = false
            },
        )
    }

    // Delete Goal Confirm
    pendingDeleteGoalId?.let { idToDel ->
        AlertDialog(
            onDismissRequest = { pendingDeleteGoalId = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Remove this goal?", fontWeight = FontWeight.Bold) },
            text = { Text("Your Goal Planner will stop tracking numbers for this goal.") },
            confirmButton = {
                Button(onClick = { onDeleteGoal(idToDel); pendingDeleteGoalId = null }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteGoalId = null }) { Text("Keep") } },
        )
    }

    // Expanded Research Detail Bottom Sheet
    expandedSuggestion?.let { sug ->
        ResearchDetailSheet(
            suggestion = sug,
            onDismiss = { expandedSuggestion = null },
            onNotify = {
                onNotifySingleResearch(sug.id)
                expandedSuggestion = null
            },
            onFeedback = { status ->
                onSuggestionFeedback(sug.id, status)
                expandedSuggestion = null
            },
            onOpenUrl = onOpenUrl,
        )
    }

    // Agent Setup Sheet
    if (showAgentSetup) {
        AgentSetupSheet(
            hubState = hubState,
            onDismiss = { showAgentSetup = false },
            onSave = { payload ->
                onSaveAgentConfig(payload) { ok -> if (ok) showAgentSetup = false }
            },
            onDeleteKey = {
                onDeleteAgentKey()
                showAgentSetup = false
            },
        )
    }
}

@Composable
private fun SpecialistAgentCard(
    agent: SpecialistAgent,
    selected: Boolean,
    canToggle: Boolean,
    onSelect: () -> Unit,
    onTogglePause: () -> Unit,
) {
    val colors = semanticColors()
    val icon: ImageVector = when (agent.id) {
        "market_watcher" -> Icons.AutoMirrored.Rounded.ShowChart
        "risk_guard" -> Icons.Rounded.Shield
        else -> Icons.Rounded.Flag
    }
    val statusColor = when (agent.state) {
        "watching" -> colors.green
        "paused" -> colors.amber
        "error" -> colors.red
        "limit_reached" -> colors.amber
        else -> MaterialTheme.colorScheme.outline
    }

    Card(
        onClick = onSelect,
        shape = RoundedCornerShape(20.dp),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier.width(164.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(icon, contentDescription = null, tint = statusColor, modifier = Modifier.size(20.dp))
                if (canToggle) {
                    IconButton(
                        onClick = onTogglePause,
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            if (agent.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = if (agent.paused) "Resume ${agent.name}" else "Pause ${agent.name}",
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else {
                    Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                }
            }
            Text(agent.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(agent.headlineStat.ifBlank { "Ready" }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, maxLines = 1)
            Text(agent.subStat.ifBlank { agent.stateLabel }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            StatusPill(
                text = if (agent.researchCount > 0) "${agent.stateLabel} • ${agent.researchCount}" else agent.stateLabel,
                color = statusColor,
            )
        }
    }
}

@Composable
private fun MetricsGrid(metrics: List<ResearchMetric>) {
    if (metrics.isEmpty()) return
    val colors = semanticColors()
    val rows = metrics.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        rows.forEach { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                pair.forEach { m ->
                    val toneColor: Color = when (m.tone) {
                        "positive" -> colors.green
                        "negative" -> colors.red
                        "warning" -> colors.amber
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.weight(1f),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(m.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(m.value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (m.delta.isNotBlank()) {
                                Text(m.delta, style = MaterialTheme.typography.labelSmall, color = toneColor, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResearchSuggestionCard(
    suggestion: ResearchSuggestion,
    onExpand: () -> Unit,
    onNotifyOne: () -> Unit,
    onFeedback: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = semanticColors()
    val pillColor = when (suggestion.agentId) {
        "market_watcher" -> colors.green
        "risk_guard" -> colors.amber
        else -> colors.blue
    }
    Card(
        onClick = onExpand,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    StatusPill(suggestion.agentName, pillColor)
                    Text(formatFriendlyTimestamp(suggestion.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                IconButton(onClick = onNotifyOne, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = "Notify this research", modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
            Text(suggestion.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            if (suggestion.metrics.isNotEmpty()) {
                MetricsGrid(suggestion.metrics)
            }
            Text(suggestion.summary, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (suggestion.relatedSymbols.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    suggestion.relatedSymbols.forEach { sym ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable {
                                val url = if (sym.startsWith("INF")) "https://coin.zerodha.com/mf/fund/$sym"
                                else "https://kite.zerodha.com/chart/ext/tvc/NSE/$sym"
                                onOpenUrl(url)
                            },
                        ) {
                            Text(sym, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                    }
                }
            }
            if (suggestion.status == "new") {
                HorizontalDivider()
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = { onFeedback("dismissed") }) {
                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Dismiss")
                    }
                    Button(onClick = { onFeedback("saved") }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ResearchDetailSheet(
    suggestion: ResearchSuggestion,
    onDismiss: () -> Unit,
    onNotify: () -> Unit,
    onFeedback: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = semanticColors()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                StatusPill("${suggestion.agentName} • ${suggestion.categoryLabel}", colors.blue)
                Text(suggestion.confidence.replaceFirstChar { it.uppercase() } + " confidence", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(suggestion.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (suggestion.metrics.isNotEmpty()) {
                MetricsGrid(suggestion.metrics)
            }
            Text(suggestion.summary, style = MaterialTheme.typography.bodyMedium)
            if (suggestion.rationale.isNotBlank()) {
                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Why this matters", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        Text(suggestion.rationale, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (suggestion.relatedSymbols.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    suggestion.relatedSymbols.forEach { sym ->
                        FilterChip(
                            selected = false,
                            onClick = {
                                val url = if (sym.startsWith("INF")) "https://coin.zerodha.com/mf/fund/$sym"
                                else "https://kite.zerodha.com/chart/ext/tvc/NSE/$sym"
                                onOpenUrl(url)
                            },
                            label = { Text("Open $sym") },
                        )
                    }
                }
            }
            Button(onClick = onNotify, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Notify Me About This")
            }
            if (suggestion.status == "new") {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onFeedback("dismissed") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                        Text("Dismiss")
                    }
                    FilledTonalButton(onClick = { onFeedback("saved") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) {
                        Text("Save Idea")
                    }
                }
            }
        }
    }
}

@Composable
private fun GoalCard(goal: GoalModel, onDelete: () -> Unit) {
    val colors = semanticColors()
    val target = goal.targetAmount
    val pct = if (target != null && target > 0.0) (goal.currentAmount / target).toFloat().coerceIn(0f, 1f) else 0f
    val risk = goal.riskLevel.replaceFirstChar { it.uppercase() }

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconBadge(Icons.Rounded.Flag, colors.blue)
                    Column {
                        Text(goal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(
                            buildString {
                                append(risk)
                                if (goal.targetDate.isNotBlank()) append(" • Target ${goal.targetDate}")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete goal", tint = colors.red)
                }
            }
            if (target != null && target > 0.0) {
                LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth())
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${formatInr(goal.currentAmount, 0)} saved (${"%.0f".format(pct * 100)}%)", style = MaterialTheme.typography.labelSmall, color = colors.green, fontWeight = FontWeight.SemiBold)
                    Text("Goal: ${formatInr(target, 0)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val extraMetrics = buildList {
                    goal.remainingAmount?.let { if (it > 0) add(ResearchMetric("Gap Left", formatInr(it, 0))) }
                    goal.requiredMonthlySip?.let {
                        val onTrack = goal.monthlySip > 0 && goal.monthlySip >= it
                        add(
                            ResearchMetric(
                                label = "Req. SIP/mo",
                                value = formatInr(it, 0),
                                delta = if (goal.monthlySip > 0) "Now ${formatInr(goal.monthlySip, 0)}" else "",
                                tone = if (onTrack) "positive" else "warning",
                            ),
                        )
                    }
                }
                if (extraMetrics.isNotEmpty()) MetricsGrid(extraMetrics)
            } else if (goal.monthlySip > 0.0) {
                Text("Monthly SIP: ${formatInr(goal.monthlySip, 0)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (goal.intentNotes.isNotBlank()) {
                Text(goal.intentNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddGoalDialog(onDismiss: () -> Unit, onSave: (JSONObject) -> Unit) {
    var title by remember { mutableStateOf("") }
    var goalType by remember { mutableStateOf("wealth") }
    var target by remember { mutableStateOf("") }
    var current by remember { mutableStateOf("") }
    var sip by remember { mutableStateOf("") }
    var targetDate by remember { mutableStateOf("") }
    var risk by remember { mutableStateOf("moderate") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = { Text("Add a Goal", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Goal Name (e.g. Retirement)") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("wealth" to "Wealth", "retirement" to "Retirement", "education" to "Education", "house" to "Home", "emergency" to "Safety").forEach { (k, lbl) ->
                        FilterChip(selected = goalType == k, onClick = { goalType = k }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = current, onValueChange = { current = it }, label = { Text("Saved So Far (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = sip, onValueChange = { sip = it }, label = { Text("Monthly SIP (₹, optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = targetDate, onValueChange = { targetDate = it }, label = { Text("Target Year/Date (e.g. 2035-06)") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("conservative" to "Low Risk", "moderate" to "Balanced", "aggressive" to "High Growth").forEach { (k, lbl) ->
                        FilterChip(selected = risk == k, onClick = { risk = k }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Your preference (optional)") }, shape = RoundedCornerShape(14.dp))
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val obj = JSONObject()
                        .put("title", title.trim())
                        .put("goalType", goalType)
                        .put("currentAmount", current.toDoubleOrNull() ?: 0.0)
                        .put("monthlySip", sip.toDoubleOrNull() ?: 0.0)
                        .put("targetDate", targetDate.trim())
                        .put("riskLevel", risk)
                        .put("intentNotes", notes.trim())
                    target.toDoubleOrNull()?.let { obj.put("targetAmount", it) }
                    onSave(obj)
                },
                enabled = title.isNotBlank(),
            ) { Text("Save Goal") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AgentSetupSheet(
    hubState: AgentHubState,
    onDismiss: () -> Unit,
    onSave: (JSONObject) -> Unit,
    onDeleteKey: () -> Unit,
) {
    val colors = semanticColors()
    var provider by remember { mutableStateOf(hubState.provider.ifBlank { "gemini" }) }
    var modelId by remember { mutableStateOf(hubState.modelId.ifBlank { "gemini-3.1-flash-lite" }) }
    var schedule by remember { mutableStateOf(hubState.schedule.ifBlank { "always_on" }) }
    var apiKey by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }

    val providerModels = hubState.models.filter { it.provider == provider }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Configure Your AI Team", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Strictly private to your account. Your key is encrypted on the server, never shown again, and you can pause or delete it anytime.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("gemini", "Gemini", com.arthasutra.app.data.AiApp.GEMINI),
                    Triple("openai", "OpenAI", com.arthasutra.app.data.AiApp.CHATGPT),
                    Triple("anthropic", "Claude", com.arthasutra.app.data.AiApp.CLAUDE),
                ).forEach { (pid, lbl, aiApp) ->
                    FilterChip(
                        selected = provider == pid,
                        onClick = {
                            provider = pid
                            val firstRec = hubState.models.firstOrNull { it.provider == pid && it.recommended }
                                ?: hubState.models.firstOrNull { it.provider == pid }
                            if (firstRec != null) modelId = firstRec.modelId
                        },
                        leadingIcon = { AiBrandGlyph(app = aiApp, size = 18.dp) },
                        label = { Text(lbl) },
                    )
                }
            }

            providerModels.forEach { m ->
                val selected = modelId == m.modelId
                Surface(
                    onClick = { modelId = m.modelId },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(m.label.ifBlank { m.modelId }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            if (m.recommended) StatusPill("Recommended", colors.green)
                        }
                        Text("${m.badge} • ${m.estMonthlyCost}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text(if (hubState.hasKey) "Replace API Key (saved: ${hubState.apiKeyPrefix})" else "Paste API Key") },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showKey = !showKey }) {
                        Icon(if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null)
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )

            Text("Background Automation Mode (IST)", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "always_on" to "Always Active (30m)",
                    "daily_morning" to "9 AM Daily",
                    "daily_evening" to "4:30 PM Daily",
                    "weekly" to "Weekly",
                    "manual_only" to "Manual Only",
                ).forEach { (k, lbl) ->
                    FilterChip(selected = schedule == k, onClick = { schedule = k }, label = { Text(lbl) })
                }
            }

            Button(
                onClick = {
                    val payload = JSONObject()
                        .put("provider", provider)
                        .put("modelId", modelId)
                        .put("schedule", schedule)
                        .put("enabled", true)
                        .put("maxRunsPerDay", if (schedule == "always_on") 4 else 2)
                    if (apiKey.isNotBlank()) payload.put("apiKey", apiKey.trim())
                    onSave(payload)
                },
                enabled = hubState.hasKey || apiKey.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Text(if (apiKey.isNotBlank()) "Test & Save Key" else "Save Settings", fontWeight = FontWeight.SemiBold)
            }

            if (hubState.hasKey) {
                TextButton(onClick = onDeleteKey, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Remove Saved API Key & Stop Agents", color = colors.red)
                }
            }
        }
    }
}
