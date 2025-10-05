package com.echomind.assistant.data.repository

import com.echomind.assistant.data.database.Message
import com.echomind.assistant.data.database.MessageDao
import kotlinx.coroutines.flow.Flow

class MessageRepository(private val messageDao: MessageDao) {

    val allMessages: Flow<List<Message>> = messageDao.getAllMessages()

    suspend fun insertMessage(message: Message) {
        messageDao.insertMessage(message)
    }

    fun getRecentMessages(limit: Int): Flow<List<Message>> {
        return messageDao.getRecentMessages(limit)
    }

    fun getMessagesByCategory(category: String): Flow<List<Message>> {
        return messageDao.getMessagesByCategory(category)
    }

    fun searchMessages(query: String): Flow<List<Message>> {
        return messageDao.searchMessages(query)
    }

    suspend fun deleteMessage(messageId: Long) {
        messageDao.deleteMessage(messageId)
    }

    suspend fun deleteAllMessages() {
        messageDao.deleteAllMessages()
    }
}