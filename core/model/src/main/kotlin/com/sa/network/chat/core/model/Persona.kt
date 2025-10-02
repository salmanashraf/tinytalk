package com.sa.network.chat.core.model

import androidx.annotation.Keep
import java.util.UUID

@Keep
data class Persona(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val description: String = "",
    val personality: String = "",
    val greeting: String = "",
    val avatarUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    // No-arg constructor for Firebase deserialization compatibility
    constructor() : this("", "", "", "", "", null, 0)
}
