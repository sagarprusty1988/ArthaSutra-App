package com.arthasutra.app.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arthasutra.app.data.ResearchSuggestion
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

/**
 * Full-screen swipeable Playground tab (no popup!).
 * Simple tabular layout with instant + (buy) and - (sell) buttons,
 * user-editable virtual capital, Stock/ETF/MF search, categories,
 * background Live Agent Recommendations, expandable live graphs,
 * and 1-tap Ask AI (Gemini / Claude / ChatGPT) integration.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlaygroundTab(
    simulationJson: JSONObject,
    agentSuggestions: List<ResearchSuggestion> = emptyList(),
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit,
    onSearchInstruments: suspend (query: String, type: String) -> List<JSONObject> = { _, _ -> emptyList() },
    onSetCapital: (startingCash: Double, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit = { _, cb -> cb(false, "Unavailable") },
    onTrade: (SimOrderRequest, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit,
    onReset: (startingCash: Double?, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit,
    onCopyPrompt: (label: String, prompt: String) -> Unit = { _, _ -> },
    onOpenUrl: (String) -> Unit = {},
) {
    val colors = semanticColors()
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchDoneFor by remember { mutableStateOf("") }
    var newOrderMode by remember { mutableStateOf("delivery") } // intraday | delivery | lumpsum
    var categoryFilter by remember { mutableStateOf("all") } // all | eq | mf | etf | intraday | delivery
    var showAskAi by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf("") }
    var statusIsError by remember { mutableStateOf(false) }
    var expandedKey by remember { mutableStateOf<String?>(null) }
    var showEditCapital by remember { mutableStateOf(false) }

    val startingCash = simulationJson.optDouble("startingCash", 1_000_000.0)
    val cash = simulationJson.optDouble("cash", startingCash)
    val invested = simulationJson.optDouble("totalInvested", 0.0)
    val totalVal = simulationJson.optDouble("totalCurrentValue", cash)
    val totalPnl = simulationJson.optDouble("totalPnl", 0.0)
    val totalRetPct = simulationJson.optDouble("totalReturnPct", 0.0)
    val positionsArr = simulationJson.optJSONArray("positions") ?: JSONArray()
    val pnlColor = if (totalPnl >= 0.0) colors.green else colors.red
    val allPositions = (0 until positionsArr.length()).mapNotNull { positionsArr.optJSONObject(it) }
    val filteredPositions = remember(allPositions, categoryFilter) {
        allPositions.filter { p ->
            val pType = p.optString("assetType", "EQ").uppercase()
            val pMode = p.optString("orderMode", "delivery").lowercase()
            val pSym = p.optString("symbol").uppercase()
            val pIsMf = pType == "MF" || pSym.startsWith("INF")
            val pIsEtf = pType == "ETF"
            when (categoryFilter) {
                "eq" -> !pIsMf && !pIsEtf
                "mf" -> pIsMf
                "etf" -> pIsEtf
                "intraday" -> pMode == "intraday"
                "delivery" -> pMode == "delivery" || pMode == "lumpsum"
                else -> true
            }
        }
    }
    val askAiPrompt = remember(cash, invested, totalPnl, allPositions) {
        val syms = allPositions.take(8).mapNotNull { it.optString("symbol").takeIf { s -> s.isNotBlank() } }.joinToString(", ")
        "Use my ArthaSutra Playground MCP tool (get_simulation_portfolio) and review my dummy portfolio: " +
            "Cash ${formatInr(cash, 0)}, Invested ${formatInr(invested, 0)}, P&L ${formatInr(totalPnl, 0)}" +
            (if (syms.isNotBlank()) ", holdings: $syms" else "") +
            ". Give concise educational risk & diversification feedback."
    }

    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            searchResults = emptyList()
            isSearching = false
            searchDoneFor = ""
            return@LaunchedEffect
        }
        isSearching = true
        delay(300)
        searchResults = runCatching { onSearchInstruments(q, "all") }.getOrDefault(emptyList())
        searchDoneFor = q
        isSearching = false
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
        ) {
            // 1. Clean Summary Strip with Editable Capital
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                IconBadge(Icons.Rounded.SportsEsports, colors.purple)
                                Column {
                                    Text("Playground (Dummy ₹)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("Capital: ${formatInr(startingCash, 0)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                TextButton(onClick = { showEditCapital = true }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Edit")
                                }
                                IconButton(onClick = onRefresh, modifier = Modifier.size(34.dp)) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh prices", modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            MetricCell("Cash Left", formatInr(cash, 0), modifier = Modifier.weight(1f))
                            MetricCell("Invested", formatInr(invested, 0), modifier = Modifier.weight(1f))
                            MetricCell(
                                "P&L",
                                "${if (totalPnl >= 0) "+" else ""}${formatInr(totalPnl, 0)}",
                                valueColor = pnlColor,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "Total: ${formatInr(totalVal, 0)} (${if (totalRetPct >= 0) "+" else ""}%.2f%%)".format(totalRetPct),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            FilledTonalButton(
                                onClick = {
                                    onCopyPrompt("Playground Prompt", askAiPrompt)
                                    showAskAi = !showAskAi
                                },
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Ask AI", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                        AnimatedVisibility(visible = showAskAi) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    "Prompt copied! Open your AI app to review or trade via Playground MCP:",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(
                                        "Gemini" to "https://gemini.google.com/app",
                                        "Claude" to "https://claude.ai/new",
                                        "ChatGPT" to "https://chatgpt.com/",
                                    ).forEach { (label, url) ->
                                        FilterChip(
                                            selected = false,
                                            onClick = {
                                                onCopyPrompt("Playground Prompt", askAiPrompt)
                                                onOpenUrl(url)
                                            },
                                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                            leadingIcon = { Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp)) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (statusMsg.isNotBlank()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = (if (statusIsError) colors.red else colors.green).copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(statusMsg, style = MaterialTheme.typography.bodySmall, color = if (statusIsError) colors.red else colors.green, modifier = Modifier.padding(10.dp))
                    }
                }
            }

            // 2. Search Bar to Add Stocks, ETFs, or Mutual Funds
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search stock, ETF or mutual fund…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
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
                    AnimatedVisibility(visible = searchQuery.trim().length >= 2 && (searchResults.isNotEmpty() || (!isSearching && searchDoneFor == searchQuery.trim()))) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (searchResults.isNotEmpty()) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("intraday" to "Intraday", "delivery" to "Delivery", "lumpsum" to "Lumpsum ₹1K").forEach { (k, lbl) ->
                                            FilterChip(selected = newOrderMode == k, onClick = { newOrderMode = k }, label = { Text(lbl, style = MaterialTheme.typography.labelSmall) })
                                        }
                                    }
                                    HorizontalDivider()
                                    Column(modifier = Modifier.fillMaxWidth().heightIn(max = 240.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(rName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                        StatusPill(if (rIsMf) "MF" else rType, if (rIsMf) colors.orange else colors.blue)
                                                        Text(
                                                            if (rIsMf) (if (rNav != null) "NAV ${formatInr(rNav)}" else "#$rScheme") else rSym,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        )
                                                    }
                                                }
                                                if (rGf.isNotBlank()) {
                                                    IconButton(onClick = { onOpenUrl(rGf) }, modifier = Modifier.size(32.dp)) {
                                                        Icon(Icons.Rounded.OpenInNew, contentDescription = "Google Finance", modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                                Button(
                                                    onClick = {
                                                        val mode = if (rIsMf) "lumpsum" else newOrderMode
                                                        val isLump = mode == "lumpsum"
                                                        isBusy = true
                                                        statusMsg = ""
                                                        onTrade(
                                                            SimOrderRequest(
                                                                symbol = if (rIsMf && rSym.isBlank()) rScheme else rSym,
                                                                displayName = rName,
                                                                exchange = if (rIsMf) "AMFI" else if (rExch in listOf("NSE", "BSE")) rExch else "NSE",
                                                                assetType = if (rIsMf) "MF" else if (rType == "ETF") "ETF" else "EQ",
                                                                orderMode = mode,
                                                                side = "buy",
                                                                quantity = if (isLump) 0.0 else 1.0,
                                                                amount = if (isLump) 1000.0 else 0.0,
                                                                price = rNav ?: 0.0,
                                                                schemeCode = rScheme,
                                                                fundHouse = rHouse,
                                                            ),
                                                        ) { ok, msg ->
                                                            isBusy = false
                                                            statusIsError = !ok
                                                            statusMsg = msg
                                                            if (ok) {
                                                                searchQuery = ""
                                                                searchResults = emptyList()
                                                            }
                                                        }
                                                    },
                                                    enabled = !isBusy,
                                                    shape = RoundedCornerShape(12.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                ) { Text(if (rIsMf || newOrderMode == "lumpsum") "+ ₹1K" else "+ Buy 1", style = MaterialTheme.typography.labelMedium) }
                                            }
                                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                                        }
                                    }
                                } else {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("No match for \"${searchQuery.trim()}\".", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        TextButton(onClick = { onOpenUrl("https://www.google.com/finance/quote/${searchQuery.trim().uppercase()}:NSE") }) { Text("Google Finance") }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2b. Background Live Agent Recommendations Strip
            if (agentSuggestions.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Agent Recommendations",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 2.dp),
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            agentSuggestions.take(6).forEach { sug ->
                                val symHint = sug.relatedSymbols.firstOrNull().orEmpty()
                                Card(
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                                    modifier = Modifier.width(210.dp).clickable {
                                        if (symHint.isNotBlank()) searchQuery = symHint
                                    },
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            StatusPill(sug.categoryLabel.ifBlank { "Idea" }, colors.purple)
                                            if (symHint.isNotBlank()) {
                                                Text(symHint, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.blue)
                                            }
                                        }
                                        Text(sug.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(sug.summary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2c. Category Filter Chips
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        "all" to "All",
                        "eq" to "Stocks",
                        "mf" to "Mutual Funds",
                        "etf" to "ETFs",
                        "intraday" to "Intraday",
                        "delivery" to "Delivery",
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = categoryFilter == key,
                            onClick = { categoryFilter = key },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
            }

            // 3. Simple Tabular Positions List with inline ( - ) and ( + ) buttons!
            item {
                Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Table Header
                        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Stock / Fund", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.45f))
                            Text("Qty (- / +)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1.2f))
                            Text("Invested", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.weight(0.95f))
                            Text("P&L", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.weight(0.85f))
                        }
                        HorizontalDivider()

                        if (filteredPositions.isEmpty()) {
                            Text(
                                if (allPositions.isEmpty()) "Search any stock, ETF, or mutual fund above to start practicing. Use - and + to buy/sell instantly."
                                else "No positions in this category yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp),
                            )
                        } else {
                            filteredPositions.forEach { p ->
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
                                val rowColor = if (pPnl >= 0.0) colors.green else colors.red
                                val pExch = p.optString("exchange", if (pIsMf) "AMFI" else "NSE")
                                val schemeCodeP = p.optString("schemeCode")
                                val fundHouseP = p.optString("fundHouse")
                                val navDateP = p.optString("navDate")
                                val closes = p.optJSONArray("recentCloses").toDoubleList()
                                val prevClose = p.optDouble("prevClose", Double.NaN).takeIf { !it.isNaN() }
                                val dayOpen = p.optDouble("dayOpen", Double.NaN).takeIf { !it.isNaN() }
                                val dayHigh = p.optDouble("dayHigh", Double.NaN).takeIf { !it.isNaN() }
                                val dayLow = p.optDouble("dayLow", Double.NaN).takeIf { !it.isNaN() }
                                val gfUrl = p.optString("googleFinanceUrl").ifBlank {
                                    if (!pIsMf && pSym.isNotBlank()) "https://www.google.com/finance/quote/$pSym:${if (pExch.equals("BSE", true)) "BOM" else "NSE"}" else ""
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable { expandedKey = if (isExp) null else pKey }.padding(vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1.45f).padding(end = 4.dp)) {
                                            Text(pName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                "${pMode.replaceFirstChar { it.uppercase() }} • ${formatInr(pCur)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                            )
                                        }
                                        // Crisp (-) Qty (+) buttons
                                        Row(
                                            modifier = Modifier.weight(1.2f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.red.copy(alpha = 0.14f))
                                                    .clickable(enabled = !isBusy) {
                                                        val sellStep = if (pQty < 1.0) pQty else 1.0
                                                        isBusy = true
                                                        onTrade(SimOrderRequest(pSym, pName, pExch, pType, pMode, "sell", sellStep, 0.0, pCur, schemeCodeP, fundHouseP)) { ok, msg ->
                                                            isBusy = false
                                                            statusIsError = !ok
                                                            statusMsg = msg
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center,
                                            ) { Icon(Icons.Rounded.Remove, contentDescription = "Sell 1", tint = colors.red, modifier = Modifier.size(16.dp)) }

                                            Text(
                                                "%.1f".format(pQty).trimEnd('0').trimEnd('.'),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp),
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(colors.green.copy(alpha = 0.14f))
                                                    .clickable(enabled = !isBusy) {
                                                        val isLump = pIsMf || pMode == "lumpsum"
                                                        isBusy = true
                                                        onTrade(SimOrderRequest(pSym, pName, pExch, pType, pMode, "buy", if (isLump) 0.0 else 1.0, if (isLump) 1000.0 else 0.0, pCur, schemeCodeP, fundHouseP)) { ok, msg ->
                                                            isBusy = false
                                                            statusIsError = !ok
                                                            statusMsg = msg
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center,
                                            ) { Icon(Icons.Rounded.Add, contentDescription = "Buy 1", tint = colors.green, modifier = Modifier.size(16.dp)) }
                                        }
                                        Text(
                                            formatInr(pInv, 0),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            textAlign = TextAlign.End,
                                            modifier = Modifier.weight(0.95f),
                                        )
                                        Column(modifier = Modifier.weight(0.85f), horizontalAlignment = Alignment.End) {
                                            Text("${if (pPnl >= 0) "+" else ""}${formatInr(pPnl, 0)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = rowColor)
                                            Text("${if (pPnlPct >= 0) "+" else ""}%.1f%%".format(pPnlPct), style = MaterialTheme.typography.labelSmall, color = rowColor)
                                        }
                                    }

                                    // Expandable graph + real market stats
                                    AnimatedVisibility(visible = isExp) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(if (pIsMf) "30-Day NAV Trend" else "1-Month Price Trend", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            SparklineChart(points = closes, lineColor = rowColor, referenceValue = pAvg.takeIf { it > 0 } ?: prevClose)
                                            if (!pIsMf && (prevClose != null || dayOpen != null || dayHigh != null || dayLow != null)) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    MetricCell("Prev Close", prevClose?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                    MetricCell("Open", dayOpen?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                    MetricCell("H / L", "${dayHigh?.let { formatInr(it, 0) } ?: "—"} / ${dayLow?.let { formatInr(it, 0) } ?: "—"}", modifier = Modifier.weight(1f))
                                                }
                                            } else if (pIsMf) {
                                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                                }
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                }
                            }
                        }

                        // Compact Reset Action
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(
                                onClick = {
                                    isBusy = true
                                    onReset(startingCash) { ok, msg ->
                                        isBusy = false
                                        statusIsError = !ok
                                        statusMsg = msg
                                    }
                                },
                                enabled = !isBusy && positionsArr.length() > 0,
                            ) { Text("Reset Trades", color = colors.red) }
                        }
                    }
                }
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
                            statusIsError = !ok
                            statusMsg = msg
                        }
                    },
                    enabled = (capInput.toDoubleOrNull() ?: 0.0) >= 100.0,
                ) { Text("Update") }
            },
            dismissButton = { TextButton(onClick = { showEditCapital = false }) { Text("Cancel") } },
        )
    }
}
