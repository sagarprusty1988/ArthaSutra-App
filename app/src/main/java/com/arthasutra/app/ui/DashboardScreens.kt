package com.arthasutra.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arthasutra.app.data.AiApp
import com.arthasutra.app.data.ArthaSutraApi
import com.arthasutra.app.security.AppCheckManager
import kotlinx.coroutines.delay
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
    AgentModule("alerts", "Notifications", "Instant App Inbox alerts"),
)

@Composable
internal fun IconBadge(icon: ImageVector, color: Color) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
    }
}

@Composable
internal fun StatusPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun AiAppTile(
    name: String,
    icon: ImageVector,
    tint: Color,
    copied: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = tint.copy(alpha = if (copied) 0.24f else 0.14f),
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = if (copied) Icons.Rounded.Check else icon,
                contentDescription = name,
                tint = tint,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (copied) "Copied!" else name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FontSizeModeSelector(
    fontSizeMode: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = listOf(
        "small" to "Small",
        "medium" to "Medium",
        "large" to "Large",
    )
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            "Text Size",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            options.forEachIndexed { idx, (key, label) ->
                SegmentedButton(
                    shape = SegmentedButtonDefaults.itemShape(index = idx, count = options.size),
                    onClick = { onSelect(key) },
                    selected = fontSizeMode == key,
                    label = {
                        Text(
                            label,
                            maxLines = 1,
                            fontWeight = if (fontSizeMode == key) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                )
            }
        }
        val previewSp = when (fontSizeMode) {
            "small" -> 12.sp
            "large" -> 16.sp
            else -> 14.sp
        }
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = "Aa — Easy to read across every tab",
                fontSize = previewSp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileTab(
    userId: String,
    connectorUrl: String = "",
    connectorPrefix: String = "",
    alertsStatus: JSONObject,
    memoryJson: JSONObject,
    kiteConnected: Boolean,
    isRefreshing: Boolean = false,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    fontSizeMode: String = "medium",
    onFontSizeModeChange: (String) -> Unit = {},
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
    onOpenNativeApp: (packageName: String, fallbackUrl: String) -> Unit = { _, url -> onOpenUrl(url) },
    onRotateConnectorLink: () -> Unit = {},
    onRevokeConnectorLink: () -> Unit = {},
    onRefresh: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = semanticColors()
    var showMcpInfo by remember { mutableStateOf(false) }
    var showDisclaimer by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var selectedAiApp by remember { mutableStateOf<AiApp?>(null) }
    var lastCopiedApp by remember { mutableStateOf("") }

    LaunchedEffect(lastCopiedApp) {
        if (lastCopiedApp.isNotBlank()) {
            delay(1800)
            lastCopiedApp = ""
        }
    }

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
    val riskText = prof.optString("risk_profile", prof.optString("risk", "Moderate"))
        .replaceFirstChar { it.uppercase() }
    val horizonText = prof.optString("horizon", "Long-term")

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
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
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(colors.blue, colors.purple))),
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
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        IconButton(onClick = onRefresh) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Refresh profile")
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusPill(emailFriendly, colors.blue)
                        StatusPill(waFriendly, colors.green)
                        StatusPill(if (kiteConnected) "Kite Linked" else "Kite Optional", colors.orange)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "Style: $riskText • $horizonText",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Simple App-Only Alerts Card
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            IconBadge(Icons.Rounded.NotificationsActive, colors.green)
                            Column {
                                Text("App Inbox Alerts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "All alerts & AI findings deliver inside your app inbox",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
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
                    OutlinedTextField(
                        value = thresholdStr,
                        onValueChange = { thresholdStr = it },
                        label = { Text("Big Move Alert Threshold (%)") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onSaveAlerts("", "", "", thresholdStr.toDoubleOrNull()) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) { Text("Save") }
                        OutlinedButton(
                            onClick = onSendTestAlert,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(48.dp),
                        ) {
                            Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.padding(horizontal = 4.dp))
                            Text("Test Alert")
                        }
                    }
                }
            }

            // Gemini-style Appearance & Basic Settings Card
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        IconBadge(Icons.Rounded.Palette, MaterialTheme.colorScheme.primary)
                        Column {
                            Text("Theme & Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text("Light, Dark or match your phone", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    ThemeModeSelector(themeMode = themeMode, onSelect = onThemeModeChange)
                    HorizontalDivider()
                    FontSizeModeSelector(fontSizeMode = fontSizeMode, onSelect = onFontSizeModeChange)
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            IconBadge(Icons.Rounded.Language, colors.blue)
                            Column {
                                Text("Open links in app", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text("Faster browsing inside ArthaSutra", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(checked = openLinksInApp, onCheckedChange = onToggleOpenLinksInApp)
                    }
                    HorizontalDivider()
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
                            IconBadge(Icons.Rounded.Info, colors.purple)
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
                    HorizontalDivider()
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
                            IconBadge(Icons.Rounded.Shield, colors.green)
                            Column {
                                Text("App Disclaimer", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(
                                    if (disclaimerAcceptedAt.isNotBlank()) "Approved ✓" else "Learning & tracking only",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (disclaimerAcceptedAt.isNotBlank()) colors.green else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        TextButton(onClick = { showDisclaimer = true }) {
                            Text("Read")
                        }
                    }
                }
            }

            // Developer Mode Toggle Card (OFF by default)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            IconBadge(Icons.Rounded.Code, colors.slate)
                            Column {
                                Text("Developer Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                Text("Technical links, agent toggles & diagnostics", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
                                Text("Copy OAuth MCP: $mcpUrl", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            if (connectorUrl.isNotBlank()) {
                                OutlinedButton(onClick = { onCopyText("Personal Link", connectorUrl) }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.padding(horizontal = 4.dp))
                                    Text("Copy Personal Link (${connectorPrefix.ifBlank { "active" }})", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = onRotateConnectorLink, modifier = Modifier.weight(1f)) {
                                    Text(if (connectorPrefix.isNotBlank()) "Rotate Link" else "Create Link", style = MaterialTheme.typography.labelSmall)
                                }
                                if (connectorPrefix.isNotBlank()) {
                                    OutlinedButton(onClick = onRevokeConnectorLink, modifier = Modifier.weight(1f)) {
                                        Text("Revoke Link", style = MaterialTheme.typography.labelSmall, color = colors.red)
                                    }
                                }
                            }
                            OutlinedButton(onClick = { onCopyText("OpenAPI URL", openApiUrl) }, modifier = Modifier.fillMaxWidth()) {
                                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.padding(horizontal = 4.dp))
                                Text("Copy OpenAPI 3.1: $openApiUrl", style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                onClick = { showSignOutConfirm = true },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp),
            ) {
                Icon(Icons.Rounded.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.padding(horizontal = 4.dp))
                Text("Sign Out")
            }
        }
    }

    selectedAiApp?.let { aiApp ->
        AiSetupSheet(
            app = aiApp,
            personalConnectorUrl = connectorUrl,
            fallbackMcpUrl = mcpUrl,
            connectorPrefix = connectorPrefix,
            onDismiss = { selectedAiApp = null },
            onCopyLink = { label, url ->
                lastCopiedApp = aiApp.displayName
                onCopyText(label, url)
            },
            onOpenUrl = onOpenUrl,
            onOpenNativeApp = onOpenNativeApp,
            onRotateLink = onRotateConnectorLink,
        )
    }

    if (showMcpInfo) {
        McpInfoDialog(onDismiss = { showMcpInfo = false }, onOpenUrl = onOpenUrl)
    }
    if (showDisclaimer) {
        DisclaimerDialog(acceptedAt = disclaimerAcceptedAt, onDismiss = { showDisclaimer = false })
    }
    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Sign out?", fontWeight = FontWeight.Bold) },
            text = { Text("You can sign back in anytime with Google. Your saved watchlist and notes stay safe on the server.") },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirm = false
                        onSignOut()
                    },
                ) { Text("Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) { Text("Stay") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WatchlistTab(
    items: List<JSONObject>,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit,
    onAddStock: (symbol: String, exchange: String, targetBuy: Double?, targetSell: Double?, note: String, priority: String) -> Unit,
    onRemoveStock: (symbol: String) -> Unit,
    onSearchInstruments: suspend (query: String, type: String) -> List<JSONObject> = { _, _ -> emptyList() },
    onOpenUrl: (String) -> Unit,
) {
    val colors = semanticColors()
    var showAdd by remember { mutableStateOf(false) }
    var pendingDeleteSymbol by remember { mutableStateOf<String?>(null) }
    var expandedKey by remember { mutableStateOf<String?>(null) }
    var activeFilter by remember { mutableStateOf("all") }
    var quickSearch by remember { mutableStateOf("") }
    var quickResults by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchDoneFor by remember { mutableStateOf("") }
    var quickPriority by remember { mutableStateOf("normal") }

    LaunchedEffect(quickSearch) {
        val q = quickSearch.trim()
        if (q.length < 2) {
            quickResults = emptyList()
            isSearching = false
            searchDoneFor = ""
            return@LaunchedEffect
        }
        isSearching = true
        delay(300)
        val res = runCatching { onSearchInstruments(q, "all") }.getOrDefault(emptyList())
        quickResults = res
        searchDoneFor = q
        isSearching = false
    }

    val filteredItems = remember(items, activeFilter) {
        items.filter { it ->
            val aType = it.optString("assetType", it.optString("asset_type")).uppercase()
            val sym = it.optString("symbol").uppercase()
            val isMf = aType == "MF" || sym.startsWith("INF") || it.optString("assetLabel") == "Mutual Fund"
            val isEtf = aType == "ETF" || it.optString("assetLabel").contains("ETF", true)
            val triggers = it.optJSONArray("triggers")
            val hasTrigger = triggers != null && triggers.length() > 0
            when (activeFilter) {
                "eq" -> !isMf && !isEtf
                "mf" -> isMf
                "etf" -> isEtf
                "targets" -> hasTrigger
                else -> true
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    IconBadge(Icons.Rounded.Bookmark, colors.blue)
                    Column {
                        Text("My Watchlist", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "${filteredItems.size} of ${items.size} items • Tap card for graph",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onRefresh) { Icon(Icons.Rounded.Refresh, contentDescription = "Refresh watchlist") }
                    OutlinedButton(onClick = { showAdd = true }, shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.padding(horizontal = 2.dp))
                        Text("Custom")
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // Always-visible Search-to-Add Bar
            OutlinedTextField(
                value = quickSearch,
                onValueChange = { quickSearch = it },
                placeholder = { Text("Search stock, ETF or mutual fund…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (isSearching) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    } else if (quickSearch.isNotBlank()) {
                        IconButton(onClick = { quickSearch = ""; quickResults = emptyList() }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                maxLines = 1,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            AnimatedVisibility(visible = quickSearch.trim().length >= 2 && (quickResults.isNotEmpty() || (!isSearching && searchDoneFor == quickSearch.trim()))) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (quickResults.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "Priority when adding:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf("high" to "High", "normal" to "Normal", "low" to "Low").forEach { (k, lbl) ->
                                        FilterChip(
                                            selected = quickPriority == k,
                                            onClick = { quickPriority = k },
                                            label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
                                        )
                                    }
                                }
                            }
                            HorizontalDivider()
                            Column(
                                modifier = Modifier.fillMaxWidth().heightIn(max = 270.dp).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                quickResults.take(8).forEach { r ->
                                    val rSym = r.optString("symbol")
                                    val rName = r.optString("name", rSym).ifBlank { rSym }
                                    val rExch = r.optString("exchange", "NSE")
                                    val rType = r.optString("assetType", if (rExch == "AMFI") "MF" else "EQ").uppercase()
                                    val rIsMf = rType == "MF" || rExch.equals("AMFI", true)
                                    val rLabel = r.optString("assetLabel").ifBlank { if (rIsMf) "Mutual Fund" else rExch }
                                    val rScheme = r.optString("schemeCode")
                                    val rHouse = r.optString("fundHouse")
                                    val rNav = r.optDouble("nav", Double.NaN).takeIf { !it.isNaN() && it > 0.0 }
                                    val rGfUrl = r.optString("googleFinanceUrl").ifBlank {
                                        if (!rIsMf && rSym.isNotBlank()) "https://www.google.com/finance/quote/$rSym:${if (rExch.equals("BSE", true)) "BOM" else "NSE"}" else ""
                                    }
                                    val addSym = if (rIsMf && rSym.isBlank()) rScheme else rSym
                                    val addExch = if (rIsMf) "AMFI" else if (rExch in listOf("NSE", "BSE")) rExch else "NSE"
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                StatusPill(rLabel, if (rIsMf) colors.orange else colors.blue)
                                                Text(
                                                    buildString {
                                                        if (rIsMf) {
                                                            if (rScheme.isNotBlank()) append("Code $rScheme")
                                                            if (rNav != null) {
                                                                if (isNotEmpty()) append(" • ")
                                                                append("NAV ${formatInr(rNav)}")
                                                            }
                                                        } else {
                                                            append(rSym)
                                                        }
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            if (rIsMf && rHouse.isNotBlank()) {
                                                Text(rHouse, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        if (rGfUrl.isNotBlank()) {
                                            IconButton(onClick = { onOpenUrl(rGfUrl) }, modifier = Modifier.size(34.dp)) {
                                                Icon(Icons.Rounded.OpenInNew, contentDescription = "Open Google Finance", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Button(
                                            onClick = {
                                                onAddStock(addSym, addExch, null, null, "", quickPriority)
                                                quickSearch = ""
                                                quickResults = emptyList()
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        ) {
                                            Text("Track", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "No instant match for \"${quickSearch.trim()}\". Try another name or check Google Finance.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f),
                                )
                                TextButton(onClick = { onOpenUrl("https://www.google.com/finance/quote/${quickSearch.trim().uppercase()}:NSE") }) {
                                    Text("Google")
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "all" to "All",
                    "eq" to "Stocks",
                    "mf" to "Mutual Funds",
                    "etf" to "ETFs",
                    "targets" to "Targets Hit",
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = activeFilter == key,
                        onClick = { activeFilter = key },
                        label = { Text(label) },
                    )
                }
            }
            Spacer(Modifier.height(10.dp))

            if (filteredItems.isEmpty()) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                    Column(
                        modifier = Modifier.padding(28.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Rounded.ShowChart, contentDescription = null, modifier = Modifier.size(44.dp), tint = colors.blue)
                        Spacer(Modifier.height(10.dp))
                        Text(
                            if (items.isEmpty()) "Your watchlist is empty" else "No items match this filter",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (items.isEmpty()) "Use the search bar above to find stocks, ETFs, or mutual funds."
                            else "Switch filter above to view all saved items.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp),
                ) {
                    val orderedGroups = listOf(
                        "Stocks" to filteredItems.filter {
                            val a = it.optString("assetType", it.optString("asset_type")).uppercase()
                            val s = it.optString("symbol").uppercase()
                            val lbl = it.optString("assetLabel")
                            a != "MF" && a != "ETF" && !s.startsWith("INF") && lbl != "Mutual Fund" && !lbl.contains("ETF", true)
                        },
                        "Mutual Funds" to filteredItems.filter {
                            val a = it.optString("assetType", it.optString("asset_type")).uppercase()
                            val s = it.optString("symbol").uppercase()
                            a == "MF" || s.startsWith("INF") || it.optString("assetLabel") == "Mutual Fund"
                        },
                        "ETFs" to filteredItems.filter {
                            val a = it.optString("assetType", it.optString("asset_type")).uppercase()
                            a == "ETF" || it.optString("assetLabel").contains("ETF", true)
                        },
                    ).filter { it.second.isNotEmpty() }

                    orderedGroups.forEach { (groupTitle, groupItems) ->
                        item(key = "hdr_$groupTitle") {
                            Text(
                                "$groupTitle (${groupItems.size})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 4.dp),
                            )
                        }
                        items(groupItems, key = { it.optString("symbol") + "_" + it.optString("exchange", "NSE") }) { item ->
                        val symbol = item.optString("symbol")
                        val exchange = item.optString("exchange", "NSE")
                        val cardKey = "${symbol}_$exchange"
                        val isExpanded = expandedKey == cardKey
                        val displayName = item.optString("displayName").ifBlank { cleanItemDisplayName(item) }
                        val typeLabel = item.optString("assetLabel").ifBlank { cleanAssetTypeLabel(item) }
                        val isMf = item.optString("assetType", item.optString("asset_type")).equals("MF", true) ||
                            symbol.uppercase().startsWith("INF") || typeLabel == "Mutual Fund"
                        val priority = item.optString("priority", "normal").lowercase()
                        val price = item.optDouble("nav", item.optDouble("price", Double.NaN))
                        val hasLive = if (item.has("hasLivePrice")) item.optBoolean("hasLivePrice", false) else !price.isNaN() && price > 0.0
                        val chgVal = item.optDouble("change", Double.NaN).takeIf { !it.isNaN() }
                        val chg = item.optDouble("changePct", Double.NaN)
                        val isUp = chg.isNaN() || chg >= 0.0
                        val trendColor = if (!hasLive) colors.slate else if (isUp) colors.green else colors.red
                        val openUrl = if (isMf) {
                            item.optString("openInCoin").ifBlank { "https://coin.zerodha.com/dashboard/mf/discover" }
                        } else {
                            item.optString("openInKite").ifBlank { "https://kite.zerodha.com/chart/ext/tvc/$exchange/$symbol" }
                        }
                        val googleFinanceUrl = item.optString("googleFinanceUrl").ifBlank {
                            if (!isMf && symbol.isNotBlank()) "https://www.google.com/finance/quote/$symbol:${if (exchange.equals("BSE", true)) "BOM" else "NSE"}" else ""
                        }
                        val triggers = item.optJSONArray("triggers") ?: JSONArray()
                        val triggerLabels = item.optJSONArray("triggerLabels") ?: JSONArray()
                        val triggerBadgeText = when {
                            triggerLabels.length() > 0 -> triggerLabels.optString(0)
                            triggers.length() > 0 -> "Target Reached!"
                            else -> ""
                        }
                        val closes = item.optJSONArray("recentCloses").toDoubleList()
                        val prevClose = item.optDouble("prevClose", Double.NaN).takeIf { !it.isNaN() }
                        val dayOpen = item.optDouble("dayOpen", Double.NaN).takeIf { !it.isNaN() }
                        val dayHigh = item.optDouble("dayHigh", Double.NaN).takeIf { !it.isNaN() }
                        val dayLow = item.optDouble("dayLow", Double.NaN).takeIf { !it.isNaN() }
                        val targetBuy = item.optDouble("targetBuy", item.optDouble("target_buy", Double.NaN)).takeIf { !it.isNaN() }
                        val targetSell = item.optDouble("targetSell", item.optDouble("target_sell", Double.NaN)).takeIf { !it.isNaN() }
                        val low52 = item.optDouble("low52w", Double.NaN).takeIf { !it.isNaN() }
                        val high52 = item.optDouble("high52w", Double.NaN).takeIf { !it.isNaN() }
                        val noteText = item.optString("note").trim()
                        val fundHouse = item.optString("fundHouse").trim()
                        val navDate = item.optString("navDate").trim()
                        val schemeCode = item.optString("schemeCode").trim()
                        val mfCategory = item.optString("category").trim()

                        val priorityBarColor = when (priority) {
                            "high" -> colors.orange
                            "low" -> colors.slate
                            else -> Color(0xFF0D9488) // cool teal
                        }
                        val watchlistTint = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
                            Color(0xFF2DD4BF)
                        } else {
                            Color(0xFF0D9488)
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedKey = if (isExpanded) null else cardKey },
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = watchlistTint.copy(alpha = 0.08f),
                            ),
                            border = BorderStroke(1.dp, watchlistTint.copy(alpha = 0.22f)),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .fillMaxHeight()
                                        .background(priorityBarColor),
                                )
                                Column(modifier = Modifier.weight(1f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        IconBadge(
                                            when {
                                                isMf -> Icons.Rounded.AccountBalanceWallet
                                                isUp -> Icons.Rounded.TrendingUp
                                                else -> Icons.Rounded.TrendingDown
                                            },
                                            if (isMf && chg.isNaN()) colors.blue else trendColor,
                                        )
                                        Column {
                                            Text(
                                                displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = if (isExpanded) 3 else 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                if (isMf) {
                                                    buildString {
                                                        append(typeLabel)
                                                        if (schemeCode.isNotBlank()) append(" • #$schemeCode")
                                                        else if (fundHouse.isNotBlank()) append(" • ${fundHouse.substringBefore(" Mutual")}")
                                                    }
                                                } else if (displayName != symbol && symbol.isNotBlank()) {
                                                    "$typeLabel • $symbol"
                                                } else {
                                                    typeLabel
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Column(horizontalAlignment = Alignment.End) {
                                            if (hasLive && !price.isNaN()) {
                                                Text(
                                                    if (isMf) "NAV ${formatInr(price)}" else formatInr(price),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                )
                                            } else {
                                                StatusPill(item.optString("statusLabel").ifBlank { if (isMf) "NAV pending" else "Price pending" }, colors.slate)
                                            }
                                            if (hasLive && !chg.isNaN()) {
                                                Spacer(Modifier.height(2.dp))
                                                StatusPill("${if (isUp) "+" else ""}%.2f%%".format(chg), trendColor)
                                            } else if (hasLive && isMf && navDate.isNotBlank()) {
                                                Spacer(Modifier.height(2.dp))
                                                Text(navDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = if (isExpanded) "Collapse" else "Expand chart",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                if ((triggerBadgeText.isNotBlank() || priority == "high") && !isExpanded) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (priority == "high") StatusPill("High Priority", colors.orange)
                                        if (triggerBadgeText.isNotBlank()) StatusPill(triggerBadgeText, colors.amber)
                                    }
                                }

                                AnimatedVisibility(visible = isExpanded) {
                                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                        HorizontalDivider()
                                        if (triggerBadgeText.isNotBlank() || priority == "high") {
                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                if (priority == "high") StatusPill("High Priority", colors.orange)
                                                if (triggerBadgeText.isNotBlank()) StatusPill(triggerBadgeText, colors.amber)
                                            }
                                        }
                                        Text(
                                            if (isMf) "30-Day NAV Trend" else "1-Month Price Trend",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        SparklineChart(
                                            points = closes,
                                            lineColor = if (isMf && chg.isNaN()) colors.blue else trendColor,
                                            referenceValue = if (isMf) prevClose else (targetBuy ?: prevClose),
                                        )

                                        if (!isMf && (chgVal != null || prevClose != null || dayOpen != null || dayHigh != null || dayLow != null)) {
                                            Surface(
                                                shape = RoundedCornerShape(16.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Text(
                                                        "Today's Performance",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                    )
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                        MetricCell(
                                                            "Today's Move",
                                                            when {
                                                                chgVal != null && !chg.isNaN() -> "${if (isUp) "+" else ""}${formatInr(chgVal)} (${if (isUp) "+" else ""}%.2f%%)".format(chg)
                                                                !chg.isNaN() -> "${if (isUp) "+" else ""}%.2f%%".format(chg)
                                                                else -> "—"
                                                            },
                                                            valueColor = if (hasLive) trendColor else MaterialTheme.colorScheme.onSurface,
                                                            modifier = Modifier.weight(1f),
                                                        )
                                                        MetricCell("Prev Close", prevClose?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                    }
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                        MetricCell("Open", dayOpen?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                        MetricCell("Day High / Low", "${dayHigh?.let { formatInr(it, 0) } ?: "—"} / ${dayLow?.let { formatInr(it, 0) } ?: "—"}", modifier = Modifier.weight(1f))
                                                    }
                                                }
                                            }
                                        }

                                        if (!price.isNaN() && targetBuy != null && targetSell != null && targetSell > targetBuy) {
                                            RangePositionBar(
                                                current = price,
                                                low = targetBuy,
                                                high = targetSell,
                                                lowLabel = "Buy ${formatInr(targetBuy, 0)}",
                                                highLabel = "Sell ${formatInr(targetSell, 0)}",
                                                color = colors.amber,
                                            )
                                        } else if (!price.isNaN() && low52 != null && high52 != null && high52 > low52) {
                                            RangePositionBar(
                                                current = price,
                                                low = low52,
                                                high = high52,
                                                lowLabel = "52W Low ${formatInr(low52, 0)}",
                                                highLabel = "52W High ${formatInr(high52, 0)}",
                                                color = trendColor,
                                            )
                                        }

                                        if (isMf) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                MetricCell("Fund House", fundHouse.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                                MetricCell("Scheme Code", schemeCode.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                            }
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                MetricCell(
                                                    "Latest Change",
                                                    if (chgVal != null && !chg.isNaN()) "${if (isUp) "+" else ""}${formatInr(chgVal)} (${if (isUp) "+" else ""}%.2f%%)".format(chg) else "—",
                                                    valueColor = if (!chg.isNaN()) trendColor else MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                MetricCell("NAV Date", navDate.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                            }
                                            if (mfCategory.isNotBlank()) {
                                                MetricCell("Category", mfCategory, modifier = Modifier.fillMaxWidth())
                                            }
                                        } else {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                MetricCell("Buy Target", targetBuy?.let { formatInr(it) } ?: "Not set", modifier = Modifier.weight(1f))
                                                MetricCell("Sell Target", targetSell?.let { formatInr(it) } ?: "Not set", modifier = Modifier.weight(1f))
                                            }
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                MetricCell("52W Low", low52?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                MetricCell("52W High", high52?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                            }
                                        }

                                        if (noteText.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text(
                                                    noteText,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(10.dp),
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            if (googleFinanceUrl.isNotBlank()) {
                                                TextButton(onClick = { onOpenUrl(googleFinanceUrl) }) {
                                                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(Modifier.padding(horizontal = 3.dp))
                                                    Text("Google Finance")
                                                }
                                            }
                                            TextButton(onClick = { onOpenUrl(openUrl) }) {
                                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.padding(horizontal = 3.dp))
                                                Text(if (isMf) "Open Coin" else "Open Chart")
                                            }
                                            TextButton(onClick = { pendingDeleteSymbol = symbol }) {
                                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove $symbol", modifier = Modifier.size(18.dp), tint = colors.red)
                                                Spacer(Modifier.padding(horizontal = 2.dp))
                                                Text("Remove", color = colors.red)
                                            }
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var sym by remember { mutableStateOf("") }
        var searchQuery by remember { mutableStateOf("") }
        var searchResults by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
        var exch by remember { mutableStateOf("NSE") }
        var buy by remember { mutableStateOf("") }
        var sell by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        var priority by remember { mutableStateOf("normal") }

        LaunchedEffect(searchQuery) {
            val q = searchQuery.trim()
            if (q.length < 2 || q.equals(sym, true)) {
                searchResults = emptyList()
                return@LaunchedEffect
            }
            delay(300)
            searchResults = onSearchInstruments(q, "all")
        }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Track a Stock or Fund", fontWeight = FontWeight.Bold) },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                            sym = it.trim().uppercase()
                        },
                        label = { Text("Search Name or Symbol (e.g. HDFC, Tata)") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                    )
                    if (searchResults.isNotEmpty()) {
                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)) {
                            Column(modifier = Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                searchResults.take(5).forEach { r ->
                                    val rSym = r.optString("symbol")
                                    val rName = r.optString("name", rSym)
                                    val rExch = r.optString("exchange", "NSE")
                                    val rLabel = r.optString("assetLabel", rExch)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                sym = rSym
                                                searchQuery = rSym
                                                if (rExch in listOf("NSE", "BSE")) exch = rExch
                                                searchResults = emptyList()
                                            }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(rName, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(rSym, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                        StatusPill(rLabel, colors.blue)
                                    }
                                }
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("NSE", "BSE").forEach { option ->
                            FilterChip(selected = exch == option, onClick = { exch = option }, label = { Text(option) })
                        }
                    }
                    Text("Priority", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("high" to "High", "normal" to "Normal", "low" to "Low").forEach { (k, lbl) ->
                            FilterChip(selected = priority == k, onClick = { priority = k }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(value = buy, onValueChange = { buy = it }, label = { Text("Buy Alert Price (optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = sell, onValueChange = { sell = it }, label = { Text("Sell Alert Price (optional)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Short Note (optional)") }, shape = RoundedCornerShape(14.dp))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddStock(sym, exch, buy.toDoubleOrNull(), sell.toDoubleOrNull(), note, priority)
                        showAdd = false
                    },
                    enabled = sym.isNotBlank(),
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
        )
    }

    pendingDeleteSymbol?.let { symToRemove ->
        AlertDialog(
            onDismissRequest = { pendingDeleteSymbol = null },
            shape = RoundedCornerShape(28.dp),
            title = { Text("Remove $symToRemove?", fontWeight = FontWeight.Bold) },
            text = { Text("Stop tracking $symToRemove in your watchlist?") },
            confirmButton = {
                Button(
                    onClick = {
                        onRemoveStock(symToRemove)
                        pendingDeleteSymbol = null
                    },
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteSymbol = null }) { Text("Keep") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryTab(
    alerts: List<JSONObject>,
    notes: List<JSONObject>,
    movers: List<JSONObject>,
    unreadCount: Int = 0,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit,
    onMarkAllRead: () -> Unit = {},
    onDeleteAlert: (alertId: String) -> Unit = {},
    onClearAllAlerts: () -> Unit = {},
    onAddNote: (symbol: String, title: String, content: String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = semanticColors()
    var showNoteDialog by remember { mutableStateOf(false) }
    var showClearAllDialog by remember { mutableStateOf(false) }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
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
                Text(
                    if (unreadCount > 0) "$unreadCount unread • ${alerts.size} alerts • ${notes.size} notes"
                    else "${alerts.size} alerts • ${notes.size} notes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (unreadCount > 0) {
                        TextButton(onClick = onMarkAllRead) { Text("Mark read") }
                    }
                    if (alerts.isNotEmpty()) {
                        TextButton(onClick = { showClearAllDialog = true }) {
                            Text("Clear all", color = colors.red)
                        }
                    }
                    IconButton(onClick = onRefresh) { Icon(Icons.Rounded.Refresh, contentDescription = "Refresh history") }
                    Button(onClick = { showNoteDialog = true }, shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.padding(horizontal = 2.dp))
                        Text("Note")
                    }
                }
            }

            if (showClearAllDialog) {
                AlertDialog(
                    onDismissRequest = { showClearAllDialog = false },
                    shape = RoundedCornerShape(28.dp),
                    title = { Text("Clear all notifications?", fontWeight = FontWeight.Bold) },
                    text = { Text("This removes all ${alerts.size} notifications from your inbox.") },
                    confirmButton = {
                        Button(onClick = { onClearAllAlerts(); showClearAllDialog = false }) { Text("Clear All") }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearAllDialog = false }) { Text("Cancel") }
                    },
                )
            }

            // Alerts Feed (ALL entries)
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Notifications (${alerts.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    if (alerts.isEmpty()) {
                        Text("No notifications yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        alerts.forEachIndexed { idx, a ->
                            val ch = a.optString("channel")
                            val rawStatus = a.optString("status")
                            val detail = a.optString("detail")
                            val actionUrl = a.optString("actionUrl").ifBlank {
                                if (detail.startsWith("https://wa.me/") || detail.startsWith("mailto:")) detail else ""
                            }
                            val isUnread = a.has("isRead") && !a.optBoolean("isRead", true)
                            val timeLabel = formatFriendlyTimestamp(a.optString("createdAt", a.optString("created_at")))
                            val friendlyStatus = a.optString("statusLabel").ifBlank {
                                when (rawStatus) {
                                    "delivered_in_app" -> "In-App"
                                    "sent", "sent_via_gmail_api" -> "Delivered"
                                    "deep_link_ready" -> "Ready to Send"
                                    "failed" -> "Could Not Send"
                                    else -> "Needs Setup"
                                }
                            }
                            val pillColor = when (rawStatus) {
                                "delivered_in_app" -> colors.blue
                                "sent", "sent_via_gmail_api" -> colors.green
                                "deep_link_ready" -> colors.blue
                                "failed" -> colors.red
                                else -> colors.slate
                            }
                            val channelLabel = a.optString("channelLabel")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                IconBadge(
                                    when (ch) {
                                        "app" -> Icons.Rounded.NotificationsActive
                                        "whatsapp" -> Icons.Rounded.Chat
                                        else -> Icons.Rounded.Email
                                    },
                                    if (isUnread) colors.amber else pillColor,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            a.optString("subject").ifBlank { "Market Alert" },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f).padding(end = 6.dp),
                                        )
                                        StatusPill(friendlyStatus, pillColor)
                                        val alertId = a.optString("id")
                                        if (alertId.isNotBlank()) {
                                            IconButton(
                                                onClick = { onDeleteAlert(alertId) },
                                                modifier = Modifier.size(30.dp),
                                            ) {
                                                Icon(
                                                    Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Delete notification",
                                                    tint = colors.red,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                    val recipient = a.optString("recipient")
                                    val metaParts = listOfNotNull(
                                        channelLabel.takeIf { it.isNotBlank() },
                                        recipient.takeIf { it.isNotBlank() },
                                    )
                                    if (metaParts.isNotEmpty()) {
                                        Text(
                                            metaParts.joinToString(" • "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (detail.isNotBlank() && detail != actionUrl) {
                                        Text(
                                            detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    if (timeLabel.isNotBlank()) {
                                        Text(
                                            timeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    if (actionUrl.isNotBlank()) {
                                        TextButton(onClick = { onOpenUrl(actionUrl) }) {
                                            Text(if (ch == "whatsapp") "Open in WhatsApp" else "Open Email App")
                                        }
                                    }
                                }
                            }
                            if (idx < alerts.lastIndex) {
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }

            // Movers
            if (movers.isNotEmpty()) {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Big Movers Today", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        movers.forEach { m ->
                            val pct = m.optDouble("changePct", 0.0)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(cleanItemDisplayName(m), style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                StatusPill("${if (pct >= 0) "+" else ""}%.2f%%".format(pct), if (pct >= 0) colors.green else colors.red)
                            }
                        }
                    }
                }
            }

            // Notes (ALL entries)
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        IconBadge(Icons.Rounded.EditNote, colors.amber)
                        Text("My Investment Notes (${notes.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    }
                    if (notes.isEmpty()) {
                        Text("No notes yet. Tap Note to save a reminder or stock idea.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        notes.forEachIndexed { idx, n ->
                            val noteTime = formatFriendlyTimestamp(n.optString("createdAt", n.optString("created_at")))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${n.optString("symbol")} • ${n.optString("title")}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                Text(n.optString("content"), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (noteTime.isNotBlank()) {
                                    Text(noteTime, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (idx < notes.lastIndex) {
                                HorizontalDivider()
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showNoteDialog) {
        var sym by remember { mutableStateOf("GENERAL") }
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            shape = RoundedCornerShape(28.dp),
            title = { Text("New Investment Note", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = sym, onValueChange = { sym = it.uppercase() }, label = { Text("Stock Symbol (or GENERAL)") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("Your thoughts") }, shape = RoundedCornerShape(14.dp))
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

private fun extractJsonObjectList(raw: Any?): List<JSONObject> {
    val arr = when (raw) {
        is JSONArray -> raw
        is JSONObject -> raw.optJSONArray("data") ?: raw.optJSONArray("holdings")
        else -> null
    } ?: return emptyList()
    return (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KiteSyncTab(
    userId: String,
    kiteConnected: Boolean,
    portfolioJson: JSONObject,
    isRefreshing: Boolean = false,
    onSyncFromKite: () -> Unit,
    onConnectKite: (String) -> Unit,
    onDisconnectKite: () -> Unit = {},
    onAddHolding: (symbol: String, qty: Double, avgPrice: Double, exchange: String, assetType: String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    val colors = semanticColors()
    var showAdd by remember { mutableStateOf(false) }
    var expandedKey by remember { mutableStateOf<String?>(null) }
    var portfolioFilter by remember { mutableStateOf("all") }
    val summary = portfolioJson.optJSONObject("dedupedSummary")
        ?: portfolioJson.optJSONObject("summary")
        ?: JSONObject()
    val kiteSummary = portfolioJson.optJSONObject("kiteSummary")
    val kitePortfolio = portfolioJson.optJSONObject("kitePortfolio")
    val kiteLive = portfolioJson.optJSONObject("kiteLive")
    val kiteSessionExpired = kiteLive?.optBoolean("sessionExpired", false) == true
    val kiteErrorMsg = kiteLive?.optString("error").orEmpty()
    val hasDedupedAll = portfolioJson.has("allHoldings") && (portfolioJson.optJSONArray("allHoldings")?.length() ?: 0) >= 0
    val liveEqHoldings = if (hasDedupedAll) emptyList() else {
        extractJsonObjectList(kitePortfolio?.opt("stocks"))
            .ifEmpty { extractJsonObjectList(kiteLive?.opt("holdings")) }
    }
    val liveMfHoldings = if (hasDedupedAll) emptyList() else {
        extractJsonObjectList(kitePortfolio?.opt("mutualFunds"))
            .ifEmpty { extractJsonObjectList(kiteLive?.opt("mfHoldings") ?: kiteLive?.opt("mf_holdings")) }
    }
    val rawAllArr = portfolioJson.optJSONArray("allHoldings")
        ?: portfolioJson.optJSONArray("holdings")
        ?: portfolioJson.optJSONArray("topHoldings")
        ?: JSONArray()
    val rawHoldings = (0 until rawAllArr.length()).mapNotNull { rawAllArr.optJSONObject(it) }
    val holdings = remember(rawHoldings, portfolioFilter) {
        rawHoldings.filter { h ->
            val aType = h.optString("assetType", h.optString("asset_type")).uppercase()
            val sym = h.optString("symbol").uppercase()
            val isMf = aType == "MF" || sym.startsWith("INF") || h.optString("assetLabel") == "Mutual Fund"
            val isEtf = aType == "ETF" || h.optString("assetLabel").contains("ETF", true)
            val pnl = h.optDouble("pnl", 0.0)
            when (portfolioFilter) {
                "eq" -> !isMf && !isEtf
                "mf" -> isMf
                "etf" -> isEtf
                "profit" -> h.optBoolean("hasLivePrice", false) && pnl >= 0.0
                "loss" -> h.optBoolean("hasLivePrice", false) && pnl < 0.0
                else -> true
            }
        }
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onSyncFromKite,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        ) {
            item {
                val sapphireTint = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) {
                    Color(0xFF60A5FA)
                } else {
                    Color(0xFF3B82F6)
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = sapphireTint.copy(alpha = 0.11f)),
                    border = BorderStroke(1.dp, sapphireTint.copy(alpha = 0.28f)),
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            IconBadge(Icons.Rounded.AccountBalanceWallet, sapphireTint)
                            Column {
                                Text(
                                    text = if (kiteConnected) "Zerodha Kite (Read-Only)" else "Link Zerodha Kite",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = if (kiteConnected) "Read-only live sync • Duplicate funds merged" else "Optional read-only sync • No trading allowed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        if (kiteSessionExpired) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.red.copy(alpha = 0.14f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = kiteErrorMsg.ifBlank { "Zerodha Kite session expired. Please reconnect or sign out and link again." },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.red,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                        }

                        if (kiteConnected && kiteSummary != null) {
                            val tot = kiteSummary.optJSONObject("total") ?: JSONObject()
                            val pnlVal = tot.optDouble("pnl", 0.0)
                            val pnlColor = if (pnlVal >= 0.0) colors.green else colors.red
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text("Current Value", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(formatInr(tot.optDouble("current", 0.0)), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("P&L", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        "${if (pnlVal >= 0) "+" else ""}${formatInr(pnlVal)} (%.2f%%)".format(tot.optDouble("returnPct", 0.0)),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = pnlColor,
                                    )
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = if (kiteSessionExpired) ({ onConnectKite(ArthaSutraApi.kiteConnectUrl(userId)) }) else onSyncFromKite,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (kiteSessionExpired) "Reconnect Kite" else "Sync Kite")
                                }
                                OutlinedButton(
                                    onClick = onDisconnectKite,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text("Sign Out Kite", color = colors.red)
                                }
                            }
                        } else if (kiteConnected) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = if (kiteSessionExpired) ({ onConnectKite(ArthaSutraApi.kiteConnectUrl(userId)) }) else onSyncFromKite,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) {
                                    Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (kiteSessionExpired) "Reconnect Kite" else "Sync Kite")
                                }
                                OutlinedButton(
                                    onClick = onDisconnectKite,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.height(48.dp),
                                ) {
                                    Text("Sign Out Kite", color = colors.red)
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onConnectKite(ArthaSutraApi.kiteConnectUrl(userId)) },
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) { Text("Connect Kite") }
                                OutlinedButton(
                                    onClick = onSyncFromKite,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.weight(1f).height(48.dp),
                                ) { Text("Refresh") }
                            }
                        }
                    }
                }
            }

            // Manual Holdings Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("My Holdings (${holdings.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        if (summary.length() > 0 && holdings.isNotEmpty()) {
                            val pnlVal = summary.optDouble("totalPnl", 0.0)
                            Text(
                                "Invested ${formatInr(summary.optDouble("totalInvested", 0.0), 0)} • P&L ${if (pnlVal >= 0) "+" else ""}${formatInr(pnlVal, 0)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (pnlVal >= 0) colors.green else colors.red,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                    Button(onClick = { showAdd = true }, shape = RoundedCornerShape(16.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.padding(horizontal = 2.dp))
                        Text("Add")
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        "all" to "All",
                        "eq" to "Stocks",
                        "mf" to "Mutual Funds",
                        "etf" to "ETFs",
                        "profit" to "Profit",
                        "loss" to "Loss",
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = portfolioFilter == key,
                            onClick = { portfolioFilter = key },
                            label = { Text(label) },
                        )
                    }
                }
            }

            if (holdings.isEmpty()) {
                item {
                    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                        Text(
                            "No manual holdings yet. Tap Add or link Zerodha Kite above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(18.dp),
                        )
                    }
                }
            } else {
                items(holdings, key = { "m_" + it.optString("symbol") + "_" + it.optString("exchange", "NSE") }) { h ->
                    val sym = h.optString("symbol")
                    val exch = h.optString("exchange", "NSE")
                    val assetType = h.optString("assetType", h.optString("asset_type", "EQ"))
                    val isMf = assetType.equals("MF", ignoreCase = true) || sym.uppercase().startsWith("INF") || cleanAssetTypeLabel(h) == "Mutual Fund"
                    val displayName = h.optString("displayName").ifBlank { cleanItemDisplayName(h) }
                    val typeLabel = h.optString("assetLabel").ifBlank { cleanAssetTypeLabel(h) }
                    val qty = h.optDouble("quantity", 0.0)
                    val avgPrice = h.optDouble("avgPrice", h.optDouble("avg_price", 0.0))
                    val curPrice = h.optDouble("nav", h.optDouble("price", Double.NaN))
                    val hasLivePrice = !curPrice.isNaN() && curPrice > 0.0
                    val invested = h.optDouble("invested", qty * avgPrice)
                    val curVal = if (hasLivePrice) h.optDouble("currentValue", qty * curPrice) else invested
                    val pnl = if (hasLivePrice && !h.isNull("pnl")) h.optDouble("pnl", curVal - invested) else (curVal - invested)
                    val pnlPct = if (hasLivePrice) h.optDouble("pnlPct", if (invested > 0) (pnl / invested) * 100.0 else 0.0) else Double.NaN
                    val isUp = pnl >= 0.0
                    val trendColor = if (!hasLivePrice) colors.slate else if (isUp) colors.green else colors.red
                    val closes = h.optJSONArray("recentCloses").toDoubleList()
                    val prevClose = h.optDouble("prevClose", Double.NaN).takeIf { !it.isNaN() }
                    val dayChgVal = h.optDouble("change", Double.NaN).takeIf { !it.isNaN() }
                    val dayChgPct = h.optDouble("changePct", Double.NaN).takeIf { !it.isNaN() }
                    val isDayUp = (dayChgPct ?: dayChgVal ?: 0.0) >= 0.0
                    val dayColor = if (isDayUp) colors.green else colors.red
                    val dayOpen = h.optDouble("dayOpen", Double.NaN).takeIf { !it.isNaN() }
                    val dayHigh = h.optDouble("dayHigh", Double.NaN).takeIf { !it.isNaN() }
                    val dayLow = h.optDouble("dayLow", Double.NaN).takeIf { !it.isNaN() }
                    val low52 = h.optDouble("low52w", Double.NaN).takeIf { !it.isNaN() }
                    val high52 = h.optDouble("high52w", Double.NaN).takeIf { !it.isNaN() }
                    val folioCount = h.optInt("folioCount", 1)
                    val fundHouse = h.optString("fundHouse").trim()
                    val navDate = h.optString("navDate").trim()
                    val schemeCode = h.optString("schemeCode").trim()
                    val targetUrl = if (isMf) {
                        h.optString("openInCoin").ifBlank { "https://coin.zerodha.com/dashboard/mf/discover" }
                    } else {
                        h.optString("openInKite").ifBlank { "https://kite.zerodha.com/chart/ext/tvc/$exch/$sym" }
                    }
                    val googleFinanceUrl = h.optString("googleFinanceUrl").ifBlank {
                        if (!isMf && sym.isNotBlank()) "https://www.google.com/finance/quote/$sym:${if (exch.equals("BSE", true)) "BOM" else "NSE"}" else ""
                    }
                    val cardKey = "m_${sym}_$exch"
                    val isExpanded = expandedKey == cardKey
                    val holdingTint = if (!hasLivePrice) colors.slate else if (isUp) colors.green else colors.red

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedKey = if (isExpanded) null else cardKey },
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = holdingTint.copy(alpha = 0.06f)),
                        border = BorderStroke(1.dp, holdingTint.copy(alpha = 0.20f)),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        displayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = if (isExpanded) 3 else 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            "$typeLabel • ${"%.2f".format(qty).trimEnd('0').trimEnd('.')} units",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false),
                                        )
                                        if (folioCount > 1) {
                                            StatusPill("$folioCount folios", colors.blue)
                                        }
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(formatInr(curVal, 0), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(2.dp))
                                        if (hasLivePrice && !pnlPct.isNaN()) {
                                            StatusPill("${if (isUp) "+" else ""}%.2f%%".format(pnlPct), trendColor)
                                        } else {
                                            StatusPill(if (isMf) "NAV pending" else "Price pending", colors.slate)
                                        }
                                    }
                                    Icon(
                                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isExpanded) "Collapse" else "Expand overview",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            AnimatedVisibility(visible = isExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    HorizontalDivider()
                                    Text(
                                        if (isMf) "30-Day NAV Trend" else "1-Month Price Trend",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    SparklineChart(
                                        points = closes,
                                        lineColor = if (isMf && dayChgPct == null) colors.blue else trendColor,
                                        referenceValue = avgPrice.takeIf { it > 0 } ?: prevClose,
                                    )

                                    if (!isMf && (dayChgVal != null || prevClose != null || dayOpen != null || dayHigh != null || dayLow != null)) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                            modifier = Modifier.fillMaxWidth(),
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    "Today's Performance",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                    MetricCell(
                                                        "Today's Move",
                                                        when {
                                                            dayChgVal != null && dayChgPct != null -> "${if (isDayUp) "+" else ""}${formatInr(dayChgVal)} (${if (isDayUp) "+" else ""}%.2f%%)".format(dayChgPct)
                                                            dayChgPct != null -> "${if (isDayUp) "+" else ""}%.2f%%".format(dayChgPct)
                                                            else -> "—"
                                                        },
                                                        valueColor = dayColor,
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                    MetricCell("Prev Close", prevClose?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                }
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                                    MetricCell("Open", dayOpen?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                    MetricCell("Day High / Low", "${dayHigh?.let { formatInr(it, 0) } ?: "—"} / ${dayLow?.let { formatInr(it, 0) } ?: "—"}", modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }

                                    if (hasLivePrice && low52 != null && high52 != null && high52 > low52) {
                                        RangePositionBar(
                                            current = curPrice,
                                            low = low52,
                                            high = high52,
                                            lowLabel = "52W Low ${formatInr(low52, 0)}",
                                            highLabel = "52W High ${formatInr(high52, 0)}",
                                            color = trendColor,
                                        )
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        MetricCell(if (isMf) "Avg. NAV" else "Avg. Buy", formatInr(avgPrice), modifier = Modifier.weight(1f))
                                        MetricCell(if (isMf) "Latest NAV" else "Current Price", if (hasLivePrice) formatInr(curPrice) else "—", modifier = Modifier.weight(1f))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        MetricCell("Invested", formatInr(invested, 0), modifier = Modifier.weight(1f))
                                        MetricCell(
                                            "Total P&L",
                                            if (hasLivePrice) "${if (isUp) "+" else ""}${formatInr(pnl, 0)}" else "—",
                                            valueColor = trendColor,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                    if (isMf && (fundHouse.isNotBlank() || schemeCode.isNotBlank() || navDate.isNotBlank() || dayChgPct != null)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            MetricCell("Fund House", fundHouse.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                            MetricCell("Scheme Code", schemeCode.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                            MetricCell(
                                                "Latest Change",
                                                if (dayChgVal != null && dayChgPct != null) "${if (isDayUp) "+" else ""}${formatInr(dayChgVal)} (${if (isDayUp) "+" else ""}%.2f%%)".format(dayChgPct) else "—",
                                                valueColor = if (dayChgPct != null) dayColor else MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.weight(1f),
                                            )
                                            MetricCell("NAV Date", navDate.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        if (googleFinanceUrl.isNotBlank()) {
                                            TextButton(onClick = { onOpenUrl(googleFinanceUrl) }) {
                                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.padding(horizontal = 3.dp))
                                                Text("Google Finance")
                                            }
                                            Spacer(Modifier.padding(horizontal = 2.dp))
                                        }
                                        OutlinedButton(
                                            onClick = { onOpenUrl(targetUrl) },
                                            shape = RoundedCornerShape(14.dp),
                                        ) {
                                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.padding(horizontal = 3.dp))
                                            Text(if (isMf) "Open Coin" else "Open in Kite")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Kite Equity Holdings (ALL entries)
            if (liveEqHoldings.isNotEmpty()) {
                item {
                    Text(
                        "Kite Stocks (${liveEqHoldings.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                itemsIndexed(liveEqHoldings, key = { idx, eq -> "ke_${idx}_${eq.optString("symbol", eq.optString("tradingsymbol"))}" }) { idx, eq ->
                    val sym = eq.optString("symbol", eq.optString("tradingsymbol"))
                    val exch = eq.optString("exchange", "NSE")
                    val qty = eq.optDouble("quantity", 0.0) + eq.optDouble("t1_quantity", 0.0)
                    val avg = eq.optDouble("avgPrice", eq.optDouble("average_price", 0.0))
                    val ltp = eq.optDouble("currentPrice", eq.optDouble("last_price", 0.0))
                    val hasLive = if (eq.has("hasLivePrice")) eq.optBoolean("hasLivePrice", false) else ltp > 0.0
                    val invVal = eq.optDouble("invested", qty * avg)
                    val curVal = if (hasLive) eq.optDouble("currentValue", qty * ltp) else invVal
                    val pnl = if (hasLive && !eq.isNull("pnl")) eq.optDouble("pnl", curVal - invVal) else (curVal - invVal)
                    val pct = if (hasLive && !eq.isNull("pnlPct")) eq.optDouble("pnlPct", if (invVal > 0) (pnl / invVal) * 100.0 else 0.0) else if (hasLive && invVal > 0) (pnl / invVal) * 100.0 else Double.NaN
                    val isUp = pnl >= 0.0
                    val trendColor = if (!hasLive) colors.slate else if (isUp) colors.green else colors.red
                    val openUrl = eq.optString("openUrl").ifBlank { "https://kite.zerodha.com/chart/ext/tvc/$exch/$sym" }
                    val cardKey = "ke_${idx}_$sym"
                    val isExpanded = expandedKey == cardKey

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedKey = if (isExpanded) null else cardKey },
                        shape = RoundedCornerShape(22.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(eq.optString("displayName").ifBlank { cleanItemDisplayName(eq) }, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${eq.optString("assetLabel").ifBlank { exch }} • ${"%.0f".format(qty)} shares", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(formatInr(curVal, 0), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (hasLive && !pct.isNaN()) {
                                        StatusPill("${if (isUp) "+" else ""}%.2f%%".format(pct), trendColor)
                                    } else {
                                        StatusPill(eq.optString("statusLabel").ifBlank { "Price pending" }, colors.slate)
                                    }
                                }
                            }
                            AnimatedVisibility(visible = isExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    HorizontalDivider()
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        MetricCell("Avg. Buy", formatInr(avg), modifier = Modifier.weight(1f))
                                        MetricCell("Live Price", if (hasLive) formatInr(ltp) else "—", modifier = Modifier.weight(1f))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        MetricCell("Invested", formatInr(invVal, 0), modifier = Modifier.weight(1f))
                                        MetricCell("P&L", if (hasLive) "${if (isUp) "+" else ""}${formatInr(pnl, 0)}" else "—", valueColor = trendColor, modifier = Modifier.weight(1f))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        TextButton(onClick = { onOpenUrl(openUrl) }) {
                                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.padding(horizontal = 3.dp))
                                            Text("Open in Kite")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Live Kite Mutual Fund Holdings (ALL entries)
            if (liveMfHoldings.isNotEmpty()) {
                item {
                    Text(
                        "Kite Mutual Funds (${liveMfHoldings.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
                itemsIndexed(liveMfHoldings, key = { idx, mf -> "km_${idx}_${mf.optString("folio", "")}_${mf.optString("symbol", mf.optString("tradingsymbol", mf.optString("fund")))}" }) { idx, mf ->
                    val name = mf.optString("displayName").ifBlank { cleanItemDisplayName(mf) }
                    val qty = mf.optDouble("quantity", 0.0)
                    val avg = mf.optDouble("avgPrice", mf.optDouble("average_price", 0.0))
                    val nav = mf.optDouble("nav", mf.optDouble("currentPrice", mf.optDouble("last_price", 0.0)))
                    val hasLive = if (mf.has("hasLivePrice")) mf.optBoolean("hasLivePrice", false) else nav > 0.0
                    val invVal = mf.optDouble("invested", qty * avg)
                    val curVal = if (hasLive) mf.optDouble("currentValue", qty * nav) else invVal
                    val pnl = if (hasLive && !mf.isNull("pnl")) mf.optDouble("pnl", curVal - invVal) else (curVal - invVal)
                    val pct = if (hasLive && !mf.isNull("pnlPct")) mf.optDouble("pnlPct", if (invVal > 0) (pnl / invVal) * 100.0 else 0.0) else if (hasLive && invVal > 0) (pnl / invVal) * 100.0 else Double.NaN
                    val isUp = pnl >= 0.0
                    val trendColor = if (!hasLive) colors.slate else if (isUp) colors.green else colors.red
                    val openUrl = mf.optString("openUrl").ifBlank { "https://coin.zerodha.com/dashboard/mf/discover" }
                    val cardKey = "km_${idx}_${mf.optString("folio")}_$name"
                    val isExpanded = expandedKey == cardKey

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedKey = if (isExpanded) null else cardKey },
                        shape = RoundedCornerShape(22.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = if (isExpanded) 3 else 1, overflow = TextOverflow.Ellipsis)
                                    Text("${mf.optString("assetLabel").ifBlank { "Mutual Fund" }} • ${"%.2f".format(qty)} units", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(formatInr(curVal, 0), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    if (hasLive && !pct.isNaN()) {
                                        StatusPill("${if (isUp) "+" else ""}%.2f%%".format(pct), trendColor)
                                    } else {
                                        StatusPill(mf.optString("statusLabel").ifBlank { "NAV pending" }, colors.slate)
                                    }
                                }
                            }
                            AnimatedVisibility(visible = isExpanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    HorizontalDivider()
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        MetricCell("Avg. NAV", formatInr(avg), modifier = Modifier.weight(1f))
                                        MetricCell("Current NAV", if (hasLive) formatInr(nav) else "—", modifier = Modifier.weight(1f))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                        MetricCell("Invested", formatInr(invVal, 0), modifier = Modifier.weight(1f))
                                        MetricCell("P&L", if (hasLive) "${if (isUp) "+" else ""}${formatInr(pnl, 0)}" else "—", valueColor = trendColor, modifier = Modifier.weight(1f))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                        TextButton(onClick = { onOpenUrl(openUrl) }) {
                                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.padding(horizontal = 3.dp))
                                            Text("Open in Coin")
                                        }
                                    }
                                }
                            }
                        }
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
            shape = RoundedCornerShape(28.dp),
            title = { Text("Add Holding", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = sym, onValueChange = { sym = it.uppercase() }, label = { Text("Symbol (e.g. TCS)") }, singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Quantity (0 to remove)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(14.dp))
                    OutlinedTextField(value = avg, onValueChange = { avg = it }, label = { Text("Average Price") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, shape = RoundedCornerShape(14.dp))
                    Text("Exchange", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("NSE", "BSE").forEach { option ->
                            FilterChip(
                                selected = exch == option,
                                onClick = { exch = option },
                                label = { Text(option) },
                            )
                        }
                    }
                    Text("Type", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("EQ" to "Stock", "ETF" to "ETF", "MF" to "Mutual Fund").forEach { (code, label) ->
                            FilterChip(
                                selected = asset == code,
                                onClick = { asset = code },
                                label = { Text(label) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAddHolding(sym, qty.toDoubleOrNull() ?: 0.0, avg.toDoubleOrNull() ?: 0.0, exch, asset)
                        showAdd = false
                    },
                    enabled = sym.isNotBlank() && qty.toDoubleOrNull() != null && avg.toDoubleOrNull() != null,
                ) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } },
        )
    }
}
