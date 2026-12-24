package com.arthasutra.app

import com.arthasutra.app.data.AiApp
import com.arthasutra.app.data.AiConnectorLinks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AiConnectorLinksTest {

    @Test
    fun claudePrefilledUrlEncodesNameAndPersonalConnectorUrl() {
        val personal = "https://arthasutra-agent.ai-nivesh-saathi.workers.dev/mcp/u/mk_test123"
        val url = AiConnectorLinks.claudePrefilledUrl(personal)
        assertTrue(url.startsWith("https://claude.ai/customize/connectors?modal=add-custom-connector"))
        assertTrue(url.contains("connectorName=ArthaSutra"))
        assertTrue(url.contains("connectorUrl=https%3A%2F%2Farthasutra-agent.ai-nivesh-saathi.workers.dev%2Fmcp%2Fu%2Fmk_test123"))
    }

    @Test
    fun aiAppUrlsPointToOfficialConnectorPages() {
        assertEquals("https://claude.ai/customize/connectors", AiApp.CLAUDE.setupUrl)
        assertEquals("https://gemini.google.com/customize/connectors", AiApp.GEMINI.setupUrl)
        assertEquals("https://gemini.google.com/apps", AiApp.GEMINI.fallbackSetupUrl)
        assertEquals("https://chatgpt.com/plugins", AiApp.CHATGPT.setupUrl)
        assertEquals("com.anthropic.claude", AiApp.CLAUDE.packageName)
        assertEquals("com.google.android.apps.bard", AiApp.GEMINI.packageName)
        assertEquals("com.openai.chatgpt", AiApp.CHATGPT.packageName)
    }

    @Test
    fun smartRoutingOpensPartnerAndAiAppsExternally() {
        assertTrue(AiConnectorLinks.shouldOpenExternally("https://wa.me/919876543210?text=hi"))
        assertTrue(AiConnectorLinks.shouldOpenExternally("https://kite.zerodha.com/chart/ext/tvc/NSE/INFY"))
        assertTrue(AiConnectorLinks.shouldOpenExternally("https://coin.zerodha.com/dashboard"))
        assertTrue(AiConnectorLinks.shouldOpenExternally("https://claude.ai/customize/connectors"))
        assertTrue(AiConnectorLinks.shouldOpenExternally("https://gemini.google.com/customize/connectors"))
        assertTrue(AiConnectorLinks.shouldOpenExternally("https://chatgpt.com/plugins"))
        assertTrue(AiConnectorLinks.shouldOpenExternally("mailto:a@b.com"))

        // Docs stay eligible for in-app Custom Tabs
        assertFalse(AiConnectorLinks.shouldOpenExternally("https://modelcontextprotocol.io/docs/getting-started/intro"))
        assertFalse(AiConnectorLinks.shouldOpenExternally("https://github.com/sagarprusty1988/ArthaSutra-Agent#readme"))
    }
}
