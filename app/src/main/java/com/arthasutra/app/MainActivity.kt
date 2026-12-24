package com.arthasutra.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.arthasutra.app.data.ArthaSutraApi
import com.arthasutra.app.data.TokenStore
import com.arthasutra.app.ui.HistoryTab
import com.arthasutra.app.ui.KiteSyncTab
import com.arthasutra.app.ui.LoginScreen
import com.arthasutra.app.ui.ProfileTab
import com.arthasutra.app.ui.WatchlistTab
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    private lateinit var tokenStore: TokenStore
    private var pendingOAuthUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tokenStore = TokenStore(applicationContext)
        pendingOAuthUri = intent?.data

        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                ArthaSutraRoot(
                    tokenStore = tokenStore,
                    pendingOAuthUri = pendingOAuthUri,
                    onClearPendingUri = { pendingOAuthUri = null },
                    onOpenCustomTab = { url -> openCustomTab(url) },
                    onOpenExternal = { url -> openExternal(url) },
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
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }

    private fun copyToClipboard(label: String, text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArthaSutraRoot(
    tokenStore: TokenStore,
    pendingOAuthUri: Uri?,
    onClearPendingUri: () -> Unit,
    onOpenCustomTab: (String) -> Unit,
    onOpenExternal: (String) -> Unit,
    onCopyText: (String, String) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var isLoggedIn by remember { mutableStateOf(tokenStore.isLoggedIn()) }
    var isLoading by remember { mutableStateOf(false) }
    var loginStatus by remember { mutableStateOf("") }
    var selectedTab by remember { mutableIntStateOf(0) }

    var userId by remember { mutableStateOf(tokenStore.userId) }
    var alertsStatus by remember { mutableStateOf(JSONObject()) }
    var memoryJson by remember { mutableStateOf(JSONObject()) }
    var watchlistItems by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var alertHistory by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var thesisNotes by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var movers by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var portfolioJson by remember { mutableStateOf(JSONObject()) }
    var kiteConnected by remember { mutableStateOf(false) }
    var enabledAgents by remember { mutableStateOf(tokenStore.enabledAgents) }
    var developerMode by remember { mutableStateOf(tokenStore.developerMode) }

    fun toList(arr: JSONArray?): List<JSONObject> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { arr.optJSONObject(it) }
    }

    suspend fun refreshAll() {
        val tok = tokenStore.accessToken
        if (tok.isBlank()) return
        val stRes = ArthaSutraApi.getAlertsStatus(tok)
        if (stRes.ok) {
            alertsStatus = stRes.json
            val uid = stRes.json.optString("userId")
            if (uid.isNotBlank()) {
                userId = uid
                tokenStore.userId = uid
            }
        }
        val memRes = ArthaSutraApi.getUserMemory(tok)
        if (memRes.ok) memoryJson = memRes.json

        val wlRes = ArthaSutraApi.listWatchlist(tok)
        if (wlRes.ok) watchlistItems = toList(wlRes.json.optJSONArray("items"))

        val pfRes = ArthaSutraApi.getPortfolio(tok)
        if (pfRes.ok) {
            portfolioJson = pfRes.json
            kiteConnected = pfRes.json.optBoolean("kiteConnected", false)
        }

        val cfgRes = ArthaSutraApi.configureAlerts(tok)
        if (cfgRes.ok) alertHistory = toList(cfgRes.json.optJSONArray("recentAlerts"))

        val notesRes = ArthaSutraApi.searchNotes(tok)
        if (notesRes.ok) thesisNotes = toList(notesRes.json.optJSONArray("notes"))

        val anRes = ArthaSutraApi.analyzePortfolio(tok)
        if (anRes.ok) movers = toList(anRes.json.optJSONArray("movers"))
    }

    // Handle OAuth PKCE redirect: arthasutra://oauth/callback?code=...&state=...
    LaunchedEffect(pendingOAuthUri) {
        val uri = pendingOAuthUri ?: return@LaunchedEffect
        onClearPendingUri()
        if (uri.scheme == "arthasutra" && uri.host == "oauth") {
            val code = uri.getQueryParameter("code").orEmpty()
            val error = uri.getQueryParameter("error").orEmpty()
            if (error.isNotBlank()) {
                loginStatus = "Google sign-in cancelled: $error"
                return@LaunchedEffect
            }
            if (code.isNotBlank()) {
                isLoading = true
                loginStatus = "Fetching Bearer token..."
                val ex = ArthaSutraApi.exchangeOAuthCode(code, tokenStore.pkceVerifier)
                val tok = ex.json.optString("access_token")
                if (ex.ok && tok.isNotBlank()) {
                    tokenStore.accessToken = tok
                    isLoggedIn = true
                    loginStatus = ""
                    refreshAll()
                } else {
                    loginStatus = "Token exchange failed: ${ex.error}"
                }
                isLoading = false
            }
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            refreshAll()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (isLoggedIn) {
                TopAppBar(title = { Text("ArthaSutra") })
            }
        },
        bottomBar = {
            if (isLoggedIn) {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.Bookmark, contentDescription = "Watchlist") },
                        label = { Text("Watchlist") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Default.History, contentDescription = "History") },
                        label = { Text("History") },
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Default.Sync, contentDescription = "Kite Sync") },
                        label = { Text("Kite Sync") },
                    )
                }
            }
        },
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            if (!isLoggedIn) {
                LoginScreen(
                    isLoading = isLoading,
                    statusMessage = loginStatus,
                    onGoogleSignIn = {
                        val authUrl = ArthaSutraApi.generatePkceAuthorizeUrl(tokenStore)
                        onOpenCustomTab(authUrl)
                    },
                    onPasswordLogin = { email, password ->
                        scope.launch {
                            isLoading = true
                            loginStatus = "Signing in..."
                            val res = ArthaSutraApi.passwordLogin(email, password)
                            if (res.ok) {
                                val uid = res.json.optString("userId")
                                tokenStore.userId = uid
                                loginStatus = "Account verified ($uid). Complete Google sign-in above to issue your 30-day MCP Bearer token."
                                snackbar.showSnackbar("Account verified for $uid")
                            } else {
                                loginStatus = res.error
                            }
                            isLoading = false
                        }
                    },
                    onOpenUrl = onOpenCustomTab,
                )
            } else {
                when (selectedTab) {
                    0 -> ProfileTab(
                        userId = userId,
                        alertsStatus = alertsStatus,
                        memoryJson = memoryJson,
                        kiteConnected = kiteConnected,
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
                                    snackbar.showSnackbar("Alert config saved")
                                } else {
                                    snackbar.showSnackbar("Failed: ${r.error}")
                                }
                            }
                        },
                        onSendTestAlert = {
                            scope.launch {
                                val r = ArthaSutraApi.sendAlert(
                                    token = tokenStore.accessToken,
                                    subject = "ArthaSutra Test Alert",
                                    body = "Testing notification routing from ArthaSutra Android App.",
                                    channels = listOf("gmail", "whatsapp"),
                                )
                                if (r.ok) {
                                    val status = r.json.optString("overallStatus", "sent")
                                    snackbar.showSnackbar("Alert result: $status")
                                    val arr = r.json.optJSONArray("results")
                                    if (arr != null) {
                                        for (i in 0 until arr.length()) {
                                            val item = arr.optJSONObject(i) ?: continue
                                            val fb = item.optString("fallbackUrl")
                                            if (item.optString("channel") == "whatsapp" && fb.startsWith("https://wa.me/")) {
                                                onOpenExternal(fb)
                                                break
                                            }
                                        }
                                    }
                                    refreshAll()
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
                        onRefresh = { scope.launch { refreshAll() } },
                        onSignOut = {
                            tokenStore.clearSession()
                            isLoggedIn = false
                            userId = ""
                        },
                    )
                    1 -> WatchlistTab(
                        items = watchlistItems,
                        onRefresh = { scope.launch { refreshAll() } },
                        onAddStock = { sym, exch, buy, sell, note ->
                            scope.launch {
                                val r = ArthaSutraApi.addWatchlist(tokenStore.accessToken, sym, exch, buy, sell, note)
                                if (r.ok) {
                                    refreshAll()
                                    snackbar.showSnackbar("Added $sym to watchlist")
                                } else {
                                    snackbar.showSnackbar("Error: ${r.error}")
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
                                    snackbar.showSnackbar("Error: ${r.error}")
                                }
                            }
                        },
                        onOpenUrl = onOpenExternal,
                    )
                    2 -> HistoryTab(
                        alerts = alertHistory,
                        notes = thesisNotes,
                        movers = movers,
                        onRefresh = { scope.launch { refreshAll() } },
                        onAddNote = { sym, title, content ->
                            scope.launch {
                                val r = ArthaSutraApi.saveNote(tokenStore.accessToken, sym, title, content)
                                if (r.ok) {
                                    refreshAll()
                                    snackbar.showSnackbar("Saved thesis note")
                                } else {
                                    snackbar.showSnackbar("Error: ${r.error}")
                                }
                            }
                        },
                        onOpenUrl = onOpenExternal,
                    )
                    3 -> KiteSyncTab(
                        userId = userId,
                        kiteConnected = kiteConnected,
                        portfolioJson = portfolioJson,
                        onSyncFromKite = { scope.launch { refreshAll(); snackbar.showSnackbar("Synced portfolio") } },
                        onConnectKite = onOpenCustomTab,
                        onAddHolding = { sym, qty, avg, exch, asset ->
                            scope.launch {
                                val r = ArthaSutraApi.saveHolding(tokenStore.accessToken, sym, qty, avg, exch, asset, "")
                                if (r.ok) {
                                    refreshAll()
                                    snackbar.showSnackbar("Saved $sym holding")
                                } else {
                                    snackbar.showSnackbar("Error: ${r.error}")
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
