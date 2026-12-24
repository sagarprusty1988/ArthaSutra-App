package com.arthasutra.app

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.test.core.app.ApplicationProvider
import com.arthasutra.app.data.ArthaSutraApi
import com.arthasutra.app.data.TokenStore
import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import kotlinx.coroutines.test.runTest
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
import java.net.InetSocketAddress
import java.security.MessageDigest
import java.util.concurrent.atomic.AtomicReference

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ArthaSutraApiTest {

    private lateinit var server: HttpServer
    private val lastMethod = AtomicReference("")
    private val lastPath = AtomicReference("")
    private val lastAuth = AtomicReference("")
    private val lastContentType = AtomicReference("")
    private val lastBody = AtomicReference("")
    @Volatile
    private var responder: (HttpExchange) -> Unit = { ex -> sendJson(ex, 200, """{"ok":true}""") }

    @Before
    fun setUp() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.createContext("/") { ex ->
            lastMethod.set(ex.requestMethod)
            lastPath.set(ex.requestURI.rawPath + (ex.requestURI.rawQuery?.let { "?$it" } ?: ""))
            lastAuth.set(ex.requestHeaders.getFirst("Authorization") ?: "")
            lastContentType.set(ex.requestHeaders.getFirst("Content-Type") ?: "")
            lastBody.set(ex.requestBody.bufferedReader(Charsets.UTF_8).readText())
            responder(ex)
        }
        server.start()
        ArthaSutraApi.baseUrlOverride = "http://127.0.0.1:${server.address.port}"
    }

    @After
    fun tearDown() {
        ArthaSutraApi.baseUrlOverride = null
        server.stop(0)
    }

    private fun sendJson(ex: HttpExchange, status: Int, json: String) {
        val bytes = json.toByteArray(Charsets.UTF_8)
        ex.responseHeaders.add("Content-Type", "application/json")
        ex.sendResponseHeaders(status, bytes.size.toLong())
        ex.responseBody.use { it.write(bytes) }
    }

    private fun sendHtml(ex: HttpExchange, status: Int, html: String, location: String? = null) {
        val bytes = html.toByteArray(Charsets.UTF_8)
        ex.responseHeaders.add("Content-Type", "text/html")
        if (location != null) ex.responseHeaders.add("Location", location)
        ex.sendResponseHeaders(status, bytes.size.toLong())
        ex.responseBody.use { it.write(bytes) }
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
        responder = { ex -> sendJson(ex, 200, """{"access_token":"as_tok_xyz","token_type":"Bearer"}""") }

        val res = ArthaSutraApi.exchangeOAuthCode("code+1", "verifier=2")
        assertTrue(res.ok)
        assertEquals("POST", lastMethod.get())
        assertEquals("/token", lastPath.get())
        assertEquals("application/x-www-form-urlencoded", lastContentType.get())
        assertTrue(lastBody.get().contains("grant_type=authorization_code"))
        assertTrue(lastBody.get().contains("code=code%2B1"))
        assertTrue(lastBody.get().contains("code_verifier=verifier%3D2"))
        assertEquals("as_tok_xyz", res.json.getString("access_token"))
    }

    @Test
    fun passwordLoginHandlesRedirectHtmlBadgeAndErrors() = runTest {
        // 1. 302 redirect with ?user=
        responder = { ex -> sendHtml(ex, 302, "", location = "/settings?user=as%3Aredir123") }
        val r1 = ArthaSutraApi.passwordLogin("user@example.com", "secret123")
        assertTrue(r1.ok)
        assertEquals("as:redir123", r1.json.getString("userId"))

        // 2. 200 OK HTML with <span class="badge">as:...</span>
        responder = { ex ->
            sendHtml(ex, 200, """<div><p>Your ArthaSutra profile is active</p><span class="badge">as:html999</span></div>""")
        }
        val r2 = ArthaSutraApi.passwordLogin("user@example.com", "secret123")
        assertTrue(r2.ok)
        assertEquals("as:html999", r2.json.getString("userId"))

        // 3. 401 error extracts <h3> message
        responder = { ex -> sendHtml(ex, 401, "<h3>Incorrect password. Please try again.</h3>") }
        val r3 = ArthaSutraApi.passwordLogin("user@example.com", "wrong")
        assertFalse(r3.ok)
        assertEquals(401, r3.statusCode)
        assertEquals("Incorrect password. Please try again.", r3.error)
    }

    @Test
    fun apiEndpointsSendBearerAuthAndExpectedPayloads() = runTest {
        responder = { ex -> sendJson(ex, 200, """{"ok":true}""") }

        ArthaSutraApi.addWatchlist("tok1", "infy.ns", "NSE", 1500.0, 2000.0, "Core")
        assertEquals("POST", lastMethod.get())
        assertEquals("/api/watchlist", lastPath.get())
        assertEquals("Bearer tok1", lastAuth.get())
        val wlJson = JSONObject(lastBody.get())
        assertEquals("INFY.NS", wlJson.getString("symbol"))
        assertEquals(1500.0, wlJson.getDouble("targetBuy"), 0.001)
        assertEquals(2000.0, wlJson.getDouble("targetSell"), 0.001)
        assertTrue(wlJson.getBoolean("confirm"))

        ArthaSutraApi.removeWatchlist("tok1", "INFY")
        assertEquals("DELETE", lastMethod.get())
        assertEquals("/api/watchlist/INFY?confirm=true", lastPath.get())

        ArthaSutraApi.saveHolding("tok2", "tcs", 5.0, 3400.0, "NSE", "EQ", "Long")
        assertEquals("/api/portfolio", lastPath.get())
        assertEquals("TCS", JSONObject(lastBody.get()).getString("symbol"))

        ArthaSutraApi.configureAlerts("tok3", emailTo = " a@b.com ", whatsappTo = " 9876543210 ", moveThresholdPct = 2.5)
        assertEquals("/api/alerts/config", lastPath.get())
        val cfgJson = JSONObject(lastBody.get())
        assertEquals("a@b.com", cfgJson.getString("emailTo"))
        assertEquals("9876543210", cfgJson.getString("whatsappTo"))
        assertEquals(2.5, cfgJson.getDouble("moveThresholdPct"), 0.001)

        ArthaSutraApi.sendAlert("tok3", "Subj", "Body", listOf("email", "whatsapp"))
        assertEquals("/api/alerts/send", lastPath.get())
        assertEquals(2, JSONObject(lastBody.get()).getJSONArray("channels").length())

        ArthaSutraApi.recordDisclaimerApproval("tok4", "2026-12-24T15:00:00Z", "1.0")
        assertEquals("/api/memory/preferences", lastPath.get())
        val discJson = JSONObject(lastBody.get())
        assertEquals("DISCLAIMER", discJson.getString("symbol"))
        assertEquals("rule", discJson.getString("category"))
        assertTrue(discJson.getBoolean("allowMemory"))
        assertTrue(discJson.getBoolean("confirm"))
    }

    @Test
    fun errorResponseExtractsDetailMessage() = runTest {
        responder = { ex -> sendJson(ex, 400, """{"detail":"Invalid emailTo address"}""") }
        val res = ArthaSutraApi.configureAlerts("tok", emailTo = "bad")
        assertFalse(res.ok)
        assertEquals(400, res.statusCode)
        assertEquals("Invalid emailTo address", res.error)
    }
}
