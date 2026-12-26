package com.arthasutra.app.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant

data class QuizOption(
    val id: String,
    val label: String,
    val style: String = "trap",
)

data class QuizOutcome(
    val reply: String,
    val verdict: String,
    val scoreDelta: Int,
)

data class QuizRecommendation(
    val symbol: String,
    val name: String,
    val exchange: String,
    val assetType: String,
    val mode: String,
    val suggestedAmount: Double,
    val suggestedQty: Double,
    val reason: String,
)

data class QuizScenario(
    val id: String,
    val title: String,
    val emoji: String,
    val trapTag: String,
    val topic: String,
    val levelId: String,
    val situation: String,
    val question: String,
    val options: List<QuizOption>,
    val correctOptionId: String,
    val retryHint: String,
    val correctExplanation: String,
    val moreInfo: String,
    val humorWin: String,
    val humorFail: String,
    val outcomes: Map<String, QuizOutcome>,
    val recommendation: QuizRecommendation?,
) {
    fun toJsonObject(shuffledOptions: List<QuizOption> = options): JSONObject {
        val optsArr = JSONArray()
        shuffledOptions.forEach { opt ->
            optsArr.put(
                JSONObject()
                    .put("id", opt.id)
                    .put("label", opt.label)
                    .put("style", opt.style),
            )
        }
        val recObj = recommendation?.let { rec ->
            JSONObject()
                .put("symbol", rec.symbol)
                .put("name", rec.name)
                .put("exchange", rec.exchange)
                .put("assetType", rec.assetType)
                .put("mode", rec.mode)
                .put("suggestedAmount", rec.suggestedAmount)
                .put("suggestedQty", rec.suggestedQty)
                .put("reason", rec.reason)
        }
        return JSONObject()
            .put("id", id)
            .put("title", title)
            .put("emoji", emoji)
            .put("trapTag", trapTag)
            .put("topic", topic)
            .put("levelId", levelId)
            .put("situation", situation)
            .put("question", question)
            .put("options", optsArr)
            .put("correctOptionId", correctOptionId)
            .put("retryHint", retryHint)
            .put("correctExplanation", correctExplanation)
            .put("moreInfo", moreInfo)
            .put("humorWin", humorWin)
            .put("humorFail", humorFail)
            .apply {
                if (recObj != null) put("recommendation", recObj)
            }
    }
}

data class LevelMasteryProgress(
    val levelId: String,
    val levelName: String,
    val nextLevelId: String?,
    val nextLevelName: String?,
    val masteredCount: Int,
    val targetForNext: Int,
    val pct: Float,
)

data class QuizChapter(
    val topic: String,
    val emoji: String,
    val totalCount: Int,
    val masteredCount: Int,
    val isComplete: Boolean,
    val badgeEmoji: String = "🏅",
    val badgeTitle: String = "$topic Pro",
)

data class QuizLocalProgress(
    val completedIds: Set<String> = emptySet(),
    val masteredIds: Set<String> = emptySet(),
    val xpByLevel: Map<String, Int> = emptyMap(),
    val score: Int = 0,
    val streak: Int = 0,
    val bestStreak: Int = 0,
    val roundsPlayed: Int = 0,
    val updatedAt: String = "",
)

/**
 * Local-first 500-scenario offline quiz engine & persistence layer.
 * Zero network calls, zero AI token spend, instant <5ms transitions.
 */
