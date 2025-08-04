package io.getstream.ai.chat.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Message(
    val id: String = "",
    val message: String = "",
    val sender: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", 0)
    val isBot: Boolean get() = sender.equals("AI", ignoreCase = true)

    companion object {
        fun defaultMessage(): Message {
            return Message(
                id = "233",
                message = "Hi, this is an AI ChatBot",
                sender = "AI",
                createdAt = System.currentTimeMillis()
            )
        }
    }
}