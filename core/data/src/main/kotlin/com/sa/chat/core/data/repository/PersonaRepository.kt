package com.sa.chat.core.data.repository

import com.sa.network.chat.core.model.Persona

interface PersonaRepository {
    suspend fun savePersona(persona: Persona)
    suspend fun getAllPersonas(): List<Persona>
    suspend fun getPersona(id: String): Persona?
    suspend fun deletePersona(id: String)
}
