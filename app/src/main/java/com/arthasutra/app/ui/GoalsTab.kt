package com.arthasutra.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.arthasutra.app.data.AiApp
import com.arthasutra.app.data.GoalModel
import com.arthasutra.app.data.ResearchMetric
import com.arthasutra.app.data.ResearchSuggestion
import com.arthasutra.app.data.SpecialistAgent
import org.json.JSONObject
import java.time.LocalDate

private data class GoalTemplate(
    val title: String,
    val goalType: String,
    val targetAmount: String,
    val monthlySip: String,
    val yearsAhead: Int,
    val riskLevel: String,
    val subtitle: String,
    val icon: ImageVector,
)

private val INDIAN_GOAL_TEMPLATES = listOf(
    GoalTemplate("Retirement Plan", "retirement", "30000000", "25000", 20, "moderate", "₹3 Cr • 20 yrs", Icons.Rounded.Savings),
    GoalTemplate("Buy a Car", "custom", "1500000", "25000", 4, "conservative", "₹15 L • 4 yrs", Icons.Rounded.DirectionsCar),
    GoalTemplate("Buy a House", "house", "10000000", "50000", 8, "moderate", "₹1 Cr • 8 yrs", Icons.Rounded.Home),
    GoalTemplate("Destination Marriage", "custom", "2500000", "40000", 3, "conservative", "₹25 L • 3 yrs", Icons.Rounded.Celebration),
    GoalTemplate("Child Education", "education", "5000000", "20000", 12, "moderate", "₹50 L • 12 yrs", Icons.Rounded.School),
    GoalTemplate("Emergency Fund", "emergency", "600000", "20000", 1, "conservative", "₹6 L • 1 yr", Icons.Rounded.Security),
    GoalTemplate("World Tour", "custom", "500000", "15000", 2, "conservative", "₹5 L • 2 yrs", Icons.Rounded.FlightTakeoff),
    GoalTemplate("Wealth & Tax Saver", "wealth", "1500000", "12500", 5, "aggressive", "₹15 L • 5 yrs", Icons.Rounded.Flag),
)

