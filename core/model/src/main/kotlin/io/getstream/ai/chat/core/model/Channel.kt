package io.getstream.ai.chat.core.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class Channel(
  val id: String = UUID.randomUUID().toString(),
  val name: String = "",
  val description: String = "",
  val greeting: String = "",
  val personality: String = "Friendly and helpful",
  val avatarUrl: String? = "",
  val category: String = "Other", //  Add this field
  val messages: List<Message> = emptyList(),
  val createdAt: Long = System.currentTimeMillis(),
  val lastUsedAt: Long = System.currentTimeMillis()

)

