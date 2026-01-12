package com.tinytalk.world.feature.kids.engine

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.FirebaseAIException
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.PromptBlockedException
import com.tinytalk.world.feature.kids.data.KidsContentRepository
import com.tinytalk.world.feature.kids.model.AgeTier
import com.tinytalk.world.feature.kids.model.KidsLanguage
import com.tinytalk.world.feature.kids.model.KidsMode
import com.tinytalk.world.feature.kids.model.KidsResponse
import com.tinytalk.world.feature.kids.policy.KidsIslamicPolicy
import com.tinytalk.world.feature.kids.policy.PolicyResult
import javax.inject.Inject

class KidsConversationEngine @Inject constructor(
    private val policy: KidsIslamicPolicy,
    private val contentRepository: KidsContentRepository
) {
    private val model = Firebase.ai(backend = GenerativeBackend.googleAI())
        .generativeModel(modelName = "gemini-2.5-flash")

    suspend fun respond(
        userText: String,
        mode: KidsMode,
        ageTier: AgeTier,
        language: KidsLanguage
    ): KidsResponse {
        when (val result = policy.evaluate(userText)) {
            is PolicyResult.Blocked -> return KidsResponse(result.message)
            PolicyResult.Allowed -> Unit
        }

        if (mode == KidsMode.DUAS) {
            val dua = contentRepository.findDua(userText)
            if (dua != null) return KidsResponse(dua.response, dua)
        }

        if (mode == KidsMode.STORIES) {
            val story = contentRepository.findStory(userText)
            if (story != null) return KidsResponse(story.text)
        }

        if (mode == KidsMode.QA || mode == KidsMode.MANNERS || mode == KidsMode.RAMADAN) {
            val qa = contentRepository.findQa(userText)
            if (qa != null) return KidsResponse(qa.answer)
        }

        val prompt = KidsPromptBuilder.buildPrompt(userText, mode, ageTier, language)
        return try {
            val response = model.generateContent(prompt)
            KidsResponse(response.text ?: "I couldn't find the words. Let's try again.")
        } catch (_: PromptBlockedException) {
            KidsResponse("That question is a bit tricky. Please ask your parent or teacher.")
        } catch (_: FirebaseAIException) {
            KidsResponse("I'm having trouble right now. Please try again soon.")
        }
    }
}