private fun apiKeyUrlFor(provider: String): Pair<String, String> = when (provider.lowercase()) {
    "openai" -> "Get OpenAI API Key" to "https://platform.openai.com/api-keys"
    "anthropic" -> "Get Claude API Key" to "https://console.anthropic.com/settings/keys"
    else -> "Get Free Gemini API Key" to "https://aistudio.google.com/app/apikey"
}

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
    onSaveAgentConfig: (JSONObject, onDone: (ok: Boolean, message: String) -> Unit) -> Unit,
    onRecheckAgentKey: (onDone: (ok: Boolean, message: String) -> Unit) -> Unit = { cb -> cb(false, "Recheck unavailable") },
    onDeleteAgentKey: () -> Unit,
    onToggleGoal: (goalId: String, active: Boolean?, cadence: String?) -> Unit = { _, _, _ -> },
    onApproveExtraRuns: (extraRuns: Int) -> Unit = {},
    onSendAgentMessage: (targetAgent: String, text: String, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit = { _, _, cb -> cb(false, "Unavailable") },
    onToggleAllAgents: (enabled: Boolean) -> Unit,
    onToggleSingleAgent: (agentId: String, paused: Boolean) -> Unit,
    onRunAgentNow: () -> Unit,
    onNotifyAllResearch: () -> Unit,
    onNotifySingleResearch: (sugId: String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = semanticColors()
    var activeSection by remember { mutableStateOf("goals") } // goals | ideas | team
    var pendingTemplate by remember { mutableStateOf<GoalTemplate?>(null) }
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
            .filter { sug -> selectedAgentFilter == null || sug.agentId == selectedAgentFilter }
    }

    val displayAgents = remember(hubState.agents, hubState.hasKey, hubState.goals.size) {
        if (hubState.agents.isNotEmpty()) hubState.agents
        else listOf(
            SpecialistAgent("goal_planner", "Goal Planner", "Tracks ₹ targets & SIP pace", false, true, if (hubState.hasKey) "paused" else "needs_key", if (hubState.hasKey) "Paused" else "Setup Needed", "${hubState.goals.size} goals", "Tap to filter", 0, 0),
            SpecialistAgent("market_watcher", "Market Watcher", "Watches NIFTY & watchlist", false, true, if (hubState.hasKey) "paused" else "needs_key", if (hubState.hasKey) "Paused" else "Setup Needed", "Live Scan", "30m checks", 0, 0),
            SpecialistAgent("risk_guard", "Risk Guard", "Spots big swings & risk", false, true, if (hubState.hasKey) "paused" else "needs_key", if (hubState.hasKey) "Paused" else "Setup Needed", "Ready", "Auto checks", 0, 0),
        )
    }

    val hasAnyNotifiable = hubState.suggestions.any { it.status != "dismissed" }
    val newCount = hubState.suggestions.count { it.status == "new" }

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
            // 1. Clean Slim Status Strip (no heavy clutter!)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (hubState.anyAgentWorking) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                        },
                    ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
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
                            Column {
                                Text(
                                    text = when {
                                        isRunningAgent -> "Researching now..."
                                        hubState.anyAgentWorking -> "${hubState.activeAgentCount} Live Agents Working"
                                        hubState.hasKey -> "Agents Paused"
                                        else -> "Set up Live Agents"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (hubState.hasKey) {
                                        val verifiedTxt = if (hubState.lastStatus in listOf("verified", "ok")) "Verified • " else ""
                                        "$verifiedTxt${hubState.provider.replaceFirstChar { it.uppercase() }} • ${hubState.runsToday}/${hubState.maxRunsPerDay} runs"
                                    } else {
                                        "Private • Free-tier key link inside"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (hubState.hasKey) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = onRunAgentNow,
                                    enabled = !isRunningAgent && hubState.activeAgentCount > 0,
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Run agents now", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(
                                    onClick = { onToggleAllAgents(!hubState.enabled) },
                                    modifier = Modifier.size(36.dp),
                                ) {
                                    Icon(
                                        if (hubState.enabled) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (hubState.enabled) "Pause all agents" else "Resume all agents",
                                    )
                                }
                                IconButton(onClick = { showAgentSetup = true }, modifier = Modifier.size(36.dp)) {
                                    Icon(Icons.Rounded.Tune, contentDescription = "Agent settings")
                                }
                            }
                        } else {
                            FilledTonalButton(
                                onClick = { showAgentSetup = true },
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Set Up")
                            }
                        }
                    }
                }
            }

            if (hubState.usage.approvalRequired) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = colors.amber.copy(alpha = 0.16f)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Free Quota Reached — Approval Needed", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = colors.amber)
                            Text(
                                "${hubState.usage.runsToday}/${hubState.usage.effectiveDailyLimit} runs used today (${hubState.usage.runsMonth}/${hubState.usage.monthlyQuotaLimit} this month). Agents are paused so you avoid unexpected billing.",
                                style = MaterialTheme.typography.bodySmall,
                            )
                            Button(onClick = { onApproveExtraRuns(3) }, shape = RoundedCornerShape(12.dp)) {
                                Text("Approve +3 Extra Runs")
                            }
                        }
                    }
                }
            }

            if (hubState.lastErrorFriendly.isNotBlank()) {
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = colors.red.copy(alpha = 0.12f), modifier = Modifier.fillMaxWidth()) {
                        Text(hubState.lastErrorFriendly, style = MaterialTheme.typography.bodySmall, color = colors.red, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            // 2. Clean 3-Way Segmented Switcher (keeps Tab 1 super calm & focused!)
            item {
                val segments = listOf(
                    "goals" to "Goals (${hubState.goals.size})",
                    "ideas" to if (newCount > 0) "Ideas ($newCount)" else "Ideas",
                    "agents" to "Live Agents",
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    segments.forEachIndexed { idx, (key, label) ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = segments.size),
                            onClick = { activeSection = key },
                            selected = activeSection == key,
                            label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelLarge) },
                        )
                    }
                }
            }

            // 3. Focused Section Body
            when (activeSection) {
                "goals" -> {
                    if (hubState.goals.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Your Active Goals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { pendingTemplate = null; showAddGoal = true }) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(2.dp))
                                    Text("Custom Goal")
                                }
                            }
                        }
                        items(hubState.goals, key = { it.id }) { goal ->
                            GoalCard(
                                goal = goal,
                                onToggleActive = { active -> onToggleGoal(goal.id, active, null) },
                                onToggleCadence = { cad -> onToggleGoal(goal.id, null, cad) },
                                onDelete = { pendingDeleteGoalId = goal.id },
                            )
                        }
                    }

                    // Popular Indian Predefined Goals Grid
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    if (hubState.goals.isEmpty()) "Pick a Popular Indian Goal" else "Add Another Goal",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                if (hubState.goals.isEmpty()) {
                                    TextButton(onClick = { pendingTemplate = null; showAddGoal = true }) {
                                        Text("Custom")
                                    }
                                }
                            }
                            Text(
                                "Tap any goal to start with smart Indian defaults — customize anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    items(INDIAN_GOAL_TEMPLATES.chunked(2), key = { row -> row.joinToString("_") { it.title } }) { pair ->
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            pair.forEach { tpl ->
                                GoalTemplateCard(
                                    template = tpl,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        pendingTemplate = tpl
                                        showAddGoal = true
                                    },
                                )
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                "ideas" -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("new" to "New", "saved" to "Saved", "all" to "All").forEach { (key, label) ->
                                    FilterChip(selected = suggestionFilter == key, onClick = { suggestionFilter = key }, label = { Text(label) })
                                }
                            }
                            if (hasAnyNotifiable) {
                                TextButton(onClick = onNotifyAllResearch, enabled = !isNotifying) {
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Notify All")
                                }
                            }
                        }
                    }

                    if (selectedAgentFilter != null) {
                        item {
                            val name = displayAgents.firstOrNull { it.id == selectedAgentFilter }?.name ?: "Agent"
                            FilterChip(selected = true, onClick = { selectedAgentFilter = null }, label = { Text("Filtered: $name ×") })
                        }
                    }

                    if (filteredSuggestions.isEmpty()) {
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("No research ideas yet", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        if (hubState.hasKey) "Tap Run Now above to generate fresh goal-aligned research with numbers."
                                        else "Add your API key (free tier available) to let your 3 AI agents research automatically.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (!hubState.hasKey) {
                                        Button(onClick = { showAgentSetup = true }, shape = RoundedCornerShape(14.dp)) {
                                            Text("Set Up API Key")
                                        }
                                    }
                                }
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
                }

                else -> {
                    item {
                        Text(
                            "Tap any agent to view its research ideas, or pause it individually anytime.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    items(displayAgents, key = { it.id }) { agent ->
                        SpecialistAgentRowCard(
                            agent = agent,
                            canToggle = hubState.hasKey && hubState.enabled,
                            onViewIdeas = {
                                selectedAgentFilter = agent.id
                                activeSection = "ideas"
                            },
                            onTogglePause = { onToggleSingleAgent(agent.id, !agent.paused) },
                        )
                    }
                    // Usage & Free-Quota Billing Protection Card
                    item {
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Usage & Quota Guard", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    StatusPill(
                                        hubState.usage.quotaStatusLabel.ifBlank { "${hubState.usage.remainingToday} left today" },
                                        if (hubState.usage.approvalRequired) colors.amber else colors.green,
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    MetricCell("Today", "${hubState.usage.runsToday}/${hubState.usage.effectiveDailyLimit} runs", modifier = Modifier.weight(1f))
                                    MetricCell("Month Est.", "$${"%.4f".format(hubState.usage.estCostMonthUsd)}", modifier = Modifier.weight(1f))
                                }
                                if (hubState.usage.approvalRequired) {
                                    Button(onClick = { onApproveExtraRuns(3) }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                        Text("Approve +3 Extra Runs")
                                    }
                                }
                            }
                        }
                    }
                    // A2A Orchestration Trace
                    if (hubState.a2aSteps.isNotEmpty()) {
                        item {
                            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("A2A Pipeline Trace (Latest Run)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    hubState.a2aSteps.forEach { step ->
                                        Text(
                                            "${step.stage}. ${step.agentName} (${step.status}): ${step.summary}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        }
                    }
                    // HITL Agent Communication Box
                    item {
                        var hitlText by remember { mutableStateOf("") }
                        var hitlTarget by remember { mutableStateOf("all") }
                        var hitlSending by remember { mutableStateOf(false) }
                        var hitlFeedback by remember { mutableStateOf("") }
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Talk to Live Agents (HITL)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("all" to "All", "goal_planner" to "Goal Planner", "market_watcher" to "Market", "risk_guard" to "Risk").forEach { (k, lbl) ->
                                        FilterChip(selected = hitlTarget == k, onClick = { hitlTarget = k }, label = { Text(lbl, style = MaterialTheme.typography.labelSmall) })
                                    }
                                }
                                OutlinedTextField(
                                    value = hitlText,
                                    onValueChange = { hitlText = it },
                                    placeholder = { Text("e.g. Focus on Nifty ETFs, avoid small caps") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                )
                                Button(
                                    onClick = {
                                        hitlSending = true
                                        hitlFeedback = ""
                                        onSendAgentMessage(hitlTarget, hitlText.trim()) { ok, msg ->
                                            hitlSending = false
                                            if (ok) hitlText = ""
                                            hitlFeedback = msg
                                        }
                                    },
                                    enabled = !hitlSending && hitlText.isNotBlank(),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(if (hitlSending) "Sending..." else "Send Instruction")
                                }
                                if (hitlFeedback.isNotBlank()) {
                                    Text(hitlFeedback, style = MaterialTheme.typography.labelSmall, color = colors.green)
                                }
                                hubState.hitlMessages.takeLast(4).forEach { m ->
                                    Text(
                                        "${if (m.role == "user") "You" else m.targetLabel}: ${m.text}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (m.role == "user") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                    item {
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(18.dp), tint = colors.blue)
                                Text(
                                    hubState.isolationNote,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = { showAgentSetup = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (hubState.hasKey) "Change Model, Key or Schedule" else "Add API Key (Free Tier Available)")
                        }
                    }
                }
            }
        }
    }

    if (showAddGoal) {
        AddGoalDialog(
            template = pendingTemplate,
            onDismiss = { showAddGoal = false; pendingTemplate = null },
            onSave = { obj ->
                onAddGoal(obj)
                showAddGoal = false
                pendingTemplate = null
            },
        )
    }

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

    expandedSuggestion?.let { sug ->
        ResearchDetailSheet(
            suggestion = sug,
            onDismiss = { expandedSuggestion = null },
            onNotify = { onNotifySingleResearch(sug.id); expandedSuggestion = null },
            onFeedback = { status -> onSuggestionFeedback(sug.id, status); expandedSuggestion = null },
            onOpenUrl = onOpenUrl,
        )
    }

    if (showAgentSetup) {
        AgentSetupSheet(
            hubState = hubState,
            onDismiss = { showAgentSetup = false },
            onSave = onSaveAgentConfig,
            onRecheck = onRecheckAgentKey,
            onDeleteKey = { onDeleteAgentKey(); showAgentSetup = false },
            onOpenUrl = onOpenUrl,
        )
    }
}

