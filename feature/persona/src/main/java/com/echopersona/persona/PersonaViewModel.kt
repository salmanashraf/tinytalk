package com.echopersona.persona

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.echopersona.persona.data.getImageUrl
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
        // Step 1: show instantly from assets
        _channels.value = rawChannels

        // Step 2: resolve images in background
        viewModelScope.launch {
            rawChannels.forEachIndexed { index, channel ->
                val path = channel.avatarPathLowRes
                if (!path.isNullOrBlank() && !path.startsWith("http")) {
                    try {
                        val url = getImageUrl(path) // Firebase Storage download URL
                        if (!url.isNullOrBlank()) {
                            val updatedChannel = channel.copy(
                                // Only update low-res display path; keep original avatarPath intact
                                avatarPathLowRes = url
                            )

                            _channels.value = _channels.value.toMutableList().apply {
                                if (index in indices) set(index, updatedChannel)
                            }
                        }
                    } catch (_: Exception) {
                        // Ignore and keep old path
                    }
                }
            }
        }
    }



    fun savePersona(persona: Persona) {
        viewModelScope.launch {
            repository.savePersona(persona)
        }
    }
}
