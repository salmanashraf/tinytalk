package com.tinytalk.world.feature.kids.stt

import kotlinx.coroutines.flow.Flow

interface SpeechToText {
    val results: Flow<SpeechToTextResult>
    fun startListening()
    fun stopListening()
    fun cancel()
    fun release()
}

sealed class SpeechToTextResult {
    data class Partial(val text: String) : SpeechToTextResult()
    data class Final(val text: String) : SpeechToTextResult()
    data class Error(val message: String) : SpeechToTextResult()
}
