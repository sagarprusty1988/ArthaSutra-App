package com.arthasutra.app.data

import android.net.Uri
import android.util.Base64
import com.arthasutra.app.BuildConfig
import com.arthasutra.app.security.AppCheckManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest
import java.security.SecureRandom

data class ApiResult(
    val ok: Boolean,
    val statusCode: Int,
    val json: JSONObject,
    val rawBody: String,
    val error: String = "",
)

object ArthaSutraApi {
    const val REDIRECT_URI = "arthasutra://oauth/callback"
    const val MCP_DOCS_URL = "https://modelcontextprotocol.io/docs/getting-started/intro"
    const val APP_DOCS_URL = "https://github.com/sagarprusty1988/ArthaSutra-Agent#readme"

    @Volatile
    internal var baseUrlOverride: String? = null

    fun baseUrl(): String = (baseUrlOverride ?: BuildConfig.BASE_URL).trimEnd('/')

    fun generatePkceAuthorizeUrl(store: TokenStore): String {
        val random = SecureRandom()
        val verifierBytes = ByteArray(32).also { random.nextBytes(it) }
        val stateBytes = ByteArray(12).also { random.nextBytes(it) }

        val verifier = Base64.encodeToString(verifierBytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val state = Base64.encodeToString(stateBytes, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        val digest = MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray(Charsets.US_ASCII))
        val challenge = Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)

        store.pkceVerifier = verifier
        store.pkceState = state

        return Uri.parse("${baseUrl()}/authorize").buildUpon()
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("client_id", "arthasutra-android")
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("state", state)
            .appendQueryParameter("scope", "default")
            .build()
            .toString()
    }

    fun kiteConnectUrl(userId: String): String {
        return Uri.parse("${baseUrl()}/authorize").buildUpon()
            .appendQueryParameter("user", userId)
            .build()
            .toString()
    }

    suspend fun exchangeOAuthCode(code: String, verifier: String): ApiResult {
        val form = "grant_type=authorization_code" +
            "&code=${URLEncoder.encode(code, "UTF-8")}" +
            "&code_verifier=${URLEncoder.encode(verifier, "UTF-8")}"
        return request(
            path = "/token",
            method = "POST",
            rawBody = form,
            contentType = "application/x-www-form-urlencoded",
        )
    }

    suspend fun passwordLogin(email: String, password: String): ApiResult = withContext(Dispatchers.IO) {
        try {
            val appCheckToken = AppCheckManager.getTokenOrNull()
            val conn = (URL("${baseUrl()}/auth/password").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                instanceFollowRedirects = false
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                setRequestProperty("User-Agent", "ArthaSutra-Android/1.0")
                if (!appCheckToken.isNullOrBlank()) {
                    setRequestProperty("X-Firebase-AppCheck", appCheckToken)
                }
            }
            val form = "email=${URLEncoder.encode(email.trim(), "UTF-8")}" +
                "&password=${URLEncoder.encode(password, "UTF-8")}"
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { it.write(form) }

            val status = conn.responseCode
            val location = conn.getHeaderField("Location") ?: ""
            val body = (if (status < 400) conn.inputStream else conn.errorStream)
                ?.bufferedReader()?.use(BufferedReader::readText).orEmpty()

            if (status in 300..399 && location.contains("user=")) {
                val parsedUser = Uri.parse("https://dummy$location").getQueryParameter("user").orEmpty()
                return@withContext ApiResult(
                    ok = true,
                    statusCode = status,
                    json = JSONObject().put("userId", parsedUser).put("redirect", location),
                    rawBody = body,
                )
            }
            // Backend /auth/password returns HTTP 200 HTML with <span class="badge">as:...</span>
            if (status in 200..299) {
                val badgeMatch = Regex("""<span class="badge">([^<]+)</span>""").find(body)
                val parsedUser = badgeMatch?.groupValues?.getOrNull(1)?.trim().orEmpty()
                if (parsedUser.isNotBlank() || body.contains("profile is active", ignoreCase = true)) {
                    return@withContext ApiResult(
                        ok = true,
                        statusCode = status,
                        json = JSONObject().put("userId", parsedUser),
                        rawBody = body,
                    )
                }
            }
            val errMsg = Regex("""<h3>([^<]+)</h3>""").find(body)?.groupValues?.getOrNull(1)?.trim()
                ?: "Invalid email or password (HTTP $status)"
            ApiResult(
                ok = false,
                statusCode = status,
                json = JSONObject(),
                rawBody = body,
                error = errMsg,
            )
        } catch (e: Exception) {
            ApiResult(false, 0, JSONObject(), "", e.message ?: "Network error")
        }
    }

    suspend fun getAlertsStatus(token: String) = request("/api/alerts/status", token = token)

