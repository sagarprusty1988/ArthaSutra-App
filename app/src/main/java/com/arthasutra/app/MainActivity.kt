package com.arthasutra.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ShowChart
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.arthasutra.app.data.AgentHubState
import com.arthasutra.app.data.AgentRepository
import com.arthasutra.app.data.AiConnectorLinks
import com.arthasutra.app.data.ArthaSutraApi
import com.arthasutra.app.data.TokenStore
import com.arthasutra.app.security.AppCheckManager
import com.arthasutra.app.ui.AiChatScreen
import com.arthasutra.app.ui.ChatReplyResult
import com.arthasutra.app.ui.AiHubTab
import com.arthasutra.app.ui.GoalsTab
import com.arthasutra.app.ui.HistoryTab
import com.arthasutra.app.ui.KiteSyncTab
import com.arthasutra.app.ui.LoginScreen
import com.arthasutra.app.ui.MarketTab
import com.arthasutra.app.ui.ProfileTab
import com.arthasutra.app.ui.ThemeModeSelector
import com.arthasutra.app.ui.WatchlistTab
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.ui.platform.LocalContext
import com.arthasutra.app.data.AgentParsers
import com.arthasutra.app.data.LocalDataCache
import com.arthasutra.app.data.QuizLibraryStore
import com.arthasutra.app.ui.PlaygroundTab
import com.arthasutra.app.ui.SimOrderRequest
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

private val ArthaSutraLightScheme = lightColorScheme(
    primary = Color(0xFF0B57D0),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD3E3FD),
    onPrimaryContainer = Color(0xFF041E49),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEEF2F6),
    onSurfaceVariant = Color(0xFF475569),
)

private val ArthaSutraDarkScheme = darkColorScheme(
    primary = Color(0xFFA8C7FA),
    onPrimary = Color(0xFF062E6F),
    primaryContainer = Color(0xFF0842A0),
    onPrimaryContainer = Color(0xFFD3E3FD),
    background = Color(0xFF131314),
    onBackground = Color(0xFFE3E3E3),
    surface = Color(0xFF1E1F20),
    onSurface = Color(0xFFE3E3E3),
    surfaceVariant = Color(0xFF2B2C2F),
    onSurfaceVariant = Color(0xFFC4C7C5),
)

class MainActivity : ComponentActivity() {
    private lateinit var tokenStore: TokenStore
    private var pendingOAuthUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        tokenStore = TokenStore(applicationContext)
        AppCheckManager.init(applicationContext)
        pendingOAuthUri = intent?.data

        setContent {
            var themeMode by remember { mutableStateOf(tokenStore.themeMode) }
            var fontSizeMode by remember { mutableStateOf(tokenStore.fontSizeMode) }
            var openLinksInApp by remember { mutableStateOf(tokenStore.openLinksInApp) }
            var aiVoiceGender by remember { mutableStateOf(tokenStore.aiVoiceGender) }
            val systemDark = isSystemInDarkTheme()
            val useDark = when (themeMode) {
                TokenStore.THEME_DARK -> true
                TokenStore.THEME_LIGHT -> false
                else -> systemDark
            }

            DisposableEffect(useDark) {
                enableEdgeToEdge(
                    statusBarStyle = if (useDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                    navigationBarStyle = if (useDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    },
                )
                onDispose {}
            }

            val context = LocalContext.current
            val colorScheme = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (useDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (useDark) ArthaSutraDarkScheme else ArthaSutraLightScheme
            }

            val baseDensity = LocalDensity.current
            val scaleFactor = when (fontSizeMode) {
                TokenStore.FONT_SMALL -> 0.92f
                TokenStore.FONT_LARGE -> 1.15f
                else -> 1.02f
            }
            CompositionLocalProvider(
                LocalDensity provides Density(baseDensity.density, baseDensity.fontScale * scaleFactor),
            ) {
                MaterialTheme(colorScheme = colorScheme) {
                    ArthaSutraRoot(
                        tokenStore = tokenStore,
                        themeMode = themeMode,
                        onThemeModeChange = { next ->
                            themeMode = next
                            tokenStore.themeMode = next
                        },
                        fontSizeMode = fontSizeMode,
                        onFontSizeModeChange = { next ->
                            fontSizeMode = next
                            tokenStore.fontSizeMode = next
                        },
                        openLinksInApp = openLinksInApp,
                        onToggleOpenLinksInApp = { enabled ->
                            openLinksInApp = enabled
                            tokenStore.openLinksInApp = enabled
                        },
                        aiVoiceGender = aiVoiceGender,
                        onAiVoiceGenderChange = { next ->
                            aiVoiceGender = next
                            tokenStore.aiVoiceGender = next
                        },
                        pendingOAuthUri = pendingOAuthUri,
                        onClearPendingUri = { pendingOAuthUri = null },
                        onOpenCustomTab = { url -> openCustomTab(url) },
                        onOpenExternal = { url ->
                            if (!AiConnectorLinks.shouldOpenExternally(url) && openLinksInApp && url.startsWith("https://")) {
                                openCustomTab(url)
                            } else {
                                openExternal(url)
                            }
                        },
                        onOpenNativeApp = { pkg, fallbackUrl -> openNativeApp(pkg, fallbackUrl) },
                        onCopyText = { label, text -> copyToClipboard(label, text) },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.data != null) {
            pendingOAuthUri = intent.data
        }
    }

    private fun openCustomTab(url: String) {
        runCatching {
            CustomTabsIntent.Builder().build().launchUrl(this, Uri.parse(url))
        }.onFailure {
            openExternal(url)
        }
    }

    private fun openExternal(url: String) {
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }

    private fun openNativeApp(packageName: String, fallbackUrl: String) {
        val launch = packageManager.getLaunchIntentForPackage(packageName)
        if (launch != null) {
            runCatching {
                startActivity(launch.apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) })
                return
            }
        }
        openExternal(fallbackUrl)
    }

    private fun copyToClipboard(label: String, text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ArthaSutraRoot(
    tokenStore: TokenStore,
    themeMode: String,
    onThemeModeChange: (String) -> Unit,
    fontSizeMode: String,
    onFontSizeModeChange: (String) -> Unit,
    openLinksInApp: Boolean,
    onToggleOpenLinksInApp: (Boolean) -> Unit,
    aiVoiceGender: String,
    onAiVoiceGenderChange: (String) -> Unit,
    pendingOAuthUri: Uri?,
    onClearPendingUri: () -> Unit,
    onOpenCustomTab: (String) -> Unit,
    onOpenExternal: (String) -> Unit,
    onOpenNativeApp: (String, String) -> Unit,
    onCopyText: (String, String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var isLoggedIn by remember { mutableStateOf(tokenStore.isLoggedIn()) }
    var isLoading by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }
    var loginStatus by remember { mutableStateOf("") }
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 5 })
    var activeOverlay by remember { mutableStateOf<String?>(null) } // "profile" | "notifications" | "portfolio" | "ai_setup" | null
    var aiChatInitialPrompt by remember { mutableStateOf("") }
    var userId by remember { mutableStateOf(tokenStore.userId) }
    var developerMode by remember { mutableStateOf(tokenStore.developerMode) }
    var enabledAgents by remember { mutableStateOf(tokenStore.enabledAgents) }
    var disclaimerAccepted by remember { mutableStateOf(tokenStore.disclaimerAccepted) }
    var disclaimerAcceptedAt by remember { mutableStateOf(tokenStore.disclaimerAcceptedAt) }
    var connectorUrl by remember { mutableStateOf(tokenStore.connectorUrl) }
    var connectorPrefix by remember { mutableStateOf(tokenStore.connectorPrefix) }
    var showLoginThemeSheet by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val dataCache = remember(context) { LocalDataCache(context) }
    val quizStore = remember(context) { QuizLibraryStore.getInstance(context) }
    var alertsStatus by remember { mutableStateOf(JSONObject()) }
    var aiStatusJson by remember { mutableStateOf(JSONObject()) }
    var refreshingAiSource by remember { mutableStateOf("") }
    var marketTodayJson by remember { mutableStateOf(JSONObject()) }
    var memoryJson by remember { mutableStateOf(JSONObject()) }
    var watchlistItems by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var portfolioJson by remember { mutableStateOf(JSONObject()) }
    var alertHistory by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var unreadAlertCount by remember { mutableIntStateOf(0) }
    var thesisNotes by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var movers by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var agentHubState by remember { mutableStateOf(AgentHubState()) }
    var investorLevelJson by remember { mutableStateOf(JSONObject()) }
    var investorLevelsList by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var gameStateJson by remember { mutableStateOf(JSONObject()) }
    var simulationJson by remember { mutableStateOf(JSONObject()) }
    var pendingSimTrades by remember { mutableIntStateOf(0) }
    var showSimulation by remember { mutableStateOf(false) }
    var isRunningAgent by remember { mutableStateOf(false) }
    var agentJobRunning by remember { mutableStateOf(false) }
    var activeJobId by remember { mutableStateOf("") }
    var isNotifyingResearch by remember { mutableStateOf(false) }
    var kiteConnected by remember { mutableStateOf(false) }
    var initialStatusLoaded by remember { mutableStateOf(false) }
    var showAiOnboardingDialog by remember { mutableStateOf(false) }

    fun toList(arr: JSONArray?): List<JSONObject> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
    }

