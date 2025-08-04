package io.getstream.ai.chat.core.model.mock

import io.getstream.ai.chat.core.model.Channel
import io.getstream.ai.chat.core.model.Message
import java.util.UUID

object MockUtils {

  val channel: Channel
    get() = Channel(
      id = UUID.randomUUID().toString(),
      name = "Mock Persona",
      description = "A sample test persona used for UI rendering",
      greeting = "Hello, I’m your friendly mock AI!",
      personality = "Friendly and helpful",
      messages = listOf(
        Message(
          sender = "AI",
          message = "Hi, nice to meet you!",
        ),
      )
    )

  val channelList: List<Channel>
    get() = listOf(channel, channel, channel, channel)
}
