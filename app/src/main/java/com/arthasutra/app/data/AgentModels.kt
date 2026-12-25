package com.arthasutra.app.data

import org.json.JSONArray
import org.json.JSONObject

data class ResearchMetric(
    val label: String,
    val value: String,
    val delta: String = "",
    val tone: String = "neutral", // positive | negative | neutral | warning
)

data class MarketSnapshotItem(
    val name: String,
    val price: Double,
    val changePct: Double,
)

data class SpecialistAgent(
    val id: String,
    val name: String,
    val shortDesc: String,
    val enabled: Boolean,
    val paused: Boolean,
    val state: String, // watching | paused | needs_key | limit_reached | error
    val stateLabel: String,
    val headlineStat: String,
    val subStat: String,
    val researchCount: Int,
    val newCount: Int,
    val lastScanAt: String = "",
    val lastRunAt: String = "",
)

data class UsageStatus(
    val runsToday: Int = 0,
    val dailyQuotaLimit: Int = 4,
    val effectiveDailyLimit: Int = 4,
    val remainingToday: Int = 4,
    val runsMonth: Int = 0,
    val monthlyQuotaLimit: Int = 60,
    val estCostMonthUsd: Double = 0.0,
    val approvalRequired: Boolean = false,
    val quotaStatusLabel: String = "",
)

data class A2ATraceStep(
    val stage: Int,
    val agentName: String,
    val status: String,
    val summary: String,
)

data class HitlMessage(
    val id: String,
    val role: String,
    val targetLabel: String,
    val text: String,
)

data class GoalModel(
    val id: String,
    val title: String,
    val goalType: String,
    val targetAmount: Double?,
    val currentAmount: Double,
    val monthlySip: Double,
    val remainingAmount: Double?,
    val monthsLeft: Int?,
    val requiredMonthlySip: Double?,
    val targetDate: String,
    val riskLevel: String,
    val intentNotes: String,
    val status: String,
    val progressPct: Double?,
    val cadence: String = "overnight_daily",
    val cadenceLabel: String = "Long-Term (Overnight)",
    val linkedAgents: List<String> = emptyList(),
) {
    val isActive: Boolean get() = status.equals("active", ignoreCase = true)
}

data class ResearchSuggestion(
    val id: String,
    val goalId: String,
    val category: String,
    val categoryLabel: String,
    val agentId: String,
    val agentName: String,
    val title: String,
    val summary: String,
    val rationale: String,
    val relatedSymbols: List<String>,
    val metrics: List<ResearchMetric>,
    val confidence: String,
    val status: String,
    val modelUsed: String,
    val provider: String,
    val createdAt: String,
)

data class ModelOption(
    val provider: String,
    val providerLabel: String,
    val modelId: String,
    val label: String,
    val tier: String,
    val recommended: Boolean,
    val badge: String,
    val priceLabel: String,
    val estMonthlyCost: String,
)

data class AgentHubState(
    val vaultReady: Boolean = false,
    val hasKey: Boolean = false,
    val apiKeyPrefix: String = "",
    val provider: String = "gemini",
    val modelId: String = "gemini-3.1-flash-lite",
    val schedule: String = "always_on",
    val scheduleLabel: String = "Always Active (30m scan)",
    val nextCheckLabel: String = "Scans every 30 min during market hours",
    val enabled: Boolean = false,
    val lastRunAt: String = "",
    val lastScanAt: String = "",
    val lastStatus: String = "",
    val lastErrorFriendly: String = "",
    val heartbeatReason: String = "",
    val isolationNote: String = "Private to your account only — never shared with other users.",
    val runsToday: Int = 0,
    val maxRunsPerDay: Int = 4,
    val usage: UsageStatus = UsageStatus(),
    val a2aSteps: List<A2ATraceStep> = emptyList(),
    val hitlMessages: List<HitlMessage> = emptyList(),
    val pausedAgents: Set<String> = emptySet(),
    val agents: List<SpecialistAgent> = emptyList(),
    val models: List<ModelOption> = emptyList(),
    val marketSnapshot: List<MarketSnapshotItem> = emptyList(),
    val goals: List<GoalModel> = emptyList(),
    val suggestions: List<ResearchSuggestion> = emptyList(),
    val totalResearchCount: Int = 0,
    val newResearchCount: Int = 0,
) {
    val activeAgentCount: Int
        get() = agents.count { it.enabled && !it.paused }

    val anyAgentWorking: Boolean
        get() = hasKey && enabled && activeAgentCount > 0 && !usage.approvalRequired
}

