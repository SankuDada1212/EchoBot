package com.echomind.assistant.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.echomind.assistant.ui.components.ChatMessageItem
import com.echomind.assistant.ui.components.VoiceButton
import com.echomind.assistant.ui.components.WaveformAnimation
import com.echomind.assistant.viewmodel.AssistantViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: AssistantViewModel,
    onNavigateToSettings: () -> Unit
) {
    val messages by viewModel.messages.collectAsState()
    val isListening by viewModel.voiceService.isListening.collectAsState()
    val isSpeaking by viewModel.ttsService.isSpeaking.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()

    val listState = rememberLazyListState()

    // Auto-scroll to bottom when new message arrives
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("EchoMind") },
                actions = {
                    IconButton(onClick = { viewModel.clearAllMessages() }) {
                        Icon(Icons.Default.Delete, contentDescription = "Clear chat")
                    }
                    IconButton(onClick = onNavigateToSettings) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Status indicator
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = when {
                    isListening -> MaterialTheme.colorScheme.primaryContainer
                    isSpeaking -> MaterialTheme.colorScheme.secondaryContainer
                    isProcessing -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.surface
                }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when {
                        isListening -> {
                            WaveformAnimation(isActive = true)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Listening...",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        isSpeaking -> Text(
                            "Speaking...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        isProcessing -> Text(
                            "Processing...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        else -> Text(
                            "Tap the microphone to start",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            // Messages list
            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "👋",
                            style = MaterialTheme.typography.displayLarge
                        )
                        Text(
                            "Hello! I'm EchoMind",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            "Your personal voice assistant",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    state = listState,
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    items(messages) { message ->
                        ChatMessageItem(message = message)
                    }
                }
            }

            // Voice button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                VoiceButton(
                    isListening = isListening,
                    onStartListening = { viewModel.startListening() },
                    onStopListening = { viewModel.stopListening() }
                )
            }
        }
    }
}