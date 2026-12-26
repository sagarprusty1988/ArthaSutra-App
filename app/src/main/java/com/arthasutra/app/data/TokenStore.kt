package com.arthasutra.app.data

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class TokenStore(
    context: Context,
    prefsOverride: SharedPreferences? = null,
) {
    private val prefs: SharedPreferences = prefsOverride ?: run {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "arthasutra_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    var accessToken: String
        get() = prefs.getString(KEY_TOKEN, "") ?: ""
        set(value) = prefs.edit().putString(KEY_TOKEN, value).apply()

    var userId: String
        get() = prefs.getString(KEY_USER_ID, "") ?: ""
        set(value) = prefs.edit().putString(KEY_USER_ID, value).apply()

    var pkceVerifier: String
        get() = prefs.getString(KEY_PKCE_VERIFIER, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PKCE_VERIFIER, value).apply()

    var pkceState: String
        get() = prefs.getString(KEY_PKCE_STATE, "") ?: ""
        set(value) = prefs.edit().putString(KEY_PKCE_STATE, value).apply()

    var enabledAgents: Set<String>
        get() = prefs.getStringSet(KEY_ENABLED_AGENTS, DEFAULT_AGENTS) ?: DEFAULT_AGENTS
        set(value) = prefs.edit().putStringSet(KEY_ENABLED_AGENTS, value).apply()

    var developerMode: Boolean
        get() = prefs.getBoolean(KEY_DEV_MODE, false)
        set(value) = prefs.edit().putBoolean(KEY_DEV_MODE, value).apply()

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, THEME_SYSTEM) ?: THEME_SYSTEM
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    var fontSizeMode: String
        get() = prefs.getString(KEY_FONT_SIZE_MODE, FONT_MEDIUM) ?: FONT_MEDIUM
        set(value) = prefs.edit().putString(KEY_FONT_SIZE_MODE, value).apply()

    var openLinksInApp: Boolean
        get() = prefs.getBoolean(KEY_OPEN_IN_APP, true)
        set(value) = prefs.edit().putBoolean(KEY_OPEN_IN_APP, value).apply()

    var disclaimerAccepted: Boolean
        get() = prefs.getBoolean(KEY_DISCLAIMER_ACCEPTED, false)
        set(value) = prefs.edit().putBoolean(KEY_DISCLAIMER_ACCEPTED, value).apply()

    var disclaimerAcceptedAt: String
        get() = prefs.getString(KEY_DISCLAIMER_AT, "") ?: ""
        set(value) = prefs.edit().putString(KEY_DISCLAIMER_AT, value).apply()

    var disclaimerSynced: Boolean
        get() = prefs.getBoolean(KEY_DISCLAIMER_SYNCED, false)
        set(value) = prefs.edit().putBoolean(KEY_DISCLAIMER_SYNCED, value).apply()

    var connectorUrl: String
        get() = prefs.getString(KEY_CONNECTOR_URL, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CONNECTOR_URL, value).apply()

    var connectorPrefix: String
        get() = prefs.getString(KEY_CONNECTOR_PREFIX, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CONNECTOR_PREFIX, value).apply()

    var aiOnboardingShown: Boolean
        get() = prefs.getBoolean(KEY_AI_ONBOARDING_SHOWN, false)
        set(value) = prefs.edit().putBoolean(KEY_AI_ONBOARDING_SHOWN, value).apply()

    var aiVoiceGender: String
        get() = prefs.getString(KEY_AI_VOICE_GENDER, VOICE_DEFAULT) ?: VOICE_DEFAULT
        set(value) = prefs.edit().putString(KEY_AI_VOICE_GENDER, value).apply()

    fun isLoggedIn(): Boolean = accessToken.isNotBlank()

    fun clearSession() {
        prefs.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_USER_ID)
            .remove(KEY_PKCE_VERIFIER)
            .remove(KEY_PKCE_STATE)
            .remove(KEY_DISCLAIMER_SYNCED)
            .remove(KEY_CONNECTOR_URL)
            .remove(KEY_CONNECTOR_PREFIX)
            .apply()
    }

    companion object {
        private const val KEY_TOKEN = "access_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_PKCE_VERIFIER = "pkce_verifier"
        private const val KEY_PKCE_STATE = "pkce_state"
        private const val KEY_ENABLED_AGENTS = "enabled_agents"
        private const val KEY_DEV_MODE = "developer_mode"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_FONT_SIZE_MODE = "font_size_mode"
        private const val KEY_OPEN_IN_APP = "open_links_in_app"
        private const val KEY_DISCLAIMER_ACCEPTED = "disclaimer_accepted"
        private const val KEY_DISCLAIMER_AT = "disclaimer_accepted_at"
        private const val KEY_DISCLAIMER_SYNCED = "disclaimer_synced"
        private const val KEY_CONNECTOR_URL = "connector_url"
        private const val KEY_CONNECTOR_PREFIX = "connector_prefix"
        private const val KEY_AI_ONBOARDING_SHOWN = "ai_onboarding_shown"
        private const val KEY_AI_VOICE_GENDER = "ai_voice_gender"

        const val VOICE_DEFAULT = "default"
        const val VOICE_FEMALE = "female"
        const val VOICE_MALE = "male"

        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"

        const val FONT_SMALL = "small"
        const val FONT_MEDIUM = "medium"
        const val FONT_LARGE = "large"

        val DEFAULT_AGENTS = setOf(
            "market",
            "watchlist",
            "portfolio",
            "kite",
            "memory",
            "alerts",
        )
    }
}
