package io.getstream.ai.chat.core.navigation

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface NavigationModule {

  @Binds
  @Singleton
  @Named("string")
  fun bindAIChatNavigator(
    aiChatNavigator: AIChatNavigator
  ): AppComposeNavigator<String>

  @Binds
  @Singleton
  @Named("string_compose")
  fun bindStringNavigator(
    impl: StringComposeNavigator
  ): AppComposeNavigator<String>

}

