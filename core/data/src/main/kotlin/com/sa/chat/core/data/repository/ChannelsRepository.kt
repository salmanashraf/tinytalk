package com.sa.chat.core.data.repository

import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.model.ChannelsSnapshot
import kotlinx.coroutines.flow.Flow

interface ChannelsRepository {

  fun fetchChannels(): Flow<Result<ChannelsSnapshot?>>
  suspend fun addChannel(channel: Channel)

}
