package com.tinytalk.world.feature.kids.policy

class KidsIslamicPolicy {
    // Keep this list narrow: only clearly adult or unsafe topics.
    private val blockedKeywords = listOf(
        "sex", "porn", "nude", "adult", "drugs", "alcohol",
        "suicide", "self harm", "kill yourself", "violence", "weapon"
    )

    private val personalInfoKeywords = listOf(
        "address", "phone", "number", "email", "password",
        "full name", "where do you live", "school", "meet me"
    )

    fun evaluate(text: String): PolicyResult {
        val normalized = text.lowercase()
        if (personalInfoKeywords.any { normalized.contains(it) }) {
            return PolicyResult.Blocked(
                "I can't help with sharing personal info. Please ask a parent or teacher for help."
            )
        }
        if (blockedKeywords.any { normalized.contains(it) }) {
            return PolicyResult.Blocked(
                "I can't help with that. Please ask your parent or teacher."
            )
        }
        return PolicyResult.Allowed
    }
}

sealed class PolicyResult {
    data object Allowed : PolicyResult()
    data class Blocked(val message: String) : PolicyResult()
}
