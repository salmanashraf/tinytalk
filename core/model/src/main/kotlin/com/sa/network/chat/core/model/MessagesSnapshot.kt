package com.sa.network.chat.core.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import kotlinx.serialization.Serializable

@Keep
@Immutable
@Serializable
data class MessagesSnapshot(
  val messages: List<Message>,
)
