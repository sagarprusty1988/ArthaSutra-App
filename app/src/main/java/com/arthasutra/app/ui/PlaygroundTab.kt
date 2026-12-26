package com.arthasutra.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arthasutra.app.data.AiApp
import com.arthasutra.app.data.LevelMasteryProgress
import com.arthasutra.app.data.QuizChapter
import com.arthasutra.app.data.QuizLibraryStore
import com.arthasutra.app.data.QuizRecommendation
import com.arthasutra.app.data.QuizScenario
import com.arthasutra.app.data.ResearchSuggestion
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

private const val SESSION_TOTAL_QUESTIONS = 5
private const val MAX_ATTEMPTS = 2
private const val QUESTION_TIMER_SECONDS = 30

private data class GameRecommendation(
    val symbol: String,
    val name: String,
    val exchange: String,
    val assetType: String,
    val mode: String,
    val suggestedAmount: Double,
    val suggestedQty: Double,
    val reason: String,
)

private data class SessionRoundResult(
    val roundNumber: Int,
    val emoji: String,
    val title: String,
    val verdict: String,
    val scoreDelta: Int,
    val won: Boolean,
)

private data class GameConsequence(
    val userMove: String,
    val verdict: String,
    val scoreDelta: Int,
    val reply: String,
    val punchline: String,
    val hint: String,
    val followUpQuestion: String,
    val status: String,
    val roundResolved: Boolean,
    val recommendation: GameRecommendation?,
)

private data class PlaygroundMissionData(
    val title: String,
    val summary: String,
    val primaryPick: GameRecommendation?,
    val secondaryPick: GameRecommendation?,
)

private fun parseGameRecommendation(obj: JSONObject?): GameRecommendation? {
    if (obj == null) return null
    val sym = obj.optString("symbol").trim().uppercase()
    if (sym.isBlank() || sym == "NULL") return null
    return GameRecommendation(
        symbol = sym,
        name = obj.optString("name", sym).ifBlank { sym },
        exchange = obj.optString("exchange", "NSE").ifBlank { "NSE" },
        assetType = obj.optString("assetType", "EQ").ifBlank { "EQ" }.uppercase(),
        mode = obj.optString("mode", "delivery").ifBlank { "delivery" }.lowercase(),
        suggestedAmount = obj.optDouble("suggestedAmount", 0.0).takeIf { !it.isNaN() } ?: 0.0,
        suggestedQty = obj.optDouble("suggestedQty", 0.0).takeIf { !it.isNaN() } ?: 0.0,
        reason = obj.optString("reason").trim(),
    )
}

private fun parsePlaygroundMission(obj: JSONObject?): PlaygroundMissionData? {
    if (obj == null || obj.length() == 0) return null
    val primary = parseGameRecommendation(obj.optJSONObject("primaryPick"))
    val secondary = parseGameRecommendation(obj.optJSONObject("secondaryPick"))
    if (primary == null && secondary == null) return null
    return PlaygroundMissionData(
        title = obj.optString("title").ifBlank { "Your Playground Mission" },
        summary = obj.optString("summary").ifBlank { obj.optString("description") },
        primaryPick = primary,
        secondaryPick = secondary,
    )
}

private fun jsonArrayToStringSet(arr: JSONArray?): Set<String> {
    if (arr == null) return emptySet()
    val set = mutableSetOf<String>()
    for (i in 0 until arr.length()) {
        val v = arr.optString(i).trim().lowercase()
        if (v.isNotBlank()) set.add(v)
    }
    return set
}

private fun parseSessionRounds(arr: JSONArray?): List<SessionRoundResult> {
    if (arr == null) return emptyList()
    return (0 until arr.length()).mapNotNull { idx ->
        val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
        val verdict = obj.optString("verdict").ifBlank { "logged" }.lowercase()
        val delta = obj.optInt("scoreDelta", obj.optInt("score", 0))
        val won = when {
            obj.has("correct") -> obj.optBoolean("correct", false)
            obj.has("won") -> obj.optBoolean("won", false)
            else -> verdict in listOf("sharp", "solid", "win", "correct", "great", "disciplined") || delta >= 15
        }
        SessionRoundResult(
            roundNumber = obj.optInt("round", obj.optInt("index", idx + 1)),
            emoji = obj.optString("emoji").ifBlank { if (won) "🎯" else "💥" },
            title = obj.optString("title").ifBlank { "Q${idx + 1}" },
            verdict = verdict,
            scoreDelta = delta,
            won = won,
        )
    }
}

