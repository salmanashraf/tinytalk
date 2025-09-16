package com.sa.chat.core.data.repository

import android.content.Context

interface AuthRepository {
    fun upsertCurrentUser(context: Context)
}

