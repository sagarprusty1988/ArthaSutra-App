package com.arthasutra.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject

/**
 * Paper-trading simulation modal using dummy money (₹10,00,000 starting cash).
 * Strictly isolated from Zerodha Kite — zero real orders ever placed.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SimulationSheet(
    simulationJson: JSONObject,
    onDismiss: () -> Unit,
    onTrade: (symbol: String, side: String, qty: Double, price: Double, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit,
    onReset: (onDone: (ok: Boolean, msg: String) -> Unit) -> Unit,
) {
    val colors = semanticColors()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var symbol by remember { mutableStateOf("NIFTYBEES") }
    var side by remember { mutableStateOf("buy") }
    var qtyText by remember { mutableStateOf("10") }
    var priceText by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }
    var feedbackMsg by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    val cash = simulationJson.optDouble("cash", 1_000_000.0)
    val totalVal = simulationJson.optDouble("totalCurrentValue", cash)
    val totalPnl = simulationJson.optDouble("totalPnl", 0.0)
    val realized = simulationJson.optDouble("realizedPnl", 0.0)
    val positionsArr = simulationJson.optJSONArray("positions") ?: JSONArray()
    val tradesArr = simulationJson.optJSONArray("trades") ?: JSONArray()
    val pnlColor = if (totalPnl >= 0.0) colors.green else colors.red

    ModalBottomSheet(onDismissRequest = { if (!isBusy) onDismiss() }, sheetState = sheetState, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconBadge(Icons.Rounded.SportsEsports, colors.purple)
                    Column {
                        Text("Paper-Trade Simulator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("₹10L dummy money • Live prices • Zero real risk", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricCell("Dummy Cash", formatInr(cash, 0), modifier = Modifier.weight(1f))
                        MetricCell("Total Value", formatInr(totalVal, 0), modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricCell("Total P&L", "${if (totalPnl >= 0) "+" else ""}${formatInr(totalPnl, 0)}", valueColor = pnlColor, modifier = Modifier.weight(1f))
                        MetricCell("Realized P&L", "${if (realized >= 0) "+" else ""}${formatInr(realized, 0)}", valueColor = if (realized >= 0) colors.green else colors.red, modifier = Modifier.weight(1f))
                    }
                }
            }

            if (feedbackMsg.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = (if (isError) colors.red else colors.green).copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        feedbackMsg,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isError) colors.red else colors.green,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            Text("Place Virtual Trade", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = side == "buy", onClick = { side = "buy" }, label = { Text("Buy (Virtual)") })
                FilterChip(selected = side == "sell", onClick = { side = "sell" }, label = { Text("Sell (Virtual)") })
            }
            OutlinedTextField(
                value = symbol,
                onValueChange = { symbol = it.uppercase() },
                label = { Text("NSE Symbol (e.g. INFY, NIFTYBEES)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it },
                    label = { Text("Qty") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Price (blank = live)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                )
            }

            Button(
                onClick = {
                    val qty = qtyText.toDoubleOrNull() ?: 0.0
                    val px = priceText.toDoubleOrNull() ?: 0.0
                    isBusy = true
                    feedbackMsg = ""
                    onTrade(symbol.trim(), side, qty, px) { ok, msg ->
                        isBusy = false
                        isError = !ok
                        feedbackMsg = msg
                    }
                },
                enabled = !isBusy && symbol.isNotBlank() && (qtyText.toDoubleOrNull() ?: 0.0) > 0.0,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp),
            ) {
                if (isBusy) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                }
                Text("Execute Virtual ${side.replaceFirstChar { it.uppercase() }}", fontWeight = FontWeight.SemiBold)
            }

            if (positionsArr.length() > 0) {
                HorizontalDivider()
                Text("Virtual Positions (${positionsArr.length()})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                for (i in 0 until positionsArr.length()) {
                    val p = positionsArr.optJSONObject(i) ?: continue
                    val pSym = p.optString("symbol")
                    val pQty = p.optDouble("quantity", 0.0)
                    val pAvg = p.optDouble("avgPrice", 0.0)
                    val pPnl = p.optDouble("pnl", 0.0)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(pSym, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                            Text("${"%.2f".format(pQty).trimEnd('0').trimEnd('.')} units • Avg ${formatInr(pAvg)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill("${if (pPnl >= 0) "+" else ""}${formatInr(pPnl, 0)}", if (pPnl >= 0) colors.green else colors.red)
                    }
                }
            }

            if (tradesArr.length() > 0) {
                HorizontalDivider()
                Text("Recent Trades (${tradesArr.length()})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                for (i in 0 until minOf(5, tradesArr.length())) {
                    val t = tradesArr.optJSONObject(i) ?: continue
                    val tSide = t.optString("side").uppercase()
                    Text(
                        "$tSide ${t.optDouble("quantity", 0.0).toInt()} ${t.optString("symbol")} @ ${formatInr(t.optDouble("price", 0.0))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(
                    onClick = {
                        isBusy = true
                        onReset { ok, msg ->
                            isBusy = false
                            isError = !ok
                            feedbackMsg = msg
                        }
                    },
                    enabled = !isBusy,
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset to ₹10L", color = colors.red)
                }
                OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(14.dp)) { Text("Close") }
            }
        }
    }
}
