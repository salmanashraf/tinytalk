package io.getstream.ai.chat.core.model

import kotlinx.serialization.Serializable

@Serializable
data class ChannelsSnapshot(
  val channels: Map<String, Channel>
)
