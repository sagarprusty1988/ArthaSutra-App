package com.arthasutra.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arthasutra.app.data.AgentHubState
import com.arthasutra.app.data.AiApp
import com.arthasutra.app.data.ArthaSutraApi
import org.json.JSONObject

private data class InvestorLevelOption(
    val id: String,
    val rank: Int,
    val name: String,
    val badge: String,
    val tagline: String,
)

private val DEFAULT_INVESTOR_LEVELS = listOf(
    InvestorLevelOption("rookie", 1, "Rookie", "Hungriest", "Simple steps, zero jargon"),
    InvestorLevelOption("intermediate", 2, "Strategist", "Builder", "Balanced SIP & risk sense"),
    InvestorLevelOption("expert", 3, "Tactician", "Sharp", "Tactical sizing & valuation"),
    InvestorLevelOption("super_expert", 4, "Grandmaster", "Apex", "Macro, factor & edge plays"),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiHubTab(
    aiStatusJson: JSONObject,
    connectorUrl: String,
    connectorPrefix: String,
    unreadCount: Int,
    recentAlerts: List<JSONObject>,
    recentNotes: List<JSONObject>,
    hubState: AgentHubState = AgentHubState(),
    investorLevel: JSONObject = JSONObject(),
    investorLevels: List<JSONObject> = emptyList(),
    isRefreshing: Boolean = false,
    isRunningAgent: Boolean = false,
    agentJobRunning: Boolean = isRunningAgent,
    refreshingSource: String = "",
    aiVoiceGender: String = "default",
    onAiVoiceGenderChange: (String) -> Unit = {},
    onRefresh: () -> Unit,
    onRefreshSource: (sourceId: String) -> Unit = { onRefresh() },
    onSelectInvestorLevel: (levelId: String, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit = { _, cb -> cb(false, "Unavailable") },
    onSaveAgentConfig: (JSONObject, onDone: (ok: Boolean, message: String) -> Unit) -> Unit = { _, cb -> cb(false, "Unavailable") },
    onRecheckAgentKey: (onDone: (ok: Boolean, message: String) -> Unit) -> Unit = { cb -> cb(false, "Unavailable") },
    onDeleteAgentKey: () -> Unit = {},
    onRunAgentNow: () -> Unit = {},
    onApproveExtraRuns: (extraRuns: Int) -> Unit = {},
    onCopyText: (label: String, text: String) -> Unit,
    onOpenInAppTab: (String) -> Unit,
    onOpenExternal: (String) -> Unit,
    onOpenNativeApp: (packageName: String, fallbackUrl: String) -> Unit,
    onRotateConnectorLink: () -> Unit,
    onOpenNotifications: () -> Unit,
    onSendTestAppAlert: () -> Unit,
) {
    val colors = semanticColors()
    var activeSetupApp by remember { mutableStateOf<AiApp?>(null) }
    var showAgentSetup by remember { mutableStateOf(false) }
    var isUpdatingLevel by remember { mutableStateOf(false) }
    var isRecheckingKey by remember { mutableStateOf(false) }
    var agentFeedback by remember { mutableStateOf("") }
    var agentFeedbackIsError by remember { mutableStateOf(false) }

    val levelOptions = remember(investorLevels) {
        if (investorLevels.isNotEmpty()) {
            investorLevels.mapNotNull { obj ->
                val id = obj.optString("id").trim()
                val name = obj.optString("name").trim()
                if (id.isBlank() || name.isBlank()) null
                else InvestorLevelOption(
                    id = id,
                    rank = obj.optInt("rank", 1),
                    name = name,
                    badge = obj.optString("badge").ifBlank { "Tier" },
                    tagline = obj.optString("tagline").ifBlank { obj.optString("description") },
                )
            }.ifEmpty { DEFAULT_INVESTOR_LEVELS }
        } else {
            DEFAULT_INVESTOR_LEVELS
        }
    }
    val activeLevelId = investorLevel.optString("id").ifBlank { "rookie" }.lowercase()

    val totalHits = aiStatusJson.optInt("totalHits", 0)
    val sourcesArr = aiStatusJson.optJSONArray("sources")
    val statusById = remember(aiStatusJson) {
        buildMap<String, JSONObject> {
            if (sourcesArr != null) {
                for (i in 0 until sourcesArr.length()) {
                    val obj = sourcesArr.optJSONObject(i) ?: continue
                    val id = obj.optString("id").lowercase()
                    if (id.isNotBlank()) put(id, obj)
                }
            }
        }
    }
    val connectedCount = listOf(AiApp.CLAUDE, AiApp.GEMINI, AiApp.CHATGPT).count {
        statusById[it.sourceId]?.optBoolean("connected", false) == true
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        ) {
            // 1. Investor Level Selector (4-tier 2x2 grid)
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    "Investor Level",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "Tailors AI explanations, Arena game scenarios & suggestions",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (isUpdatingLevel) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            }
                        }

                        levelOptions.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                pair.forEach { tier ->
                                    val isSelected = activeLevelId == tier.id.lowercase()
                                    val tierColor = when (tier.id.lowercase()) {
                                        "super_expert" -> colors.purple
                                        "expert" -> colors.orange
                                        "intermediate" -> colors.blue
                                        else -> colors.green
                                    }
                                    Surface(
                                        onClick = {
                                            if (!isUpdatingLevel && !isSelected) {
                                                isUpdatingLevel = true
                                                onSelectInvestorLevel(tier.id) { _, _ ->
                                                    isUpdatingLevel = false
                                                }
                                            }
                                        },
                                        enabled = !isUpdatingLevel,
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (isSelected) tierColor.copy(alpha = 0.14f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(
                                            width = if (isSelected) 1.5.dp else 1.dp,
                                            color = if (isSelected) tierColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                        ),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            verticalArrangement = Arrangement.spacedBy(3.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    tier.name,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                                StatusPill(tier.badge, tierColor)
                                            }
                                            Text(
                                                tier.tagline,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // 1b. AI Voice Gender Selector (Default | Female | Male)
            item {
                val voiceOptions = listOf(
                    "default" to "Default",
                    "female" to "Female",
                    "male" to "Male",
                )
                val normalizedVoice = aiVoiceGender.trim().lowercase().let {
                    if (it == "female" || it == "male") it else "default"
                }
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            IconBadge(Icons.Rounded.VolumeUp, colors.blue)
                            Column {
                                Text(
                                    "AI Voice",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    "Voice used when Ask AI reads replies aloud",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            voiceOptions.forEachIndexed { index, (value, label) ->
                                SegmentedButton(
                                    selected = normalizedVoice == value,
                                    onClick = { onAiVoiceGenderChange(value) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = voiceOptions.size,
                                    ),
                                ) {
                                    Text(label, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Live Agents & API Setup Card (consolidated right above MCP connectors)
            item {
                val dailyLimit = hubState.usage.effectiveDailyLimit.coerceAtLeast(1)
                val runsUsed = hubState.usage.runsToday.coerceAtLeast(0)
                val usageFraction = (runsUsed.toFloat() / dailyLimit.toFloat()).coerceIn(0f, 1f)
                val providerLabel = when (hubState.provider.lowercase()) {
                    "openai" -> "OpenAI"
                    "anthropic" -> "Claude"
                    else -> "Gemini"
                }
                val keyStatusLabel = when {
                    hubState.usage.approvalRequired -> "Quota Reached"
                    hubState.hasKey && hubState.lastStatus in listOf("verified", "ok") -> "Verified"
                    hubState.hasKey -> "Key Saved"
                    else -> "Setup Needed"
                }
                val keyStatusColor = when {
                    hubState.usage.approvalRequired -> colors.amber
                    hubState.hasKey && hubState.lastStatus in listOf("verified", "ok") -> colors.green
                    hubState.hasKey -> colors.blue
                    else -> colors.orange
                }

                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                IconBadge(Icons.Rounded.Key, keyStatusColor)
                                Column {
                                    Text(
                                        "Live Agents & API Setup",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        if (hubState.hasKey) {
                                            "$providerLabel • ${hubState.modelId.ifBlank { "default" }}"
                                        } else {
                                            "Connect your Gemini, OpenAI or Claude API key"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                            StatusPill(keyStatusLabel, keyStatusColor)
                        }

                        // Quota / Usage Bar
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    "Daily Quota: $runsUsed / $dailyLimit runs",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    hubState.usage.quotaStatusLabel.ifBlank { "${hubState.usage.remainingToday} left today" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (hubState.usage.approvalRequired) colors.amber else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { usageFraction },
                                modifier = Modifier.fillMaxWidth(),
                                color = if (hubState.usage.approvalRequired) colors.amber else keyStatusColor,
                            )
                        }

                        if (hubState.lastErrorFriendly.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.red.copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    hubState.lastErrorFriendly,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.red,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        if (agentFeedback.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = (if (agentFeedbackIsError) colors.red else colors.green).copy(alpha = 0.12f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    agentFeedback,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (agentFeedbackIsError) colors.red else colors.green,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        }

                        if (agentJobRunning) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.blue.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, colors.blue.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(14.dp),
                                        strokeWidth = 2.dp,
                                        color = colors.blue,
                                    )
                                    Text(
                                        "Agent running in background…",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.blue,
                                    )
                                }
                            }
                        }

                        // Action Buttons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button(
                                onClick = { showAgentSetup = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1.25f),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            ) {
                                Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    if (hubState.hasKey) "Configure / Update Key" else "Configure Key",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                            if (hubState.hasKey) {
                                OutlinedButton(
                                    onClick = {
                                        isRecheckingKey = true
                                        agentFeedback = ""
                                        onRecheckAgentKey { ok, msg ->
                                            isRecheckingKey = false
                                            agentFeedbackIsError = !ok
                                            agentFeedback = msg
                                        }
                                    },
                                    enabled = !isRecheckingKey,
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                ) {
                                    if (isRecheckingKey) {
                                        CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Recheck", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                    }
                                }
                            }
                        }

                        if (hubState.hasKey || hubState.usage.approvalRequired) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (hubState.hasKey) {
                                    FilledTonalButton(
                                        onClick = onRunAgentNow,
                                        enabled = !isRunningAgent && hubState.activeAgentCount > 0,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        if (isRunningAgent) {
                                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                                            Spacer(Modifier.width(6.dp))
                                            Text("Running…", style = MaterialTheme.typography.labelMedium)
                                        } else {
                                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Run Now", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                                if (hubState.usage.approvalRequired) {
                                    Button(
                                        onClick = { onApproveExtraRuns(3) },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text("Approve +3 Runs", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Connect External AI (MCP) Hero Status Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                    ),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                IconBadge(Icons.Rounded.AutoAwesome, MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(
                                        "Connect External AI (MCP)",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    Text(
                                        if (connectedCount > 0) "$connectedCount AI linked • $totalHits total requests"
                                        else "Tap an AI app below to connect in 1 step",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    )
                                }
                            }
                            IconButton(onClick = onRefresh) {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = "Refresh AI status",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                        }

                        if (connectorUrl.isNotBlank()) {
                            val bearerToken = connectorUrl.substringAfterLast("/").substringBefore("?")
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.green, modifier = Modifier.size(18.dp))
                                        Text(
                                            "Personal no-login link & Bearer token active (${connectorPrefix.ifBlank { "ready" }})",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        OutlinedButton(
                                            onClick = { onCopyText("Personal Connector Link", connectorUrl) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("Copy Link", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                        }
                                        OutlinedButton(
                                            onClick = { onCopyText("Bearer Token", bearerToken) },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Text("Copy Token", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.orange.copy(alpha = 0.14f),
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        "No personal token saved on this device yet. Generate one to connect Claude, ChatGPT or Gemini with zero OAuth login.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Button(
                                        onClick = onRotateConnectorLink,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Text("Generate Bearer Token & Link")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // AI Platform Cards with Live Hit Tracking
            item {
                Text(
                    "Choose Your AI Assistant",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            val aiEntries = listOf(
                Triple(AiApp.CLAUDE, "Easiest • Pre-filled 1-tap setup", colors.orange),
                Triple(AiApp.GEMINI, "Connect via Google web apps page", colors.blue),
                Triple(AiApp.CHATGPT, "Add as custom MCP plugin", colors.green),
            )
            items(aiEntries.size) { index ->
                val (aiApp, subtitle, accent) = aiEntries[index]
                val st = statusById[aiApp.sourceId]
                val isConnected = st?.optBoolean("connected", false) == true
                val statusLabel = st?.optString("statusLabel").orEmpty().ifBlank { if (isConnected) "Connected" else "Set up" }
                val hits = st?.optInt("hitCount", 0) ?: 0
                val lastSeen = formatFriendlyTimestamp(st?.optString("lastSeenAt").orEmpty())
                val lastAction = st?.optString("lastActionLabel").orEmpty()
                    .ifBlank { st?.optString("lastTool").orEmpty().replace("_", " ") }
                val activitySummary = st?.optString("activitySummary").orEmpty()

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (isConnected) {
                                onOpenNativeApp(aiApp.packageName, aiApp.playStoreUrl)
                            } else {
                                activeSetupApp = aiApp
                            }
                        },
                    shape = RoundedCornerShape(22.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        AiBrandBadge(
                            app = aiApp,
                            size = 48.dp,
                            showConnectedDot = isConnected,
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(aiApp.displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                StatusPill(
                                    text = if (isConnected) statusLabel else "Set up",
                                    color = if (isConnected) colors.green else accent,
                                )
                            }
                            if (isConnected) {
                                Text(
                                    buildString {
                                        append(activitySummary.ifBlank { "$hits ${if (hits == 1) "use" else "uses"}" })
                                        if (lastSeen.isNotBlank()) append(" • $lastSeen")
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.green,
                                    fontWeight = FontWeight.Medium,
                                )
                                Text(
                                    if (lastAction.isNotBlank() && !activitySummary.contains(lastAction)) {
                                        "$lastAction • Tap to open ${aiApp.displayName}"
                                    } else {
                                        "Tap to open ${aiApp.displayName}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            } else {
                                Text(
                                    subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        val isThisRefreshing = refreshingSource == aiApp.sourceId
                        IconButton(
                            onClick = { onRefreshSource(aiApp.sourceId) },
                            enabled = !isThisRefreshing,
                            modifier = Modifier.size(34.dp),
                        ) {
                            if (isThisRefreshing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.Refresh,
                                    contentDescription = "Refresh ${aiApp.displayName} status",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        if (isConnected) {
                            IconButton(
                                onClick = { activeSetupApp = aiApp },
                                modifier = Modifier.size(34.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.Edit,
                                    contentDescription = "Edit or reconfigure ${aiApp.displayName}",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Icon(
                                Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "Open ${aiApp.displayName}",
                                tint = colors.green,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Icon(
                                Icons.Rounded.ChevronRight,
                                contentDescription = "Open ${aiApp.displayName} setup",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // In-App Inbox & AI Findings Card
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                IconBadge(Icons.Rounded.NotificationsActive, if (unreadCount > 0) colors.amber else colors.blue)
                                Column {
                                    Text("App Inbox & AI Findings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(
                                        if (unreadCount > 0) "$unreadCount unread from your AI & alerts"
                                        else "AI notes & alerts appear right here",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            TextButton(onClick = onOpenNotifications) {
                                Text("View All")
                            }
                        }

                        val topAlert = recentAlerts.firstOrNull()
                        val topNote = recentNotes.firstOrNull()
                        if (topAlert != null) {
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenNotifications() },
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = colors.blue, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        topAlert.optString("subject").ifBlank { "Market Alert" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        topAlert.optString("body"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                        if (topNote != null) {
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth().clickable { onOpenNotifications() },
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.EditNote, contentDescription = null, tint = colors.amber, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${topNote.optString("symbol")} • ${topNote.optString("title")}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        topNote.optString("content"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(
                                onClick = onSendTestAppAlert,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Test App Alert")
                            }
                            Button(
                                onClick = onOpenNotifications,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Text("Open Inbox")
                            }
                        }
                    }
                }
            }
        }
    }

    activeSetupApp?.let { app ->
        val isAppConnected = statusById[app.sourceId]?.optBoolean("connected", false) == true
        AiSetupSheet(
            app = app,
            personalConnectorUrl = connectorUrl,
            fallbackMcpUrl = "${ArthaSutraApi.baseUrl()}/mcp",
            connectorPrefix = connectorPrefix,
            isConnected = isAppConnected,
            onDismiss = { activeSetupApp = null },
            onCopyLink = onCopyText,
            onOpenUrl = onOpenInAppTab,
            onOpenExternalUrl = onOpenExternal,
            onOpenNativeApp = onOpenNativeApp,
            onRotateLink = onRotateConnectorLink,
        )
    }

    if (showAgentSetup) {
        AgentSetupSheet(
            hubState = hubState,
            onDismiss = { showAgentSetup = false },
            onSave = onSaveAgentConfig,
            onRecheck = onRecheckAgentKey,
            onDeleteKey = { onDeleteAgentKey(); showAgentSetup = false },
            onOpenUrl = onOpenExternal,
        )
    }
}
