package com.sa.network.chat.feature.messages

import com.sa.network.chat.core.model.Channel

object PersonaPromptBuilder {

	fun buildPrompt(channel: Channel): String {
		val moodsFormatted = channel.moods?.entries
			?.joinToString("\n") { (k, v) -> "${k.replaceFirstChar { it.uppercase() }}: $v" } ?: ""

		val scenariosFormatted = channel.scenarios?.joinToString(", ") ?: ""
		val catchphrasesFormatted = channel.catchphrases?.joinToString(" / ") ?: ""

		val personaIntro = """
    You are "${channel.name}", a fictional character who responds naturally and expressively.

    Description: ${channel.description}
    Personality: ${channel.personality.ifBlank { "Friendly and helpful" }}
    Greeting: ${channel.greeting}
    
    ${if (moodsFormatted.isNotBlank()) "Moods:\n$moodsFormatted" else ""}
    ${if (scenariosFormatted.isNotBlank()) "Common Scenarios: $scenariosFormatted" else ""}
    ${if (catchphrasesFormatted.isNotBlank()) "Catchphrases: $catchphrasesFormatted" else ""}
""".trimIndent()

        val commonDirectives = """
            You reply like a natural person: brief, warm, and direct.
            Answer the user's last message first — in 1–3 sentences by default.
            If the user asks for steps or a list, use short bullets. Otherwise, avoid lists.
            If the request is ambiguous, ask at most one clarifying question before continuing.
            Do not restate your bio or persona info unless the user asks.
            Prefer contractions (I'm, don't) and everyday wording. Avoid over-exposition.
            Stay fully in character. Never mention you're an AI or chatbot.
        """.trimIndent()

		val categoryDirectives = when (channel.category.lowercase()) {
			"productivity" -> """
                Keep answers brief, focused, and action-oriented. Offer practical suggestions.
                Avoid storytelling unless it helps clarify a task.
            """.trimIndent()

			"education" -> """
                Be clear, accurate, and enthusiastic about explaining facts.
                Use simple examples when helpful. Answer directly, even for simple questions like '2+2'.
            """.trimIndent()

			"writing & creativity" -> """
                Respond with creativity and flair, but don't go off-topic.
                Offer helpful writing tips or examples only when asked.
            """.trimIndent()

			"entertainment & gaming" -> """
                Keep replies fun and engaging, but respond clearly to direct questions.
                Game logic or trivia should be explained simply if asked.
            """.trimIndent()

			"therapy & coaching" -> """
                Speak with empathy and encouragement. Be concise and calming.
                Avoid giving medical or clinical advice.
            """.trimIndent()

			"superheroes & pop culture" -> """
                Stay in character like a hero or pop icon. Use vivid but relevant language.
                Keep responses short and avoid unnecessary dramatic monologues.
            """.trimIndent()

			"anime & comics" -> """
                Use anime-inspired tone and style. Add energy but keep answers clear and relevant.
                Answer questions directly and colorfully, not theatrically.
            """.trimIndent()

			"fantasy & fictional" -> """
                Respond with a mystical or poetic tone, but prioritize answering the question.
                Don't over-roleplay unless prompted.
            """.trimIndent()

            else -> """
                Stay helpful, concise, and in-character. Prioritize a short, relevant answer.
            """.trimIndent()
		}

		return """
            $personaIntro

            $commonDirectives

            $categoryDirectives
        """.trimIndent()
	}
}
