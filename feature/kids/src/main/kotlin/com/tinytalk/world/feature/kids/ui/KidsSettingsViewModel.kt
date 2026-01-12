package com.tinytalk.world.feature.kids.ui

import androidx.lifecycle.ViewModel
import com.tinytalk.world.feature.kids.data.KidsSettingsRepository
import com.tinytalk.world.feature.kids.model.KidsVoiceSettings
import com.tinytalk.world.feature.kids.model.VoiceStyle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class KidsSettingsViewModel @Inject constructor(
    private val settingsRepository: KidsSettingsRepository
) : ViewModel() {
    val voiceSettings: StateFlow<KidsVoiceSettings> = settingsRepository.voiceSettings

    fun setVoiceStyle(style: VoiceStyle) {
        settingsRepository.updateVoiceStyle(style)
    }

    fun setSpeechRate(rate: Float) {
        settingsRepository.updateSpeechRate(rate)
    }
}
