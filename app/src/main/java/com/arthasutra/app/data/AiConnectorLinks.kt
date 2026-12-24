package com.arthasutra.app.data

import java.net.URLEncoder

enum class AiApp(
    val displayName: String,
    val packageName: String,
    val setupUrl: String,
    val fallbackSetupUrl: String = "",
    val playStoreUrl: String,
) {
    CLAUDE(
        displayName = "Claude",
        packageName = "com.anthropic.claude",
        setupUrl = "https://claude.ai/customize/connectors",
        playStoreUrl = "https://play.google.com/store/apps/details?id=com.anthropic.claude",
    ),
    GEMINI(
        displayName = "Gemini",
        packageName = "com.google.android.apps.bard",
        setupUrl = "https://gemini.google.com/customize/connectors",
        fallbackSetupUrl = "https://gemini.google.com/apps",
        playStoreUrl = "https://play.google.com/store/apps/details?id=com.google.android.apps.bard",
    ),
    CHATGPT(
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
        "claude.ai",
        "gemini.google.com",
        "chatgpt.com",
        "play.google.com",
    )

    /**
     * Build Claude's pre-filled "Add custom connector" modal link (supported since May 2026).
     */
    fun claudePrefilledUrl(connectorUrl: String, name: String = "ArthaSutra"): String {
        val encName = URLEncoder.encode(name, "UTF-8")
        val encUrl = URLEncoder.encode(connectorUrl.trim(), "UTF-8")
        return "https://claude.ai/customize/connectors?modal=add-custom-connector&connectorName=$encName&connectorUrl=$encUrl"
    }

    /**
     * Returns true when a URL should open via native Android ACTION_VIEW (preserving native app
     * handoffs and the user's real signed-in browser) rather than an isolated Custom Tab.
     */
    fun shouldOpenExternally(url: String): Boolean {
        val clean = url.trim().lowercase()
        if (!clean.startsWith("https://") && !clean.startsWith("http://")) return true
        val host = clean.substringAfter("://").substringBefore("/").substringBefore("?").removePrefix("www.")
        return EXTERNAL_APP_HOSTS.any { host == it || host.endsWith(".$it") }
    }
}
