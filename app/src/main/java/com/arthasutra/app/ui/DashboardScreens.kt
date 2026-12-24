package com.arthasutra.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.arthasutra.app.data.ArthaSutraApi
import com.arthasutra.app.security.AppCheckManager
import org.json.JSONArray
import org.json.JSONObject

data class AgentModule(
    val key: String,
    val title: String,
    val subtitle: String,
)

val AVAILABLE_AGENTS = listOf(
    AgentModule("market", "Market Research", "Live NSE/BSE prices, technicals, Mutual Funds & news"),
    AgentModule("watchlist", "Watchlist", "Track favorite stocks with buy/sell targets"),
    AgentModule("portfolio", "Portfolio", "Track holdings, P&L & daily movement"),
    AgentModule("kite", "Zerodha Kite", "Optional live broker holdings & margins"),
    AgentModule("memory", "Smart Memory", "Remembers your risk style & investment notes"),
    AgentModule("alerts", "Notifications", "Instant Email & WhatsApp alerts"),
)

@Composable
private fun IconBadge(icon: ImageVector, bgColor: Color, tint: Color = Color.White) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(bgColor.copy(alpha = 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.16f),
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun AiAppTile(
    name: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = tint.copy(alpha = 0.15f),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(icon, contentDescription = name, tint = tint, modifier = Modifier.size(28.dp))
            Spacer(Modifier.height(6.dp))
            Text(name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun ThemeModeSelector(
    themeMode: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = listOf(
        Triple("system", "System", Icons.Rounded.BrightnessAuto),
        Triple("light", "Light", Icons.Rounded.LightMode),
        Triple("dark", "Dark", Icons.Rounded.DarkMode),
    )
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        options.forEach { (key, label, icon) ->
            val selected = themeMode == key
            val containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            }
            val contentColor = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
            Surface(
                onClick = { onSelect(key) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = containerColor,
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = contentColor,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = contentColor,
                    )
                }
            }
        }
    }
}