@Composable
private fun GoalTemplateCard(
    template: GoalTemplate,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val colors = semanticColors()
    val tint = when (template.goalType) {
        "retirement" -> colors.blue
        "house" -> colors.green
        "education" -> colors.purple
        "emergency" -> colors.amber
        else -> MaterialTheme.colorScheme.primary
    }
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            IconBadge(template.icon, tint)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(template.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(template.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
            }
        }
    }
}

@Composable
private fun SpecialistAgentRowCard(
    agent: SpecialistAgent,
    canToggle: Boolean,
    onViewIdeas: () -> Unit,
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
        "paused", "limit_reached" -> colors.amber
        "error" -> colors.red
        else -> MaterialTheme.colorScheme.outline
    }

    Card(onClick = onViewIdeas, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            IconBadge(icon, statusColor)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(agent.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    StatusPill(agent.stateLabel, statusColor)
                }
                Text("${agent.headlineStat} • ${agent.subStat}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (canToggle) {
                IconButton(onClick = onTogglePause) {
                    Icon(
                        if (agent.paused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                        contentDescription = if (agent.paused) "Resume ${agent.name}" else "Pause ${agent.name}",
                    )
                }
            }
        }
    }
}

@Composable
private fun MetricsGrid(metrics: List<ResearchMetric>) {
    if (metrics.isEmpty()) return
    val colors = semanticColors()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        metrics.chunked(2).forEach { pair ->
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
                if (pair.size == 1) Spacer(Modifier.weight(1f))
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
    Card(onClick = onExpand, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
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
            if (suggestion.metrics.isNotEmpty()) MetricsGrid(suggestion.metrics)
            Text(suggestion.summary, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
            if (suggestion.relatedSymbols.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    suggestion.relatedSymbols.forEach { sym ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.clickable {
                                val url = if (sym.startsWith("INF")) "https://coin.zerodha.com/mf/fund/$sym"
                                else "https://www.google.com/finance/quote/$sym:NSE"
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
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                StatusPill("${suggestion.agentName} • ${suggestion.categoryLabel}", colors.blue)
                Text(suggestion.confidence.replaceFirstChar { it.uppercase() } + " confidence", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(suggestion.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            if (suggestion.metrics.isNotEmpty()) MetricsGrid(suggestion.metrics)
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
                                else "https://www.google.com/finance/quote/$sym:NSE"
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
                    OutlinedButton(onClick = { onFeedback("dismissed") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) { Text("Dismiss") }
                    FilledTonalButton(onClick = { onFeedback("saved") }, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f)) { Text("Save Idea") }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GoalCard(
    goal: GoalModel,
    onToggleActive: (Boolean) -> Unit,
    onToggleCadence: (String) -> Unit,
    onDelete: () -> Unit,
) {
    val colors = semanticColors()
    val target = goal.targetAmount
    val pct = if (target != null && target > 0.0) (goal.currentAmount / target).toFloat().coerceIn(0f, 1f) else 0f
    val risk = goal.riskLevel.replaceFirstChar { it.uppercase() }

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconBadge(Icons.Rounded.Flag, if (goal.isActive) colors.blue else colors.slate)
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
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = goal.isActive,
                    onClick = { onToggleActive(!goal.isActive) },
                    label = { Text(if (goal.isActive) "Active (Linked)" else "Paused — Tap to Activate", style = MaterialTheme.typography.labelSmall) },
                )
                FilterChip(
                    selected = goal.cadence == "active_market_30m",
                    onClick = { onToggleCadence("active_market_30m") },
                    label = { Text("30m Market", style = MaterialTheme.typography.labelSmall) },
                )
                FilterChip(
                    selected = goal.cadence == "overnight_daily",
                    onClick = { onToggleCadence("overnight_daily") },
                    label = { Text("Overnight", style = MaterialTheme.typography.labelSmall) },
                )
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
                        add(ResearchMetric("Req. SIP/mo", formatInr(it, 0), if (goal.monthlySip > 0) "Now ${formatInr(goal.monthlySip, 0)}" else "", if (onTrack) "positive" else "warning"))
                    }
                }
                if (extraMetrics.isNotEmpty()) MetricsGrid(extraMetrics)
            }
            if (goal.intentNotes.isNotBlank()) {
                Text(goal.intentNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddGoalDialog(
    template: GoalTemplate?,
    onDismiss: () -> Unit,
    onSave: (JSONObject) -> Unit,
) {
    val defaultTargetYear = remember(template) {
        val yrs = template?.yearsAhead ?: 5
        "${LocalDate.now().year + yrs}-06"
    }
    var title by remember(template) { mutableStateOf(template?.title ?: "") }
    var goalType by remember(template) { mutableStateOf(template?.goalType ?: "wealth") }
    var target by remember(template) { mutableStateOf(template?.targetAmount ?: "") }
    var current by remember(template) { mutableStateOf("") }
    var sip by remember(template) { mutableStateOf(template?.monthlySip ?: "") }
    var targetDate by remember(template) { mutableStateOf(defaultTargetYear) }
    var risk by remember(template) { mutableStateOf(template?.riskLevel ?: "moderate") }
    var notes by remember(template) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = { Text(if (template != null) template.title else "Add a Custom Goal", fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Goal Name") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("wealth" to "Wealth", "retirement" to "Retirement", "education" to "Education", "house" to "Home", "emergency" to "Safety").forEach { (k, lbl) ->
                        FilterChip(selected = goalType == k, onClick = { goalType = k }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = target, onValueChange = { target = it }, label = { Text("Target Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = current, onValueChange = { current = it }, label = { Text("Saved So Far (₹, optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = sip, onValueChange = { sip = it }, label = { Text("Monthly SIP (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(14.dp))
                OutlinedTextField(value = targetDate, onValueChange = { targetDate = it }, label = { Text("Target Date (YYYY-MM)") }, singleLine = true, shape = RoundedCornerShape(14.dp))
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
    onSave: (JSONObject, onDone: (ok: Boolean, message: String) -> Unit) -> Unit,
    onRecheck: (onDone: (ok: Boolean, message: String) -> Unit) -> Unit,
    onDeleteKey: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = semanticColors()
    var provider by remember { mutableStateOf(hubState.provider.ifBlank { "gemini" }) }
    var modelId by remember { mutableStateOf(hubState.modelId.ifBlank { "gemini-3.1-flash-lite" }) }
    var schedule by remember { mutableStateOf(hubState.schedule.ifBlank { "always_on" }) }

    // Separate draft API key per provider so switching Gemini <-> OpenAI <-> Claude never leaks another provider's key
    val draftKeys = remember { mutableStateMapOf<String, String>() }
    val currentDraftKey = draftKeys[provider].orEmpty()
    var showKey by remember { mutableStateOf(false) }

    var isBusy by remember { mutableStateOf(false) }
    var busyLabel by remember { mutableStateOf("") }
    var inlineError by remember { mutableStateOf("") }
    var inlineSuccess by remember { mutableStateOf("") }
    var setupCompleted by remember(hubState.hasKey, hubState.provider) {
        mutableStateOf(hubState.hasKey && hubState.lastStatus in listOf("verified", "ok"))
    }

    val isCurrentSavedProvider = hubState.hasKey && provider.equals(hubState.provider, ignoreCase = true)
    val providerModels = hubState.models.filter { it.provider == provider }
    val (keyLinkLabel, keyLinkUrl) = apiKeyUrlFor(provider)
    val providerLabel = when (provider) {
        "openai" -> "OpenAI"
        "anthropic" -> "Claude"
        else -> "Gemini"
    }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = { if (!isBusy) onDismiss() }, sheetState = sheetState, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Configure Live Agents", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Strictly private to your account. Encrypted on the server — you can recheck, pause, or delete it anytime.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Saved & Verified Status Banner (with Recheck button!)
            if (isCurrentSavedProvider && (setupCompleted || inlineSuccess.isNotBlank())) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.green.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.green, modifier = Modifier.size(20.dp))
                            Column {
                                Text(
                                    "Setup Completed & Verified",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.green,
                                )
                                Text(
                                    inlineSuccess.ifBlank { "$providerLabel key bound (${hubState.apiKeyPrefix})" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        TextButton(
                            onClick = {
                                inlineError = ""
                                inlineSuccess = ""
                                isBusy = true
                                busyLabel = "Rechecking $providerLabel..."
                                onRecheck { ok, msg ->
                                    isBusy = false
                                    busyLabel = ""
                                    if (ok) {
                                        setupCompleted = true
                                        inlineSuccess = msg
                                        inlineError = ""
                                    } else {
                                        setupCompleted = false
                                        inlineError = msg
                                        inlineSuccess = ""
                                    }
                                }
                            },
                            enabled = !isBusy,
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Recheck")
                        }
                    }
                }
            } else if (inlineSuccess.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.green.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.green, modifier = Modifier.size(18.dp))
                        Text(inlineSuccess, style = MaterialTheme.typography.bodySmall, color = colors.green, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // Inline Error Banner (RIGHT INSIDE the popup, never hidden behind it!)
            if (inlineError.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.red.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        inlineError,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.red,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    Triple("gemini", "Gemini", AiApp.GEMINI),
                    Triple("openai", "OpenAI", AiApp.CHATGPT),
                    Triple("anthropic", "Claude", AiApp.CLAUDE),
                ).forEach { (pid, lbl, aiApp) ->
                    FilterChip(
                        selected = provider == pid,
                        enabled = !isBusy,
                        onClick = {
                            if (provider != pid) {
                                provider = pid
                                inlineError = ""
                                inlineSuccess = ""
                                showKey = false
                                val firstRec = hubState.models.firstOrNull { it.provider == pid && it.recommended }
                                    ?: hubState.models.firstOrNull { it.provider == pid }
                                if (firstRec != null) modelId = firstRec.modelId
                            }
                        },
                        leadingIcon = { AiBrandGlyph(app = aiApp, size = 18.dp) },
                        label = { Text(lbl) },
                    )
                }
            }

            // 1-Tap Official API Key Generator Link!
            FilledTonalButton(
                onClick = { onOpenUrl(keyLinkUrl) },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(keyLinkLabel, fontWeight = FontWeight.SemiBold)
            }

            providerModels.forEach { m ->
                val selected = modelId == m.modelId
                Surface(
                    onClick = { if (!isBusy) modelId = m.modelId },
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
                value = modelId,
                onValueChange = { if (!isBusy) modelId = it.trim() },
                label = { Text("Model ID (or type any model like gemini-4-helium)") },
                singleLine = true,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )

            OutlinedTextField(
                value = currentDraftKey,
                onValueChange = {
                    draftKeys[provider] = it
                    inlineError = ""
                },
                label = {
                    Text(
                        if (isCurrentSavedProvider) "Replace $providerLabel Key (saved: ${hubState.apiKeyPrefix})"
                        else "Paste $providerLabel API Key",
                    )
                },
                placeholder = { Text("Paste your $providerLabel key here") },
                visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (currentDraftKey.isNotEmpty()) {
                            IconButton(onClick = { draftKeys[provider] = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear key")
                            }
                        }
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = null)
                        }
                    }
                },
                singleLine = true,
                enabled = !isBusy,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )

            Text("Background Mode (IST)", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(
                    "always_on" to "Always Active (30m)",
                    "daily_morning" to "9 AM Daily",
                    "daily_evening" to "4:30 PM Daily",
                    "weekly" to "Weekly",
                    "manual_only" to "Manual Only",
                ).forEach { (k, lbl) ->
                    FilterChip(selected = schedule == k, enabled = !isBusy, onClick = { schedule = k }, label = { Text(lbl) })
                }
            }

            val canSubmit = !isBusy && (currentDraftKey.isNotBlank() || isCurrentSavedProvider)
            Button(
                onClick = {
                    inlineError = ""
                    inlineSuccess = ""
                    isBusy = true
                    busyLabel = if (currentDraftKey.isNotBlank()) "Verifying $providerLabel key..." else "Saving settings..."
                    val payload = JSONObject()
                        .put("provider", provider)
                        .put("modelId", modelId)
                        .put("schedule", schedule)
                        .put("enabled", true)
                        .put("maxRunsPerDay", if (schedule == "always_on") 4 else 2)
                    if (currentDraftKey.isNotBlank()) payload.put("apiKey", currentDraftKey.trim())
                    onSave(payload) { ok, msg ->
                        isBusy = false
                        busyLabel = ""
                        if (ok) {
                            draftKeys[provider] = ""
                            setupCompleted = true
                            inlineSuccess = msg
                            inlineError = ""
                        } else {
                            inlineError = msg
                            inlineSuccess = ""
                        }
                    }
                },
                enabled = canSubmit,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text(busyLabel.ifBlank { "Working..." }, fontWeight = FontWeight.SemiBold)
                } else {
                    Text(
                        if (currentDraftKey.isNotBlank()) "Test & Save $providerLabel Key" else "Save Settings",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            if (isCurrentSavedProvider && !isBusy) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    TextButton(
                        onClick = {
                            inlineError = ""
                            inlineSuccess = ""
                            isBusy = true
                            busyLabel = "Rechecking $providerLabel..."
                            onRecheck { ok, msg ->
                                isBusy = false
                                busyLabel = ""
                                if (ok) {
                                    setupCompleted = true
                                    inlineSuccess = msg
                                } else {
                                    setupCompleted = false
                                    inlineError = msg
                                }
                            }
                        },
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Recheck Key")
                    }
                    TextButton(onClick = onDismiss) {
                        Text("Done")
                    }
                }
            }

            if (hubState.hasKey && !isBusy) {
                TextButton(onClick = onDeleteKey, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Remove Saved API Key & Stop Agents", color = colors.red)
                }
            }
        }
    }
}
