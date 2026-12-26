package com.arthasutra.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

data class SimOrderRequest(
    val symbol: String,
    val displayName: String,
    val exchange: String,
    val assetType: String,
    val orderMode: String, // intraday | delivery | lumpsum
    val side: String,      // buy | sell
    val quantity: Double,
    val amount: Double,
    val price: Double,
    val schemeCode: String = "",
    val fundHouse: String = "",
)

/**
 * Clean Broker-Style Paper-Trading Playground:
 * - User-editable dummy capital (no hardcoded ₹10L lock)
 * - Live search across Stocks, ETFs & Mutual Funds
 * - Intraday & Delivery for stocks; Lumpsum (₹) for MFs & stocks
 * - Expandable position cards with real sparklines, Today's OHLC stats & Google Finance links
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SimulationSheet(
    simulationJson: JSONObject,
    onDismiss: () -> Unit,
    onRefresh: () -> Unit = {},
    onSearchInstruments: suspend (query: String, type: String) -> List<JSONObject> = { _, _ -> emptyList() },
    onSetCapital: (startingCash: Double, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit = { _, cb -> cb(false, "Unavailable") },
    onTrade: (SimOrderRequest, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit,
    onReset: (startingCash: Double?, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit,
    onOpenUrl: (String) -> Unit = {},
) {
    val colors = semanticColors()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    var symbol by remember { mutableStateOf("NIFTYBEES") }
    var displayName by remember { mutableStateOf("NIFTYBEES") }
    var exchange by remember { mutableStateOf("NSE") }
    var assetType by remember { mutableStateOf("ETF") }
    var schemeCode by remember { mutableStateOf("") }
    var fundHouse by remember { mutableStateOf("") }
    var selectedGfUrl by remember { mutableStateOf("https://www.google.com/finance/quote/NIFTYBEES:NSE") }

    var orderMode by remember { mutableStateOf("delivery") } // intraday | delivery | lumpsum
    var side by remember { mutableStateOf("buy") }
    var qtyText by remember { mutableStateOf("10") }
    var amountText by remember { mutableStateOf("5000") }
    var priceText by remember { mutableStateOf("") }

    var isBusy by remember { mutableStateOf(false) }
    var feedbackMsg by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var expandedKey by remember { mutableStateOf<String?>(null) }
    var showEditCapital by remember { mutableStateOf(false) }

    val startingCash = simulationJson.optDouble("startingCash", 1_000_000.0)
    val cash = simulationJson.optDouble("cash", startingCash)
    val invested = simulationJson.optDouble("totalInvested", 0.0)
    val totalVal = simulationJson.optDouble("totalCurrentValue", cash)
    val totalPnl = simulationJson.optDouble("totalPnl", 0.0)
    val totalRetPct = simulationJson.optDouble("totalReturnPct", 0.0)
    val realized = simulationJson.optDouble("realizedPnl", 0.0)
    val positionsArr = simulationJson.optJSONArray("positions") ?: JSONArray()
    val tradesArr = simulationJson.optJSONArray("trades") ?: JSONArray()
    val pnlColor = if (totalPnl >= 0.0) colors.green else colors.red

    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            searchResults = emptyList()
            isSearching = false
            return@LaunchedEffect
        }
        isSearching = true
        delay(300)
        searchResults = runCatching { onSearchInstruments(q, "all") }.getOrDefault(emptyList())
        isSearching = false
    }

    ModalBottomSheet(onDismissRequest = { if (!isBusy) onDismiss() }, sheetState = sheetState, shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp).padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Header
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    IconBadge(Icons.Rounded.SportsEsports, colors.purple)
                    Column {
                        Text("Playground Simulator", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Live prices • Dummy money • Zero risk", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh live prices")
                }
            }

            // Portfolio Summary + Editable Capital
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("Starting Capital", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(formatInr(startingCash, 0), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { showEditCapital = true }) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Edit Capital")
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricCell("Available Cash", formatInr(cash, 0), modifier = Modifier.weight(1f))
                        MetricCell("Invested", formatInr(invested, 0), modifier = Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        MetricCell("Total Value", formatInr(totalVal, 0), modifier = Modifier.weight(1f))
                        MetricCell(
                            "Total P&L",
                            "${if (totalPnl >= 0) "+" else ""}${formatInr(totalPnl, 0)} (${if (totalRetPct >= 0) "+" else ""}%.2f%%)".format(totalRetPct),
                            valueColor = pnlColor,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (realized != 0.0) {
                        MetricCell(
                            "Realized P&L",
                            "${if (realized >= 0) "+" else ""}${formatInr(realized, 0)}",
                            valueColor = if (realized >= 0) colors.green else colors.red,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }

            if (feedbackMsg.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = (if (isError) colors.red else colors.green).copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(feedbackMsg, style = MaterialTheme.typography.bodySmall, color = if (isError) colors.red else colors.green, modifier = Modifier.padding(12.dp))
                }
            }

            // Search Stocks, ETFs, or Mutual Funds
            Text("Search Stock, ETF or Mutual Fund", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search HDFC, TCS, Nifty, Flexi Cap…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (isSearching) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    else if (searchQuery.isNotBlank()) IconButton(onClick = { searchQuery = ""; searchResults = emptyList() }) { Icon(Icons.Rounded.Close, contentDescription = "Clear") }
                },
                singleLine = true,
                maxLines = 1,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            AnimatedVisibility(visible = searchResults.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                ) {
                    Column(modifier = Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState()).padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        searchResults.take(8).forEach { r ->
                            val rSym = r.optString("symbol")
                            val rName = r.optString("name", rSym).ifBlank { rSym }
                            val rExch = r.optString("exchange", "NSE")
                            val rType = r.optString("assetType", if (rExch.equals("AMFI", true)) "MF" else "EQ").uppercase()
                            val rIsMf = rType == "MF" || rExch.equals("AMFI", true)
                            val rScheme = r.optString("schemeCode")
                            val rHouse = r.optString("fundHouse")
                            val rNav = r.optDouble("nav", Double.NaN).takeIf { !it.isNaN() && it > 0.0 }
                            val rGf = r.optString("googleFinanceUrl").ifBlank {
                                if (!rIsMf && rSym.isNotBlank()) "https://www.google.com/finance/quote/$rSym:${if (rExch.equals("BSE", true)) "BOM" else "NSE"}" else ""
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        symbol = if (rIsMf && rSym.isBlank()) rScheme else rSym
                                        displayName = rName
                                        exchange = if (rIsMf) "AMFI" else if (rExch in listOf("NSE", "BSE")) rExch else "NSE"
                                        assetType = if (rIsMf) "MF" else if (rType == "ETF" || rName.contains("ETF", true)) "ETF" else "EQ"
                                        schemeCode = rScheme
                                        fundHouse = rHouse
                                        selectedGfUrl = rGf
                                        orderMode = if (rIsMf) "lumpsum" else "delivery"
                                        priceText = if (rNav != null) "%.2f".format(rNav) else ""
                                        searchQuery = ""
                                        searchResults = emptyList()
                                    }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(rName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        if (rIsMf) "Mutual Fund • #${rScheme.ifBlank { rSym }}" + (if (rNav != null) " • NAV ${formatInr(rNav)}" else "")
                                        else "$rExch • $rSym",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                StatusPill(if (rIsMf) "MF" else rExch, if (rIsMf) colors.orange else colors.blue)
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }

            // Selected Instrument Trade Ticket
            Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(displayName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                if (assetType == "MF") "Mutual Fund • Lumpsum" + (if (schemeCode.isNotBlank()) " • #$schemeCode" else "")
                                else "$exchange • $symbol • $assetType",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (selectedGfUrl.isNotBlank()) {
                            IconButton(onClick = { onOpenUrl(selectedGfUrl) }) {
                                Icon(Icons.Rounded.OpenInNew, contentDescription = "Open Google Finance")
                            }
                        }
                    }

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = side == "buy", onClick = { side = "buy" }, label = { Text("Buy") })
                        FilterChip(selected = side == "sell", onClick = { side = "sell" }, label = { Text("Sell") })
                        if (assetType == "MF") {
                            FilterChip(selected = true, onClick = { orderMode = "lumpsum" }, label = { Text("Lumpsum (₹)") })
                        } else {
                            FilterChip(selected = orderMode == "intraday", onClick = { orderMode = "intraday" }, label = { Text("Intraday") })
                            FilterChip(selected = orderMode == "delivery", onClick = { orderMode = "delivery" }, label = { Text("Delivery") })
                            FilterChip(selected = orderMode == "lumpsum", onClick = { orderMode = "lumpsum" }, label = { Text("Lumpsum (₹)") })
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (orderMode == "lumpsum" && side == "buy") {
                            OutlinedTextField(
                                value = amountText,
                                onValueChange = { amountText = it },
                                label = { Text("Amount (₹)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                            )
                        } else {
                            OutlinedTextField(
                                value = qtyText,
                                onValueChange = { qtyText = it },
                                label = { Text(if (assetType == "MF") "Units" else "Qty") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                            )
                        }
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            label = { Text(if (assetType == "MF") "NAV (blank=live)" else "Price (blank=live)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(14.dp),
                        )
                    }

                    Button(
                        onClick = {
                            val isLumpsumBuy = orderMode == "lumpsum" && side == "buy"
                            val req = SimOrderRequest(
                                symbol = symbol,
                                displayName = displayName,
                                exchange = exchange,
                                assetType = assetType,
                                orderMode = orderMode,
                                side = side,
                                quantity = if (isLumpsumBuy) 0.0 else (qtyText.toDoubleOrNull() ?: 0.0),
                                amount = if (isLumpsumBuy) (amountText.toDoubleOrNull() ?: 0.0) else 0.0,
                                price = priceText.toDoubleOrNull() ?: 0.0,
                                schemeCode = schemeCode,
                                fundHouse = fundHouse,
                            )
                            isBusy = true
                            feedbackMsg = ""
                            onTrade(req) { ok, msg ->
                                isBusy = false
                                isError = !ok
                                feedbackMsg = msg
                            }
                        },
                        enabled = !isBusy && symbol.isNotBlank() && (
                            (orderMode == "lumpsum" && side == "buy" && (amountText.toDoubleOrNull() ?: 0.0) > 0.0) ||
                                ((qtyText.toDoubleOrNull() ?: 0.0) > 0.0)
                            ),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                            Spacer(Modifier.width(8.dp))
                        }
                        Text(
                            "Virtual ${side.replaceFirstChar { it.uppercase() }} • ${orderMode.replaceFirstChar { it.uppercase() }}",
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Expandable Open Positions with Real Graphs & Google Finance Info
            if (positionsArr.length() > 0) {
                HorizontalDivider()
                Text("Virtual Positions (${positionsArr.length()}) • Tap for graph", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                for (i in 0 until positionsArr.length()) {
                    val p = positionsArr.optJSONObject(i) ?: continue
                    val pSym = p.optString("symbol")
                    val pMode = p.optString("orderMode", "delivery")
                    val pKey = "${pSym}_$pMode"
                    val isExp = expandedKey == pKey
                    val pType = p.optString("assetType", "EQ").uppercase()
                    val pIsMf = pType == "MF" || pSym.uppercase().startsWith("INF")
                    val pName = p.optString("displayName").ifBlank { pSym }
                    val pQty = p.optDouble("quantity", 0.0)
                    val pAvg = p.optDouble("avgPrice", 0.0)
                    val pCur = p.optDouble("lastPrice", pAvg)
                    val pInv = p.optDouble("invested", pQty * pAvg)
                    val pVal = p.optDouble("currentValue", pQty * pCur)
                    val pPnl = p.optDouble("pnl", pVal - pInv)
                    val pPnlPct = p.optDouble("pnlPct", if (pInv > 0) (pPnl / pInv) * 100.0 else 0.0)
                    val isUp = pPnl >= 0.0
                    val trendColor = if (isUp) colors.green else colors.red

                    val closes = p.optJSONArray("recentCloses").toDoubleList()
                    val prevClose = p.optDouble("prevClose", Double.NaN).takeIf { !it.isNaN() }
                    val dayChgVal = p.optDouble("change", Double.NaN).takeIf { !it.isNaN() }
                    val dayChgPct = p.optDouble("changePct", Double.NaN).takeIf { !it.isNaN() }
                    val isDayUp = (dayChgPct ?: dayChgVal ?: 0.0) >= 0.0
                    val dayOpen = p.optDouble("dayOpen", Double.NaN).takeIf { !it.isNaN() }
                    val dayHigh = p.optDouble("dayHigh", Double.NaN).takeIf { !it.isNaN() }
                    val dayLow = p.optDouble("dayLow", Double.NaN).takeIf { !it.isNaN() }
                    val low52 = p.optDouble("low52w", Double.NaN).takeIf { !it.isNaN() }
                    val high52 = p.optDouble("high52w", Double.NaN).takeIf { !it.isNaN() }
                    val fundHouseP = p.optString("fundHouse")
                    val navDateP = p.optString("navDate")
                    val schemeCodeP = p.optString("schemeCode")
                    val gfUrl = p.optString("googleFinanceUrl").ifBlank {
                        if (!pIsMf && pSym.isNotBlank()) "https://www.google.com/finance/quote/$pSym:${if (p.optString("exchange").equals("BSE", true)) "BOM" else "NSE"}" else ""
                    }
                    val coinUrl = p.optString("openInCoin").ifBlank { "https://coin.zerodha.com/dashboard/mf/discover" }

                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { expandedKey = if (isExp) null else pKey },
                        shape = RoundedCornerShape(20.dp),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(modifier = Modifier.weight(1f).padding(end = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    IconBadge(
                                        when {
                                            pIsMf -> Icons.Rounded.AccountBalanceWallet
                                            isUp -> Icons.Rounded.TrendingUp
                                            else -> Icons.Rounded.TrendingDown
                                        },
                                        trendColor,
                                    )
                                    Column {
                                        Text(pName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = if (isExp) 3 else 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            "${pMode.replaceFirstChar { it.uppercase() }} • ${"%.2f".format(pQty).trimEnd('0').trimEnd('.')} units",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(formatInr(pVal, 0), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        StatusPill("${if (isUp) "+" else ""}%.2f%%".format(pPnlPct), trendColor)
                                    }
                                    Icon(if (isExp) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, contentDescription = null)
                                }
                            }

                            AnimatedVisibility(visible = isExp) {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    HorizontalDivider()
                                    Text(if (pIsMf) "30-Day NAV Trend" else "1-Month Price Trend", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    SparklineChart(points = closes, lineColor = trendColor, referenceValue = pAvg.takeIf { it > 0 } ?: prevClose)

                                    if (!pIsMf && (dayChgVal != null || prevClose != null || dayOpen != null || dayHigh != null || dayLow != null)) {
                                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f), modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text("Today's Performance", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    MetricCell(
                                                        "Today",
                                                        if (dayChgVal != null && dayChgPct != null) "${if (isDayUp) "+" else ""}${formatInr(dayChgVal)} (${if (isDayUp) "+" else ""}%.2f%%)".format(dayChgPct) else "—",
                                                        valueColor = if (isDayUp) colors.green else colors.red,
                                                        modifier = Modifier.weight(1f),
                                                    )
                                                    MetricCell("Prev Close", prevClose?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                }
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                                    MetricCell("Open", dayOpen?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                    MetricCell("High / Low", "${dayHigh?.let { formatInr(it, 0) } ?: "—"} / ${dayLow?.let { formatInr(it, 0) } ?: "—"}", modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }

                                    if (low52 != null && high52 != null && high52 > low52) {
                                        RangePositionBar(current = pCur, low = low52, high = high52, lowLabel = "52W L ${formatInr(low52, 0)}", highLabel = "52W H ${formatInr(high52, 0)}", color = trendColor)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        MetricCell(if (pIsMf) "Avg. NAV" else "Avg. Buy", formatInr(pAvg), modifier = Modifier.weight(1f))
                                        MetricCell(if (pIsMf) "Live NAV" else "Live Price", formatInr(pCur), modifier = Modifier.weight(1f))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        MetricCell("Invested", formatInr(pInv, 0), modifier = Modifier.weight(1f))
                                        MetricCell("P&L", "${if (isUp) "+" else ""}${formatInr(pPnl, 0)}", valueColor = trendColor, modifier = Modifier.weight(1f))
                                    }
                                    if (pIsMf && (fundHouseP.isNotBlank() || navDateP.isNotBlank() || schemeCodeP.isNotBlank())) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            MetricCell("Fund House", fundHouseP.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                            MetricCell("NAV Date", navDateP.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                        }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.End) {
                                        if (gfUrl.isNotBlank()) {
                                            TextButton(onClick = { onOpenUrl(gfUrl) }) {
                                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Google Finance")
                                            }
                                        } else {
                                            TextButton(onClick = { onOpenUrl(coinUrl) }) {
                                                Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                                Text("Open Coin")
                                            }
                                        }
                                        TextButton(
                                            onClick = {
                                                symbol = pSym
                                                displayName = pName
                                                exchange = p.optString("exchange", if (pIsMf) "AMFI" else "NSE")
                                                assetType = pType
                                                schemeCode = schemeCodeP
                                                fundHouse = fundHouseP
                                                orderMode = pMode
                                                side = "sell"
                                                qtyText = "%.2f".format(pQty).trimEnd('0').trimEnd('.')
                                                priceText = "%.2f".format(pCur)
                                                expandedKey = null
                                            },
                                        ) { Text("Sell / Square Off", color = colors.red) }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (tradesArr.length() > 0) {
                HorizontalDivider()
                Text("Recent Trades (${tradesArr.length()})", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                for (i in 0 until minOf(6, tradesArr.length())) {
                    val t = tradesArr.optJSONObject(i) ?: continue
                    val tSide = t.optString("side").uppercase()
                    val tMode = t.optString("orderMode", "delivery").replaceFirstChar { it.uppercase() }
                    val tName = t.optString("displayName").ifBlank { t.optString("symbol") }
                    Text(
                        "$tSide ($tMode) ${"%.2f".format(t.optDouble("quantity", 0.0)).trimEnd('0').trimEnd('.')} $tName @ ${formatInr(t.optDouble("price", 0.0))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(
                    onClick = {
                        isBusy = true
                        onReset(startingCash) { ok, msg ->
                            isBusy = false
                            isError = !ok
                            feedbackMsg = msg
                        }
                    },
                    enabled = !isBusy,
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset Trades", color = colors.red)
                }
                OutlinedButton(onClick = onDismiss, shape = RoundedCornerShape(14.dp)) { Text("Close") }
            }
        }
    }

    if (showEditCapital) {
        var capInput by remember { mutableStateOf(startingCash.toLong().toString()) }
        AlertDialog(
            onDismissRequest = { showEditCapital = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Edit Playground Money", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Choose any virtual starting balance to practice with.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(50000 to "₹50K", 100000 to "₹1L", 500000 to "₹5L", 1000000 to "₹10L", 2500000 to "₹25L").forEach { (amt, lbl) ->
                            FilterChip(selected = capInput == amt.toString(), onClick = { capInput = amt.toString() }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(
                        value = capInput,
                        onValueChange = { capInput = it },
                        label = { Text("Custom Capital (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val valNum = capInput.toDoubleOrNull() ?: 0.0
                        showEditCapital = false
                        isBusy = true
                        onSetCapital(valNum) { ok, msg ->
                            isBusy = false
                            isError = !ok
                            feedbackMsg = msg
                        }
                    },
                    enabled = (capInput.toDoubleOrNull() ?: 0.0) >= 100.0,
                ) { Text("Update") }
            },
            dismissButton = { TextButton(onClick = { showEditCapital = false }) { Text("Cancel") } },
        )
    }
}
