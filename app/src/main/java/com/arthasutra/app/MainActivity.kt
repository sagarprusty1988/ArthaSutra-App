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
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.arthasutra.app.data.AgentHubState
import com.arthasutra.app.data.AgentRepository
import com.arthasutra.app.data.AiConnectorLinks
import com.arthasutra.app.data.ArthaSutraApi
import com.arthasutra.app.data.TokenStore
import com.arthasutra.app.security.AppCheckManager
import com.arthasutra.app.ui.AiHubTab
import com.arthasutra.app.ui.GoalsTab
import com.arthasutra.app.ui.HistoryTab
import com.arthasutra.app.ui.KiteSyncTab
import com.arthasutra.app.ui.LoginScreen
import com.arthasutra.app.ui.MarketTab
import com.arthasutra.app.ui.ProfileTab
import com.arthasutra.app.ui.ThemeModeSelector
import com.arthasutra.app.ui.WatchlistTab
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
            var openLinksInApp by remember { mutableStateOf(tokenStore.openLinksInApp) }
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

            MaterialTheme(colorScheme = colorScheme) {
                ArthaSutraRoot(
                    tokenStore = tokenStore,
                    themeMode = themeMode,
                    onThemeModeChange = { next ->
                        themeMode = next
                        tokenStore.themeMode = next
                    },
                    openLinksInApp = openLinksInApp,
                    onToggleOpenLinksInApp = { enabled ->
                        openLinksInApp = enabled
                        tokenStore.openLinksInApp = enabled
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
    openLinksInApp: Boolean,
    onToggleOpenLinksInApp: (Boolean) -> Unit,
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
    var activeOverlay by remember { mutableStateOf<String?>(null) } // "profile" | "notifications" | null
    var userId by remember { mutableStateOf(tokenStore.userId) }
    var developerMode by remember { mutableStateOf(tokenStore.developerMode) }
    var enabledAgents by remember { mutableStateOf(tokenStore.enabledAgents) }
    var disclaimerAccepted by remember { mutableStateOf(tokenStore.disclaimerAccepted) }
    var disclaimerAcceptedAt by remember { mutableStateOf(tokenStore.disclaimerAcceptedAt) }
    var connectorUrl by remember { mutableStateOf(tokenStore.connectorUrl) }
    var connectorPrefix by remember { mutableStateOf(tokenStore.connectorPrefix) }
    var showLoginThemeSheet by remember { mutableStateOf(false) }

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
    var isRunningAgent by remember { mutableStateOf(false) }
    var isNotifyingResearch by remember { mutableStateOf(false) }
    var kiteConnected by remember { mutableStateOf(false) }

    fun toList(arr: JSONArray?): List<JSONObject> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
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

    suspend fun refreshAll(): Boolean {
        val tok = tokenStore.accessToken
        if (tok.isBlank()) return false
        isRefreshing = true
        return try {
            syncDisclaimerIfNeeded(tok)
            syncConnectorLink(tok)
            val stRes = ArthaSutraApi.getAlertsStatus(tok)
            if (stRes.ok) {
                alertsStatus = stRes.json
                val uid = stRes.json.optString("userId")
                if (uid.isNotBlank()) {
                    userId = uid
                    tokenStore.userId = uid
                }
            }
            val aiRes = ArthaSutraApi.getAiStatus(tok)
            if (aiRes.ok) aiStatusJson = aiRes.json

            val memRes = ArthaSutraApi.getUserMemory(tok)
            if (memRes.ok) memoryJson = memRes.json

            val wlRes = ArthaSutraApi.listWatchlist(tok)
            if (wlRes.ok) watchlistItems = toList(wlRes.json.optJSONArray("items"))

            val pfRes = ArthaSutraApi.getPortfolio(tok)
            if (pfRes.ok) {
                portfolioJson = pfRes.json
                kiteConnected = pfRes.json.optBoolean("kiteConnected", false)
            }

            val histRes = ArthaSutraApi.getAlertsHistory(tok)
            if (histRes.ok) {
                val parsed = toList(histRes.json.optJSONArray("alerts"))
                alertHistory = parsed
                unreadAlertCount = histRes.json.optInt("unreadCount", parsed.count { !it.optBoolean("isRead", true) })
            }

            val notesRes = ArthaSutraApi.searchNotes(tok)
            if (notesRes.ok) thesisNotes = toList(notesRes.json.optJSONArray("notes"))

            val anRes = ArthaSutraApi.analyzePortfolio(tok)
            if (anRes.ok) movers = toList(anRes.json.optJSONArray("movers"))

            val mktRes = ArthaSutraApi.getMarketToday(tok)
            if (mktRes.ok) marketTodayJson = mktRes.json

            val hubRes = AgentRepository.fetchHubState(tok, previous = agentHubState)
            if (hubRes.ok && hubRes.data != null) {
                agentHubState = hubRes.data
            }

            stRes.ok || wlRes.ok || pfRes.ok || aiRes.ok || hubRes.ok || mktRes.ok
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

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            refreshAll()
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
                                    else -> when (pagerState.currentPage) {
                                        0 -> "Goals & Agents"
                                        1 -> "Today's Market"
                                        2 -> "Talk to AI"
                                        3 -> "Watchlist"
                                        else -> "Portfolio"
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
                        selected = pagerState.currentPage == 1,
                        onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                        icon = { Icon(Icons.AutoMirrored.Rounded.ShowChart, contentDescription = "Market") },
                        label = { Text("Market", maxLines = 1) },
                    )
                    NavigationBarItem(
                        selected = pagerState.currentPage == 2,
                        onClick = { scope.launch { pagerState.animateScrollToPage(2) } },
                        icon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = "Talk to AI") },
                        label = { Text("AI", maxLines = 1) },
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
                        icon = { Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = "Portfolio") },
                        label = { Text("Portfolio", maxLines = 1) },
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
                            isLoggedIn = false
                            userId = ""
                            connectorUrl = ""
                            connectorPrefix = ""
                            aiStatusJson = JSONObject()
                            unreadAlertCount = 0
                            agentHubState = AgentHubState()
                            marketTodayJson = JSONObject()
                            refreshingAiSource = ""
                            isRunningAgent = false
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
                    else -> HorizontalPager(state = pagerState) { page ->
                        when (page) {
                            0 -> GoalsTab(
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
                                    scope.launch {
                                        isRunningAgent = true
                                        try {
                                            val r = AgentRepository.runNow(tokenStore.accessToken)
                                            if (r.ok) refreshAll()
                                            snackbar.showSnackbar(if (r.ok) r.message else r.error)
                                        } finally {
                                            isRunningAgent = false
                                        }
                                    }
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
                            )
                            1 -> MarketTab(
                                marketJson = marketTodayJson,
                                isRefreshing = isRefreshing,
                                onRefresh = {
                                    scope.launch {
                                        val r = ArthaSutraApi.getMarketToday(tokenStore.accessToken)
                                        if (r.ok) marketTodayJson = r.json
                                    }
                                },
                                onOpenUrl = onOpenCustomTab,
                            )
                            2 -> AiHubTab(
                                aiStatusJson = aiStatusJson,
                                connectorUrl = connectorUrl,
                                connectorPrefix = connectorPrefix,
                                unreadCount = unreadAlertCount,
                                recentAlerts = alertHistory,
                                recentNotes = thesisNotes,
                                isRefreshing = isRefreshing,
                                refreshingSource = refreshingAiSource,
                                onRefresh = { scope.launch { refreshAll() } },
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
                            3 -> WatchlistTab(
                                items = watchlistItems,
                                isRefreshing = isRefreshing,
                                onRefresh = { scope.launch { refreshAll() } },
                                onAddStock = { sym, exch, buy, sell, note, prio ->
                                    scope.launch {
                                        val r = ArthaSutraApi.addWatchlist(tokenStore.accessToken, sym, exch, buy, sell, note, priority = prio)
                                        if (r.ok) {
                                            refreshAll()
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
                                            refreshAll()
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
                            else -> KiteSyncTab(
                                userId = userId,
                                kiteConnected = kiteConnected,
                                portfolioJson = portfolioJson,
                                isRefreshing = isRefreshing,
                                onSyncFromKite = {
                                    scope.launch {
                                        val ok = refreshAll()
                                        snackbar.showSnackbar(if (ok) "Up to date" else "Could not refresh right now")
                                    }
                                },
                                onConnectKite = onOpenCustomTab,
                                onAddHolding = { sym, qty, avg, exch, asset ->
                                    scope.launch {
                                        val r = ArthaSutraApi.saveHolding(tokenStore.accessToken, sym, qty, avg, exch, asset, "")
                                        if (r.ok) {
                                            refreshAll()
                                            snackbar.showSnackbar("Saved $sym")
                                        } else {
                                            snackbar.showSnackbar("Could not save: ${r.error}")
                                        }
                                    }
                                },
                                onOpenUrl = onOpenExternal,
                            )
                        }
                    }
                }
            }
        }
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