    fun loadFromCache(uid: String) {
        val keyUid = uid.ifBlank { "default" }
        dataCache.getObject(keyUid, "alertsStatus")?.let { alertsStatus = it }
        dataCache.getObject(keyUid, "aiStatus")?.let { aiStatusJson = it }
        dataCache.getObject(keyUid, "marketToday")?.let { marketTodayJson = it }
        dataCache.getObject(keyUid, "memory")?.let { memoryJson = it }
        dataCache.getArray(keyUid, "watchlist")?.let { watchlistItems = toList(it) }
        dataCache.getObject(keyUid, "portfolio")?.let {
            portfolioJson = it
            kiteConnected = it.optBoolean("kiteConnected", false)
        }
        dataCache.getArray(keyUid, "alertHistory")?.let {
            val parsed = toList(it)
            alertHistory = parsed
            unreadAlertCount = parsed.count { a -> !a.optBoolean("isRead", true) }
        }
        dataCache.getArray(keyUid, "notes")?.let { thesisNotes = toList(it) }
        dataCache.getArray(keyUid, "movers")?.let { movers = toList(it) }
        dataCache.getObject(keyUid, "simulation")?.let { simulationJson = it }
        dataCache.getObject(keyUid, "investorLevel")?.let { investorLevelJson = it }
        dataCache.getArray(keyUid, "investorLevels")?.let { investorLevelsList = toList(it) }
        dataCache.getObject(keyUid, "gameState")?.let { gameStateJson = it }
        val cfgObj = dataCache.getObject(keyUid, "agentCfg")
        if (cfgObj != null) {
            agentHubState = AgentParsers.parseHubState(
                configJson = cfgObj,
                goalsJson = dataCache.getObject(keyUid, "agentGoals"),
                suggestionsJson = dataCache.getObject(keyUid, "agentSugs"),
                previous = agentHubState,
            )
        }
    }

    suspend fun syncDisclaimerIfNeeded(tok: String) {
        if (disclaimerAccepted && !tokenStore.disclaimerSynced && tok.isNotBlank()) {
            val stamp = disclaimerAcceptedAt.ifBlank {
                Instant.now().toString().also {
                    disclaimerAcceptedAt = it
                    tokenStore.disclaimerAcceptedAt = it
                }
            }
            val res = ArthaSutraApi.recordDisclaimerApproval(tok, stamp)
            if (res.ok) {
                tokenStore.disclaimerSynced = true
            }
        }
    }

    suspend fun syncConnectorLink(tok: String) {
        val linkRes = ArthaSutraApi.getConnectorLink(tok)
        if (linkRes.ok) {
            val pfx = linkRes.json.optString("tokenPrefix")
            if (pfx.isNotBlank()) {
                connectorPrefix = pfx
                tokenStore.connectorPrefix = pfx
            }
            val freshUrl = linkRes.json.optString("connectorUrl")
            if (freshUrl.isNotBlank() && freshUrl != "null") {
                connectorUrl = freshUrl
                tokenStore.connectorUrl = freshUrl
            }
        }
    }

    suspend fun refreshPortfolio(): Boolean {
        val tok = tokenStore.accessToken
        if (tok.isBlank()) return false
        isRefreshing = true
        return try {
            val pfRes = ArthaSutraApi.getPortfolio(tok)
            if (pfRes.ok) {
                portfolioJson = pfRes.json
                kiteConnected = pfRes.json.optBoolean("kiteConnected", false)
                dataCache.putObject(userId.ifBlank { "default" }, "portfolio", pfRes.json)
            }
            pfRes.ok
        } finally {
            isRefreshing = false
        }
    }

    suspend fun refreshWatchlist(): Boolean {
        val tok = tokenStore.accessToken
        if (tok.isBlank()) return false
        isRefreshing = true
        return try {
            val wlRes = ArthaSutraApi.listWatchlist(tok)
            if (wlRes.ok) {
                val arr = wlRes.json.optJSONArray("items") ?: JSONArray()
                watchlistItems = toList(arr)
                dataCache.putArray(userId.ifBlank { "default" }, "watchlist", arr)
            }
            wlRes.ok
        } finally {
            isRefreshing = false
        }
    }

    suspend fun refreshMarket(): Boolean {
        val tok = tokenStore.accessToken
        if (tok.isBlank()) return false
        isRefreshing = true
        return try {
            val mktRes = ArthaSutraApi.getMarketToday(tok)
            if (mktRes.ok) {
                marketTodayJson = mktRes.json
                dataCache.putObject(userId.ifBlank { "default" }, "marketToday", mktRes.json)
            }
            mktRes.ok
        } finally {
            isRefreshing = false
        }
    }

    suspend fun refreshPlayground(): Boolean {
        val tok = tokenStore.accessToken
        if (tok.isBlank()) return false
        isRefreshing = true
        return try {
            val simRes = ArthaSutraApi.getSimulation(tok)
            if (simRes.ok) {
                val simObj = simRes.json.optJSONObject("simulation") ?: JSONObject()
                simulationJson = simObj
                dataCache.putObject(userId.ifBlank { "default" }, "simulation", simObj)
            }
            simRes.ok
        } finally {
            isRefreshing = false
        }
    }

