package com.echopersona.persona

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
    val firebaseBaseUrl: String get() = remoteConfigManager.getFirebaseUrl()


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



    fun savePersona(persona: Persona) {
        viewModelScope.launch {
            repository.savePersona(persona)
        }
    }
}
