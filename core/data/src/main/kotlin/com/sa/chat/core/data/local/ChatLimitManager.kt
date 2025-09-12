package com.sa.chat.core.data.local

import android.content.Context
import androidx.core.content.edit
import com.google.firebase.auth.FirebaseAuth
import com.sa.chat.core.data.billing.SubscriptionManager

object ChatLimitManager {
    private const val KEY_COUNT = "free_chat_count"

    fun canChat(context: Context, maxLimit: Int = 5): Boolean {
        // If subscribed, no limit applies
        if (SubscriptionManager.isSubscribedNow(context)) return true
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null && !user.isAnonymous) {
            return true
        }
        val prefs = context.getSharedPreferences("chat_prefs", Context.MODE_PRIVATE)
        val count = prefs.getInt(KEY_COUNT, 0)
        return count < maxLimit
    }

    fun increment(context: Context) {
        val prefs = context.getSharedPreferences("chat_prefs", Context.MODE_PRIVATE)
        val count = prefs.getInt(KEY_COUNT, 0)
        prefs.edit { putInt(KEY_COUNT, count + 1) }
    }

    fun reset(context: Context) {
        context.getSharedPreferences("chat_prefs", Context.MODE_PRIVATE)
            .edit { putInt(KEY_COUNT, 0) }
    }
}
