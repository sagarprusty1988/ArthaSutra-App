package com.arthasutra.app.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.arthasutra.app.data.ModelOption
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

private const val CHAT_PREFS_NAME = "arthasutra_chat_history"
private const val CHAT_PREFS_KEY = "messages_v1"
private const val CHAT_THREADS_KEY = "threads_v1"
private const val CHAT_MAX_SAVED_MESSAGES = 40
private const val CHAT_MAX_SAVED_THREADS = 25
private const val CHAT_TITLE_MAX_LEN = 48

data class ChatReplyResult(
    val ok: Boolean,
    val reply: String,
    val nextQuestions: List<String> = emptyList(),
    val source: String = "",
    val modelUsed: String = "",
)

private data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val nextQuestions: List<String> = emptyList(),
    val source: String = "",
    val modelUsed: String = "",
    val isError: Boolean = false,
    val isAnimated: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
)

private data class ChatThread(
    val id: String,
    val title: String,
    val updatedAt: Long,
    val messages: List<ChatMessage>,
)

private fun makeThreadTitle(messages: List<ChatMessage>): String {
    val seed = messages.firstOrNull { it.isUser && it.text.isNotBlank() }?.text
        ?: messages.firstOrNull { it.text.isNotBlank() }?.text
        ?: "New chat"
    val clean = seed.trim().replace(Regex("\\s+"), " ")
    return if (clean.length <= CHAT_TITLE_MAX_LEN) clean else clean.take(CHAT_TITLE_MAX_LEN).trimEnd() + "…"
}

private fun formatThreadTime(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diffMs = (now - timestamp).coerceAtLeast(0L)
    val diffMin = diffMs / 60_000L
    val diffHr = diffMs / 3_600_000L
    return when {
        diffMin < 1L -> "Just now"
        diffMin < 60L -> "${diffMin}m ago"
        diffHr < 24L -> "${diffHr}h ago"
        else -> {
            val calNow = Calendar.getInstance()
            val calThen = Calendar.getInstance().apply { timeInMillis = timestamp }
            calNow.add(Calendar.DAY_OF_YEAR, -1)
            val isYesterday = calNow.get(Calendar.YEAR) == calThen.get(Calendar.YEAR) &&
                calNow.get(Calendar.DAY_OF_YEAR) == calThen.get(Calendar.DAY_OF_YEAR)
            if (isYesterday) {
                "Yesterday"
            } else {
                SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(timestamp))
            }
        }
    }
}

private fun parseMessagesArray(arr: JSONArray?): List<ChatMessage> {
    if (arr == null) return emptyList()
    val out = mutableListOf<ChatMessage>()
    for (i in 0 until arr.length()) {
        val obj = arr.optJSONObject(i) ?: continue
        val text = obj.optString("text")
        if (text.isBlank()) continue
        val nextArr = obj.optJSONArray("nextQuestions")
        val nextQs = if (nextArr != null) {
            (0 until nextArr.length()).mapNotNull { j ->
                nextArr.optString(j).takeIf { it.isNotBlank() }
            }
        } else {
            emptyList()
        }
        out.add(
            ChatMessage(
                id = obj.optString("id").ifBlank { UUID.randomUUID().toString() },
                isUser = obj.optBoolean("isUser", false),
                text = text,
                nextQuestions = nextQs,
                source = obj.optString("source"),
                modelUsed = obj.optString("modelUsed"),
                isError = obj.optBoolean("isError", false),
                isAnimated = false,
                timestamp = obj.optLong("timestamp", System.currentTimeMillis()),
            ),
        )
    }
    return out.takeLast(CHAT_MAX_SAVED_MESSAGES)
}

private fun serializeMessagesArray(messages: List<ChatMessage>): JSONArray {
    val arr = JSONArray()
    messages.takeLast(CHAT_MAX_SAVED_MESSAGES).forEach { msg ->
        val obj = JSONObject()
            .put("id", msg.id)
            .put("isUser", msg.isUser)
            .put("text", msg.text)
            .put("nextQuestions", JSONArray(msg.nextQuestions))
            .put("source", msg.source)
            .put("modelUsed", msg.modelUsed)
            .put("isError", msg.isError)
            .put("timestamp", msg.timestamp)
        arr.put(obj)
    }
    return arr
}

