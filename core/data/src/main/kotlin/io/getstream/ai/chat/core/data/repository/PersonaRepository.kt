package io.getstream.ai.chat.core.data.repository

import io.getstream.ai.chat.core.model.Persona

interface PersonaRepository {
    suspend fun savePersona(persona: Persona)
    suspend fun getAllPersonas(): List<Persona>
}