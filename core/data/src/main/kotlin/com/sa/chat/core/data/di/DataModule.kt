package com.sa.chat.core.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import com.sa.chat.core.data.repository.ChannelsRepository
import com.sa.chat.core.data.repository.ChannelsRepositoryImpl
import com.sa.chat.core.data.repository.MessagesRepository
import com.sa.chat.core.data.repository.MessagesRepositoryImpl

@Module
@InstallIn(SingletonComponent::class)
internal interface DataModule {

  @Binds
  fun bindsChannelsRepository(channelsRepositoryImpl: ChannelsRepositoryImpl): ChannelsRepository

  @Binds
  fun bindsMessagesRepository(messagesRepositoryImpl: MessagesRepositoryImpl): MessagesRepository
}
