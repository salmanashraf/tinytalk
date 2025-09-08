package com.sa.network.chat.core.model

import androidx.annotation.Keep
import kotlinx.serialization.Serializable
import java.util.UUID

@Keep
@Serializable
data class Channel(
  val id: String = UUID.randomUUID().toString(),
  val name: String = "",
  val description: String = "",
  val greeting: String = "",
  val personality: String = "Friendly and helpful",
  val avatarPath: String? = "",
  val avatarPathLowRes: String? = "",
  val category: String = "Other", //  Add this field
  val messages: List<Message> = emptyList(),
  val createdAt: Long = System.currentTimeMillis(),
  val lastUsedAt: Long = System.currentTimeMillis(),

  val moods: Map<String, String>? = null,
  val scenarios: List<String>? = null,
  val catchphrases: List<String>? = null,
  val featured: Boolean = false,
  val trending: Boolean = false,
  val introScene: String? = null
)

