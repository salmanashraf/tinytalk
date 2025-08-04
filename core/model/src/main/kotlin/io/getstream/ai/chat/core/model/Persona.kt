package io.getstream.ai.chat.core.model

import java.util.UUID

data class Persona(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String,
    val personality: String,
    val greeting: String,
    val avatarUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)