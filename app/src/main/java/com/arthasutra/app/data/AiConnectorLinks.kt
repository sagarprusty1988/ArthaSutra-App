package com.arthasutra.app.data

import java.net.URLEncoder

enum class AiApp(
    val sourceId: String,
    val displayName: String,
    val packageName: String,
    val setupUrl: String,
    val fallbackSetupUrl: String = "",
    val playStoreUrl: String,
) {
    CLAUDE(
        sourceId = "claude",
        displayName = "Claude",
        packageName = "com.anthropic.claude",
        setupUrl = "https://claude.ai/customize/connectors",
        playStoreUrl = "https://play.google.com/store/apps/details?id=com.anthropic.claude",
    ),
    GEMINI(
        sourceId = "gemini",
        displayName = "Gemini",
        packageName = "com.google.android.apps.bard",
        setupUrl = "https://gemini.google.com/customize/connectors",
        fallbackSetupUrl = "https://gemini.google.com/apps",
        playStoreUrl = "https://play.google.com/store/apps/details?id=com.google.android.apps.bard",
    ),
    CHATGPT(
        sourceId = "chatgpt",
        displayName = "ChatGPT",
        packageName = "com.openai.chatgpt",
        setupUrl = "https://chatgpt.com/plugins",
        playStoreUrl = "https://play.google.com/store/apps/details?id=com.openai.chatgpt",
    ),
}

object AiConnectorLinks {
    private val EXTERNAL_APP_HOSTS = setOf(
        "wa.me",
        "api.whatsapp.com",
        "kite.zerodha.com",
        "coin.zerodha.com",
        "play.google.com",
    )

    /**
     * Append `?src=<ai_app>` (e.g. `claude`, `gemini`, `chatgpt`) so ArthaSutra tracks
     * hits from each AI platform accurately back into the app.
     */
    fun withSourceTag(connectorUrl: String, sourceId: String): String {
        val cleanUrl = connectorUrl.trim()
        val cleanSrc = sourceId.trim().lowercase()
        if (cleanUrl.isBlank() || cleanSrc.isBlank()) return cleanUrl
        if (!cleanUrl.contains("/mcp/u/")) return cleanUrl
        if (cleanUrl.contains("src=")) return cleanUrl
        val sep = if (cleanUrl.contains("?")) "&" else "?"
        return "$cleanUrl${sep}src=${URLEncoder.encode(cleanSrc, "UTF-8")}"
    }

    /**
     * Build Claude's pre-filled "Add custom connector" modal link (supported since May 2026).
     */
    fun claudePrefilledUrl(connectorUrl: String, name: String = "ArthaSutra"): String {
        val encName = URLEncoder.encode(name, "UTF-8")
        val tagged = withSourceTag(connectorUrl, AiApp.CLAUDE.sourceId)
        val encUrl = URLEncoder.encode(tagged, "UTF-8")
        return "https://claude.ai/customize/connectors?modal=add-custom-connector&connectorName=$encName&connectorUrl=$encUrl"
    }

    /**
     * Returns true when a URL should open via native Android ACTION_VIEW (native app handoffs
     * like WhatsApp, Kite, Coin, and Play Store). AI web setup URLs stay inside Chrome Custom Tabs.
     */
    fun shouldOpenExternally(url: String): Boolean {
        val clean = url.trim().lowercase()
        if (!clean.startsWith("https://") && !clean.startsWith("http://")) return true
        val host = clean.substringAfter("://").substringBefore("/").substringBefore("?").removePrefix("www.")
        return EXTERNAL_APP_HOSTS.any { host == it || host.endsWith(".$it") }
    }
}