class QuizLibraryStore(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Volatile
    private var cachedScenarios: List<QuizScenario>? = null

    @Synchronized
    fun getAllScenarios(): List<QuizScenario> {
        cachedScenarios?.let { return it }
        val loaded = loadFromAssets()
        cachedScenarios = loaded
        return loaded
    }

    private fun loadFromAssets(): List<QuizScenario> {
        return try {
            val raw = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
            val root = JSONObject(raw)
            val arr = root.optJSONArray("scenarios") ?: JSONArray()
            val list = ArrayList<QuizScenario>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("id").trim()
                if (id.isBlank()) continue

                val optionsArr = obj.optJSONArray("options") ?: JSONArray()
                val options = ArrayList<QuizOption>(optionsArr.length())
                for (j in 0 until optionsArr.length()) {
                    val o = optionsArr.optJSONObject(j) ?: continue
                    val oid = o.optString("id").trim()
                    val olabel = o.optString("label").trim()
                    if (oid.isNotBlank() && olabel.isNotBlank()) {
                        options.add(
                            QuizOption(
                                id = oid,
                                label = olabel,
                                style = o.optString("style", "trap").ifBlank { "trap" },
                            ),
                        )
                    }
                }

                val outcomesMap = mutableMapOf<String, QuizOutcome>()
                val outcomesObj = obj.optJSONObject("outcomes")
                if (outcomesObj != null) {
                    val keys = outcomesObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val oc = outcomesObj.optJSONObject(k) ?: continue
                        outcomesMap[k.lowercase()] = QuizOutcome(
                            reply = oc.optString("reply"),
                            verdict = oc.optString("verdict", "trap"),
                            scoreDelta = oc.optInt("scoreDelta", 0),
                        )
                    }
                }

                val recObj = obj.optJSONObject("recommendation")
                val rec = recObj?.let { r ->
                    val sym = r.optString("symbol").trim().uppercase()
                    if (sym.isBlank()) null
                    else QuizRecommendation(
                        symbol = sym,
                        name = r.optString("name", sym).ifBlank { sym },
                        exchange = r.optString("exchange", "NSE").ifBlank { "NSE" },
                        assetType = r.optString("assetType", "EQ").ifBlank { "EQ" }.uppercase(),
                        mode = r.optString("mode", "delivery").ifBlank { "delivery" }.lowercase(),
                        suggestedAmount = r.optDouble("suggestedAmount", 0.0).takeIf { !it.isNaN() } ?: 0.0,
                        suggestedQty = r.optDouble("suggestedQty", 0.0).takeIf { !it.isNaN() } ?: 0.0,
                        reason = r.optString("reason").trim(),
                    )
                }

                list.add(
                    QuizScenario(
                        id = id,
                        title = obj.optString("title").trim().ifBlank { "Market Check" },
                        emoji = obj.optString("emoji", "📈").ifBlank { "📈" },
                        trapTag = obj.optString("trapTag", "Market Trap").ifBlank { "Market Trap" },
                        topic = obj.optString("topic").trim(),
                        levelId = normalizeLevelId(obj.optString("levelId")),
                        situation = obj.optString("situation").trim(),
                        question = obj.optString("question").trim(),
                        options = options,
                        correctOptionId = obj.optString("correctOptionId").trim().lowercase(),
                        retryHint = obj.optString("retryHint").trim(),
                        correctExplanation = obj.optString("correctExplanation").trim(),
                        moreInfo = obj.optString("moreInfo").trim(),
                        humorWin = obj.optString("humorWin").trim(),
                        humorFail = obj.optString("humorFail").trim(),
                        outcomes = outcomesMap,
                        recommendation = rec,
                    ),
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getProgress(): QuizLocalProgress {
        val completed = prefs.getStringSet(KEY_COMPLETED_IDS, emptySet())?.toSet() ?: emptySet()
        val mastered = prefs.getStringSet(KEY_MASTERED_IDS, emptySet())?.toSet() ?: emptySet()
        val xpJsonStr = prefs.getString(KEY_XP_BY_LEVEL, "{}") ?: "{}"
        val xpMap = mutableMapOf<String, Int>()
        runCatching {
            val xpObj = JSONObject(xpJsonStr)
            val keys = xpObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                xpMap[normalizeLevelId(k)] = xpObj.optInt(k, 0)
            }
        }
        return QuizLocalProgress(
            completedIds = completed,
            masteredIds = mastered,
            xpByLevel = xpMap,
            score = prefs.getInt(KEY_SCORE, 0),
            streak = prefs.getInt(KEY_STREAK, 0),
            bestStreak = prefs.getInt(KEY_BEST_STREAK, 0),
            roundsPlayed = prefs.getInt(KEY_ROUNDS_PLAYED, 0),
            updatedAt = prefs.getString(KEY_UPDATED_AT, "").orEmpty(),
        )
    }

    private fun saveProgress(p: QuizLocalProgress) {
        val xpObj = JSONObject()
        p.xpByLevel.forEach { (k, v) -> xpObj.put(normalizeLevelId(k), v) }
        prefs.edit()
            .putStringSet(KEY_COMPLETED_IDS, p.completedIds)
            .putStringSet(KEY_MASTERED_IDS, p.masteredIds)
            .putString(KEY_XP_BY_LEVEL, xpObj.toString())
            .putInt(KEY_SCORE, p.score)
            .putInt(KEY_STREAK, p.streak)
            .putInt(KEY_BEST_STREAK, p.bestStreak)
            .putInt(KEY_ROUNDS_PLAYED, p.roundsPlayed)
            .putString(KEY_UPDATED_AT, p.updatedAt)
            .apply()
    }

    /**
     * Groups scenarios in the given level by their `topic` so users can play one chapter at a time.
     */
    fun getChapters(levelId: String): List<QuizChapter> {
        val normalized = normalizeLevelId(levelId)
        val all = getAllScenarios()
        if (all.isEmpty()) return emptyList()

        val levelPool = all.filter { it.levelId == normalized }.ifEmpty { all }
        val progress = getProgress()
        val grouped = LinkedHashMap<String, MutableList<QuizScenario>>()
        levelPool.forEach { scenario ->
            val key = scenario.topic.ifBlank { scenario.trapTag }.ifBlank { "General" }.trim()
            grouped.getOrPut(key) { mutableListOf() }.add(scenario)
        }
        return grouped.map { (topic, list) ->
            val masteredCount = list.count { it.id in progress.masteredIds }
            val (badgeEmoji, badgeTitle) = badgeForTopic(topic)
            QuizChapter(
                topic = topic,
                emoji = list.firstOrNull { it.emoji.isNotBlank() }?.emoji ?: "📘",
                totalCount = list.size,
                masteredCount = masteredCount,
                isComplete = list.isNotEmpty() && masteredCount >= list.size,
                badgeEmoji = badgeEmoji,
                badgeTitle = badgeTitle,
            )
        }
    }

    /**
     * Returns all completed chapters (earned badges) for the given level.
     */
    fun earnedBadges(levelId: String): List<QuizChapter> {
        return getChapters(levelId).filter { it.isComplete }
    }

    /**
     * Builds an instant 5-question session from a single chapter topic (unseen first).
     */
    fun buildChapterSession(
        levelId: String,
        chapterTopic: String,
        count: Int = DEFAULT_SESSION_SIZE,
    ): List<QuizScenario> {
        val normalized = normalizeLevelId(levelId)
        val all = getAllScenarios()
        if (all.isEmpty()) return emptyList()

        val levelPool = all.filter { it.levelId == normalized }.ifEmpty { all }
        val target = chapterTopic.trim()
        val chapterPool = if (target.isNotBlank()) {
            levelPool.filter {
                val key = it.topic.ifBlank { it.trapTag }.ifBlank { "General" }.trim()
                key.equals(target, ignoreCase = true)
            }.ifEmpty {
                val low = target.lowercase()
                levelPool.filter { "${it.topic} ${it.trapTag}".lowercase().contains(low) }
            }.ifEmpty { levelPool }
        } else {
            levelPool
        }

        val progress = getProgress()
        val unseen = chapterPool.filter { it.id !in progress.completedIds }.shuffled()
        val seen = chapterPool.filter { it.id in progress.completedIds }.shuffled()
        val combined = (unseen + seen).distinctBy { it.id }.toMutableList()

        if (combined.size < count) {
            val extra = levelPool.filter { cand -> combined.none { it.id == cand.id } }.shuffled()
            combined.addAll(extra)
        }

        return combined.take(count).map { scenario ->
            scenario.copy(options = scenario.options.shuffled())
        }
    }

    /**
     * Builds an instant 5-question session locally for the selected levelId.
     * Prefers unseen scenarios first, and shuffles options cleanly.
     */
    fun buildSession(
        levelId: String,
        topic: String = "",
        size: Int = DEFAULT_SESSION_SIZE,
    ): List<QuizScenario> {
        val normalized = normalizeLevelId(levelId)
        val all = getAllScenarios()
        if (all.isEmpty()) return emptyList()

        val levelPool = all.filter { it.levelId == normalized }.ifEmpty { all }
        val topicFiltered = if (topic.isNotBlank()) {
            val needle = topic.replace("_", " ").trim().lowercase()
            val needleWords = needle.split(" ").filter { it.length >= 3 }
            levelPool.filter { s ->
                val hay = "${s.topic} ${s.trapTag} ${s.title}".lowercase()
                hay.contains(needle) || needleWords.any { hay.contains(it) }
            }.takeIf { it.isNotEmpty() } ?: levelPool
        } else {
            levelPool
        }

        val progress = getProgress()
        val unseen = topicFiltered.filter { it.id !in progress.completedIds }.shuffled()
        val seen = topicFiltered.filter { it.id in progress.completedIds }.shuffled()
        val combined = (unseen + seen).distinctBy { it.id }.toMutableList()

        if (combined.size < size) {
            val extra = levelPool.filter { cand -> combined.none { it.id == cand.id } }.shuffled()
            combined.addAll(extra)
        }

        return combined.take(size).map { scenario ->
            scenario.copy(options = scenario.options.shuffled())
        }
    }

    /**
     * Records a resolved round locally and updates mastery/XP/streak immediately.
     */
    fun recordRoundResult(
        scenario: QuizScenario,
        won: Boolean,
        scoreDelta: Int,
    ): QuizLocalProgress {
        val current = getProgress()
        val nextCompleted = current.completedIds + scenario.id
        val nextMastered = if (won) current.masteredIds + scenario.id else current.masteredIds
        val nextStreak = if (won) current.streak + 1 else 0
        val nextBestStreak = maxOf(current.bestStreak, nextStreak)
        val nextScore = (current.score + scoreDelta).coerceAtLeast(0)
        val nextRounds = current.roundsPlayed + 1
        val lvl = normalizeLevelId(scenario.levelId)
        val nextXpMap = current.xpByLevel.toMutableMap()
        if (scoreDelta > 0) {
            nextXpMap[lvl] = (nextXpMap[lvl] ?: 0) + scoreDelta
        }
        val updated = QuizLocalProgress(
            completedIds = nextCompleted,
            masteredIds = nextMastered,
            xpByLevel = nextXpMap,
            score = nextScore,
            streak = nextStreak,
            bestStreak = nextBestStreak,
            roundsPlayed = nextRounds,
            updatedAt = Instant.now().toString(),
        )
        saveProgress(updated)
        return updated
    }

    fun getLevelMastery(levelId: String): LevelMasteryProgress {
        val norm = normalizeLevelId(levelId)
        val progress = getProgress()
        val prefix = "${norm}_"
        val masteredForLevel = progress.masteredIds.count { id ->
            id.startsWith(prefix, ignoreCase = true)
        }
        val idx = LEVEL_ORDER.indexOf(norm).coerceAtLeast(0)
        val nextId = LEVEL_ORDER.getOrNull(idx + 1)
        val pct = (masteredForLevel.toFloat() / TARGET_FOR_NEXT_TIER.toFloat()).coerceIn(0f, 1f)
        return LevelMasteryProgress(
            levelId = norm,
            levelName = levelDisplayName(norm),
            nextLevelId = nextId,
            nextLevelName = nextId?.let { levelDisplayName(it) },
            masteredCount = masteredForLevel,
            targetForNext = TARGET_FOR_NEXT_TIER,
            pct = pct,
        )
    }

    fun getAllLevelMasteries(): Map<String, LevelMasteryProgress> {
        return LEVEL_ORDER.associateWith { getLevelMastery(it) }
    }

    fun resetLocalProgress() {
        prefs.edit().clear().apply()
    }

    /**
     * Resets completion, mastery, and XP for a single level only (leaving other levels intact).
     */
    fun resetLevelProgress(levelId: String): QuizLocalProgress {
        val norm = normalizeLevelId(levelId)
        val prefix = "${norm}_"
        val current = getProgress()
        val levelScenarioIds = getAllScenarios()
            .filter { it.levelId == norm }
            .map { it.id }
            .toSet()

        fun belongsToLevel(id: String): Boolean {
            return id in levelScenarioIds || id.startsWith(prefix, ignoreCase = true)
        }

        val nextCompleted = current.completedIds.filterNot { belongsToLevel(it) }.toSet()
        val nextMastered = current.masteredIds.filterNot { belongsToLevel(it) }.toSet()
        val nextXpMap = current.xpByLevel.toMutableMap().apply { put(norm, 0) }
        val updated = current.copy(
            completedIds = nextCompleted,
            masteredIds = nextMastered,
            xpByLevel = nextXpMap,
            updatedAt = Instant.now().toString(),
        )
        saveProgress(updated)
        return updated
    }

    fun toSyncPayload(currentLevel: String): JSONObject {
        val p = getProgress()
        val normLevel = normalizeLevelId(currentLevel)
        val xpObj = JSONObject()
        LEVEL_ORDER.forEach { lvl -> xpObj.put(lvl, p.xpByLevel[lvl] ?: 0) }
        val masteryObj = JSONObject()
        LEVEL_ORDER.forEach { lvl ->
            val m = getLevelMastery(lvl)
            masteryObj.put(
                lvl,
                JSONObject()
                    .put("masteredCount", m.masteredCount)
                    .put("targetForNext", m.targetForNext)
                    .put("pct", (m.pct * 100f).toInt()),
            )
        }
        return JSONObject()
            .put("currentLevel", normLevel)
            .put("completedIds", JSONArray(p.completedIds.toList()))
            .put("masteredIds", JSONArray(p.masteredIds.toList()))
            .put("xpByLevel", xpObj)
            .put("masteryByLevel", masteryObj)
            .put("score", p.score)
            .put("streak", p.streak)
            .put("bestStreak", p.bestStreak)
            .put("roundsPlayed", p.roundsPlayed)
            .put("updatedAt", p.updatedAt.ifBlank { Instant.now().toString() })
    }

    fun applyServerProgress(json: JSONObject): QuizLocalProgress {
        val root = json.optJSONObject("progress")
            ?: json.optJSONObject("state")
            ?: json
        val current = getProgress()

        val serverCompleted = root.optJSONArray("completedIds").toStringSet()
        val serverMastered = root.optJSONArray("masteredIds").toStringSet()
        val mergedCompleted = current.completedIds + serverCompleted
        val mergedMastered = current.masteredIds + serverMastered

        val mergedXp = current.xpByLevel.toMutableMap()
        root.optJSONObject("xpByLevel")?.let { xpObj ->
            val keys = xpObj.keys()
            while (keys.hasNext()) {
                val k = normalizeLevelId(keys.next())
                val sv = xpObj.optInt(k, 0)
                mergedXp[k] = maxOf(mergedXp[k] ?: 0, sv)
            }
        }

        val serverScore = root.optInt("score", 0)
        val serverStreak = root.optInt("streak", current.streak)
        val serverBest = root.optInt("bestStreak", 0)
        val serverRounds = root.optInt("roundsPlayed", 0)
        val serverUpdated = root.optString("updatedAt").orEmpty()

        val merged = QuizLocalProgress(
            completedIds = mergedCompleted,
            masteredIds = mergedMastered,
            xpByLevel = mergedXp,
            score = maxOf(current.score, serverScore),
            streak = if (current.updatedAt.isBlank() && serverUpdated.isNotBlank()) serverStreak else current.streak,
            bestStreak = maxOf(current.bestStreak, serverBest),
            roundsPlayed = maxOf(current.roundsPlayed, serverRounds),
            updatedAt = maxOf(current.updatedAt, serverUpdated).ifBlank { Instant.now().toString() },
        )
        saveProgress(merged)
        return merged
    }

    private fun JSONArray?.toStringSet(): Set<String> {
        if (this == null) return emptySet()
        val set = mutableSetOf<String>()
        for (i in 0 until length()) {
            val s = optString(i).trim()
            if (s.isNotBlank()) set.add(s)
        }
        return set
    }

    companion object {
        private const val PREFS_NAME = "arthasutra_quiz_local"
        private const val ASSET_FILE = "quiz_library_500.json"
        private const val DEFAULT_SESSION_SIZE = 5
        const val TARGET_FOR_NEXT_TIER = 25

        private const val KEY_COMPLETED_IDS = "completedIds"
        private const val KEY_MASTERED_IDS = "masteredIds"
        private const val KEY_XP_BY_LEVEL = "xpByLevel"
        private const val KEY_SCORE = "score"
        private const val KEY_STREAK = "streak"
        private const val KEY_BEST_STREAK = "bestStreak"
        private const val KEY_ROUNDS_PLAYED = "roundsPlayed"
        private const val KEY_UPDATED_AT = "updatedAt"

        val LEVEL_ORDER = listOf("rookie", "intermediate", "expert", "super_expert")

        fun normalizeLevelId(raw: String?): String {
            return when (raw?.trim()?.lowercase()) {
                "intermediate", "strategist", "builder" -> "intermediate"
                "expert", "tactician", "sharp" -> "expert"
                "super_expert", "grandmaster", "apex" -> "super_expert"
                else -> "rookie"
            }
        }

        fun levelDisplayName(levelId: String): String {
            return when (normalizeLevelId(levelId)) {
                "intermediate" -> "Strategist"
                "expert" -> "Tactician"
                "super_expert" -> "Grandmaster"
                else -> "Rookie"
            }
        }

        private val CHAPTER_BADGE_MAP: Map<String, Pair<String, String>> = mapOf(
            "asset allocation" to ("⚖️" to "Asset Architect"),
            "capital allocation" to ("🏗️" to "Capital Boss"),
            "direct vs regular mf" to ("💸" to "Fee Hawk"),
            "discount rates" to ("📐" to "Rate Wizard"),
            "diversification" to ("🎯" to "Balance Pro"),
            "earnings reaction" to ("📰" to "Earnings Ace"),
            "emergency & cash" to ("🏦" to "Cash Guard"),
            "event volatility" to ("🌪️" to "Calm Trader"),
            "f&o basics" to ("⚡" to "Risk Tactician"),
            "fomo & hype" to ("🛡️" to "FOMO Shield"),
            "fx & export plays" to ("🌍" to "FX Navigator"),
            "factor exposure" to ("🧬" to "Factor Quant"),
            "global liquidity" to ("🌊" to "Macro Surfer"),
            "governance & balance sheet" to ("🔍" to "Audit Sleuth"),
            "market breadth" to ("📊" to "Breadth Scout"),
            "performance chasing" to ("🧊" to "Cool Head"),
            "portfolio cleanup" to ("🧹" to "Clutter Cutter"),
            "portfolio construction" to ("🧩" to "Builder Pro"),
            "rbi policy" to ("🏛️" to "Policy Watcher"),
            "risk management" to ("🦺" to "Risk Guardian"),
            "sip discipline" to ("📈" to "SIP Ninja"),
            "stcg vs ltcg" to ("🧾" to "Tax Saver"),
            "valuation & cycles" to ("⏳" to "Cycle Reader"),
        )

        fun badgeForTopic(topic: String): Pair<String, String> {
            val clean = topic.trim()
            return CHAPTER_BADGE_MAP[clean.lowercase()]
                ?: ("🏅" to "${clean.ifBlank { "Quiz" }} Pro")
        }

        @Volatile
        private var instance: QuizLibraryStore? = null

        fun getInstance(context: Context): QuizLibraryStore {
            return instance ?: synchronized(this) {
                instance ?: QuizLibraryStore(context.applicationContext).also { instance = it }
            }
        }
    }
}
