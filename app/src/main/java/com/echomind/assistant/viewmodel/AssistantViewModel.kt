package com.echomind.assistant.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.echomind.assistant.data.database.AppDatabase
import com.echomind.assistant.data.database.Message
import com.echomind.assistant.data.repository.MessageRepository
import com.echomind.assistant.service.CommandProcessor
import com.echomind.assistant.service.TTSService
import com.echomind.assistant.service.VoiceRecognitionService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AssistantViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val repository = MessageRepository(database.messageDao())
    private val commandProcessor = CommandProcessor(application)

    // Initialize services lazily to avoid context issues
    private val _voiceService by lazy { VoiceRecognitionService(application) }
    private val _ttsService by lazy { TTSService(application) }

    // Provide public access to services
    val voiceService: VoiceRecognitionService get() = _voiceService
    val ttsService: TTSService get() = _ttsService

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _offlineMode = MutableStateFlow(false)
    val offlineMode: StateFlow<Boolean> = _offlineMode.asStateFlow()

    init {
        loadMessages()
        // Don't observe voice recognition in init - start when needed
    }

    private fun loadMessages() {
        viewModelScope.launch {
            repository.allMessages.collect { messageList ->
                _messages.value = messageList.reversed()
            }
        }
    }

    // Start observing voice recognition when we start listening
    private fun startVoiceObservation() {
        viewModelScope.launch {
            voiceService.recognizedText.collect { text ->
                if (text.isNotEmpty()) {
                    processUserInput(text)
                }
            }
        }
    }

    fun startListening() {
        startVoiceObservation() // Start observing when we actually need it
        voiceService.startListening(_offlineMode.value)
    }

    fun stopListening() {
        voiceService.stopListening()
    }

    fun processUserInput(input: String) {
        viewModelScope.launch {
            _isProcessing.value = true

            // Save user message
            val userMessage = Message(
                text = input,
                isUser = true,
                category = "general"
            )
            repository.insertMessage(userMessage)

            // Process command
            val response = commandProcessor.processCommand(input)

            // Save assistant response
            val assistantMessage = Message(
                text = response,
                isUser = false,
                category = "general"
            )
            repository.insertMessage(assistantMessage)

            // Speak response
            ttsService.speak(response)

            _isProcessing.value = false
        }
    }

    fun toggleOfflineMode() {
        _offlineMode.value = !_offlineMode.value
    }

    fun clearAllMessages() {
        viewModelScope.launch {
            repository.deleteAllMessages()
        }
    }

    fun deleteMessage(messageId: Long) {
        viewModelScope.launch {
            repository.deleteMessage(messageId)
        }
    }

    fun stopSpeaking() {
        ttsService.stop()
    }

    override fun onCleared() {
        super.onCleared()
        voiceService.destroy()
        ttsService.shutdown()
    }
}