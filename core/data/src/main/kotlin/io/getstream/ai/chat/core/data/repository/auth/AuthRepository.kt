package io.getstream.ai.chat.core.data.repository.auth

import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase

object AuthManager {
    fun signInIfNeeded(onComplete: (String?) -> Unit) {
        val user = Firebase.auth.currentUser
        if (user != null) {
            onComplete(user.uid)
        } else {
            Firebase.auth.signInAnonymously()
                .addOnCompleteListener { task ->
                    val uid = task.result?.user?.uid
                    onComplete(uid)
                }
        }
    }

    fun getCurrentUid(): String? = Firebase.auth.currentUser?.uid
}