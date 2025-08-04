package io.getstream.ai.chat.core.model

import kotlinx.serialization.Serializable

@Serializable
data class MessagesArgs(
    val index: Int,
    val channel: Channel
)