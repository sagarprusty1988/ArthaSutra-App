package com.arthasutra.app.ui

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.UUID

private data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val nextQuestions: List<String> = emptyList(),
    val isError: Boolean = false,
)

private val MCP_KEYWORDS = listOf(
    "portfolio",
    "mutual fund",
    "technicals",
    "SIP",
    "risk",
    "watchlist",
    "playground",
    "tax",
)

private val MCP_SAMPLE_QUESTIONS = listOf(
    "Give a crisp 3-line summary of my portfolio risk",
    "Top Direct Growth flexi-cap mutual funds right now",
    "Check technicals & trend for HDFCBANK",
    "Am I on track for my active goals?",
    "Suggest a ₹10K test trade for my Playground",
)

private fun buildNextQuestions(prompt: String, reply: String): List<String> {
    val combined = "$prompt $reply".lowercase()
    return when {
        "mutual fund" in combined || "flexi" in combined || "sip" in combined -> listOf(
            "Compare expense ratio & 3Y returns of those funds",
            "Suggest a ₹5K monthly SIP split",
            "Check overlap with my current portfolio",
        )
        "technical" in combined || "hdfcbank" in combined || "trend" in combined || "rsi" in combined -> listOf(
            "Key support & resistance levels next?",
            "Add this stock to my watchlist with targets",
            "Suggest a ₹10K Playground entry plan",
        )
        "goal" in combined || "on track" in combined -> listOf(
            "How much extra SIP closes any gap?",
            "Review risk level vs my goal horizon",
            "Suggest 2 low-cost index funds for this goal",
        )
        "playground" in combined || "trade" in combined || "test" in combined -> listOf(
            "Explain the risk-reward of this test trade",
            "Give a defensive hedge idea for Playground",
            "Check my Playground diversification",
        )
        "tax" in combined || "elss" in combined || "ltcg" in combined -> listOf(
            "How to use ₹1.25L LTCG exemption smartly?",
            "Top ELSS Direct Growth funds right now",
            "Compare STCG vs LTCG on my holdings",
        )
        else -> listOf(
            "Give a crisp 3-line summary of my portfolio risk",
            "Am I on track for my active goals?",
            "Suggest a ₹10K test trade for my Playground",
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiChatScreen(
    initialPrompt: String = "",
    onConsumeInitialPrompt: () -> Unit = {},
    onSendMessage: suspend (prompt: String) -> Pair<Boolean, String>,
    onCopyPrompt: (label: String, text: String) -> Unit = { _, _ -> },
    onOpenUrl: (String) -> Unit = {},
    onOpenAiSetup: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val colors = semanticColors()
    val listState = rememberLazyListState()
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accent = if (isDark) colors.blue else MaterialTheme.colorScheme.primary

    val messages = remember { mutableStateListOf<ChatMessage>() }
    var inputText by remember { mutableStateOf("") }
    var isSending by remember { mutableStateOf(false) }
    var showPromptsStrip by remember { mutableStateOf(false) }
    var voiceStatus by remember { mutableStateOf("") }

    // Text-to-Speech (TTS) — 100% built-in Android API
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
        speakingMessageId = msg.id
        engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, msg.id)
    }

    fun stopSpeaking() {
        ttsRef.value?.stop()
        speakingMessageId = null
    }

    // Speech-to-Text (STT) — 100% built-in Android API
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
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Ask ArthaSutra AI…")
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
        val clean = rawPrompt.trim()
        if (clean.isBlank() || isSending) return
        inputText = ""
        voiceStatus = ""
        showPromptsStrip = false
        messages.add(ChatMessage(isUser = true, text = clean))
        isSending = true
        scope.launch {
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
            // Keep replies token-light and crisp while displaying only the user's clean text
            val backendPrompt = "$clean\n\n[Reply crisply in 3-5 short bullet lines, token-light, Indian market context.]"
            val (ok, replyText) = runCatching { onSendMessage(backendPrompt) }
                .getOrElse { false to (it.message ?: "Network error. Please try again.") }
            val safeReply = replyText.ifBlank {
                if (ok) "Done! Check your Goals tab for updates." else "Could not get a reply right now. Check AI Setup key."
            }
            val aiMsg = ChatMessage(
                isUser = false,
                text = safeReply,
                nextQuestions = if (ok) buildNextQuestions(clean, safeReply) else emptyList(),
                isError = !ok,
            )
            messages.add(aiMsg)
            isSending = false
            listState.animateScrollToItem((messages.size - 1).coerceAtLeast(0))
            if (ok && autoSpeak) {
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
        // Compact Top Utility Bar: Voice Read Toggle + Sample Prompts Toggle + Clear + AI Setup
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilterChip(
                        selected = autoSpeak || speakingMessageId != null,
                        onClick = {
                            if (speakingMessageId != null) {
                                stopSpeaking()
                            } else {
                                autoSpeak = !autoSpeak
                            }
                        },
                        leadingIcon = {
                            Icon(
                                if (speakingMessageId != null) Icons.Rounded.Stop
                                else if (autoSpeak) Icons.Rounded.VolumeUp
                                else Icons.Rounded.VolumeOff,
                                contentDescription = "Voice playback",
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        label = {
                            Text(
                                if (speakingMessageId != null) "Stop" else if (autoSpeak) "Voice On" else "Voice Off",
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                    )
                    if (messages.isNotEmpty()) {
                        FilterChip(
                            selected = showPromptsStrip,
                            onClick = { showPromptsStrip = !showPromptsStrip },
                            leadingIcon = {
                                Icon(
                                    if (showPromptsStrip) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = "Sample prompts",
                                    modifier = Modifier.size(16.dp),
                                )
                            },
                            label = { Text("Prompts", style = MaterialTheme.typography.labelSmall) },
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (messages.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                stopSpeaking()
                                messages.clear()
                            },
                            modifier = Modifier.size(34.dp),
                        ) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear chat", modifier = Modifier.size(18.dp))
                        }
                    }
                    IconButton(
                        onClick = onOpenAiSetup,
                        modifier = Modifier.size(34.dp),
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "AI Setup", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // Collapsible Keywords + MCP Sample Questions strip when chat is active
        AnimatedVisibility(visible = messages.isNotEmpty() && showPromptsStrip) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                KeywordsRow(
                    onPickKeyword = { kw ->
                        inputText = if (inputText.isBlank()) "Tell me about my $kw" else "${inputText.trim()} $kw"
                    },
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MCP_SAMPLE_QUESTIONS.forEach { q ->
                        AssistChip(
                            onClick = { sendPrompt(q) },
                            label = { Text(q, style = MaterialTheme.typography.labelSmall, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        )
                    }
                }
            }
        }

        // Main Chat / Empty-State Content
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 12.dp),
        ) {
            if (messages.isEmpty()) {
                // Hero Greeting Card
                item {
                    Card(
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = accent.copy(alpha = 0.10f)),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                IconBadge(Icons.Rounded.AutoAwesome, accent)
                                Column {
                                    Text(
                                        "ArthaSutra AI Chat",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        "Crisp, token-light answers with voice I/O",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }

                // Tappable MCP Keywords Row
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            "Quick Keywords",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 2.dp),
                        )
                        KeywordsRow(
                            onPickKeyword = { kw ->
                                inputText = if (inputText.isBlank()) "Tell me about my $kw" else "${inputText.trim()} $kw"
                            },
                        )
                    }
                }

                // Tappable MCP Best-Hit Sample Question Cards
                item {
                    Text(
                        "Best-Hit Sample Questions",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 2.dp),
                    )
                }
                items(MCP_SAMPLE_QUESTIONS) { q ->
                    Surface(
                        onClick = { sendPrompt(q) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                q,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // External AI Quick Row
                item {
                    ExternalAiStrip(
                        prompt = inputText.ifBlank { MCP_SAMPLE_QUESTIONS.first() },
                        onCopyPrompt = onCopyPrompt,
                        onOpenUrl = onOpenUrl,
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    ChatBubble(
                        message = msg,
                        isSpeaking = speakingMessageId == msg.id,
                        ttsReady = ttsReady,
                        onSpeakToggle = { speakMessage(msg) },
                        onCopy = { onCopyPrompt("AI Reply", msg.text) },
                        onPickNextQuestion = { q -> sendPrompt(q) },
                    )
                }

                if (isSending) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            Text(
                                "Thinking…",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Compact External AI strip at bottom of conversation
                item {
                    val lastUserText = messages.lastOrNull { it.isUser }?.text.orEmpty()
                    ExternalAiStrip(
                        prompt = inputText.ifBlank { lastUserText.ifBlank { MCP_SAMPLE_QUESTIONS.first() } },
                        onCopyPrompt = onCopyPrompt,
                        onOpenUrl = onOpenUrl,
                    )
                }
            }
        }

        if (voiceStatus.isNotBlank()) {
            Text(
                voiceStatus,
                style = MaterialTheme.typography.labelSmall,
                color = colors.amber,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
            )
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

        // Input Bar with Mic (STT) + TextField + Send
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            IconButton(
                onClick = { launchVoiceInput() },
                colors = IconButtonDefaults.iconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.size(44.dp),
            ) {
                Icon(Icons.Rounded.Mic, contentDescription = "Voice input")
            }
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text("Ask about portfolio, MF, SIP…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                singleLine = false,
                maxLines = 3,
                shape = RoundedCornerShape(22.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { sendPrompt(inputText) }),
                modifier = Modifier.weight(1f),
            )
            FilledIconButton(
                onClick = { sendPrompt(inputText) },
                enabled = inputText.isNotBlank() && !isSending,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send")
            }
        }
    }
}

@Composable
private fun KeywordsRow(onPickKeyword: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        MCP_KEYWORDS.forEach { kw ->
            Surface(
                onClick = { onPickKeyword(kw) },
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
            ) {
                Text(
                    kw,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChatBubble(
    message: ChatMessage,
    isSpeaking: Boolean,
    ttsReady: Boolean,
    onSpeakToggle: () -> Unit,
    onCopy: () -> Unit,
    onPickNextQuestion: (String) -> Unit,
) {
    val colors = semanticColors()
    val alignment = if (message.isUser) Alignment.End else Alignment.Start
    val bubbleColor = when {
        message.isUser -> MaterialTheme.colorScheme.primary
        message.isError -> colors.red.copy(alpha = 0.12f)
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f)
    }
    val textColor = when {
        message.isUser -> MaterialTheme.colorScheme.onPrimary
        message.isError -> colors.red
        else -> MaterialTheme.colorScheme.onSurface
    }
    val shape = if (message.isUser) {
        RoundedCornerShape(18.dp, 18.dp, 4.dp, 18.dp)
    } else {
        RoundedCornerShape(18.dp, 18.dp, 18.dp, 4.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Surface(
            color = bubbleColor,
            shape = shape,
            border = if (message.isError) BorderStroke(1.dp, colors.red.copy(alpha = 0.35f)) else null,
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                Text(
                    message.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = textColor,
                )
                if (!message.isUser) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (ttsReady && !message.isError) {
                            IconButton(
                                onClick = onSpeakToggle,
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(
                                    if (isSpeaking) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                                    contentDescription = if (isSpeaking) "Stop reading" else "Read aloud",
                                    modifier = Modifier.size(16.dp),
                                    tint = if (isSpeaking) colors.blue else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier.size(28.dp),
                        ) {
                            Icon(
                                Icons.Rounded.ContentCopy,
                                contentDescription = "Copy reply",
                                modifier = Modifier.size(15.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // 2-3 Clickable Next Question Chips after every AI reply
        if (!message.isUser && message.nextQuestions.isNotEmpty()) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(end = 16.dp),
            ) {
                message.nextQuestions.take(3).forEach { nextQ ->
                    Surface(
                        onClick = { onPickNextQuestion(nextQ) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                    ) {
                        Text(
                            nextQ,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExternalAiStrip(
    prompt: String,
    onCopyPrompt: (label: String, text: String) -> Unit,
    onOpenUrl: (String) -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "External AI (Gemini / Claude / ChatGPT)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                TextButton(
                    onClick = { onCopyPrompt("AI Chat Prompt", prompt) },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Copy", style = MaterialTheme.typography.labelSmall)
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf(
                    "Gemini" to "https://gemini.google.com/app",
                    "Claude" to "https://claude.ai/new",
                    "ChatGPT" to "https://chatgpt.com/",
                ).forEach { (label, url) ->
                    FilledTonalButton(
                        onClick = {
                            onCopyPrompt("AI Chat Prompt", prompt)
                            onOpenUrl(url)
                        },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(label, style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Rounded.OpenInNew, contentDescription = null, modifier = Modifier.size(13.dp))
                    }
                }
            }
        }
    }
}
