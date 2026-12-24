package com.arthasutra.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arthasutra.app.data.ArthaSutraApi

@Composable
fun McpInfoDialog(
    onDismiss: () -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(30.dp),
            )
        },
        title = {
            Text("What is MCP?", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "Think of MCP like a safe plug that connects ArthaSutra to AI apps such as Claude, Gemini, and ChatGPT.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    "• Checks stock prices, mutual funds & news\n• Reads your watchlist & alerts only after you sign in\n• Asks your permission before saving or sending alerts",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                HorizontalDivider()
                Button(
                    onClick = { onOpenUrl(ArthaSutraApi.MCP_DOCS_URL) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Read Simple MCP Guide")
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
                OutlinedButton(
                    onClick = { onOpenUrl(ArthaSutraApi.APP_DOCS_URL) },
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("ArthaSutra Guide")
                    Spacer(Modifier.padding(horizontal = 3.dp))
                    Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Got it") }
        },
    )
}

@Composable
fun DisclaimerDialog(
    acceptedAt: String = "",
    onDismiss: () -> Unit,
) {
    val colors = semanticColors()
    val friendlyTime = formatFriendlyTimestamp(acceptedAt)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = colors.green,
                modifier = Modifier.size(30.dp),
            )
        },
        title = {
            Text("Important Disclaimer", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    "ArthaSutra is a personal research, tracking, and alert helper built for learning and convenience only.",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    "• NOT a SEBI-registered Investment Adviser or Research Analyst.\n• Does NOT give buy/sell tips or place trades for you.\n• Prices can be delayed — always verify on NSE/BSE or your broker before investing.\n• Investments carry market risk. You remain responsible for your decisions.\n• When you sign up, your profile and disclaimer approval are stored securely on our backend.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (friendlyTime.isNotBlank()) {
                    HorizontalDivider()
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = colors.green,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            "Approved on $friendlyTime",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.green,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}
