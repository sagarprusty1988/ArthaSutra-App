package com.arthasutra.app

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.arthasutra.app.data.ArthaSutraApi
import com.arthasutra.app.data.TokenStore
import com.arthasutra.app.security.AppCheckManager
import com.arthasutra.app.ui.AVAILABLE_AGENTS
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class UiAndSecurityTest {

    @Test
    fun availableAgentsMatchDefaultTokenStoreAgents() {
        val keys = AVAILABLE_AGENTS.map { it.key }.toSet()
        assertEquals(TokenStore.DEFAULT_AGENTS, keys)
        assertTrue(AVAILABLE_AGENTS.all { it.title.isNotBlank() && it.subtitle.isNotBlank() })
    }

    @Test
    fun docsUrlsUseHttps() {
        assertTrue(ArthaSutraApi.MCP_DOCS_URL.startsWith("https://"))
        assertTrue(ArthaSutraApi.APP_DOCS_URL.startsWith("https://"))
        assertEquals("arthasutra://oauth/callback", ArthaSutraApi.REDIRECT_URI)
    }

    @Test
    fun appCheckFailsOpenGracefullyWithoutFirebaseConfig() = runTest {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        AppCheckManager.init(ctx)
        assertTrue(AppCheckManager.statusSummary.isNotBlank())
        // Without google-services.json/Play services in JVM unit tests, token lookup must not throw or hang.
        assertNull(AppCheckManager.getTokenOrNull())
    }
}
