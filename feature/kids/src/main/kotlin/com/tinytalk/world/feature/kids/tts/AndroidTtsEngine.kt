package com.tinytalk.world.feature.kids.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import java.util.UUID
import javax.inject.Inject
import com.tinytalk.world.feature.kids.model.VoiceStyle

class AndroidTtsEngine @Inject constructor(
    @ApplicationContext context: Context
) : TextToSpeechEngine {
    private var ready = false
    private lateinit var tts: TextToSpeech
    private var currentStyle: VoiceStyle = VoiceStyle.KID

    init {
        tts = TextToSpeech(context) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                tts.language = Locale.ENGLISH
                tts.setSpeechRate(0.8f)
                applyStyle(VoiceStyle.KID)
            }
        }
    }

    override fun setLanguage(localeTag: String) {
        if (!ready) return
        val locale = Locale.forLanguageTag(localeTag)
        tts.language = locale
    }

    override fun setSpeechRate(rate: Float) {
        if (!ready) return
        tts.setSpeechRate(rate.coerceIn(0.6f, 1.2f))
    }

    override fun setVoiceStyle(style: VoiceStyle) {
        if (!ready) return
        currentStyle = style
        applyStyle(style)
    }

    override fun speak(text: String, onDone: () -> Unit, onError: (String) -> Unit) {
        if (!ready) {
            onError("Text to speech isn't ready yet.")
            return
        }
        val utteranceId = UUID.randomUUID().toString()
        tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) = Unit

            override fun onDone(utteranceId: String?) {
                onDone()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                onError("I couldn't speak that. Please try again.")
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                onError("I couldn't speak that. Please try again.")
            }
        })
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
    }

    override fun stop() {
        tts.stop()
    }

    override fun shutdown() {
        tts.shutdown()
    }

    private fun applyStyle(style: VoiceStyle) {
        val locale = tts.language ?: Locale.ENGLISH
        tts.setPitch(
            when (style) {
                VoiceStyle.KID -> 1.35f
                VoiceStyle.BOY -> 1.1f
                VoiceStyle.GIRL -> 1.45f
                VoiceStyle.DEFAULT -> 1.0f
            }
        )
        selectVoice(locale, style)
    }

    private fun selectVoice(locale: Locale, style: VoiceStyle) {
        val voices = tts.voices ?: return
        val candidates = voices.filter { it.locale.language == locale.language }
        if (candidates.isEmpty()) return

        val child = candidates.firstOrNull { it.name.contains("child", true) || it.name.contains("kid", true) }
        val boy = candidates.firstOrNull { it.name.contains("boy", true) || it.name.contains("male", true) }
        val girl = candidates.firstOrNull { it.name.contains("girl", true) || it.name.contains("female", true) }
        val chosen = when (style) {
            VoiceStyle.KID -> child ?: boy ?: girl ?: candidates.first()
            VoiceStyle.BOY -> boy ?: child ?: candidates.first()
            VoiceStyle.GIRL -> girl ?: child ?: candidates.first()
            VoiceStyle.DEFAULT -> candidates.first()
        }
        tts.voice = chosen
    }
}