private fun loadChatHistory(context: Context): List<ChatMessage> {
    return runCatching {
        val raw = context.getSharedPreferences(CHAT_PREFS_NAME, Context.MODE_PRIVATE)
            .getString(CHAT_PREFS_KEY, null) ?: return emptyList()
        parseMessagesArray(JSONArray(raw))
    }.getOrDefault(emptyList())
}

private fun loadChatThreads(context: Context): List<ChatThread> {
    return runCatching {
        val prefs = context.getSharedPreferences(CHAT_PREFS_NAME, Context.MODE_PRIVATE)
        if (prefs.contains(CHAT_THREADS_KEY)) {
            val raw = prefs.getString(CHAT_THREADS_KEY, null) ?: return emptyList()
            val arr = JSONArray(raw)
            val out = mutableListOf<ChatThread>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val msgs = parseMessagesArray(obj.optJSONArray("messages"))
                if (msgs.isEmpty()) continue
                val id = obj.optString("id").ifBlank { UUID.randomUUID().toString() }
                val title = obj.optString("title").ifBlank { makeThreadTitle(msgs) }
                val updatedAt = obj.optLong("updatedAt", msgs.last().timestamp)
                out.add(
                    ChatThread(
                        id = id,
                        title = title,
                        updatedAt = updatedAt,
                        messages = msgs,
                    ),
                )
            }
            out.sortedByDescending { it.updatedAt }.take(CHAT_MAX_SAVED_THREADS)
        } else {
            val legacy = loadChatHistory(context)
            if (legacy.isNotEmpty()) {
                val migrated = ChatThread(
                    id = UUID.randomUUID().toString(),
                    title = makeThreadTitle(legacy),
                    updatedAt = legacy.last().timestamp,
                    messages = legacy,
                )
                saveChatThreads(context, listOf(migrated))
                prefs.edit().remove(CHAT_PREFS_KEY).apply()
                listOf(migrated)
            } else {
                emptyList()
            }
        }
    }.getOrDefault(emptyList())
}

