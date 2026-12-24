package com.arthasutra.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.arthasutra.app.data.TokenStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class TokenStoreTest {

    private fun createStore(): TokenStore {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val prefs = ctx.getSharedPreferences("test_prefs_${System.nanoTime()}", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()
        return TokenStore(ctx, prefsOverride = prefs)
    }

    @Test
    fun defaultsAreKidAndSeniorFriendly() {
        val store = createStore()
        assertFalse(store.isLoggedIn())
        assertFalse(store.developerMode)
        assertEquals(TokenStore.THEME_SYSTEM, store.themeMode)
        assertTrue(store.openLinksInApp)
        assertFalse(store.disclaimerAccepted)
        assertFalse(store.disclaimerSynced)
        assertEquals("", store.disclaimerAcceptedAt)
        assertEquals(TokenStore.DEFAULT_AGENTS, store.enabledAgents)
    }

    @Test
    fun persistsAndClearsSessionWithoutWipingPreferences() {
        val store = createStore()
        store.accessToken = "as_tok_sample"
        store.userId = "google:123"
        store.pkceVerifier = "verifier_abc"
        store.pkceState = "state_xyz"
        store.themeMode = TokenStore.THEME_DARK
        store.developerMode = true
        store.openLinksInApp = false
        store.disclaimerAccepted = true
        store.disclaimerAcceptedAt = "2026-12-24T15:00:00Z"
        store.disclaimerSynced = true
        store.connectorUrl = "https://example.workers.dev/mcp/u/mk_abc"
        store.connectorPrefix = "mk_abc1234..."
        store.enabledAgents = setOf("market", "alerts")

        assertTrue(store.isLoggedIn())

        store.clearSession()

        // Session fields cleared
        assertFalse(store.isLoggedIn())
        assertEquals("", store.accessToken)
        assertEquals("", store.userId)
        assertEquals("", store.pkceVerifier)
        assertEquals("", store.pkceState)
        assertFalse(store.disclaimerSynced)
        assertEquals("", store.connectorUrl)
        assertEquals("", store.connectorPrefix)

        // User UX preferences retained
        assertEquals(TokenStore.THEME_DARK, store.themeMode)
        assertTrue(store.developerMode)
        assertFalse(store.openLinksInApp)
        assertTrue(store.disclaimerAccepted)
        assertEquals("2026-12-24T15:00:00Z", store.disclaimerAcceptedAt)
        assertEquals(setOf("market", "alerts"), store.enabledAgents)
    }
}
