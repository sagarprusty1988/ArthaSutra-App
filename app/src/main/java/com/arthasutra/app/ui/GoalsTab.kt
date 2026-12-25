package com.arthasutra.app.ui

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GoalsTab(
    goals: List<JSONObject>,
    suggestions: List<JSONObject>,
    agentConfig: JSONObject,
    isRefreshing: Boolean = false,
    isRunningAgent: Boolean = false,
    onRefresh: () -> Unit,
    onAddGoal: (JSONObject) -> Unit,
    onDeleteGoal: (String) -> Unit,
    onSuggestionFeedback: (sugId: String, status: String) -> Unit,
    onSaveAgentConfig: (JSONObject, onDone: (Boolean) -> Unit) -> Unit,
    onDeleteAgentKey: () -> Unit,
    onRunAgentNow: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = semanticColors()
    var showAddGoal by remember { mutableStateOf(false) }
    var showAgentSetup by remember { mutableStateOf(false) }
    var suggestionFilter by remember { mutableStateOf("new") }
    var pendingDeleteGoalId by remember { mutableStateOf<String?>(null) }

    val hasKey = agentConfig.optBoolean("hasKey", false)
    val agentEnabled = agentConfig.optBoolean("enabled", false)
    val activeModelId = agentConfig.optString("modelId", "gemini-3.1-flash-lite")
    val activeProvider = agentConfig.optString("provider", "gemini").replaceFirstChar { it.uppercase() }
    val lastError = agentConfig.optString("lastErrorFriendly")
    val lastRun = formatFriendlyTimestamp(agentConfig.optString("lastRunAt"))

    val filteredSuggestions = remember(suggestions, suggestionFilter) {
        when (suggestionFilter) {
            "saved" -> suggestions.filter { it.optString("status") in listOf("saved", "acted") }
            "all" -> suggestions.filter { it.optString("status") != "dismissed" }
            else -> suggestions.filter { it.optString("status") == "new" }
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        ) {
            // Research Agent Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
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
                                IconBadge(Icons.Rounded.AutoAwesome, MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(
                                        if (hasKey && agentEnabled) "AI Researcher Active" else "Your AI Researcher",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    Text(
                                        if (hasKey) "$activeProvider • $activeModelId"
                                        else "Bring your API key for automatic goal check-ins",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    )
                                }
                            }
                            IconButton(onClick = onRefresh) {
                                Icon(Icons.Rounded.Refresh, contentDescription = "Refresh goals", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }

                        if (lastRun.isNotBlank()) {
                            Text("Last run: $lastRun", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f))
                        }
                        if (lastError.isNotBlank()) {
                            Text(lastError, style = MaterialTheme.typography.bodySmall, color = colors.red)
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            if (hasKey) {
                                Button(
                                    onClick = onRunAgentNow,
                                    enabled = !isRunningAgent,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.padding(horizontal = 2.dp))
                                    Text(if (isRunningAgent) "Researching..." else "Run Now")
                                }
                                OutlinedButton(
                                    onClick = { showAgentSetup = true },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.padding(horizontal = 2.dp))
                                    Text("Settings")
                                }
                            } else {
                                Button(
                                    onClick = { showAgentSetup = true },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.padding(horizontal = 3.dp))
                                    Text("Set Up API Key (Free-Tier Available)")
                                }
                            }
                        }
                    }
                }
            }

            // My Goals Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("My Goals (${goals.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Button(onClick = { showAddGoal = true }, shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.padding(horizontal = 2.dp))
                        Text("Goal")
                    }
                }
            }

            if (goals.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                        Row(modifier = Modifier.padding(18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Rounded.Flag, colors.blue)
                            Text(
                                "Add a goal like Retirement, Home, or Child Education so your AI tailors ideas to you.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(goals, key = { it.optString("id") }) { g ->
                    val gid = g.optString("id")
                    val target = g.optDouble("targetAmount", Double.NaN)
                    val current = g.optDouble("currentAmount", 0.0)
                    val sip = g.optDouble("monthlySip", 0.0)
                    val pct = if (!target.isNaN() && target > 0.0) (current / target).toFloat().coerceIn(0f, 1f) else 0f
                    val risk = g.optString("riskLevel", "moderate").replaceFirstChar { it.uppercase() }
                    val tDate = g.optString("targetDate")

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
                                        Text(g.optString("title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            buildString {
                                                append(risk)
                                                if (tDate.isNotBlank()) append(" • Target $tDate")
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                IconButton(onClick = { pendingDeleteGoalId = gid }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete goal", tint = colors.red)
                                }
                            }
                            if (!target.isNaN() && target > 0.0) {
                                LinearProgressIndicator(progress = { pct }, modifier = Modifier.fillMaxWidth())
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${formatInr(current, 0)} saved (${"%.0f".format(pct * 100)}%)", style = MaterialTheme.typography.labelSmall, color = colors.green, fontWeight = FontWeight.SemiBold)
                                    Text("Goal: ${formatInr(target, 0)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (sip > 0.0) {
                                Text("Monthly SIP: ${formatInr(sip, 0)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            val notes = g.optString("intentNotes")
                            if (notes.isNotBlank()) {
                                Text(notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Suggestions Feed Header + Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                    Text("Research Ideas For You", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("new" to "New", "saved" to "Saved", "all" to "All").forEach { (key, label) ->
                            FilterChip(
                                selected = suggestionFilter == key,
                                onClick = { suggestionFilter = key },
                                label = { Text(label) },
                            )
                        }
                    }
                    Text(
                        "Educational research ideas only — not SEBI investment advice.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (filteredSuggestions.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                        Text(
                            if (hasKey) "No ideas in this view yet. Tap Run Now above to generate fresh goal-aligned research."
                            else "Connect your API key above to get personalized market check-ins here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                }
            } else {
                items(filteredSuggestions, key = { it.optString("id") }) { s ->
                    val sid = s.optString("id")
                    val symsArr = s.optJSONArray("relatedSymbols") ?: JSONArray()
                    val status = s.optString("status")
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                StatusPill(s.optString("categoryLabel").ifBlank { "Research Idea" }, colors.blue)
                                Text(
                                    formatFriendlyTimestamp(s.optString("createdAt")),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(s.optString("title"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(s.optString("summary"), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
                            val rationale = s.optString("rationale")
                            if (rationale.isNotBlank()) {
                                Text(rationale, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (symsArr.length() > 0) {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (i in 0 until symsArr.length()) {
                                        val sym = symsArr.optString(i)
                                        if (sym.isBlank()) continue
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
                            if (status == "new") {
                                HorizontalDivider()
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    TextButton(onClick = { onSuggestionFeedback(sid, "dismissed") }) {
                                        Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.padding(horizontal = 2.dp))
                                        Text("Dismiss")
                                    }
                                    Button(onClick = { onSuggestionFeedback(sid, "saved") }, shape = RoundedCornerShape(12.dp)) {
                                        Icon(Icons.Rounded.BookmarkBorder, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.padding(horizontal = 2.dp))
                                        Text("Save")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGoal) {
        var title by remember { mutableStateOf("") }
        var goalType by remember { mutableStateOf("wealth") }
        var target by remember { mutableStateOf("") }
        var current by remember { mutableStateOf("") }
        var sip by remember { mutableStateOf("") }
        var targetDate by remember { mutableStateOf("") }
        var risk by remember { mutableStateOf("moderate") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddGoal = false },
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
                        onAddGoal(obj)
                        showAddGoal = false
                    },
                    enabled = title.isNotBlank(),
                ) { Text("Save Goal") }
            },
            dismissButton = { TextButton(onClick = { showAddGoal = false }) { Text("Cancel") } },
        )
    }

    pendingDeleteGoalId?.let { idToDel ->
        AlertDialog(
            onDismissRequest = { pendingDeleteGoalId = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Remove this goal?", fontWeight = FontWeight.Bold) },
            text = { Text("Your AI will stop researching ideas for this goal.") },
            confirmButton = {
                Button(onClick = { onDeleteGoal(idToDel); pendingDeleteGoalId = null }) { Text("Remove") }
            },
            dismissButton = { TextButton(onClick = { pendingDeleteGoalId = null }) { Text("Keep") } },
        )
    }

    if (showAgentSetup) {
        AgentSetupSheet(
            agentConfig = agentConfig,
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AgentSetupSheet(
    agentConfig: JSONObject,
    onDismiss: () -> Unit,
    onSave: (JSONObject) -> Unit,
    onDeleteKey: () -> Unit,
) {
    val colors = semanticColors()
    val hasKey = agentConfig.optBoolean("hasKey", false)
    val keyPrefix = agentConfig.optString("apiKeyPrefix")
    val modelsArr = agentConfig.optJSONArray("models") ?: JSONArray()
    val allModels = remember(agentConfig) {
        (0 until modelsArr.length()).mapNotNull { modelsArr.optJSONObject(it) }
    }

    var provider by remember { mutableStateOf(agentConfig.optString("provider", "gemini").ifBlank { "gemini" }) }
    var modelId by remember { mutableStateOf(agentConfig.optString("modelId", "gemini-3.1-flash-lite").ifBlank { "gemini-3.1-flash-lite" }) }
    var schedule by remember { mutableStateOf(agentConfig.optString("schedule", "daily_morning").ifBlank { "daily_morning" }) }
    var apiKey by remember { mutableStateOf("") }
    var showKey by remember { mutableStateOf(false) }

    val providerModels = allModels.filter { it.optString("provider") == provider }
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
            Text("Set Up AI Researcher", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(
                "Your key is encrypted on our server and never shown again. Pick a low-cost balanced model to keep spend tiny.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("gemini" to "Gemini", "openai" to "OpenAI", "anthropic" to "Claude").forEach { (pid, lbl) ->
                    FilterChip(
                        selected = provider == pid,
                        onClick = {
                            provider = pid
                            val firstRec = allModels.firstOrNull { it.optString("provider") == pid && it.optBoolean("recommended") }
                                ?: allModels.firstOrNull { it.optString("provider") == pid }
                            if (firstRec != null) modelId = firstRec.optString("modelId")
                        },
                        label = { Text(lbl) },
                    )
                }
            }

            providerModels.forEach { m ->
                val mid = m.optString("modelId")
                val selected = modelId == mid
                val isRec = m.optBoolean("recommended", false)
                Surface(
                    onClick = { modelId = mid },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(m.optString("label", mid), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            if (isRec) StatusPill("Recommended", colors.green)
                        }
                        Text("${m.optString("badge")} • ${m.optString("estMonthlyCost")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it },
                label = { Text(if (hasKey) "Replace API Key (saved: $keyPrefix)" else "Paste API Key") },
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

            Text("Auto-Research Schedule (IST)", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("daily_morning" to "9 AM Daily", "daily_evening" to "4:30 PM Daily", "weekly" to "Weekly", "manual_only" to "Manual Only").forEach { (k, lbl) ->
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
                    if (apiKey.isNotBlank()) payload.put("apiKey", apiKey.trim())
                    onSave(payload)
                },
                enabled = hasKey || apiKey.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Text(if (apiKey.isNotBlank()) "Test & Save Key" else "Save Settings", fontWeight = FontWeight.SemiBold)
            }

            if (hasKey) {
                TextButton(onClick = onDeleteKey, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Remove Saved API Key", color = colors.red)
                }
            }
        }
    }
}
