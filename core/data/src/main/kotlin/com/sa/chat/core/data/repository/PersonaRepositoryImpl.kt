package com.sa.chat.core.data.repository

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.sa.network.chat.core.model.Persona
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PersonaRepositoryImpl @Inject constructor(
    private val database: FirebaseDatabase
) : PersonaRepository {

    private val ref get() = database.reference

    override suspend fun savePersona(persona: Persona) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            ref.child("user_personas").child(uid).child(persona.id).setValue(persona).await()
        } catch (e: Exception) {
            Log.e("PersonaRepository", "Failed to save persona: ${e.message}", e)
        }
    }

    override suspend fun getAllPersonas(): List<Persona> {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return emptyList()
        return try {
            val snap = ref.child("user_personas").child(uid).get().await()
            snap.children.mapNotNull { it.getValue(Persona::class.java) }
        } catch (e: Exception) {
            Log.e("PersonaRepository", "Failed to load personas: ${e.message}", e)
            emptyList()
        }
    }

    override suspend fun getPersona(id: String): Persona? {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return null
        return try {
            val snap = ref.child("user_personas").child(uid).child(id).get().await()
            snap.getValue(Persona::class.java)
        } catch (e: Exception) {
            Log.e("PersonaRepository", "Failed to load persona $id: ${e.message}", e)
            null
        }
    }

    override suspend fun deletePersona(id: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        try {
            ref.child("user_personas").child(uid).child(id).removeValue().await()
        } catch (e: Exception) {
            Log.e("PersonaRepository", "Failed to delete persona $id: ${e.message}", e)
        }
    }
}
