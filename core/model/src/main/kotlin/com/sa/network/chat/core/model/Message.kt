package com.sa.network.chat.core.model

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class Message(
    val id: String = "",
    val message: String = "",
    val sender: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    // Optional tags for lightweight message metadata (e.g., #hashtags, premium/free)
    val tags: List<String> = emptyList()
) {
    constructor() : this("", "", "", 0, emptyList())
    val isBot: Boolean get() = sender.equals("AI", ignoreCase = true)
}
