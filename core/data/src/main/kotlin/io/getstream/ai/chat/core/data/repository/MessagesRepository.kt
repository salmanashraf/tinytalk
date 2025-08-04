package io.getstream.ai.chat.core.data.repository

import io.getstream.ai.chat.core.model.Message
import kotlinx.coroutines.flow.Flow

interface MessagesRepository {
    fun getMessages(channelId: String): Flow<List<Message>>
    suspend fun addMessage(channelId: String, message: Message)
    suspend fun hasPreviousMessages(channelId: String): Boolean

}