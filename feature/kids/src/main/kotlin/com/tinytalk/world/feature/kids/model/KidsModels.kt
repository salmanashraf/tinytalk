package com.tinytalk.world.feature.kids.model

import kotlinx.serialization.Serializable

enum class KidsMode(val label: String) {
    DUAS("Duas"),
    STORIES("Stories"),
    MANNERS("Manners"),
    RAMADAN("Ramadan"),
    QA("Q&A")
}

enum class AgeTier(val label: String, val maxSentences: Int) {
    AGE_2_3("2-3", 1),
    AGE_4_5("4-5", 2),
    AGE_6_7("6-7", 2),
    AGE_8_10("8-10", 3)
}

enum class KidsLanguage(val label: String, val localeTag: String) {
    ENGLISH("English", "en"),
    MALAY("Malay", "ms"),
    URDU("Urdu", "ur"),
    ARABIC("Arabic", "ar")
}

enum class VoiceStyle(val label: String) {
    DEFAULT("Default"),
    KID("Kid"),
    BOY("Boy"),
    GIRL("Girl")
}

data class KidsVoiceSettings(
    val style: VoiceStyle = VoiceStyle.KID,
    val speechRate: Float = 0.8f
)

@Serializable
data class KidsDua(
    val id: String,
    val title: String,
    val keywords: List<String>,
    val arabic: String,
    val transliteration: String,
    val meaning: String,
    val response: String
)

@Serializable
data class KidsStory(
    val id: String,
    val title: String,
    val keywords: List<String>,
    val text: String
)

@Serializable
data class KidsQa(
    val id: String,
    val question: String,
    val keywords: List<String>,
    val answer: String
)

data class KidsResponse(
    val text: String,
    val dua: KidsDua? = null
)

enum class KidsTalkStatus {
    IDLE,
    LISTENING,
    TRANSCRIBING,
    THINKING,
    SPEAKING,
    ERROR
}

data class KidsTalkUiState(
    val status: KidsTalkStatus = KidsTalkStatus.IDLE,
    val mode: KidsMode = KidsMode.DUAS,
    val ageTier: AgeTier = AgeTier.AGE_6_7,
    val language: KidsLanguage = KidsLanguage.ENGLISH,
    val userText: String = "",
    val assistantText: String = "",
    val lastDua: KidsDua? = null,
    val errorMessage: String? = null,
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false
)
