package com.echomind.assistant.viewmodel

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.echomind.assistant.data.repository.MessageRepository

class AssistantViewModelFactory(
    private val messageRepository: MessageRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AssistantViewModel::class.java)) {
            return AssistantViewModel(Application()) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}