package com.tinytalk.world.feature.kids.tts

interface TextToSpeechEngine {
    fun setLanguage(localeTag: String)
    fun setSpeechRate(rate: Float)
    fun setVoiceStyle(style: com.tinytalk.world.feature.kids.model.VoiceStyle)
    fun speak(text: String, onDone: () -> Unit, onError: (String) -> Unit)
    fun stop()
    fun shutdown()
}
