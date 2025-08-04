package io.getstream.ai.chat.core.network

import javax.inject.Qualifier
import kotlin.annotation.AnnotationRetention.RUNTIME

@Qualifier
@Retention(RUNTIME)
annotation class Dispatcher(val aiChatDispatchers: AIChatDispatchers)

enum class AIChatDispatchers {
  IO,
}
