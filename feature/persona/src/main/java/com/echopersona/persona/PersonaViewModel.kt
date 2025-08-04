package com.echopersona.persona

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.getstream.ai.chat.core.data.repository.PersonaRepository
import io.getstream.ai.chat.core.model.Persona
import kotlinx.coroutines.launch
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class PersonaViewModel @Inject constructor(
    private val repository: PersonaRepository
) : ViewModel() {

    fun savePersona(persona: Persona) {
        viewModelScope.launch {
            repository.savePersona(persona)
        }
    }
}
