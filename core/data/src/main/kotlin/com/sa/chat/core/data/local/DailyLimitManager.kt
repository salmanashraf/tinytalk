package com.sa.chat.core.data.local

import android.content.Context
import androidx.core.content.edit
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Tracks per-user, per-day chat usage and bonus extensions granted by rewarded ads.
 */
object DailyLimitManager {
    private const val PREFS = "daily_chat_prefs"

    private fun todayKey(): String = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())
    private fun usedKey(uid: String) = "used_${'$'}uid_${'$'}{todayKey()}"
    private fun bonusKey(uid: String) = "bonus_${'$'}uid_${'$'}{todayKey()}"

    fun getUsed(context: Context, uid: String): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getInt(usedKey(uid), 0)
    }

    fun getBonus(context: Context, uid: String): Int {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getInt(bonusKey(uid), 0)
    }

    fun getRemaining(context: Context, uid: String, baseDailyLimit: Int): Int {
        val used = getUsed(context, uid)
        val bonus = getBonus(context, uid)
        return (baseDailyLimit + bonus - used).coerceAtLeast(0)
    }

    fun canChat(context: Context, uid: String, baseDailyLimit: Int): Boolean {
        return getRemaining(context, uid, baseDailyLimit) > 0
    }

    fun increment(context: Context, uid: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = usedKey(uid)
        val used = prefs.getInt(key, 0)
        prefs.edit { putInt(key, used + 1) }
    }

    fun grantBonus(context: Context, uid: String, amount: Int) {
        if (amount <= 0) return
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val key = bonusKey(uid)
        val bonus = prefs.getInt(key, 0)
        prefs.edit { putInt(key, bonus + amount) }
    }
}

