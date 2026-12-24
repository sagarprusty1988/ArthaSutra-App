package com.arthasutra.app.security

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

object AppCheckManager {
    @Volatile
    private var initialized: Boolean = false

    @Volatile
    var statusSummary: String = "Initializing…"
        private set

    fun init(context: Context) {
        if (initialized) return
        val ok = runCatching {
            val app = FirebaseApp.getApps(context).firstOrNull() ?: FirebaseApp.initializeApp(context)
            if (app == null) {
                statusSummary = "Not configured (missing google-services.json)"
                return@runCatching false
            }
            FirebaseAppCheck.getInstance(app).installAppCheckProviderFactory(
                PlayIntegrityAppCheckProviderFactory.getInstance()
            )
            statusSummary = "Play Integrity active"
            true
        }.getOrElse { e ->
            statusSummary = "Disabled (${e.javaClass.simpleName})"
            false
        }
        initialized = ok
    }

    suspend fun getTokenOrNull(forceRefresh: Boolean = false): String? {
        if (!initialized) return null
        return withTimeoutOrNull(2500L) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    FirebaseAppCheck.getInstance().getAppCheckToken(forceRefresh)
                        .addOnSuccessListener { token ->
                            statusSummary = "Play Integrity token verified"
                            if (cont.isActive) cont.resume(token.token)
                        }
                        .addOnFailureListener { e ->
                            statusSummary = "Play Integrity pending (${e.javaClass.simpleName})"
                            if (cont.isActive) cont.resume(null)
                        }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        }
    }
}
