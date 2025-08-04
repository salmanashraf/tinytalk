package io.getstream.ai.chat.core.data.repository

import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.core.model.ChannelsSnapshot
import kotlinx.coroutines.flow.Flow

interface ChannelsRepository {

  fun fetchChannels(): Flow<Result<ChannelsSnapshot?>>
  suspend fun addChannel(channel: Channel)

}
