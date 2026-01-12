package com.tinytalk.world.persona

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sa.chat.core.data.firebase.RemoteConfigManager
import com.sa.chat.core.data.repository.PersonaRepository
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.model.Persona
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject


@HiltViewModel
class PersonaViewModel @Inject constructor(
    private val repository: PersonaRepository,
    private val remoteConfigManager: RemoteConfigManager
) : ViewModel() {

    private val _channels = MutableStateFlow<List<Channel>>(emptyList())
    val channels: StateFlow<List<Channel>> = _channels
    private val _myChannels = MutableStateFlow<List<Channel>>(emptyList())
    val myChannels: StateFlow<List<Channel>> = _myChannels
    val firebaseBaseUrl: String get() = remoteConfigManager.getFirebaseUrl()
    private val _editing = MutableStateFlow<Persona?>(null)
    val editing: StateFlow<Persona?> = _editing


//    fun loadChannels(rawChannels: List<Channel>) {
//        _channels.value = rawChannels // show immediately
//    }

    fun loadChannels(rawChannels: List<Channel>) {
        // Keep raw Storage paths. PersonaCard constructs the final image URL.
        // For display convenience, if low-res is blank, fall back to full avatar path locally.
        val normalized = rawChannels.map { ch ->
            if ((ch.avatarPathLowRes.isNullOrBlank()) && !ch.avatarPath.isNullOrBlank())
                ch.copy(avatarPathLowRes = ch.avatarPath)
            else ch
        }
        _channels.value = normalized
    }

    fun loadMine() {
        viewModelScope.launch {
            val mine = repository.getAllPersonas()
            val mineAsChannels = mine.map { p ->
                Channel(
                    id = p.id,
                    name = p.name,
                    description = p.description,
                    greeting = p.greeting,
                    personality = p.personality,
                    avatarPath = p.avatarUrl,
                    avatarPathLowRes = p.avatarUrl,
                    category = "Mine"
                )
            }
            _myChannels.value = mineAsChannels
        }
    }

    fun loadPersona(personaId: String) {
        viewModelScope.launch {
            _editing.value = repository.getPersona(personaId)
        }
    }

    fun deletePersona(personaId: String) {
        viewModelScope.launch {
            repository.deletePersona(personaId)
            loadMine()
        }
    }


    fun savePersona(persona: Persona) {
        viewModelScope.launch {
            repository.savePersona(persona)
            loadMine()
        }
    }

    suspend fun getPersonaCount(): Int {
        return try { repository.getAllPersonas().size } catch (_: Exception) { 0 }
    }
}
