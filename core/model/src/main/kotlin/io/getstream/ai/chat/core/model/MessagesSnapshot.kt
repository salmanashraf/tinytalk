package io.getstream.ai.chat.core.model

import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Immutable
@Serializable
data class MessagesSnapshot(
  val messages: List<Message>,
)
