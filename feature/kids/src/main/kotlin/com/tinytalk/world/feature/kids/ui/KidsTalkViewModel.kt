package com.tinytalk.world.feature.kids.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tinytalk.world.feature.kids.engine.KidsConversationEngine
import com.tinytalk.world.feature.kids.data.KidsSettingsRepository
import com.tinytalk.world.feature.kids.model.AgeTier
import com.tinytalk.world.feature.kids.model.KidsLanguage
import com.tinytalk.world.feature.kids.model.KidsMode
import com.tinytalk.world.feature.kids.model.KidsResponse
import com.tinytalk.world.feature.kids.model.KidsTalkStatus
import com.tinytalk.world.feature.kids.model.KidsTalkUiState
import com.tinytalk.world.feature.kids.stt.SpeechToText
import com.tinytalk.world.feature.kids.stt.SpeechToTextResult
import com.tinytalk.world.feature.kids.tts.TextToSpeechEngine
import com.sa.chat.core.data.repository.ChannelsRepository
import com.sa.chat.core.data.repository.MessagesRepository
import com.sa.network.chat.core.model.Channel
import com.sa.network.chat.core.model.Message
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class KidsTalkViewModel @Inject constructor(
    application: Application,
    private val engine: KidsConversationEngine,
    private val speechToText: SpeechToText,
    private val ttsEngine: TextToSpeechEngine,
    private val settingsRepository: KidsSettingsRepository,
    private val messagesRepository: MessagesRepository,
    private val channelsRepository: ChannelsRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(KidsTalkUiState())
    val uiState: StateFlow<KidsTalkUiState> = _uiState.asStateFlow()

    private var lastResponse: KidsResponse? = null
    private val channelId = "kids_default"
    private var currentVoiceSettings = settingsRepository.voiceSettings.value

    init {
        viewModelScope.launch {
            ensureKidsChannel()
        }
        viewModelScope.launch {
            speechToText.results.collect { result ->
                when (result) {
                    is SpeechToTextResult.Partial -> {
                        _uiState.update {
                            it.copy(
                                status = KidsTalkStatus.TRANSCRIBING,
                                userText = result.text,
                                errorMessage = null
                            )
                        }
                    }
                    is SpeechToTextResult.Final -> handleFinalTranscript(result.text)
                    is SpeechToTextResult.Error -> {
                        _uiState.update {
                            it.copy(
                                status = KidsTalkStatus.ERROR,
                                errorMessage = result.message,
                                isListening = false
                            )
                        }
                    }
                }
            }
        }
        viewModelScope.launch {
            settingsRepository.voiceSettings.collectLatest { settings ->
                currentVoiceSettings = settings
            }
        }
    }

    fun setMode(mode: KidsMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun startListening() {
        if (_uiState.value.isSpeaking) {
            ttsEngine.stop()
        }
        _uiState.update { it.copy(status = KidsTalkStatus.LISTENING, isListening = true, errorMessage = null) }
        speechToText.startListening()
    }

    fun stopListening() {
        if (!_uiState.value.isListening) return
        _uiState.update { it.copy(status = KidsTalkStatus.TRANSCRIBING, isListening = false) }
        speechToText.stopListening()
    }

    fun repeatLast() {
        val response = lastResponse ?: return
        speak(response)
    }

    fun saveLast() {
        val response = lastResponse ?: return
        viewModelScope.launch {
            val message = Message(
                id = UUID.randomUUID().toString(),
                message = response.text,
                sender = "AI",
                createdAt = System.currentTimeMillis(),
                tags = listOf("kids", "favorite")
            )
            messagesRepository.addMessage(channelId, message)
        }
    }

    fun setError(message: String) {
        _uiState.update { it.copy(status = KidsTalkStatus.ERROR, errorMessage = message) }
    }

    private fun handleFinalTranscript(text: String) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) {
            _uiState.update {
                it.copy(
                    status = KidsTalkStatus.ERROR,
                    errorMessage = "I didn't catch that. Please try again.",
                    isListening = false
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                status = KidsTalkStatus.THINKING,
                userText = cleaned,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            storeMessage(cleaned, sender = "User")
            val response = engine.respond(
                userText = cleaned,
                mode = _uiState.value.mode,
                ageTier = _uiState.value.ageTier,
                language = _uiState.value.language
            )
            lastResponse = response
            _uiState.update {
                it.copy(
                    assistantText = response.text,
                    lastDua = response.dua,
                    status = KidsTalkStatus.SPEAKING,
                    isSpeaking = true
                )
            }
            storeMessage(response.text, sender = "AI", tags = listOf("kids", _uiState.value.mode.name.lowercase()))
            speak(response)
        }
    }

    private fun speak(response: KidsResponse) {
        ttsEngine.setLanguage(_uiState.value.language.localeTag)
        ttsEngine.setSpeechRate(currentVoiceSettings.speechRate)
        ttsEngine.setVoiceStyle(currentVoiceSettings.style)
        _uiState.update { it.copy(status = KidsTalkStatus.SPEAKING, isSpeaking = true) }
        ttsEngine.speak(
            response.text,
            onDone = {
                _uiState.update { it.copy(status = KidsTalkStatus.IDLE, isSpeaking = false) }
            },
            onError = { message ->
                _uiState.update {
                    it.copy(
                        status = KidsTalkStatus.ERROR,
                        errorMessage = message,
                        isSpeaking = false
                    )
                }
            }
        )
    }

    private suspend fun storeMessage(message: String, sender: String, tags: List<String> = listOf("kids")) {
        if (FirebaseAuth.getInstance().currentUser == null) return
        val msg = Message(
            id = UUID.randomUUID().toString(),
            message = message,
            sender = sender,
            createdAt = System.currentTimeMillis(),
            tags = tags
        )
        messagesRepository.addMessage(channelId, msg)
    }

    private suspend fun ensureKidsChannel() {
        val channel = Channel(
            id = channelId,
            name = "Kids Buddy",
            description = "Kids Voice Buddy",
            category = "Kids",
            lastUsedAt = System.currentTimeMillis()
        )
        channelsRepository.addChannel(channel)
    }

    override fun onCleared() {
        super.onCleared()
        speechToText.release()
        ttsEngine.shutdown()
    }
}
