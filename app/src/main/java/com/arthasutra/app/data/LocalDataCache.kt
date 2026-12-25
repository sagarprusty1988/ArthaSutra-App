package com.arthasutra.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Lightweight per-user local JSON cache using SharedPreferences so the app opens
 * instantly with zero hang and only calls the server when the user requests a refresh.
 */
class LocalDataCache(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("arthasutra_data_cache", Context.MODE_PRIVATE)

    private fun key(userId: String, slot: String): String = "${userId.ifBlank { "default" }}::$slot"

    fun putObject(userId: String, slot: String, obj: JSONObject) {
        prefs.edit().putString(key(userId, slot), obj.toString()).putLong(key(userId, "ts"), System.currentTimeMillis()).apply()
    }

    fun getObject(userId: String, slot: String): JSONObject? {
        val raw = prefs.getString(key(userId, slot), null) ?: return null
        return runCatching { JSONObject(raw) }.getOrNull()
    }

    fun putArray(userId: String, slot: String, arr: JSONArray) {
        prefs.edit().putString(key(userId, slot), arr.toString()).putLong(key(userId, "ts"), System.currentTimeMillis()).apply()
    }

    fun getArray(userId: String, slot: String): JSONArray? {
        val raw = prefs.getString(key(userId, slot), null) ?: return null
        return runCatching { JSONArray(raw) }.getOrNull()
    }

    fun lastSyncedAtMs(userId: String): Long = prefs.getLong(key(userId, "ts"), 0L)

    fun hasCache(userId: String): Boolean = lastSyncedAtMs(userId) > 0L

    fun clearUser(userId: String) {
        val prefix = "${userId.ifBlank { "default" }}::"
        val editor = prefs.edit()
        prefs.all.keys.filter { it.startsWith(prefix) }.forEach { editor.remove(it) }
        editor.apply()
    }
}