    suspend fun getAuthStatus(token: String) = request("/api/auth/status", token = token)

    suspend fun logoutKite(token: String) =
        request("/api/kite/logout", method = "POST", token = token)

    suspend fun getUserMemory(token: String) = request("/api/memory?showDetails=true", token = token)

    suspend fun configureAlerts(
        token: String,
        emailTo: String? = null,
        whatsappTo: String? = null,
        telegramChatId: String? = null,
        moveThresholdPct: Double? = null,
    ): ApiResult {
        val payload = JSONObject().put("confirm", true)
        if (emailTo != null) payload.put("emailTo", emailTo.trim())
        if (whatsappTo != null) payload.put("whatsappTo", whatsappTo.trim())
        if (telegramChatId != null) payload.put("telegramChatId", telegramChatId.trim())
        if (moveThresholdPct != null) payload.put("moveThresholdPct", moveThresholdPct)
        return request("/api/alerts/config", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun sendAlert(
        token: String,
        subject: String,
        body: String,
        channels: List<String>,
    ): ApiResult {
        val arr = JSONArray()
        channels.forEach { arr.put(it) }
        val payload = JSONObject()
            .put("subject", subject)
            .put("body", body)
            .put("channels", arr)
            .put("confirm", true)
        return request("/api/alerts/send", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun getAlertsHistory(token: String, limit: Int = 100) =
        request("/api/alerts/history?limit=$limit", token = token)

    suspend fun markAlertsRead(token: String, ids: List<String>? = null): ApiResult {
        val payload = JSONObject()
        if (ids != null) {
            payload.put("ids", JSONArray(ids))
        }
        return request("/api/alerts/read", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun getAiStatus(token: String, source: String = ""): ApiResult {
        val qs = if (source.isNotBlank()) "?source=${URLEncoder.encode(source.trim().lowercase(), "UTF-8")}" else ""
        return request("/api/ai/status$qs", token = token)
    }

    suspend fun deleteAlert(token: String, alertId: String) =
        request("/api/alerts/${URLEncoder.encode(alertId, "UTF-8")}", method = "DELETE", token = token)

    suspend fun clearAllAlerts(token: String) =
        request("/api/alerts", method = "DELETE", token = token)

    suspend fun searchInstruments(token: String, query: String, type: String = "all") =
        request("/api/search?q=${URLEncoder.encode(query.trim(), "UTF-8")}&type=${URLEncoder.encode(type, "UTF-8")}&limit=10", token = token)

    suspend fun getMarketToday(token: String) =
        request("/api/market/today", token = token)

    suspend fun getGoals(token: String) =
        request("/api/goals", token = token)

    suspend fun createGoal(token: String, payload: JSONObject) =
        request("/api/goals", method = "POST", jsonBody = payload, token = token)

    suspend fun deleteGoal(token: String, goalId: String) =
        request("/api/goals/${URLEncoder.encode(goalId, "UTF-8")}", method = "DELETE", token = token)

    suspend fun getSuggestions(token: String, status: String = "all") =
        request("/api/suggestions?status=${URLEncoder.encode(status, "UTF-8")}", token = token)

    suspend fun sendSuggestionFeedback(token: String, sugId: String, status: String) =
        request(
            "/api/suggestions/${URLEncoder.encode(sugId, "UTF-8")}/feedback",
            method = "POST",
            jsonBody = JSONObject().put("status", status),
            token = token,
        )

    suspend fun getAgentConfig(token: String) =
        request("/api/agent/config", token = token)

    suspend fun saveAgentConfig(token: String, payload: JSONObject) =
        request("/api/agent/config", method = "POST", jsonBody = payload, token = token)

    suspend fun recheckAgentKey(token: String) =
        request("/api/agent/recheck", method = "POST", token = token)

    suspend fun deleteAgentKey(token: String) =
        request("/api/agent/config/key", method = "DELETE", token = token)

    suspend fun runAgentNow(token: String) =
        request("/api/agent/run", method = "POST", token = token)

    suspend fun runAgentAsync(token: String, force: Boolean = false): ApiResult {
        val payload = JSONObject()
            .put("async", true)
            .put("force", force)
        return request("/api/agent/run", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun getAgentJob(token: String, jobId: String): ApiResult =
        request("/api/agent/job/${URLEncoder.encode(jobId.trim(), "UTF-8")}", method = "GET", token = token)

    suspend fun toggleAgents(token: String, payload: JSONObject) =
        request("/api/agent/toggle", method = "POST", jsonBody = payload, token = token)

    suspend fun toggleGoal(token: String, goalId: String, payload: JSONObject) =
        request("/api/goals/${URLEncoder.encode(goalId, "UTF-8")}/toggle", method = "POST", jsonBody = payload, token = token)

    suspend fun approveAgentUsage(token: String, extraRuns: Int = 3) =
        request("/api/agent/usage/approve", method = "POST", jsonBody = JSONObject().put("extraRuns", extraRuns), token = token)

    suspend fun sendAgentMessage(token: String, targetAgent: String, text: String) =
        request(
            "/api/agent/message",
            method = "POST",
            jsonBody = JSONObject().put("targetAgent", targetAgent).put("text", text),
            token = token,
        )

    suspend fun sendChatMessage(
        token: String,
        message: String,
        provider: String = "",
        modelId: String = "",
        useAi: Boolean = true,
    ): ApiResult {
        val payload = JSONObject()
            .put("message", message.trim())
            .put("useAi", useAi)
        if (provider.isNotBlank()) payload.put("provider", provider.trim().lowercase())
        if (modelId.isNotBlank()) payload.put("modelId", modelId.trim())
        return request("/api/chat", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun getSimulation(token: String) =
        request("/api/simulation?enrich=true", token = token)

    suspend fun setSimulationCapital(token: String, startingCash: Double) =
        request(
            "/api/simulation/capital",
            method = "POST",
            jsonBody = JSONObject().put("startingCash", startingCash),
            token = token,
        )

    suspend fun placeSimulationTrade(
        token: String,
        symbol: String,
        side: String,
        quantity: Double = 0.0,
        price: Double = 0.0,
        exchange: String = "NSE",
        orderMode: String = "delivery",
        assetType: String = "EQ",
        displayName: String = "",
        amount: Double = 0.0,
        schemeCode: String = "",
        fundHouse: String = "",
        note: String = "",
    ): ApiResult {
        val payload = JSONObject()
            .put("symbol", symbol.trim().uppercase())
            .put("side", side.trim().lowercase())
            .put("quantity", quantity)
            .put("price", price)
            .put("exchange", exchange.trim().uppercase())
            .put("orderMode", orderMode.trim().lowercase())
            .put("assetType", assetType.trim().uppercase())
            .put("displayName", displayName.trim())
            .put("amount", amount)
            .put("schemeCode", schemeCode.trim())
            .put("fundHouse", fundHouse.trim())
            .put("note", note.trim())
        return request("/api/simulation/trade", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun resetSimulation(token: String, startingCash: Double? = null): ApiResult {
        val body = JSONObject()
        if (startingCash != null && startingCash > 0.0) body.put("startingCash", startingCash)
        return request("/api/simulation/reset", method = "POST", jsonBody = body, token = token)
    }

    suspend fun notifySuggestions(token: String, suggestionId: String = "", includeSaved: Boolean = true): ApiResult {
        val payload = JSONObject()
            .put("suggestionId", suggestionId)
            .put("includeSaved", includeSaved)
        return request("/api/suggestions/notify", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun listWatchlist(token: String) =
        request("/api/watchlist?includeQuotes=true&showDetails=true", token = token)

    suspend fun addWatchlist(
        token: String,
        symbol: String,
        exchange: String,
        targetBuy: Double?,
        targetSell: Double?,
        note: String,
        priority: String = "normal",
    ): ApiResult {
        val payload = JSONObject()
            .put("symbol", symbol.trim().uppercase())
            .put("exchange", exchange)
            .put("note", note.trim())
            .put("priority", priority)
            .put("confirm", true)
        if (targetBuy != null) payload.put("targetBuy", targetBuy)
        if (targetSell != null) payload.put("targetSell", targetSell)
        return request("/api/watchlist", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun removeWatchlist(token: String, symbol: String) =
        request("/api/watchlist/${URLEncoder.encode(symbol, "UTF-8")}?confirm=true", method = "DELETE", token = token)

    suspend fun getPortfolio(token: String) =
        request("/api/portfolio?includeLivePrices=true&showDetails=true", token = token)

    suspend fun saveHolding(
        token: String,
        symbol: String,
        quantity: Double,
        avgPrice: Double,
        exchange: String,
        assetType: String,
        note: String,
    ): ApiResult {
        val payload = JSONObject()
            .put("symbol", symbol.trim().uppercase())
            .put("quantity", quantity)
            .put("avgPrice", avgPrice)
            .put("exchange", exchange)
            .put("assetType", assetType)
            .put("note", note.trim())
            .put("confirm", true)
        return request("/api/portfolio", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun analyzePortfolio(token: String) =
        request("/api/portfolio/analyze?showDetails=true", token = token)

    suspend fun searchNotes(token: String, query: String = "") =
        request("/api/notes?q=${URLEncoder.encode(query, "UTF-8")}&limit=50", token = token)

    suspend fun saveNote(
        token: String,
        symbol: String,
        title: String,
        content: String,
        priority: String = "normal",
    ): ApiResult {
        val payload = JSONObject()
            .put("symbol", symbol.ifBlank { "GENERAL" }.uppercase())
            .put("title", title.trim())
            .put("content", content.trim())
            .put("priority", priority)
            .put("confirm", true)
        return request("/api/notes", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun recordDisclaimerApproval(token: String, acceptedAtIso: String, version: String = "1.0"): ApiResult {
        val payload = JSONObject()
            .put("allowMemory", true)
            .put("learnedFact", "Accepted ArthaSutra Disclaimer v$version at $acceptedAtIso via Android app")
            .put("category", "rule")
            .put("symbol", "DISCLAIMER")
            .put("confirm", true)
        return request("/api/memory/preferences", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun getConnectorLink(token: String): ApiResult =
        request("/api/mcp/connector-link", method = "GET", token = token)

    suspend fun rotateConnectorLink(token: String): ApiResult =
        request("/api/mcp/connector-link/rotate", method = "POST", jsonBody = JSONObject(), token = token)

    suspend fun revokeConnectorLink(token: String): ApiResult =
        request("/api/mcp/connector-link", method = "DELETE", token = token)

    suspend fun getInvestorLevel(token: String): ApiResult =
        request("/api/profile/level", method = "GET", token = token)

    suspend fun setInvestorLevel(token: String, level: String): ApiResult =
        request(
            "/api/profile/level",
            method = "POST",
            jsonBody = JSONObject().put("level", level.trim().lowercase()),
            token = token,
        )

    suspend fun getGameState(token: String): ApiResult =
        request("/api/game/state", method = "GET", token = token)

    suspend fun startGame(
        token: String,
        topic: String = "",
        useAi: Boolean = false,
        newSession: Boolean = false,
    ): ApiResult {
        val payload = JSONObject()
            .put("useAi", useAi)
            .put("newSession", newSession)
        if (topic.isNotBlank()) payload.put("topic", topic.trim())
        return request("/api/game/start", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun prefetchGame(token: String): ApiResult =
        request("/api/game/prefetch", method = "POST", jsonBody = JSONObject(), token = token)

    suspend fun answerGame(
        token: String,
        optionId: String = "",
        message: String = "",
        useAi: Boolean = false,
    ): ApiResult {
        val payload = JSONObject().put("useAi", useAi)
        if (optionId.isNotBlank()) payload.put("optionId", optionId.trim())
        if (message.isNotBlank()) payload.put("message", message.trim())
        return request("/api/game/answer", method = "POST", jsonBody = payload, token = token)
    }

    suspend fun resetGame(token: String): ApiResult =
        request("/api/game/reset", method = "POST", jsonBody = JSONObject(), token = token)

    suspend fun syncGameProgress(token: String, payload: JSONObject): ApiResult =
        request("/api/game/sync", method = "POST", jsonBody = payload, token = token)

    suspend fun request(
        path: String,
        method: String = "GET",
        jsonBody: JSONObject? = null,
        rawBody: String? = null,
        contentType: String = "application/json",
        token: String = "",
    ): ApiResult = withContext(Dispatchers.IO) {
        try {
            val appCheckToken = AppCheckManager.getTokenOrNull()
            val conn = (URL("${baseUrl()}$path").openConnection() as HttpURLConnection).apply {
                requestMethod = method
                connectTimeout = 15000
                readTimeout = 20000
                setRequestProperty("User-Agent", "ArthaSutra-Android/1.0")
                setRequestProperty("Accept", "application/json")
                if (!appCheckToken.isNullOrBlank()) {
                    setRequestProperty("X-Firebase-AppCheck", appCheckToken)
                }
                if (token.isNotBlank()) {
                    setRequestProperty("Authorization", "Bearer $token")
                }
                val bodyStr = rawBody ?: jsonBody?.toString()
                if (bodyStr != null) {
                    doOutput = true
                    setRequestProperty("Content-Type", contentType)
                    OutputStreamWriter(outputStream, Charsets.UTF_8).use { it.write(bodyStr) }
                }
            }

            val status = conn.responseCode
            val stream = if (status in 200..299) conn.inputStream else conn.errorStream
            val text = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            val obj = try {
                JSONObject(text)
            } catch (_: Exception) {
                JSONObject()
            }
            val err = if (status !in 200..299) {
                obj.optString("detail").ifBlank { obj.optString("error_description").ifBlank { "HTTP $status" } }
            } else {
                ""
            }
            ApiResult(status in 200..299, status, obj, text, err)
        } catch (e: Exception) {
            ApiResult(false, 0, JSONObject(), "", e.message ?: "Network error")
        }
    }
}
