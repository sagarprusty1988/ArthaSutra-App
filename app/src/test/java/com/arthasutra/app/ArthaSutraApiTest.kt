package com.arthasutra.app

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.arthasutra.app.data.ArthaSutraApi
import com.arthasutra.app.data.TokenStore
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.security.MessageDigest

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ArthaSutraApiTest {

    private lateinit var server: MockWebServer

    @Before
    fun setUp() {
        server = MockWebServer()
        server.start()
        ArthaSutraApi.baseUrlOverride = server.url("/").toString().trimEnd('/')
    }

    @After
    fun tearDown() {
        ArthaSutraApi.baseUrlOverride = null
        server.shutdown()
    }

    @Test
    fun generatePkceAuthorizeUrlUsesValidS256Challenge() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ctx.getSharedPreferences("pkce_test_${System.nanoTime()}", Context.MODE_PRIVATE)
        val store = TokenStore(ctx, prefsOverride = prefs)

        val url = ArthaSutraApi.generatePkceAuthorizeUrl(store)
        val uri = Uri.parse(url)

        assertEquals("/authorize", uri.path)
        assertEquals("code", uri.getQueryParameter("response_type"))
        assertEquals("arthasutra-android", uri.getQueryParameter("client_id"))
        assertEquals(ArthaSutraApi.REDIRECT_URI, uri.getQueryParameter("redirect_uri"))
        assertEquals("S256", uri.getQueryParameter("code_challenge_method"))
        assertEquals(store.pkceState, uri.getQueryParameter("state"))

        val digest = MessageDigest.getInstance("SHA-256").digest(store.pkceVerifier.toByteArray(Charsets.US_ASCII))
        val expectedChallenge = Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        assertEquals(expectedChallenge, uri.getQueryParameter("code_challenge"))
    }

    @Test
    fun kiteConnectUrlEncodesUserId() {
        val url = ArthaSutraApi.kiteConnectUrl("google:12345")
        val uri = Uri.parse(url)
        assertEquals("/authorize", uri.path)
        assertEquals("google:12345", uri.getQueryParameter("user"))
    }

    @Test
    fun exchangeOAuthCodePostsFormAndParsesToken() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"access_token":"as_tok_xyz","token_type":"Bearer"}"""),
        )

        val res = ArthaSutraApi.exchangeOAuthCode("code+1", "verifier=2")
        val req = server.takeRequest()
        val body = req.body.readUtf8()

        assertTrue(res.ok)
        assertEquals("POST", req.method)
        assertEquals("/token", req.path)
        assertEquals("application/x-www-form-urlencoded", req.getHeader("Content-Type"))
        assertTrue(body.contains("grant_type=authorization_code"))
        assertTrue(body.contains("code=code%2B1"))
        assertTrue(body.contains("code_verifier=verifier%3D2"))
        assertEquals("as_tok_xyz", res.json.getString("access_token"))
    }

    @Test
    fun passwordLoginHandlesRedirectHtmlBadgeAndErrors() = runTest {
        // 1. 302 redirect with ?user=
        server.enqueue(
            MockResponse()
                .setResponseCode(302)
                .setHeader("Location", "/settings?user=as%3Aredir123"),
        )
        val r1 = ArthaSutraApi.passwordLogin("user@example.com", "secret123")
        assertTrue(r1.ok)
        assertEquals("as:redir123", r1.json.getString("userId"))

        // 2. 200 OK HTML with <span class="badge">as:...</span>
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "text/html")
                .setBody("""<div><p>Your ArthaSutra profile is active</p><span class="badge">as:html999</span></div>"""),
        )
        val r2 = ArthaSutraApi.passwordLogin("user@example.com", "secret123")
        assertTrue(r2.ok)
        assertEquals("as:html999", r2.json.getString("userId"))

        // 3. 401 error extracts <h3> message
        server.enqueue(
            MockResponse()
                .setResponseCode(401)
                .setHeader("Content-Type", "text/html")
                .setBody("<h3>Incorrect password. Please try again.</h3>"),
        )
        val r3 = ArthaSutraApi.passwordLogin("user@example.com", "wrong")
        assertFalse(r3.ok)
        assertEquals(401, r3.statusCode)
        assertEquals("Incorrect password. Please try again.", r3.error)
    }

    @Test
    fun apiEndpointsSendBearerAuthAndExpectedPayloads() = runTest {
        repeat(6) {
            server.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody("""{"ok":true}"""),
            )
        }

        ArthaSutraApi.addWatchlist("tok1", "infy.ns", "NSE", 1500.0, 2000.0, "Core")
        val wlReq = server.takeRequest()
        assertEquals("POST", wlReq.method)
        assertEquals("/api/watchlist", wlReq.path)
        assertEquals("Bearer tok1", wlReq.getHeader("Authorization"))
        val wlJson = JSONObject(wlReq.body.readUtf8())
        assertEquals("INFY.NS", wlJson.getString("symbol"))
        assertEquals(1500.0, wlJson.getDouble("targetBuy"), 0.001)
        assertEquals(2000.0, wlJson.getDouble("targetSell"), 0.001)
        assertTrue(wlJson.getBoolean("confirm"))

        ArthaSutraApi.removeWatchlist("tok1", "INFY")
        val rmReq = server.takeRequest()
        assertEquals("DELETE", rmReq.method)
        assertEquals("/api/watchlist/INFY?confirm=true", rmReq.path)

        ArthaSutraApi.saveHolding("tok2", "tcs", 5.0, 3400.0, "NSE", "EQ", "Long")
        val pfReq = server.takeRequest()
        assertEquals("/api/portfolio", pfReq.path)
        assertEquals("TCS", JSONObject(pfReq.body.readUtf8()).getString("symbol"))

        ArthaSutraApi.configureAlerts("tok3", emailTo = " a@b.com ", whatsappTo = " 9876543210 ", moveThresholdPct = 2.5)
        val cfgReq = server.takeRequest()
        assertEquals("/api/alerts/config", cfgReq.path)
        val cfgJson = JSONObject(cfgReq.body.readUtf8())
        assertEquals("a@b.com", cfgJson.getString("emailTo"))
        assertEquals("9876543210", cfgJson.getString("whatsappTo"))
        assertEquals(2.5, cfgJson.getDouble("moveThresholdPct"), 0.001)

        ArthaSutraApi.sendAlert("tok3", "Subj", "Body", listOf("email", "whatsapp"))
        val sendReq = server.takeRequest()
        assertEquals("/api/alerts/send", sendReq.path)
        assertEquals(2, JSONObject(sendReq.body.readUtf8()).getJSONArray("channels").length())

        ArthaSutraApi.recordDisclaimerApproval("tok4", "2026-12-24T15:00:00Z", "1.0")
        val discReq = server.takeRequest()
        assertEquals("/api/memory/preferences", discReq.path)
        val discJson = JSONObject(discReq.body.readUtf8())
        assertEquals("DISCLAIMER", discJson.getString("symbol"))
        assertEquals("rule", discJson.getString("category"))
        assertTrue(discJson.getBoolean("allowMemory"))
        assertTrue(discJson.getBoolean("confirm"))
    }

    @Test
    fun errorResponseExtractsDetailMessage() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(400)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"detail":"Invalid emailTo address"}"""),
        )
        val res = ArthaSutraApi.configureAlerts("tok", emailTo = "bad")
        assertFalse(res.ok)
        assertEquals(400, res.statusCode)
        assertEquals("Invalid emailTo address", res.error)
    }

    @Test
    fun connectorLinkEndpointsUseCorrectMethodsAndBearerAuth() = runTest {
        repeat(3) {
            server.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody("""{"hasLink":true,"connectorUrl":"https://x/mcp/u/mk_123"}"""),
            )
        }

        ArthaSutraApi.getConnectorLink("tokA")
        val getReq = server.takeRequest()
        assertEquals("GET", getReq.method)
        assertEquals("/api/mcp/connector-link", getReq.path)
        assertEquals("Bearer tokA", getReq.getHeader("Authorization"))

        ArthaSutraApi.rotateConnectorLink("tokA")
        val rotReq = server.takeRequest()
        assertEquals("POST", rotReq.method)
        assertEquals("/api/mcp/connector-link/rotate", rotReq.path)

        ArthaSutraApi.revokeConnectorLink("tokA")
        val delReq = server.takeRequest()
        assertEquals("DELETE", delReq.method)
        assertEquals("/api/mcp/connector-link", delReq.path)
    }

    @Test
    fun historyAndShowDetailsEndpointsUseExpectedQueryParams() = runTest {
        repeat(5) {
            server.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody("""{"ok":true}"""),
            )
        }

        ArthaSutraApi.getAlertsHistory("tokH", limit = 100)
        assertEquals("/api/alerts/history?limit=100", server.takeRequest().path)

        ArthaSutraApi.listWatchlist("tokH")
        assertEquals("/api/watchlist?includeQuotes=true&showDetails=true", server.takeRequest().path)

        ArthaSutraApi.getPortfolio("tokH")
        assertEquals("/api/portfolio?includeLivePrices=true&showDetails=true", server.takeRequest().path)

        ArthaSutraApi.analyzePortfolio("tokH")
        assertEquals("/api/portfolio/analyze?showDetails=true", server.takeRequest().path)

        ArthaSutraApi.searchNotes("tokH", "div")
        assertEquals("/api/notes?q=div&limit=50", server.takeRequest().path)
    }

    @Test
    fun aiStatusAndMarkAlertsReadEndpointsUseExpectedRequests() = runTest {
        repeat(2) {
            server.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody("""{"ok":true}"""),
            )
        }

        ArthaSutraApi.getAiStatus("tokZ")
        val stReq = server.takeRequest()
        assertEquals("GET", stReq.method)
        assertEquals("/api/ai/status", stReq.path)
        assertEquals("Bearer tokZ", stReq.getHeader("Authorization"))

        ArthaSutraApi.markAlertsRead("tokZ", ids = listOf("alt_1", "alt_2"))
        val rdReq = server.takeRequest()
        assertEquals("POST", rdReq.method)
        assertEquals("/api/alerts/read", rdReq.path)
        val body = JSONObject(rdReq.body.readUtf8())
        assertEquals(2, body.getJSONArray("ids").length())
    }

    @Test
    fun goalsAndAgentEndpointsUseExpectedMethodsAndPaths() = runTest {
        repeat(6) {
            server.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody("""{"ok":true}"""),
            )
        }

        ArthaSutraApi.getGoals("tokG")
        assertEquals("/api/goals", server.takeRequest().path)

        ArthaSutraApi.createGoal("tokG", JSONObject().put("title", "Retirement"))
        val cg = server.takeRequest()
        assertEquals("POST", cg.method)
        assertEquals("/api/goals", cg.path)

        ArthaSutraApi.deleteGoal("tokG", "goal_1")
        val dg = server.takeRequest()
        assertEquals("DELETE", dg.method)
        assertEquals("/api/goals/goal_1", dg.path)

        ArthaSutraApi.sendSuggestionFeedback("tokG", "sug_1", "saved")
        val fb = server.takeRequest()
        assertEquals("POST", fb.method)
        assertEquals("/api/suggestions/sug_1/feedback", fb.path)

        ArthaSutraApi.getAgentConfig("tokG")
        assertEquals("/api/agent/config", server.takeRequest().path)

        ArthaSutraApi.runAgentNow("tokG")
        val rn = server.takeRequest()
        assertEquals("POST", rn.method)
        assertEquals("/api/agent/run", rn.path)
    }

    @Test
    fun toggleAndNotifyEndpointsAndParserWorkCleanly() = runTest {
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"ok":true,"enabled":false}"""),
        )
        server.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("""{"ok":true,"notifiedCount":2}"""),
        )

        ArthaSutraApi.toggleAgents("tokT", JSONObject().put("agentId", "risk_guard").put("paused", true))
        val tgReq = server.takeRequest()
        assertEquals("POST", tgReq.method)
        assertEquals("/api/agent/toggle", tgReq.path)
        val tgBody = JSONObject(tgReq.body.readUtf8())
        assertEquals("risk_guard", tgBody.getString("agentId"))
        assertEquals(true, tgBody.getBoolean("paused"))

        ArthaSutraApi.notifySuggestions("tokT", includeSaved = true)
        val ntReq = server.takeRequest()
        assertEquals("POST", ntReq.method)
        assertEquals("/api/suggestions/notify", ntReq.path)

        val state = com.arthasutra.app.data.AgentParsers.parseHubState(
            configJson = JSONObject(
                """{"hasKey":true,"enabled":true,"runsToday":1,"maxRunsPerDay":4,"schedule":"always_on","agents":[{"id":"goal_planner","name":"Goal Planner","enabled":true,"paused":false,"state":"watching","stateLabel":"Active 24x7","headlineStat":"25% avg","subStat":"₹75L gap","researchCount":1,"newCount":1}]}""",
            ),
            goalsJson = JSONObject(
                """{"goals":[{"id":"g1","title":"Retirement","goalType":"retirement","targetAmount":1000000,"currentAmount":250000,"remainingAmount":750000,"requiredMonthlySip":15000,"progressPct":25.0}]}""",
            ),
            suggestionsJson = JSONObject(
                """{"suggestions":[{"id":"s1","agentId":"goal_planner","agentName":"Goal Planner","title":"Stay steady","summary":"On track.","status":"new","metrics":[{"label":"Progress","value":"25%","delta":"+₹2.5L","tone":"positive"}]}]}""",
            ),
        )
        assertEquals(true, state.anyAgentWorking)
        assertEquals(1, state.activeAgentCount)
        assertEquals(1, state.goals.size)
        assertEquals(750000.0, state.goals[0].remainingAmount ?: 0.0, 0.01)
        assertEquals("25%", state.suggestions[0].metrics[0].value)
    }

    @Test
    fun phase1EndpointsUseExpectedMethodsAndPaths() = runTest {
        repeat(5) {
            server.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setHeader("Content-Type", "application/json")
                    .setBody("""{"ok":true}"""),
            )
        }

        ArthaSutraApi.getAiStatus("tokP", source = "claude")
        assertEquals("/api/ai/status?source=claude", server.takeRequest().path)

        ArthaSutraApi.deleteAlert("tokP", "alt_42")
        val da = server.takeRequest()
        assertEquals("DELETE", da.method)
        assertEquals("/api/alerts/alt_42", da.path)

        ArthaSutraApi.clearAllAlerts("tokP")
        val ca = server.takeRequest()
        assertEquals("DELETE", ca.method)
        assertEquals("/api/alerts", ca.path)

        ArthaSutraApi.searchInstruments("tokP", "HDFC", "stock")
        assertEquals("/api/search?q=HDFC&type=stock&limit=10", server.takeRequest().path)

        ArthaSutraApi.getMarketToday("tokP")
        assertEquals("/api/market/today", server.takeRequest().path)
    }
}
