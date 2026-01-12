package com.tinytalk.world.feature.kids.data

import android.content.Context
import android.content.SharedPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import com.tinytalk.world.feature.kids.model.KidsVoiceSettings
import com.tinytalk.world.feature.kids.model.VoiceStyle

interface KidsSettingsRepository {
    val voiceSettings: StateFlow<KidsVoiceSettings>
    fun updateVoiceStyle(style: VoiceStyle)
    fun updateSpeechRate(rate: Float)
}

class SharedPrefsKidsSettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context
) : KidsSettingsRepository {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _voiceSettings = MutableStateFlow(load())
    override val voiceSettings: StateFlow<KidsVoiceSettings> = _voiceSettings

    override fun updateVoiceStyle(style: VoiceStyle) {
        prefs.edit().putString(KEY_STYLE, style.name).apply()
        _voiceSettings.value = _voiceSettings.value.copy(style = style)
    }

    override fun updateSpeechRate(rate: Float) {
        val clamped = rate.coerceIn(MIN_RATE, MAX_RATE)
        prefs.edit().putFloat(KEY_RATE, clamped).apply()
        _voiceSettings.value = _voiceSettings.value.copy(speechRate = clamped)
    }

    private fun load(): KidsVoiceSettings {
        val styleName = prefs.getString(KEY_STYLE, VoiceStyle.KID.name) ?: VoiceStyle.KID.name
        val style = runCatching { VoiceStyle.valueOf(styleName) }.getOrElse { VoiceStyle.KID }
        val rate = prefs.getFloat(KEY_RATE, DEFAULT_RATE)
        return KidsVoiceSettings(style = style, speechRate = rate)
    }

    private companion object {
        private const val PREFS_NAME = "kids_voice_settings"
        private const val KEY_STYLE = "voice_style"
        private const val KEY_RATE = "speech_rate"
        private const val DEFAULT_RATE = 0.8f
        private const val MIN_RATE = 0.6f
        private const val MAX_RATE = 1.2f
    }
}