private fun saveChatThreads(context: Context, threads: List<ChatThread>) {
    runCatching {
        val arr = JSONArray()
        threads
            .filter { it.messages.isNotEmpty() }
            .sortedByDescending { it.updatedAt }
            .take(CHAT_MAX_SAVED_THREADS)
            .forEach { thread ->
                val obj = JSONObject()
                    .put("id", thread.id)
                    .put("title", thread.title.ifBlank { makeThreadTitle(thread.messages) })
                    .put("updatedAt", thread.updatedAt)
                    .put("messages", serializeMessagesArray(thread.messages))
                arr.put(obj)
            }
        context.getSharedPreferences(CHAT_PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(CHAT_THREADS_KEY, arr.toString())
            .remove(CHAT_PREFS_KEY)
            .apply()
    }
}

private fun clearChatHistory(context: Context) {
    runCatching {
        context.getSharedPreferences(CHAT_PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(CHAT_PREFS_KEY)
            .remove(CHAT_THREADS_KEY)
            .apply()
    }
}

private val FALLBACK_MODELS = listOf(
    ModelOption("gemini", "Gemini", "gemini-3.1-flash-lite", "Gemini 3.1 Flash Lite", "fast", true, "Fast", "Free/Low", "~₹0"),
    ModelOption("gemini", "Gemini", "gemini-3.5-flash-lite", "Gemini 3.5 Flash Lite", "fast", false, "Fast", "Low", "~₹0"),
    ModelOption("gemini", "Gemini", "gemini-4-helium", "Gemini 4 Helium", "balanced", false, "Pro", "Std", ""),
    ModelOption("gemini", "Gemini", "gemini-4-hydrogen", "Gemini 4 Hydrogen", "balanced", false, "Pro", "Std", ""),
    ModelOption("openai", "OpenAI", "gpt-6-luna", "GPT-6 Luna", "balanced", false, "GPT", "Std", ""),
    ModelOption("anthropic", "Claude", "claude-haiku-5-5", "Claude Haiku 5.5", "fast", false, "Claude", "Low", ""),
)

private val SAMPLE_PROMPTS = listOf(
    "Portfolio risk\nin 3 lines",
    "Top flexi-cap\nDirect funds",
    "Check technicals\nfor HDFCBANK",
    "Suggest a ₹10K\nPlayground trade",
)

private fun buildNextQuestions(prompt: String, reply: String): List<String> {
    val combined = "$prompt $reply".lowercase()
    return when {
        "mutual fund" in combined || "flexi" in combined || "sip" in combined -> listOf(
            "Compare expense ratios",
            "Suggest a ₹5K SIP split",
            "Check portfolio overlap",
        )
        "technical" in combined || "hdfcbank" in combined || "trend" in combined || "rsi" in combined -> listOf(
            "Key support levels?",
            "Add to watchlist",
            "₹10K entry plan",
        )
        "goal" in combined || "on track" in combined -> listOf(
            "Extra SIP to close gap?",
            "Review risk vs horizon",
            "2 low-cost index funds",
        )
        "playground" in combined || "trade" in combined || "test" in combined -> listOf(
            "Risk-reward breakdown",
            "Defensive hedge idea",
            "Check diversification",
        )
        "tax" in combined || "elss" in combined || "ltcg" in combined -> listOf(
            "Use ₹1.25L LTCG smartly",
            "Top ELSS Direct funds",
            "STCG vs LTCG impact",
        )
        else -> listOf(
            "Portfolio risk in 3 lines",
            "Am I on track for goals?",
            "Suggest a ₹10K test trade",
        )
    }
}

private fun formatModelPillLabel(provider: String, modelId: String, models: List<ModelOption>): String {
    val matched = models.firstOrNull { it.modelId.equals(modelId, ignoreCase = true) }
    if (matched != null && matched.label.isNotBlank()) return matched.label
    if (modelId.isNotBlank()) {
        return modelId
            .split("-")
            .joinToString(" ") { part ->
                part.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
            }
    }
    return provider.replaceFirstChar { it.uppercase() }.ifBlank { "Model" }
}

private fun applyTtsVoicePreference(engine: TextToSpeech, voiceGender: String) {
    val g = voiceGender.trim().lowercase()
    val targetPitch = when (g) {
        "female" -> 1.08f
        "male" -> 0.90f
        else -> 1.0f
    }
    runCatching { engine.setPitch(targetPitch) }
    runCatching {
        if (g == "default") {
            val defaultVoice = engine.defaultVoice
            if (defaultVoice != null) {
                engine.voice = defaultVoice
            } else {
                val res = engine.setLanguage(Locale("en", "IN"))
                if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                    engine.setLanguage(Locale.ENGLISH)
                }
            }
            return@runCatching
        }
        val voices = engine.voices?.toList().orEmpty()
        if (voices.isEmpty()) return@runCatching

        fun matchesGender(name: String, gender: String): Boolean {
            val n = name.lowercase()
            return if (gender == "female") {
                n.contains("female") ||
                    n.contains("#female") ||
                    n.contains("woman") ||
                    n.contains("samantha") ||
                    n.contains("karen") ||
                    n.contains("moira") ||
                    n.contains("tessa") ||
                    n.contains("en-in-x-ene") ||
                    n.contains("en-in-x-ena") ||
                    n.contains("en-in-x-enc") ||
                    n.contains("en-us-x-tpf") ||
                    n.contains("en-us-x-sfg") ||
                    n.contains("en-gb-x-gba") ||
                    n.contains("en-gb-x-gbc")
            } else {
                (n.contains("male") && !n.contains("female")) ||
                    n.contains("#male") ||
                    n.contains("man") && !n.contains("woman") ||
                    n.contains("rishi") ||
                    n.contains("daniel") ||
                    n.contains("en-in-x-end") ||
                    n.contains("en-in-x-enb") ||
                    n.contains("en-in-x-ene-male") ||
                    n.contains("en-us-x-tpd") ||
                    n.contains("en-us-x-iol") ||
                    n.contains("en-us-x-iom") ||
                    n.contains("en-gb-x-gbb") ||
                    n.contains("en-gb-x-gbd")
            }
        }

        val englishVoices = voices.filter { v ->
            v.locale?.language.equals("en", ignoreCase = true)
        }
        val pool = englishVoices.ifEmpty { voices }
        val ranked = pool
            .filter { matchesGender(it.name.orEmpty(), g) }
            .sortedWith(
                compareByDescending<android.speech.tts.Voice> {
                    it.locale?.country.equals("IN", ignoreCase = true)
                }.thenByDescending { !it.isNetworkConnectionRequired }
                    .thenByDescending { it.quality },
            )
        ranked.firstOrNull()?.let { engine.voice = it }
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun AiChatScreen(
    initialPrompt: String = "",
    activeProvider: String = "gemini",
    activeModelId: String = "gemini-3.1-flash-lite",
    availableModels: List<ModelOption> = emptyList(),
    exhaustedProviders: Set<String> = emptySet(),
    runsToday: Int = 0,
    dailyQuotaLimit: Int = 4,
    remainingToday: Int = 4,
    approvalRequired: Boolean = false,
    voiceGender: String = "default",
    onConsumeInitialPrompt: () -> Unit = {},
    onSelectModel: (provider: String, modelId: String) -> Unit = { _, _ -> },
    onSendMessage: suspend (prompt: String) -> ChatReplyResult,
    onCopyPrompt: (label: String, text: String) -> Unit = { _, _ -> },
    onOpenAiSetup: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = semanticColors()
    val listState = rememberLazyListState()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accent = if (isDark) colors.blue else MaterialTheme.colorScheme.primary

    val modelCatalog = remember(availableModels) {
        if (availableModels.isNotEmpty()) availableModels else FALLBACK_MODELS
    }
    var selectedProvider by remember(activeProvider) { mutableStateOf(activeProvider) }
    var selectedModelId by remember(activeModelId) { mutableStateOf(activeModelId) }
    var showModelMenu by remember { mutableStateOf(false) }
    var showHistorySheet by remember { mutableStateOf(false) }
    val historySheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val threads = remember {
        mutableStateListOf<ChatThread>().apply {
            addAll(loadChatThreads(context))
        }
    }
    var activeThreadId by remember {
        mutableStateOf(threads.firstOrNull()?.id)
    }
    val completedAnimIds = remember {
        mutableStateMapOf<String, Boolean>().apply {
            threads.firstOrNull()?.messages?.forEach { put(it.id, true) }
        }
    }
    val messages = remember {
        mutableStateListOf<ChatMessage>().apply {
            threads.firstOrNull()?.messages?.forEach { add(it.copy(isAnimated = false)) }
        }
    }
    var inputText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var voiceStatus by remember { mutableStateOf("") }

    fun persistActiveThread() {
        if (messages.isEmpty()) return
        val threadId = activeThreadId ?: UUID.randomUUID().toString().also { activeThreadId = it }
        val existingTitle = threads.firstOrNull { it.id == threadId }?.title?.takeIf { it.isNotBlank() }
        val title = existingTitle ?: makeThreadTitle(messages)
        val snapshot = messages.takeLast(CHAT_MAX_SAVED_MESSAGES).map { it.copy(isAnimated = false) }
        val updated = ChatThread(
            id = threadId,
            title = title,
            updatedAt = System.currentTimeMillis(),
            messages = snapshot,
        )
        val nextList = (listOf(updated) + threads.filterNot { it.id == threadId })
            .sortedByDescending { it.updatedAt }
            .take(CHAT_MAX_SAVED_THREADS)
        threads.clear()
        threads.addAll(nextList)
        saveChatThreads(context, nextList)
    }

    // Text-to-Speech (TTS) — built-in Android API
    var ttsReady by remember { mutableStateOf(false) }
    var autoSpeak by remember { mutableStateOf(false) }
    var speakingMessageId by remember { mutableStateOf<String?>(null) }
    val ttsRef = remember { mutableStateOf<TextToSpeech?>(null) }

    DisposableEffect(context) {
        val engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                ttsRef.value?.let { t ->
                    val res = t.setLanguage(Locale("en", "IN"))
                    if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                        t.setLanguage(Locale.ENGLISH)
                    }
                    t.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            speakingMessageId = utteranceId
                        }

                        override fun onDone(utteranceId: String?) {
                            if (speakingMessageId == utteranceId) speakingMessageId = null
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            if (speakingMessageId == utteranceId) speakingMessageId = null
                        }
                    })
                    applyTtsVoicePreference(t, voiceGender)
                    ttsReady = true
                }
            }
        }
        ttsRef.value = engine
        onDispose {
            runCatching {
                engine.stop()
                engine.shutdown()
            }
            ttsRef.value = null
            ttsReady = false
            speakingMessageId = null
        }
    }

    LaunchedEffect(ttsReady, voiceGender) {
        if (ttsReady) {
            ttsRef.value?.let { applyTtsVoicePreference(it, voiceGender) }
        }
    }

    fun speakMessage(msg: ChatMessage) {
        val engine = ttsRef.value ?: return
        if (!ttsReady) return
        if (speakingMessageId == msg.id) {
            engine.stop()
            speakingMessageId = null
            return
        }
        val cleanText = msg.text.replace(Regex("[*_`#]+"), "").trim()
        if (cleanText.isBlank()) return
        applyTtsVoicePreference(engine, voiceGender)
        speakingMessageId = msg.id
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, msg.id)
    }

    fun stopSpeaking() {
        ttsRef.value?.stop()
        speakingMessageId = null
    }

    fun startNewChat() {
        stopSpeaking()
        if (messages.isNotEmpty()) {
            persistActiveThread()
        }
        activeThreadId = null
        completedAnimIds.clear()
        messages.clear()
        inputText = ""
        voiceStatus = ""
    }

    fun openThread(thread: ChatThread) {
        stopSpeaking()
        if (messages.isNotEmpty() && activeThreadId != thread.id) {
            persistActiveThread()
        }
        activeThreadId = thread.id
        completedAnimIds.clear()
        messages.clear()
        val restored = thread.messages.map { it.copy(isAnimated = false) }
        restored.forEach { completedAnimIds[it.id] = true }
        messages.addAll(restored)
        inputText = ""
        voiceStatus = ""
        showHistorySheet = false
    }

    fun deleteThread(threadId: String) {
        val nextList = threads.filterNot { it.id == threadId }
        threads.clear()
        threads.addAll(nextList)
        saveChatThreads(context, nextList)
        if (activeThreadId == threadId) {
            stopSpeaking()
            activeThreadId = null
            completedAnimIds.clear()
            messages.clear()
        }
    }

    fun clearAllThreads() {
        stopSpeaking()
        threads.clear()
        clearChatHistory(context)
        activeThreadId = null
        completedAnimIds.clear()
        messages.clear()
        showHistorySheet = false
    }

    // Speech-to-Text (STT) — built-in Android API
    val speechLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                inputText = if (inputText.isBlank()) spoken else "${inputText.trim()} $spoken"
                voiceStatus = ""
            }
        }
    }

    fun launchVoiceInput() {
        voiceStatus = ""
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-IN")
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask anything…")
        }
        try {
            speechLauncher.launch(intent)
        } catch (_: ActivityNotFoundException) {
            voiceStatus = "Voice input not available on this device."
        } catch (_: Exception) {
            voiceStatus = "Could not start microphone."
        }
    }

    fun sendPrompt(rawPrompt: String) {
        val clean = rawPrompt.trim().replace("\n", " ")
        if (clean.isBlank() || isSending) return
        inputText = ""
        voiceStatus = ""
        messages.add(ChatMessage(isUser = true, text = clean))
        persistActiveThread()
        isSending = true
        scope.launch {
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
            val result = runCatching { onSendMessage(clean) }
                .getOrElse { ChatReplyResult(ok = false, reply = it.message ?: "Network error. Please try again.") }
            val trimmedReply = result.reply.trim()
            val safeReply = when {
                trimmedReply.isBlank() -> if (result.ok) "Done! Check your Goals tab for updates." else "Could not get a reply right now. Check AI Setup key."
                trimmedReply.startsWith("{") || trimmedReply.startsWith("[") -> "I couldn't format that response properly. Please try asking again in a simpler way."
                else -> trimmedReply
            }
            val nextQs = if (result.ok) {
                val recentUserTexts = messages
                    .filter { it.isUser }
                    .takeLast(6)
                    .map { it.text.trim().lowercase() }
                    .toSet()
                val prevAiChips = messages
                    .lastOrNull { !it.isUser }
                    ?.nextQuestions
                    ?.map { it.trim().lowercase() }
                    ?.toSet()
                    .orEmpty()
                val backendQs = result.nextQuestions
                    .map { it.trim() }
                    .filter { it.isNotBlank() }
                    .distinctBy { it.lowercase() }
                    .filter { q ->
                        val ql = q.lowercase()
                        ql != clean.lowercase() && ql !in recentUserTexts
                    }
                if (backendQs.isNotEmpty()) {
                    val freshBackend = backendQs.filter { it.lowercase() !in prevAiChips }
                    (freshBackend.ifEmpty { backendQs }).take(3)
                } else {
                    buildNextQuestions(clean, safeReply)
                        .distinctBy { it.lowercase() }
                        .filter { q ->
                            val ql = q.lowercase()
                            ql != clean.lowercase() && ql !in recentUserTexts && ql !in prevAiChips
                        }
                        .take(3)
                }
            } else {
                emptyList()
            }
            val aiMsg = ChatMessage(
                isUser = false,
                text = safeReply,
                nextQuestions = nextQs,
                source = result.source,
                modelUsed = result.modelUsed,
                isError = !result.ok,
                isAnimated = result.ok,
            )
            messages.add(aiMsg)
            persistActiveThread()
            isSending = false
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
            if (result.ok && autoSpeak) {
                speakMessage(aiMsg)
            }
        }
    }

    LaunchedEffect(initialPrompt) {
        if (initialPrompt.isNotBlank()) {
            inputText = initialPrompt.trim()
            onConsumeInitialPrompt()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        // Sleek Gemini-style Top Row: History + Model Picker Pill + Voice / New Chat
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                IconButton(
                    onClick = { showHistorySheet = true },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        Icons.Rounded.History,
                        contentDescription = "Chat history",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Box {
                    Surface(
                        onClick = { showModelMenu = true },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = formatModelPillLabel(selectedProvider, selectedModelId, modelCatalog),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Icon(
                                Icons.Rounded.ExpandMore,
                                contentDescription = "Switch model",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = showModelMenu,
                        onDismissRequest = { showModelMenu = false },
                    ) {
                        modelCatalog.forEach { opt ->
                            val isActive = opt.modelId.equals(selectedModelId, ignoreCase = true)
                            val isExhausted = opt.provider.lowercase() in exhaustedProviders
                            DropdownMenuItem(
                                text = {
                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            if (isExhausted) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(7.dp)
                                                        .clip(CircleShape)
                                                        .background(colors.red),
                                                )
                                            }
                                            Text(
                                                opt.label.ifBlank { opt.modelId },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isExhausted) colors.red else MaterialTheme.colorScheme.onSurface,
                                            )
                                            if (isExhausted) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = colors.red.copy(alpha = 0.14f),
                                                ) {
                                                    Text(
                                                        "Quota done",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = colors.red,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            opt.providerLabel.ifBlank { opt.provider.replaceFirstChar { it.uppercase() } } +
                                                if (opt.badge.isNotBlank()) " · ${opt.badge}" else "",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isExhausted) colors.red.copy(alpha = 0.78f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                },
                                trailingIcon = if (isActive) {
                                    {
                                        Icon(
                                            Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = accent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                } else {
                                    null
                                },
                                onClick = {
                                    selectedProvider = opt.provider
                                    selectedModelId = opt.modelId
                                    showModelMenu = false
                                    onSelectModel(opt.provider, opt.modelId)
                                },
                            )
                        }
                        DropdownMenuItem(
                            text = {
                                Text(
                                    "Manage API Keys…",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = accent,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            },
                            onClick = {
                                showModelMenu = false
                                onOpenAiSetup()
                            },
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = {
                        if (speakingMessageId != null) stopSpeaking() else autoSpeak = !autoSpeak
                    },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        if (speakingMessageId != null) Icons.Rounded.Stop
                        else if (autoSpeak) Icons.Rounded.VolumeUp
                        else Icons.Rounded.VolumeOff,
                        contentDescription = "Voice playback",
                        tint = if (autoSpeak || speakingMessageId != null) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp),
                    )
                }
                if (messages.isNotEmpty()) {
                    IconButton(
                        onClick = { startNewChat() },
                        modifier = Modifier.size(36.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = "New chat",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp),
                        )
                    }
                }
            }
        }

        // Minimal Quota Bar (text shown only when exhausted to warn against over-billing)
        val safeLimit = dailyQuotaLimit.coerceAtLeast(1)
        val safeRemaining = remainingToday.coerceIn(0, safeLimit)
        val quotaExhausted = approvalRequired || safeRemaining == 0
        val quotaLow = !quotaExhausted && safeRemaining == 1
        val quotaColor = when {
            quotaExhausted -> colors.red
            quotaLow -> colors.amber
            else -> colors.green
        }
        val quotaProgress = (runsToday.toFloat() / safeLimit.toFloat()).coerceIn(0f, 1f)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            LinearProgressIndicator(
                progress = { quotaProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onOpenAiSetup),
                color = quotaColor,
                trackColor = quotaColor.copy(alpha = 0.16f),
            )
            if (quotaExhausted) {
                Surface(
                    onClick = onOpenAiSetup,
                    shape = RoundedCornerShape(10.dp),
                    color = colors.red.copy(alpha = 0.12f),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Warning,
                            contentDescription = null,
                            tint = colors.red,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Quota reached — stop paid runs to avoid extra billing.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.red,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Main Chat Content or Calm Centered Empty State
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Hello!",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            "Ready to invest smarter?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }

                    // Compact 2×2 Sample Prompts Grid
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SAMPLE_PROMPTS.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                pair.forEach { prompt ->
                                    Surface(
                                        onClick = { sendPrompt(prompt) },
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(72.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(12.dp),
                                            contentAlignment = Alignment.CenterStart,
                                        ) {
                                            Text(
                                                prompt,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            val latestAiIndex = messages.indexOfLast { !it.isUser }
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
            ) {
                itemsIndexed(messages, key = { _, m -> m.id }) { idx, msg ->
                    GeminiStyleMessageRow(
                        message = msg,
                        alreadyTyped = !msg.isAnimated || completedAnimIds[msg.id] == true,
                        showNextQuestions = !msg.isUser && idx == latestAiIndex && !isSending,
                        isSpeaking = speakingMessageId == msg.id,
                        ttsReady = ttsReady,
                        accent = accent,
                        onTypewriterDone = {
                            completedAnimIds[msg.id] = true
                            val pos = messages.indexOfFirst { it.id == msg.id }
                            if (pos >= 0 && messages[pos].isAnimated) {
                                messages[pos] = messages[pos].copy(isAnimated = false)
                            }
                        },
                        onSpeakToggle = { speakMessage(msg) },
                        onCopy = { onCopyPrompt("Reply", msg.text) },
                        onPickNextQuestion = { q -> sendPrompt(q) },
                    )
                }

                if (isSending) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 4.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp,
                                color = accent,
                            )
                            Text(
                                "Thinking…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        if (voiceStatus.isNotBlank()) {
            Text(
                voiceStatus,
                style = MaterialTheme.typography.labelSmall,
                color = colors.amber,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 2.dp),
            )
        }

        // Floating Rounded Bottom Composer Pill (Gemini-style)
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            shadowElevation = 2.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (inputText.isEmpty()) {
                        Text(
                            "Ask anything…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    BasicTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = SolidColor(accent),
                        maxLines = 4,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { sendPrompt(inputText) }),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                IconButton(
                    onClick = { launchVoiceInput() },
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(Icons.Rounded.Mic, contentDescription = "Voice input", modifier = Modifier.size(20.dp))
                }
                FilledIconButton(
                    onClick = { sendPrompt(inputText) },
                    enabled = inputText.isNotBlank() && !isSending,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", modifier = Modifier.size(18.dp))
                }
            }
        }

        if (showHistorySheet) {
            ModalBottomSheet(
                onDismissRequest = { showHistorySheet = false },
                sheetState = historySheetState,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                "Chat History",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = accent.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    text = "${threads.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            showHistorySheet = false
                            startNewChat()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                    ) {
                        Icon(
                            Icons.Rounded.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("New Chat", fontWeight = FontWeight.SemiBold)
                    }

                    if (threads.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                "No saved chats yet. Start asking anything!",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                        }
                    } else {
                        val sortedThreads = threads.sortedByDescending { it.updatedAt }
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 380.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            items(sortedThreads, key = { it.id }) { thread ->
                                val isActiveThread = thread.id == activeThreadId
                                val msgCount = thread.messages.size
                                val msgLabel = if (msgCount == 1) "1 message" else "$msgCount messages"
                                Surface(
                                    onClick = { openThread(thread) },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isActiveThread) {
                                        accent.copy(alpha = 0.12f)
                                    } else {
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                        ) {
                                            Text(
                                                text = thread.title.ifBlank { makeThreadTitle(thread.messages) },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = if (isActiveThread) FontWeight.SemiBold else FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = "$msgLabel · ${formatThreadTime(thread.updatedAt)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        IconButton(
                                            onClick = { deleteThread(thread.id) },
                                            modifier = Modifier.size(34.dp),
                                        ) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete chat",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center,
                        ) {
                            TextButton(onClick = { clearAllThreads() }) {
                                Text(
                                    "Clear all history",
                                    color = colors.red,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GeminiStyleMessageRow(
    message: ChatMessage,
    alreadyTyped: Boolean,
    showNextQuestions: Boolean,
    isSpeaking: Boolean,
    ttsReady: Boolean,
    accent: androidx.compose.ui.graphics.Color,
    onTypewriterDone: () -> Unit,
    onSpeakToggle: () -> Unit,
    onCopy: () -> Unit,
    onPickNextQuestion: (String) -> Unit,
) {
    val colors = semanticColors()

    if (message.isUser) {
        // Right-aligned clean user pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(22.dp, 22.dp, 6.dp, 22.dp),
                modifier = Modifier.widthIn(max = 290.dp),
            ) {
                Text(
                    message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    } else {
        // Left-aligned borderless minimal AI reply with Gemini-style typewriter streaming
        val shouldAnimate = message.isAnimated && !message.isError && !alreadyTyped
        var visibleChars by remember(message.id) {
            mutableStateOf(if (shouldAnimate) 0 else message.text.length)
        }
        var typingDone by remember(message.id) {
            mutableStateOf(!shouldAnimate)
        }
        var showCursor by remember(message.id) { mutableStateOf(shouldAnimate) }

        LaunchedEffect(message.id) {
            if (!shouldAnimate) {
                visibleChars = message.text.length
                typingDone = true
                showCursor = false
                return@LaunchedEffect
            }
            var cur = visibleChars
            val total = message.text.length
            while (cur < total && !typingDone) {
                delay(16L)
                cur = (cur + 2).coerceAtMost(total)
                visibleChars = cur
            }
            typingDone = true
            onTypewriterDone()
        }

        LaunchedEffect(message.id, typingDone) {
            if (typingDone) {
                showCursor = false
                return@LaunchedEffect
            }
            while (!typingDone) {
                showCursor = !showCursor
                delay(400L)
            }
        }

        val displayedText = if (typingDone) {
            message.text
        } else {
            message.text.take(visibleChars) + if (showCursor) "▌" else ""
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !typingDone) {
                        visibleChars = message.text.length
                        typingDone = true
                        showCursor = false
                        onTypewriterDone()
                    },
            ) {
                Box(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (message.isError) colors.red.copy(alpha = 0.14f)
                            else accent.copy(alpha = 0.14f),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = if (message.isError) colors.red else accent,
                        modifier = Modifier.size(13.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        displayedText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (message.isError) colors.red else MaterialTheme.colorScheme.onSurface,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (ttsReady && !message.isError) {
                            IconButton(
                                onClick = onSpeakToggle,
                                modifier = Modifier.size(30.dp),
                            ) {
                                Icon(
                                    if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                    contentDescription = if (isSpeaking) "Stop reading" else "Read aloud",
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isSpeaking) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.size(30.dp),
                        ) {
                            Icon(
                                Icons.Rounded.ContentCopy,
                                contentDescription = "Copy reply",
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        val sourceLabel = when (message.source.lowercase()) {
                            "mcp+ai" -> "✨ AI + Live Data"
                            "mcp" -> "⚡ Live Data (No AI call)"
                            else -> ""
                        }
                        if (!message.isError && sourceLabel.isNotBlank()) {
                            Spacer(Modifier.width(4.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                border = BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                                ),
                            ) {
                                Text(
                                    text = sourceLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                }
            }

            AnimatedVisibility(
                visible = showNextQuestions && typingDone && message.nextQuestions.isNotEmpty(),
                enter = fadeIn(animationSpec = tween(260)),
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 34.dp),
                ) {
                    message.nextQuestions.take(3).forEach { nextQ ->
                        Surface(
                            onClick = { onPickNextQuestion(nextQ) },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                        ) {
                            Text(
                                nextQ,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}
