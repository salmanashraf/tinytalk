package com.sa.network.chat.core.model

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class ChannelsSnapshot(
  val channels: Map<String, Channel>
)