    suspend fun refreshAll(): Boolean {
        val tok = tokenStore.accessToken
        if (tok.isBlank()) return false
        isRefreshing = true
        return try {
            coroutineScope {
                val dConsent = async { syncDisclaimerIfNeeded(tok) }
                val dLink = async { syncConnectorLink(tok) }
                val dSt = async { ArthaSutraApi.getAlertsStatus(tok) }
                val dAi = async { ArthaSutraApi.getAiStatus(tok) }
                val dMem = async { ArthaSutraApi.getUserMemory(tok) }
                val dWl = async { ArthaSutraApi.listWatchlist(tok) }
                val dPf = async { ArthaSutraApi.getPortfolio(tok) }
                val dHist = async { ArthaSutraApi.getAlertsHistory(tok) }
                val dNotes = async { ArthaSutraApi.searchNotes(tok) }
                val dAn = async { ArthaSutraApi.analyzePortfolio(tok) }
                val dMkt = async { ArthaSutraApi.getMarketToday(tok) }
                val dSim = async { ArthaSutraApi.getSimulation(tok) }
                val dGoals = async { ArthaSutraApi.getGoals(tok) }
                val dSugs = async { ArthaSutraApi.getSuggestions(tok) }
                val dCfg = async { ArthaSutraApi.getAgentConfig(tok) }
                val dLevel = async { ArthaSutraApi.getInvestorLevel(tok) }
                val dGame = async { ArthaSutraApi.getGameState(tok) }

                dConsent.await()
                dLink.await()
                val stRes = dSt.await()
                val keyUid = stRes.json.optString("userId").ifBlank { userId }.ifBlank { "default" }
                if (stRes.ok) {
                    alertsStatus = stRes.json
                    dataCache.putObject(keyUid, "alertsStatus", stRes.json)
                    val uid = stRes.json.optString("userId")
                    if (uid.isNotBlank()) {
                        userId = uid
                        tokenStore.userId = uid
                    }
                }
                val aiRes = dAi.await()
                if (aiRes.ok) {
                    aiStatusJson = aiRes.json
                    dataCache.putObject(keyUid, "aiStatus", aiRes.json)
                }
                val memRes = dMem.await()
                if (memRes.ok) {
                    memoryJson = memRes.json
                    dataCache.putObject(keyUid, "memory", memRes.json)
                }
                val wlRes = dWl.await()
                if (wlRes.ok) {
                    val arr = wlRes.json.optJSONArray("items") ?: JSONArray()
                    watchlistItems = toList(arr)
                    dataCache.putArray(keyUid, "watchlist", arr)
                }
                val pfRes = dPf.await()
                if (pfRes.ok) {
                    portfolioJson = pfRes.json
                    kiteConnected = pfRes.json.optBoolean("kiteConnected", false)
                    dataCache.putObject(keyUid, "portfolio", pfRes.json)
                }
                val histRes = dHist.await()
                if (histRes.ok) {
                    val arr = histRes.json.optJSONArray("alerts") ?: JSONArray()
                    val parsed = toList(arr)
                    alertHistory = parsed
                    unreadAlertCount = histRes.json.optInt("unreadCount", parsed.count { !it.optBoolean("isRead", true) })
                    dataCache.putArray(keyUid, "alertHistory", arr)
                }
                val notesRes = dNotes.await()
                if (notesRes.ok) {
                    val arr = notesRes.json.optJSONArray("notes") ?: JSONArray()
                    thesisNotes = toList(arr)
                    dataCache.putArray(keyUid, "notes", arr)
                }
                val anRes = dAn.await()
                if (anRes.ok) {
                    val arr = anRes.json.optJSONArray("movers") ?: JSONArray()
                    movers = toList(arr)
                    dataCache.putArray(keyUid, "movers", arr)
                }
                val mktRes = dMkt.await()
                if (mktRes.ok) {
                    marketTodayJson = mktRes.json
                    dataCache.putObject(keyUid, "marketToday", mktRes.json)
                }
                val simRes = dSim.await()
                if (simRes.ok) {
                    val simObj = simRes.json.optJSONObject("simulation") ?: JSONObject()
                    simulationJson = simObj
                    dataCache.putObject(keyUid, "simulation", simObj)
                }
                val goalsRes = dGoals.await()
                val sugsRes = dSugs.await()
                val cfgRes = dCfg.await()
                val levelRes = dLevel.await()
                val gameRes = dGame.await()
                if (levelRes.ok) {
                    levelRes.json.optJSONObject("level")?.let {
                        investorLevelJson = it
                        dataCache.putObject(keyUid, "investorLevel", it)
                    }
                    levelRes.json.optJSONArray("levels")?.let {
                        investorLevelsList = toList(it)
                        dataCache.putArray(keyUid, "investorLevels", it)
                    }
                }
                if (gameRes.ok) {
                    gameStateJson = gameRes.json
                    dataCache.putObject(keyUid, "gameState", gameRes.json)
                    gameRes.json.optJSONObject("level")?.let {
                        investorLevelJson = it
                        dataCache.putObject(keyUid, "investorLevel", it)
                    }
                    gameRes.json.optJSONArray("levels")?.let {
                        investorLevelsList = toList(it)
                        dataCache.putArray(keyUid, "investorLevels", it)
                    }
                }
                if (cfgRes.ok || goalsRes.ok || sugsRes.ok) {
                    if (cfgRes.ok) dataCache.putObject(keyUid, "agentCfg", cfgRes.json)
                    if (goalsRes.ok) dataCache.putObject(keyUid, "agentGoals", goalsRes.json)
                    if (sugsRes.ok) dataCache.putObject(keyUid, "agentSugs", sugsRes.json)
                    agentHubState = AgentParsers.parseHubState(
                        configJson = if (cfgRes.ok) cfgRes.json else JSONObject(),
                        goalsJson = if (goalsRes.ok) goalsRes.json else null,
                        suggestionsJson = if (sugsRes.ok) sugsRes.json else null,
                        previous = agentHubState,
                    )
                }
                stRes.ok || wlRes.ok || pfRes.ok || aiRes.ok || cfgRes.ok || mktRes.ok
            }
        } finally {
            isRefreshing = false
        }
    }

    // Handle OAuth PKCE redirect: arthasutra://oauth/callback?code=...&state=...
    // NOTE: Must launch in `scope` (not directly inside LaunchedEffect) because clearing
    // `pendingOAuthUri` cancels LaunchedEffect mid-flight and leaves the spinner stuck forever.
    LaunchedEffect(pendingOAuthUri) {
        val uri = pendingOAuthUri ?: return@LaunchedEffect
        onClearPendingUri()
        if (uri.scheme == "arthasutra" && uri.host == "oauth") {
            val code = uri.getQueryParameter("code").orEmpty()
            val state = uri.getQueryParameter("state").orEmpty()
            val error = uri.getQueryParameter("error").orEmpty()
            if (error.isNotBlank()) {
                tokenStore.pkceState = ""
                tokenStore.pkceVerifier = ""
                isLoading = false
                loginStatus = "Google sign-in cancelled."
                return@LaunchedEffect
            }
            val expectedState = tokenStore.pkceState
            if (code.isNotBlank()) {
                if (expectedState.isBlank() || state != expectedState) {
                    tokenStore.pkceState = ""
                    tokenStore.pkceVerifier = ""
                    isLoading = false
                    loginStatus = "Sign-in blocked: security check failed. Please try again."
                    return@LaunchedEffect
                }
                val verifier = tokenStore.pkceVerifier
                tokenStore.pkceState = ""
                tokenStore.pkceVerifier = ""
                scope.launch {
                    isLoading = true
                    loginStatus = "Connecting your profile..."
                    try {
                        val ex = ArthaSutraApi.exchangeOAuthCode(code, verifier)
                        val tok = ex.json.optString("access_token")
                        if (ex.ok && tok.isNotBlank()) {
                            tokenStore.accessToken = tok
                            isLoggedIn = true
                            loginStatus = ""
                            refreshAll()
                        } else {
                            loginStatus = "Sign-in failed: ${ex.error.ifBlank { "Please try again." }}"
                        }
                    } catch (e: Exception) {
                        loginStatus = "Sign-in failed: ${e.message ?: "Network error"}"
                    } finally {
                        isLoading = false
                    }
                }
            }
        }
    }

    suspend fun syncGameProgressSilently() {
        val tok = tokenStore.accessToken
        if (tok.isBlank()) return
        runCatching {
            val activeLevel = investorLevelJson.optString("id").ifBlank { "rookie" }
            val payload = quizStore.toSyncPayload(activeLevel)
            val res = ArthaSutraApi.syncGameProgress(tok, payload)
            if (res.ok) {
                quizStore.applyServerProgress(res.json)
            }
        }
    }

    fun triggerAsyncAgentRun() {
        if (agentJobRunning || isRunningAgent) return
        val tok = tokenStore.accessToken
        if (tok.isBlank()) return
        scope.launch {
            isRunningAgent = true
            agentJobRunning = true
            try {
                val res = ArthaSutraApi.runAgentAsync(tok, force = false)
                if (!res.ok) {
                    snackbar.showSnackbar(res.error.ifBlank { "Could not start agent run" })
                    return@launch
                }
                val jobId = res.json.optString("jobId").ifBlank { res.json.optString("id") }
                if (jobId.isNotBlank() && res.statusCode == 202) {
                    activeJobId = jobId
                    snackbar.showSnackbar("Agent running in background…")
                    var finalStatus = "queued"
                    for (attempt in 0 until 12) {
                        delay(2500)
                        val jobRes = ArthaSutraApi.getAgentJob(tok, jobId)
                        if (!jobRes.ok) continue
                        val st = jobRes.json.optString("status")
                            .ifBlank { jobRes.json.optJSONObject("job")?.optString("status").orEmpty() }
                            .lowercase()
                        finalStatus = st
                        if (st in listOf("completed", "done", "succeeded", "success")) {
                            refreshAll()
                            snackbar.showSnackbar("Agent run complete — suggestions updated!")
                            return@launch
                        }
                        if (st in listOf("failed", "error")) {
                            val errMsg = jobRes.json.optString("error")
                                .ifBlank { jobRes.json.optJSONObject("job")?.optString("error").orEmpty() }
                                .ifBlank { "Agent run failed" }
                            snackbar.showSnackbar(errMsg)
                            return@launch
                        }
                    }
                    if (finalStatus !in listOf("completed", "failed")) {
                        snackbar.showSnackbar("Agent still running — pull to refresh in a moment.")
                    }
                } else {
                    // Immediate 200 completion fallback
                    refreshAll()
                    snackbar.showSnackbar(res.json.optString("message").ifBlank { "Agent run complete!" })
                }
            } finally {
                activeJobId = ""
                agentJobRunning = false
                isRunningAgent = false
            }
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            initialStatusLoaded = false
            loadFromCache(userId)
            // Soft background refresh without blocking cached UI + silent game sync once on load
            scope.launch {
                refreshAll()
                initialStatusLoaded = true
                syncGameProgressSilently()
            }
        } else {
            initialStatusLoaded = false
            showAiOnboardingDialog = false
        }
    }

    LaunchedEffect(isLoggedIn, initialStatusLoaded, agentHubState.hasKey) {
        if (isLoggedIn && initialStatusLoaded && !agentHubState.hasKey && !tokenStore.aiOnboardingShown) {
            showAiOnboardingDialog = true
        }
    }

    BackHandler(enabled = isLoggedIn && activeOverlay != null) {
        activeOverlay = null
    }