@Composable
fun ProfileTab(
    userId: String,
    alertsStatus: JSONObject,
    memoryJson: JSONObject,
    kiteConnected: Boolean,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    openLinksInApp: Boolean,
    onToggleOpenLinksInApp: (Boolean) -> Unit,
    disclaimerAcceptedAt: String,
    developerMode: Boolean,
    onToggleDeveloperMode: (Boolean) -> Unit,
    enabledAgents: Set<String>,
    onToggleAgent: (String, Boolean) -> Unit,
    onSaveAlerts: (email: String, whatsapp: String, telegram: String, threshold: Double?) -> Unit,
    onSendTestAlert: () -> Unit,
    onCopyText: (label: String, text: String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
) {
    var showMcpInfo by remember { mutableStateOf(false) }
    var showDisclaimer by remember { mutableStateOf(false) }

    val channels = alertsStatus.optJSONObject("channels") ?: JSONObject()
    val emailObj = channels.optJSONObject("email") ?: JSONObject()
    val waObj = channels.optJSONObject("whatsapp") ?: JSONObject()
    val tgObj = channels.optJSONObject("telegram") ?: JSONObject()
    val prof = memoryJson.optJSONObject("profile") ?: JSONObject()

    var emailTo by remember(emailObj.optString("recipient")) {
        mutableStateOf(emailObj.optString("recipient"))
    }
    var whatsappTo by remember(waObj.optString("recipient")) {
        mutableStateOf(waObj.optString("recipient"))
    }
    var telegramId by remember(tgObj.optString("recipient")) {
        mutableStateOf(tgObj.optString("recipient"))
    }
    var thresholdStr by remember { mutableStateOf("3.0") }

    val base = ArthaSutraApi.baseUrl()
    val mcpUrl = "$base/mcp"
    val openApiUrl = "$base/openapi.json"

    val emailFriendly = when (emailObj.optString("mode")) {
        "gmail_api", "resend_api" -> "Email Ready"
        "mailto_deep_link" -> "Tap to Email"
        else -> "Add Email"
    }
    val waFriendly = when (waObj.optString("mode")) {
        "whatsapp_cloud_text", "whatsapp_cloud_template", "twilio_whatsapp" -> "WhatsApp Live"
        "wa_me_deep_link" -> "1-Tap WhatsApp"
        else -> "Add Phone"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Pictorial Profile Hero Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFF0EA5E9), Color(0xFF6366F1)))),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = (emailTo.firstOrNull()?.uppercaseChar() ?: 'A').toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                        Column {
                            Text("My Profile", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                text = emailTo.ifBlank { "Google Account Connected" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill(emailFriendly, Color(0xFF38BDF8))
                    StatusPill(waFriendly, Color(0xFF10B981))
                    StatusPill(if (kiteConnected) "Kite Linked" else "Kite Optional", Color(0xFFF97316))
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    "Style: ${prof.optString("risk", "Moderate").replaceFirstChar { it.uppercase() }} • ${prof.optString("horizon", "Long-term")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Pictorial One-Click AI Apps Card
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconBadge(Icons.Rounded.AutoAwesome, Color(0xFF8B5CF6), Color(0xFFA78BFA))
                        Column {
                            Text("Connect Your AI App", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Powered by MCP • Tap to copy & open", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    IconButton(onClick = { showMcpInfo = true }) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = "What is MCP?",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    AiAppTile(
                        name = "Claude",
                        icon = Icons.Rounded.AutoAwesome,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onCopyText("Claude link", mcpUrl)
                            onOpenUrl("https://claude.ai/settings/connectors")
                        },
                    )
                    AiAppTile(
                        name = "Gemini",
                        icon = Icons.Rounded.AutoAwesome,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onCopyText("Gemini link", mcpUrl)
                            onOpenUrl("https://gemini.google.com/")
                        },
                    )
                    AiAppTile(
                        name = "ChatGPT",
                        icon = Icons.Rounded.Chat,
                        tint = Color(0xFF10B981),
                        modifier = Modifier.weight(1f),
                        onClick = {
                            onCopyText("ChatGPT link", openApiUrl)
                            onOpenUrl("https://chatgpt.com/gpts")
                        },
                    )
                }
            }
        }

        // Simple Alerts Card
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconBadge(Icons.Rounded.NotificationsActive, Color(0xFF10B981), Color(0xFF34D399))
                    Column {
                        Text("Where to Send Alerts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Receive price moves & portfolio updates", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                OutlinedTextField(
                    value = emailTo,
                    onValueChange = { emailTo = it },
                    label = { Text("Email Address") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = whatsappTo,
                    onValueChange = { whatsappTo = it },
                    label = { Text("WhatsApp Number") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { onSaveAlerts(emailTo, whatsappTo, telegramId, thresholdStr.toDoubleOrNull()) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(46.dp),
                    ) { Text("Save") }
                    OutlinedButton(
                        onClick = onSendTestAlert,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(46.dp),
                    ) {
                        Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.padding(horizontal = 4.dp))
                        Text("Send Test")
                    }
                }
            }
        }

        // Gemini-style Appearance & Basic Settings Card
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconBadge(Icons.Rounded.Palette, Color(0xFF3B82F6), Color(0xFF3B82F6))
                    Column {
                        Text("Theme & Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        Text("Light, Dark or match your phone", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                ThemeModeSelector(themeMode = themeMode, onSelect = onThemeModeChange)
                HorizontalDivider(modifier = Modifier.padding(top = 2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconBadge(Icons.Rounded.Language, Color(0xFF0EA5E9), Color(0xFF0EA5E9))
                        Column {
                            Text("Open links in app", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("Faster browsing without leaving ArthaSutra", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(checked = openLinksInApp, onCheckedChange = onToggleOpenLinksInApp)
                }
                HorizontalDivider(modifier = Modifier.padding(top = 2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconBadge(Icons.Rounded.Info, Color(0xFF8B5CF6), Color(0xFF8B5CF6))
                        Column {
                            Text("What is MCP?", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text("Simple guide to AI connections", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showMcpInfo = true }) {
                            Icon(Icons.Rounded.Info, contentDescription = "Read about MCP", tint = MaterialTheme.colorScheme.primary)
                        }
                        TextButton(onClick = { onOpenUrl(ArthaSutraApi.MCP_DOCS_URL) }) {
                            Text("Docs")
                        }
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(top = 2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        IconBadge(Icons.Rounded.Shield, Color(0xFF10B981), Color(0xFF10B981))
                        Column {
                            Text("App Disclaimer", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            Text(
                                if (disclaimerAcceptedAt.isNotBlank()) "Approved ✓" else "Educational & tracking only",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (disclaimerAcceptedAt.isNotBlank()) Color(0xFF10B981) else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    TextButton(onClick = { showDisclaimer = true }) {
                        Text("Read")
                    }
                }
            }
        }

        // Developer Mode Toggle Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconBadge(Icons.Rounded.Code, Color(0xFF64748B), Color(0xFF94A3B8))
                        Column {
                            Text("Developer Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Endpoints, agent toggles & raw diagnostics", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Switch(checked = developerMode, onCheckedChange = onToggleDeveloperMode)
                }

                AnimatedVisibility(visible = developerMode) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                        HorizontalDivider()
                        Text("User ID: $userId", style = MaterialTheme.typography.labelSmall, fontFamily = FontFamily.Monospace)
                        Text(
                            "App Check: ${AppCheckManager.statusSummary}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Email Mode: ${emailObj.optString("mode")} (${emailObj.optString("recipientSource")}) | WA Mode: ${waObj.optString("mode")}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        OutlinedButton(onClick = { onCopyText("MCP URL", mcpUrl) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.padding(horizontal = 4.dp))
                            Text("Copy MCP: $mcpUrl", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(onClick = { onCopyText("OpenAPI URL", openApiUrl) }, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.padding(horizontal = 4.dp))
                            Text("Copy OpenAPI 3.1: $openApiUrl", style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedTextField(
                            value = telegramId,
                            onValueChange = { telegramId = it },
                            label = { Text("Telegram Chat ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = thresholdStr,
                            onValueChange = { thresholdStr = it },
                            label = { Text("Move Threshold %") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Text("Enabled Agent Modules", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                        AVAILABLE_AGENTS.forEach { agent ->
                            val checked = enabledAgents.contains(agent.key)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(checked = checked, onCheckedChange = { onToggleAgent(agent.key, it) })
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(agent.title, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                                    Text(agent.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onSignOut,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.padding(horizontal = 4.dp))
            Text("Sign Out")
        }
    }

    if (showMcpInfo) {
        McpInfoDialog(
            onDismiss = { showMcpInfo = false },
            onOpenUrl = onOpenUrl,
        )
    }
    if (showDisclaimer) {
        DisclaimerDialog(
            acceptedAt = disclaimerAcceptedAt,
            onDismiss = { showDisclaimer = false },
        )
    }
}

@Composable
fun WatchlistTab(
    items: List<JSONObject>,
    onRefresh: () -> Unit,
    onAddStock: (symbol: String, exchange: String, targetBuy: Double?, targetSell: Double?, note: String) -> Unit,
    onRemoveStock: (symbol: String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var showAdd by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                IconBadge(Icons.Rounded.Bookmark, Color(0xFF0EA5E9), Color(0xFF38BDF8))
                Column {
                    Text("My Watchlist", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${items.size} stocks tracked", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row {
                IconButton(onClick = onRefresh) { Icon(Icons.Rounded.Refresh, contentDescription = "Refresh") }
                Button(onClick = { showAdd = true }, shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text("Add")
                }
            }
        }
        Spacer(Modifier.height(14.dp))

        if (items.isEmpty()) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(Icons.Rounded.ShowChart, contentDescription = null, modifier = Modifier.size(40.dp), tint = Color(0xFF38BDF8))
                    Spacer(Modifier.height(8.dp))
                    Text("Your watchlist is empty", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("Tap Add to follow your favorite stocks and price targets.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(items) { item ->
                    val symbol = item.optString("symbol")
                    val price = item.optDouble("price", Double.NaN)
                    val chg = item.optDouble("changePct", Double.NaN)
                    val isUp = !chg.isNaN() && chg >= 0.0
                    val trendColor = if (isUp) Color(0xFF10B981) else Color(0xFFEF4444)
                    val kiteUrl = item.optString("openInKite").ifBlank { "https://kite.zerodha.com/chart/ext/tvc/NSE/$symbol" }
                    val triggers = item.optJSONArray("triggers") ?: JSONArray()

                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    IconBadge(
                                        if (isUp) Icons.Rounded.TrendingUp else Icons.Rounded.TrendingDown,
                                        trendColor,
                                        trendColor,
                                    )
                                    Column {
                                        Text(symbol, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        if (!price.isNaN()) {
                                            Text("₹%.2f".format(price), style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!chg.isNaN()) {
                                        StatusPill("${if (isUp) "+" else ""}%.2f%%".format(chg), trendColor)
                                    }
                                    IconButton(onClick = { onOpenUrl(kiteUrl) }) {
                                        Icon(Icons.Rounded.OpenInNew, contentDescription = "Open Chart")
                                    }
                                    IconButton(onClick = { onRemoveStock(symbol) }) {
                                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove")
                                    }
                                }
                            }
                            if (triggers.length() > 0) {
                                Spacer(Modifier.height(8.dp))
                                StatusPill("Target Reached!", Color(0xFFF59E0B))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var sym by remember { mutableStateOf("") }
        var exch by remember { mutableStateOf("NSE") }
        var buy by remember { mutableStateOf("") }
        var sell by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Track a Stock") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sym, onValueChange = { sym = it }, label = { Text("Stock Symbol (e.g. INFY)") }, singleLine = true)
                    OutlinedTextField(value = exch, onValueChange = { exch = it }, label = { Text("Exchange (NSE / BSE)") }, singleLine = true)
                    OutlinedTextField(value = buy, onValueChange = { buy = it }, label = { Text("Buy Alert Price (optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(value = sell, onValueChange = { sell = it }, label = { Text("Sell Alert Price (optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Short Note (optional)") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddStock(sym, exch.ifBlank { "NSE" }, buy.toDoubleOrNull(), sell.toDoubleOrNull(), note)
                        showAdd = false
                    },
                    enabled = sym.isNotBlank(),
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
        )
    }
}

@Composable
fun HistoryTab(
    alerts: List<JSONObject>,
    notes: List<JSONObject>,
    movers: List<JSONObject>,
    onRefresh: () -> Unit,
    onAddNote: (symbol: String, title: String, content: String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var showNoteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Activity & History", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row {
                IconButton(onClick = onRefresh) { Icon(Icons.Rounded.Refresh, contentDescription = "Refresh") }
                Button(onClick = { showNoteDialog = true }, shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Text("Note")
                }
            }
        }

        // Alerts Feed
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Recent Alerts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (alerts.isEmpty()) {
                    Text("No alerts sent yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    alerts.forEach { a ->
                        val ch = a.optString("channel")
                        val rawStatus = a.optString("status")
                        val detail = a.optString("detail")
                        val friendlyStatus = when (rawStatus) {
                            "sent", "sent_via_gmail_api" -> "Delivered"
                            "deep_link_ready" -> "Tap to Send"
                            "failed" -> "Needs Attention"
                            else -> "Queued"
                        }
                        val pillColor = when (rawStatus) {
                            "sent", "sent_via_gmail_api" -> Color(0xFF10B981)
                            "deep_link_ready" -> Color(0xFF38BDF8)
                            "failed" -> Color(0xFFEF4444)
                            else -> Color(0xFF94A3B8)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            IconBadge(
                                if (ch == "whatsapp") Icons.Rounded.Chat else Icons.Rounded.Email,
                                pillColor,
                                pillColor,
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(a.optString("subject"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                                    StatusPill(friendlyStatus, pillColor)
                                }
                                Text("To: ${a.optString("recipient")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (detail.startsWith("https://wa.me/") || detail.startsWith("mailto:")) {
                                    TextButton(onClick = { onOpenUrl(detail) }) {
                                        Text(if (ch == "whatsapp") "Open in WhatsApp" else "Open Email App")
                                    }
                                }
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }

        // Movers
        if (movers.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Big Movers Today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    movers.forEach { m ->
                        val pct = m.optDouble("changePct", 0.0)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(m.optString("symbol"), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            StatusPill("${if (pct >= 0) "+" else ""}%.2f%%".format(pct), if (pct >= 0) Color(0xFF10B981) else Color(0xFFEF4444))
                        }
                    }
                }
            }
        }

        // Notes
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconBadge(Icons.Rounded.EditNote, Color(0xFFF59E0B), Color(0xFFFBBF24))
                    Text("My Investment Notes", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                }
                if (notes.isEmpty()) {
                    Text("No notes yet. Tap Note to save a reminder or stock idea.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    notes.forEach { n ->
                        Column {
                            Text("${n.optString("symbol")} • ${n.optString("title")}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                            Text(n.optString("content"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
                        }
                    }
                }
            }
        }
    }

    if (showNoteDialog) {
        var sym by remember { mutableStateOf("GENERAL") }
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            title = { Text("New Investment Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sym, onValueChange = { sym = it }, label = { Text("Stock Symbol (or GENERAL)") }, singleLine = true)
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Your thoughts") })
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddNote(sym, title, content)
                        showNoteDialog = false
                    },
                    enabled = content.isNotBlank(),
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showNoteDialog = false }) { Text("Cancel") } },
        )
    }
}

@Composable
fun KiteSyncTab(
    userId: String,
    kiteConnected: Boolean,
    portfolioJson: JSONObject,
    onSyncFromKite: () -> Unit,
    onConnectKite: (String) -> Unit,
    onAddHolding: (symbol: String, qty: Double, avgPrice: Double, exchange: String, assetType: String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    var showAdd by remember { mutableStateOf(false) }
    val summary = portfolioJson.optJSONObject("summary") ?: JSONObject()
    val kiteSummary = portfolioJson.optJSONObject("kiteSummary")
    val holdingsArr = portfolioJson.optJSONArray("holdings")
        ?: portfolioJson.optJSONArray("topHoldings")
        ?: JSONArray()
    val holdings = (0 until holdingsArr.length()).map { holdingsArr.optJSONObject(it) ?: JSONObject() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Portfolio & Kite Sync", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        // Kite Visual Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    IconBadge(Icons.Rounded.AccountBalanceWallet, Color(0xFFF97316), Color(0xFFFB923C))
                    Column {
                        Text(
                            text = if (kiteConnected) "Zerodha Kite Linked" else "Link Zerodha Kite",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = if (kiteConnected) "Ready to sync live holdings & funds" else "Optional — sync your live holdings in 1 tap",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (kiteConnected && kiteSummary != null) {
                    val tot = kiteSummary.optJSONObject("total") ?: JSONObject()
                    Text(
                        "Current Value: ₹%.2f  •  P&L: ₹%.2f (%.2f%%)".format(
                            tot.optDouble("current", 0.0),
                            tot.optDouble("pnl", 0.0),
                            tot.optDouble("returnPct", 0.0),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Button(onClick = onSyncFromKite, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().height(48.dp)) {
                        Icon(Icons.Rounded.Sync, contentDescription = null)
                        Spacer(Modifier.padding(horizontal = 4.dp))
                        Text("Sync from Kite")
                    }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onConnectKite(ArthaSutraApi.kiteConnectUrl(userId)) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(46.dp),
                        ) { Text("Connect Kite") }
                        OutlinedButton(
                            onClick = onSyncFromKite,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(46.dp),
                        ) { Text("Refresh") }
                    }
                }
            }
        }

        // Manual Holdings Card + Sync to Kite
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text("My Holdings (${holdings.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        if (summary.length() > 0) {
                            Text(
                                "Invested ₹%.0f • P&L ₹%.0f".format(
                                    summary.optDouble("totalInvested", 0.0),
                                    summary.optDouble("totalPnl", 0.0),
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Button(onClick = { showAdd = true }, shape = RoundedCornerShape(14.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Text("Add")
                    }
                }

                if (holdings.isEmpty()) {
                    Text(
                        "No manual holdings yet. Add one here or sync directly from Zerodha Kite above.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    holdings.forEach { h ->
                        val sym = h.optString("symbol")
                        val exch = h.optString("exchange", "NSE")
                        val assetType = h.optString("asset_type", h.optString("assetType", "EQ"))
                        val targetUrl = if (assetType.equals("MF", ignoreCase = true)) {
                            "https://coin.zerodha.com/dashboard/mf/discover"
                        } else {
                            "https://kite.zerodha.com/chart/ext/tvc/$exch/$sym"
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(sym, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                Text(
                                    "${h.optDouble("quantity", 0.0)} units @ ₹${h.optDouble("avg_price", 0.0)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            OutlinedButton(
                                onClick = { onOpenUrl(targetUrl) },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(if (assetType.equals("MF", true)) "Open Coin" else "Sync to Kite")
                            }
                        }
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (showAdd) {
        var sym by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("") }
        var avg by remember { mutableStateOf("") }
        var exch by remember { mutableStateOf("NSE") }
        var asset by remember { mutableStateOf("EQ") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Holding") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sym, onValueChange = { sym = it }, label = { Text("Symbol (e.g. TCS)") }, singleLine = true)
                    OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Quantity (0 to remove)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(value = avg, onValueChange = { avg = it }, label = { Text("Average Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                    OutlinedTextField(value = exch, onValueChange = { exch = it }, label = { Text("Exchange (NSE / BSE)") }, singleLine = true)
                    OutlinedTextField(value = asset, onValueChange = { asset = it }, label = { Text("Type (EQ / ETF / MF)") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddHolding(sym, qty.toDoubleOrNull() ?: 0.0, avg.toDoubleOrNull() ?: 0.0, exch.ifBlank { "NSE" }, asset.ifBlank { "EQ" })
                        showAdd = false
                    },
                    enabled = sym.isNotBlank() && qty.toDoubleOrNull() != null && avg.toDoubleOrNull() != null,
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
        )
    }
}
