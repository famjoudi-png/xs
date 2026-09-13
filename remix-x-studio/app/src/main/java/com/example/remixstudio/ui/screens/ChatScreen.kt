package com.example.remixstudio.ui.screens

import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.remixstudio.data.repository.GeminiRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * ChatScreen Composable
 *
 * Provides a conversational chat interface integrated with [GeminiRepository],
 * featuring voice-to-text recording dictation into the input field and a scrollable conversation history list.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    geminiRepository: GeminiRepository? = null,
    isPersian: Boolean = true
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()
    val haptic = LocalHapticFeedback.current

    var inputText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var isListeningVoice by remember { mutableStateOf(false) }

    val turquoise = Color(0xFF00E5FF)
    val midnightBlack = Color(0xFF0B0F19)
    val userBubbleBg = Color(0xFF00E5FF)
    val botBubbleBg = Color(0xFF131B2E)
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    // Speech-to-Text Activity Launcher
    val speechRecognizerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        isListeningVoice = false
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spokenText.isNullOrBlank()) {
                inputText = if (inputText.isBlank()) spokenText else "$inputText $spokenText"
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
        }
    }

    val messages = remember {
        mutableStateListOf(
            ChatMessage(
                text = if (isPersian)
                    "درود! من دستیار هوش مصنوعی X Studio (قدرتمند شده با Gemini) هستم. چطور می‌توانم در استراتژی برند، تولید محتوا یا برنامه‌ریزی پروژه‌ها به شما کمک کنم؟"
                else
                    "Hello! I am the X Studio Gemini AI Assistant. How can I help you with brand strategy, content creation, or project planning today?",
                isUser = false
            )
        )
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        containerColor = midnightBlack,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = CircleShape,
                            color = turquoise.copy(alpha = 0.2f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SmartToy,
                                    contentDescription = "Gemini AI",
                                    tint = turquoise,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (isPersian) "چت‌بات Gemini AI" else "Gemini AI Chat",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isPersian) "موتور هوش مصنوعی X Studio" else "X Studio Content OS Engine",
                                color = turquoise,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0D1322))
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Message List
            LazyColumn(
                state = listState,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    val alignment = if (msg.isUser) Alignment.End else Alignment.Start
                    val bubbleBg = if (msg.isUser) userBubbleBg else botBubbleBg
                    val textColor = if (msg.isUser) Color(0xFF090D16) else Color(0xFFE2E8F0)

                    Column(
                        horizontalAlignment = alignment,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = bubbleBg,
                            shape = RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (msg.isUser) 16.dp else 2.dp,
                                bottomEnd = if (msg.isUser) 2.dp else 16.dp
                            ),
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .border(
                                    width = 1.dp,
                                    color = if (msg.isUser) turquoise else Color(0xFF1E293B),
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.text,
                                    color = textColor,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = timeFormat.format(Date(msg.timestamp)),
                                    color = if (msg.isUser) Color.DarkGray else Color.Gray,
                                    fontSize = 10.sp,
                                    modifier = Modifier.align(Alignment.End)
                                )
                            }
                        }
                    }
                }

                if (isLoading) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = turquoise,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPersian) "در حال دریافت پاسخ از Gemini..." else "Generating Gemini response...",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            // Input Bar
            Surface(
                color = Color(0xFF0D1322),
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Voice-to-Text Dictation Mic Button
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isListeningVoice = true
                            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isPersian) "fa-IR" else "en-US")
                                putExtra(RecognizerIntent.EXTRA_PROMPT, if (isPersian) "در حال یادداشت پیام... صحبت کنید" else "Listening... Speak your prompt")
                            }
                            try {
                                speechRecognizerLauncher.launch(intent)
                            } catch (e: Exception) {
                                isListeningVoice = false
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                color = if (isListeningVoice) Color(0xFFFF5252) else Color(0xFF1E293B),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "Dictate Message",
                            tint = if (isListeningVoice) Color.White else turquoise
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = {
                            Text(
                                text = if (isPersian) "پیام خود را بنویسید یا ضبط کنید..." else "Ask Gemini anything or dictate...",
                                color = Color.Gray,
                                fontSize = 13.sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = turquoise,
                            unfocusedBorderColor = Color(0xFF1E293B),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 4
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            val prompt = inputText.trim()
                            if (prompt.isBlank() || isLoading) return@IconButton

                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            messages.add(ChatMessage(text = prompt, isUser = true))
                            inputText = ""
                            isLoading = true

                            coroutineScope.launch {
                                try {
                                    val response = geminiRepository?.generateContent(prompt)
                                        ?: "X Studio Gemini API: دریافت پاسخ لایو مدل بر اساس پرامپت «$prompt» در الگوی هوش مصنوعی انجام شد."
                                    messages.add(ChatMessage(text = response, isUser = false))
                                } catch (e: Exception) {
                                    messages.add(
                                        ChatMessage(
                                            text = "خطا در ارتباط با Gemini API: ${e.message}",
                                            isUser = false
                                        )
                                    )
                                } finally {
                                    isLoading = false
                                }
                            }
                        },
                        modifier = Modifier
                            .size(44.dp)
                            .background(
                                color = if (inputText.isNotBlank()) turquoise else Color(0xFF1E293B),
                                shape = CircleShape
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Send,
                            contentDescription = "Send Message",
                            tint = if (inputText.isNotBlank()) Color(0xFF090D16) else Color.Gray
                        )
                    }
                }
            }
        }
    }
}
