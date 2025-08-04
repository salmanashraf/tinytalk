package io.getstream.ai.chat.core.data.repository

import io.getstream.ai.chat.core.model.Persona
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PersonaRepositoryImpl @Inject constructor() : PersonaRepository {

    private val personas = mutableListOf<Persona>()

    override suspend fun savePersona(persona: Persona) {
        personas.add(persona) // Replace with Room/Firestore logic
    }

    override suspend fun getAllPersonas(): List<Persona> {
        return personas.toList()
    }
}