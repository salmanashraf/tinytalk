package com.tinytalk.world.persona

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sa.chat.core.data.repository.ChannelsRepository
import com.sa.network.chat.core.model.Channel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class CreatePersonaViewModel @Inject constructor(
    private val channelsRepository: ChannelsRepository,
) : ViewModel() {

    private val _canCreate = MutableStateFlow<Boolean?>(null)
    val canCreate: StateFlow<Boolean?> = _canCreate

    fun checkCap() {
        // Basic behavior: allow creating by default. Hook up caps later if needed.
        if (_canCreate.value == null) _canCreate.value = true
    }

    fun save(channel: Channel) {
        viewModelScope.launch {
            channelsRepository.addChannel(channel)
        }
    }
}

