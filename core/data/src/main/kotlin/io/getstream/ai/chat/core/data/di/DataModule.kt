package io.getstream.ai.chat.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.getstream.ai.chat.core.data.repository.ChannelsRepository
import io.getstream.ai.chat.core.data.repository.ChannelsRepositoryImpl
import io.getstream.ai.chat.core.data.repository.MessagesRepository
import io.getstream.ai.chat.core.data.repository.MessagesRepositoryImpl

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {

  @Binds
  fun bindsChannelsRepository(channelsRepositoryImpl: ChannelsRepositoryImpl): ChannelsRepository

  @Binds
  fun bindsMessagesRepository(messagesRepositoryImpl: MessagesRepositoryImpl): MessagesRepository
}