    val avatarInitial = remember(userId, alertsStatus, memoryJson) {
        val emailHint = alertsStatus.optJSONObject("config")?.optString("email_to").orEmpty()
            .ifBlank { alertsStatus.optString("email").orEmpty() }
            .ifBlank { memoryJson.optJSONObject("profile")?.optString("email").orEmpty() }
        val clean = emailHint.substringBefore("@").trim()
            .ifBlank { userId.substringAfter(":").trim() }
        clean.firstOrNull()?.takeIf { it.isLetter() }?.uppercase() ?: ""
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (isLoggedIn) {
                Column {
                    TopAppBar(
                        title = {
                            Text(
                                text = when (activeOverlay) {
                                    "profile" -> "Profile & Settings"
                                    "notifications" -> "Notifications & History"
                                    "portfolio" -> "Portfolio (Zerodha)"
                                    "ai_setup" -> "AI Setup"
                                    else -> when (pagerState.currentPage) {
                                        0 -> "Play n Learn"
                                        1 -> "Ask AI"
                                        2 -> "Goals"
                                        3 -> "Watchlist"
                                        else -> "Today's Market"
                                    }
                                },
                                fontWeight = FontWeight.SemiBold,
                            )
                        },
                        navigationIcon = {
                            if (activeOverlay != null) {
                                IconButton(onClick = { activeOverlay = null }) {
                                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                                }
                            }
                        },
                        actions = {
                            if (activeOverlay == null) {
                                FilledTonalButton(
                                    onClick = { activeOverlay = "portfolio" },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = "Your Portfolio",
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text("Your Portfolio", style = MaterialTheme.typography.labelMedium)
                                }
                                IconButton(onClick = { activeOverlay = "notifications" }) {
                                    BadgedBox(
                                        badge = {
                                            if (unreadAlertCount > 0) {
                                                Badge {
                                                    Text(if (unreadAlertCount > 99) "99+" else "$unreadAlertCount")
                                                }
                                            }
                                        },
                                    ) {
                                        Icon(
                                            Icons.Rounded.Notifications,
                                            contentDescription = "Notifications and history",
                                        )
                                    }
                                }
                                IconButton(onClick = { activeOverlay = "ai_setup" }) {
                                    Icon(
                                        Icons.Rounded.AutoAwesome,
                                        contentDescription = "AI Setup",
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .padding(start = 2.dp, end = 12.dp)
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    MaterialTheme.colorScheme.primary,
                                                    MaterialTheme.colorScheme.tertiary,
                                                ),
                                            ),
                                        )
                                        .clickable { activeOverlay = "profile" },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (avatarInitial.isNotBlank()) {
                                        Text(
                                            text = avatarInitial,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                        )
                                    } else {
                                        Icon(
                                            Icons.Rounded.Person,
                                            contentDescription = "Profile and settings",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        },
                    )
                    if (isRefreshing) {
                        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        },
        bottomBar = {
            if (isLoggedIn && activeOverlay == null) {
                NavigationBar {
                    NavigationBarItem(
                        selected = pagerState.currentPage == 0,
                        onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                        icon = { Icon(Icons.Rounded.SportsEsports, contentDescription = "Play n Learn") },
                        label = { Text("Play", maxLines = 1) },
                    )
                    NavigationBarItem(
                        selected = pagerState.currentPage == 1,
                        onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                        icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = "Ask AI") },
                        label = { Text("Ask AI", maxLines = 1) },
                    )
                    NavigationBarItem(
                        selected = pagerState.currentPage == 2,
                        onClick = { scope.launch { pagerState.animateScrollToPage(2) } },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (agentHubState.newResearchCount > 0) {
                                        Badge {
                                            Text(if (agentHubState.newResearchCount > 99) "99+" else "${agentHubState.newResearchCount}")
                                        }
                                    }
                                },
                            ) {
                                Icon(Icons.Rounded.Flag, contentDescription = "Goals")
                            }
                        },
                        label = { Text("Goals", maxLines = 1) },
                    )
                    NavigationBarItem(
                        selected = pagerState.currentPage == 3,
                        onClick = { scope.launch { pagerState.animateScrollToPage(3) } },
                        icon = { Icon(Icons.Rounded.Bookmark, contentDescription = "Watchlist") },
                        label = { Text("Watch", maxLines = 1) },
                    )
                    NavigationBarItem(
                        selected = pagerState.currentPage == 4,
                        onClick = { scope.launch { pagerState.animateScrollToPage(4) } },
                        icon = { Icon(Icons.AutoMirrored.Rounded.ShowChart, contentDescription = "Market") },
                        label = { Text("Market", maxLines = 1) },
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(if (isLoggedIn) innerPadding else androidx.compose.foundation.layout.PaddingValues())) {
            if (!isLoggedIn) {
                LoginScreen(
                    isLoading = isLoading,
                    statusMessage = loginStatus,
                    themeMode = themeMode,
                    disclaimerAccepted = disclaimerAccepted,
                    onDisclaimerChange = { accepted ->
                        disclaimerAccepted = accepted
                        tokenStore.disclaimerAccepted = accepted
                        if (accepted) {
                            val nowIso = Instant.now().toString()
                            disclaimerAcceptedAt = nowIso
                            tokenStore.disclaimerAcceptedAt = nowIso
                            tokenStore.disclaimerSynced = false
                        }
                    },
                    onOpenThemeSettings = { showLoginThemeSheet = true },
                    onGoogleSignIn = {
                        val authUrl = ArthaSutraApi.generatePkceAuthorizeUrl(tokenStore)
                        onOpenCustomTab(authUrl)
                    },
                    onPasswordLogin = { email, password ->
                        scope.launch {
                            isLoading = true
                            loginStatus = "Setting up your account..."
                            val res = ArthaSutraApi.passwordLogin(email, password)
                            if (res.ok) {
                                tokenStore.userId = res.json.optString("userId")
                                loginStatus = "Account ready! Tap Sign in with Google above to turn on alerts & syncing."
                                snackbar.showSnackbar("Account saved")
                            } else {
                                loginStatus = res.error
                            }
                            isLoading = false
                        }
                    },
                    onOpenUrl = onOpenCustomTab,
                )
            } else {
                when (activeOverlay) {
                    "portfolio" -> KiteSyncTab(
                        userId = userId,
                        kiteConnected = kiteConnected,
                        portfolioJson = portfolioJson,
                        isRefreshing = isRefreshing,
                        onSyncFromKite = {
                            scope.launch {
                                val ok = refreshPortfolio()
                                snackbar.showSnackbar(if (ok) "Portfolio synced" else "Could not refresh portfolio")
                            }
                        },
                        onConnectKite = onOpenCustomTab,
                        onDisconnectKite = {
                            scope.launch {
                                val r = ArthaSutraApi.logoutKite(tokenStore.accessToken)
                                if (r.ok) {
                                    kiteConnected = false
                                    refreshPortfolio()
                                    snackbar.showSnackbar("Signed out of Zerodha Kite")
                                } else {
                                    snackbar.showSnackbar("Could not sign out Kite: ${r.error}")
                                }
                            }
                        },
                        onAddHolding = { sym, qty, avg, exch, asset ->
                            scope.launch {
                                val r = ArthaSutraApi.saveHolding(tokenStore.accessToken, sym, qty, avg, exch, asset, "")
                                if (r.ok) {
                                    refreshPortfolio()
                                    snackbar.showSnackbar("Saved $sym")
                                } else {
                                    snackbar.showSnackbar("Could not save: ${r.error}")
                                }
                            }
                        },
                        onOpenUrl = onOpenExternal,
                    )
                    "profile" -> ProfileTab(
                        userId = userId,
                        connectorUrl = connectorUrl,
                        connectorPrefix = connectorPrefix,
                        alertsStatus = alertsStatus,
                        memoryJson = memoryJson,
                        kiteConnected = kiteConnected,
                        isRefreshing = isRefreshing,
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
                        fontSizeMode = fontSizeMode,
                        onFontSizeModeChange = onFontSizeModeChange,
                        openLinksInApp = openLinksInApp,
                        onToggleOpenLinksInApp = onToggleOpenLinksInApp,
                        disclaimerAcceptedAt = disclaimerAcceptedAt,
                        developerMode = developerMode,
                        onToggleDeveloperMode = { enabled ->
                            developerMode = enabled
                            tokenStore.developerMode = enabled
                        },
                        enabledAgents = enabledAgents,
                        onToggleAgent = { key, checked ->
                            val next = enabledAgents.toMutableSet().apply {
                                if (checked) add(key) else remove(key)
                            }
                            enabledAgents = next
                            tokenStore.enabledAgents = next
                        },
                        onSaveAlerts = { email, wa, tg, thr ->
                            scope.launch {
                                val r = ArthaSutraApi.configureAlerts(
                                    token = tokenStore.accessToken,
                                    emailTo = email,
                                    whatsappTo = wa,
                                    telegramChatId = tg,
                                    moveThresholdPct = thr,
                                )
                                if (r.ok) {
                                    refreshAll()
                                    snackbar.showSnackbar("Alerts saved")
                                } else {
                                    snackbar.showSnackbar("Could not save: ${r.error}")
                                }
                            }
                        },
                        onSendTestAlert = {
                            scope.launch {
                                val r = ArthaSutraApi.sendAlert(
                                    token = tokenStore.accessToken,
                                    subject = "ArthaSutra Test Alert",
                                    body = "Delivered directly to your ArthaSutra App Inbox.",
                                    channels = listOf("app"),
                                )
                                if (r.ok) {
                                    refreshAll()
                                    snackbar.showSnackbar("Test alert delivered to your App Inbox!")
                                } else {
                                    snackbar.showSnackbar("Alert failed: ${r.error}")
                                }
                            }
                        },
                        onCopyText = { label, text ->
                            onCopyText(label, text)
                            scope.launch { snackbar.showSnackbar("Copied $label") }
                        },
                        onOpenUrl = onOpenExternal,
                        onOpenNativeApp = onOpenNativeApp,
                        onRotateConnectorLink = {
                            scope.launch {
                                val r = ArthaSutraApi.rotateConnectorLink(tokenStore.accessToken)
                                if (r.ok) {
                                    val fresh = r.json.optString("connectorUrl")
                                    val pfx = r.json.optString("tokenPrefix")
                                    if (fresh.isNotBlank()) {
                                        connectorUrl = fresh
                                        tokenStore.connectorUrl = fresh
                                    }
                                    if (pfx.isNotBlank()) {
                                        connectorPrefix = pfx
                                        tokenStore.connectorPrefix = pfx
                                    }
                                    snackbar.showSnackbar("New personal link ready")
                                } else {
                                    snackbar.showSnackbar("Could not reset link: ${r.error}")
                                }
                            }
                        },
                        onRevokeConnectorLink = {
                            scope.launch {
                                val r = ArthaSutraApi.revokeConnectorLink(tokenStore.accessToken)
                                if (r.ok) {
                                    connectorUrl = ""
                                    connectorPrefix = ""
                                    tokenStore.connectorUrl = ""
                                    tokenStore.connectorPrefix = ""
                                    snackbar.showSnackbar("Personal link revoked")
                                } else {
                                    snackbar.showSnackbar("Could not revoke link: ${r.error}")
                                }
                            }
                        },
                        onRefresh = { scope.launch { refreshAll() } },
                        onSignOut = {
                            tokenStore.clearSession()
                            activeOverlay = null
                            aiChatInitialPrompt = ""
                            isLoggedIn = false
                            userId = ""
                            connectorUrl = ""
                            connectorPrefix = ""
                            aiStatusJson = JSONObject()
                            unreadAlertCount = 0
                            agentHubState = AgentHubState()
                            investorLevelJson = JSONObject()
                            investorLevelsList = emptyList()
                            gameStateJson = JSONObject()
                            marketTodayJson = JSONObject()
                            refreshingAiSource = ""
                            isRunningAgent = false
                            agentJobRunning = false
                            activeJobId = ""
                            isNotifyingResearch = false
                        },
                    )
                    "notifications" -> HistoryTab(
                        alerts = alertHistory,
                        notes = thesisNotes,
                        movers = movers,
                        unreadCount = unreadAlertCount,
                        isRefreshing = isRefreshing,
                        onRefresh = { scope.launch { refreshAll() } },
                        onMarkAllRead = {
                            scope.launch {
                                val r = ArthaSutraApi.markAlertsRead(tokenStore.accessToken)
                                if (r.ok) {
                                    unreadAlertCount = 0
                                    refreshAll()
                                    snackbar.showSnackbar("All marked read")
                                }
                            }
                        },
                        onDeleteAlert = { alertId ->
                            scope.launch {
                                val r = ArthaSutraApi.deleteAlert(tokenStore.accessToken, alertId)
                                if (r.ok) {
                                    refreshAll()
                                    snackbar.showSnackbar("Notification removed")
                                } else {
                                    snackbar.showSnackbar("Could not remove: ${r.error}")
                                }
                            }
                        },
                        onClearAllAlerts = {
                            scope.launch {
                                val r = ArthaSutraApi.clearAllAlerts(tokenStore.accessToken)
                                if (r.ok) {
                                    alertHistory = emptyList()
                                    unreadAlertCount = 0
                                    snackbar.showSnackbar("All notifications cleared")
                                } else {
                                    snackbar.showSnackbar("Could not clear: ${r.error}")
                                }
                            }
                        },
                        onAddNote = { sym, title, content ->
                            scope.launch {
                                val r = ArthaSutraApi.saveNote(tokenStore.accessToken, sym, title, content)
                                if (r.ok) {
                                    refreshAll()
                                    snackbar.showSnackbar("Note saved")
                                } else {
                                    snackbar.showSnackbar("Could not save note: ${r.error}")
                                }
                            }
                        },
                        onOpenUrl = onOpenExternal,
                    )
                    "ai_setup" -> AiHubTab(
                        aiStatusJson = aiStatusJson,
                        connectorUrl = connectorUrl,
                        connectorPrefix = connectorPrefix,
                        unreadCount = unreadAlertCount,
                        recentAlerts = alertHistory,
                        recentNotes = thesisNotes,
                        hubState = agentHubState,
                        investorLevel = investorLevelJson,
                        investorLevels = investorLevelsList,
                        isRefreshing = isRefreshing,
                        isRunningAgent = isRunningAgent,
                        agentJobRunning = agentJobRunning,
                        refreshingSource = refreshingAiSource,
                        aiVoiceGender = aiVoiceGender,
                        onAiVoiceGenderChange = onAiVoiceGenderChange,
                        onRefresh = { scope.launch { refreshAll() } },
                        onSelectInvestorLevel = { levelId, onDone ->
                            scope.launch {
                                val r = ArthaSutraApi.setInvestorLevel(tokenStore.accessToken, levelId)
                                if (r.ok) {
                                    val keyUid = userId.ifBlank { "default" }
                                    r.json.optJSONObject("level")?.let {
                                        investorLevelJson = it
                                        dataCache.putObject(keyUid, "investorLevel", it)
                                    }
                                    r.json.optJSONArray("levels")?.let {
                                        investorLevelsList = toList(it)
                                        dataCache.putArray(keyUid, "investorLevels", it)
                                    }
                                    snackbar.showSnackbar("Level updated to ${r.json.optJSONObject("level")?.optString("name").orEmpty().ifBlank { levelId }}")
                                    onDone(true, "Updated")
                                } else {
                                    snackbar.showSnackbar("Could not update level: ${r.error}")
                                    onDone(false, r.error)
                                }
                            }
                        },
                        onSaveAgentConfig = { payload, onDone ->
                            scope.launch {
                                val r = AgentRepository.saveConfig(tokenStore.accessToken, payload)
                                if (r.ok) {
                                    refreshAll()
                                    onDone(true, r.message)
                                } else {
                                    onDone(false, r.error)
                                }
                            }
                        },
                        onRecheckAgentKey = { onDone ->
                            scope.launch {
                                val r = AgentRepository.recheckKey(tokenStore.accessToken)
                                refreshAll()
                                if (r.ok) {
                                    onDone(true, r.message)
                                } else {
                                    onDone(false, r.error)
                                }
                            }
                        },
                        onDeleteAgentKey = {
                            scope.launch {
                                val r = AgentRepository.deleteKey(tokenStore.accessToken)
                                if (r.ok) refreshAll()
                                snackbar.showSnackbar(if (r.ok) r.message else r.error)
                            }
                        },
                        onRunAgentNow = {
                            triggerAsyncAgentRun()
                        },
                        onApproveExtraRuns = { extra ->
                            scope.launch {
                                val r = AgentRepository.approveUsage(tokenStore.accessToken, extraRuns = extra)
                                if (r.ok) refreshAll()
                                snackbar.showSnackbar(if (r.ok) r.message else r.error)
                            }
                        },
                        onRefreshSource = { src ->
                            scope.launch {
                                refreshingAiSource = src
                                try {
                                    val r = ArthaSutraApi.getAiStatus(tokenStore.accessToken, source = src)
                                    if (r.ok) {
                                        val updated = r.json.optJSONArray("sources")?.optJSONObject(0)
                                        if (updated != null) {
                                            val nextArr = JSONArray()
                                            val oldArr = aiStatusJson.optJSONArray("sources") ?: JSONArray()
                                            var replaced = false
                                            for (i in 0 until oldArr.length()) {
                                                val item = oldArr.optJSONObject(i) ?: continue
                                                if (item.optString("id").equals(src, true)) {
                                                    nextArr.put(updated)
                                                    replaced = true
                                                } else {
                                                    nextArr.put(item)
                                                }
                                            }
                                            if (!replaced) nextArr.put(updated)
                                            aiStatusJson = JSONObject(aiStatusJson.toString())
                                                .put("totalHits", r.json.optInt("totalHits", aiStatusJson.optInt("totalHits", 0)))
                                                .put("sources", nextArr)
                                        }
                                        snackbar.showSnackbar("${src.replaceFirstChar { it.uppercase() }} status refreshed")
                                    }
                                } finally {
                                    refreshingAiSource = ""
                                }
                            }
                        },
                        onCopyText = { label, text ->
                            onCopyText(label, text)
                            scope.launch { snackbar.showSnackbar("Copied $label") }
                        },
                        onOpenInAppTab = onOpenCustomTab,
                        onOpenExternal = onOpenExternal,
                        onOpenNativeApp = onOpenNativeApp,
                        onRotateConnectorLink = {
                            scope.launch {
                                val r = ArthaSutraApi.rotateConnectorLink(tokenStore.accessToken)
                                if (r.ok) {
                                    val fresh = r.json.optString("connectorUrl")
                                    val pfx = r.json.optString("tokenPrefix")
                                    if (fresh.isNotBlank()) {
                                        connectorUrl = fresh
                                        tokenStore.connectorUrl = fresh
                                    }
                                    if (pfx.isNotBlank()) {
                                        connectorPrefix = pfx
                                        tokenStore.connectorPrefix = pfx
                                    }
                                    snackbar.showSnackbar("New personal link ready")
                                } else {
                                    snackbar.showSnackbar("Could not reset link: ${r.error}")
                                }
                            }
                        },
                        onOpenNotifications = { activeOverlay = "notifications" },
                        onSendTestAppAlert = {
                            scope.launch {
                                val r = ArthaSutraApi.sendAlert(
                                    token = tokenStore.accessToken,
                                    subject = "AI Inbox Connected",
                                    body = "Seamless in-app alerts are live. Findings from Claude, Gemini, or ChatGPT will appear right here.",
                                    channels = listOf("app"),
                                )
                                if (r.ok) {
                                    refreshAll()
                                    snackbar.showSnackbar("Delivered to your App Inbox!")
                                } else {
                                    snackbar.showSnackbar("Could not send: ${r.error}")
                                }
                            }
                        },
                    )
                    else -> HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 4,
                    ) { page ->
                        val exhaustedProviders = remember(agentHubState.provider, agentHubState.usage) {
                            if (agentHubState.usage.approvalRequired || agentHubState.usage.remainingToday == 0) {
                                val p = agentHubState.provider.trim().lowercase()
                                if (p.isNotBlank()) setOf(p) else emptySet()
                            } else {
                                emptySet()
                            }
                        }
                        when (page) {
                            2 -> GoalsTab(
                                hubState = agentHubState,
                                isRefreshing = isRefreshing,
                                isRunningAgent = isRunningAgent,
                                isNotifying = isNotifyingResearch,
                                onRefresh = { scope.launch { refreshAll() } },
                                onAddGoal = { payload ->
                                    scope.launch {
                                        val r = AgentRepository.addGoal(tokenStore.accessToken, payload)
                                        if (r.ok) refreshAll()
                                        snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                    }
                                },
                                onDeleteGoal = { gid ->
                                    scope.launch {
                                        val r = AgentRepository.deleteGoal(tokenStore.accessToken, gid)
                                        if (r.ok) refreshAll()
                                        snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                    }
                                },
                                onSuggestionFeedback = { sid, status ->
                                    scope.launch {
                                        val r = AgentRepository.sendFeedback(tokenStore.accessToken, sid, status)
                                        if (r.ok) refreshAll()
                                        snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                    }
                                },
                                onSaveAgentConfig = { payload, onDone ->
                                    scope.launch {
                                        val r = AgentRepository.saveConfig(tokenStore.accessToken, payload)
                                        if (r.ok) {
                                            refreshAll()
                                            onDone(true, r.message)
                                        } else {
                                            onDone(false, r.error)
                                        }
                                    }
                                },
                                onRecheckAgentKey = { onDone ->
                                    scope.launch {
                                        val r = AgentRepository.recheckKey(tokenStore.accessToken)
                                        refreshAll()
                                        if (r.ok) {
                                            onDone(true, r.message)
                                        } else {
                                            onDone(false, r.error)
                                        }
                                    }
                                },
                                onDeleteAgentKey = {
                                    scope.launch {
                                        val r = AgentRepository.deleteKey(tokenStore.accessToken)
                                        if (r.ok) refreshAll()
                                        snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                    }
                                },
                                onToggleGoal = { goalId, active, cadence ->
                                    scope.launch {
                                        val r = AgentRepository.toggleGoal(tokenStore.accessToken, goalId, active = active, cadence = cadence)
                                        if (r.ok) refreshAll()
                                        snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                    }
                                },
                                onApproveExtraRuns = { extra ->
                                    scope.launch {
                                        val r = AgentRepository.approveUsage(tokenStore.accessToken, extraRuns = extra)
                                        if (r.ok) refreshAll()
                                        snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                    }
                                },
                                onSendAgentMessage = { target, text, onDone ->
                                    scope.launch {
                                        val r = AgentRepository.sendMessage(tokenStore.accessToken, target, text)
                                        if (r.ok) refreshAll()
                                        onDone(r.ok, if (r.ok) r.message else r.error)
                                    }
                                },
                                onToggleAllAgents = { enabled ->
                                    scope.launch {
                                        val r = AgentRepository.setMasterEnabled(tokenStore.accessToken, enabled)
                                        if (r.ok) refreshAll()
                                        snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                    }
                                },
                                onToggleSingleAgent = { agentId, paused ->
                                    scope.launch {
                                        val r = AgentRepository.setAgentPaused(tokenStore.accessToken, agentId, paused)
                                        if (r.ok) refreshAll()
                                        snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                    }
                                },
                                onRunAgentNow = {
                                    triggerAsyncAgentRun()
                                },
                                onNotifyAllResearch = {
                                    scope.launch {
                                        isNotifyingResearch = true
                                        try {
                                            val r = AgentRepository.notifyResearch(tokenStore.accessToken, includeSaved = true)
                                            if (r.ok) refreshAll()
                                            snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                        } finally {
                                            isNotifyingResearch = false
                                        }
                                    }
                                },
                                onNotifySingleResearch = { sid ->
                                    scope.launch {
                                        val r = AgentRepository.notifyResearch(tokenStore.accessToken, suggestionId = sid)
                                        if (r.ok) refreshAll()
                                        snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                    }
                                },
                                onOpenUrl = onOpenExternal,
                                onOpenAiSetupTab = { activeOverlay = "ai_setup" },
                            )
                            4 -> MarketTab(
                                marketJson = marketTodayJson,
                                isRefreshing = isRefreshing,
                                onRefresh = {
                                    scope.launch { refreshMarket() }
                                },
                                onOpenUrl = onOpenCustomTab,
                            )
                            0 -> {
                                val mcpConnected = remember(aiStatusJson) {
                                    val arr = aiStatusJson.optJSONArray("sources") ?: JSONArray()
                                    (0 until arr.length()).any { idx ->
                                        arr.optJSONObject(idx)?.optBoolean("connected", false) == true
                                    }
                                }
                                PlaygroundTab(
                                    simulationJson = simulationJson,
                                    agentSuggestions = agentHubState.suggestions,
                                    gameStateJson = gameStateJson,
                                    investorLevelJson = investorLevelJson,
                                    mcpConnected = mcpConnected,
                                    quizStore = quizStore,
                                isRefreshing = isRefreshing,
                                onRefresh = {
                                    scope.launch { refreshPlayground() }
                                },
                                onSyncGameProgress = {
                                    scope.launch { syncGameProgressSilently() }
                                },
                                onPrefetchGame = {
                                    scope.launch {
                                        runCatching { ArthaSutraApi.prefetchGame(tokenStore.accessToken) }
                                    }
                                },
                                onOpenAiSetupTab = {
                                    activeOverlay = "ai_setup"
                                },
                                onOpenAiChat = { prompt ->
                                    aiChatInitialPrompt = prompt
                                    scope.launch { pagerState.animateScrollToPage(1) }
                                },
                                onStartGame = { topic, newSession, onDone ->
                                    scope.launch {
                                        val r = ArthaSutraApi.startGame(
                                            tokenStore.accessToken,
                                            topic = topic,
                                            useAi = false,
                                            newSession = newSession,
                                        )
                                        if (r.ok) {
                                            gameStateJson = r.json
                                            dataCache.putObject(userId.ifBlank { "default" }, "gameState", r.json)
                                            r.json.optJSONObject("level")?.let { investorLevelJson = it }
                                            onDone(true, r.json, "")
                                            scope.launch {
                                                runCatching { ArthaSutraApi.prefetchGame(tokenStore.accessToken) }
                                            }
                                        } else {
                                            onDone(false, JSONObject(), r.error.ifBlank { "Could not start game" })
                                        }
                                    }
                                },
                                onAnswerGame = { optId, msg, onDone ->
                                    scope.launch {
                                        val r = ArthaSutraApi.answerGame(
                                            tokenStore.accessToken,
                                            optionId = optId,
                                            message = msg,
                                            useAi = false,
                                        )
                                        if (r.ok) {
                                            gameStateJson = r.json
                                            dataCache.putObject(userId.ifBlank { "default" }, "gameState", r.json)
                                            r.json.optJSONObject("level")?.let { investorLevelJson = it }
                                            onDone(true, r.json, "")
                                        } else {
                                            onDone(false, JSONObject(), r.error.ifBlank { "Could not submit move" })
                                        }
                                    }
                                },
                                onResetGame = { onDone ->
                                    scope.launch {
                                        val r = ArthaSutraApi.resetGame(tokenStore.accessToken)
                                        if (r.ok) {
                                            gameStateJson = r.json
                                            dataCache.putObject(userId.ifBlank { "default" }, "gameState", r.json)
                                            onDone(true, r.json, "")
                                        } else {
                                            onDone(false, JSONObject(), r.error.ifBlank { "Could not reset game" })
                                        }
                                    }
                                },
                                onSearchInstruments = { q, type ->
                                    val r = ArthaSutraApi.searchInstruments(tokenStore.accessToken, q, type)
                                    if (r.ok) toList(r.json.optJSONArray("results")) else emptyList()
                                },
                                onSetCapital = { newCap, onDone ->
                                    scope.launch {
                                        val r = ArthaSutraApi.setSimulationCapital(tokenStore.accessToken, newCap)
                                        if (r.ok) {
                                            val simObj = r.json.optJSONObject("simulation") ?: JSONObject()
                                            simulationJson = simObj
                                            dataCache.putObject(userId.ifBlank { "default" }, "simulation", simObj)
                                            onDone(true, r.json.optString("message").ifBlank { "Capital updated!" })
                                        } else {
                                            onDone(false, r.error.ifBlank { "Could not update capital" })
                                        }
                                    }
                                },
                                onTrade = { req, onDone ->
                                    val keyUid = userId.ifBlank { "default" }
                                    val prevSim = runCatching { JSONObject(simulationJson.toString()) }.getOrElse { JSONObject() }
                                    val optSim = runCatching {
                                        val sim = JSONObject(prevSim.toString())
                                        val startingCash = sim.optDouble("startingCash", 1_000_000.0)
                                        var cash = sim.optDouble("cash", startingCash)
                                        val oldArr = sim.optJSONArray("positions") ?: JSONArray()
                                        val reqIsMf = req.assetType.equals("MF", true) || req.exchange.equals("AMFI", true)
                                        val reqExch = req.exchange.ifBlank { if (reqIsMf) "AMFI" else "NSE" }.uppercase()
                                        val reqSym = req.symbol.trim().uppercase()
                                        val reqMode = req.orderMode.ifBlank { if (reqIsMf) "lumpsum" else "delivery" }.lowercase()
                                        val reqScheme = req.schemeCode.trim()
                                        val reqKey = if (reqIsMf && reqScheme.isNotBlank()) "MF:$reqScheme" else "$reqExch:$reqSym:$reqMode"

                                        fun canonKeyOf(p: JSONObject): String {
                                            val explicit = p.optString("positionKey").trim()
                                            if (explicit.isNotBlank()) return explicit
                                            val pIsMf = p.optString("assetType").equals("MF", true) || p.optString("exchange").equals("AMFI", true)
                                            val pScheme = p.optString("schemeCode").trim()
                                            if (pIsMf && pScheme.isNotBlank()) return "MF:$pScheme"
                                            return "${p.optString("exchange", "NSE").uppercase()}:${p.optString("symbol").trim().uppercase()}:${p.optString("orderMode", "delivery").lowercase()}"
                                        }

                                        val newArr = JSONArray()
                                        var matched = false
                                        val isBuy = req.side.equals("buy", true)

                                        for (i in 0 until oldArr.length()) {
                                            val p = JSONObject(oldArr.optJSONObject(i)?.toString() ?: "{}")
                                            if (canonKeyOf(p) == reqKey) {
                                                matched = true
                                                val oldQty = p.optDouble("quantity", 0.0)
                                                val oldAvg = p.optDouble("avgPrice", 0.0)
                                                val oldLast = p.optDouble("lastPrice", oldAvg)
                                                val unitPrice = req.price.takeIf { it > 0.0 } ?: oldLast.takeIf { it > 0.0 } ?: oldAvg
                                                val oldInv = p.optDouble("invested", oldQty * oldAvg)
                                                val oldVal = p.optDouble("currentValue", oldQty * unitPrice)
                                                val tradeQty = when {
                                                    req.quantity > 0.0 -> req.quantity
                                                    req.amount > 0.0 && unitPrice > 0.0 -> req.amount / unitPrice
                                                    else -> 0.0
                                                }
                                                val tradeAmt = if (req.amount > 0.0) req.amount else tradeQty * unitPrice
                                                if (isBuy) {
                                                    val newQty = oldQty + tradeQty
                                                    val newInv = oldInv + tradeAmt
                                                    val newAvg = if (newQty > 0.0) newInv / newQty else unitPrice
                                                    val newVal = newQty * (if (unitPrice > 0.0) unitPrice else newAvg)
                                                    val newPnl = newVal - newInv
                                                    val newPnlPct = if (newInv > 0.0) (newPnl / newInv) * 100.0 else 0.0
                                                    cash = (cash - tradeAmt).coerceAtLeast(0.0)
                                                    p.put("quantity", newQty)
                                                    p.put("avgPrice", newAvg)
                                                    p.put("lastPrice", unitPrice)
                                                    p.put("invested", newInv)
                                                    p.put("currentValue", newVal)
                                                    p.put("pnl", newPnl)
                                                    p.put("pnlPct", newPnlPct)
                                                    newArr.put(p)
                                                } else {
                                                    val sellQty = tradeQty.coerceAtMost(oldQty)
                                                    val sellProceeds = if (req.amount > 0.0 && req.quantity <= 0.0) req.amount.coerceAtMost(oldVal) else sellQty * unitPrice
                                                    val newQty = oldQty - sellQty
                                                    cash += sellProceeds
                                                    if (newQty > 0.0001) {
                                                        val newInv = oldAvg * newQty
                                                        val newVal = newQty * unitPrice
                                                        val newPnl = newVal - newInv
                                                        val newPnlPct = if (newInv > 0.0) (newPnl / newInv) * 100.0 else 0.0
                                                        p.put("quantity", newQty)
                                                        p.put("invested", newInv)
                                                        p.put("currentValue", newVal)
                                                        p.put("pnl", newPnl)
                                                        p.put("pnlPct", newPnlPct)
                                                        newArr.put(p)
                                                    }
                                                }
                                            } else {
                                                newArr.put(p)
                                            }
                                        }

                                        if (!matched && isBuy) {
                                            val unitPrice = req.price.takeIf { it > 0.0 } ?: 0.0
                                            val tradeQty = when {
                                                req.quantity > 0.0 -> req.quantity
                                                req.amount > 0.0 && unitPrice > 0.0 -> req.amount / unitPrice
                                                else -> 0.0
                                            }
                                            val tradeAmt = if (req.amount > 0.0) req.amount else tradeQty * unitPrice
                                            if (tradeQty > 0.0) {
                                                cash = (cash - tradeAmt).coerceAtLeast(0.0)
                                                val created = JSONObject()
                                                    .put("positionKey", reqKey)
                                                    .put("symbol", reqSym)
                                                    .put("displayName", req.displayName.ifBlank { reqSym })
                                                    .put("exchange", reqExch)
                                                    .put("assetType", req.assetType.ifBlank { if (reqIsMf) "MF" else "EQ" }.uppercase())
                                                    .put("orderMode", reqMode)
                                                    .put("quantity", tradeQty)
                                                    .put("avgPrice", if (tradeQty > 0.0) tradeAmt / tradeQty else unitPrice)
                                                    .put("lastPrice", unitPrice)
                                                    .put("invested", tradeAmt)
                                                    .put("currentValue", tradeQty * unitPrice)
                                                    .put("pnl", (tradeQty * unitPrice) - tradeAmt)
                                                    .put("pnlPct", 0.0)
                                                    .put("schemeCode", reqScheme)
                                                    .put("fundHouse", req.fundHouse)
                                                newArr.put(created)
                                            }
                                        }

                                        var totalInv = 0.0
                                        var totalPosVal = 0.0
                                        for (i in 0 until newArr.length()) {
                                            val p = newArr.optJSONObject(i) ?: continue
                                            totalInv += p.optDouble("invested", 0.0)
                                            totalPosVal += p.optDouble("currentValue", 0.0)
                                        }
                                        val totalCurVal = cash + totalPosVal
                                        val totalPnl = totalPosVal - totalInv
                                        val totalRetPct = if (startingCash > 0.0) ((totalCurVal - startingCash) / startingCash) * 100.0 else 0.0
                                        sim.put("cash", cash)
                                        sim.put("positions", newArr)
                                        sim.put("totalInvested", totalInv)
                                        sim.put("totalCurrentValue", totalCurVal)
                                        sim.put("totalPnl", totalPnl)
                                        sim.put("totalReturnPct", totalRetPct)
                                        sim
                                    }.getOrNull()

                                    if (optSim != null) {
                                        simulationJson = optSim
                                        dataCache.putObject(keyUid, "simulation", optSim)
                                    }
                                    onDone(true, "")
                                    pendingSimTrades += 1

                                    scope.launch {
                                        val r = ArthaSutraApi.placeSimulationTrade(
                                            token = tokenStore.accessToken,
                                            symbol = req.symbol,
                                            side = req.side,
                                            quantity = req.quantity,
                                            price = req.price,
                                            exchange = req.exchange,
                                            orderMode = req.orderMode,
                                            assetType = req.assetType,
                                            displayName = req.displayName,
                                            amount = req.amount,
                                            schemeCode = req.schemeCode,
                                            fundHouse = req.fundHouse,
                                        )
                                        pendingSimTrades = (pendingSimTrades - 1).coerceAtLeast(0)
                                        if (r.ok) {
                                            val simObj = r.json.optJSONObject("simulation") ?: JSONObject()
                                            if (pendingSimTrades == 0) {
                                                simulationJson = simObj
                                                dataCache.putObject(keyUid, "simulation", simObj)
                                            }
                                        } else {
                                            simulationJson = prevSim
                                            dataCache.putObject(keyUid, "simulation", prevSim)
                                            snackbar.showSnackbar(r.error.ifBlank { "Trade failed — reverted" })
                                        }
                                    }
                                },
                                onReset = { newCap, onDone ->
                                    scope.launch {
                                        val r = ArthaSutraApi.resetSimulation(tokenStore.accessToken, newCap)
                                        if (r.ok) {
                                            val simObj = r.json.optJSONObject("simulation") ?: JSONObject()
                                            simulationJson = simObj
                                            dataCache.putObject(userId.ifBlank { "default" }, "simulation", simObj)
                                            onDone(true, r.json.optString("message").ifBlank { "Playground reset!" })
                                        } else {
                                            onDone(false, r.error.ifBlank { "Reset failed" })
                                        }
                                    }
                                },
                                onCopyPrompt = { label, text ->
                                    onCopyText(label, text)
                                    scope.launch { snackbar.showSnackbar("Copied $label — paste into Gemini, Claude or ChatGPT") }
                                },
                                onOpenUrl = onOpenExternal,
                            )
                            }
                            1 -> AiChatScreen(
                                initialPrompt = aiChatInitialPrompt,
                                activeProvider = agentHubState.provider,
                                activeModelId = agentHubState.modelId,
                                availableModels = agentHubState.models,
                                exhaustedProviders = exhaustedProviders,
                                runsToday = agentHubState.usage.runsToday,
                                dailyQuotaLimit = agentHubState.usage.effectiveDailyLimit,
                                remainingToday = agentHubState.usage.remainingToday,
                                approvalRequired = agentHubState.usage.approvalRequired,
                                voiceGender = aiVoiceGender,
                                onConsumeInitialPrompt = { aiChatInitialPrompt = "" },
                                onSelectModel = { provider, modelId ->
                                    agentHubState = agentHubState.copy(provider = provider, modelId = modelId)
                                    scope.launch {
                                        val payload = JSONObject()
                                            .put("provider", provider)
                                            .put("modelId", modelId)
                                        val r = AgentRepository.saveConfig(tokenStore.accessToken, payload)
                                        if (r.ok) {
                                            snackbar.showSnackbar("Model switched to $modelId")
                                        }
                                    }
                                },
                                onSendMessage = { prompt ->
                                    val r = ArthaSutraApi.sendChatMessage(
                                        token = tokenStore.accessToken,
                                        message = prompt,
                                        provider = agentHubState.provider,
                                        modelId = agentHubState.modelId,
                                    )
                                    if (r.ok) {
                                        val rawReply = r.json.optString("reply")
                                            .ifBlank { r.json.optString("response") }
                                            .ifBlank { r.json.optString("message") }
                                            .ifBlank { r.json.optString("text") }
                                            .trim()
                                        val cleanReply = when {
                                            rawReply.isBlank() -> "Updated! Ask a follow-up or check your Goals tab."
                                            rawReply.startsWith("{") || rawReply.startsWith("[") -> "I couldn't format that response properly. Please try asking again in a simpler way."
                                            else -> rawReply
                                        }
                                        val nextArr = r.json.optJSONArray("suggestedNextQuestions")
                                        val nextQuestions = if (nextArr != null) {
                                            (0 until nextArr.length())
                                                .mapNotNull { idx -> nextArr.optString(idx).trim().takeIf { it.isNotBlank() } }
                                                .distinct()
                                                .take(4)
                                        } else {
                                            emptyList()
                                        }
                                        val source = r.json.optString("source").trim().lowercase()
                                        val modelUsed = r.json.optString("modelUsed").trim()
                                        ChatReplyResult(
                                            ok = true,
                                            reply = cleanReply,
                                            nextQuestions = nextQuestions,
                                            source = source,
                                            modelUsed = modelUsed,
                                        )
                                    } else {
                                        ChatReplyResult(
                                            ok = false,
                                            reply = r.error.ifBlank { "Could not reach AI. Check your API key in AI Setup." },
                                        )
                                    }
                                },
                                onCopyPrompt = { label, text ->
                                    onCopyText(label, text)
                                    scope.launch { snackbar.showSnackbar("Copied $label") }
                                },
                                onOpenAiSetup = { activeOverlay = "ai_setup" },
                            )
                            3 -> WatchlistTab(
                                items = watchlistItems,
                                isRefreshing = isRefreshing,
                                onRefresh = { scope.launch { refreshWatchlist() } },
                                onAddStock = { sym, exch, buy, sell, note, prio ->
                                    scope.launch {
                                        val r = ArthaSutraApi.addWatchlist(tokenStore.accessToken, sym, exch, buy, sell, note, priority = prio)
                                        if (r.ok) {
                                            refreshWatchlist()
                                            snackbar.showSnackbar("Added $sym")
                                        } else {
                                            snackbar.showSnackbar("Could not add: ${r.error}")
                                        }
                                    }
                                },
                                onRemoveStock = { sym ->
                                    scope.launch {
                                        val r = ArthaSutraApi.removeWatchlist(tokenStore.accessToken, sym)
                                        if (r.ok) {
                                            refreshWatchlist()
                                            snackbar.showSnackbar("Removed $sym")
                                        } else {
                                            snackbar.showSnackbar("Could not remove: ${r.error}")
                                        }
                                    }
                                },
                                onSearchInstruments = { q, type ->
                                    val r = ArthaSutraApi.searchInstruments(tokenStore.accessToken, q, type)
                                    if (r.ok) toList(r.json.optJSONArray("results")) else emptyList()
                                },
                                onOpenUrl = onOpenExternal,
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAiOnboardingDialog && isLoggedIn) {
        AlertDialog(
            onDismissRequest = {
                tokenStore.aiOnboardingShown = true
                showAiOnboardingDialog = false
            },
            shape = RoundedCornerShape(26.dp),
            title = {
                Text(
                    "Set up AI to unlock full power",
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    "Connect a free Gemini/OpenAI/Claude key once to enable Live Research Agents & custom insights. You can still play the 500-scenario quiz & MCP Chat for free anytime.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        tokenStore.aiOnboardingShown = true
                        showAiOnboardingDialog = false
                        activeOverlay = "ai_setup"
                    },
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text("Set Up AI →", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        tokenStore.aiOnboardingShown = true
                        showAiOnboardingDialog = false
                    },
                ) {
                    Text("Skip for now")
                }
            },
        )
    }

    if (showLoginThemeSheet && !isLoggedIn) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showLoginThemeSheet = false },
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
                Text(
                    "Appearance",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                ThemeModeSelector(
                    themeMode = themeMode,
                    onSelect = onThemeModeChange,
                )
            }
        }
    }
}
