package com.tinytalk.world.auth

import android.content.Context
import com.sa.chat.core.data.repository.AuthRepository
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface AuthRepoEntryPoint {
    fun authRepository(): AuthRepository
}

fun obtainAuthRepository(context: Context): AuthRepository =
    EntryPointAccessors.fromApplication(context, AuthRepoEntryPoint::class.java).authRepository()

