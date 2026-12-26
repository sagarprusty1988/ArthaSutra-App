package com.arthasutra.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arthasutra.app.data.AiApp
import com.arthasutra.app.data.AiConnectorLinks

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiSetupSheet(
    app: AiApp,
    personalConnectorUrl: String,
    fallbackMcpUrl: String,
    connectorPrefix: String,
    isConnected: Boolean = false,
    onDismiss: () -> Unit,
    onCopyLink: (label: String, url: String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenNativeApp: (packageName: String, fallbackUrl: String) -> Unit,
    onRotateLink: () -> Unit,
    onOpenExternalUrl: ((String) -> Unit)? = null,
) {
    val colors = semanticColors()
    val hasPersonal = personalConnectorUrl.isNotBlank()
    val baseUrl = personalConnectorUrl.ifBlank { fallbackMcpUrl }
    val activeUrl = AiConnectorLinks.withSourceTag(baseUrl, app.sourceId)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                AiBrandBadge(app = app, size = 44.dp, showConnectedDot = isConnected)
                Column {
                    Text(
                        if (isConnected) "Reconfigure ${app.displayName}" else "Connect ${app.displayName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        if (isConnected) "Connected • Update or reset your link anytime"
                        else if (hasPersonal) "Personal link ready • Live tracking enabled"
                        else "Uses standard Google sign-in link",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (hasPersonal || isConnected) colors.green else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Friendly status pill
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (hasPersonal) colors.green else colors.blue,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = if (hasPersonal) {
                            "Opens right inside ArthaSutra using your Chrome sign-in. Once ${app.displayName} connects, its status turns green automatically."
                        } else if (connectorPrefix.isNotBlank()) {
                            "A personal link ($connectorPrefix) exists from another device. Tap Reset Link below for a fresh copy here."
                        } else {
                            "Tap Create Link for a personal no-login link, or continue with standard Google sign-in."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Simple 1-2-3 steps tailored per platform (Dec 2026 official flows)
            val steps = when (app) {
                AiApp.CLAUDE -> listOf(
                    "1. Tap \"Add to Claude\" — Name & link fill automatically.",
                    if (hasPersonal) "2. Keep authentication as \"No auth\" and tap Add." else "2. Tap Add → Connect → Sign in with Google.",
                    "3. Done! Status updates to Connected here on first message.",
                )
                AiApp.GEMINI -> listOf(
                    "1. Tap \"Copy & Open Gemini\" (opens inside app).",
                    "2. Tap \"+ Custom\", paste the link, and tap Next.",
                    "3. Leave Client ID/Secret blank. Once used, status turns Connected.",
                )
                AiApp.CHATGPT -> listOf(
                    "1. Tap \"Copy & Open ChatGPT\" (opens inside app).",
                    "2. Tap \"+\" → \"Add custom MCP server\" and paste the link.",
                    if (hasPersonal) "3. Select \"No authentication\" → Create as a plugin." else "3. Select \"OAuth\" → Create as a plugin → Sign in.",
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                steps.forEach { step ->
                    Text(
                        step,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            if (app == AiApp.GEMINI) {
                Text(
                    "Note: Sign into your Google account once if prompted. Google sets up custom apps on the web first, then syncs to mobile.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(2.dp))

            // Primary CTA (opens inside integrated Chrome Custom Tab!)
            if (!hasPersonal) {
                Button(
                    onClick = onRotateLink,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.padding(horizontal = 4.dp))
                    Text("Generate My Unique Token & Link", fontWeight = FontWeight.SemiBold)
                }
            } else if (app == AiApp.CLAUDE) {
                Button(
                    onClick = {
                        onCopyLink("Claude personal link", activeUrl)
                        onOpenUrl(AiConnectorLinks.claudePrefilledUrl(activeUrl))
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.padding(horizontal = 4.dp))
                    Text("Add to Claude (Token Pre-filled)", fontWeight = FontWeight.SemiBold)
                }
            } else {
                Button(
                    onClick = {
                        onCopyLink("${app.displayName} personal link", activeUrl)
                        onOpenUrl(app.setupUrl)
                    },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.padding(horizontal = 4.dp))
                    Text("Copy Link & Open ${app.displayName}", fontWeight = FontWeight.SemiBold)
                }
            }

            if (hasPersonal) {
                val bearerToken = personalConnectorUrl.substringAfterLast("/").substringBefore("?")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { onCopyLink("${app.displayName} link", activeUrl) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(46.dp),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.padding(horizontal = 3.dp))
                        Text("Copy Link")
                    }
                    OutlinedButton(
                        onClick = { onCopyLink("Bearer token", bearerToken) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f).height(46.dp),
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.padding(horizontal = 3.dp))
                        Text("Copy Token")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = { onOpenNativeApp(app.packageName, app.playStoreUrl) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(46.dp),
                ) {
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Text("Open App")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                if (app.fallbackSetupUrl.isNotBlank()) {
                    TextButton(
                        onClick = {
                            onCopyLink("Gemini link", activeUrl)
                            onOpenUrl(app.fallbackSetupUrl)
                        },
                    ) {
                        Text("Try Connected Apps")
                    }
                }
                if (onOpenExternalUrl != null) {
                    val target = if (app == AiApp.CLAUDE) AiConnectorLinks.claudePrefilledUrl(activeUrl) else app.setupUrl
                    TextButton(
                        onClick = {
                            onCopyLink("${app.displayName} link", activeUrl)
                            onOpenExternalUrl(target)
                        },
                    ) {
                        Text("Open in Browser")
                    }
                }
            }

            HorizontalDivider()
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Need a fresh private link?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(onClick = onRotateLink) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.padding(horizontal = 2.dp))
                    Text(if (hasPersonal) "Reset Link" else "Create Link")
                }
            }
        }
    }
}