object AgentParsers {
    private fun optNullableDouble(obj: JSONObject, key: String): Double? {
        if (!obj.has(key) || obj.isNull(key)) return null
        val d = obj.optDouble(key, Double.NaN)
        return if (d.isNaN()) null else d
    }

    private fun optCleanString(obj: JSONObject, key: String): String {
        if (!obj.has(key) || obj.isNull(key)) return ""
        val s = obj.optString(key, "")
        return if (s == "null") "" else s
    }

    fun parseGoals(arr: JSONArray?): List<GoalModel> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val linkedArr = o.optJSONArray("linkedAgents")
            val linkedList = if (linkedArr != null) {
                (0 until linkedArr.length()).mapNotNull { idx -> linkedArr.optString(idx).takeIf { it.isNotBlank() } }
            } else emptyList()
            GoalModel(
                id = optCleanString(o, "id"),
                title = optCleanString(o, "title"),
                goalType = optCleanString(o, "goalType").ifBlank { "wealth" },
                targetAmount = optNullableDouble(o, "targetAmount"),
                currentAmount = o.optDouble("currentAmount", 0.0),
                monthlySip = o.optDouble("monthlySip", 0.0),
                remainingAmount = optNullableDouble(o, "remainingAmount"),
                monthsLeft = if (o.has("monthsLeft") && !o.isNull("monthsLeft")) o.optInt("monthsLeft") else null,
                requiredMonthlySip = optNullableDouble(o, "requiredMonthlySip"),
                targetDate = optCleanString(o, "targetDate"),
                riskLevel = optCleanString(o, "riskLevel").ifBlank { "moderate" },
                intentNotes = optCleanString(o, "intentNotes"),
                status = optCleanString(o, "status").ifBlank { "active" },
                progressPct = optNullableDouble(o, "progressPct"),
                cadence = optCleanString(o, "cadence").ifBlank { "overnight_daily" },
                cadenceLabel = optCleanString(o, "cadenceLabel").ifBlank { "Long-Term (Overnight)" },
                linkedAgents = linkedList,
            )
        }
    }

    fun parseSuggestions(arr: JSONArray?): List<ResearchSuggestion> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val symsArr = o.optJSONArray("relatedSymbols")
            val syms = if (symsArr != null) {
                (0 until symsArr.length()).mapNotNull { idx -> symsArr.optString(idx).takeIf { it.isNotBlank() && it != "null" } }
            } else emptyList()
            val metricsArr = o.optJSONArray("metrics")
            val metrics = if (metricsArr != null) {
                (0 until metricsArr.length()).mapNotNull { idx ->
                    val m = metricsArr.optJSONObject(idx) ?: return@mapNotNull null
                    val lbl = optCleanString(m, "label")
                    val valTxt = optCleanString(m, "value")
                    if (lbl.isBlank() || valTxt.isBlank()) null
                    else ResearchMetric(
                        label = lbl,
                        value = valTxt,
                        delta = optCleanString(m, "delta"),
                        tone = optCleanString(m, "tone").ifBlank { "neutral" },
                    )
                }
            } else emptyList()
            ResearchSuggestion(
                id = optCleanString(o, "id"),
                goalId = optCleanString(o, "goalId"),
                category = optCleanString(o, "category").ifBlank { "goal_alignment" },
                categoryLabel = optCleanString(o, "categoryLabel").ifBlank { "Research Idea" },
                agentId = optCleanString(o, "agentId").ifBlank { "goal_planner" },
                agentName = optCleanString(o, "agentName").ifBlank { "Goal Planner" },
                title = optCleanString(o, "title"),
                summary = optCleanString(o, "summary"),
                rationale = optCleanString(o, "rationale"),
                relatedSymbols = syms,
                metrics = metrics,
                confidence = optCleanString(o, "confidence").ifBlank { "medium" },
                status = optCleanString(o, "status").ifBlank { "new" },
                modelUsed = optCleanString(o, "modelUsed"),
                provider = optCleanString(o, "provider"),
                createdAt = optCleanString(o, "createdAt"),
            )
        }
    }

    fun parseAgents(arr: JSONArray?): List<SpecialistAgent> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            SpecialistAgent(
                id = optCleanString(o, "id"),
                name = optCleanString(o, "name"),
                shortDesc = optCleanString(o, "shortDesc"),
                enabled = o.optBoolean("enabled", false),
                paused = o.optBoolean("paused", false),
                state = optCleanString(o, "state").ifBlank { "needs_key" },
                stateLabel = optCleanString(o, "stateLabel").ifBlank { "Setup Needed" },
                headlineStat = optCleanString(o, "headlineStat"),
                subStat = optCleanString(o, "subStat"),
                researchCount = o.optInt("researchCount", 0),
                newCount = o.optInt("newCount", 0),
                lastScanAt = optCleanString(o, "lastScanAt"),
                lastRunAt = optCleanString(o, "lastRunAt"),
            )
        }
    }

    fun parseModels(arr: JSONArray?): List<ModelOption> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            ModelOption(
                provider = optCleanString(o, "provider"),
                providerLabel = optCleanString(o, "providerLabel"),
                modelId = optCleanString(o, "modelId"),
                label = optCleanString(o, "label"),
                tier = optCleanString(o, "tier"),
                recommended = o.optBoolean("recommended", false),
                badge = optCleanString(o, "badge"),
                priceLabel = optCleanString(o, "priceLabel"),
                estMonthlyCost = optCleanString(o, "estMonthlyCost"),
            )
        }
    }

    fun parseMarketSnapshot(arr: JSONArray?): List<MarketSnapshotItem> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val price = optNullableDouble(o, "price") ?: return@mapNotNull null
            MarketSnapshotItem(
                name = optCleanString(o, "name"),
                price = price,
                changePct = o.optDouble("changePct", 0.0),
            )
        }
    }

    fun parseHubState(
        configJson: JSONObject,
        goalsJson: JSONObject? = null,
        suggestionsJson: JSONObject? = null,
        previous: AgentHubState = AgentHubState(),
    ): AgentHubState {
        val pausedArr = configJson.optJSONArray("pausedAgents")
        val pausedSet = if (pausedArr != null) {
            (0 until pausedArr.length()).mapNotNull { pausedArr.optString(it).takeIf { s -> s.isNotBlank() } }.toSet()
        } else previous.pausedAgents

        val parsedGoals = if (goalsJson != null) parseGoals(goalsJson.optJSONArray("goals")) else previous.goals
        val parsedSuggestions = if (suggestionsJson != null) parseSuggestions(suggestionsJson.optJSONArray("suggestions")) else previous.suggestions

        val usageObj = configJson.optJSONObject("usage")
        val parsedUsage = if (usageObj != null) {
            UsageStatus(
                runsToday = usageObj.optInt("runsToday", 0),
                dailyQuotaLimit = usageObj.optInt("dailyQuotaLimit", 4),
                effectiveDailyLimit = usageObj.optInt("effectiveDailyLimit", 4),
                remainingToday = usageObj.optInt("remainingToday", 4),
                runsMonth = usageObj.optInt("runsMonth", 0),
                monthlyQuotaLimit = usageObj.optInt("monthlyQuotaLimit", 60),
                estCostMonthUsd = usageObj.optDouble("estCostMonthUsd", 0.0),
                approvalRequired = usageObj.optBoolean("approvalRequired", false),
                quotaStatusLabel = optCleanString(usageObj, "quotaStatusLabel"),
            )
        } else previous.usage

        val traceArr = configJson.optJSONObject("a2aTrace")?.optJSONArray("steps")
        val parsedTrace = if (traceArr != null) {
            (0 until traceArr.length()).mapNotNull { idx ->
                val s = traceArr.optJSONObject(idx) ?: return@mapNotNull null
                A2ATraceStep(
                    stage = s.optInt("stage", idx + 1),
                    agentName = optCleanString(s, "agentName"),
                    status = optCleanString(s, "status"),
                    summary = optCleanString(s, "summary"),
                )
            }
        } else previous.a2aSteps

        val hitlArr = configJson.optJSONArray("hitlMessages")
        val parsedHitl = if (hitlArr != null) {
            (0 until hitlArr.length()).mapNotNull { idx ->
                val m = hitlArr.optJSONObject(idx) ?: return@mapNotNull null
                HitlMessage(
                    id = optCleanString(m, "id"),
                    role = optCleanString(m, "role"),
                    targetLabel = optCleanString(m, "targetLabel"),
                    text = optCleanString(m, "text"),
                )
            }
        } else previous.hitlMessages

        return AgentHubState(
            vaultReady = configJson.optBoolean("vaultReady", previous.vaultReady),
            hasKey = configJson.optBoolean("hasKey", previous.hasKey),
            apiKeyPrefix = optCleanString(configJson, "apiKeyPrefix").ifBlank { if (configJson.has("hasKey")) "" else previous.apiKeyPrefix },
            provider = optCleanString(configJson, "provider").ifBlank { previous.provider },
            modelId = optCleanString(configJson, "modelId").ifBlank { previous.modelId },
            schedule = optCleanString(configJson, "schedule").ifBlank { previous.schedule },
            scheduleLabel = optCleanString(configJson, "scheduleLabel").ifBlank { previous.scheduleLabel },
            nextCheckLabel = optCleanString(configJson, "nextCheckLabel").ifBlank { previous.nextCheckLabel },
            enabled = configJson.optBoolean("enabled", previous.enabled),
            lastRunAt = optCleanString(configJson, "lastRunAt"),
            lastScanAt = optCleanString(configJson, "lastScanAt"),
            lastStatus = optCleanString(configJson, "lastStatus"),
            lastErrorFriendly = optCleanString(configJson, "lastErrorFriendly"),
            heartbeatReason = optCleanString(configJson, "heartbeatReason"),
            isolationNote = optCleanString(configJson, "isolationNote").ifBlank { previous.isolationNote },
            runsToday = configJson.optInt("runsToday", previous.runsToday),
            maxRunsPerDay = configJson.optInt("maxRunsPerDay", previous.maxRunsPerDay),
            usage = parsedUsage,
            a2aSteps = parsedTrace,
            hitlMessages = parsedHitl,
            pausedAgents = pausedSet,
            agents = if (configJson.has("agents")) parseAgents(configJson.optJSONArray("agents")) else previous.agents,
            models = if (configJson.has("models")) parseModels(configJson.optJSONArray("models")) else previous.models,
            marketSnapshot = if (configJson.has("marketSnapshot")) parseMarketSnapshot(configJson.optJSONArray("marketSnapshot")) else previous.marketSnapshot,
            goals = parsedGoals,
            suggestions = parsedSuggestions,
            totalResearchCount = configJson.optInt("totalResearchCount", parsedSuggestions.count { it.status != "dismissed" }),
            newResearchCount = configJson.optInt("newResearchCount", parsedSuggestions.count { it.status == "new" }),
        )
    }
}
