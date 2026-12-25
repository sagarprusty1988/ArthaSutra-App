package com.arthasutra.app.data

import org.json.JSONObject

data class RepoResult<T>(
    val ok: Boolean,
    val data: T? = null,
    val error: String = "",
    val message: String = "",
)

/**
 * Clean single-responsibility repository separating Goals / AI Agent networking and
 * JSON parsing from Compose UI screens.
 */
object AgentRepository {
    suspend fun fetchHubState(token: String, previous: AgentHubState = AgentHubState()): RepoResult<AgentHubState> {
        val goalsRes = ArthaSutraApi.getGoals(token)
        val sugRes = ArthaSutraApi.getSuggestions(token)
        val cfgRes = ArthaSutraApi.getAgentConfig(token)
        if (!goalsRes.ok && !sugRes.ok && !cfgRes.ok) {
            return RepoResult(false, previous, cfgRes.error.ifBlank { goalsRes.error }.ifBlank { "Could not load your AI team." })
        }
        val state = AgentParsers.parseHubState(
            configJson = if (cfgRes.ok) cfgRes.json else JSONObject(),
            goalsJson = if (goalsRes.ok) goalsRes.json else null,
            suggestionsJson = if (sugRes.ok) sugRes.json else null,
            previous = previous,
        )
        return RepoResult(true, state)
    }

    suspend fun addGoal(token: String, payload: JSONObject): RepoResult<Unit> {
        val r = ArthaSutraApi.createGoal(token, payload)
        return if (r.ok) RepoResult(true, Unit, message = "Goal saved")
        else RepoResult(false, error = r.error.ifBlank { "Could not save goal" })
    }

    suspend fun deleteGoal(token: String, goalId: String): RepoResult<Unit> {
        val r = ArthaSutraApi.deleteGoal(token, goalId)
        return if (r.ok) RepoResult(true, Unit, message = "Goal removed")
        else RepoResult(false, error = r.error.ifBlank { "Could not remove goal" })
    }

    suspend fun toggleGoal(
        token: String,
        goalId: String,
        active: Boolean? = null,
        cadence: String? = null,
        linkedAgents: List<String>? = null,
    ): RepoResult<Unit> {
        val payload = JSONObject()
        if (active != null) payload.put("active", active)
        if (cadence != null) payload.put("cadence", cadence)
        if (linkedAgents != null) {
            val arr = org.json.JSONArray()
            linkedAgents.forEach { arr.put(it) }
            payload.put("linkedAgents", arr)
        }
        val r = ArthaSutraApi.toggleGoal(token, goalId, payload)
        return if (r.ok) RepoResult(true, Unit, message = "Goal updated")
        else RepoResult(false, error = r.error.ifBlank { "Could not update goal" })
    }

    suspend fun approveUsage(token: String, extraRuns: Int = 3): RepoResult<Unit> {
        val r = ArthaSutraApi.approveAgentUsage(token, extraRuns)
        return if (r.ok) RepoResult(true, Unit, message = r.json.optString("message").ifBlank { "Approved extra runs!" })
        else RepoResult(false, error = r.error.ifBlank { "Could not approve runs" })
    }

    suspend fun sendMessage(token: String, targetAgent: String, text: String): RepoResult<Unit> {
        val r = ArthaSutraApi.sendAgentMessage(token, targetAgent, text)
        return if (r.ok) RepoResult(true, Unit, message = "Instruction sent to Live Agents")
        else RepoResult(false, error = r.error.ifBlank { "Could not send message" })
    }

    suspend fun sendFeedback(token: String, suggestionId: String, status: String): RepoResult<Unit> {
        val r = ArthaSutraApi.sendSuggestionFeedback(token, suggestionId, status)
        val msg = if (status == "saved") "Saved — your AI learns from this" else "Dismissed"
        return if (r.ok) RepoResult(true, Unit, message = msg)
        else RepoResult(false, error = r.error.ifBlank { "Could not update idea" })
    }

    suspend fun saveConfig(token: String, payload: JSONObject): RepoResult<Unit> {
        val r = ArthaSutraApi.saveAgentConfig(token, payload)
        return if (r.ok) {
            val verified = r.json.optBoolean("verified", true)
            val msg = if (verified) "Setup completed & API key verified!" else "Settings saved!"
            RepoResult(true, Unit, message = msg)
        } else {
            RepoResult(false, error = r.error.ifBlank { "Could not verify API key" })
        }
    }

    suspend fun recheckKey(token: String): RepoResult<Unit> {
        val r = ArthaSutraApi.recheckAgentKey(token)
        return if (r.ok) {
            RepoResult(true, Unit, message = r.json.optString("message").ifBlank { "Connection verified & active!" })
        } else {
            RepoResult(false, error = r.error.ifBlank { "Could not verify saved API key" })
        }
    }

    suspend fun deleteKey(token: String): RepoResult<Unit> {
        val r = ArthaSutraApi.deleteAgentKey(token)
        return if (r.ok) RepoResult(true, Unit, message = "API key removed & agents stopped")
        else RepoResult(false, error = r.error.ifBlank { "Could not remove key" })
    }

    suspend fun setMasterEnabled(token: String, enabled: Boolean): RepoResult<Unit> {
        val r = ArthaSutraApi.toggleAgents(token, JSONObject().put("enabled", enabled))
        val msg = if (enabled) "Background agents resumed" else "All agents paused"
        return if (r.ok) RepoResult(true, Unit, message = msg)
        else RepoResult(false, error = r.error.ifBlank { "Could not update agents" })
    }

    suspend fun setAgentPaused(token: String, agentId: String, paused: Boolean): RepoResult<Unit> {
        val r = ArthaSutraApi.toggleAgents(
            token,
            JSONObject()
                .put("agentId", agentId)
                .put("paused", paused),
        )
        val msg = if (paused) "Agent paused" else "Agent resumed"
        return if (r.ok) RepoResult(true, Unit, message = msg)
        else RepoResult(false, error = r.error.ifBlank { "Could not update agent" })
    }

    suspend fun runNow(token: String): RepoResult<Int> {
        val r = ArthaSutraApi.runAgentNow(token)
        return if (r.ok) {
            val count = r.json.optInt("count", 0)
            RepoResult(true, count, message = if (count > 0) "$count fresh research ideas ready!" else "Research complete")
        } else {
            RepoResult(false, error = r.error.ifBlank { "Could not run agents right now" })
        }
    }

    suspend fun notifyResearch(token: String, suggestionId: String = "", includeSaved: Boolean = true): RepoResult<String> {
        val r = ArthaSutraApi.notifySuggestions(token, suggestionId = suggestionId, includeSaved = includeSaved)
        return if (r.ok) {
            val count = r.json.optInt("notifiedCount", 1)
            val msg = if (count == 1) "Sent research card to your inbox!" else "Sent all $count research findings to your inbox!"
            RepoResult(true, msg, message = msg)
        } else {
            RepoResult(false, error = r.error.ifBlank { "No research ideas ready to notify" })
        }
    }
}