/**
 * Full-screen swipeable Playground tab (no popup!).
 * Features a crisp Game | Simulator segmented toggle:
 * - Game: 5-Question Finance Literacy Arena Quiz with AI binding warning, 2-attempt rule, & Playground Mission handoff.
 * - Simulator: Simple tabular dummy-₹ paper trading with instant + (buy) and - (sell) buttons.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PlaygroundTab(
    simulationJson: JSONObject,
    agentSuggestions: List<ResearchSuggestion> = emptyList(),
    gameStateJson: JSONObject = JSONObject(),
    investorLevelJson: JSONObject = JSONObject(),
    mcpConnected: Boolean = false,
    quizStore: QuizLibraryStore? = null,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit,
    onSyncGameProgress: () -> Unit = {},
    onStartGame: (topic: String, newSession: Boolean, onDone: (ok: Boolean, res: JSONObject, err: String) -> Unit) -> Unit = { _, _, cb -> cb(false, JSONObject(), "Unavailable") },
    onPrefetchGame: () -> Unit = {},
    onAnswerGame: (optionId: String, message: String, onDone: (ok: Boolean, res: JSONObject, err: String) -> Unit) -> Unit = { _, _, cb -> cb(false, JSONObject(), "Unavailable") },
    onResetGame: (onDone: (ok: Boolean, res: JSONObject, err: String) -> Unit) -> Unit = { cb -> cb(false, JSONObject(), "Unavailable") },
    onOpenAiSetupTab: () -> Unit = {},
    onOpenAiChat: (initialPrompt: String) -> Unit = {},
    onSearchInstruments: suspend (query: String, type: String) -> List<JSONObject> = { _, _ -> emptyList() },
    onSetCapital: (startingCash: Double, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit = { _, cb -> cb(false, "Unavailable") },
    onTrade: (SimOrderRequest, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit,
    onReset: (startingCash: Double?, onDone: (ok: Boolean, msg: String) -> Unit) -> Unit,
    onCopyPrompt: (label: String, prompt: String) -> Unit = { _, _ -> },
    onOpenUrl: (String) -> Unit = {},
) {
    val colors = semanticColors()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    // Theme-aware tonal accent colors for Arena Game & Simulator
    val indigoAccent = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
    val tealAccent = if (isDark) Color(0xFF2DD4BF) else Color(0xFF0D9488)
    val goldAccent = if (isDark) Color(0xFFFBBF24) else Color(0xFFB45309)

    var activeMode by remember { mutableStateOf("game") } // "game" | "simulator"
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<JSONObject>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchDoneFor by remember { mutableStateOf("") }
    var newOrderMode by remember { mutableStateOf("delivery") } // intraday | delivery | lumpsum
    var prefillHint by remember { mutableStateOf<GameRecommendation?>(null) }
    var missionSecondaryHint by remember { mutableStateOf<GameRecommendation?>(null) }
    var categoryFilter by remember { mutableStateOf("all") } // all | eq | mf | etf | intraday | delivery
    var showAskAi by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var busyRowKey by remember { mutableStateOf<String?>(null) }
    var statusMsg by remember { mutableStateOf("") }
    var statusIsError by remember { mutableStateOf(false) }
    var expandedKey by remember { mutableStateOf<String?>(null) }
    var showEditCapital by remember { mutableStateOf(false) }

    // Local-first 500-scenario offline quiz store (<5ms transitions, zero AI tokens)
    val context = LocalContext.current
    val resolvedQuizStore = remember(context, quizStore) { quizStore ?: QuizLibraryStore.getInstance(context) }
    var localProgress by remember(resolvedQuizStore) { mutableStateOf(resolvedQuizStore.getProgress()) }
    var localSessionQueue by remember { mutableStateOf<List<QuizScenario>>(emptyList()) }
    var localSessionIndex by remember { mutableStateOf(0) }
    var showMoreInfoSheet by remember { mutableStateOf(false) }
    var selectedChapterTopic by remember { mutableStateOf("") }
    var sessionMasteryBefore by remember { mutableStateOf<LevelMasteryProgress?>(null) }
    var sessionTakeaways by remember { mutableStateOf<List<String>>(emptyList()) }
    var lastReactionEmoji by remember { mutableStateOf("") }
    var reactionTriggerKey by remember { mutableStateOf(0) }
    var isTimeoutRetry by remember { mutableStateOf(false) }
    var timedOutWaitingRetry by remember { mutableStateOf(false) }
    var headerCollapsed by remember { mutableStateOf(true) }
    var overviewChapter by remember { mutableStateOf<QuizChapter?>(null) }
    var timerResetKey by remember { mutableStateOf(0) }
    var replayAnimTick by remember { mutableStateOf(0) }
    var showResetLevelConfirm by remember { mutableStateOf(false) }

    // Arena Game local state
    var localGameScenario by remember { mutableStateOf<JSONObject?>(null) }
    var localLastAnswer by remember { mutableStateOf<JSONObject?>(null) }
    var localEliminatedIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var localGameTurns by remember { mutableStateOf<List<GameConsequence>>(emptyList()) }
    var localSessionRounds by remember { mutableStateOf<List<SessionRoundResult>>(emptyList()) }
    var localAttemptsUsed by remember { mutableStateOf(0) }
    var localRoundResolved by remember { mutableStateOf(false) }
    var localRoundStatus by remember { mutableStateOf("") } // "" | "retry" | "resolved"
    var localRoastMessage by remember { mutableStateOf("") }
    var localHintMessage by remember { mutableStateOf("") }
    var localCorrectOptionId by remember { mutableStateOf("") }
    var localSessionComplete by remember { mutableStateOf(false) }
    var localMission by remember { mutableStateOf<PlaygroundMissionData?>(null) }
    var gameInputText by remember { mutableStateOf("") }
    var gameBusy by remember { mutableStateOf(false) }
    var gameError by remember { mutableStateOf("") }
    var selectedTopic by remember { mutableStateOf("") }

    val stateObj = gameStateJson.optJSONObject("state") ?: gameStateJson
    val aiStatusObj = gameStateJson.optJSONObject("aiStatus") ?: stateObj.optJSONObject("aiStatus")
    val aiConnected = aiStatusObj?.optBoolean("connected", false) ?: false
    val aiBadgeColor = aiStatusObj?.optString("badgeColor").orEmpty().lowercase()
    val aiShowWarning = !aiConnected || aiBadgeColor == "red"
    val aiReason = aiStatusObj?.optString("reason").orEmpty()
    val aiLabel = aiStatusObj?.optString("label").orEmpty()
    val aiProvider = aiStatusObj?.optString("provider").orEmpty()
    val aiModelId = aiStatusObj?.optString("modelId").orEmpty()

    val levelObj = investorLevelJson.takeIf { it.length() > 0 }
        ?: gameStateJson.optJSONObject("level")
        ?: JSONObject()
    val activeLevelId = remember(levelObj) {
        QuizLibraryStore.normalizeLevelId(levelObj.optString("id").ifBlank { levelObj.optString("name") })
    }
    val levelName = levelObj.optString("name").ifBlank { QuizLibraryStore.levelDisplayName(activeLevelId) }
    val levelBadge = levelObj.optString("badge").ifBlank { "Hungriest" }
    val mastery = remember(activeLevelId, localProgress) {
        resolvedQuizStore.getLevelMastery(activeLevelId)
    }
    val chapters = remember(activeLevelId, localProgress) {
        resolvedQuizStore.getChapters(activeLevelId)
    }
    val earnedChapterBadges = remember(activeLevelId, localProgress) {
        resolvedQuizStore.earnedBadges(activeLevelId)
    }
    LaunchedEffect(activeLevelId, chapters) {
        if (chapters.isNotEmpty() && chapters.none { it.topic.equals(selectedChapterTopic, true) }) {
            selectedChapterTopic = chapters.firstOrNull { !it.isComplete }?.topic
                ?: chapters.first().topic
        }
    }
    val activeChapterIdx = remember(chapters, selectedChapterTopic) {
        chapters.indexOfFirst { it.topic.equals(selectedChapterTopic, true) }.coerceAtLeast(0)
    }
    val nextChapter = remember(chapters, activeChapterIdx) {
        if (chapters.size <= 1) chapters.firstOrNull()
        else chapters[(activeChapterIdx + 1) % chapters.size]
    }

    val gameScore = maxOf(localProgress.score, stateObj.optInt("score", 0))
    val gameStreak = localProgress.streak
    val sessionTotal = SESSION_TOTAL_QUESTIONS
    val sessionRounds = localSessionRounds
    val sessionComplete = localSessionComplete

    val activeQuizScenario = localSessionQueue.getOrNull(localSessionIndex)
    val currentScenario = activeQuizScenario?.let { localGameScenario ?: it.toJsonObject() }
        ?: localGameScenario
    val activeMission = localMission

    // Refresh local progress snapshot whenever gameStateJson updates from server sync
    LaunchedEffect(gameStateJson) {
        localProgress = resolvedQuizStore.getProgress()
    }

    val startingCash = simulationJson.optDouble("startingCash", 1_000_000.0)
    val cash = simulationJson.optDouble("cash", startingCash)
    val invested = simulationJson.optDouble("totalInvested", 0.0)
    val totalVal = simulationJson.optDouble("totalCurrentValue", cash)
    val totalPnl = simulationJson.optDouble("totalPnl", 0.0)
    val totalRetPct = simulationJson.optDouble("totalReturnPct", 0.0)
    val positionsArr = simulationJson.optJSONArray("positions") ?: JSONArray()
    val pnlColor = if (totalPnl >= 0.0) colors.green else colors.red
    val allPositions = (0 until positionsArr.length()).mapNotNull { positionsArr.optJSONObject(it) }
    val filteredPositions = remember(allPositions, categoryFilter) {
        allPositions.filter { p ->
            val pType = p.optString("assetType", "EQ").uppercase()
            val pMode = p.optString("orderMode", "delivery").lowercase()
            val pSym = p.optString("symbol").uppercase()
            val pIsMf = pType == "MF" || pSym.startsWith("INF")
            val pIsEtf = pType == "ETF"
            when (categoryFilter) {
                "eq" -> !pIsMf && !pIsEtf
                "mf" -> pIsMf
                "etf" -> pIsEtf
                "intraday" -> pMode == "intraday"
                "delivery" -> pMode == "delivery" || pMode == "lumpsum"
                else -> true
            }
        }
    }
    val askAiPrompt = remember(cash, invested, totalPnl, allPositions) {
        val syms = allPositions.take(8).mapNotNull { it.optString("symbol").takeIf { s -> s.isNotBlank() } }.joinToString(", ")
        "Use my Playground MCP tool (get_simulation_portfolio) and review my dummy portfolio: " +
            "Cash ${formatInr(cash, 0)}, Invested ${formatInr(invested, 0)}, P&L ${formatInr(totalPnl, 0)}" +
            (if (syms.isNotBlank()) ", holdings: $syms" else "") +
            ". Give concise educational risk & diversification feedback."
    }

    fun applyNewScenario(scen: JSONObject?, clearSession: Boolean) {
        localGameScenario = scen
        localLastAnswer = null
        localEliminatedIds = jsonArrayToStringSet(scen?.optJSONArray("eliminatedOptionIds"))
        localAttemptsUsed = scen?.optInt("attemptsUsed", 0) ?: 0
        localRoundResolved = scen?.optBoolean("roundResolved", false) ?: false
        localRoundStatus = scen?.optString("status").orEmpty().lowercase()
        localRoastMessage = ""
        localHintMessage = ""
        localCorrectOptionId = if (localRoundResolved) scen?.optString("correctOptionId").orEmpty().lowercase() else ""
        isTimeoutRetry = false
        timedOutWaitingRetry = false
        timerResetKey += 1
        replayAnimTick += 1
        if (clearSession) {
            localSessionRounds = emptyList()
            localSessionComplete = false
            localMission = null
            localGameTurns = emptyList()
            sessionTakeaways = emptyList()
            lastReactionEmoji = ""
        }
    }

    fun toGameRec(rec: QuizRecommendation?): GameRecommendation? {
        rec ?: return null
        return GameRecommendation(
            symbol = rec.symbol,
            name = rec.name,
            exchange = rec.exchange,
            assetType = rec.assetType,
            mode = rec.mode,
            suggestedAmount = rec.suggestedAmount,
            suggestedQty = rec.suggestedQty,
            reason = rec.reason,
        )
    }

    fun buildLocalMission(queue: List<QuizScenario>): PlaygroundMissionData? {
        val recs = queue.mapNotNull { toGameRec(it.recommendation) }.distinctBy { it.symbol }
        val primary = recs.firstOrNull() ?: return null
        val secondary = recs.drop(1).firstOrNull()
        val wins = localSessionRounds.count { it.won }
        return PlaygroundMissionData(
            title = if (wins >= 4) "Sharp Run! Practice Your Picks" else "Turn Insights Into Action",
            summary = "You scored $wins/$sessionTotal on $levelName. Try these practice picks in the Simulator with dummy ₹.",
            primaryPick = primary,
            secondaryPick = secondary,
        )
    }

    fun triggerStartGame(newSession: Boolean, chapterOverride: String? = null) {
        gameError = ""
        val targetChapter = chapterOverride ?: selectedChapterTopic
        if (chapterOverride != null) {
            selectedChapterTopic = chapterOverride
        }
        if (newSession || localSessionQueue.isEmpty()) {
            sessionMasteryBefore = resolvedQuizStore.getLevelMastery(activeLevelId)
            val freshQueue = if (targetChapter.isNotBlank()) {
                resolvedQuizStore.buildChapterSession(
                    levelId = activeLevelId,
                    chapterTopic = targetChapter,
                    count = SESSION_TOTAL_QUESTIONS,
                )
            } else {
                resolvedQuizStore.buildSession(
                    levelId = activeLevelId,
                    topic = selectedTopic,
                    size = SESSION_TOTAL_QUESTIONS,
                )
            }
            if (freshQueue.isEmpty()) {
                gameError = "Local quiz library unavailable."
                return
            }
            localSessionQueue = freshQueue
            localSessionIndex = 0
            applyNewScenario(freshQueue.first().toJsonObject(), clearSession = true)
        } else {
            val nextIdx = localSessionIndex + 1
            if (nextIdx >= localSessionQueue.size) {
                localSessionComplete = true
                localMission = buildLocalMission(localSessionQueue)
                onSyncGameProgress()
            } else {
                localSessionIndex = nextIdx
                applyNewScenario(localSessionQueue[nextIdx].toJsonObject(), clearSession = false)
            }
        }
    }

    fun submitLocalAnswer(optionId: String, userMoveText: String, isTimeout: Boolean = false) {
        val scen = activeQuizScenario ?: return
        if (localRoundResolved) return
        val normOpt = optionId.trim().lowercase()
        val correctId = scen.correctOptionId.lowercase()
        val isCorrect = when {
            isTimeout -> false
            normOpt.isNotBlank() -> normOpt == correctId
            else -> {
                val correctLabel = scen.options.firstOrNull { it.id.equals(correctId, true) }?.label.orEmpty().lowercase()
                val moveLow = userMoveText.trim().lowercase()
                val keywords = correctLabel.split(Regex("[^a-z0-9]+")).filter { it.length >= 4 }
                keywords.isNotEmpty() && keywords.count { moveLow.contains(it) } >= 1
            }
        }

        val outcome = if (!isTimeout && normOpt.isNotBlank()) scen.outcomes[normOpt] else null
        val nextAttempts = (localAttemptsUsed + 1).coerceAtMost(MAX_ATTEMPTS)
        localAttemptsUsed = nextAttempts

        if (!isCorrect && nextAttempts < MAX_ATTEMPTS) {
            // Attempt 1 wrong (or timeout): witty roast + hint, eliminate wrong choice, NEVER reveal answer
            localRoundStatus = "retry"
            localRoundResolved = false
            localCorrectOptionId = ""
            isTimeoutRetry = isTimeout
            if (!isTimeout && normOpt.isNotBlank()) {
                localEliminatedIds = localEliminatedIds + normOpt
            }
            lastReactionEmoji = if (isTimeout) "😬" else if (nextAttempts % 2 == 1) "🤔" else "😅"
            reactionTriggerKey += 1
            localRoastMessage = if (isTimeout) {
                "⏰ Time's up! Even the market closed faster than that! Take one quick second shot."
            } else {
                outcome?.reply?.takeIf { it.isNotBlank() }
                    ?: scen.humorFail.ifBlank { "Ooh, market trap spotted! Not quite — take another shot." }
            }
            localHintMessage = scen.retryHint.ifBlank { "Re-read the risk vs reward before locking in." }
            timerResetKey += 1
            return
        }

        // Round resolved (either correct on attempt 1/2, or attempt 2 wrong/timeout)
        localRoundStatus = "resolved"
        localRoundResolved = true
        localCorrectOptionId = correctId
        isTimeoutRetry = false
        val delta = when {
            isCorrect && nextAttempts == 1 -> outcome?.scoreDelta?.takeIf { it > 0 } ?: 20
            isCorrect -> 10
            else -> outcome?.scoreDelta?.takeIf { it < 0 } ?: -5
        }
        val verdictText = if (isCorrect) {
            if (nextAttempts == 1) "sharp" else "solid"
        } else {
            "trap"
        }
        lastReactionEmoji = when {
            isCorrect && nextAttempts == 1 -> if (localSessionIndex % 2 == 0) "🤩" else "🎉"
            isCorrect -> if (localSessionIndex % 2 == 0) "😎" else "🙌"
            isTimeout -> "😬"
            else -> "💡"
        }
        reactionTriggerKey += 1
        val punch = if (isCorrect) {
            outcome?.reply?.takeIf { it.isNotBlank() } ?: scen.humorWin
        } else if (isTimeout) {
            "⏰ Time's up! Even the market closed faster than that!"
        } else {
            outcome?.reply?.takeIf { it.isNotBlank() } ?: scen.humorFail
        }
        val replyText = scen.correctExplanation.ifBlank { outcome?.reply.orEmpty() }

        val takeawayCandidate = scen.correctExplanation
            .ifBlank { scen.moreInfo }
            .ifBlank { scen.title }
            .trim()
        if (takeawayCandidate.isNotBlank()) {
            val crisp = takeawayCandidate
                .substringBefore(". ")
                .trim()
                .let { if (it.length > 96) it.take(93).trimEnd() + "…" else it }
            sessionTakeaways = (sessionTakeaways + "${scen.emoji} $crisp").distinct().take(5)
        }

        localRoastMessage = punch
        localHintMessage = ""

        val updatedProgress = resolvedQuizStore.recordRoundResult(
            scenario = scen,
            won = isCorrect,
            scoreDelta = delta,
        )
        localProgress = updatedProgress

        val nextRoundEntry = SessionRoundResult(
            roundNumber = localSessionRounds.size + 1,
            emoji = scen.emoji,
            title = scen.title,
            verdict = verdictText,
            scoreDelta = delta,
            won = isCorrect,
        )
        val nextRoundsList = if (localSessionRounds.size < sessionTotal) {
            localSessionRounds + nextRoundEntry
        } else {
            localSessionRounds
        }
        localSessionRounds = nextRoundsList

        val consequence = GameConsequence(
            userMove = userMoveText,
            verdict = verdictText,
            scoreDelta = delta,
            reply = replyText,
            punchline = punch,
            hint = "",
            followUpQuestion = "",
            status = "resolved",
            roundResolved = true,
            recommendation = toGameRec(scen.recommendation),
        )
        localGameTurns = listOf(consequence) + localGameTurns

        if (nextRoundsList.size >= sessionTotal) {
            localMission = buildLocalMission(localSessionQueue)
        }
        // Silently sync local progress up to the server profile in background
        onSyncGameProgress()
    }

    LaunchedEffect(searchQuery) {
        val q = searchQuery.trim()
        if (q.length < 2) {
            searchResults = emptyList()
            isSearching = false
            searchDoneFor = ""
            return@LaunchedEffect
        }
        isSearching = true
        delay(300)
        searchResults = runCatching { onSearchInstruments(q, "all") }.getOrDefault(emptyList())
        searchDoneFor = q
        isSearching = false
    }

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
        ) {
            // 0. Crisp Game | Simulator Segmented Toggle
            item {
                val modes = listOf("game" to "Game", "simulator" to "Simulator")
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    modes.forEachIndexed { idx, (key, label) ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = idx, count = modes.size),
                            onClick = { activeMode = key },
                            selected = activeMode == key,
                            label = { Text(label, maxLines = 1, fontWeight = FontWeight.SemiBold) },
                        )
                    }
                }
            }

            if (activeMode == "game") {
                // Header tile: behaves like a Watchlist stock row (tap anywhere to expand/collapse)
                item {
                    val compactQNum = (sessionRounds.size + if (sessionComplete) 0 else 1).coerceIn(1, sessionTotal)
                    val activeChapter = chapters.getOrNull(activeChapterIdx)
                    val activeEmoji = activeChapter?.emoji ?: "📘"
                    val badgeStrip = earnedChapterBadges.take(3).joinToString(" ") { it.badgeEmoji }
                    val extraBadgeCount = (earnedChapterBadges.size - 3).coerceAtLeast(0)
                    val containerColor = if (headerCollapsed) {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                    } else {
                        indigoAccent.copy(alpha = 0.11f)
                    }
                    val borderColor = if (headerCollapsed) {
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    } else {
                        indigoAccent.copy(alpha = 0.28f)
                    }
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { headerCollapsed = !headerCollapsed },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = containerColor),
                        border = BorderStroke(1.dp, borderColor),
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Text(
                                        text = levelName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    if (earnedChapterBadges.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = colors.green.copy(alpha = 0.14f),
                                            border = BorderStroke(1.dp, colors.green.copy(alpha = 0.35f)),
                                        ) {
                                            Text(
                                                text = if (extraBadgeCount > 0) "$badgeStrip +$extraBadgeCount" else badgeStrip,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = colors.green,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            )
                                        }
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "${gameScore} pts • 🔥 $gameStreak",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                    Icon(
                                        imageVector = if (headerCollapsed) Icons.Rounded.ExpandMore else Icons.Rounded.ExpandLess,
                                        contentDescription = if (headerCollapsed) "Expand" else "Collapse",
                                        tint = if (headerCollapsed) MaterialTheme.colorScheme.onSurfaceVariant else indigoAccent,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }

                            AnimatedVisibility(visible = !headerCollapsed) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    HorizontalDivider(color = indigoAccent.copy(alpha = 0.18f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            IconBadge(Icons.Rounded.SportsEsports, indigoAccent)
                                            Column {
                                                Text(levelName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    StatusPill(levelBadge, indigoAccent)
                                                    if (!aiShowWarning) {
                                                        Surface(
                                                            shape = RoundedCornerShape(50),
                                                            color = colors.green.copy(alpha = 0.14f),
                                                            border = BorderStroke(1.dp, colors.green.copy(alpha = 0.35f)),
                                                        ) {
                                                            Text(
                                                                aiLabel.ifBlank { "AI Ready • Queue Ready" },
                                                                color = colors.green,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                fontWeight = FontWeight.SemiBold,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        IconButton(
                                            onClick = {
                                                resolvedQuizStore.resetLocalProgress()
                                                localProgress = resolvedQuizStore.getProgress()
                                                localSessionQueue = emptyList()
                                                localSessionIndex = 0
                                                applyNewScenario(null, clearSession = true)
                                                gameInputText = ""
                                                onResetGame { _, _, _ -> }
                                                onSyncGameProgress()
                                            },
                                            enabled = !gameBusy,
                                            modifier = Modifier.size(32.dp),
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset Game", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    // Compact Level Mastery Progress Bar + flexible Change Level chip
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                                        border = BorderStroke(1.dp, indigoAccent.copy(alpha = 0.18f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    text = if (mastery.nextLevelName != null) {
                                                        "${mastery.levelName} • ${mastery.masteredCount}/${mastery.targetForNext} → ${mastery.nextLevelName}"
                                                    } else {
                                                        "${mastery.levelName} • ${mastery.masteredCount} mastered"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = indigoAccent,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Surface(
                                                    onClick = { showResetLevelConfirm = true },
                                                    shape = RoundedCornerShape(50),
                                                    color = colors.red.copy(alpha = 0.12f),
                                                ) {
                                                    Text(
                                                        "Reset Level",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.red,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    )
                                                }
                                                Spacer(Modifier.width(6.dp))
                                                Surface(
                                                    onClick = onOpenAiSetupTab,
                                                    shape = RoundedCornerShape(50),
                                                    color = indigoAccent.copy(alpha = 0.14f),
                                                ) {
                                                    Text(
                                                        "Change Level",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = indigoAccent,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    )
                                                }
                                            }
                                            LinearProgressIndicator(
                                                progress = { mastery.pct },
                                                modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                                                color = indigoAccent,
                                                trackColor = indigoAccent.copy(alpha = 0.15f),
                                            )
                                        }
                                    }
                                    if (chapters.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            chapters.forEachIndexed { idx, ch ->
                                                val isSelected = ch.topic.equals(selectedChapterTopic, true)
                                                FilterChip(
                                                    selected = isSelected,
                                                    onClick = { overviewChapter = ch },
                                                    leadingIcon = if (ch.isComplete) {
                                                        {
                                                            Icon(
                                                                imageVector = Icons.Rounded.CheckCircle,
                                                                contentDescription = "Completed",
                                                                tint = colors.green,
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        }
                                                    } else null,
                                                    label = {
                                                        Text(
                                                            text = "Ch ${idx + 1}: ${ch.topic}",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = if (ch.isComplete) FontWeight.Bold else FontWeight.Medium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                        )
                                                    },
                                                    border = FilterChipDefaults.filterChipBorder(
                                                        enabled = true,
                                                        selected = isSelected,
                                                        borderColor = if (ch.isComplete) colors.green.copy(alpha = 0.70f) else MaterialTheme.colorScheme.outlineVariant,
                                                        selectedBorderColor = if (ch.isComplete) colors.green else indigoAccent,
                                                        borderWidth = if (ch.isComplete) 1.5.dp else 1.dp,
                                                        selectedBorderWidth = if (ch.isComplete) 1.5.dp else 1.dp,
                                                    ),
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        containerColor = if (ch.isComplete) colors.green.copy(alpha = 0.22f) else Color.Transparent,
                                                        labelColor = if (ch.isComplete) colors.green else MaterialTheme.colorScheme.onSurfaceVariant,
                                                        selectedContainerColor = if (ch.isComplete) colors.green.copy(alpha = 0.22f) else indigoAccent.copy(alpha = 0.18f),
                                                        selectedLabelColor = if (ch.isComplete) colors.green else indigoAccent,
                                                    ),
                                                )
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = indigoAccent.copy(alpha = 0.18f))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        MetricCell("Score", "$gameScore pts", valueColor = colors.green, modifier = Modifier.weight(1f))
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = colors.orange, modifier = Modifier.size(18.dp))
                                            MetricCell("Streak", "$gameStreak", valueColor = colors.orange)
                                        }
                                        MetricCell(
                                            "Quiz",
                                            "${sessionRounds.size.coerceAtMost(sessionTotal)}/$sessionTotal",
                                            valueColor = indigoAccent,
                                            modifier = Modifier.weight(0.8f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Prominent Red AI Binding Warning Card when AI is not connected
                if (aiShowWarning && !headerCollapsed) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.red.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, colors.red.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.ErrorOutline,
                                        contentDescription = "AI Not Connected",
                                        tint = colors.red,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "AI Not Connected • Playing Fast Curated Quiz",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.red,
                                        )
                                        Text(
                                            aiReason.ifBlank {
                                                if (aiProvider.isNotBlank() || aiModelId.isNotBlank()) {
                                                    "Check your $aiProvider ${aiModelId.ifBlank { "model" }} key in the AI tab for personalized live rounds."
                                                } else {
                                                    "Add a Gemini, OpenAI, or Claude key in the AI tab for fresh AI-generated scenarios."
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    FilledTonalButton(
                                        onClick = onOpenAiSetupTab,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.filledTonalButtonColors(
                                            containerColor = colors.red.copy(alpha = 0.18f),
                                            contentColor = colors.red,
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    ) {
                                        Text("Fix in AI Tab →", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Crisp Graphical 5-Step Quiz Session Progress Row (Q1–Q5)
                item {
                    val activeIdx = if (sessionComplete) sessionTotal else sessionRounds.size.coerceAtMost(sessionTotal - 1)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            for (i in 0 until sessionTotal) {
                                val doneRound = sessionRounds.getOrNull(i)
                                val isCurrent = !sessionComplete && i == activeIdx && currentScenario != null
                                val dotColor = when {
                                    doneRound != null -> when (doneRound.verdict) {
                                        "sharp", "solid", "win", "correct", "great", "disciplined" -> colors.green
                                        "risky", "retry" -> colors.amber
                                        else -> if (doneRound.won) colors.green else colors.red
                                    }
                                    isCurrent -> indigoAccent
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (doneRound != null) dotColor.copy(alpha = 0.18f)
                                                else if (isCurrent) indigoAccent.copy(alpha = 0.22f)
                                                else MaterialTheme.colorScheme.surface,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (doneRound != null) dotColor else if (isCurrent) indigoAccent else Color.Transparent,
                                            border = BorderStroke(
                                                width = if (isCurrent) 2.dp else 1.5.dp,
                                                color = dotColor,
                                            ),
                                            modifier = Modifier.size(if (isCurrent) 14.dp else 12.dp),
                                        ) {}
                                    }
                                    Text(
                                        "Q${i + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isCurrent || doneRound != null) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isCurrent) indigoAccent else if (doneRound != null) dotColor else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (i < sessionTotal - 1) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(2.dp)
                                            .padding(horizontal = 4.dp)
                                            .clip(RoundedCornerShape(1.dp))
                                            .background(
                                                if (doneRound != null) dotColor.copy(alpha = 0.6f)
                                                else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }

                if (gameError.isNotBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.red.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, colors.red.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(gameError, style = MaterialTheme.typography.bodySmall, color = colors.red, modifier = Modifier.padding(10.dp))
                        }
                    }
                }

                // 5/5 Mission Complete Scorecard -> Playground
                if (sessionComplete && (activeMission != null || sessionRounds.size >= sessionTotal)) {
                    val sessionTotalScore = sessionRounds.sumOf { it.scoreDelta }
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = goldAccent.copy(alpha = 0.13f),
                            ),
                            border = BorderStroke(1.5.dp, goldAccent.copy(alpha = 0.45f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    IconBadge(Icons.Rounded.EmojiEvents, goldAccent)
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Mission Complete! 5/5",
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold,
                                        )
                                        Text(
                                            activeMission?.title ?: "Quiz Complete • Ready to Practice",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    StatusPill(
                                        "${if (sessionTotalScore >= 0) "+" else ""}$sessionTotalScore pts",
                                        if (sessionTotalScore >= 0) colors.green else colors.red,
                                    )
                                }

                                val completedChapterBadge = chapters.firstOrNull {
                                    it.topic.equals(selectedChapterTopic, true) && it.isComplete
                                }
                                if (completedChapterBadge != null) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = colors.green.copy(alpha = 0.16f),
                                        border = BorderStroke(1.dp, colors.green.copy(alpha = 0.48f)),
                                    ) {
                                        Text(
                                            text = "🏅 Badge Unlocked: ${completedChapterBadge.badgeEmoji} ${completedChapterBadge.badgeTitle}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.green,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }

                                // 5 Round Emoji/Verdict Tiles
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    sessionRounds.take(sessionTotal).forEachIndexed { idx, r ->
                                        val tileColor = when (r.verdict) {
                                            "sharp", "solid", "win", "correct", "great", "disciplined" -> colors.green
                                            "risky" -> colors.amber
                                            else -> if (r.won) colors.green else colors.red
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = tileColor.copy(alpha = 0.14f),
                                            border = BorderStroke(1.dp, tileColor.copy(alpha = 0.35f)),
                                            modifier = Modifier.weight(1f),
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(r.emoji, fontSize = 18.sp)
                                                Text("Q${idx + 1}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = tileColor)
                                                Text(
                                                    "${if (r.scoreDelta >= 0) "+" else ""}${r.scoreDelta}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = tileColor,
                                                )
                                            }
                                        }
                                    }
                                }

                                if (activeMission != null) {
                                    if (activeMission.summary.isNotBlank()) {
                                        Text(
                                            activeMission.summary,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        activeMission.primaryPick?.let { pick ->
                                            val pColor = if (pick.assetType == "ETF") tealAccent else colors.blue
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = pColor.copy(alpha = 0.12f),
                                                border = BorderStroke(1.dp, pColor.copy(alpha = 0.32f)),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    StatusPill(pick.assetType, pColor)
                                                    Text(pick.symbol, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(pick.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                        activeMission.secondaryPick?.let { pick ->
                                            val sColor = when (pick.assetType) {
                                                "MF" -> colors.amber
                                                "ETF" -> tealAccent
                                                else -> colors.purple
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = sColor.copy(alpha = 0.12f),
                                                border = BorderStroke(1.dp, sColor.copy(alpha = 0.32f)),
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                    StatusPill(pick.assetType, sColor)
                                                    Text(pick.symbol, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(pick.name, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            val launchPick = activeMission.primaryPick ?: activeMission.secondaryPick
                                            if (launchPick != null) {
                                                prefillHint = launchPick
                                                missionSecondaryHint = if (launchPick == activeMission.primaryPick) activeMission.secondaryPick else null
                                                searchQuery = launchPick.symbol
                                                newOrderMode = when (launchPick.mode) {
                                                    "intraday", "lumpsum", "delivery" -> launchPick.mode
                                                    else -> "delivery"
                                                }
                                            }
                                            activeMode = "simulator"
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().height(50.dp),
                                    ) {
                                        Text("Launch Playground Mission →", fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Live Level Tracker Update Card (masteryBefore -> masteryAfter)
                                val beforeSnapshot = sessionMasteryBefore
                                val afterMastery = resolvedQuizStore.getLevelMastery(activeLevelId)
                                val deltaMastered = (afterMastery.masteredCount - (beforeSnapshot?.masteredCount ?: afterMastery.masteredCount)).coerceAtLeast(0)
                                val unlockedNextTier = beforeSnapshot != null &&
                                    beforeSnapshot.masteredCount < beforeSnapshot.targetForNext &&
                                    afterMastery.masteredCount >= afterMastery.targetForNext &&
                                    afterMastery.nextLevelName != null
                                val animatedAfterPct by animateFloatAsState(
                                    targetValue = afterMastery.pct,
                                    animationSpec = tween(durationMillis = 850),
                                    label = "mastery_after_pct",
                                )
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = indigoAccent.copy(alpha = 0.11f),
                                    border = BorderStroke(1.dp, indigoAccent.copy(alpha = 0.3f)),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = if (beforeSnapshot != null) {
                                                    "${afterMastery.levelName}: ${beforeSnapshot.masteredCount}/${afterMastery.targetForNext} → ${afterMastery.masteredCount}/${afterMastery.targetForNext}"
                                                } else {
                                                    "${afterMastery.levelName}: ${afterMastery.masteredCount}/${afterMastery.targetForNext} mastered"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = indigoAccent,
                                            )
                                            StatusPill(
                                                text = if (deltaMastered > 0) "+$deltaMastered mastered!" else "Updated",
                                                color = if (deltaMastered > 0) colors.green else indigoAccent,
                                            )
                                        }
                                        LinearProgressIndicator(
                                            progress = { animatedAfterPct },
                                            modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                            color = if (unlockedNextTier) colors.green else indigoAccent,
                                            trackColor = indigoAccent.copy(alpha = 0.15f),
                                        )
                                        if (unlockedNextTier) {
                                            Text(
                                                "🎉 Tier Unlocked! Ready for ${afterMastery.nextLevelName}!",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.green,
                                            )
                                        }
                                    }
                                }

                                // What You Learned (3 crisp 1-line bullet takeaways)
                                val topTakeaways = sessionTakeaways.take(3)
                                if (topTakeaways.isNotEmpty()) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                        border = BorderStroke(1.dp, goldAccent.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp),
                                        ) {
                                            Text(
                                                "📚 What You Learned",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                            )
                                            topTakeaways.forEach { bullet ->
                                                Text(
                                                    "• $bullet",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    OutlinedButton(
                                        onClick = { triggerStartGame(newSession = true) },
                                        enabled = !gameBusy,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text("Replay Chapter", fontWeight = FontWeight.SemiBold, maxLines = 1)
                                    }
                                    if (nextChapter != null) {
                                        Button(
                                            onClick = { triggerStartGame(newSession = true, chapterOverride = nextChapter.topic) },
                                            enabled = !gameBusy,
                                            shape = RoundedCornerShape(14.dp),
                                            modifier = Modifier.weight(1.2f),
                                        ) {
                                            Text("Next Chapter →", fontWeight = FontWeight.Bold, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else if (currentScenario == null) {
                    // Topic chips + Start Quiz when no active scenario yet
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, indigoAccent.copy(alpha = 0.22f)),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                val activeCh = chapters.getOrNull(activeChapterIdx)
                        Text(
                            if (activeCh != null) "${activeCh.emoji} Ch ${activeChapterIdx + 1}: ${activeCh.topic}"
                            else "Ready to Start",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                                Text(
                                    "You get 2 attempts per question. Dodge traps, rack up your streak, and unlock a personalized Playground Mission after Q5!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(
                                        "" to "Surprise Me",
                                        "dip_buying" to "Market Crash",
                                        "sip_vs_lumpsum" to "SIP vs Lumpsum",
                                        "diversification" to "Diversification",
                                        "tax_saving" to "Tax Saving",
                                        "risk_management" to "Risk Control",
                                    ).forEach { (topicKey, topicLbl) ->
                                        FilterChip(
                                            selected = selectedTopic == topicKey,
                                            onClick = { selectedTopic = topicKey },
                                            label = { Text(topicLbl, style = MaterialTheme.typography.labelSmall) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = indigoAccent.copy(alpha = 0.16f),
                                                selectedLabelColor = indigoAccent,
                                            ),
                                        )
                                    }
                                }
                                Button(
                                    onClick = { triggerStartGame(newSession = true) },
                                    enabled = !gameBusy,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp),
                                ) {
                                    if (gameBusy) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                                        Spacer(Modifier.width(8.dp))
                                        Text("Setting up Q1…")
                                    } else {
                                        Text("Start 5-Q Quiz →", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Active Scenario Card + 2-Attempt Dots + Trap Tag + Options + Retry/Resolved Feedback
                    val scenEmoji = currentScenario.optString("emoji").ifBlank { "📈" }
                    val scenTrapTag = currentScenario.optString("trapTag")
                        .ifBlank { currentScenario.optString("topic").replace("_", " ") }
                        .ifBlank { "Market Trap" }
                    val scenTitle = currentScenario.optString("title").ifBlank { "Your Next Move" }
                    val scenSituation = currentScenario.optString("situation")
                        .ifBlank { currentScenario.optString("prompt") }
                        .ifBlank { currentScenario.optString("description") }
                    val scenQuestion = currentScenario.optString("question")
                    val optionsArr = currentScenario.optJSONArray("options") ?: currentScenario.optJSONArray("choices") ?: JSONArray()
                    val optionsList = (0 until optionsArr.length()).mapNotNull { optionsArr.optJSONObject(it) }
                    val attemptsLeft = (MAX_ATTEMPTS - localAttemptsUsed).coerceIn(0, MAX_ATTEMPTS)
                    val isTrapTag = scenTrapTag.contains("trap", true) ||
                        scenTrapTag.contains("fomo", true) ||
                        scenTrapTag.contains("panic", true)
                    val trapTagColor = if (isTrapTag) colors.red else indigoAccent
                    val scenarioKey = "${localSessionIndex}_${activeQuizScenario?.id.orEmpty()}"
                    val fullSituationLen = scenSituation.length
                    val fullQuestionLen = scenQuestion.length
                    val totalTypeLen = fullSituationLen + fullQuestionLen
                    item(key = "active_scenario_${scenarioKey}_$replayAnimTick") {
                    var visibleChars by remember(scenarioKey, replayAnimTick) { mutableStateOf(0) }
                    var typewriterDone by remember(scenarioKey, replayAnimTick) { mutableStateOf(false) }
                    var revealedOptionCount by remember(scenarioKey, replayAnimTick) { mutableStateOf(0) }
                    var showCursor by remember(scenarioKey, replayAnimTick) { mutableStateOf(true) }
                    var secondsLeft by remember(scenarioKey, timerResetKey) { mutableStateOf(QUESTION_TIMER_SECONDS) }

                    LaunchedEffect(scenarioKey, replayAnimTick, typewriterDone) {
                        if (typewriterDone) {
                            showCursor = false
                            return@LaunchedEffect
                        }
                        while (!typewriterDone) {
                            showCursor = !showCursor
                            delay(420L)
                        }
                    }

                    LaunchedEffect(scenarioKey, replayAnimTick, localRoundResolved, localRoundStatus) {
                        if (localRoundResolved || localRoundStatus == "retry") {
                            visibleChars = totalTypeLen
                            typewriterDone = true
                            revealedOptionCount = optionsList.size
                            return@LaunchedEffect
                        }
                        if (!typewriterDone) {
                            var current = visibleChars
                            while (current < totalTypeLen) {
                                delay(22L)
                                current = (current + 1).coerceAtMost(totalTypeLen)
                                visibleChars = current
                            }
                            typewriterDone = true
                        }
                    }

                    LaunchedEffect(scenarioKey, replayAnimTick, typewriterDone) {
                        if (typewriterDone && revealedOptionCount < optionsList.size) {
                            for (i in revealedOptionCount until optionsList.size) {
                                delay(130L)
                                revealedOptionCount = i + 1
                            }
                        }
                    }

                    LaunchedEffect(scenarioKey, timerResetKey, localRoundResolved, showMoreInfoSheet, activeMode, localSessionComplete, timedOutWaitingRetry) {
                        while (secondsLeft > 0 && !localRoundResolved && !timedOutWaitingRetry && !showMoreInfoSheet && activeMode == "game" && !localSessionComplete && activeQuizScenario != null) {
                            delay(1000L)
                            if (!localRoundResolved && !timedOutWaitingRetry && !showMoreInfoSheet && activeMode == "game" && !localSessionComplete) {
                                secondsLeft = (secondsLeft - 1).coerceAtLeast(0)
                            }
                        }
                        if (secondsLeft == 0 && !localRoundResolved && !timedOutWaitingRetry && activeMode == "game" && !localSessionComplete && activeQuizScenario != null) {
                            timedOutWaitingRetry = true
                            isTimeoutRetry = true
                            lastReactionEmoji = "😢"
                            reactionTriggerKey += 1
                        }
                    }

                    var autoNextSeconds by remember(scenarioKey, localRoundResolved) { mutableStateOf(5) }
                    LaunchedEffect(scenarioKey, localRoundResolved, showMoreInfoSheet, activeMode, localSessionComplete) {
                        if (!localRoundResolved || localSessionComplete) return@LaunchedEffect
                        while (autoNextSeconds > 0 && localRoundResolved && !localSessionComplete) {
                            if (showMoreInfoSheet || activeMode != "game") {
                                delay(200L)
                                continue
                            }
                            delay(1000L)
                            if (!showMoreInfoSheet && activeMode == "game" && localRoundResolved && !localSessionComplete) {
                                autoNextSeconds = (autoNextSeconds - 1).coerceAtLeast(0)
                            }
                        }
                        if (autoNextSeconds == 0 && localRoundResolved && !showMoreInfoSheet && activeMode == "game" && !localSessionComplete) {
                            if (sessionRounds.size >= sessionTotal) {
                                localSessionComplete = true
                            } else {
                                triggerStartGame(newSession = false)
                            }
                        }
                    }

                    val timerColor = when {
                        secondsLeft > 15 -> colors.green
                        secondsLeft >= 8 -> colors.amber
                        else -> colors.red
                    }
                    val shownSituation = if (typewriterDone) scenSituation else scenSituation.take(visibleChars.coerceAtMost(fullSituationLen))
                    val shownQuestion = if (typewriterDone) scenQuestion else scenQuestion.take((visibleChars - fullSituationLen).coerceAtLeast(0).coerceAtMost(fullQuestionLen))
                    val emojiScale by animateFloatAsState(
                        targetValue = if (reactionTriggerKey > 0) 1f else 0.9f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                        label = "reaction_emoji_scale",
                    )

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !typewriterDone) {
                                    visibleChars = totalTypeLen
                                    typewriterDone = true
                                    revealedOptionCount = optionsList.size
                                },
                            shape = RoundedCornerShape(22.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = indigoAccent.copy(alpha = 0.09f),
                            ),
                            border = BorderStroke(1.dp, indigoAccent.copy(alpha = 0.28f)),
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                // Top bar: Trap Tag + Timer Pill + Attempt Dots
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(scenEmoji, fontSize = 22.sp)
                                        StatusPill(scenTrapTag, trapTagColor)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        if (!localRoundResolved) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = timerColor.copy(alpha = 0.16f),
                                                border = BorderStroke(1.dp, timerColor.copy(alpha = 0.45f)),
                                            ) {
                                                Text(
                                                    "⏱ ${secondsLeft}s",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = timerColor,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                )
                                            }
                                        }
                                        if (gameBusy) {
                                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = indigoAccent)
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            for (dot in 0 until MAX_ATTEMPTS) {
                                                val filled = dot < attemptsLeft
                                                Box(
                                                    modifier = Modifier
                                                        .size(9.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (filled) indigoAccent
                                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                                        ),
                                                )
                                            }
                                        }
                                    }
                                }
                                if (!localRoundResolved) {
                                    LinearProgressIndicator(
                                        progress = { (secondsLeft.toFloat() / QUESTION_TIMER_SECONDS.toFloat()).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                        color = timerColor,
                                        trackColor = timerColor.copy(alpha = 0.15f),
                                    )
                                }

                                Text(
                                    scenTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val cursorOnSituation = !typewriterDone && showCursor && visibleChars <= fullSituationLen
                                val cursorOnQuestion = !typewriterDone && showCursor && visibleChars > fullSituationLen
                                if (shownSituation.isNotBlank() || (fullSituationLen > 0 && !typewriterDone)) {
                                    Text(
                                        text = shownSituation + if (cursorOnSituation) "▌" else "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 4,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (shownQuestion.isNotBlank() && shownQuestion != shownSituation) {
                                    Text(
                                        text = shownQuestion + if (cursorOnQuestion) "▌" else "",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = indigoAccent,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                if (!typewriterDone) {
                                    Text(
                                        "Tap card to skip typing…",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = indigoAccent.copy(alpha = 0.72f),
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        "Offline • Instant (<5ms)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
                                    )
                                    Surface(
                                        onClick = { showMoreInfoSheet = true },
                                        shape = RoundedCornerShape(50),
                                        color = indigoAccent.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, indigoAccent.copy(alpha = 0.3f)),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Icon(
                                                Icons.Rounded.Info,
                                                contentDescription = "More Info",
                                                tint = indigoAccent,
                                                modifier = Modifier.size(14.dp),
                                            )
                                            Text(
                                                "More Info",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = indigoAccent,
                                            )
                                        }
                                    }
                                }

                                // Prominent Timeout (0s) Card with sad emoji + Try Again button (resets timer to 30s without consuming attempt)
                                if (timedOutWaitingRetry && !localRoundResolved) {
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = colors.red.copy(alpha = 0.12f),
                                        border = BorderStroke(1.5.dp, colors.red.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                "😢",
                                                fontSize = 40.sp,
                                                modifier = Modifier.scale(emojiScale),
                                            )
                                            Text(
                                                "Time's up!",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = colors.red,
                                            )
                                            Text(
                                                "No worries — reset the timer and take another shot!",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                textAlign = TextAlign.Center,
                                            )
                                            Button(
                                                onClick = {
                                                    timedOutWaitingRetry = false
                                                    isTimeoutRetry = false
                                                    timerResetKey += 1
                                                },
                                                shape = RoundedCornerShape(14.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = colors.red),
                                                modifier = Modifier.fillMaxWidth().height(44.dp),
                                            ) {
                                                Text("Try Again", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                // Amber Retry Card (Attempt 1 wrong) — NEVER shows correct answer!
                                if (localRoundStatus == "retry" && !localRoundResolved && !timedOutWaitingRetry) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = colors.amber.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, colors.amber.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(
                                                    lastReactionEmoji.ifBlank { if (isTimeoutRetry) "😬" else "🤔" },
                                                    fontSize = 26.sp,
                                                    modifier = Modifier.scale(emojiScale),
                                                )
                                                Text(
                                                    if (isTimeoutRetry) "Time's Up — 1 Attempt Left!" else "Try Again — 1 Attempt Left!",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.amber,
                                                )
                                            }
                                            if (localRoastMessage.isNotBlank()) {
                                                Text(
                                                    localRoastMessage,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                            if (localHintMessage.isNotBlank()) {
                                                Text(
                                                    "Hint: $localHintMessage",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = colors.amber,
                                                )
                                            }
                                        }
                                    }
                                }

                                // Options List with Staggered AnimatedVisibility, Eliminated dimming & Resolved green highlight
                                if (optionsList.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        optionsList.forEachIndexed { optIdx, opt ->
                                            val optId = opt.optString("id").ifBlank { opt.optString("optionId") }
                                            val optIdLow = optId.lowercase()
                                            val optLabel = opt.optString("label")
                                                .ifBlank { opt.optString("text") }
                                                .ifBlank { opt.optString("title") }
                                            val isEliminated = localEliminatedIds.contains(optIdLow)
                                            val isCorrectOption = localRoundResolved && localCorrectOptionId.isNotBlank() && optIdLow == localCorrectOptionId
                                            val optionEnabled = !gameBusy && !isEliminated && !localRoundResolved && !timedOutWaitingRetry

                                            val optBg = when {
                                                isCorrectOption -> colors.green.copy(alpha = 0.16f)
                                                isEliminated -> colors.red.copy(alpha = 0.08f)
                                                else -> MaterialTheme.colorScheme.surface
                                            }
                                            val optBorder = when {
                                                isCorrectOption -> BorderStroke(1.5.dp, colors.green.copy(alpha = 0.7f))
                                                isEliminated -> BorderStroke(1.dp, colors.red.copy(alpha = 0.25f))
                                                else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                            }

                                            if (optLabel.isNotBlank()) {
                                                AnimatedVisibility(
                                                    visible = localRoundResolved || localRoundStatus == "retry" || optIdx < revealedOptionCount,
                                                    enter = slideInVertically(
                                                        initialOffsetY = { -it },
                                                        animationSpec = spring(
                                                            dampingRatio = Spring.DampingRatioLowBouncy,
                                                            stiffness = Spring.StiffnessLow,
                                                        ),
                                                    ) + fadeIn(animationSpec = tween(220)),
                                                ) {
                                                    Surface(
                                                        onClick = {
                                                            if (optionEnabled) {
                                                                gameError = ""
                                                                submitLocalAnswer(optId, optLabel)
                                                            }
                                                        },
                                                        enabled = optionEnabled,
                                                        shape = RoundedCornerShape(14.dp),
                                                        color = optBg,
                                                        border = optBorder,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .alpha(if (isEliminated && !isCorrectOption) 0.52f else 1f),
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                        ) {
                                                            Text(
                                                                optLabel,
                                                                style = MaterialTheme.typography.bodyMedium,
                                                                fontWeight = if (isCorrectOption) FontWeight.Bold else FontWeight.Medium,
                                                                color = if (isCorrectOption) colors.green else MaterialTheme.colorScheme.onSurface,
                                                                modifier = Modifier.weight(1f),
                                                            )
                                                            if (isCorrectOption) {
                                                                Icon(
                                                                    Icons.Rounded.CheckCircle,
                                                                    contentDescription = "Correct",
                                                                    tint = colors.green,
                                                                    modifier = Modifier.size(18.dp),
                                                                )
                                                            } else if (isEliminated) {
                                                                Icon(
                                                                    Icons.Rounded.Close,
                                                                    contentDescription = "Eliminated",
                                                                    tint = colors.red.copy(alpha = 0.7f),
                                                                    modifier = Modifier.size(16.dp),
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Resolved Punchline + Explanation + Next Question Button
                                if (localRoundResolved) {
                                    val latestTurn = localGameTurns.firstOrNull()
                                    val verdictLower = latestTurn?.verdict?.lowercase().orEmpty()
                                    val isWin = verdictLower in listOf("sharp", "solid", "win", "correct", "great", "disciplined") || (latestTurn?.scoreDelta ?: 0) > 0
                                    val resColor = if (isWin) colors.green else colors.red

                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = resColor.copy(alpha = 0.13f),
                                        border = BorderStroke(1.dp, resColor.copy(alpha = 0.4f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                ) {
                                                    Text(
                                                        lastReactionEmoji.ifBlank { if (isWin) "🤩" else "💡" },
                                                        fontSize = 30.sp,
                                                        modifier = Modifier.scale(emojiScale),
                                                    )
                                                    StatusPill((latestTurn?.verdict ?: if (isWin) "SHARP" else "TRAP").uppercase(), resColor)
                                                }
                                                val delta = latestTurn?.scoreDelta ?: 0
                                                Text(
                                                    "${if (delta >= 0) "+" else ""}$delta pts",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = resColor,
                                                )
                                            }
                                            if (!latestTurn?.punchline.isNullOrBlank()) {
                                                Text(
                                                    latestTurn!!.punchline,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                            if (!latestTurn?.reply.isNullOrBlank()) {
                                                Text(
                                                    latestTurn!!.reply,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            if (sessionRounds.size >= sessionTotal) {
                                                localSessionComplete = true
                                            } else {
                                                triggerStartGame(newSession = false)
                                            }
                                        },
                                        enabled = !gameBusy,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth().height(48.dp),
                                    ) {
                                        val isLastQuestion = sessionRounds.size >= sessionTotal
                                        Text(
                                            if (isLastQuestion) "See Summary (${autoNextSeconds}s) →" else "Next Question (${autoNextSeconds}s) →",
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Consequence Feed (newest first, collapsed lightly when current round already displays top one)
                val historyTurns = if (localRoundResolved && localGameTurns.isNotEmpty() && !sessionComplete) {
                    localGameTurns.drop(1)
                } else {
                    localGameTurns
                }
                items(historyTurns.size) { idx ->
                    val turn = historyTurns[idx]
                    val verdictColor = when (turn.verdict.lowercase()) {
                        "smart", "great", "solid", "win", "correct", "disciplined", "sharp" -> colors.green
                        "risky", "bad", "poor", "mistake", "trap" -> colors.red
                        else -> colors.amber
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = verdictColor.copy(alpha = 0.08f)),
                        border = BorderStroke(1.dp, verdictColor.copy(alpha = 0.24f)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.75f),
                            ) {
                                Text(
                                    "You: ${turn.userMove}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusPill(turn.verdict.uppercase(), verdictColor)
                                val deltaText = if (turn.scoreDelta >= 0) "+${turn.scoreDelta} pts" else "${turn.scoreDelta} pts"
                                Text(
                                    deltaText,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (turn.scoreDelta >= 0) colors.green else colors.red,
                                )
                            }
                            if (turn.reply.isNotBlank()) {
                                Text(turn.reply, style = MaterialTheme.typography.bodyMedium)
                            }
                            if (turn.followUpQuestion.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = colors.blue.copy(alpha = 0.1f),
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Text(
                                        turn.followUpQuestion,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(10.dp),
                                    )
                                }
                            }
                            if (localSessionComplete) {
                                turn.recommendation?.let { rec ->
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = colors.purple.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, colors.purple.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Text(
                                                    "${rec.name} (${rec.symbol})",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                StatusPill(rec.assetType, colors.purple)
                                            }
                                            if (rec.reason.isNotBlank()) {
                                                Text(rec.reason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                            val amountText = when {
                                                rec.suggestedAmount > 0.0 -> "Suggested: ${formatInr(rec.suggestedAmount, 0)} (${rec.mode})"
                                                rec.suggestedQty > 0.0 -> "Suggested: ${rec.suggestedQty.toInt().coerceAtLeast(1)} qty (${rec.mode})"
                                                else -> "Mode: ${rec.mode}"
                                            }
                                            Text(amountText, style = MaterialTheme.typography.labelSmall, color = colors.purple, fontWeight = FontWeight.SemiBold)
                                            Button(
                                                onClick = {
                                                    prefillHint = rec
                                                    missionSecondaryHint = null
                                                    searchQuery = rec.symbol
                                                    newOrderMode = when (rec.mode) {
                                                        "intraday", "lumpsum", "delivery" -> rec.mode
                                                        else -> "delivery"
                                                    }
                                                    activeMode = "simulator"
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier.fillMaxWidth(),
                                            ) {
                                                Text("Try ${rec.symbol} in Simulator", fontWeight = FontWeight.SemiBold)
                                                Spacer(Modifier.width(6.dp))
                                                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Optional Simulator prefill banner from Arena Game / Mission Complete
                prefillHint?.let { rec ->
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = colors.purple.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, colors.purple.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            "Mission Pick: ${rec.symbol} (${rec.mode})",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.purple,
                                        )
                                        Text(
                                            buildString {
                                                if (rec.suggestedAmount > 0.0) append("Suggested ${formatInr(rec.suggestedAmount, 0)}")
                                                else if (rec.suggestedQty > 0.0) append("Suggested ${rec.suggestedQty.toInt().coerceAtLeast(1)} qty")
                                                else append("Pre-filled in search below")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(
                                        onClick = { prefillHint = null; missionSecondaryHint = null },
                                        modifier = Modifier.size(28.dp),
                                    ) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Dismiss hint", modifier = Modifier.size(16.dp))
                                    }
                                }
                                missionSecondaryHint?.let { sec ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            "Hedge/Fund Pick: ${sec.symbol} (${sec.assetType})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        TextButton(
                                            onClick = {
                                                prefillHint = sec
                                                missionSecondaryHint = rec
                                                searchQuery = sec.symbol
                                                newOrderMode = when (sec.mode) {
                                                    "intraday", "lumpsum", "delivery" -> sec.mode
                                                    else -> "delivery"
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                        ) {
                                            Text("Switch to ${sec.symbol}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 1. Distinct Teal-Indigo Summary Strip with Editable Capital
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = tealAccent.copy(alpha = 0.11f)),
                        border = BorderStroke(1.dp, tealAccent.copy(alpha = 0.28f)),
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    IconBadge(Icons.Rounded.SportsEsports, tealAccent)
                                    Column {
                                        Text("Playground (Dummy ₹)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Capital: ${formatInr(startingCash, 0)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { showEditCapital = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(3.dp))
                                        Text("Edit")
                                    }
                                    IconButton(onClick = onRefresh, modifier = Modifier.size(34.dp)) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh prices", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                            HorizontalDivider(color = tealAccent.copy(alpha = 0.2f))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                MetricCell("Cash Left", formatInr(cash, 0), modifier = Modifier.weight(1f))
                                MetricCell("Invested", formatInr(invested, 0), modifier = Modifier.weight(1f))
                                MetricCell(
                                    "P&L",
                                    "${if (totalPnl >= 0) "+" else ""}${formatInr(totalPnl, 0)}",
                                    valueColor = pnlColor,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    "Total: ${formatInr(totalVal, 0)} (${if (totalRetPct >= 0) "+" else ""}%.2f%%)".format(totalRetPct),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                FilledTonalButton(
                                    onClick = {
                                        showAskAi = !showAskAi
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Ask AI", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            AnimatedVisibility(visible = showAskAi) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    val playgroundPrompts = remember {
                                        listOf(
                                            "Review my Playground risk & cash mix",
                                            "Which pick should I trim or average?",
                                            "Suggest a Gold/ETF hedge for my portfolio",
                                            "Compare my top stock vs Nifty 50 ETF",
                                            "Check trend for my largest holding",
                                            "Give me a ₹10K balanced test trade idea",
                                        )
                                    }
                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        playgroundPrompts.forEach { prompt ->
                                            Surface(
                                                onClick = { onOpenAiChat(prompt) },
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                                border = BorderStroke(1.dp, tealAccent.copy(alpha = 0.26f)),
                                            ) {
                                                Text(
                                                    text = prompt,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                                )
                                            }
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        FilledTonalButton(
                                            onClick = { onOpenAiChat(askAiPrompt) },
                                            shape = RoundedCornerShape(50),
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                            colors = ButtonDefaults.filledTonalButtonColors(
                                                containerColor = tealAccent.copy(alpha = 0.18f),
                                                contentColor = tealAccent,
                                            ),
                                            modifier = Modifier.weight(1f).height(38.dp),
                                        ) {
                                            Text(
                                                "Ask AI",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        listOf(
                                            Triple(AiApp.GEMINI, "Gemini", "https://gemini.google.com/app"),
                                            Triple(AiApp.CLAUDE, "Claude", "https://claude.ai/new"),
                                            Triple(AiApp.CHATGPT, "ChatGPT", "https://chatgpt.com/"),
                                        ).forEach { (app, label, url) ->
                                            Surface(
                                                onClick = {
                                                    onCopyPrompt("Playground Prompt", askAiPrompt)
                                                    onOpenUrl(url)
                                                },
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                                border = BorderStroke(1.dp, tealAccent.copy(alpha = 0.28f)),
                                                modifier = Modifier.weight(1f).height(38.dp),
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.Center,
                                                ) {
                                                    AiBrandBadge(app = app, size = 18.dp)
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    if (!mcpConnected) {
                                        Text(
                                            text = "External AI MCP not configured · Set up in AI tab →",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Medium,
                                            color = colors.amber,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { onOpenAiSetupTab() }
                                                .padding(vertical = 2.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (statusMsg.isNotBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = (if (statusIsError) colors.red else colors.green).copy(alpha = 0.14f),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(statusMsg, style = MaterialTheme.typography.bodySmall, color = if (statusIsError) colors.red else colors.green, modifier = Modifier.padding(10.dp))
                        }
                    }
                }

                // 2. Search Bar to Add Stocks, ETFs, or Mutual Funds
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search stock, ETF or mutual fund…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (isSearching) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                else if (searchQuery.isNotBlank()) IconButton(onClick = { searchQuery = ""; searchResults = emptyList() }) { Icon(Icons.Rounded.Close, contentDescription = "Clear") }
                            },
                            singleLine = true,
                            maxLines = 1,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        AnimatedVisibility(visible = searchQuery.trim().length >= 2 && (searchResults.isNotEmpty() || (!isSearching && searchDoneFor == searchQuery.trim()))) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (searchResults.isNotEmpty()) {
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf(
                                                Triple("intraday", "Intraday", colors.purple),
                                                Triple("delivery", "Delivery", colors.blue),
                                                Triple("lumpsum", "Lumpsum ₹1K", colors.amber),
                                            ).forEach { (k, lbl, chipColor) ->
                                                FilterChip(
                                                    selected = newOrderMode == k,
                                                    onClick = { newOrderMode = k },
                                                    label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = chipColor.copy(alpha = 0.16f),
                                                        selectedLabelColor = chipColor,
                                                    ),
                                                )
                                            }
                                        }
                                        HorizontalDivider()
                                        Column(modifier = Modifier.fillMaxWidth().heightIn(max = 280.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            val uniqueResults = remember(searchResults) {
                                                val seen = linkedSetOf<String>()
                                                searchResults.mapNotNull { item ->
                                                    val iSym = item.optString("symbol").trim()
                                                    val iExch = item.optString("exchange", "NSE").trim()
                                                    val iType = item.optString("assetType", if (iExch.equals("AMFI", true)) "MF" else "EQ").uppercase()
                                                    val iIsMf = iType == "MF" || iExch.equals("AMFI", true)
                                                    val iScheme = item.optString("schemeCode").trim()
                                                    val canonKey = if (iIsMf && iScheme.isNotBlank()) "MF:$iScheme" else "${iExch.uppercase()}:${iSym.uppercase()}"
                                                    if (canonKey == ":" || canonKey == "MF:" || !seen.add(canonKey)) null else canonKey to item
                                                }.take(8)
                                            }
                                            uniqueResults.forEach { (canonKey, r) ->
                                                val rSym = r.optString("symbol").trim()
                                                val rName = r.optString("name", rSym).ifBlank { rSym }
                                                val rExch = r.optString("exchange", "NSE").trim()
                                                val rType = r.optString("assetType", if (rExch.equals("AMFI", true)) "MF" else "EQ").uppercase()
                                                val rIsMf = rType == "MF" || rExch.equals("AMFI", true)
                                                val rIsEtf = rType == "ETF"
                                                val rChipColor = when {
                                                    rIsMf -> colors.amber
                                                    rIsEtf -> tealAccent
                                                    else -> colors.blue
                                                }
                                                val rScheme = r.optString("schemeCode").trim()
                                                val rHouse = r.optString("fundHouse").trim()
                                                val rNav = r.optDouble("nav", Double.NaN).takeIf { !it.isNaN() && it > 0.0 }
                                                val rGf = r.optString("googleFinanceUrl").ifBlank {
                                                    if (!rIsMf && rSym.isNotBlank()) "https://www.google.com/finance/quote/$rSym:${if (rExch.equals("BSE", true)) "BOM" else "NSE"}" else ""
                                                }
                                                val isRowBusy = busyRowKey == canonKey
                                                val resolvedSymbol = if (rIsMf && rSym.isBlank()) rScheme else rSym
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = MaterialTheme.colorScheme.surface,
                                                    border = BorderStroke(
                                                        width = 1.dp,
                                                        color = if (isRowBusy) rChipColor.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                                    ),
                                                    modifier = Modifier.fillMaxWidth(),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    ) {
                                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                            Text(rName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                                                StatusPill(if (rIsMf) "MF" else if (rIsEtf) "ETF" else "EQ", rChipColor)
                                                                Text(
                                                                    if (rIsMf) (if (rNav != null) "NAV ${formatInr(rNav)}" else "#$rScheme") else rSym,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    fontWeight = FontWeight.Medium,
                                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                )
                                                            }
                                                            Text(
                                                                canonKey,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f),
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                            )
                                                        }
                                                        if (rGf.isNotBlank()) {
                                                            IconButton(onClick = { onOpenUrl(rGf) }, modifier = Modifier.size(30.dp)) {
                                                                Icon(Icons.Rounded.OpenInNew, contentDescription = "Google Finance", modifier = Modifier.size(15.dp))
                                                            }
                                                        }
                                                        Button(
                                                            onClick = {
                                                                if (resolvedSymbol.isBlank() || busyRowKey != null) return@Button
                                                                val mode = if (rIsMf) "lumpsum" else newOrderMode
                                                                val isLump = mode == "lumpsum"
                                                                busyRowKey = canonKey
                                                                statusMsg = ""
                                                                onTrade(
                                                                    SimOrderRequest(
                                                                        symbol = resolvedSymbol,
                                                                        displayName = rName,
                                                                        exchange = if (rIsMf) "AMFI" else if (rExch in listOf("NSE", "BSE")) rExch else "NSE",
                                                                        assetType = if (rIsMf) "MF" else if (rIsEtf) "ETF" else "EQ",
                                                                        orderMode = mode,
                                                                        side = "buy",
                                                                        quantity = if (isLump) 0.0 else 1.0,
                                                                        amount = if (isLump) 1000.0 else 0.0,
                                                                        price = rNav ?: 0.0,
                                                                        schemeCode = rScheme,
                                                                        fundHouse = rHouse,
                                                                    ),
                                                                ) { ok, msg ->
                                                                    busyRowKey = null
                                                                    statusIsError = !ok
                                                                    statusMsg = msg
                                                                    if (ok) {
                                                                        searchQuery = ""
                                                                        searchResults = emptyList()
                                                                    }
                                                                }
                                                            },
                                                            enabled = resolvedSymbol.isNotBlank() && busyRowKey == null,
                                                            shape = RoundedCornerShape(12.dp),
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                        ) {
                                                            if (isRowBusy) {
                                                                CircularProgressIndicator(
                                                                    modifier = Modifier.size(14.dp),
                                                                    strokeWidth = 2.dp,
                                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                                )
                                                            } else {
                                                                Text(if (rIsMf || newOrderMode == "lumpsum") "Buy ₹1K" else "Buy 1", style = MaterialTheme.typography.labelMedium)
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Text("No match for \"${searchQuery.trim()}\".", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            TextButton(onClick = { onOpenUrl("https://www.google.com/finance/quote/${searchQuery.trim().uppercase()}:NSE") }) { Text("Google Finance") }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2b. Background Live Agent Recommendations Strip
                if (agentSuggestions.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Agent Recommendations",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 2.dp),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                agentSuggestions.take(6).forEach { sug ->
                                    val symHint = sug.relatedSymbols.firstOrNull().orEmpty()
                                    Card(
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = colors.purple.copy(alpha = 0.10f)),
                                        border = BorderStroke(1.dp, colors.purple.copy(alpha = 0.24f)),
                                        modifier = Modifier.width(210.dp).clickable {
                                            if (symHint.isNotBlank()) searchQuery = symHint
                                        },
                                    ) {
                                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                StatusPill(sug.categoryLabel.ifBlank { "Idea" }, colors.purple)
                                                if (symHint.isNotBlank()) {
                                                    Text(symHint, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = colors.blue)
                                                }
                                            }
                                            Text(sug.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(sug.summary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2c. Colored Asset-Type Category Filter Chips (EQ blue, ETF teal, MF amber, Intraday purple)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            Triple("all", "All", indigoAccent),
                            Triple("eq", "Stocks", colors.blue),
                            Triple("mf", "Mutual Funds", colors.amber),
                            Triple("etf", "ETFs", tealAccent),
                            Triple("intraday", "Intraday", colors.purple),
                            Triple("delivery", "Delivery", colors.blue),
                        ).forEach { (key, label, chipColor) ->
                            FilterChip(
                                selected = categoryFilter == key,
                                onClick = { categoryFilter = key },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = chipColor.copy(alpha = 0.16f),
                                    selectedLabelColor = chipColor,
                                ),
                            )
                        }
                    }
                }

                // 3. Simple Tabular Positions List with inline ( - ) and ( + ) buttons!
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            // Table Header
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Stock / Fund", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.45f))
                                Text("Qty (- / +)", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center, modifier = Modifier.weight(1.2f))
                                Text("Invested", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.weight(0.95f))
                                Text("P&L", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.weight(0.85f))
                            }
                            HorizontalDivider()

                            if (filteredPositions.isEmpty()) {
                                Text(
                                    if (allPositions.isEmpty()) "Search any stock, ETF, or mutual fund above to start practicing. Use - and + to buy/sell instantly."
                                    else "No positions in this category yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 14.dp, horizontal = 4.dp),
                                )
                            } else {
                                filteredPositions.forEach { p ->
                                    val pSym = p.optString("symbol")
                                    val pMode = p.optString("orderMode", "delivery")
                                    val pKey = "${pSym}_$pMode"
                                    val isExp = expandedKey == pKey
                                    val pType = p.optString("assetType", "EQ").uppercase()
                                    val pIsMf = pType == "MF" || pSym.uppercase().startsWith("INF")
                                    val pIsEtf = pType == "ETF"
                                    val pChipColor = when {
                                        pIsMf -> colors.amber
                                        pIsEtf -> tealAccent
                                        pMode.equals("intraday", true) -> colors.purple
                                        else -> colors.blue
                                    }
                                    val pName = p.optString("displayName").ifBlank { pSym }
                                    val pQty = p.optDouble("quantity", 0.0)
                                    val pAvg = p.optDouble("avgPrice", 0.0)
                                    val pCur = p.optDouble("lastPrice", pAvg)
                                    val pInv = p.optDouble("invested", pQty * pAvg)
                                    val pVal = p.optDouble("currentValue", pQty * pCur)
                                    val pPnl = p.optDouble("pnl", pVal - pInv)
                                    val pPnlPct = p.optDouble("pnlPct", if (pInv > 0) (pPnl / pInv) * 100.0 else 0.0)
                                    val rowColor = if (pPnl >= 0.0) colors.green else colors.red
                                    val pExch = p.optString("exchange", if (pIsMf) "AMFI" else "NSE")
                                    val schemeCodeP = p.optString("schemeCode")
                                    val fundHouseP = p.optString("fundHouse")
                                    val navDateP = p.optString("navDate")
                                    val closes = p.optJSONArray("recentCloses").toDoubleList()
                                    val prevClose = p.optDouble("prevClose", Double.NaN).takeIf { !it.isNaN() }
                                    val dayOpen = p.optDouble("dayOpen", Double.NaN).takeIf { !it.isNaN() }
                                    val dayHigh = p.optDouble("dayHigh", Double.NaN).takeIf { !it.isNaN() }
                                    val dayLow = p.optDouble("dayLow", Double.NaN).takeIf { !it.isNaN() }
                                    val gfUrl = p.optString("googleFinanceUrl").ifBlank {
                                        if (!pIsMf && pSym.isNotBlank()) "https://www.google.com/finance/quote/$pSym:${if (pExch.equals("BSE", true)) "BOM" else "NSE"}" else ""
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().clickable { expandedKey = if (isExp) null else pKey }.padding(vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Column(modifier = Modifier.weight(1.45f).padding(end = 4.dp)) {
                                                Text(pName, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = pChipColor.copy(alpha = 0.14f),
                                                    ) {
                                                        Text(
                                                            if (pMode.equals("intraday", true)) "INT" else if (pIsMf) "MF" else if (pIsEtf) "ETF" else "EQ",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            fontWeight = FontWeight.Bold,
                                                            color = pChipColor,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                        )
                                                    }
                                                    Text(
                                                        formatInr(pCur),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 1,
                                                    )
                                                }
                                            }
                                            // Crisp (-) Qty (+) buttons
                                            Row(
                                                modifier = Modifier.weight(1.2f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.red.copy(alpha = 0.14f))
                                                        .clickable {
                                                            val sellStep = if (pQty < 1.0) pQty else 1.0
                                                            onTrade(SimOrderRequest(pSym, pName, pExch, pType, pMode, "sell", sellStep, 0.0, pCur, schemeCodeP, fundHouseP)) { ok, msg ->
                                                                statusIsError = !ok
                                                                statusMsg = msg
                                                            }
                                                        },
                                                    contentAlignment = Alignment.Center,
                                                ) { Icon(Icons.Rounded.Remove, contentDescription = "Sell 1", tint = colors.red, modifier = Modifier.size(16.dp)) }

                                                Text(
                                                    "%.1f".format(pQty).trimEnd('0').trimEnd('.'),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp),
                                                )

                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.green.copy(alpha = 0.14f))
                                                        .clickable {
                                                            val isLump = pIsMf || pMode == "lumpsum"
                                                            onTrade(SimOrderRequest(pSym, pName, pExch, pType, pMode, "buy", if (isLump) 0.0 else 1.0, if (isLump) 1000.0 else 0.0, pCur, schemeCodeP, fundHouseP)) { ok, msg ->
                                                                statusIsError = !ok
                                                                statusMsg = msg
                                                            }
                                                        },
                                                    contentAlignment = Alignment.Center,
                                                ) { Icon(Icons.Rounded.Add, contentDescription = "Buy 1", tint = colors.green, modifier = Modifier.size(16.dp)) }
                                            }
                                            Text(
                                                formatInr(pInv, 0),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.weight(0.95f),
                                            )
                                            Column(modifier = Modifier.weight(0.85f), horizontalAlignment = Alignment.End) {
                                                Text("${if (pPnl >= 0) "+" else ""}${formatInr(pPnl, 0)}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = rowColor)
                                                Text("${if (pPnlPct >= 0) "+" else ""}%.1f%%".format(pPnlPct), style = MaterialTheme.typography.labelSmall, color = rowColor)
                                            }
                                        }

                                        // Expandable graph + real market stats
                                        AnimatedVisibility(visible = isExp) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                            ) {
                                                Text(if (pIsMf) "30-Day NAV Trend" else "1-Month Price Trend", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                SparklineChart(points = closes, lineColor = rowColor, referenceValue = pAvg.takeIf { it > 0 } ?: prevClose)
                                                if (!pIsMf && (prevClose != null || dayOpen != null || dayHigh != null || dayLow != null)) {
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        MetricCell("Prev Close", prevClose?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                        MetricCell("Open", dayOpen?.let { formatInr(it) } ?: "—", modifier = Modifier.weight(1f))
                                                        MetricCell("H / L", "${dayHigh?.let { formatInr(it, 0) } ?: "—"} / ${dayLow?.let { formatInr(it, 0) } ?: "—"}", modifier = Modifier.weight(1f))
                                                    }
                                                } else if (pIsMf) {
                                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                        MetricCell("Fund House", fundHouseP.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                                        MetricCell("NAV Date", navDateP.ifBlank { "—" }, modifier = Modifier.weight(1f))
                                                    }
                                                }
                                                Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.End) {
                                                    if (gfUrl.isNotBlank()) {
                                                        TextButton(onClick = { onOpenUrl(gfUrl) }) {
                                                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                                            Spacer(Modifier.width(4.dp))
                                                            Text("Google Finance")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                    }
                                }
                            }

                            // Compact Reset Action
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(
                                    onClick = {
                                        isBusy = true
                                        onReset(startingCash) { ok, msg ->
                                            isBusy = false
                                            statusIsError = !ok
                                            statusMsg = msg
                                        }
                                    },
                                    enabled = !isBusy && positionsArr.length() > 0,
                                ) { Text("Reset Trades", color = colors.red) }
                            }
                        }
                    }
                }
            } // end else (Simulator mode)
        }
    }

    if (showMoreInfoSheet && activeQuizScenario != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMoreInfoSheet = false },
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(activeQuizScenario.emoji, fontSize = 24.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            activeQuizScenario.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        StatusPill(activeQuizScenario.trapTag, indigoAccent)
                    }
                }
                if (activeQuizScenario.situation.isNotBlank()) {
                    Text(
                        activeQuizScenario.situation,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = indigoAccent.copy(alpha = 0.09f),
                    border = BorderStroke(1.dp, indigoAccent.copy(alpha = 0.24f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            "Deeper Takeaway & Numbers",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = indigoAccent,
                        )
                        Text(
                            activeQuizScenario.moreInfo.ifBlank { activeQuizScenario.correctExplanation },
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
                if (localRoundResolved && activeQuizScenario.correctExplanation.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.green.copy(alpha = 0.1f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            "Rule of thumb: ${activeQuizScenario.correctExplanation}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.green,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { showMoreInfoSheet = false },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.8f),
                    ) {
                        Text("Close")
                    }
                    Button(
                        onClick = {
                            val prompt = "Explain this Indian investing scenario in simple terms (${activeQuizScenario.levelId} level): " +
                                "${activeQuizScenario.title}. ${activeQuizScenario.situation} " +
                                "Question: ${activeQuizScenario.question} " +
                                "Key rule: ${activeQuizScenario.moreInfo.ifBlank { activeQuizScenario.correctExplanation }}"
                            onCopyPrompt("AI Quiz Prompt", prompt)
                            showMoreInfoSheet = false
                            onOpenAiSetupTab()
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.4f),
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Ask AI (On Demand)", maxLines = 1)
                    }
                }
            }
        }
    }

    overviewChapter?.let { ch ->
        val progressPct = if (ch.totalCount > 0) {
            (ch.masteredCount.toFloat() / ch.totalCount.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
        val statusColor = if (ch.isComplete) colors.green else indigoAccent
        AlertDialog(
            onDismissRequest = { overviewChapter = null },
            shape = RoundedCornerShape(26.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(ch.badgeEmoji, fontSize = 28.sp)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            ch.topic,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            if (ch.isComplete) "Badge Earned: ${ch.badgeTitle}" else "Unlock Badge: ${ch.badgeTitle}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor,
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (ch.isComplete) {
                            "You mastered every scenario in ${ch.topic}. Replay anytime to keep your instincts razor sharp."
                        } else {
                            "Master real-world ${ch.topic} decisions in quick 5-question rounds to earn the ${ch.badgeTitle} badge."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = statusColor.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.30f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    "${ch.masteredCount} / ${ch.totalCount} mastered",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                )
                                StatusPill(
                                    if (ch.isComplete) "COMPLETED ✓" else "IN PROGRESS",
                                    statusColor,
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progressPct },
                                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                color = statusColor,
                                trackColor = statusColor.copy(alpha = 0.16f),
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val topic = ch.topic
                        overviewChapter = null
                        selectedChapterTopic = topic
                        triggerStartGame(newSession = true, chapterOverride = topic)
                    },
                    shape = RoundedCornerShape(14.dp),
                ) {
                    Text(if (ch.isComplete) "Replay" else "Start Chapter →", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { overviewChapter = null }) { Text("Close") }
            },
        )
    }

    if (showResetLevelConfirm) {
        AlertDialog(
            onDismissRequest = { showResetLevelConfirm = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Restart $levelName?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Restart $levelName? This clears mastery progress and chapters for this level so you can start fresh.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetLevelConfirm = false
                        val updated = resolvedQuizStore.resetLevelProgress(activeLevelId)
                        localProgress = updated
                        val firstChapterTopic = resolvedQuizStore.getChapters(activeLevelId).firstOrNull()?.topic.orEmpty()
                        selectedChapterTopic = firstChapterTopic
                        sessionMasteryBefore = resolvedQuizStore.getLevelMastery(activeLevelId)
                        gameInputText = ""
                        onSyncGameProgress()
                        if (firstChapterTopic.isNotBlank()) {
                            triggerStartGame(newSession = true, chapterOverride = firstChapterTopic)
                        } else {
                            localSessionQueue = emptyList()
                            localSessionIndex = 0
                            applyNewScenario(null, clearSession = true)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.red),
                ) { Text("Restart Level") }
            },
            dismissButton = {
                TextButton(onClick = { showResetLevelConfirm = false }) { Text("Cancel") }
            },
        )
    }

    if (showEditCapital) {
        var capInput by remember { mutableStateOf(startingCash.toLong().toString()) }
        AlertDialog(
            onDismissRequest = { showEditCapital = false },
            shape = RoundedCornerShape(26.dp),
            title = { Text("Edit Playground Money", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(50000 to "₹50K", 100000 to "₹1L", 500000 to "₹5L", 1000000 to "₹10L", 2500000 to "₹25L").forEach { (amt, lbl) ->
                            FilterChip(selected = capInput == amt.toString(), onClick = { capInput = amt.toString() }, label = { Text(lbl) })
                        }
                    }
                    OutlinedTextField(
                        value = capInput,
                        onValueChange = { capInput = it },
                        label = { Text("Custom Capital (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val valNum = capInput.toDoubleOrNull() ?: 0.0
                        showEditCapital = false
                        isBusy = true
                        onSetCapital(valNum) { ok, msg ->
                            isBusy = false
                            statusIsError = !ok
                            statusMsg = msg
                        }
                    },
                    enabled = (capInput.toDoubleOrNull() ?: 0.0) >= 100.0,
                ) { Text("Update") }
            },
            dismissButton = { TextButton(onClick = { showEditCapital = false }) { Text("Cancel") } },
        )
    }
}
